package com.zak.multiagent.pipeline;

import com.zak.multiagent.model.Message;

public class OutputHandler extends Handler {

    @Override
    protected void process(Request request) {
        String answer = request.finalAnswer();
        if (answer == null || answer.isBlank()) {
            return;
        }
        request.ctx().conversation().add(Message.assistant(answer));
    }
}
