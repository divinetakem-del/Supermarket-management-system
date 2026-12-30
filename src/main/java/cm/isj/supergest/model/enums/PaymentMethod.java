package cm.isj.supergest.model.enums;

public enum PaymentMethod {
    CASH("Cash"),
    MOBILE_MONEY("Mobile money"),
    BANK_TRANSFER("Bank transfer");

    private final String label;

    PaymentMethod(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
