package com.example.application.handler;

import com.example.application.dtos.command.ValidateOrderCommand;
import com.example.application.dtos.response.RestaurantApprovalResponse;
import com.example.application.ports.input.message.RestaurantApprovalRequestMessageListener;
import com.example.application.ports.input.service.RestaurantApprovalService;
import com.example.application.ports.output.message.RestaurantApprovalMessagePublisher;
import com.example.domain.valueobject.ApprovalStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application Service that handles restaurant approval requests from messages
 * Clean Architecture: This is in the application layer and orchestrates the flow
 */
@Service
@RequiredArgsConstructor
public class RestaurantApprovalRequestMessageHandlerImpl implements RestaurantApprovalRequestMessageListener {

    private final RestaurantApprovalService restaurantApprovalService;
    private final RestaurantApprovalMessagePublisher messagePublisher;

    @Override
    public void validateOrderForApproval(ValidateOrderCommand command) {

        try {
            // Execute the business logic
            RestaurantApprovalResponse response = restaurantApprovalService.validateOrder(command);

            // Publish the result
            if (response.status() == ApprovalStatus.APPROVED) {
                messagePublisher.publishOrderApproved(command.orderId(), command.restaurantId());
            } else {
                messagePublisher.publishOrderRejected(
                        command.orderId(),
                        command.restaurantId(),
                        response.failureMessages()
                );
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to process restaurant approval request", e);
        }
    }
}

