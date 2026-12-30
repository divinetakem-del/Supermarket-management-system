package cm.isj.supergest.exception;

/** An SQL operation failed. The original SQLException is kept as the cause. */
public class DataAccessException extends SuperGestException {

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
