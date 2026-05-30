package com.zak.multiagent.tools;

import com.fasterxml.jackson.databind.node.ObjectNode;
import com.zak.multiagent.util.Json;
import com.zak.multiagent.util.Sandbox;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ToolRegistryTest {

    @TempDir
    Path tmp;

    @BeforeEach
    void clean() {
        ToolRegistry.get().clear();
        Sandbox.useBase(tmp.toString());
    }

    @Test
    void scoperturaAutomaticaDeiToolBuiltin() {
        ToolRegistry.get().discover("com.zak.multiagent.tools.builtin");
        List<ToolSpec> specs = ToolRegistry.get().specs(
                List.of("read_file", "list_dir", "count_lines", "calc"));
        assertEquals(4, specs.size());
    }

    @Test
    void invocaUnToolPerNome() throws IOException {
        ToolRegistry.get().discover("com.zak.multiagent.tools.builtin");
        Files.writeString(tmp.resolve("a.txt"), "ciao");

        ObjectNode args = Json.mapper().createObjectNode().put("path", "a.txt");
        String result = ToolRegistry.get().invoke("read_file", args);
        assertEquals("ciao", result);
    }

    @Test
    void invocareToolSconosciutoLanciaToolException() {
        ToolRegistry.get().discover("com.zak.multiagent.tools.builtin");
        ObjectNode args = Json.mapper().createObjectNode();
        assertThrows(RuntimeException.class,
                () -> ToolRegistry.get().invoke("non_esiste", args));
    }
}
