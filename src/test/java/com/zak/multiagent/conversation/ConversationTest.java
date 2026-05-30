package com.zak.multiagent.conversation;

import com.zak.multiagent.model.Message;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ConversationTest {

    @Test
    void iteratoreDiDefaultSaltaIMessaggiDiSistema() {
        Conversation c = new Conversation();
        c.add(Message.system("regole"));
        c.add(Message.user("ciao"));
        c.add(Message.system("altra regola"));
        c.add(Message.assistant("ciao a te"));

        List<Message> visti = new ArrayList<>();
        c.iterator().forEachRemaining(visti::add);

        assertEquals(2, visti.size());
        assertEquals("ciao", visti.get(0).text());
    }

    @Test
    void fullIteratorRestituisceTutto() {
        Conversation c = new Conversation();
        c.add(Message.system("regole"));
        c.add(Message.user("ciao"));
        Iterator<Message> it = c.fullIterator();
        int count = 0;
        while (it.hasNext()) {
            it.next();
            count++;
        }
        assertEquals(2, count);
    }

    @Test
    void lastRestituisceUltimoMessaggio() {
        Conversation c = new Conversation();
        assertNull(c.last());
        c.add(Message.user("uno"));
        c.add(Message.user("due"));
        assertEquals("due", c.last().text());
    }
}
