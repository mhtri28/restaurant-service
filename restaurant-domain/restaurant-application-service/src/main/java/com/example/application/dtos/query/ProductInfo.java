package com.example.application.dtos.query;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * DTO cho thông tin sản phẩm (Query)
 */
public record ProductInfo(
        UUID id,
        String name,
        BigDecimal price,
        Integer stock,
        Boolean available
) {}

