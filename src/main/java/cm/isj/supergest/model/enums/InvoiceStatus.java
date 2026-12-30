package cm.isj.supergest.model.enums;

public enum InvoiceStatus {
    UNPAID("Unpaid"),
    PARTIALLY_PAID("Partially paid"),
    PAID("Paid");

    private final String label;

    InvoiceStatus(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
