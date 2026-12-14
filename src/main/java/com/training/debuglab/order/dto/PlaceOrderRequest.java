package com.training.debuglab.order.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

/**
 * discountCode is optional.
 */
public record PlaceOrderRequest(
        @NotBlank @Email String customerEmail,
        @NotEmpty List<@Valid OrderLineRequest> items,
        @NotBlank String discountCode) {
}
