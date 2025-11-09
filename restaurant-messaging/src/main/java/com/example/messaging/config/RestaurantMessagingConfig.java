package com.example.messaging.config;


import com.example.application.handler.RestaurantApprovalRequestMessageHandlerImpl;
import com.example.application.handler.RestaurantApprovalServiceImpl;
import com.example.application.ports.input.message.RestaurantApprovalRequestMessageListener;
import com.example.application.ports.input.service.RestaurantApprovalService;
import com.example.application.ports.output.message.RestaurantApprovalMessagePublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RestaurantConfig {

    @Bean
    public RestaurantApprovalRequestMessageListener restaurantApprovalService(
            RestaurantApprovalService restaurantApprovalService,
            RestaurantApprovalMessagePublisher messagePublisher
    ) {
        return new RestaurantApprovalRequestMessageHandlerImpl(restaurantApprovalService, messagePublisher);
    }



}
