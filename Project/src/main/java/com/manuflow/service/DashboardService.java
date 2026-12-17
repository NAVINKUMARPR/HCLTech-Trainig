package com.manuflow.service;

import com.manuflow.dto.DashboardDtos.MachineOeeSummary;
import com.manuflow.dto.DashboardDtos.OeeDashboardResponse;
import com.manuflow.model.Allocation;
import com.manuflow.model.AuditLog;
import com.manuflow.model.CustomerOrder;
import com.manuflow.model.Inspection;
import com.manuflow.model.Machine;
import com.manuflow.model.ProductionEntry;
import com.manuflow.model.ProductionOrder;
import com.manuflow.repository.MasterDataRepository;
import com.manuflow.repository.OrderRepository;
import com.manuflow.repository.ShopFloorRepository;
import org.springframework.stereotype.Service;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.StringWriter;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * Analytics & OEE Dashboard:
 * - Day 08: Map.merge & TreeMap
 * - Day 09: try-with-resources CSV export
 * - Day 10: StringBuilder
 * - Day 14: Streams & Collectors (groupingBy, partitioningBy, averagingDouble)
 * - Day 16: ExecutorService + CompletableFuture.allOf + exceptionally()
 */
@Service
public class DashboardService {

    private final OrderRepository orderRepository;
    private final MasterDataRepository masterDataRepository;
    private final ShopFloorRepository shopFloorRepository;

    public DashboardService(
            OrderRepository orderRepository,
            MasterDataRepository masterDataRepository,
            ShopFloorRepository shopFloorRepository
    ) {
        this.orderRepository = orderRepository;
        this.masterDataRepository = masterDataRepository;
        this.shopFloorRepository = shopFloorRepository;
    }

    public OeeDashboardResponse getOeeDashboard(LocalDate from, LocalDate to) {
        try (ExecutorService executor = Executors.newFixedThreadPool(3)) {
            CompletableFuture<List<CustomerOrder>> ordersFuture = CompletableFuture
                    .supplyAsync(() -> orderRepository.findCustomerOrdersBetween(from, to), executor)
                    .exceptionally(ex -> List.of());

            CompletableFuture<List<ProductionOrder>> prodOrdersFuture = CompletableFuture
                    .supplyAsync(orderRepository::findAllProductionOrders, executor)
                    .exceptionally(ex -> List.of());

            CompletableFuture<List<MachineOeeSummary>> machinesFuture = CompletableFuture
                    .supplyAsync(() -> buildMachineSummaries(from, to), executor)
                    .exceptionally(ex -> List.of());

            CompletableFuture.allOf(ordersFuture, prodOrdersFuture, machinesFuture).join();

            List<CustomerOrder> orders = ordersFuture.join();
            List<ProductionOrder> prodOrders = prodOrdersFuture.join();
            List<MachineOeeSummary> machines = machinesFuture.join();

            Map<Boolean, List<CustomerOrder>> partitioned = orders.stream()
                    .collect(Collectors.partitioningBy(o ->
                            "COMPLETED".equalsIgnoreCase(o.status()) || "DISPATCHED".equalsIgnoreCase(o.status())
                    ));

            Map<String, Long> ordersByStatus = orders.stream()
                    .collect(Collectors.groupingBy(CustomerOrder::status, Collectors.counting()));

            double avgOrderQty = orders.stream()
                    .collect(Collectors.averagingInt(CustomerOrder::orderedQuantity));

            int totalPlanned = prodOrders.stream().mapToInt(ProductionOrder::plannedQuantity).sum();
            int totalAccepted = machines.stream().mapToInt(MachineOeeSummary::totalAccepted).sum();
            int totalRejected = machines.stream().mapToInt(MachineOeeSummary::totalRejected).sum();
            int totalInspected = totalAccepted + totalRejected;

            double attainment = totalPlanned == 0 ? 0.0 : round2((totalAccepted * 100.0) / totalPlanned);
            String rejectRate = totalInspected == 0
                    ? "not available"
                    : String.format("%.2f%%", (totalRejected * 100.0) / totalInspected);
            double avgOee = machines.stream().collect(Collectors.averagingDouble(MachineOeeSummary::oeePercent));

            return new OeeDashboardResponse(
                    from,
                    to,
                    orders.size(),
                    partitioned.get(true).size(),
                    partitioned.get(false).size(),
                    round2(avgOrderQty),
                    attainment,
                    rejectRate,
                    round2(avgOee),
                    ordersByStatus,
                    machines
            );
        }
    }

