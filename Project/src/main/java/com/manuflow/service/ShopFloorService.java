package com.manuflow.service;

import com.manuflow.config.AppSettingsProperties;
import com.manuflow.dto.ShopFloorDtos.CreateAllocationRequest;
import com.manuflow.dto.ShopFloorDtos.CreateInspectionRequest;
import com.manuflow.dto.ShopFloorDtos.CreateMaterialConsumptionRequest;
import com.manuflow.dto.ShopFloorDtos.CreateProductionEntryRequest;
import com.manuflow.dto.ShopFloorDtos.UnlockCorrectEntryRequest;
import com.manuflow.exception.BusinessConflictException;
import com.manuflow.exception.ResourceNotFoundException;
import com.manuflow.model.Allocation;
import com.manuflow.model.Inspection;
import com.manuflow.model.Machine;
import com.manuflow.model.Material;
import com.manuflow.model.MaterialConsumption;
import com.manuflow.model.ProductionEntry;
import com.manuflow.model.ProductionOrder;
import com.manuflow.model.Shift;
import com.manuflow.repository.OrderRepository;
import com.manuflow.repository.ShopFloorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Shop-floor execution: allocations, shift production entries, material consumption, and quality inspections.
 */
@Service
public class ShopFloorService {

    private final MasterDataService masterDataService;
    private final OrderRepository orderRepository;
    private final ShopFloorRepository shopFloorRepository;
    private final AppSettingsProperties settings;

    public ShopFloorService(
            MasterDataService masterDataService,
            OrderRepository orderRepository,
            ShopFloorRepository shopFloorRepository,
            AppSettingsProperties settings
    ) {
        this.masterDataService = masterDataService;
        this.orderRepository = orderRepository;
        this.shopFloorRepository = shopFloorRepository;
        this.settings = settings;
    }

