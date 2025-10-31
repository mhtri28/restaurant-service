package com.example.container.rest;


import com.example.application.dtos.command.CreateRestaurantCommand;
import com.example.application.dtos.command.ValidateOrderCommand;
import com.example.application.dtos.query.ProductInfo;
import com.example.application.dtos.response.RestaurantApprovalResponse;
import com.example.application.ports.input.service.ProductManagementService;
import com.example.application.ports.input.service.RestaurantApprovalService;
import com.example.application.ports.input.service.RestaurantManagementService;
import com.example.domain.entity.Restaurant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping(value = "/restaurants")
public class RestaurantController {

    private final RestaurantApprovalService restaurantApprovalService;
    private final ProductManagementService productManagementService;
    private final RestaurantManagementService restaurantManagementService;


    @PostMapping
    public ResponseEntity<Restaurant> createRestaurant(@RequestBody CreateRestaurantCommand command) {
        log.info("Creating new restaurant: {}", command.name());
        Restaurant restaurant = restaurantManagementService.createRestaurant(command);
        return ResponseEntity.ok(restaurant);
    }

    @PostMapping("/products/{productId}/increase-stock")
    public ResponseEntity<ProductInfo> increaseStock(
            @PathVariable(name = "productId") UUID productId,
            @RequestParam(name = "quantity") int quantity) {

        ProductInfo result = productManagementService.increaseStock(productId, quantity);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/products/{productId}/decrease-stock")
    public ResponseEntity<ProductInfo> decreaseStock(
            @PathVariable(name = "productId") UUID productId,
            @RequestParam(name = "quantity") int quantity) {

        ProductInfo result = productManagementService.decreaseStock(productId, quantity);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/products/{productId}/stock")
    public ResponseEntity<ProductInfo> setStock(
            @PathVariable(name = "productId") UUID productId,
            @RequestParam(name = "value") int value) {

        ProductInfo result = productManagementService.setStock(productId, value);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/validate-order")
    public ResponseEntity<RestaurantApprovalResponse> validateOrder(@RequestBody ValidateOrderCommand command) {
        log.info("Testing order validation for restaurantId: {}, orderId: {}",
                 command.restaurantId(), command.orderId());

        RestaurantApprovalResponse response = restaurantApprovalService.validateOrder(command);

        log.info("Validation result - Status: {}, Messages: {}",
                 response.status(), response.failureMessages());

        return ResponseEntity.ok(response);
    }

}
