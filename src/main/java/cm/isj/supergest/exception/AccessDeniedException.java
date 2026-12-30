package cm.isj.supergest.exception;

/** The current user's role does not allow the operation. */
public class AccessDeniedException extends SuperGestException {

    public AccessDeniedException(String message) {
        super(message);
    }
}
