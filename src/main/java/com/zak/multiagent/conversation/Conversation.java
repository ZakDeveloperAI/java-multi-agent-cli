package com.zak.multiagent.conversation;

import com.zak.multiagent.model.Message;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public class Conversation implements Iterable<Message> {

    private final List<Message> messages = new ArrayList<>();

    public void add(Message m) {
        messages.add(m);
    }

    public List<Message> messages() {
        return Collections.unmodifiableList(messages);
    }

    public int size() {
        return messages.size();
    }

    public Message last() {
        return messages.isEmpty() ? null : messages.get(messages.size() - 1);
    }

    @Override
    public Iterator<Message> iterator() {
        return new MessageIterator(messages, true);
    }

    public Iterator<Message> fullIterator() {
        return new MessageIterator(messages, false);
    }
}
