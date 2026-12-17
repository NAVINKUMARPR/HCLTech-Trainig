package com.manuflow.controller;

import com.manuflow.config.AppSettingsProperties;
import com.manuflow.dto.MasterDataDtos.MachineRequest;
import com.manuflow.dto.MasterDataDtos.MaterialRequest;
import com.manuflow.dto.MasterDataDtos.ProductRequest;
import com.manuflow.dto.MasterDataDtos.ShiftRequest;
import com.manuflow.model.Machine;
import com.manuflow.model.Material;
import com.manuflow.model.Product;
import com.manuflow.model.Shift;
import com.manuflow.service.MasterDataService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class MasterDataController {

    private final MasterDataService masterDataService;
    private final AppSettingsProperties settings;

    public MasterDataController(MasterDataService masterDataService, AppSettingsProperties settings) {
        this.masterDataService = masterDataService;
        this.settings = settings;
    }

    // --- Settings (Day 26) ---

    @GetMapping("/settings")
    public AppSettingsProperties getSettings() {
        return settings;
    }

    // --- Products ---

    @GetMapping("/products")
    public List<Product> listProducts(@RequestParam(required = false) Boolean active) {
        return masterDataService.listProducts(active);
    }

    @GetMapping("/products/{id}")
    public Product getProduct(@PathVariable Long id) {
        return masterDataService.getProduct(id);
    }

    @PostMapping("/products")
    public ResponseEntity<Product> createProduct(@Valid @RequestBody ProductRequest request) {
        Product created = masterDataService.createProduct(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.productId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/products/{id}")
    public Product updateProduct(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        return masterDataService.updateProduct(id, request);
    }

    @DeleteMapping("/products/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        masterDataService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    // --- Machines ---

    @GetMapping("/machines")
    public List<Machine> listMachines(@RequestParam(required = false) String status) {
        return masterDataService.listMachines(status);
    }

    @PostMapping("/machines")
    public ResponseEntity<Machine> createMachine(@Valid @RequestBody MachineRequest request) {
        Machine created = masterDataService.createMachine(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.machineId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    // --- Shifts ---

    @GetMapping("/shifts")
    public List<Shift> listShifts() {
        return masterDataService.listShifts();
    }

    @PostMapping("/shifts")
    public ResponseEntity<Shift> createShift(@Valid @RequestBody ShiftRequest request) {
        Shift created = masterDataService.createShift(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.shiftId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    // --- Materials ---

    @GetMapping("/materials")
    public List<Material> listMaterials() {
        return masterDataService.listMaterials();
    }

    @PostMapping("/materials")
    public ResponseEntity<Material> createMaterial(@Valid @RequestBody MaterialRequest request) {
        Material created = masterDataService.createMaterial(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.materialId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }
}
