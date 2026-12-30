package cm.isj.supergest.exception;

/** The requested record does not exist. */
public class NotFoundException extends SuperGestException {

    public NotFoundException(String message) {
        super(message);
    }
}
