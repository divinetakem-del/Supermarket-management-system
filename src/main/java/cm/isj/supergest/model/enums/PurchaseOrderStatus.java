package cm.isj.supergest.model.enums;

/**
 * State machine of a purchase order.
 *
 * <pre>
 * DRAFT --send--> SENT --receive--> PARTIALLY_RECEIVED --receive--> RECEIVED
 *   |              |  \________________receive everything_____________^
 *   +---cancel-----+--> CANCELLED
 * </pre>
 */
public enum PurchaseOrderStatus {
    DRAFT("Draft"),
    SENT("Sent"),
    PARTIALLY_RECEIVED("Partially received"),
    RECEIVED("Received"),
    CANCELLED("Cancelled");

    private final String label;

    PurchaseOrderStatus(String label) {
        this.label = label;
    }

    /** Tells whether an order in this status may move to the target status. */
    public boolean canMoveTo(PurchaseOrderStatus target) {
        return switch (this) {
            case DRAFT -> target == SENT || target == CANCELLED;
            case SENT -> target == PARTIALLY_RECEIVED || target == RECEIVED || target == CANCELLED;
            case PARTIALLY_RECEIVED -> target == PARTIALLY_RECEIVED || target == RECEIVED;
            case RECEIVED, CANCELLED -> false;
        };
    }

    /** Business rule BR5: only sent or partially received orders can be received. */
    public boolean canBeReceived() {
        return this == SENT || this == PARTIALLY_RECEIVED;
    }

    @Override
    public String toString() {
        return label;
    }
}
