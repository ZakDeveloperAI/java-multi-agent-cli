package com.zak.multiagent.pipeline;

import com.zak.multiagent.errors.AgentException;
import com.zak.multiagent.util.Sanitizer;

public class SanitizeHandler extends Handler {

    private final int maxLength;

    public SanitizeHandler(int maxLength) {
        this.maxLength = maxLength;
    }

    @Override
    protected void process(Request request) {
        String clean = Sanitizer.clean(request.input(), maxLength);
        if (Sanitizer.isBlank(clean)) {
            throw new AgentException("Inserisci una domanda non vuota.");
        }
        request.setInput(clean);
    }
}
