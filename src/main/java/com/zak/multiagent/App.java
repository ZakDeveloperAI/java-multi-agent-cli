package com.zak.multiagent;

import com.zak.multiagent.agent.Agent;
import com.zak.multiagent.agent.AgentFactory;
import com.zak.multiagent.agent.Context;
import com.zak.multiagent.agent.SupervisorAgent;
import com.zak.multiagent.config.Config;
import com.zak.multiagent.conversation.Conversation;
import com.zak.multiagent.conversation.ConversationStore;
import com.zak.multiagent.errors.AgentException;
import com.zak.multiagent.llm.GeminiClient;
import com.zak.multiagent.llm.LlmClient;
import com.zak.multiagent.llm.MockClient;
import com.zak.multiagent.observer.ConsoleListener;
import com.zak.multiagent.observer.EventBus;
import com.zak.multiagent.observer.StatsListener;
import com.zak.multiagent.pipeline.AnswerHandler;
import com.zak.multiagent.pipeline.Handler;
import com.zak.multiagent.pipeline.OutputHandler;
import com.zak.multiagent.pipeline.Request;
import com.zak.multiagent.pipeline.RouteHandler;
import com.zak.multiagent.pipeline.SanitizeHandler;
import com.zak.multiagent.strategy.AnswerFormat;
import com.zak.multiagent.strategy.ExponentialRetry;
import com.zak.multiagent.strategy.MarkdownFormat;
import com.zak.multiagent.strategy.PlainFormat;
import com.zak.multiagent.tools.ToolRegistry;
import com.zak.multiagent.util.Sandbox;

import java.io.InputStream;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.logging.LogManager;
import java.util.logging.Logger;

public class App {

    private static final Logger log = Logger.getLogger(App.class.getName());

    public static void main(String[] args) {
        initLogging();
        List<String> argv = Arrays.asList(args);

        Config config = Config.load();
        Sandbox.useBase(config.sandboxDir());

        ToolRegistry registry = ToolRegistry.get();
        registry.discover("com.zak.multiagent.tools.builtin");

        LlmClient llm = argv.contains("--mock")
                ? new MockClient()
                : new GeminiClient(config, new ExponentialRetry(3, 500));

        AnswerFormat format = argv.contains("--md") ? new MarkdownFormat() : new PlainFormat();

        EventBus events = new EventBus();
        events.register(new ConsoleListener());
        StatsListener stats = new StatsListener();
        events.register(stats);

        Conversation conversation = new Conversation();
        ExecutorService pool = Executors.newFixedThreadPool(4);
        Context ctx = new Context(conversation, events, pool);

        AgentFactory factory = new AgentFactory(llm, registry);
        List<Agent> specialists = List.of(factory.create("file"), factory.create("math"));
        SupervisorAgent supervisor = factory.supervisor(specialists);
        Agent answering = factory.answeringAgent(format);

        Handler pipeline = new SanitizeHandler(config.inputMaxLength());
        pipeline.then(new RouteHandler(supervisor))
                .then(new AnswerHandler(answering))
                .then(new OutputHandler());

        ConversationStore store = new ConversationStore(Path.of("conversations"));

        Runtime.getRuntime().addShutdownHook(new Thread(() -> shutdown(pool)));

        banner(format, llm);
        repl(pipeline, ctx, store, stats);

        shutdown(pool);
    }

    private static void repl(Handler pipeline, Context ctx, ConversationStore store, StatsListener stats) {
        Scanner in = new Scanner(System.in);
        while (true) {
            System.out.print("\n> ");
            if (!in.hasNextLine()) {
                break;
            }
            String line = in.nextLine();
            if (line == null || line.isBlank()) {
                continue;
            }
            String trimmed = line.trim();
            if (trimmed.equals("/quit") || trimmed.equals("/exit")) {
                break;
            }
            if (trimmed.equals("/stats")) {
                printStats(stats);
                continue;
            }
            if (trimmed.startsWith("/save ")) {
                runSave(store, ctx.conversation(), trimmed.substring(6).trim());
                continue;
            }
            if (trimmed.startsWith("/load ")) {
                runLoad(store, ctx, trimmed.substring(6).trim());
                continue;
            }

            Request req = new Request(ctx, line);
            pipeline.handle(req);
            if (req.halted()) {
                System.out.println("[!] " + req.haltMessage());
            } else {
                System.out.println("\n" + req.finalAnswer());
            }
        }
    }

    private static void runSave(ConversationStore store, Conversation conv, String name) {
        if (name.isEmpty()) {
            System.out.println("[!] manca il nome");
            return;
        }
        try {
            store.save(name, conv);
            System.out.println("[ok] conversazione salvata: " + name);
        } catch (AgentException e) {
            System.out.println("[!] " + e.userMessage());
        }
    }

    private static void runLoad(ConversationStore store, Context ctx, String name) {
        try {
            Conversation loaded = store.load(name);
            Conversation current = ctx.conversation();
            loaded.messages().forEach(current::add);
            System.out.println("[ok] caricati " + loaded.size() + " messaggi");
        } catch (AgentException e) {
            System.out.println("[!] " + e.userMessage());
        }
    }

    private static void printStats(StatsListener stats) {
        Map<String, Long> usage = stats.usageByTool();
        if (usage.isEmpty()) {
            System.out.println("[stats] nessun tool usato finora");
            return;
        }
        System.out.println("[stats] tool usati " + stats.total() + " volte:");
        usage.forEach((k, v) -> System.out.println("  - " + k + ": " + v));
    }

    private static void banner(AnswerFormat fmt, LlmClient llm) {
        System.out.println("multi-agent (formato: " + fmt.name()
                + ", llm: " + llm.getClass().getSimpleName() + ")");
        System.out.println("comandi: /stats /save NOME /load NOME /quit");
    }

    private static void initLogging() {
        try {
            java.nio.file.Files.createDirectories(java.nio.file.Path.of("logs"));
        } catch (Exception ignored) {
            // se non riusciamo a crearla, il FileHandler scrivera' un warning ma non blocchiamo l'app
        }
        try (InputStream in = App.class.getResourceAsStream("/logging.properties")) {
            if (in != null) {
                LogManager.getLogManager().readConfiguration(in);
            }
        } catch (Exception e) {
            // fallback al logging di default, mai uno stack trace verso l'utente
        }
    }

    private static void shutdown(ExecutorService pool) {
        if (pool.isShutdown()) {
            return;
        }
        pool.shutdown();
        try {
            if (!pool.awaitTermination(5, TimeUnit.SECONDS)) {
                pool.shutdownNow();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            pool.shutdownNow();
        }
        log.info("Pool chiuso, arrivederci.");
    }
}
