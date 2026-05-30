package com.zak.multiagent.strategy;

public class ExponentialRetry implements RetryStrategy {

    private final int attempts;
    private final long base;

    public ExponentialRetry(int attempts, long base) {
        this.attempts = attempts;
        this.base = base;
    }

    @Override
    public int maxAttempts() {
        return attempts;
    }

    @Override
    public long delayMillis(int attempt) {
        return base * (1L << (attempt - 1));
    }
}
