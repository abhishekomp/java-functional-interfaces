package com.shopflow.model;

import java.util.UUID;

/**
 * A shipping label generated from a valid Order.
 *
 * In Phase 3 you will write another Function<Order, ShippingLabel>.
 * This shows that one source type (Order) can be transformed into
 * multiple different target types depending on which Function you apply.
 */
public record ShippingLabel(
        String orderId,
        String recipientAddress,
        String trackingNumber
) {
    /** Convenience factory — normalises the address and generates a tracking number. */
    public static ShippingLabel from(Order order) {
        return new ShippingLabel(
                order.id(),
                order.address().trim().toUpperCase(),
                "TRK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase()
        );
    }

    @Override
    public String toString() {
        return String.format(
                "ShippingLabel[order=%s | to='%s' | tracking=%s]",
                orderId, recipientAddress, trackingNumber
        );
    }
}

