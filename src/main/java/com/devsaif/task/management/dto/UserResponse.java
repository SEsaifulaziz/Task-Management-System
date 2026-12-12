package com.devsaif.task.management.dto;

import com.devsaif.task.management.entity.PlatformRole;

import java.time.LocalDateTime;

public record UserResponse(
        long id,
        String name,
        String email,
        PlatformRole platformRole,
        LocalDateTime createdAt
) {
}
