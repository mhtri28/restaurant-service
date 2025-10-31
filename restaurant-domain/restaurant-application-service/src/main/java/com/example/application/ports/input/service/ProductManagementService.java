package com.example.application.ports.input.service;

import com.example.application.dtos.query.ProductInfo;

import java.util.UUID;

public interface ProductManagementService {

    ProductInfo increaseStock(UUID productId, int quantity);
    ProductInfo decreaseStock(UUID productId, int quantity);
    ProductInfo setStock(UUID productId, int value);
}
