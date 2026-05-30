package com.zak.multiagent.errors;

// userMessage e' cio' che vede l'utente; la causa originale resta nel cause.
public class AgentException extends RuntimeException {

    private final String userMessage;

    public AgentException(String userMessage, Throwable cause) {
        super(userMessage, cause);
        this.userMessage = userMessage;
    }

    public AgentException(String userMessage) {
        this(userMessage, null);
    }

    public String userMessage() {
        return userMessage;
    }
}
