package com.hcl.solid.notification;

import com.hcl.solid.model.OrderReceipt;

public class EmailNotificationSender implements NotificationSender {

    @Override
    public void sendOrderConfirmation(OrderReceipt receipt) {
        System.out.println("[EMAIL] Sent receipt for order " + receipt.orderId()
                + " to " + receipt.customerEmail()
                + " | Final amount: " + receipt.finalAmount());
    }
}
