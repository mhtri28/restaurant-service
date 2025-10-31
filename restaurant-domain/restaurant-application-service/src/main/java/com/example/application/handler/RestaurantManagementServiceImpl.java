package com.example.application.handler;

import com.example.application.dtos.command.CreateRestaurantCommand;
import com.example.application.ports.input.service.RestaurantManagementService;
import com.example.application.ports.output.repository.RestaurantRepository;
import com.example.domain.entity.Restaurant;
import com.example.domain.valueobject.RestaurantId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;


@Slf4j
@Service
@RequiredArgsConstructor
public class RestaurantManagementServiceImpl implements RestaurantManagementService {

    private final RestaurantRepository restaurantRepository;

    @Override
    @Transactional
    public Restaurant createRestaurant(CreateRestaurantCommand command) {
        log.info("Creating new restaurant: {}", command.name());

        // Tạo Restaurant entity
        Restaurant restaurant = new Restaurant(
                new RestaurantId(UUID.randomUUID()),
                command.name(),
                command.isActive()
        );
        Restaurant saved = restaurantRepository.save(restaurant);

        log.info("Restaurant created successfully. ID: {}, Name: {}", saved.getId(), saved.getName());

        return saved;
    }

    @Override
    public Optional<Restaurant> getRestaurant(UUID restaurantId) {
        log.info("Getting restaurant: {}", restaurantId);
        return restaurantRepository.findById(new RestaurantId(restaurantId));
    }
}

