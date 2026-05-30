package com.zak.multiagent.tools;

import com.fasterxml.jackson.databind.JsonNode;

public interface ToolInvoker {

    String invoke(String name, JsonNode args);
}
