package com.zak.multiagent.util;

import com.zak.multiagent.errors.ToolException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class SandboxTest {

    @TempDir
    Path tmp;

    @BeforeEach
    void setBase() {
        Sandbox.useBase(tmp.toString());
    }

    @Test
    void risolveUnPercorsoDentroLaBase() throws IOException {
        Files.writeString(tmp.resolve("ok.txt"), "x");
        Path p = Sandbox.resolve("ok.txt");
        assertTrue(p.startsWith(tmp));
    }

    @Test
    void bloccaIlPathTraversal() {
        assertThrows(ToolException.class, () -> Sandbox.resolve("../../etc/passwd"));
    }

    @Test
    void bloccaPercorsoVuoto() {
        assertThrows(ToolException.class, () -> Sandbox.resolve(""));
    }
}
