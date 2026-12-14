package com.training.debuglab.order.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.training.debuglab.order.CustomerOrder;

public record OrderResponse(
        Long id,
        String customerEmail,
        String status,
        Instant createdAt,
        List<OrderLineResponse> items,
        BigDecimal subtotal,
        String discountCode,
        BigDecimal discount,
        BigDecimal total) {

    public static OrderResponse from(CustomerOrder order) {
        List<OrderLineResponse> lines = order.getItems().stream()
                .map(OrderLineResponse::from)
                .toList();
        return new OrderResponse(order.getId(), order.getCustomerEmail(), order.getStatus().name(),
                order.getCreatedAt(), lines, order.getSubtotal(), order.getDiscountCode(),
                order.getDiscount(), order.getTotal());
    }
}
