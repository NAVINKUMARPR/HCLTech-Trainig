package com.manuflow.repository;

import com.manuflow.model.AuditLog;
import com.manuflow.model.CustomerOrder;
import com.manuflow.model.Dispatch;
import com.manuflow.model.ProductionOrder;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class OrderRepository {

    private final JdbcTemplate jdbc;

    public OrderRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<CustomerOrder> CUSTOMER_ORDER_MAPPER = (rs, rowNum) -> {
        Timestamp ts = rs.getTimestamp("created_at");
        return new CustomerOrder(
                rs.getLong("customer_order_id"),
                rs.getString("customer_reference"),
                rs.getLong("product_id"),
                rs.getInt("ordered_quantity"),
                rs.getDate("order_date").toLocalDate(),
                rs.getDate("due_date").toLocalDate(),
                rs.getString("status"),
                ts != null ? ts.toLocalDateTime() : null
        );
    };

    private static final RowMapper<ProductionOrder> PRODUCTION_ORDER_MAPPER = (rs, rowNum) -> {
        Timestamp ts = rs.getTimestamp("created_at");
        return new ProductionOrder(
                rs.getLong("production_order_id"),
                rs.getLong("customer_order_id"),
                rs.getLong("product_id"),
                rs.getInt("planned_quantity"),
                rs.getInt("approved_overrun_quantity"),
                rs.getInt("priority"),
                rs.getDate("planned_start").toLocalDate(),
                rs.getDate("planned_end").toLocalDate(),
                rs.getString("status"),
                ts != null ? ts.toLocalDateTime() : null
        );
    };

    private static final RowMapper<Dispatch> DISPATCH_MAPPER = (rs, rowNum) -> {
        Timestamp ts = rs.getTimestamp("created_at");
        return new Dispatch(
                rs.getLong("dispatch_id"),
                rs.getLong("customer_order_id"),
                rs.getLong("created_by"),
                rs.getString("delivery_note_number"),
                rs.getDate("dispatch_date").toLocalDate(),
                rs.getInt("dispatched_quantity"),
                rs.getString("carrier_reference"),
                ts != null ? ts.toLocalDateTime() : null
        );
    };

    private static final RowMapper<AuditLog> AUDIT_MAPPER = (rs, rowNum) -> {
        Timestamp ts = rs.getTimestamp("occurred_at");
        return new AuditLog(
                rs.getLong("audit_id"),
                rs.getString("entity_name"),
                rs.getLong("entity_id"),
                rs.getString("action"),
                rs.getLong("actor_user_id"),
                rs.getString("details"),
                ts != null ? ts.toLocalDateTime() : null
        );
    };

    // --- Customer Orders ---

    public List<CustomerOrder> findAllCustomerOrders() {
        return jdbc.query("SELECT * FROM customer_order ORDER BY customer_order_id", CUSTOMER_ORDER_MAPPER);
    }

    public List<CustomerOrder> findCustomerOrdersBetween(LocalDate from, LocalDate to) {
        return jdbc.query(
                "SELECT * FROM customer_order WHERE order_date BETWEEN ? AND ? ORDER BY order_date",
                CUSTOMER_ORDER_MAPPER,
                Date.valueOf(from),
                Date.valueOf(to)
        );
    }

    public Optional<CustomerOrder> findCustomerOrderById(Long id) {
        return jdbc.query("SELECT * FROM customer_order WHERE customer_order_id = ?", CUSTOMER_ORDER_MAPPER, id)
                .stream().findFirst();
    }

    public CustomerOrder insertCustomerOrder(String ref, Long productId, int qty, LocalDate orderDate, LocalDate dueDate) {
        String sql = "INSERT INTO customer_order (customer_reference, product_id, ordered_quantity, order_date, due_date, status) VALUES (?, ?, ?, ?, ?, 'PENDING')";
        long id = JdbcHelper.insertAndReturnId(jdbc, "customer_order_id", con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, ref);
            ps.setLong(2, productId);
            ps.setInt(3, qty);
            ps.setDate(4, Date.valueOf(orderDate));
            ps.setDate(5, Date.valueOf(dueDate));
            return ps;
        });
        return findCustomerOrderById(id).orElseThrow();
    }

    public void updateCustomerOrderStatus(Long id, String status) {
        jdbc.update("UPDATE customer_order SET status = ? WHERE customer_order_id = ?", status, id);
    }

    // --- Production Orders ---

    public List<ProductionOrder> findAllProductionOrders() {
        return jdbc.query("SELECT * FROM production_order ORDER BY production_order_id", PRODUCTION_ORDER_MAPPER);
    }

    public List<ProductionOrder> findProductionOrdersByCustomerOrderId(Long customerOrderId) {
        return jdbc.query(
                "SELECT * FROM production_order WHERE customer_order_id = ? ORDER BY production_order_id",
                PRODUCTION_ORDER_MAPPER,
                customerOrderId
        );
    }

    public Optional<ProductionOrder> findProductionOrderById(Long id) {
        return jdbc.query("SELECT * FROM production_order WHERE production_order_id = ?", PRODUCTION_ORDER_MAPPER, id)
                .stream().findFirst();
    }

    /**
     * Day 23: Pessimistic row lock (SELECT ... FOR UPDATE) inside @Transactional to avoid lost updates.
     */
    public Optional<ProductionOrder> findProductionOrderForUpdate(Long id) {
        return jdbc.query("SELECT * FROM production_order WHERE production_order_id = ? FOR UPDATE", PRODUCTION_ORDER_MAPPER, id)
                .stream().findFirst();
    }

    public int sumPlannedQuantityByCustomerOrderId(Long customerOrderId) {
        Integer sum = jdbc.queryForObject(
                "SELECT COALESCE(SUM(planned_quantity), 0) FROM production_order WHERE customer_order_id = ?",
                Integer.class,
                customerOrderId
        );
        return sum != null ? sum : 0;
    }

    public ProductionOrder insertProductionOrder(Long customerOrderId, Long productId, int plannedQty,
                                                 int overrunQty, int priority, LocalDate start, LocalDate end) {
        String sql = "INSERT INTO production_order (customer_order_id, product_id, planned_quantity, approved_overrun_quantity, priority, planned_start, planned_end, status) VALUES (?, ?, ?, ?, ?, ?, ?, 'PLANNED')";
        long id = JdbcHelper.insertAndReturnId(jdbc, "production_order_id", con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, customerOrderId);
            ps.setLong(2, productId);
            ps.setInt(3, plannedQty);
            ps.setInt(4, overrunQty);
            ps.setInt(5, priority);
            ps.setDate(6, Date.valueOf(start));
            ps.setDate(7, Date.valueOf(end));
            return ps;
        });
        return findProductionOrderById(id).orElseThrow();
    }

    // --- Dispatches ---

    public int sumDispatchedByCustomerOrderId(Long customerOrderId) {
        Integer sum = jdbc.queryForObject(
                "SELECT COALESCE(SUM(dispatched_quantity), 0) FROM dispatch WHERE customer_order_id = ?",
                Integer.class,
                customerOrderId
        );
        return sum != null ? sum : 0;
    }

    public List<Dispatch> findDispatchesByCustomerOrderId(Long customerOrderId) {
        return jdbc.query(
                "SELECT * FROM dispatch WHERE customer_order_id = ? ORDER BY created_at DESC",
                DISPATCH_MAPPER,
                customerOrderId
        );
    }

    public Dispatch insertDispatch(Long customerOrderId, Long createdBy, String dnNumber,
                                   LocalDate dispatchDate, int qty, String carrierRef) {
        String sql = "INSERT INTO dispatch (customer_order_id, created_by, delivery_note_number, dispatch_date, dispatched_quantity, carrier_reference) VALUES (?, ?, ?, ?, ?, ?)";
        long id = JdbcHelper.insertAndReturnId(jdbc, "dispatch_id", con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, customerOrderId);
            ps.setLong(2, createdBy);
            ps.setString(3, dnNumber);
            ps.setDate(4, Date.valueOf(dispatchDate));
            ps.setInt(5, qty);
            ps.setString(6, carrierRef);
            return ps;
        });
        return jdbc.query("SELECT * FROM dispatch WHERE dispatch_id = ?", DISPATCH_MAPPER, id)
                .stream().findFirst().orElseThrow();
    }

    // --- Audit Logs ---

    public void insertAuditLog(String entityName, Long entityId, String action, Long actorUserId, String details) {
        jdbc.update(
                "INSERT INTO audit_log (entity_name, entity_id, action, actor_user_id, details) VALUES (?, ?, ?, ?, ?)",
                entityName, entityId, action, actorUserId, details
        );
    }

    public List<AuditLog> findRecentAuditLogs() {
        return jdbc.query("SELECT * FROM audit_log ORDER BY audit_id DESC LIMIT 50", AUDIT_MAPPER);
    }
}
