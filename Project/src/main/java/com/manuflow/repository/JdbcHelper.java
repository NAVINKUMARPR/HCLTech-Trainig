package com.manuflow.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import java.util.Map;

/**
 * Small helper to extract generated primary keys cleanly across MySQL and H2.
 */
final class JdbcHelper {

    private JdbcHelper() {}

    static long insertAndReturnId(JdbcTemplate jdbc, String idColumn, PreparedStatementCreator psc) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(psc, keyHolder);

        Map<String, Object> keys = keyHolder.getKeys();
        if (keys != null && keys.size() > 1) {
            for (Map.Entry<String, Object> entry : keys.entrySet()) {
                if (entry.getKey().equalsIgnoreCase(idColumn) && entry.getValue() instanceof Number n) {
                    return n.longValue();
                }
            }
        }
        Number key = keyHolder.getKey();
        if (key == null) {
            throw new IllegalStateException("No generated key returned for column: " + idColumn);
        }
        return key.longValue();
    }
}
