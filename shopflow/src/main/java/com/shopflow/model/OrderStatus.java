package com.shopflow.model;

/** The lifecycle states an order can be in. */
public enum OrderStatus {
    PENDING,
    PROCESSING,
    SHIPPED,
    DELIVERED,
    CANCELLED,
    REJECTED
}

