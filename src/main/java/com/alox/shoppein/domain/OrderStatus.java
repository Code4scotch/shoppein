package com.alox.shoppein.domain;

import lombok.Getter;

@Getter
public enum OrderStatus {
    PENDING(0, "Order pending"),
    CONFIRMED(1, "Order confirmed"),
    PROCESSING(2, "Processing payment/inventory"),
    SHIPPED(3, "Order shipped"),
    DELIVERED(4, "Order delivered"),
    CANCELLED(5, "Order cancelled"),
    REFUNDED(6, "Order refunded");

    private final int code;
    private final String description;

    OrderStatus(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public int getCode() { return code; }
    public String getDescription() { return description; }
}
