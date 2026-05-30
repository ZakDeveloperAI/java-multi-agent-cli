package com.zak.multiagent.agent;

import com.zak.multiagent.conversation.Conversation;
import com.zak.multiagent.llm.LlmClient;
import com.zak.multiagent.model.Message;
import com.zak.multiagent.model.Reply;
import com.zak.multiagent.observer.EventBus;
import com.zak.multiagent.strategy.PlainFormat;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnsweringAgentTest {

    @Mock
    LlmClient llm;

    @Test
    void riscriveLaBozzaUsandoLlm() {
        when(llm.complete(anyString(), any())).thenReturn("Risposta pulita.");

        AnsweringAgent a = new AnsweringAgent(llm, new PlainFormat());
        Conversation c = new Conversation();
        c.add(Message.user("domanda"));
        Context ctx = new Context(c, new EventBus(), Executors.newSingleThreadExecutor());

        Reply r = a.handle(Message.assistant("bozza"), ctx);
        assertEquals("Risposta pulita.", r.text());
    }
}
