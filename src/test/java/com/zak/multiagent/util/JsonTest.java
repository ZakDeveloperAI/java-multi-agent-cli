package com.zak.multiagent.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JsonTest {

    @Test
    void stripFencesRimuoveBloccoMarkdown() {
        String input = "```json\n{\"a\":1}\n```";
        assertEquals("{\"a\":1}", Json.stripFences(input));
    }

    @Test
    void stripFencesLasciaJsonNudo() {
        String input = "{\"a\":1}";
        assertEquals("{\"a\":1}", Json.stripFences(input));
    }

    @Test
    void stripFencesGestisceNull() {
        assertEquals("", Json.stripFences(null));
    }
}
