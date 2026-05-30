package com.zak.multiagent.conversation;

import com.zak.multiagent.errors.AgentException;
import com.zak.multiagent.model.Message;
import com.zak.multiagent.util.Json;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.logging.Logger;

public class ConversationStore {

    private static final Logger log = Logger.getLogger(ConversationStore.class.getName());

    private final Path dir;

    public ConversationStore(Path dir) {
        this.dir = dir;
    }

    public void save(String name, Conversation conv) {
        try {
            Files.createDirectories(dir);
            Path file = dir.resolve(name + ".json");
            String json = Json.mapper().writeValueAsString(conv.messages());
            Files.writeString(file, json);
            log.info("Conversazione salvata in " + file);
        } catch (IOException e) {
            throw new AgentException("Non sono riuscito a salvare la conversazione.", e);
        }
    }

    public Conversation load(String name) {
        Path file = dir.resolve(name + ".json");
        if (!Files.exists(file)) {
            throw new AgentException("Nessuna conversazione salvata con questo nome: " + name);
        }
        try {
            String json = Files.readString(file);
            List<Message> messages = Json.mapper().readValue(
                    json, Json.mapper().getTypeFactory()
                            .constructCollectionType(List.class, Message.class));
            Conversation conv = new Conversation();
            messages.forEach(conv::add);
            return conv;
        } catch (IOException e) {
            throw new AgentException("Non sono riuscito a caricare la conversazione.", e);
        }
    }
}
