package com.hcl.assessment9.monitoring.monitoring;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

/**
 * Example custom health indicator exposed via /actuator/health for readiness monitoring.
 */
@Component
public class OrderServiceHealthIndicator implements HealthIndicator {

    @Override
    public Health health() {
        return Health.up()
                .withDetail("service", "order-lookup")
                .withDetail("status", "accepting-requests")
                .build();
    }
}
