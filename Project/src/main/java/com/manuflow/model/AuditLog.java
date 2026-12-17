package com.manuflow.model;

import java.time.LocalDateTime;

public record AuditLog(
        Long auditId,
        String entityName,
        Long entityId,
        String action,
        Long actorUserId,
        String details,
        LocalDateTime occurredAt
) {}
