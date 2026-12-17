package com.manuflow.controller;

import com.manuflow.dto.OrderDtos.CreateCustomerOrderRequest;
import com.manuflow.dto.OrderDtos.CreateProductionOrderRequest;
import com.manuflow.dto.OrderDtos.CustomerOrderResponse;
import com.manuflow.dto.OrderDtos.ProductionOrderResponse;
import com.manuflow.dto.OrderDtos.ScheduledOrderItem;
import com.manuflow.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/orders")
    public List<CustomerOrderResponse> listOrders(@RequestParam(required = false) String status) {
        return orderService.listCustomerOrders(status);
    }

    @GetMapping("/orders/{id}")
    public CustomerOrderResponse getOrder(@PathVariable Long id) {
        return orderService.getCustomerOrder(id);
    }

    @PostMapping("/orders")
    public ResponseEntity<CustomerOrderResponse> createOrder(@Valid @RequestBody CreateCustomerOrderRequest request) {
        CustomerOrderResponse created = orderService.createCustomerOrder(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.customerOrderId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/production-orders/{id}")
    public ProductionOrderResponse getProductionOrder(@PathVariable Long id) {
        return orderService.getProductionOrder(id);
    }

    @PostMapping("/production-orders")
    public ResponseEntity<ProductionOrderResponse> createProductionOrder(
            @Valid @RequestBody CreateProductionOrderRequest request) {
        ProductionOrderResponse created = orderService.createProductionOrder(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.productionOrderId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PostMapping("/production-orders/schedule")
    public List<ScheduledOrderItem> schedule(@RequestParam(required = false) String policy) {
        return orderService.scheduleProductionOrders(policy);
    }
}
