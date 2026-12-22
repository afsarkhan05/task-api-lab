
package com.example.task.config;

import io.micrometer.core.instrument.config.MeterFilter;
import io.micrometer.core.instrument.Meter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MetricsConfig {

    @Bean
    public MeterFilter excludeInfrastructureHttpMetrics() {

        return MeterFilter.deny(this::shouldExclude);
    }

    private boolean shouldExclude(Meter.Id id) {

        if (!"http.server.requests".equals(id.getName())) {
            return false;
        }

        String uri = id.getTag("uri");

        if (uri == null) {
            return false;
        }

        return uri.startsWith("/v3/api-docs")
                || uri.startsWith("/swagger-ui")
                || uri.startsWith("/webjars")
                || uri.startsWith("/actuator")
                || uri.equals("/error")
                || uri.equals("/favicon.ico");
    }
}
