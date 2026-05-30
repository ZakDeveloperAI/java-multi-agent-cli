package com.zak.multiagent.pipeline;

import com.zak.multiagent.errors.AgentException;

import java.util.logging.Level;
import java.util.logging.Logger;

// Cattura le AgentException sollevate da process() e ferma la richiesta
// con un messaggio sicuro per l'utente. Lo stack trace va solo nel log.
public abstract class Handler {

    private static final Logger log = Logger.getLogger(Handler.class.getName());

    private Handler next;

    public Handler then(Handler next) {
        this.next = next;
        return next;
    }

    public final void handle(Request request) {
        if (request.halted()) {
            return;
        }
        try {
            process(request);
        } catch (AgentException e) {
            log.log(Level.WARNING, "Pipeline interrotta: " + e.userMessage(), e);
            request.halt(e.userMessage());
            request.ctx().events().onError(e.userMessage());
            return;
        } catch (RuntimeException e) {
            log.log(Level.SEVERE, "Errore non previsto", e);
            String safe = "Qualcosa e' andato storto durante l'elaborazione.";
            request.halt(safe);
            request.ctx().events().onError(safe);
            return;
        }
        if (next != null) {
            next.handle(request);
        }
    }

    protected abstract void process(Request request);
}
