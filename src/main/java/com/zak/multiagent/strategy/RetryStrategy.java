package com.zak.multiagent.strategy;

public interface RetryStrategy {

    int maxAttempts();

    long delayMillis(int attempt);
}
