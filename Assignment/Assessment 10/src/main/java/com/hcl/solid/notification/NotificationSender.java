package com.hcl.solid.notification;

import com.hcl.solid.model.OrderReceipt;

/**
 * Notification abstraction so OrderService never depends on concrete SMTP/SMS clients.
 */
public interface NotificationSender {

    void sendOrderConfirmation(OrderReceipt receipt);
}
