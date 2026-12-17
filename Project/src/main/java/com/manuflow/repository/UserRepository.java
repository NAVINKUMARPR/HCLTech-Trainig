package com.manuflow.repository;

import com.manuflow.model.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Repository
public class UserRepository {

    private final JdbcTemplate jdbc;

    public UserRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<User> USER_MAPPER = (rs, rowNum) -> {
        Timestamp ts = rs.getTimestamp("created_at");
        return new User(
                rs.getLong("user_id"),
                rs.getString("full_name"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getString("role"),
                rs.getBoolean("active"),
                ts != null ? ts.toLocalDateTime() : null
        );
    };

    public List<User> findAll() {
        return jdbc.query("SELECT * FROM app_user ORDER BY user_id", USER_MAPPER);
    }

    public Optional<User> findById(Long id) {
        List<User> rows = jdbc.query("SELECT * FROM app_user WHERE user_id = ?", USER_MAPPER, id);
        return rows.stream().findFirst();
    }

    public Optional<User> findByUsernameIgnoreCase(String username) {
        List<User> rows = jdbc.query(
                "SELECT * FROM app_user WHERE LOWER(username) = LOWER(?)",
                USER_MAPPER,
                username
        );
        return rows.stream().findFirst();
    }

    public User insert(String fullName, String username, String password, String role) {
        String sql = "INSERT INTO app_user (full_name, username, password, role, active) VALUES (?, ?, ?, ?, TRUE)";
        long id = JdbcHelper.insertAndReturnId(jdbc, "user_id", con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, fullName);
            ps.setString(2, username);
            ps.setString(3, password);
            ps.setString(4, role);
            return ps;
        });
        return findById(id).orElseThrow();
    }

    public void updateActive(Long userId, boolean active) {
        jdbc.update("UPDATE app_user SET active = ? WHERE user_id = ?", active, userId);
    }
}
