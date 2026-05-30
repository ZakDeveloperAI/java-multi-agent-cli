package com.zak.multiagent.tools.builtin;

import com.zak.multiagent.errors.ToolException;
import com.zak.multiagent.tools.PathArgs;
import com.zak.multiagent.tools.Tool;
import com.zak.multiagent.tools.ToolInfo;
import com.zak.multiagent.util.Sandbox;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@ToolInfo(name = "read_file", description = "Legge il contenuto di un file di testo. Argomento: path")
public class ReadFileTool implements Tool<PathArgs, String> {

    private static final long MAX_BYTES = 20_000;

    @Override
    public Class<PathArgs> argsType() {
        return PathArgs.class;
    }

    @Override
    public String run(PathArgs args) {
        Path file = Sandbox.resolve(args.path());
        try {
            if (!Files.exists(file) || Files.isDirectory(file)) {
                throw new ToolException("file non trovato: " + args.path());
            }
            if (Files.size(file) > MAX_BYTES) {
                throw new ToolException("file troppo grande (max 20KB): " + args.path());
            }
            return Files.readString(file);
        } catch (IOException e) {
            throw new ToolException("impossibile leggere il file: " + args.path(), e);
        }
    }
}