    public String exportOeeCsv(LocalDate from, LocalDate to) {
        OeeDashboardResponse dashboard = getOeeDashboard(from, to);
        StringBuilder sb = new StringBuilder();
        try (StringWriter sw = new StringWriter(); BufferedWriter writer = new BufferedWriter(sw)) {
            writer.write("machine_code,machine_name,produced,accepted,rejected,availability_pct,performance_pct,quality_pct,oee_pct");
            writer.newLine();
            for (MachineOeeSummary m : dashboard.machines()) {
                sb.setLength(0);
                sb.append(m.machineCode()).append(',')
                        .append(m.machineName().replace(",", " ")).append(',')
                        .append(m.totalProduced()).append(',')
                        .append(m.totalAccepted()).append(',')
                        .append(m.totalRejected()).append(',')
                        .append(m.availabilityPercent()).append(',')
                        .append(m.performancePercent()).append(',')
                        .append(m.qualityPercent()).append(',')
                        .append(m.oeePercent());
                writer.write(sb.toString());
                writer.newLine();
            }
            writer.flush();
            return sw.toString();
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to build CSV export", ex);
        }
    }

    public List<AuditLog> listAuditLogs() {
        return orderRepository.findRecentAuditLogs();
    }

    private List<MachineOeeSummary> buildMachineSummaries(LocalDate from, LocalDate to) {
        List<Machine> machines = masterDataRepository.findAllMachines();
        List<ProductionEntry> entries = shopFloorRepository.findEntriesBetween(from, to);
        List<Inspection> inspections = shopFloorRepository.findAllInspections();
        List<Allocation> allocations = shopFloorRepository.findAllAllocations();

        Map<Long, ProductionEntry> entryById = new HashMap<>();
        Map<Long, Integer> producedByMachine = new HashMap<>();
        Map<Long, Long> entryCountByMachine = new HashMap<>();
        for (ProductionEntry e : entries) {
            entryById.put(e.productionEntryId(), e);
            producedByMachine.merge(e.machineId(), e.producedQuantity(), Integer::sum);
            entryCountByMachine.merge(e.machineId(), 1L, Long::sum);
        }

        Map<Long, Integer> acceptedByMachine = new HashMap<>();
        Map<Long, Integer> rejectedByMachine = new HashMap<>();
        for (Inspection ins : inspections) {
            ProductionEntry entry = entryById.get(ins.productionEntryId());
            if (entry != null) {
                acceptedByMachine.merge(entry.machineId(), ins.acceptedQuantity(), Integer::sum);
                rejectedByMachine.merge(entry.machineId(), ins.rejectedQuantity(), Integer::sum);
            }
        }

        Map<Long, Long> activeAllocationsByMachine = new HashMap<>();
        for (Allocation alloc : allocations) {
            if ("ACTIVE".equalsIgnoreCase(alloc.status())) {
                activeAllocationsByMachine.merge(alloc.machineId(), 1L, Long::sum);
            }
        }

        Map<String, MachineOeeSummary> sorted = new TreeMap<>();
        for (Machine m : machines) {
            Long id = m.machineId();
            int produced = producedByMachine.getOrDefault(id, 0);
            int accepted = acceptedByMachine.getOrDefault(id, 0);
            int rejected = rejectedByMachine.getOrDefault(id, 0);
            long entryCount = entryCountByMachine.getOrDefault(id, 0L);
            long allocCount = activeAllocationsByMachine.getOrDefault(id, 0L);

            double plannedShifts = Math.max(allocCount, entryCount);
            double availability = plannedShifts == 0.0 ? 0.0 : Math.min(1.0, entryCount / plannedShifts);

            double expectedOutput = m.ratedCapacity().doubleValue() * Math.max(1L, entryCount);
            double performance = (entryCount == 0 || expectedOutput <= 0.0)
                    ? 0.0
                    : Math.min(1.0, produced / expectedOutput);

            int inspected = accepted + rejected;
            double quality = inspected > 0
                    ? (double) accepted / inspected
                    : (produced > 0 ? 1.0 : 0.0);

            double oee = availability * performance * quality;
            sorted.put(m.machineCode(), new MachineOeeSummary(
                    id,
                    m.machineCode(),
                    m.machineName(),
                    produced,
                    accepted,
                    rejected,
                    round2(availability * 100.0),
                    round2(performance * 100.0),
                    round2(quality * 100.0),
                    round2(oee * 100.0)
            ));
        }
        return List.copyOf(sorted.values());
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
