package com.training.debuglab.common;

public class OutOfStockException extends BusinessRuleException {

    public OutOfStockException(String productName, int available, int requested) {
        super("Not enough stock for '" + productName + "': available=" + available + ", requested=" + requested);
    }
}
