package com.example.application.ports.output.repository;


import com.example.application.dtos.command.OrderedItem;
import com.example.domain.entity.Restaurant;
import com.example.domain.valueobject.RestaurantId;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface RestaurantRepository {
    Optional<Restaurant> findById(RestaurantId restaurantId);

    /**
     * Save or update restaurant
     */
    Restaurant save(Restaurant restaurant);

    /**
     * @deprecated Use validateStockAvailability instead
     */
    @Deprecated
    boolean areAllItemsAvailable(RestaurantId restaurantId, List<UUID> productIds);

    /**
     * Validate if restaurant has sufficient stock for all ordered items
     * @return Map of productId -> error message (empty map means all items OK)
     */
    Map<UUID, String> validateStockAvailability(RestaurantId restaurantId, List<OrderedItem> items);

    /**
     * Decrease stock for approved order items
     * @return true if all stock updates succeeded
     */
    boolean decreaseStockForItems(RestaurantId restaurantId, List<OrderedItem> items);

    /**
     * Increase stock when order is rejected/cancelled (rollback)
     */
    void increaseStockForItems(RestaurantId restaurantId, List<OrderedItem> items);
}
