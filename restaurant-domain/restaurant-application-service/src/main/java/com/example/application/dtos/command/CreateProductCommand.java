package com.example.application.dtos.command;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Command để tạo sản phẩm mới cho nhà hàng
 */
public record CreateProductCommand(
        UUID id,
        UUID restaurantId,
        String name,
        BigDecimal price,
        Integer stock,
        Boolean available
) {}

