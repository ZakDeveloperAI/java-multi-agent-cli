package com.zak.multiagent.observer;

public interface AgentListener {

    default void onRoute(String agent) {
    }

    default void onToolCall(String agent, String tool) {
    }

    default void onToolResult(String tool, String result) {
    }

    default void onFinal(String agent, String text) {
    }

    default void onError(String message) {
    }
}
