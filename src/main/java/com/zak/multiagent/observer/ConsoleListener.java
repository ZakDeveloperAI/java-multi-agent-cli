package com.zak.multiagent.observer;

public class ConsoleListener implements AgentListener {

    @Override
    public void onRoute(String agent) {
        System.out.println("  [supervisor] -> " + agent);
    }

    @Override
    public void onToolCall(String agent, String tool) {
        System.out.println("  [" + agent + "] uso il tool: " + tool);
    }

    @Override
    public void onToolResult(String tool, String result) {
        System.out.println("  [" + tool + "] " + shorten(result));
    }

    @Override
    public void onError(String message) {
        System.out.println("  [errore] " + message);
    }

    private String shorten(String s) {
        if (s == null) {
            return "";
        }
        String oneLine = s.replace("\n", " ");
        return oneLine.length() > 80 ? oneLine.substring(0, 80) + "..." : oneLine;
    }
}
