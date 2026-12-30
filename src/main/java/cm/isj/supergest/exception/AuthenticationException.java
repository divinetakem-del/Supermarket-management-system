package cm.isj.supergest.exception;

/** Login failed, or nobody is logged in. */
public class AuthenticationException extends SuperGestException {

    public AuthenticationException(String message) {
        super(message);
    }
}
