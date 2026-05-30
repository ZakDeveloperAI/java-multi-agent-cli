package com.zak.multiagent.tools.builtin;

import com.zak.multiagent.errors.ToolException;
import com.zak.multiagent.tools.PathArgs;
import com.zak.multiagent.tools.Tool;
import com.zak.multiagent.tools.ToolInfo;
import com.zak.multiagent.util.Sandbox;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

@ToolInfo(name = "count_lines", description = "Conta le righe di un file di testo. Argomento: path")
public class CountLinesTool implements Tool<PathArgs, Integer> {

    @Override
    public Class<PathArgs> argsType() {
        return PathArgs.class;
    }

    @Override
    public Integer run(PathArgs args) {
        Path file = Sandbox.resolve(args.path());
        if (!Files.isRegularFile(file)) {
            throw new ToolException("file non trovato: " + args.path());
        }
        try (Stream<String> lines = Files.lines(file)) {
            return (int) lines.count();
        } catch (IOException e) {
            throw new ToolException("impossibile leggere il file: " + args.path(), e);
        }
    }
}
