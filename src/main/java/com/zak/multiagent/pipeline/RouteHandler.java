package com.zak.multiagent.pipeline;

import com.zak.multiagent.agent.SupervisorAgent;
import com.zak.multiagent.model.Message;
import com.zak.multiagent.model.Reply;

public class RouteHandler extends Handler {

    private final SupervisorAgent supervisor;

    public RouteHandler(SupervisorAgent supervisor) {
        this.supervisor = supervisor;
    }

    @Override
    protected void process(Request request) {
        Message user = Message.user(request.input());
        request.ctx().conversation().add(user);
        Reply draft = supervisor.handle(user, request.ctx());
        request.setDraft(draft);
    }
}
