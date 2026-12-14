package com.training.debuglab.order.dto;

import java.math.BigDecimal;

import com.training.debuglab.order.OrderItem;

public record OrderLineResponse(String productName, BigDecimal unitPrice, int quantity, BigDecimal lineTotal) {

    public static OrderLineResponse from(OrderItem item) {
        return new OrderLineResponse(item.getProductName(), item.getUnitPrice(), item.getQuantity(),
                item.getLineTotal());
    }
}
