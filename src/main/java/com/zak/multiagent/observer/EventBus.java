package com.zak.multiagent.observer;

import java.util.ArrayList;
import java.util.List;

public class EventBus implements AgentListener {

    private final List<AgentListener> listeners = new ArrayList<>();

    public void register(AgentListener l) {
        listeners.add(l);
    }

    @Override
    public void onRoute(String agent) {
        listeners.forEach(l -> l.onRoute(agent));
    }

    @Override
    public void onToolCall(String agent, String tool) {
        listeners.forEach(l -> l.onToolCall(agent, tool));
    }

    @Override
    public void onToolResult(String tool, String result) {
        listeners.forEach(l -> l.onToolResult(tool, result));
    }

    @Override
    public void onFinal(String agent, String text) {
        listeners.forEach(l -> l.onFinal(agent, text));
    }

    @Override
    public void onError(String message) {
        listeners.forEach(l -> l.onError(message));
    }
}
