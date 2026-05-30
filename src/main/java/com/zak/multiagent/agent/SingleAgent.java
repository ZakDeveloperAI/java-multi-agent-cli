package com.zak.multiagent.agent;

import com.fasterxml.jackson.databind.JsonNode;
import com.zak.multiagent.errors.ToolException;
import com.zak.multiagent.llm.LlmClient;
import com.zak.multiagent.model.Message;
import com.zak.multiagent.model.Reply;
import com.zak.multiagent.tools.ToolInvoker;
import com.zak.multiagent.tools.ToolSpec;
import com.zak.multiagent.util.Json;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.logging.Logger;

// Loop con l'LLM: tools richiesti -> li eseguo (in parallelo se piu' di uno) ->
// rimando i risultati -> finche' arriva un final.
public class SingleAgent implements Agent {

    private static final Logger log = Logger.getLogger(SingleAgent.class.getName());

    private final String name;
    private final String description;
    private final String systemPrompt;
    private final LlmClient llm;
    private final List<ToolSpec> tools;
    private final ToolInvoker invoker;
    private final int maxSteps;

    SingleAgent(String name, String description, String systemPrompt, LlmClient llm,
                List<ToolSpec> tools, ToolInvoker invoker, int maxSteps) {
        this.name = name;
        this.description = description;
        this.systemPrompt = systemPrompt;
        this.llm = llm;
        this.tools = tools;
        this.invoker = invoker;
        this.maxSteps = maxSteps;
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public String description() {
        return description;
    }

    @Override
    public Reply handle(Message input, Context ctx) {
        String prompt = systemPrompt + "\n\n" + toolInstructions();
        List<Message> working = new ArrayList<>(ctx.conversation().messages());

        for (int step = 0; step < maxSteps; step++) {
            String raw = llm.complete(prompt, working);
            JsonNode node = parse(raw);

            if (node == null || !"tools".equals(node.path("action").asText("final"))) {
                String text = node == null ? raw : node.path("text").asText(raw);
                Reply reply = new Reply(name, text.strip());
                ctx.events().onFinal(name, reply.text());
                return reply;
            }

            String results = runTools(node.path("calls"), ctx);
            working.add(Message.assistant(raw));
            working.add(Message.user("Risultati dei tool:\n" + results));
        }

        log.info("Agent " + name + ": esauriti i passi disponibili");
        return new Reply(name, "Non sono riuscito a completare la richiesta nei passi disponibili.");
    }

    private String runTools(JsonNode calls, Context ctx) {
        List<String> names = new ArrayList<>();
        List<Future<String>> futures = new ArrayList<>();

        for (JsonNode call : calls) {
            String tool = call.path("tool").asText();
            JsonNode args = call.path("args");
            names.add(tool);
            ctx.events().onToolCall(name, tool);
            futures.add(ctx.pool().submit(() -> invoker.invoke(tool, args)));
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < futures.size(); i++) {
            String tool = names.get(i);
            String result = collect(futures.get(i));
            ctx.events().onToolResult(tool, result);
            sb.append(tool).append(" => ").append(result).append("\n");
        }
        return sb.toString();
    }

    private String collect(Future<String> future) {
        try {
            return future.get();
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            String msg = cause instanceof ToolException ? cause.getMessage() : "errore interno";
            return "errore: " + msg;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "errore: operazione interrotta";
        }
    }

    private String toolInstructions() {
        if (tools.isEmpty()) {
            return "Non hai tool. Rispondi sempre con {\"action\":\"final\",\"text\":\"...\"}.";
        }
        StringBuilder sb = new StringBuilder("Hai questi tool:\n");
        for (ToolSpec t : tools) {
            sb.append("- ").append(t.name()).append(": ").append(t.description()).append("\n");
        }
        sb.append("\nPer usare i tool rispondi SOLO con: ")
                .append("{\"action\":\"tools\",\"calls\":[{\"tool\":\"nome\",\"args\":{...}}]}\n")
                .append("Quando hai la risposta finale rispondi SOLO con: ")
                .append("{\"action\":\"final\",\"text\":\"...\"}");
        return sb.toString();
    }

    private JsonNode parse(String raw) {
        try {
            return Json.mapper().readTree(Json.stripFences(raw));
        } catch (Exception e) {
            return null;
        }
    }
}
