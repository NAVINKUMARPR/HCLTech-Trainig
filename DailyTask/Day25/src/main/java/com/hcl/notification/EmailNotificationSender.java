package com.hcl.notification;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/**
 * Default NotificationSender implementation (marked with @Primary).
 */
@Component("emailSender")
@Primary
public class EmailNotificationSender implements NotificationSender {

    public EmailNotificationSender() {
        System.out.println("[Lifecycle] EmailNotificationSender: constructor called");
    }

    @PostConstruct
    public void init() {
        System.out.println("[Lifecycle] EmailNotificationSender: @PostConstruct init()");
    }

    @Override
    public void send(String recipient, String message) {
        System.out.println("[EMAIL] To: " + recipient + " | Message: " + message);
    }

    @PreDestroy
    public void destroy() {
        System.out.println("[Lifecycle] EmailNotificationSender: @PreDestroy destroy()");
    }
}
