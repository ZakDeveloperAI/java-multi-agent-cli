package com.zak.multiagent.agent;

import com.fasterxml.jackson.databind.JsonNode;
import com.zak.multiagent.llm.LlmClient;
import com.zak.multiagent.model.Message;
import com.zak.multiagent.model.Reply;
import com.zak.multiagent.util.Json;

import java.util.List;
import java.util.logging.Logger;

// Sceglie un child via LLM e gli passa la richiesta.
// Per ora un solo child per turno (vedi limiti nel README).
public class SupervisorAgent implements Agent {

    private static final Logger log = Logger.getLogger(SupervisorAgent.class.getName());

    private final LlmClient llm;
    private final List<Agent> children;

    public SupervisorAgent(LlmClient llm, List<Agent> children) {
        if (children == null || children.isEmpty()) {
            throw new IllegalArgumentException("il supervisor ha bisogno di almeno un agent");
        }
        this.llm = llm;
        this.children = children;
    }

    @Override
    public String name() {
        return "supervisor";
    }

    @Override
    public String description() {
        return "coordina gli agent e sceglie chi risponde";
    }

    @Override
    public Reply handle(Message input, Context ctx) {
        Agent chosen = route(ctx);
        ctx.events().onRoute(chosen.name());
        return chosen.handle(input, ctx);
    }

    private Agent route(Context ctx) {
        String prompt = buildRoutingPrompt();
        String raw = llm.complete(prompt, ctx.conversation().messages());
        String wanted = readAgentName(raw);

        for (Agent a : children) {
            if (a.name().equalsIgnoreCase(wanted)) {
                return a;
            }
        }
        log.info("Instradamento non riconosciuto ('" + wanted + "'), uso il primo agent");
        return children.get(0);
    }

    private String buildRoutingPrompt() {
        StringBuilder sb = new StringBuilder("Sei un instradatore. Agenti disponibili:\n");
        for (Agent a : children) {
            sb.append("- ").append(a.name()).append(": ").append(a.description()).append("\n");
        }
        sb.append("\nScegli ESATTAMENTE un agente adatto alla richiesta dell'utente.\n")
                .append("Rispondi SOLO con: {\"agent\":\"nome\"}");
        return sb.toString();
    }

    private String readAgentName(String raw) {
        try {
            JsonNode node = Json.mapper().readTree(Json.stripFences(raw));
            return node.path("agent").asText("");
        } catch (Exception e) {
            return "";
        }
    }

    public List<Agent> children() {
        return children;
    }
}
