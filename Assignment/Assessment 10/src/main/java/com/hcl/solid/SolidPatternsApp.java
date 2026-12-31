package com.hcl.solid;

import com.hcl.solid.model.OrderReceipt;
import com.hcl.solid.model.OrderRequest;
import com.hcl.solid.notification.EmailNotificationSender;
import com.hcl.solid.repository.InMemoryOrderRepository;
import com.hcl.solid.service.OrderService;
import com.hcl.solid.strategy.BulkOrderDiscountStrategy;
import com.hcl.solid.strategy.PercentageDiscountStrategy;
import com.hcl.solid.validation.OrderValidator;
import java.math.BigDecimal;

public class SolidPatternsApp {

    public static void main(String[] args) {
        OrderValidator validator = new OrderValidator();
        InMemoryOrderRepository repository = new InMemoryOrderRepository();
        EmailNotificationSender emailSender = new EmailNotificationSender();

        OrderRequest order = new OrderRequest("ORD-101", "alice@example.com", new BigDecimal("6000.00"));

        // Strategy 1: Flat 10%
        OrderService seasonalService = new OrderService(
                validator, new PercentageDiscountStrategy(), repository, emailSender);
        OrderReceipt r1 = seasonalService.placeOrder(order);
        System.out.println("Receipt 1 (" + r1.strategyUsed() + "): final=" + r1.finalAmount());

        // Strategy 2: Bulk Tiered (15% for >= 5000)
        OrderService bulkService = new OrderService(
                validator, new BulkOrderDiscountStrategy(), repository, emailSender);
        OrderReceipt r2 = bulkService.placeOrder(
                new OrderRequest("ORD-102", "bob@example.com", new BigDecimal("6000.00")));
        System.out.println("Receipt 2 (" + r2.strategyUsed() + "): final=" + r2.finalAmount());
    }
}
