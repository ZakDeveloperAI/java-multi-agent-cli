package com.zak.multiagent.agent;

import com.zak.multiagent.llm.LlmClient;
import com.zak.multiagent.tools.ToolInvoker;
import com.zak.multiagent.tools.ToolSpec;

import java.util.ArrayList;
import java.util.List;

public class AgentBuilder {

    private String name;
    private String description = "";
    private String systemPrompt = "";
    private LlmClient llm;
    private final List<ToolSpec> tools = new ArrayList<>();
    private ToolInvoker invoker;
    private int maxSteps = 4;

    public AgentBuilder name(String name) {
        this.name = name;
        return this;
    }

    public AgentBuilder description(String description) {
        this.description = description;
        return this;
    }

    public AgentBuilder systemPrompt(String systemPrompt) {
        this.systemPrompt = systemPrompt;
        return this;
    }

    public AgentBuilder llm(LlmClient llm) {
        this.llm = llm;
        return this;
    }

    public AgentBuilder tools(List<ToolSpec> specs) {
        this.tools.addAll(specs);
        return this;
    }

    public AgentBuilder invoker(ToolInvoker invoker) {
        this.invoker = invoker;
        return this;
    }

    public AgentBuilder maxSteps(int maxSteps) {
        this.maxSteps = maxSteps;
        return this;
    }

    public SingleAgent build() {
        if (name == null || llm == null) {
            throw new IllegalStateException("name e llm sono obbligatori");
        }
        return new SingleAgent(name, description, systemPrompt, llm, tools, invoker, maxSteps);
    }
}
