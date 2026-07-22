package com.shopflow.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * The output produced when an Order is successfully processed.
 *
 * In Phase 3 you will write a Function<Order, Receipt> that transforms
 * an Order into a Receipt. This is the target type of that transformation.
 */
public record Receipt(
        String orderId,
        double subtotal,
        double tax,
        double total,
        LocalDateTime issuedAt
) {
    private static final double TAX_RATE = 0.08;

    /** Convenience factory — computes tax automatically from the order amount. */
    public static Receipt from(Order order) {
        double tax = order.amount() * TAX_RATE;
        return new Receipt(
                order.id(),
                order.amount(),
                tax,
                order.amount() + tax,
                LocalDateTime.now()
        );
    }

    /** A human-readable one-line summary — useful for Consumer logging. */
    public String summary() {
        return String.format(
                "Receipt[order=%s | subtotal=$%.2f | tax=$%.2f | total=$%.2f | issued=%s]",
                orderId, subtotal, tax, total,
                issuedAt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
        );
    }

    @Override
    public String toString() {
        return summary();
    }
}

