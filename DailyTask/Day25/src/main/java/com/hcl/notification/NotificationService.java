package com.hcl.notification;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

/**
 * Demonstrates constructor injection with @Primary (default) and @Qualifier (explicit choice).
 */
@Service
public class NotificationService {

    private final NotificationSender primarySender;
    private final NotificationSender smsSender;

    public NotificationService(
            NotificationSender primarySender,
            @Qualifier("smsSender") NotificationSender smsSender) {
        this.primarySender = primarySender;
        this.smsSender = smsSender;
        System.out.println("[Lifecycle] NotificationService: constructor injected -> primary="
                + primarySender.getClass().getSimpleName()
                + ", qualified=" + smsSender.getClass().getSimpleName());
    }

    @PostConstruct
    public void init() {
        System.out.println("[Lifecycle] NotificationService: @PostConstruct init()");
    }

    public void notifyByDefault(String recipient, String message) {
        primarySender.send(recipient, message);
    }

    public void notifyBySms(String recipient, String message) {
        smsSender.send(recipient, message);
    }

    @PreDestroy
    public void destroy() {
        System.out.println("[Lifecycle] NotificationService: @PreDestroy destroy()");
    }
}
