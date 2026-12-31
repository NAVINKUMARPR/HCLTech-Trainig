package com.hcl.solid.service;

import com.hcl.solid.model.OrderReceipt;
import com.hcl.solid.model.OrderRequest;
import com.hcl.solid.notification.NotificationSender;
import com.hcl.solid.repository.OrderRepository;
import com.hcl.solid.strategy.DiscountStrategy;
import com.hcl.solid.validation.OrderValidator;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * Orchestrates order processing while delegating validation, pricing, storage, and email.
 * Depends purely on abstractions injected via constructor (Dependency Inversion Principle).
 */
public class OrderService {

    private final OrderValidator validator;
    private final DiscountStrategy discountStrategy;
    private final OrderRepository orderRepository;
    private final NotificationSender notificationSender;

    public OrderService(
            OrderValidator validator,
            DiscountStrategy discountStrategy,
            OrderRepository orderRepository,
            NotificationSender notificationSender) {
        this.validator = Objects.requireNonNull(validator);
        this.discountStrategy = Objects.requireNonNull(discountStrategy);
        this.orderRepository = Objects.requireNonNull(orderRepository);
        this.notificationSender = Objects.requireNonNull(notificationSender);
    }

    public OrderReceipt placeOrder(OrderRequest request) {
        validator.validate(request);

        BigDecimal discount = discountStrategy.calculateDiscount(request);
        BigDecimal finalAmount = request.amount().subtract(discount).max(BigDecimal.ZERO);

        OrderReceipt receipt = new OrderReceipt(
                request.orderId().trim(),
                request.customerEmail().trim(),
                request.amount(),
                discount,
                finalAmount,
                discountStrategy.strategyName());

        orderRepository.save(receipt);
        notificationSender.sendOrderConfirmation(receipt);
        return receipt;
    }
}
