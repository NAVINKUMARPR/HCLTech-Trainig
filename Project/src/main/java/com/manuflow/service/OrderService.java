package com.manuflow.service;

import com.manuflow.config.AppSettingsProperties;
import com.manuflow.dto.OrderDtos.CreateCustomerOrderRequest;
import com.manuflow.dto.OrderDtos.CreateProductionOrderRequest;
import com.manuflow.dto.OrderDtos.CustomerOrderResponse;
import com.manuflow.dto.OrderDtos.ProductionOrderResponse;
import com.manuflow.dto.OrderDtos.ScheduledOrderItem;
import com.manuflow.exception.BusinessConflictException;
import com.manuflow.exception.ResourceNotFoundException;
import com.manuflow.model.CustomerOrder;
import com.manuflow.model.Inspection;
import com.manuflow.model.OrderStatus;
import com.manuflow.model.Product;
import com.manuflow.model.ProductionOrder;
import com.manuflow.repository.OrderRepository;
import com.manuflow.repository.ShopFloorRepository;
import com.manuflow.strategy.SchedulingStrategy;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Customer orders, production planning, and scheduling.
 * Day 25: Demonstrates @Primary (defaultStrategy) and @Qualifier("priorityScheduler") constructor injection.
 */
@Service
public class OrderService {

    private final MasterDataService masterDataService;
    private final OrderRepository orderRepository;
    private final ShopFloorRepository shopFloorRepository;
    private final SchedulingStrategy defaultStrategy;
    private final SchedulingStrategy priorityStrategy;
    private final AppSettingsProperties settings;

    public OrderService(
            MasterDataService masterDataService,
            OrderRepository orderRepository,
            ShopFloorRepository shopFloorRepository,
            SchedulingStrategy defaultStrategy,
            @Qualifier("priorityScheduler") SchedulingStrategy priorityStrategy,
            AppSettingsProperties settings
    ) {
        this.masterDataService = masterDataService;
        this.orderRepository = orderRepository;
        this.shopFloorRepository = shopFloorRepository;
        this.defaultStrategy = defaultStrategy;
        this.priorityStrategy = priorityStrategy;
        this.settings = settings;
    }

    @Transactional
    public CustomerOrderResponse createCustomerOrder(CreateCustomerOrderRequest request) {
        if (request.dueDate().isBefore(request.orderDate())) {
            throw new IllegalArgumentException("Due date must not be before order date");
        }
        Product product = masterDataService.getProduct(request.productId());
        if (!product.active()) {
            throw new BusinessConflictException("Product is inactive: " + product.productCode());
        }

        CustomerOrder saved = orderRepository.insertCustomerOrder(
                request.customerReference().strip(),
                product.productId(),
                request.orderedQuantity(),
                request.orderDate(),
                request.dueDate()
        );
        orderRepository.insertAuditLog("CUSTOMER_ORDER", saved.customerOrderId(), "CREATE", 1L,
                "ref=" + saved.customerReference() + ",qty=" + saved.orderedQuantity());
        return toCustomerOrderResponse(saved, product);
    }

    public List<CustomerOrderResponse> listCustomerOrders(String status) {
        return orderRepository.findAllCustomerOrders().stream()
                .filter(o -> status == null || status.isBlank() || o.status().equalsIgnoreCase(status.strip()))
                .map(o -> toCustomerOrderResponse(o, masterDataService.getProduct(o.productId())))
                .toList();
    }

    public CustomerOrderResponse getCustomerOrder(Long id) {
        CustomerOrder order = getCustomerOrderEntity(id);
        return toCustomerOrderResponse(order, masterDataService.getProduct(order.productId()));
    }

    public CustomerOrder getCustomerOrderEntity(Long id) {
        return orderRepository.findCustomerOrderById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer order not found with id: " + id));
    }

