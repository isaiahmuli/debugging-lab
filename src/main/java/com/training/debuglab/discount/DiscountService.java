package com.training.debuglab.discount;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.stereotype.Service;

import com.training.debuglab.common.InvalidDiscountException;

@Service
public class DiscountService {

    /**
     * Returns the amount (not the percentage) to take off the subtotal.
     * Example: subtotal 200.00 with a 10% code -> 20.00
     */
    public BigDecimal calculateDiscount(BigDecimal subtotal, DiscountCode discountCode) {
        if (!discountCode.isActive()) {
            throw new InvalidDiscountException("Discount code " + discountCode.getCode() + " has expired");
        }
        BigDecimal rate = BigDecimal.valueOf(discountCode.getPercentOff()).movePointLeft(2);
        return subtotal.multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }
}
