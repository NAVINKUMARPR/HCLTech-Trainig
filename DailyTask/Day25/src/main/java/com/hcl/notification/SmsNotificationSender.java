package com.hcl.notification;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

/**
 * Secondary NotificationSender implementation selected via @Qualifier("smsSender").
 */
@Component("smsSender")
public class SmsNotificationSender implements NotificationSender {

    public SmsNotificationSender() {
        System.out.println("[Lifecycle] SmsNotificationSender: constructor called");
    }

    @PostConstruct
    public void init() {
        System.out.println("[Lifecycle] SmsNotificationSender: @PostConstruct init()");
    }

    @Override
    public void send(String recipient, String message) {
        System.out.println("[SMS]   To: " + recipient + " | Message: " + message);
    }

    @PreDestroy
    public void destroy() {
        System.out.println("[Lifecycle] SmsNotificationSender: @PreDestroy destroy()");
    }
}
