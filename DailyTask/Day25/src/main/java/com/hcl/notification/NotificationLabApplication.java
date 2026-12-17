package com.hcl.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class NotificationLabApplication {

    public static void main(String[] args) {
        System.out.println("=== 1. Starting Spring Container (Bean Creation & Lifecycle) ===");
        ConfigurableApplicationContext context = SpringApplication.run(NotificationLabApplication.class, args);

        System.out.println("\n=== 2. Constructor Injection: @Primary vs @Qualifier ===");
        NotificationService notificationService = context.getBean(NotificationService.class);
        notificationService.notifyByDefault("alice@example.com", "Order #101 confirmed via @Primary (Email)");
        notificationService.notifyBySms("+91-9876543210", "OTP 482910 sent via @Qualifier(\"smsSender\")");

        System.out.println("\n=== 3. Bean Scopes: Singleton vs Prototype (Identity Hash Codes) ===");
        SingletonTracker s1 = context.getBean(SingletonTracker.class);
        SingletonTracker s2 = context.getBean(SingletonTracker.class);
        int s1Hash = System.identityHashCode(s1);
        int s2Hash = System.identityHashCode(s2);
        System.out.println("Singleton 1 identityHashCode : " + s1Hash);
        System.out.println("Singleton 2 identityHashCode : " + s2Hash);
        System.out.println("Same singleton instance?     : " + (s1 == s2 && s1Hash == s2Hash));

        System.out.println();
        PrototypeTracker p1 = context.getBean(PrototypeTracker.class);
        PrototypeTracker p2 = context.getBean(PrototypeTracker.class);
        int p1Hash = System.identityHashCode(p1);
        int p2Hash = System.identityHashCode(p2);
        System.out.println("Prototype 1 identityHashCode : " + p1Hash);
        System.out.println("Prototype 2 identityHashCode : " + p2Hash);
        System.out.println("Same prototype instance?     : " + (p1 == p2));

        System.out.println("\n=== 4. Closing Spring Container (@PreDestroy Lifecycle) ===");
        context.close();
    }
}
