package cm.isj.supergest.model.payment;

import cm.isj.supergest.model.enums.PaymentMethod;
import cm.isj.supergest.util.Validator;

import java.time.LocalDate;

public class MobileMoneyPayment extends Payment {

    private final String transactionId;

    public MobileMoneyPayment(long amount, LocalDate date, String transactionId) {
        super(amount, date);
        this.transactionId = transactionId;
    }

    @Override
    protected void validateDetails(Validator validator) {
        validator.required(transactionId, "reference", "Mobile money transaction ID", 60);
    }

    @Override
    public PaymentMethod getMethod() {
        return PaymentMethod.MOBILE_MONEY;
    }

    @Override
    public String getReference() {
        return transactionId;
    }
}
