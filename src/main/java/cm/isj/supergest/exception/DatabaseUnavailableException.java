package cm.isj.supergest.exception;

/** MySQL cannot be reached. The user can retry when the server is back. */
public class DatabaseUnavailableException extends DataAccessException {

    public DatabaseUnavailableException(Throwable cause) {
        super("The database server cannot be reached. The operation could not be confirmed. "
                + "Check that MySQL is running, then refresh and try again.", cause);
    }
}
