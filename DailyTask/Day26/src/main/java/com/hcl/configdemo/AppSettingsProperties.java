package com.hcl.configdemo;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Externalizes 3 application settings under the "app.settings" prefix.
 */
@ConfigurationProperties(prefix = "app.settings")
public class AppSettingsProperties {

    private String environmentName;
    private int maxRetries;
    private String supportEmail;

    public String getEnvironmentName() {
        return environmentName;
    }

    public void setEnvironmentName(String environmentName) {
        this.environmentName = environmentName;
    }

    public int getMaxRetries() {
        return maxRetries;
    }

    public void setMaxRetries(int maxRetries) {
        this.maxRetries = maxRetries;
    }

    public String getSupportEmail() {
        return supportEmail;
    }

    public void setSupportEmail(String supportEmail) {
        this.supportEmail = supportEmail;
    }
}
