package com.example.application.dtos.command;

import java.util.UUID;

/**
 * Command để tạo nhà hàng mới
 */
public record CreateRestaurantCommand(
        UUID id,
        String name,
        boolean isActive
) {}

