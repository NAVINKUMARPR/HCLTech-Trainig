package com.manuflow.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Day 26: Type-safe externalized settings bound from application-{profile}.properties.
 */
@ConfigurationProperties(prefix = "app.settings")
public class AppSettingsProperties {

    private String environmentName = "Development";
    private int shiftLockHours = 24;
    private String defaultSchedulingPolicy = "EARLIEST_DUE_DATE";
    private String supportEmail = "support@manuflow.local";

    public String getEnvironmentName() {
        return environmentName;
    }

    public void setEnvironmentName(String environmentName) {
        this.environmentName = environmentName;
    }

    public int getShiftLockHours() {
        return shiftLockHours;
    }

    public void setShiftLockHours(int shiftLockHours) {
        this.shiftLockHours = shiftLockHours;
    }

    public String getDefaultSchedulingPolicy() {
        return defaultSchedulingPolicy;
    }

    public void setDefaultSchedulingPolicy(String defaultSchedulingPolicy) {
        this.defaultSchedulingPolicy = defaultSchedulingPolicy;
    }

    public String getSupportEmail() {
        return supportEmail;
    }

    public void setSupportEmail(String supportEmail) {
        this.supportEmail = supportEmail;
    }
}
