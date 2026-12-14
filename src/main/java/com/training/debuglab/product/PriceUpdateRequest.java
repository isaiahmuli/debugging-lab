package com.training.debuglab.product;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record PriceUpdateRequest(@NotNull @DecimalMin("0.01") BigDecimal price) {
}