    @Transactional
    public ProductionOrderResponse createProductionOrder(CreateProductionOrderRequest request) {
        if (request.plannedEnd().isBefore(request.plannedStart())) {
            throw new IllegalArgumentException("Planned end date must not be before planned start date");
        }
        CustomerOrder customerOrder = getCustomerOrderEntity(request.customerOrderId());
        if ("CANCELLED".equalsIgnoreCase(customerOrder.status())) {
            throw new BusinessConflictException("Cannot create production order for CANCELLED customer order");
        }

        int alreadyPlanned = orderRepository.sumPlannedQuantityByCustomerOrderId(customerOrder.customerOrderId());
        if (alreadyPlanned + request.plannedQuantity() > customerOrder.orderedQuantity()) {
            throw new BusinessConflictException("Total planned quantity exceeds customer ordered quantity (" + customerOrder.orderedQuantity() + ")");
        }

        int overrun = request.approvedOverrunQuantity() != null ? request.approvedOverrunQuantity() : 0;
        int priority = request.priority() != null ? request.priority() : 5;

        ProductionOrder saved = orderRepository.insertProductionOrder(
                customerOrder.customerOrderId(),
                customerOrder.productId(),
                request.plannedQuantity(),
                overrun,
                priority,
                request.plannedStart(),
                request.plannedEnd()
        );

        if ("PENDING".equalsIgnoreCase(customerOrder.status())) {
            orderRepository.updateCustomerOrderStatus(customerOrder.customerOrderId(), new OrderStatus.Planned().code());
        }

        orderRepository.insertAuditLog("PRODUCTION_ORDER", saved.productionOrderId(), "CREATE", 1L,
                "customerOrderId=" + customerOrder.customerOrderId() + ",planned=" + saved.plannedQuantity());
        return toProductionOrderResponse(saved);
    }

    public ProductionOrderResponse getProductionOrder(Long id) {
        ProductionOrder po = orderRepository.findProductionOrderById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Production order not found with id: " + id));
        return toProductionOrderResponse(po);
    }

    public List<ScheduledOrderItem> scheduleProductionOrders(String policy) {
        String effective = (policy == null || policy.isBlank())
                ? settings.getDefaultSchedulingPolicy()
                : policy.strip().toUpperCase();

        SchedulingStrategy strategy = switch (effective) {
            case "EARLIEST_DUE_DATE" -> defaultStrategy;
            case "PRIORITY" -> priorityStrategy;
            default -> throw new IllegalArgumentException("Unsupported scheduling policy: " + effective + ". Use EARLIEST_DUE_DATE or PRIORITY");
        };

        List<ProductionOrder> active = orderRepository.findAllProductionOrders().stream()
                .filter(po -> !"CANCELLED".equalsIgnoreCase(po.status()))
                .toList();
        return strategy.schedule(active);
    }

    public CustomerOrderResponse toCustomerOrderResponse(CustomerOrder order, Product product) {
        List<ProductionOrder> prodOrders = orderRepository.findProductionOrdersByCustomerOrderId(order.customerOrderId());
        int planned = prodOrders.stream().mapToInt(ProductionOrder::plannedQuantity).sum();
        int produced = 0;
        int inspected = 0;
        int accepted = 0;
        int rejected = 0;

        for (ProductionOrder po : prodOrders) {
            produced += shopFloorRepository.sumProducedByProductionOrderId(po.productionOrderId());
            List<Inspection> inspections = shopFloorRepository.findInspectionsByProductionOrderId(po.productionOrderId());
            inspected += inspections.stream().mapToInt(Inspection::inspectedQuantity).sum();
            accepted += inspections.stream().mapToInt(Inspection::acceptedQuantity).sum();
            rejected += inspections.stream().mapToInt(Inspection::rejectedQuantity).sum();
        }

        int dispatched = orderRepository.sumDispatchedByCustomerOrderId(order.customerOrderId());
        int available = Math.max(0, accepted - dispatched);
        double completionPct = order.orderedQuantity() == 0 ? 0.0 : round2((accepted * 100.0) / order.orderedQuantity());
        String rejectRate = inspected == 0 ? "not available" : String.format("%.2f%%", (rejected * 100.0) / inspected);

        return new CustomerOrderResponse(
                order.customerOrderId(),
                order.customerReference(),
                product.productId(),
                product.productCode(),
                product.productName(),
                order.orderedQuantity(),
                planned,
                produced,
                accepted,
                rejected,
                dispatched,
                available,
                completionPct,
                rejectRate,
                order.orderDate(),
                order.dueDate(),
                order.status()
        );
    }

    private ProductionOrderResponse toProductionOrderResponse(ProductionOrder po) {
        int produced = shopFloorRepository.sumProducedByProductionOrderId(po.productionOrderId());
        List<Inspection> inspections = shopFloorRepository.findInspectionsByProductionOrderId(po.productionOrderId());
        int accepted = inspections.stream().mapToInt(Inspection::acceptedQuantity).sum();
        int rejected = inspections.stream().mapToInt(Inspection::rejectedQuantity).sum();
        double attainment = po.plannedQuantity() == 0 ? 0.0 : round2((accepted * 100.0) / po.plannedQuantity());

        return new ProductionOrderResponse(
                po.productionOrderId(),
                po.customerOrderId(),
                po.productId(),
                po.plannedQuantity(),
                po.approvedOverrunQuantity(),
                po.priority(),
                po.plannedStart(),
                po.plannedEnd(),
                po.status(),
                produced,
                accepted,
                rejected,
                attainment
        );
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
