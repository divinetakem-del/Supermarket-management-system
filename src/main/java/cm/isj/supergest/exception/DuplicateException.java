package cm.isj.supergest.exception;

/** A value that must be unique (code, name, invoice number...) already exists. */
public class DuplicateException extends SuperGestException {

    public DuplicateException(String message) {
        super(message);
    }
}
