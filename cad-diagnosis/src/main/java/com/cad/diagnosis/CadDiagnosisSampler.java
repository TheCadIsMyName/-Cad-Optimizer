package com.cad.diagnosis;

import java.lang.management.ManagementFactory;
import java.util.concurrent.atomic.AtomicLong;

public final class CadDiagnosisSampler {
    private static volatile long lastTickNanos;
    private static volatile long lastTickGapNanos;
    private static final AtomicLong tickCount = new AtomicLong();

    private CadDiagnosisSampler() {}

    public static void start() {
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(client -> {
            long now = System.nanoTime();
            long previous = lastTickNanos;
            if (previous != 0L) lastTickGapNanos = now - previous;
            lastTickNanos = now;
            tickCount.incrementAndGet();
        });
    }

    public static long getLastTickGapMillis() { return lastTickGapNanos / 1_000_000L; }
    public static long getTickCount() { return tickCount.get(); }
    public static long getHeapUsedBytes() {
        Runtime runtime = Runtime.getRuntime();
        return runtime.totalMemory() - runtime.freeMemory();
    }
    public static long getHeapMaxBytes() { return Runtime.getRuntime().maxMemory(); }
    public static long getGcCollectionCount() {
        return ManagementFactory.getGarbageCollectorMXBeans().stream()
                .mapToLong(bean -> Math.max(0L, bean.getCollectionCount())).sum();
    }
    public static long getGcCollectionTimeMillis() {
        return ManagementFactory.getGarbageCollectorMXBeans().stream()
                .mapToLong(bean -> Math.max(0L, bean.getCollectionTime())).sum();
    }
}
