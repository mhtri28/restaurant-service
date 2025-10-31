package com.example.application.handler;

import com.example.application.dtos.query.ProductInfo;
import com.example.application.ports.input.service.ProductManagementService;
import com.example.application.ports.output.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductManagementServiceImpl implements ProductManagementService {

    private final ProductRepository productRepository;

    @Override
    public ProductInfo increaseStock(UUID productId, int quantity) {
        log.info("Increasing stock for product {} by {}", productId, quantity);

        ProductInfo product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found: " + productId));

        int newStock = product.stock() + quantity;
        ProductInfo updated = productRepository.updateStock(productId, newStock);

        log.info("Stock increased. Product: {}, Old: {}, New: {}",
                 productId, product.stock(), updated.stock());

        return updated;
    }

    @Override
    public ProductInfo decreaseStock(UUID productId, int quantity) {
        log.info("Decreasing stock for product {} by {}", productId, quantity);

        ProductInfo product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found: " + productId));

        if (product.stock() < quantity) {
            throw new RuntimeException(
                    String.format("Insufficient stock. Product: %s, Current: %d, Requested: %d",
                            productId, product.stock(), quantity));
        }

        int newStock = product.stock() - quantity;
        ProductInfo updated = productRepository.updateStock(productId, newStock);

        log.info("Stock decreased. Product: {}, Old: {}, New: {}",
                 productId, product.stock(), updated.stock());

        return updated;
    }

    @Override
    public ProductInfo setStock(UUID productId, int value) {
        log.info("Setting stock for product {} to {}", productId, value);

        ProductInfo product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found: " + productId));

        ProductInfo updated = productRepository.updateStock(productId, value);

        log.info("Stock set. Product: {}, Old: {}, New: {}",
                 productId, product.stock(), updated.stock());

        return updated;
    }
}
