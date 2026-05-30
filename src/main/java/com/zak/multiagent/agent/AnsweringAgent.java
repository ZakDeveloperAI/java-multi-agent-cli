package com.zak.multiagent.agent;

import com.zak.multiagent.llm.LlmClient;
import com.zak.multiagent.model.Message;
import com.zak.multiagent.model.Reply;
import com.zak.multiagent.model.Role;
import com.zak.multiagent.strategy.AnswerFormat;

import java.util.List;

public class AnsweringAgent implements Agent {

    private final LlmClient llm;
    private final AnswerFormat format;

    public AnsweringAgent(LlmClient llm, AnswerFormat format) {
        this.llm = llm;
        this.format = format;
    }

    @Override
    public String name() {
        return "answering";
    }

    @Override
    public String description() {
        return "scrive la risposta finale per l'utente";
    }

    @Override
    public Reply handle(Message input, Context ctx) {
        String question = lastQuestion(ctx);
        String prompt = "Sei l'agente che scrive la risposta finale per l'utente. "
                + format.instruction();

        Message turn = Message.user(
                "Domanda dell'utente:\n" + question
                        + "\n\nBozza di risposta:\n" + input.text()
                        + "\n\nRiscrivi la risposta finale, senza inventare nulla che non sia nella bozza.");

        String text = llm.complete(prompt, List.of(turn));
        return new Reply(name(), text.strip());
    }

    private String lastQuestion(Context ctx) {
        Message found = null;
        for (Message m : ctx.conversation().messages()) {
            if (m.role() == Role.USER) {
                found = m;
            }
        }
        return found == null ? "" : found.text();
    }
}
