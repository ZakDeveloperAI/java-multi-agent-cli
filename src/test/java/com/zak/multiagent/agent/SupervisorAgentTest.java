package com.zak.multiagent.agent;

import com.zak.multiagent.conversation.Conversation;
import com.zak.multiagent.llm.LlmClient;
import com.zak.multiagent.model.Message;
import com.zak.multiagent.model.Reply;
import com.zak.multiagent.observer.EventBus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SupervisorAgentTest {

    @Mock
    LlmClient llm;

    @Mock
    Agent fileAgent;

    @Mock
    Agent mathAgent;

    @Test
    void delegaAllAgentScelto() {
        when(fileAgent.name()).thenReturn("file");
        when(fileAgent.description()).thenReturn("file stuff");
        when(mathAgent.name()).thenReturn("math");
        when(mathAgent.description()).thenReturn("math stuff");
        when(llm.complete(anyString(), any())).thenReturn("{\"agent\":\"math\"}");
        when(mathAgent.handle(any(), any())).thenReturn(new Reply("math", "42"));

        SupervisorAgent s = new SupervisorAgent(llm, List.of(fileAgent, mathAgent));
        Context ctx = new Context(new Conversation(), new EventBus(),
                Executors.newSingleThreadExecutor());

        Reply r = s.handle(Message.user("quanto fa..."), ctx);
        assertEquals("42", r.text());
        verify(mathAgent).handle(any(), any());
    }

    @Test
    void seInstradamentoBacatoSiCadeSulPrimoAgent() {
        when(fileAgent.name()).thenReturn("file");
        when(fileAgent.description()).thenReturn("d");
        when(mathAgent.name()).thenReturn("math");
        when(mathAgent.description()).thenReturn("d");
        when(llm.complete(anyString(), any())).thenReturn("non json");
        when(fileAgent.handle(any(), any())).thenReturn(new Reply("file", "ok"));

        SupervisorAgent s = new SupervisorAgent(llm, List.of(fileAgent, mathAgent));
        Context ctx = new Context(new Conversation(), new EventBus(),
                Executors.newSingleThreadExecutor());

        Reply r = s.handle(Message.user("?"), ctx);
        assertEquals("ok", r.text());
        verify(fileAgent).handle(any(), any());
    }
}
