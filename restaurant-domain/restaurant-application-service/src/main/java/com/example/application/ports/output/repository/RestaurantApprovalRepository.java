package com.example.application.ports.output.repository;

import com.example.domain.entity.RestaurantApproval;

public interface RestaurantApprovalRepository {
    RestaurantApproval save(RestaurantApproval approval);
}
