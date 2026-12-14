package com.training.debuglab.discount;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "discount_codes")
public class DiscountCode {

    @Id
    private String code;

    @Column(nullable = false)
    private int percentOff;

    @Column(nullable = false)
    private boolean active;

    protected DiscountCode() {
        // for JPA
    }

    public DiscountCode(String code, int percentOff, boolean active) {
        this.code = code;
        this.percentOff = percentOff;
        this.active = active;
    }

    public String getCode() {
        return code;
    }

    public int getPercentOff() {
        return percentOff;
    }

    public boolean isActive() {
        return active;
    }

    @Override
    public String toString() {
        return "DiscountCode{code='" + code + "', percentOff=" + percentOff + ", active=" + active + "}";
    }
}
