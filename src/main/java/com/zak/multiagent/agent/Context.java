package com.zak.multiagent.agent;

import com.zak.multiagent.conversation.Conversation;
import com.zak.multiagent.observer.EventBus;

import java.util.concurrent.ExecutorService;

public class Context {

    private final Conversation conversation;
    private final EventBus events;
    private final ExecutorService pool;

    public Context(Conversation conversation, EventBus events, ExecutorService pool) {
        this.conversation = conversation;
        this.events = events;
        this.pool = pool;
    }

    public Conversation conversation() {
        return conversation;
    }

    public EventBus events() {
        return events;
    }

    public ExecutorService pool() {
        return pool;
    }
}
