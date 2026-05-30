package com.zak.multiagent.strategy;

public class FixedRetry implements RetryStrategy {

    private final int attempts;
    private final long delay;

    public FixedRetry(int attempts, long delay) {
        this.attempts = attempts;
        this.delay = delay;
    }

    @Override
    public int maxAttempts() {
        return attempts;
    }

    @Override
    public long delayMillis(int attempt) {
        return delay;
    }
}
