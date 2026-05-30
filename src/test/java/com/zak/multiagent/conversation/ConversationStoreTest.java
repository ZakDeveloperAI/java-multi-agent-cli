package com.zak.multiagent.conversation;

import com.zak.multiagent.model.Message;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ConversationStoreTest {

    @TempDir
    Path tmp;

    @Test
    void salvaERileggeUnaConversazione() {
        Conversation c = new Conversation();
        c.add(Message.user("ciao"));
        c.add(Message.assistant("ciao a te"));

        ConversationStore store = new ConversationStore(tmp);
        store.save("test", c);

        Conversation back = store.load("test");
        List<Message> msgs = back.messages();
        assertEquals(2, msgs.size());
        assertEquals("ciao", msgs.get(0).text());
        assertEquals("ciao a te", msgs.get(1).text());
    }

    @Test
    void loadInesistenteLanciaAgentException() {
        ConversationStore store = new ConversationStore(tmp);
        assertThrows(RuntimeException.class, () -> store.load("non_esiste"));
    }
}
