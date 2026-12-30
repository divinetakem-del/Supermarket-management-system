package cm.isj.supergest.model.payment;

import cm.isj.supergest.model.BaseEntity;
import cm.isj.supergest.model.enums.PaymentMethod;
import cm.isj.supergest.util.Validator;

import java.time.LocalDate;

/**
 * A payment, whatever the method. Each subclass knows its own validation rule:
 * the service calls validate() without knowing which kind of payment it holds
 * (polymorphism). Module 4 can add a CardPayment without changing this class.
 */
public abstract class Payment extends BaseEntity {

    private final long amount;
    private final LocalDate date;

    protected Payment(long amount, LocalDate date) {
        this.amount = amount;
        this.date = date;
    }

    /** Creates the right subclass for the chosen method. */
    public static Payment of(PaymentMethod method, long amount, LocalDate date, String reference) {
        return switch (method) {
            case CASH -> new CashPayment(amount, date);
            case MOBILE_MONEY -> new MobileMoneyPayment(amount, date, reference);
            case BANK_TRANSFER -> new BankTransferPayment(amount, date, reference);
        };
    }

    /** Common checks first, then the checks of the concrete method. */
    public final void validate(Validator validator) {
        validator.check(amount > 0, "amount", "Amount must be greater than zero.");
        validator.check(date != null, "date", "Payment date is required.");
        validateDetails(validator);
    }

    protected abstract void validateDetails(Validator validator);

    public abstract PaymentMethod getMethod();

    /** Transaction reference, or null when the method has none. */
    public abstract String getReference();

    public long getAmount() {
        return amount;
    }

    public LocalDate getDate() {
        return date;
    }
}
