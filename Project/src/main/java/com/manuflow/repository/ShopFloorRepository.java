package com.manuflow.repository;

import com.manuflow.model.Allocation;
import com.manuflow.model.Inspection;
import com.manuflow.model.MaterialConsumption;
import com.manuflow.model.ProductionEntry;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class ShopFloorRepository {

    private final JdbcTemplate jdbc;

    public ShopFloorRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Allocation> ALLOCATION_MAPPER = (rs, rowNum) -> new Allocation(
            rs.getLong("allocation_id"),
            rs.getLong("production_order_id"),
            rs.getLong("machine_id"),
            rs.getLong("shift_id"),
            rs.getTimestamp("planned_start").toLocalDateTime(),
            rs.getTimestamp("planned_end").toLocalDateTime(),
            rs.getString("status")
    );

    private static final RowMapper<ProductionEntry> ENTRY_MAPPER = (rs, rowNum) -> {
        Timestamp closed = rs.getTimestamp("shift_closed_at");
        Timestamp created = rs.getTimestamp("created_at");
        return new ProductionEntry(
                rs.getLong("production_entry_id"),
                rs.getLong("production_order_id"),
                rs.getLong("machine_id"),
                rs.getLong("shift_id"),
                rs.getLong("supervisor_id"),
                rs.getDate("production_date").toLocalDate(),
                rs.getInt("produced_quantity"),
                rs.getInt("approved_overrun_quantity"),
                rs.getBoolean("locked"),
                closed != null ? closed.toLocalDateTime() : null,
                created != null ? created.toLocalDateTime() : null
        );
    };

    private static final RowMapper<MaterialConsumption> CONSUMPTION_MAPPER = (rs, rowNum) -> new MaterialConsumption(
            rs.getLong("consumption_id"),
            rs.getLong("production_entry_id"),
            rs.getLong("material_id"),
            rs.getBigDecimal("consumed_quantity")
    );

    private static final RowMapper<Inspection> INSPECTION_MAPPER = (rs, rowNum) -> {
        Timestamp ts = rs.getTimestamp("inspected_at");
        return new Inspection(
                rs.getLong("inspection_id"),
                rs.getLong("production_entry_id"),
                rs.getLong("inspector_id"),
                rs.getInt("inspected_quantity"),
                rs.getInt("accepted_quantity"),
                rs.getInt("rejected_quantity"),
                rs.getString("rejection_reason"),
                ts != null ? ts.toLocalDateTime() : null
        );
    };

    // --- Allocations ---

    public boolean hasOverlappingAllocation(Long machineId, LocalDateTime start, LocalDateTime end) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM allocation WHERE machine_id = ? AND status = 'ACTIVE' AND planned_start < ? AND planned_end > ?",
                Integer.class,
                machineId,
                Timestamp.valueOf(end),
                Timestamp.valueOf(start)
        );
        return count != null && count > 0;
    }

    public Allocation insertAllocation(Long prodOrderId, Long machineId, Long shiftId, LocalDateTime start, LocalDateTime end) {
        String sql = "INSERT INTO allocation (production_order_id, machine_id, shift_id, planned_start, planned_end, status) VALUES (?, ?, ?, ?, ?, 'ACTIVE')";
        long id = JdbcHelper.insertAndReturnId(jdbc, "allocation_id", con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, prodOrderId);
            ps.setLong(2, machineId);
            ps.setLong(3, shiftId);
            ps.setTimestamp(4, Timestamp.valueOf(start));
            ps.setTimestamp(5, Timestamp.valueOf(end));
            return ps;
        });
        return jdbc.query("SELECT * FROM allocation WHERE allocation_id = ?", ALLOCATION_MAPPER, id)
                .stream().findFirst().orElseThrow();
    }

    public List<Allocation> findAllAllocations() {
        return jdbc.query("SELECT * FROM allocation ORDER BY allocation_id", ALLOCATION_MAPPER);
    }

    // --- Production Entries ---

    public Optional<ProductionEntry> findEntryById(Long id) {
        return jdbc.query("SELECT * FROM production_entry WHERE production_entry_id = ?", ENTRY_MAPPER, id)
                .stream().findFirst();
    }

    public List<ProductionEntry> findEntriesByProductionOrderId(Long productionOrderId) {
        return jdbc.query(
                "SELECT * FROM production_entry WHERE production_order_id = ? ORDER BY production_entry_id",
                ENTRY_MAPPER,
                productionOrderId
        );
    }

    public List<ProductionEntry> findEntriesBetween(LocalDate from, LocalDate to) {
        return jdbc.query(
                "SELECT * FROM production_entry WHERE production_date BETWEEN ? AND ?",
                ENTRY_MAPPER,
                Date.valueOf(from),
                Date.valueOf(to)
        );
    }

    public int sumProducedByProductionOrderId(Long productionOrderId) {
        Integer sum = jdbc.queryForObject(
                "SELECT COALESCE(SUM(produced_quantity), 0) FROM production_entry WHERE production_order_id = ?",
                Integer.class,
                productionOrderId
        );
        return sum != null ? sum : 0;
    }

    public int sumOverrunByProductionOrderId(Long productionOrderId) {
        Integer sum = jdbc.queryForObject(
                "SELECT COALESCE(SUM(approved_overrun_quantity), 0) FROM production_entry WHERE production_order_id = ?",
                Integer.class,
                productionOrderId
        );
        return sum != null ? sum : 0;
    }

    public ProductionEntry insertProductionEntry(Long prodOrderId, Long machineId, Long shiftId, Long supervisorId,
                                                 LocalDate date, int producedQty, int overrunQty, LocalDateTime shiftClosedAt) {
        String sql = "INSERT INTO production_entry (production_order_id, machine_id, shift_id, supervisor_id, production_date, produced_quantity, approved_overrun_quantity, locked, shift_closed_at) VALUES (?, ?, ?, ?, ?, ?, ?, FALSE, ?)";
        long id = JdbcHelper.insertAndReturnId(jdbc, "production_entry_id", con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, prodOrderId);
            ps.setLong(2, machineId);
            ps.setLong(3, shiftId);
            ps.setLong(4, supervisorId);
            ps.setDate(5, Date.valueOf(date));
            ps.setInt(6, producedQty);
            ps.setInt(7, overrunQty);
            ps.setTimestamp(8, shiftClosedAt != null ? Timestamp.valueOf(shiftClosedAt) : null);
            return ps;
        });
        return findEntryById(id).orElseThrow();
    }

    public ProductionEntry updateProductionEntryCorrection(Long entryId, int producedQty, int overrunQty, boolean locked) {
        jdbc.update(
                "UPDATE production_entry SET produced_quantity = ?, approved_overrun_quantity = ?, locked = ? WHERE production_entry_id = ?",
                producedQty, overrunQty, locked, entryId
        );
        return findEntryById(entryId).orElseThrow();
    }

    // --- Material Consumption ---

    public MaterialConsumption insertMaterialConsumption(Long entryId, Long materialId, BigDecimal qty) {
        String sql = "INSERT INTO material_consumption (production_entry_id, material_id, consumed_quantity) VALUES (?, ?, ?)";
        long id = JdbcHelper.insertAndReturnId(jdbc, "consumption_id", con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, entryId);
            ps.setLong(2, materialId);
            ps.setBigDecimal(3, qty);
            return ps;
        });
        return jdbc.query("SELECT * FROM material_consumption WHERE consumption_id = ?", CONSUMPTION_MAPPER, id)
                .stream().findFirst().orElseThrow();
    }

    // --- Inspections ---

    public int sumInspectedByEntryId(Long entryId) {
        Integer sum = jdbc.queryForObject(
                "SELECT COALESCE(SUM(inspected_quantity), 0) FROM inspection WHERE production_entry_id = ?",
                Integer.class,
                entryId
        );
        return sum != null ? sum : 0;
    }

    public List<Inspection> findInspectionsByProductionOrderId(Long productionOrderId) {
        String sql = """
                SELECT i.*
                FROM inspection i
                INNER JOIN production_entry pe ON i.production_entry_id = pe.production_entry_id
                WHERE pe.production_order_id = ?
                ORDER BY i.inspection_id
                """;
        return jdbc.query(sql, INSPECTION_MAPPER, productionOrderId);
    }

    public List<Inspection> findAllInspections() {
        return jdbc.query("SELECT * FROM inspection ORDER BY inspection_id", INSPECTION_MAPPER);
    }

    public Inspection insertInspection(Long entryId, Long inspectorId, int inspected, int accepted, int rejected, String reason) {
        String sql = "INSERT INTO inspection (production_entry_id, inspector_id, inspected_quantity, accepted_quantity, rejected_quantity, rejection_reason) VALUES (?, ?, ?, ?, ?, ?)";
        long id = JdbcHelper.insertAndReturnId(jdbc, "inspection_id", con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, entryId);
            ps.setLong(2, inspectorId);
            ps.setInt(3, inspected);
            ps.setInt(4, accepted);
            ps.setInt(5, rejected);
            ps.setString(6, reason);
            return ps;
        });
        return jdbc.query("SELECT * FROM inspection WHERE inspection_id = ?", INSPECTION_MAPPER, id)
                .stream().findFirst().orElseThrow();
    }
}
