package com.example.application.handler;

import com.example.application.dtos.query.ProductInfo;
import com.example.application.ports.input.service.ProductManagementService;
import com.example.application.ports.output.repository.ProductRepository;

import java.util.UUID;


public class ProductManagementServiceImpl implements ProductManagementService {

    private final ProductRepository productRepository;

    public ProductManagementServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public ProductInfo increaseStock(UUID productId, int quantity) {
        ProductInfo product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found: " + productId));

        int newStock = product.stock() + quantity;
        ProductInfo updated = productRepository.updateStock(productId, newStock);
        return updated;
    }
    @Override
    public ProductInfo decreaseStock(UUID productId, int quantity) {
        ProductInfo product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found: " + productId));

        if (product.stock() < quantity) {
            throw new RuntimeException(
                    String.format("Insufficient stock. Product: %s, Current: %d, Requested: %d",
                            productId, product.stock(), quantity));
        }
        int newStock = product.stock() - quantity;
        ProductInfo updated = productRepository.updateStock(productId, newStock);
        return updated;
    }

    @Override
    public ProductInfo setStock(UUID productId, int value) {
        ProductInfo product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found: " + productId));
        ProductInfo updated = productRepository.updateStock(productId, value);
        return updated;
    }
}
