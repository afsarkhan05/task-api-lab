
package com.example.task.service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

@Component
public class ProductCacheMetrics {

    private final MeterRegistry registry;
    private final Counter requests;
    private final Counter misses;
    private final Counter rebuildFailures;
    private final AtomicInteger activeRebuilds = new AtomicInteger();
    private final Timer rebuildDuration;

    public ProductCacheMetrics(MeterRegistry registry) {
        this.registry = registry;

        requests = Counter.builder("product.cache.requests")
                .description("Product GET by ID requests")
                .register(registry);

        misses = Counter.builder("product.cache.misses")
                .description("Product cache loader invocations")
                .register(registry);

        rebuildFailures = Counter.builder("product.cache.rebuild.failures")
                .description("Failed product cache rebuilds")
                .register(registry);

        Gauge.builder("product.cache.rebuild.active",
                        activeRebuilds, AtomicInteger::get)
                .description("Active product cache rebuilds")
                .register(registry);

        rebuildDuration = Timer.builder("product.cache.rebuild.duration")
                .description("Product cache rebuild duration")
                .publishPercentileHistogram()
                .register(registry);
    }

    public void recordRequest() {
        requests.increment();
    }

    public Timer.Sample startRebuild() {
        misses.increment();
        activeRebuilds.incrementAndGet();
        return Timer.start(registry);
    }

    public void recordRebuildFailure() {
        rebuildFailures.increment();
    }

    public void finishRebuild(Timer.Sample sample) {
        try {
            sample.stop(rebuildDuration);
        } finally {
            activeRebuilds.decrementAndGet();
        }
    }
}
