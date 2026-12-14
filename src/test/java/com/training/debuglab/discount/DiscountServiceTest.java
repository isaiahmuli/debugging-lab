package com.training.debuglab.discount;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.training.debuglab.common.InvalidDiscountException;

class DiscountServiceTest {

    private final DiscountService discountService = new DiscountService();

    @Test
    void tenPercentOffTwoHundredIsTwenty() {
        DiscountCode save10 = new DiscountCode("SAVE10", 10, true);

        BigDecimal discount = discountService.calculateDiscount(new BigDecimal("200.00"), save10);

        assertEquals(new BigDecimal("20.00"), discount);
    }

    @Test
    void twentyFivePercentOffFourThousandIsOneThousand() {
        DiscountCode welcome25 = new DiscountCode("WELCOME25", 25, true);

        BigDecimal discount = discountService.calculateDiscount(new BigDecimal("4000.00"), welcome25);

        assertEquals(new BigDecimal("1000.00"), discount);
    }

    @Test
    void fullDiscountTakesEverythingOff() {
        DiscountCode free = new DiscountCode("FREE100", 100, true);

        BigDecimal discount = discountService.calculateDiscount(new BigDecimal("200.00"), free);

        assertEquals(new BigDecimal("200.00"), discount);
    }

    @Test
    void expiredCodeIsRejected() {
        DiscountCode expired = new DiscountCode("BLACKFRIDAY50", 50, false);

        assertThrows(InvalidDiscountException.class,
                () -> discountService.calculateDiscount(new BigDecimal("100.00"), expired));
    }
}
