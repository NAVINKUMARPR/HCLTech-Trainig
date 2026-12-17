package com.hcl.configdemo;

import java.util.Arrays;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;

@SpringBootApplication
@EnableConfigurationProperties(AppSettingsProperties.class)
public class ConfigProfilesApplication {

    public static void main(String[] args) {
        SpringApplication.run(ConfigProfilesApplication.class, args);
    }

    @Bean
    CommandLineRunner logLoadedSettings(AppSettingsProperties settings, Environment environment) {
        return args -> {
            System.out.println("=== Loaded Configuration ===");
            System.out.println("Active Profiles  : " + Arrays.toString(environment.getActiveProfiles()));
            System.out.println("environmentName  : " + settings.getEnvironmentName());
            System.out.println("maxRetries       : " + settings.getMaxRetries());
            System.out.println("supportEmail     : " + settings.getSupportEmail());
            System.out.println("============================");
        };
    }
}
