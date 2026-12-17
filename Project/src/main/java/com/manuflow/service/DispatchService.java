package com.manuflow.service;

import com.manuflow.dto.DashboardDtos.CreateDispatchRequest;
import com.manuflow.dto.DashboardDtos.DispatchResponse;
import com.manuflow.exception.BusinessConflictException;
import com.manuflow.model.CustomerOrder;
import com.manuflow.model.Dispatch;
import com.manuflow.model.Inspection;
import com.manuflow.model.OrderStatus;
import com.manuflow.model.Product;
import com.manuflow.model.ProductionOrder;
import com.manuflow.repository.OrderRepository;
import com.manuflow.repository.ShopFloorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class DispatchService {

    private final OrderService orderService;
    private final MasterDataService masterDataService;
    private final OrderRepository orderRepository;
    private final ShopFloorRepository shopFloorRepository;

    public DispatchService(
            OrderService orderService,
            MasterDataService masterDataService,
            OrderRepository orderRepository,
            ShopFloorRepository shopFloorRepository
    ) {
        this.orderService = orderService;
        this.masterDataService = masterDataService;
        this.orderRepository = orderRepository;
        this.shopFloorRepository = shopFloorRepository;
    }

    @Transactional
    public DispatchResponse createDispatch(CreateDispatchRequest request) {
        CustomerOrder order = orderService.getCustomerOrderEntity(request.customerOrderId());
        List<ProductionOrder> prodOrders = orderRepository.findProductionOrdersByCustomerOrderId(order.customerOrderId());
        if (prodOrders.isEmpty()) {
            throw new BusinessConflictException("No production orders exist for customer order " + order.customerOrderId());
        }

        int totalAccepted = 0;
        for (ProductionOrder po : prodOrders) {
            totalAccepted += shopFloorRepository.findInspectionsByProductionOrderId(po.productionOrderId())
                    .stream().mapToInt(Inspection::acceptedQuantity).sum();
        }

        int alreadyDispatched = orderRepository.sumDispatchedByCustomerOrderId(order.customerOrderId());
        int available = totalAccepted - alreadyDispatched;
        if (request.dispatchedQuantity() > available) {
            throw new BusinessConflictException(
                    "Requested dispatch (" + request.dispatchedQuantity() + ") exceeds available accepted stock (" + Math.max(0, available) + ")"
            );
        }

        LocalDate dispatchDate = request.dispatchDate() != null ? request.dispatchDate() : LocalDate.now();
        String dnNumber = "DN-" + dispatchDate.toString().replace("-", "") + "-"
                + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        Long createdBy = request.createdBy() != null ? request.createdBy() : 2L;

        Dispatch saved = orderRepository.insertDispatch(
                order.customerOrderId(),
                createdBy,
                dnNumber,
                dispatchDate,
                request.dispatchedQuantity(),
                request.carrierReference()
        );

        int totalDispatchedNow = alreadyDispatched + saved.dispatchedQuantity();
        String newStatus = totalDispatchedNow >= order.orderedQuantity()
                ? new OrderStatus.Dispatched().code()
                : new OrderStatus.InProgress().code();
        orderRepository.updateCustomerOrderStatus(order.customerOrderId(), newStatus);

        orderRepository.insertAuditLog("DISPATCH", saved.dispatchId(), "CREATE", createdBy,
                "orderId=" + order.customerOrderId() + ",qty=" + saved.dispatchedQuantity() + ",dn=" + dnNumber);

        Product product = masterDataService.getProduct(order.productId());
        return toResponse(saved, order, product);
    }

    public List<DispatchResponse> listByCustomerOrder(Long customerOrderId) {
        CustomerOrder order = orderService.getCustomerOrderEntity(customerOrderId);
        Product product = masterDataService.getProduct(order.productId());
        return orderRepository.findDispatchesByCustomerOrderId(customerOrderId).stream()
                .map(d -> toResponse(d, order, product))
                .toList();
    }

    private DispatchResponse toResponse(Dispatch d, CustomerOrder order, Product product) {
        StringBuilder note = new StringBuilder();
        note.append("Delivery Note: ").append(d.deliveryNoteNumber())
                .append(" | Customer: ").append(order.customerReference())
                .append(" | Product: ").append(product.productCode()).append(" (").append(product.productName()).append(")")
                .append(" | Qty: ").append(d.dispatchedQuantity()).append(" ").append(product.unitOfMeasure())
                .append(" | Date: ").append(d.dispatchDate());

        return new DispatchResponse(
                d.dispatchId(),
                d.customerOrderId(),
                d.deliveryNoteNumber(),
                d.dispatchDate(),
                d.dispatchedQuantity(),
                d.carrierReference(),
                note.toString()
        );
    }
}
