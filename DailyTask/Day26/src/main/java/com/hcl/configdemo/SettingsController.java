package com.hcl.configdemo;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes the active profile and externalized @ConfigurationProperties settings.
 */
@RestController
@RequestMapping("/api/settings")
public class SettingsController {

    private final AppSettingsProperties settings;
    private final Environment environment;

    public SettingsController(AppSettingsProperties settings, Environment environment) {
        this.settings = settings;
        this.environment = environment;
    }

    @GetMapping
    public Map<String, Object> getSettings() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("activeProfiles", environment.getActiveProfiles());
        response.put("environmentName", settings.getEnvironmentName());
        response.put("maxRetries", settings.getMaxRetries());
        response.put("supportEmail", settings.getSupportEmail());
        return response;
    }
}
