package laundry.model;

/** Life-cycle of an order (a simple state machine). */
public enum OrderStatus {
    RECEIVED("Received", "Start Processing"),
    PROCESSING("In Process", "Mark as Ready"),
    READY("Ready", "Mark as Delivered"),
    DELIVERED("Delivered", null),
    CANCELLED("Cancelled", null);

    private final String label;
    private final String actionLabel;

    OrderStatus(String label, String actionLabel) {
        this.label = label;
        this.actionLabel = actionLabel;
    }

    /** The next state in the normal flow, or {@code null} when the order is finished. */
    public OrderStatus next() {
        switch (this) {
            case RECEIVED: return PROCESSING;
            case PROCESSING: return READY;
            case READY: return DELIVERED;
            default: return null;
        }
    }

    public boolean isFinal() { return this == DELIVERED || this == CANCELLED; }
    public boolean isActive() { return !isFinal(); }
    public String getLabel() { return label; }
    public String getActionLabel() { return actionLabel; }

    @Override
    public String toString() { return label; }
}
