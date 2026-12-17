package com.manuflow.repository;

import com.manuflow.model.Machine;
import com.manuflow.model.Material;
import com.manuflow.model.Product;
import com.manuflow.model.Shift;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public class MasterDataRepository {

    private final JdbcTemplate jdbc;

    public MasterDataRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Product> PRODUCT_MAPPER = (rs, rowNum) -> {
        Timestamp ts = rs.getTimestamp("created_at");
        return new Product(
                rs.getLong("product_id"),
                rs.getString("product_code"),
                rs.getString("product_name"),
                rs.getString("unit_of_measure"),
                rs.getBoolean("active"),
                ts != null ? ts.toLocalDateTime() : null
        );
    };

    private static final RowMapper<Machine> MACHINE_MAPPER = (rs, rowNum) -> {
        Timestamp ts = rs.getTimestamp("created_at");
        return new Machine(
                rs.getLong("machine_id"),
                rs.getString("machine_code"),
                rs.getString("machine_name"),
                rs.getString("status"),
                rs.getBigDecimal("rated_capacity"),
                ts != null ? ts.toLocalDateTime() : null
        );
    };

    private static final RowMapper<Shift> SHIFT_MAPPER = (rs, rowNum) -> new Shift(
            rs.getLong("shift_id"),
            rs.getString("shift_name"),
            rs.getTime("start_time").toLocalTime(),
            rs.getTime("end_time").toLocalTime()
    );

    private static final RowMapper<Material> MATERIAL_MAPPER = (rs, rowNum) -> new Material(
            rs.getLong("material_id"),
            rs.getString("material_code"),
            rs.getString("material_name"),
            rs.getString("unit_of_measure")
    );

    // --- Products ---

    public List<Product> findAllProducts() {
        return jdbc.query("SELECT * FROM product ORDER BY product_id", PRODUCT_MAPPER);
    }

    public Optional<Product> findProductById(Long id) {
        return jdbc.query("SELECT * FROM product WHERE product_id = ?", PRODUCT_MAPPER, id).stream().findFirst();
    }

    public Optional<Product> findProductByCode(String code) {
        return jdbc.query("SELECT * FROM product WHERE UPPER(product_code) = UPPER(?)", PRODUCT_MAPPER, code)
                .stream().findFirst();
    }

    public Product insertProduct(String code, String name, String uom, boolean active) {
        String sql = "INSERT INTO product (product_code, product_name, unit_of_measure, active) VALUES (?, ?, ?, ?)";
        long id = JdbcHelper.insertAndReturnId(jdbc, "product_id", con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, code);
            ps.setString(2, name);
            ps.setString(3, uom);
            ps.setBoolean(4, active);
            return ps;
        });
        return findProductById(id).orElseThrow();
    }

    public Product updateProduct(Long id, String code, String name, String uom, boolean active) {
        jdbc.update(
                "UPDATE product SET product_code = ?, product_name = ?, unit_of_measure = ?, active = ? WHERE product_id = ?",
                code, name, uom, active, id
        );
        return findProductById(id).orElseThrow();
    }

    public int deleteProduct(Long id) {
        return jdbc.update("DELETE FROM product WHERE product_id = ?", id);
    }

    // --- Machines ---

    public List<Machine> findAllMachines() {
        return jdbc.query("SELECT * FROM machine ORDER BY machine_code", MACHINE_MAPPER);
    }

    public Optional<Machine> findMachineById(Long id) {
        return jdbc.query("SELECT * FROM machine WHERE machine_id = ?", MACHINE_MAPPER, id).stream().findFirst();
    }

    public Optional<Machine> findMachineByCode(String code) {
        return jdbc.query("SELECT * FROM machine WHERE UPPER(machine_code) = UPPER(?)", MACHINE_MAPPER, code)
                .stream().findFirst();
    }

    public Machine insertMachine(String code, String name, String status, BigDecimal capacity) {
        String sql = "INSERT INTO machine (machine_code, machine_name, status, rated_capacity) VALUES (?, ?, ?, ?)";
        long id = JdbcHelper.insertAndReturnId(jdbc, "machine_id", con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, code);
            ps.setString(2, name);
            ps.setString(3, status);
            ps.setBigDecimal(4, capacity);
            return ps;
        });
        return findMachineById(id).orElseThrow();
    }

    // --- Shifts ---

    public List<Shift> findAllShifts() {
        return jdbc.query("SELECT * FROM shift ORDER BY start_time", SHIFT_MAPPER);
    }

    public Optional<Shift> findShiftById(Long id) {
        return jdbc.query("SELECT * FROM shift WHERE shift_id = ?", SHIFT_MAPPER, id).stream().findFirst();
    }

    public Optional<Shift> findShiftByName(String name) {
        return jdbc.query("SELECT * FROM shift WHERE LOWER(shift_name) = LOWER(?)", SHIFT_MAPPER, name)
                .stream().findFirst();
    }

    public Shift insertShift(String name, LocalTime startTime, LocalTime endTime) {
        String sql = "INSERT INTO shift (shift_name, start_time, end_time) VALUES (?, ?, ?)";
        long id = JdbcHelper.insertAndReturnId(jdbc, "shift_id", con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, name);
            ps.setTime(2, Time.valueOf(startTime));
            ps.setTime(3, Time.valueOf(endTime));
            return ps;
        });
        return findShiftById(id).orElseThrow();
    }

    // --- Materials ---

    public List<Material> findAllMaterials() {
        return jdbc.query("SELECT * FROM material ORDER BY material_code", MATERIAL_MAPPER);
    }

    public Optional<Material> findMaterialById(Long id) {
        return jdbc.query("SELECT * FROM material WHERE material_id = ?", MATERIAL_MAPPER, id).stream().findFirst();
    }

    public Optional<Material> findMaterialByCode(String code) {
        return jdbc.query("SELECT * FROM material WHERE UPPER(material_code) = UPPER(?)", MATERIAL_MAPPER, code)
                .stream().findFirst();
    }

    public Material insertMaterial(String code, String name, String uom) {
        String sql = "INSERT INTO material (material_code, material_name, unit_of_measure) VALUES (?, ?, ?)";
        long id = JdbcHelper.insertAndReturnId(jdbc, "material_id", con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, code);
            ps.setString(2, name);
            ps.setString(3, uom);
            return ps;
        });
        return findMaterialById(id).orElseThrow();
    }
}
