package com.zak.multiagent.pipeline;

import com.zak.multiagent.agent.Agent;
import com.zak.multiagent.model.Message;
import com.zak.multiagent.model.Reply;

public class AnswerHandler extends Handler {

    private final Agent answering;

    public AnswerHandler(Agent answering) {
        this.answering = answering;
    }

    @Override
    protected void process(Request request) {
        Reply draft = request.draft();
        String draftText = draft == null ? "" : draft.text();
        Reply finalReply = answering.handle(Message.assistant(draftText), request.ctx());
        request.setFinalAnswer(finalReply.text());
    }
}
