package com.example.dataaccess.adapter;

import com.example.application.dtos.query.ProductInfo;
import com.example.application.ports.output.repository.ProductRepository;
import com.example.dataaccess.entity.RestaurantProductEntity;
import com.example.dataaccess.mapper.ProductDataAccessMapper;
import com.example.dataaccess.repository.RestaurantProductJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class ProductRepositoryImpl implements ProductRepository {

    private final RestaurantProductJpaRepository jpaRepository;
    private final ProductDataAccessMapper mapper;



    @Override
    public Optional<ProductInfo> findById(UUID productId) {
        return jpaRepository.findById(productId)
                .map(mapper::toDTO);
    }


    @Transactional
    @Override
    public ProductInfo updateStock(UUID productId, int newStock) {
        RestaurantProductEntity entity = jpaRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found: " + productId));

        entity.setStock(newStock);
        RestaurantProductEntity saved = jpaRepository.save(entity);

        return mapper.toDTO(saved);
    }
}
