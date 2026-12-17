package com.manuflow.controller;

import com.manuflow.dto.ShopFloorDtos.CreateAllocationRequest;
import com.manuflow.dto.ShopFloorDtos.CreateInspectionRequest;
import com.manuflow.dto.ShopFloorDtos.CreateMaterialConsumptionRequest;
import com.manuflow.dto.ShopFloorDtos.CreateProductionEntryRequest;
import com.manuflow.dto.ShopFloorDtos.UnlockCorrectEntryRequest;
import com.manuflow.model.Allocation;
import com.manuflow.model.Inspection;
import com.manuflow.model.MaterialConsumption;
import com.manuflow.model.ProductionEntry;
import com.manuflow.service.ShopFloorService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class ShopFloorController {

    private final ShopFloorService shopFloorService;

    public ShopFloorController(ShopFloorService shopFloorService) {
        this.shopFloorService = shopFloorService;
    }

    @GetMapping("/allocations")
    public List<Allocation> listAllocations() {
        return shopFloorService.listAllocations();
    }

    @PostMapping("/allocations")
    public ResponseEntity<Allocation> allocateMachine(@Valid @RequestBody CreateAllocationRequest request) {
        Allocation created = shopFloorService.allocateMachine(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.allocationId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/production-orders/{productionOrderId}/entries")
    public List<ProductionEntry> listEntries(@PathVariable Long productionOrderId) {
        return shopFloorService.listEntriesByProductionOrder(productionOrderId);
    }

    @PostMapping("/shifts/{shiftId}/entries")
    public ResponseEntity<ProductionEntry> recordEntry(
            @PathVariable Long shiftId,
            @Valid @RequestBody CreateProductionEntryRequest request) {
        ProductionEntry created = shopFloorService.recordProductionEntry(shiftId, request);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/v1/entries/{id}")
                .buildAndExpand(created.productionEntryId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PostMapping("/entries/{entryId}/unlock-correct")
    public ProductionEntry unlockAndCorrect(
            @PathVariable Long entryId,
            @Valid @RequestBody UnlockCorrectEntryRequest request) {
        return shopFloorService.unlockAndCorrectEntry(entryId, request);
    }

    @PostMapping("/material-consumptions")
    public ResponseEntity<MaterialConsumption> recordConsumption(
            @Valid @RequestBody CreateMaterialConsumptionRequest request) {
        MaterialConsumption created = shopFloorService.recordMaterialConsumption(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.consumptionId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PostMapping("/inspections")
    public ResponseEntity<Inspection> recordInspection(@Valid @RequestBody CreateInspectionRequest request) {
        Inspection created = shopFloorService.recordInspection(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.inspectionId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }
}
