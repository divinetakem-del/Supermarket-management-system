package cm.isj.supergest.exception;

/** The request is well formed but breaks a business rule (for example BR5). */
public class BusinessRuleException extends SuperGestException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
