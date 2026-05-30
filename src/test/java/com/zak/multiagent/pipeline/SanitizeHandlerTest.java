package com.zak.multiagent.pipeline;

import com.zak.multiagent.agent.Context;
import com.zak.multiagent.conversation.Conversation;
import com.zak.multiagent.observer.EventBus;
import org.junit.jupiter.api.Test;

import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;

class SanitizeHandlerTest {

    @Test
    void fermaLaPipelineSeInputVuoto() {
        SanitizeHandler h = new SanitizeHandler(100);
        Request r = new Request(ctx(), "   ");
        h.handle(r);
        assertTrue(r.halted());
        assertNotNull(r.haltMessage());
    }

    @Test
    void troncaInputTroppoLungo() {
        SanitizeHandler h = new SanitizeHandler(5);
        Request r = new Request(ctx(), "0123456789");
        h.handle(r);
        assertFalse(r.halted());
        assertEquals("01234", r.input());
    }

    private Context ctx() {
        return new Context(new Conversation(), new EventBus(), Executors.newSingleThreadExecutor());
    }
}
