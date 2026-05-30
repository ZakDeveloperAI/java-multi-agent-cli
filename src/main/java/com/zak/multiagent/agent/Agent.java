package com.zak.multiagent.agent;

import com.zak.multiagent.model.Message;
import com.zak.multiagent.model.Reply;

public interface Agent {

    String name();

    String description();

    Reply handle(Message input, Context ctx);
}
