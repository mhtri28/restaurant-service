package com.example.dataaccess.repository;
import com.example.dataaccess.entity.RestaurantProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface RestaurantProductJpaRepository extends JpaRepository<RestaurantProductEntity, UUID> {

    /**
     * Đếm số lượng sản phẩm available trong nhà hàng
     * Sử dụng p.id thay vì p.productId vì id chính là product identifier
     */
    @Query("""
        SELECT COUNT(p) 
        FROM RestaurantProductEntity p
        WHERE p.restaurantId = :restaurantId
          AND p.id IN :productIds
          AND p.available = true
    """)
    long countAvailable(@Param("restaurantId") UUID restaurantId,
                       @Param("productIds") List<UUID> productIds);

    /**
     * Tìm tất cả sản phẩm available theo restaurant và danh sách product IDs
     */
    @Query("""
        SELECT p
        FROM RestaurantProductEntity p
        WHERE p.restaurantId = :restaurantId
          AND p.id IN :productIds
          AND p.available = true
    """)
    List<RestaurantProductEntity> findAvailableProducts(
            @Param("restaurantId") UUID restaurantId,
            @Param("productIds") List<UUID> productIds);

    /**
     * Giảm stock khi phê duyệt đơn hàng
     * Chỉ giảm nếu stock đủ (optimistic locking)
     * @return số lượng rows đã update (1 nếu thành công, 0 nếu không đủ stock)
     */
    @Modifying
    @Query("""
        UPDATE RestaurantProductEntity p
        SET p.stock = p.stock - :quantity
        WHERE p.id = :productId
          AND p.stock >= :quantity
    """)
    int decreaseStock(@Param("productId") UUID productId,
                     @Param("quantity") int quantity);

    /**
     * Tăng stock khi rollback đơn hàng bị reject
     */
    @Modifying
    @Query("""
        UPDATE RestaurantProductEntity p
        SET p.stock = p.stock + :quantity
        WHERE p.id = :productId
    """)
    int increaseStock(@Param("productId") UUID productId,
                     @Param("quantity") int quantity);
}
