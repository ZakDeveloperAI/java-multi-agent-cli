package com.zak.multiagent.pipeline;

import com.zak.multiagent.agent.Context;
import com.zak.multiagent.model.Reply;

public class Request {

    private final Context ctx;
    private String input;
    private Reply draft;
    private String finalAnswer;
    private boolean halted;
    private String haltMessage;

    public Request(Context ctx, String input) {
        this.ctx = ctx;
        this.input = input;
    }

    public Context ctx() {
        return ctx;
    }

    public String input() {
        return input;
    }

    public void setInput(String input) {
        this.input = input;
    }

    public Reply draft() {
        return draft;
    }

    public void setDraft(Reply draft) {
        this.draft = draft;
    }

    public String finalAnswer() {
        return finalAnswer;
    }

    public void setFinalAnswer(String finalAnswer) {
        this.finalAnswer = finalAnswer;
    }

    public boolean halted() {
        return halted;
    }

    public String haltMessage() {
        return haltMessage;
    }

    public void halt(String message) {
        this.halted = true;
        this.haltMessage = message;
    }
}
