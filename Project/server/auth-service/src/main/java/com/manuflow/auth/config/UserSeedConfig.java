package com.manuflow.auth.config;

import com.manuflow.auth.user.AppUser;
import com.manuflow.auth.user.AppUserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class UserSeedConfig {
    @Bean
    public CommandLineRunner seedUsers(AppUserRepository users, PasswordEncoder passwordEncoder) {
        return args -> {
            if (users.count() == 0) {
                users.save(new AppUser("Alex Rivera", "admin", passwordEncoder.encode("Admin@123"), "ADMIN"));
                users.save(new AppUser("Priya Planner", "planner", passwordEncoder.encode("Planner@123"), "PLANNER"));
                users.save(new AppUser("Sam Supervisor", "supervisor", passwordEncoder.encode("Supervisor@123"), "SUPERVISOR"));
                users.save(new AppUser("Quinn Inspector", "inspector", passwordEncoder.encode("Inspector@123"), "INSPECTOR"));
            }
        };
    }
}
