package com.hcl.solid.repository;

import com.hcl.solid.model.OrderReceipt;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryOrderRepository implements OrderRepository {

    private final Map<String, OrderReceipt> store = new ConcurrentHashMap<>();

    @Override
    public void save(OrderReceipt receipt) {
        store.put(receipt.orderId(), receipt);
    }

    @Override
    public Optional<OrderReceipt> findByOrderId(String orderId) {
        return Optional.ofNullable(store.get(orderId));
    }
}
