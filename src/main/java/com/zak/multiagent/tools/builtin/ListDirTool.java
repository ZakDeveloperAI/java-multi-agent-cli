package com.zak.multiagent.tools.builtin;

import com.zak.multiagent.errors.ToolException;
import com.zak.multiagent.tools.PathArgs;
import com.zak.multiagent.tools.Tool;
import com.zak.multiagent.tools.ToolInfo;
import com.zak.multiagent.util.Sandbox;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@ToolInfo(name = "list_dir", description = "Elenca file e cartelle in un percorso, con le dimensioni. Argomento: path")
public class ListDirTool implements Tool<PathArgs, List<String>> {

    @Override
    public Class<PathArgs> argsType() {
        return PathArgs.class;
    }

    @Override
    public List<String> run(PathArgs args) {
        String target = (args.path() == null || args.path().isBlank()) ? "." : args.path();
        Path dir = Sandbox.resolve(target);
        if (!Files.isDirectory(dir)) {
            throw new ToolException("non e' una cartella: " + target);
        }
        List<String> out = new ArrayList<>();
        try (Stream<Path> entries = Files.list(dir)) {
            entries.sorted().forEach(p -> out.add(describe(p)));
        } catch (IOException e) {
            throw new ToolException("impossibile leggere la cartella: " + target, e);
        }
        return out;
    }

    private String describe(Path p) {
        try {
            if (Files.isDirectory(p)) {
                return "[dir]  " + p.getFileName();
            }
            return "[file] " + p.getFileName() + " (" + Files.size(p) + " byte)";
        } catch (IOException e) {
            return "[?]    " + p.getFileName();
        }
    }
}
