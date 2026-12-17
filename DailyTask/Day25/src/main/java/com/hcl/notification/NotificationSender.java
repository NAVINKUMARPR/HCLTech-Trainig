package com.hcl.notification;

/**
 * Common abstraction for sending notifications.
 */
public interface NotificationSender {
    void send(String recipient, String message);
}