    @Transactional
    public Allocation allocateMachine(CreateAllocationRequest request) {
        if (!request.plannedEnd().isAfter(request.plannedStart())) {
            throw new IllegalArgumentException("Planned end must be after planned start");
        }
        Machine machine = masterDataService.getMachine(request.machineId());
        if (!"ACTIVE".equalsIgnoreCase(machine.status())) {
            throw new BusinessConflictException("Machine is not ACTIVE: " + machine.machineCode());
        }
        Shift shift = masterDataService.getShift(request.shiftId());

        ProductionOrder order = orderRepository.findProductionOrderById(request.productionOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Production order not found with id: " + request.productionOrderId()));
        if ("CANCELLED".equalsIgnoreCase(order.status())) {
            throw new BusinessConflictException("Cannot allocate machine to a CANCELLED production order");
        }

        if (shopFloorRepository.hasOverlappingAllocation(machine.machineId(), request.plannedStart(), request.plannedEnd())) {
            throw new BusinessConflictException("Machine " + machine.machineCode() + " is already allocated in that time window");
        }

        Allocation saved = shopFloorRepository.insertAllocation(
                order.productionOrderId(), machine.machineId(), shift.shiftId(), request.plannedStart(), request.plannedEnd()
        );
        orderRepository.insertAuditLog("ALLOCATION", saved.allocationId(), "CREATE", 1L,
                "orderId=" + order.productionOrderId() + ",machine=" + machine.machineCode());
        return saved;
    }

    public List<Allocation> listAllocations() {
        return shopFloorRepository.findAllAllocations();
    }

    /**
     * Day 23: @Transactional + SELECT ... FOR UPDATE prevents concurrent requests from exceeding planned quantity.
     */
    @Transactional
    public ProductionEntry recordProductionEntry(Long shiftId, CreateProductionEntryRequest request) {
        Shift shift = masterDataService.getShift(shiftId);
        Machine machine = masterDataService.getMachine(request.machineId());

        ProductionOrder order = orderRepository.findProductionOrderForUpdate(request.productionOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Production order not found with id: " + request.productionOrderId()));
        if ("CANCELLED".equalsIgnoreCase(order.status())) {
            throw new BusinessConflictException("Cannot record output for CANCELLED production order");
        }

        int entryOverrun = request.approvedOverrunQuantity() != null ? request.approvedOverrunQuantity() : 0;
        int alreadyProduced = shopFloorRepository.sumProducedByProductionOrderId(order.productionOrderId());
        int existingOverruns = shopFloorRepository.sumOverrunByProductionOrderId(order.productionOrderId());

        int allowed = order.plannedQuantity() + order.approvedOverrunQuantity() + existingOverruns + entryOverrun;
        int remaining = allowed - alreadyProduced;
        if (request.producedQuantity() > remaining) {
            throw new BusinessConflictException(
                    "Produced quantity (" + request.producedQuantity() + ") exceeds remaining planned target (" + remaining + ")"
            );
        }

        Long supervisorId = request.supervisorId() != null ? request.supervisorId() : 3L;
        ProductionEntry saved = shopFloorRepository.insertProductionEntry(
                order.productionOrderId(),
                machine.machineId(),
                shift.shiftId(),
                supervisorId,
                request.productionDate(),
                request.producedQuantity(),
                entryOverrun,
                request.shiftClosedAt()
        );

        orderRepository.insertAuditLog("PRODUCTION_ENTRY", saved.productionEntryId(), "CREATE", supervisorId,
                buildEntryAuditText(saved, "initial entry"));
        return saved;
    }

    @Transactional
    public ProductionEntry unlockAndCorrectEntry(Long entryId, UnlockCorrectEntryRequest request) {
        ProductionEntry entry = getEntry(entryId);
        ProductionOrder order = orderRepository.findProductionOrderForUpdate(entry.productionOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Production order not found with id: " + entry.productionOrderId()));

        int newOverrun = request.approvedOverrunQuantity() != null
                ? request.approvedOverrunQuantity()
                : entry.approvedOverrunQuantity();

        List<ProductionEntry> allForOrder = shopFloorRepository.findEntriesByProductionOrderId(order.productionOrderId());
        int otherProduced = allForOrder.stream()
                .filter(e -> !Objects.equals(e.productionEntryId(), entryId))
                .mapToInt(ProductionEntry::producedQuantity)
                .sum();
        int otherOverruns = allForOrder.stream()
                .filter(e -> !Objects.equals(e.productionEntryId(), entryId))
                .mapToInt(ProductionEntry::approvedOverrunQuantity)
                .sum();

        int allowed = order.plannedQuantity() + order.approvedOverrunQuantity() + otherOverruns + newOverrun;
        if (otherProduced + request.producedQuantity() > allowed) {
            throw new BusinessConflictException("Corrected quantity exceeds planned limit (" + allowed + ")");
        }

        boolean keepLocked = request.keepLocked() == null || request.keepLocked();
        ProductionEntry updated = shopFloorRepository.updateProductionEntryCorrection(
                entryId, request.producedQuantity(), newOverrun, keepLocked
        );
        orderRepository.insertAuditLog("PRODUCTION_ENTRY", entryId, "UNLOCK_CORRECT", 1L,
                buildEntryAuditText(updated, request.reason().strip()));
        return updated;
    }

    @Transactional
    public MaterialConsumption recordMaterialConsumption(CreateMaterialConsumptionRequest request) {
        ProductionEntry entry = getEntry(request.productionEntryId());
        if (entry.isEffectivelyLocked(LocalDateTime.now(), settings.getShiftLockHours())) {
            throw new BusinessConflictException("Production entry is locked after " + settings.getShiftLockHours() + " hours");
        }
        Material material = masterDataService.getMaterial(request.materialId());
        MaterialConsumption saved = shopFloorRepository.insertMaterialConsumption(
                entry.productionEntryId(), material.materialId(), request.consumedQuantity()
        );
        orderRepository.insertAuditLog("MATERIAL_CONSUMPTION", saved.consumptionId(), "CREATE", 1L,
                "entryId=" + entry.productionEntryId() + ",material=" + material.materialCode() + ",qty=" + saved.consumedQuantity());
        return saved;
    }

    @Transactional
    public Inspection recordInspection(CreateInspectionRequest request) {
        if (request.acceptedQuantity() + request.rejectedQuantity() != request.inspectedQuantity()) {
            throw new IllegalArgumentException("Accepted + rejected quantity must equal inspected quantity");
        }
        ProductionEntry entry = getEntry(request.productionEntryId());
        int alreadyInspected = shopFloorRepository.sumInspectedByEntryId(entry.productionEntryId());
        int uninspected = entry.producedQuantity() - alreadyInspected;
        if (request.inspectedQuantity() > uninspected) {
            throw new BusinessConflictException(
                    "Inspected quantity (" + request.inspectedQuantity() + ") exceeds uninspected output (" + uninspected + ")"
            );
        }

        Long inspectorId = request.inspectorId() != null ? request.inspectorId() : 4L;
        Inspection saved = shopFloorRepository.insertInspection(
                entry.productionEntryId(),
                inspectorId,
                request.inspectedQuantity(),
                request.acceptedQuantity(),
                request.rejectedQuantity(),
                request.rejectionReason()
        );
        orderRepository.insertAuditLog("INSPECTION", saved.inspectionId(), "CREATE", inspectorId,
                "entryId=" + entry.productionEntryId() + ",accepted=" + saved.acceptedQuantity() + ",rejected=" + saved.rejectedQuantity());
        return saved;
    }

    public List<ProductionEntry> listEntriesByProductionOrder(Long productionOrderId) {
        return shopFloorRepository.findEntriesByProductionOrderId(productionOrderId);
    }

    private ProductionEntry getEntry(Long entryId) {
        return shopFloorRepository.findEntryById(entryId)
                .orElseThrow(() -> new ResourceNotFoundException("Production entry not found with id: " + entryId));
    }

    /**
     * Day 10: StringBuilder for clean string concatenation.
     */
    private String buildEntryAuditText(ProductionEntry e, String note) {
        StringBuilder sb = new StringBuilder();
        sb.append("orderId=").append(e.productionOrderId())
                .append(",produced=").append(e.producedQuantity())
                .append(",overrun=").append(e.approvedOverrunQuantity())
                .append(",locked=").append(e.locked())
                .append(",note=").append(note);
        return sb.toString();
    }
}
