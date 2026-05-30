package com.zak.multiagent.model;

public record Reply(String agent, String text) {

    public Reply {
        if (text == null) {
            text = "";
        }
    }
}
