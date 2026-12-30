package cm.isj.supergest.model.payment;

import cm.isj.supergest.model.enums.PaymentMethod;
import cm.isj.supergest.util.Validator;

import java.time.LocalDate;

public class BankTransferPayment extends Payment {

    private final String transferReference;

    public BankTransferPayment(long amount, LocalDate date, String transferReference) {
        super(amount, date);
        this.transferReference = transferReference;
    }

    @Override
    protected void validateDetails(Validator validator) {
        validator.required(transferReference, "reference", "Bank transfer reference", 60);
    }

    @Override
    public PaymentMethod getMethod() {
        return PaymentMethod.BANK_TRANSFER;
    }

    @Override
    public String getReference() {
        return transferReference;
    }
}
