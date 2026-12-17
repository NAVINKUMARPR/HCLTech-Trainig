package com.manuflow.service;

import com.manuflow.dto.MasterDataDtos.MachineRequest;
import com.manuflow.dto.MasterDataDtos.MaterialRequest;
import com.manuflow.dto.MasterDataDtos.ProductRequest;
import com.manuflow.dto.MasterDataDtos.ShiftRequest;
import com.manuflow.exception.DuplicateResourceException;
import com.manuflow.exception.ResourceNotFoundException;
import com.manuflow.model.Machine;
import com.manuflow.model.Material;
import com.manuflow.model.Product;
import com.manuflow.model.Shift;
import com.manuflow.repository.MasterDataRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MasterDataService {

    private final MasterDataRepository repository;

    public MasterDataService(MasterDataRepository repository) {
        this.repository = repository;
    }

    // --- Products ---

    public List<Product> listProducts(Boolean active) {
        return repository.findAllProducts().stream()
                .filter(p -> active == null || p.active() == active)
                .toList();
    }

    public Product getProduct(Long id) {
        return repository.findProductById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
    }

    public Product createProduct(ProductRequest request) {
        String code = request.productCode().strip().toUpperCase();
        if (repository.findProductByCode(code).isPresent()) {
            throw new DuplicateResourceException("Product code already exists: " + code);
        }
        boolean active = request.active() == null || request.active();
        return repository.insertProduct(code, request.productName().strip(), request.unitOfMeasure().strip(), active);
    }

    public Product updateProduct(Long id, ProductRequest request) {
        getProduct(id);
        String code = request.productCode().strip().toUpperCase();
        repository.findProductByCode(code).ifPresent(existing -> {
            if (!existing.productId().equals(id)) {
                throw new DuplicateResourceException("Product code already exists: " + code);
            }
        });
        boolean active = request.active() == null || request.active();
        return repository.updateProduct(id, code, request.productName().strip(), request.unitOfMeasure().strip(), active);
    }

    public void deleteProduct(Long id) {
        if (repository.deleteProduct(id) == 0) {
            throw new ResourceNotFoundException("Product not found with id: " + id);
        }
    }

    // --- Machines ---

    public List<Machine> listMachines(String status) {
        return repository.findAllMachines().stream()
                .filter(m -> status == null || status.isBlank() || m.status().equalsIgnoreCase(status.strip()))
                .toList();
    }

    public Machine getMachine(Long id) {
        return repository.findMachineById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Machine not found with id: " + id));
    }

    public Machine createMachine(MachineRequest request) {
        String code = request.machineCode().strip().toUpperCase();
        if (repository.findMachineByCode(code).isPresent()) {
            throw new DuplicateResourceException("Machine code already exists: " + code);
        }
        String status = (request.status() == null || request.status().isBlank())
                ? "ACTIVE"
                : request.status().strip().toUpperCase();
        return repository.insertMachine(code, request.machineName().strip(), status, request.ratedCapacity());
    }

    // --- Shifts ---

    public List<Shift> listShifts() {
        return repository.findAllShifts();
    }

    public Shift getShift(Long id) {
        return repository.findShiftById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shift not found with id: " + id));
    }

    public Shift createShift(ShiftRequest request) {
        String name = request.shiftName().strip();
        if (repository.findShiftByName(name).isPresent()) {
            throw new DuplicateResourceException("Shift already exists: " + name);
        }
        return repository.insertShift(name, request.startTime(), request.endTime());
    }

    // --- Materials ---

    public List<Material> listMaterials() {
        return repository.findAllMaterials();
    }

    public Material getMaterial(Long id) {
        return repository.findMaterialById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Material not found with id: " + id));
    }

    public Material createMaterial(MaterialRequest request) {
        String code = request.materialCode().strip().toUpperCase();
        if (repository.findMaterialByCode(code).isPresent()) {
            throw new DuplicateResourceException("Material code already exists: " + code);
        }
        return repository.insertMaterial(code, request.materialName().strip(), request.unitOfMeasure().strip());
    }
}
