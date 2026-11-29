package com.distrilink.order.dto;

import com.distrilink.order.model.Order;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderResponse(
        Long id,
        Long customerId,
        Long distributorId,
        LocalDateTime createdAt,
        String status,
        BigDecimal total
) {

    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getId(), order.getCustomerId(), order.getDistributorId(),
                order.getCreatedAt(), order.getStatus(), order.getTotal());
    }
}
