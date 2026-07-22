package com.shopflow.model;

/**
 * Represents an order placed on ShopFlow.
 *
 * This is a Java record — a concise, immutable data carrier.
 * All four phases use this same type flowing through the pipeline.
 *
 * NOTICE: An Order does NOT know how to validate itself, transform itself,
 * or log itself. That is intentional. Those behaviours will be expressed
 * as functional interfaces — passed in from the outside.
 */
public record Order(
        String id,
        String customerId,
        double amount,
        String address,
        OrderStatus status
) {
    /** Convenience factory — builds a sample order for experiments. */
    public static Order sample(String id, double amount, String address) {
        return new Order(id, "CUST-" + id, amount, address, OrderStatus.PENDING);
    }

    /** Returns a new Order with the status updated. Records are immutable — we produce a new one. */
    public Order withStatus(OrderStatus newStatus) {
        return new Order(this.id, this.customerId, this.amount, this.address, newStatus);
    }

    @Override
    public String toString() {
        return String.format("Order[id=%s, customer=%s, amount=%.2f, address='%s', status=%s]",
                id, customerId, amount, address, status);
    }
}

