package com.zak.multiagent.tools;

import com.fasterxml.jackson.databind.JsonNode;
import com.zak.multiagent.errors.ToolException;
import com.zak.multiagent.util.Json;

import java.io.File;
import java.net.URL;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.logging.Logger;

public final class ToolRegistry implements ToolInvoker {

    private static final Logger log = Logger.getLogger(ToolRegistry.class.getName());

    private static final ToolRegistry INSTANCE = new ToolRegistry();

    private final Map<String, Tool<?, ?>> tools = new LinkedHashMap<>();
    private final Map<String, ToolSpec> specs = new LinkedHashMap<>();

    private ToolRegistry() {
    }

    public static ToolRegistry get() {
        return INSTANCE;
    }

    void clear() {
        tools.clear();
        specs.clear();
    }

    public void register(Tool<?, ?> tool) {
        ToolInfo info = tool.getClass().getAnnotation(ToolInfo.class);
        if (info == null) {
            throw new IllegalArgumentException(
                    tool.getClass().getSimpleName() + " non ha l'annotazione @ToolInfo");
        }
        tools.put(info.name(), tool);
        specs.put(info.name(), new ToolSpec(info.name(), info.description()));
        log.info("Tool registrato: " + info.name());
    }

    // funziona sia da cartella sia da fat-jar
    public void discover(String packageName) {
        for (Class<?> c : scan(packageName)) {
            if (c.isAnnotationPresent(ToolInfo.class) && Tool.class.isAssignableFrom(c)) {
                try {
                    Tool<?, ?> t = (Tool<?, ?>) c.getDeclaredConstructor().newInstance();
                    register(t);
                } catch (ReflectiveOperationException e) {
                    log.warning("Impossibile istanziare il tool " + c.getName() + ": " + e.getMessage());
                }
            }
        }
    }

    public List<ToolSpec> specs(List<String> names) {
        List<ToolSpec> out = new ArrayList<>();
        for (String n : names) {
            ToolSpec s = specs.get(n);
            if (s != null) {
                out.add(s);
            }
        }
        return out;
    }

    @Override
    public String invoke(String name, JsonNode args) {
        Tool<?, ?> tool = tools.get(name);
        if (tool == null) {
            throw new ToolException("tool sconosciuto: " + name);
        }
        return run(tool, args);
    }

    @SuppressWarnings("unchecked")
    private <A> String run(Tool<A, ?> tool, JsonNode args) {
        try {
            A typed = Json.mapper().treeToValue(args, tool.argsType());
            Object result = tool.run(typed);
            if (result instanceof String s) {
                return s;
            }
            return Json.mapper().writeValueAsString(result);
        } catch (ToolException e) {
            throw e;
        } catch (Exception e) {
            throw new ToolException("errore nell'esecuzione del tool", e);
        }
    }

    private List<Class<?>> scan(String packageName) {
        String path = packageName.replace('.', '/');
        List<Class<?>> found = new ArrayList<>();
        try {
            Enumeration<URL> urls = Thread.currentThread().getContextClassLoader().getResources(path);
            while (urls.hasMoreElements()) {
                URL url = urls.nextElement();
                if ("file".equals(url.getProtocol())) {
                    found.addAll(fromDirectory(new File(url.toURI()), packageName));
                } else if ("jar".equals(url.getProtocol())) {
                    found.addAll(fromJar(url, path));
                }
            }
        } catch (Exception e) {
            log.warning("Scan del package fallito: " + e.getMessage());
        }
        return found;
    }

    private List<Class<?>> fromDirectory(File dir, String packageName) {
        List<Class<?>> classes = new ArrayList<>();
        File[] files = dir.listFiles((d, name) -> name.endsWith(".class") && !name.contains("$"));
        if (files == null) {
            return classes;
        }
        for (File f : files) {
            String className = packageName + "." + f.getName().replace(".class", "");
            loadInto(classes, className);
        }
        return classes;
    }

    private List<Class<?>> fromJar(URL url, String path) throws Exception {
        List<Class<?>> classes = new ArrayList<>();
        String full = url.getPath();
        String jarPath = full.substring(full.indexOf('/'), full.indexOf('!'));
        try (JarFile jar = new JarFile(URLDecoder.decode(jarPath, StandardCharsets.UTF_8))) {
            Enumeration<JarEntry> entries = jar.entries();
            while (entries.hasMoreElements()) {
                String name = entries.nextElement().getName();
                if (name.startsWith(path) && name.endsWith(".class") && !name.contains("$")) {
                    String className = name.replace('/', '.').replace(".class", "");
                    loadInto(classes, className);
                }
            }
        }
        return classes;
    }

    private void loadInto(List<Class<?>> classes, String className) {
        try {
            classes.add(Class.forName(className));
        } catch (ClassNotFoundException e) {
            log.warning("Classe non trovata durante lo scan: " + className);
        }
    }
}
