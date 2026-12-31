package com.hcl.assessment9.monitoring.logging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * Logs safe application startup diagnostics at INFO level (never logs secrets or env vars).
 */
@Component
public class StartupLogger {

    private static final Logger log = LoggerFactory.getLogger(StartupLogger.class);

    private final Environment environment;
    private final String appName;
    private final String serverPort;
    private final String exposedEndpoints;

    public StartupLogger(
            Environment environment,
            @Value("${spring.application.name:logging-monitoring-demo}") String appName,
            @Value("${server.port:8089}") String serverPort,
            @Value("${management.endpoints.web.exposure.include:health,info,metrics}") String exposedEndpoints
    ) {
        this.environment = environment;
        this.appName = appName;
        this.serverPort = serverPort;
        this.exposedEndpoints = exposedEndpoints;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        String[] activeProfiles = environment.getActiveProfiles();
        String profiles = activeProfiles.length == 0 ? "default" : Arrays.toString(activeProfiles);

        log.info("Application started successfully: name={} profiles={} port={} actuatorEndpoints=[{}]",
                appName, profiles, serverPort, exposedEndpoints);
        log.debug("Diagnostic logging enabled for com.hcl.assessment9 with MDC correlationId propagation");
    }
}
