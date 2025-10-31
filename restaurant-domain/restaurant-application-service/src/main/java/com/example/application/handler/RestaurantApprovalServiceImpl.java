package com.example.application.handler;

import com.example.application.dtos.command.ValidateOrderCommand;
import com.example.application.dtos.response.RestaurantApprovalResponse;
import com.example.application.ports.input.service.RestaurantApprovalService;
import com.example.application.ports.output.repository.RestaurantApprovalRepository;
import com.example.application.ports.output.repository.RestaurantRepository;
import com.example.domain.entity.Restaurant;
import com.example.domain.entity.RestaurantApproval;
import com.example.domain.valueobject.OrderId;
import com.example.domain.valueobject.RestaurantId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Application Service that validates orders for restaurant approval
 * Clean Architecture: This is in the application layer and contains use case logic
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RestaurantApprovalServiceImpl implements RestaurantApprovalService {

    private final RestaurantRepository restaurantRepo;
    private final RestaurantApprovalRepository approvalRepo;

    @Override
    public RestaurantApprovalResponse validateOrder(ValidateOrderCommand cmd) {

        log.info("Starting order validation - OrderId: {}, RestaurantId: {}",
                 cmd.orderId(), cmd.restaurantId());

        // 1️⃣ Fetch restaurant from repository
        Restaurant restaurant = restaurantRepo.findById(new RestaurantId(cmd.restaurantId()))
                .orElseThrow(() -> new IllegalStateException("Restaurant not found with ID: " + cmd.restaurantId()));

        // 2️⃣ Validate stock availability for all items with quantities
        Map<UUID, String> stockErrors = restaurantRepo.validateStockAvailability(
                new RestaurantId(cmd.restaurantId()),
                cmd.items()
        );

        boolean itemsOk = stockErrors.isEmpty();
        List<String> failureMessages = new ArrayList<>();

        if (!itemsOk) {
            stockErrors.forEach((productId, error) ->
                    failureMessages.add(String.format("Product %s: %s", productId, error))
            );
        }

        // 3️⃣ Nếu items OK, thử decrease stock TRƯỚC (trong transaction)
        boolean stockReserved = false;
        if (itemsOk) {
            stockReserved = restaurantRepo.decreaseStockForItems(
                    new RestaurantId(cmd.restaurantId()),
                    cmd.items()
            );

            if (!stockReserved) {
                // Decrease stock thất bại (có thể do race condition)
                failureMessages.add("Failed to reserve stock - concurrent order conflict or insufficient stock");
                log.warn("Stock reservation failed for orderId: {}", cmd.orderId());
            }
        }

        // 4️⃣ Tạo approval dựa trên kết quả cuối cùng (sau khi decrease stock)
        boolean finalApprovalStatus = itemsOk && stockReserved;

        RestaurantApproval approval = RestaurantApproval.validateAndCreate(
                restaurant,
                new OrderId(cmd.orderId()),
                cmd.totalPrice(),
                finalApprovalStatus
        );

        // 5️⃣ Add failure messages từ stock validation vào approval
        if (!failureMessages.isEmpty()) {
            approval.getFailureMessages().addAll(failureMessages);
        }

        // 6️⃣ Persist approval decision
        approvalRepo.save(approval);

        log.info("Order validation completed. OrderId: {}, Status: {}, Messages: {}",
                 cmd.orderId(), approval.getStatus(), approval.getFailureMessages());

        return new RestaurantApprovalResponse(
                cmd.orderId(),
                approval.getStatus(),
                approval.getFailureMessages()
        );
    }
}
