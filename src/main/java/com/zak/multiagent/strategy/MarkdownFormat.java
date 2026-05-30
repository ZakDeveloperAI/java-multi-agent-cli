package com.zak.multiagent.strategy;

public class MarkdownFormat implements AnswerFormat {

    @Override
    public String name() {
        return "markdown";
    }

    @Override
    public String instruction() {
        return "Rispondi in markdown: usa elenchi puntati e grassetto dove aiuta la lettura.";
    }
}
