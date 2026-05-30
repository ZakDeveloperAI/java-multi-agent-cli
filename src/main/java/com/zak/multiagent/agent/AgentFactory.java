package com.zak.multiagent.agent;

import com.zak.multiagent.llm.LlmClient;
import com.zak.multiagent.strategy.AnswerFormat;
import com.zak.multiagent.tools.ToolRegistry;

import java.util.List;

public class AgentFactory {

    private final LlmClient llm;
    private final ToolRegistry registry;

    public AgentFactory(LlmClient llm, ToolRegistry registry) {
        this.llm = llm;
        this.registry = registry;
    }

    public Agent create(String role) {
        return switch (role) {
            case "file" -> fileAgent();
            case "math" -> mathAgent();
            default -> throw new IllegalArgumentException("ruolo sconosciuto: " + role);
        };
    }

    private Agent fileAgent() {
        List<String> names = List.of("read_file", "list_dir", "count_lines");
        return new AgentBuilder()
                .name("file")
                .description("legge file, elenca cartelle e conta righe")
                .systemPrompt("Sei un agente che lavora con i file. Usa i tool per leggere "
                        + "il filesystem e poi rispondi in modo conciso.")
                .llm(llm)
                .tools(registry.specs(names))
                .invoker(registry)
                .build();
    }

    private Agent mathAgent() {
        List<String> names = List.of("calc");
        return new AgentBuilder()
                .name("math")
                .description("risolve calcoli ed espressioni aritmetiche")
                .systemPrompt("Sei un agente che fa calcoli. Usa il tool calc per le "
                        + "espressioni aritmetiche invece di calcolare a mente.")
                .llm(llm)
                .tools(registry.specs(names))
                .invoker(registry)
                .build();
    }

    public Agent answeringAgent(AnswerFormat format) {
        return new AnsweringAgent(llm, format);
    }

    public SupervisorAgent supervisor(List<Agent> children) {
        return new SupervisorAgent(llm, children);
    }
}
