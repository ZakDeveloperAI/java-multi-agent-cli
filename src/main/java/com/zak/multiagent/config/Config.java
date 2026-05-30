package com.zak.multiagent.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

public class Config {

    private static final Logger log = Logger.getLogger(Config.class.getName());

    private final Map<String, String> values = new HashMap<>();

    private Config() {
    }

    public static Config load() {
        Config c = new Config();
        c.readEnvFile(Path.of(".env"));
        return c;
    }

    private void readEnvFile(Path path) {
        if (!Files.exists(path)) {
            log.info("File .env non trovato, uso le variabili d'ambiente di sistema");
            return;
        }
        try {
            for (String line : Files.readAllLines(path)) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                int eq = line.indexOf('=');
                if (eq <= 0) {
                    continue;
                }
                String key = line.substring(0, eq).trim();
                String value = line.substring(eq + 1).trim();
                values.put(key, value);
            }
        } catch (IOException e) {
            log.warning("Impossibile leggere .env: " + e.getMessage());
        }
    }

    public String get(String key, String fallback) {
        String v = values.get(key);
        if (v == null || v.isBlank()) {
            v = System.getenv(key);
        }
        return (v == null || v.isBlank()) ? fallback : v;
    }

    public String require(String key) {
        String v = get(key, null);
        if (v == null) {
            throw new IllegalStateException("Manca la configurazione obbligatoria: " + key
                    + ". Impostala nel file .env oppure come variabile d'ambiente.");
        }
        return v;
    }

    public String geminiApiKey() {
        return require("GEMINI_API_KEY");
    }

    public String geminiModel() {
        return get("GEMINI_MODEL", "gemini-2.5-flash");
    }

    public int inputMaxLength() {
        try {
            return Integer.parseInt(get("INPUT_MAX_LENGTH", "2000"));
        } catch (NumberFormatException e) {
            return 2000;
        }
    }

    public String sandboxDir() {
        return get("SANDBOX_DIR", ".");
    }
}
