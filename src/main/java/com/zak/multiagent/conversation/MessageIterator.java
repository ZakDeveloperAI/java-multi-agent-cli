package com.zak.multiagent.conversation;

import com.zak.multiagent.model.Message;
import com.zak.multiagent.model.Role;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

public class MessageIterator implements Iterator<Message> {

    private final List<Message> messages;
    private final boolean skipSystem;
    private int index;

    public MessageIterator(List<Message> messages, boolean skipSystem) {
        this.messages = messages;
        this.skipSystem = skipSystem;
        this.index = advance(0);
    }

    private int advance(int from) {
        int i = from;
        if (skipSystem) {
            while (i < messages.size() && messages.get(i).role() == Role.SYSTEM) {
                i++;
            }
        }
        return i;
    }

    @Override
    public boolean hasNext() {
        return index < messages.size();
    }

    @Override
    public Message next() {
        if (!hasNext()) {
            throw new NoSuchElementException();
        }
        Message m = messages.get(index);
        index = advance(index + 1);
        return m;
    }
}
