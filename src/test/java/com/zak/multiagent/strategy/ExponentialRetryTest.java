package com.zak.multiagent.strategy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExponentialRetryTest {

    @Test
    void raddoppiaIlRitardoOgniTentativo() {
        ExponentialRetry r = new ExponentialRetry(4, 100);
        assertEquals(100, r.delayMillis(1));
        assertEquals(200, r.delayMillis(2));
        assertEquals(400, r.delayMillis(3));
        assertEquals(800, r.delayMillis(4));
    }

    @Test
    void rispettaIlMaxAttempts() {
        assertEquals(5, new ExponentialRetry(5, 50).maxAttempts());
    }
}
