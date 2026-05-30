package com.zak.multiagent.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SanitizerTest {

    @Test
    void rimuoveCaratteriDiControllo() {
        String dirty = "ciaomondo[31m";
        String clean = Sanitizer.clean(dirty, 100);
        assertEquals("ciaomondo[31m", clean);
    }

    @Test
    void preservaNewlineETab() {
        String s = Sanitizer.clean("riga1\nriga2\tcol", 100);
        assertEquals("riga1\nriga2\tcol", s);
    }

    @Test
    void rispettaLaLunghezzaMassima() {
        String s = Sanitizer.clean("0123456789", 4);
        assertEquals("0123", s);
    }

    @Test
    void nullDiventaStringaVuota() {
        assertEquals("", Sanitizer.clean(null, 10));
    }

    @Test
    void isBlankCopreNullEStringaVuota() {
        assertTrue(Sanitizer.isBlank(null));
        assertTrue(Sanitizer.isBlank("   "));
        assertFalse(Sanitizer.isBlank("x"));
    }
}
