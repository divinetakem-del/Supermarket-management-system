package cm.isj.supergest.exception;

/** Parent of every exception of the application. Its message can be shown to the user. */
public abstract class SuperGestException extends RuntimeException {

    protected SuperGestException(String message) {
        super(message);
    }

    protected SuperGestException(String message, Throwable cause) {
        super(message, cause);
    }
}
