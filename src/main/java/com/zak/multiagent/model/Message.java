package com.zak.multiagent.model;

import java.time.Instant;

public record Message(Role role, String text, Instant time) {

    public Message {
        if (role == null) {
            throw new IllegalArgumentException("role mancante");
        }
        if (text == null) {
            text = "";
        }
        if (time == null) {
            time = Instant.now();
        }
    }

    public static Message user(String text) {
        return new Message(Role.USER, text, Instant.now());
    }

    public static Message assistant(String text) {
        return new Message(Role.ASSISTANT, text, Instant.now());
    }

    public static Message system(String text) {
        return new Message(Role.SYSTEM, text, Instant.now());
    }
}
