package com.stockmarketsimulator.application.port;

import java.time.Duration;

public interface TickScheduler extends AutoCloseable {
    void start(Runnable action, Duration period);
    void close();
}
