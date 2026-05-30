package com.zak.multiagent.util;

import com.zak.multiagent.errors.ToolException;

import java.nio.file.Path;

public final class Sandbox {

    private static volatile Path base = Path.of(".").toAbsolutePath().normalize();

    private Sandbox() {
    }

    public static void useBase(String dir) {
        base = Path.of(dir).toAbsolutePath().normalize();
    }

    public static Path base() {
        return base;
    }

    public static Path resolve(String userPath) {
        if (userPath == null || userPath.isBlank()) {
            throw new ToolException("percorso vuoto");
        }
        Path resolved = base.resolve(userPath).normalize();
        if (!resolved.startsWith(base)) {
            throw new ToolException("accesso fuori dalla cartella consentita: " + userPath);
        }
        return resolved;
    }
}
