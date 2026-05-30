package com.zak.multiagent.model;

import com.fasterxml.jackson.databind.JsonNode;

public record ToolCall(String tool, JsonNode args) {
}
