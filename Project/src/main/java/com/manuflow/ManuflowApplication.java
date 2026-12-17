package com.manuflow;

import com.manuflow.config.AppSettingsProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableConfigurationProperties(AppSettingsProperties.class)
public class ManuflowApplication {

    private static final Logger log = LoggerFactory.getLogger(ManuflowApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(ManuflowApplication.class, args);
    }

    @Bean
    CommandLineRunner logStartupSettings(AppSettingsProperties settings) {
        return args -> log.info(
                "Manuflow started [env={}, shiftLockHours={}, defaultPolicy={}]",
                settings.getEnvironmentName(),
                settings.getShiftLockHours(),
                settings.getDefaultSchedulingPolicy()
        );
    }
}
