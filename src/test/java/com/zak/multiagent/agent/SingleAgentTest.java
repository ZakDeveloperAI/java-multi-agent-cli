package com.zak.multiagent.agent;

import com.fasterxml.jackson.databind.JsonNode;
import com.zak.multiagent.conversation.Conversation;
import com.zak.multiagent.llm.LlmClient;
import com.zak.multiagent.model.Message;
import com.zak.multiagent.model.Reply;
import com.zak.multiagent.observer.EventBus;
import com.zak.multiagent.tools.ToolInvoker;
import com.zak.multiagent.tools.ToolSpec;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SingleAgentTest {

    @Mock
    LlmClient llm;

    @Mock
    ToolInvoker invoker;

    private ExecutorService pool;
    private Context ctx;

    @BeforeEach
    void setUp() {
        pool = Executors.newFixedThreadPool(2);
        ctx = new Context(new Conversation(), new EventBus(), pool);
    }

    @AfterEach
    void tearDown() {
        pool.shutdownNow();
    }

    @Test
    void rispondeFinaleQuandoLlmRestituisceFinal() {
        when(llm.complete(anyString(), any()))
                .thenReturn("{\"action\":\"final\",\"text\":\"ciao\"}");

        SingleAgent a = new SingleAgent("t", "d", "sp", llm, List.of(), invoker, 4);
        Reply r = a.handle(Message.user("x"), ctx);

        assertEquals("ciao", r.text());
        verifyNoInteractions(invoker);
    }

    @Test
    void eseguiToolEPoiRispondeConIlFinal() {
        when(llm.complete(anyString(), any()))
                .thenReturn("{\"action\":\"tools\",\"calls\":[{\"tool\":\"read_file\",\"args\":{\"path\":\"x\"}}]}")
                .thenReturn("{\"action\":\"final\",\"text\":\"ho letto\"}");
        when(invoker.invoke(eq("read_file"), any(JsonNode.class))).thenReturn("contenuto");

        SingleAgent a = new SingleAgent("t", "d", "sp", llm,
                List.of(new ToolSpec("read_file", "read")), invoker, 4);

        Reply r = a.handle(Message.user("leggi"), ctx);

        assertEquals("ho letto", r.text());
        verify(invoker).invoke(eq("read_file"), any(JsonNode.class));
    }

    @Test
    void rispostaNonJsonTrattataComeFinale() {
        when(llm.complete(anyString(), any())).thenReturn("ciao mondo");

        SingleAgent a = new SingleAgent("t", "d", "sp", llm, List.of(), invoker, 4);
        Reply r = a.handle(Message.user("x"), ctx);

        assertEquals("ciao mondo", r.text());
    }
}
