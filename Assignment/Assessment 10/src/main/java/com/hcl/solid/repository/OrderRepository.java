package com.hcl.solid.repository;

import com.hcl.solid.model.OrderReceipt;
import java.util.Optional;

/**
 * Repository abstraction decoupling business logic from storage technology.
 */
public interface OrderRepository {

    void save(OrderReceipt receipt);

    Optional<OrderReceipt> findByOrderId(String orderId);
}
