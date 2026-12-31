package com.hcl.solid;

import com.hcl.solid.model.OrderReceipt;
import com.hcl.solid.model.OrderRequest;
import com.hcl.solid.notification.NotificationSender;
import com.hcl.solid.repository.InMemoryOrderRepository;
import com.hcl.solid.service.OrderService;
import com.hcl.solid.strategy.BulkOrderDiscountStrategy;
import com.hcl.solid.strategy.NoDiscountStrategy;
import com.hcl.solid.strategy.PercentageDiscountStrategy;
import com.hcl.solid.validation.OrderValidator;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderServiceSolidTest {

    @Test
    void validatorRejectsInvalidOrderBeforePersistenceOrNotification() {
        InMemoryOrderRepository repo = new InMemoryOrderRepository();
        List<OrderReceipt> sent = new ArrayList<>();
        NotificationSender spySender = sent::add;

        OrderService service = new OrderService(
                new OrderValidator(), new NoDiscountStrategy(), repo, spySender);

        assertThrows(IllegalArgumentException.class, () ->
                service.placeOrder(new OrderRequest("ORD-1", "invalid-email", new BigDecimal("100.00"))));

        assertTrue(repo.findByOrderId("ORD-1").isEmpty());
        assertTrue(sent.isEmpty());
    }

    @Test
    void strategiesAreInterchangeableViaConstructorInjection() {
        InMemoryOrderRepository repo = new InMemoryOrderRepository();
        List<OrderReceipt> sent = new ArrayList<>();
        NotificationSender spySender = sent::add;
        OrderValidator validator = new OrderValidator();

        OrderRequest bigOrder = new OrderRequest("ORD-200", "alice@example.com", new BigDecimal("6000.00"));

        // 10% strategy -> discount 600.00, final 5400.00
        OrderService tenPercentService = new OrderService(
                validator, new PercentageDiscountStrategy(), repo, spySender);
        OrderReceipt r1 = tenPercentService.placeOrder(bigOrder);
        assertEquals(new BigDecimal("600.00"), r1.discountApplied());
        assertEquals(new BigDecimal("5400.00"), r1.finalAmount());

        // Bulk tiered strategy (>= 5000 gets 15%) -> discount 900.00, final 5100.00
        OrderService bulkService = new OrderService(
                validator, new BulkOrderDiscountStrategy(), repo, spySender);
        OrderReceipt r2 = bulkService.placeOrder(
                new OrderRequest("ORD-201", "bob@example.com", new BigDecimal("6000.00")));
        assertEquals(new BigDecimal("900.00"), r2.discountApplied());
        assertEquals(new BigDecimal("5100.00"), r2.finalAmount());

        assertEquals(2, sent.size());
        assertTrue(repo.findByOrderId("ORD-200").isPresent());
        assertTrue(repo.findByOrderId("ORD-201").isPresent());
    }
}
