package com.zak.multiagent.llm;

import com.zak.multiagent.model.Message;

import java.util.List;

public class MockClient implements LlmClient {

    private String canned;

    public MockClient() {
        this.canned = "{\"action\":\"final\",\"text\":\"(modalita' offline) non posso contattare l'AI ora.\"}";
    }

    public MockClient(String canned) {
        this.canned = canned;
    }

    public void setResponse(String response) {
        this.canned = response;
    }

    @Override
    public String complete(String systemPrompt, List<Message> history) {
        return canned;
    }
}
