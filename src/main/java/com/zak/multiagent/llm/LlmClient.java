package com.zak.multiagent.llm;

import com.zak.multiagent.model.Message;

import java.util.List;

public interface LlmClient {

    String complete(String systemPrompt, List<Message> history);
}
