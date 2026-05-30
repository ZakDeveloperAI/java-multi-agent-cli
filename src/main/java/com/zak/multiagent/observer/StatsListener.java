package com.zak.multiagent.observer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class StatsListener implements AgentListener {

    private final List<String> toolCalls = new ArrayList<>();

    @Override
    public void onToolCall(String agent, String tool) {
        toolCalls.add(tool);
    }

    public Map<String, Long> usageByTool() {
        return toolCalls.stream()
                .collect(Collectors.groupingBy(t -> t, Collectors.counting()));
    }

    public int total() {
        return toolCalls.size();
    }
}
