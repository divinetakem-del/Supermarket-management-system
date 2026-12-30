package cm.isj.supergest.model.payment;

import cm.isj.supergest.model.enums.PaymentMethod;
import cm.isj.supergest.util.Validator;

import java.time.LocalDate;

public class CashPayment extends Payment {

    public CashPayment(long amount, LocalDate date) {
        super(amount, date);
    }

    @Override
    protected void validateDetails(Validator validator) {
        // Cash has no transaction reference, so there is nothing more to check.
    }

    @Override
    public PaymentMethod getMethod() {
        return PaymentMethod.CASH;
    }

    @Override
    public String getReference() {
        return null;
    }
}
