package com.zak.multiagent.strategy;

public class PlainFormat implements AnswerFormat {

    @Override
    public String name() {
        return "plain";
    }

    @Override
    public String instruction() {
        return "Rispondi in testo semplice, senza markdown, in modo breve e chiaro.";
    }
}
