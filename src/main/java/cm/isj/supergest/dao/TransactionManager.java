package cm.isj.supergest.dao;

import cm.isj.supergest.exception.DataAccessException;
import cm.isj.supergest.exception.DatabaseUnavailableException;
import cm.isj.supergest.exception.DuplicateException;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLNonTransientConnectionException;
import java.sql.SQLTransientConnectionException;
import java.util.function.Supplier;

/**
 * Runs several DAO calls as one unit: everything is committed, or everything is rolled back.
 *
 * <p>During a transaction, the connection is kept in a ThreadLocal. Every DAO called by the same
 * thread therefore uses the same connection without having to pass it as a parameter.</p>
 */
public class TransactionManager {

    /** A piece of JDBC work that needs a connection. */
    @FunctionalInterface
    public interface JdbcWork<T> {
        T run(Connection connection) throws SQLException;
    }

    private static final int MYSQL_DUPLICATE_KEY = 1062;

    private final Database database;
    private final ThreadLocal<Connection> current = new ThreadLocal<>();

    public TransactionManager(Database database) {
        this.database = database;
    }

    /** Executes the work inside a transaction. A nested call joins the transaction in progress. */
    public <T> T inTransaction(Supplier<T> work) {
        if (current.get() != null) {
            return work.get();
        }
        try (Connection connection = database.getConnection()) {
            connection.setAutoCommit(false);
            current.set(connection);
            try {
                T result = work.get();
                connection.commit();
                return result;
            } catch (RuntimeException | SQLException | Error e) {
                rollback(connection, e);
                throw e;
            } finally {
                current.remove();
            }
        } catch (SQLException e) {
            throw translate(e);
        }
    }

    /** Same as {@link #inTransaction(Supplier)} for work that returns nothing. */
    public void runInTransaction(Runnable work) {
        inTransaction(() -> {
            work.run();
            return null;
        });
    }

    /** Used by the DAOs: takes the transaction's connection, or a short-lived one outside a transaction. */
    public <T> T withConnection(JdbcWork<T> work) {
        try {
            Connection transactional = current.get();
            if (transactional != null) {
                return work.run(transactional);
            }
            try (Connection connection = database.getConnection()) {
                return work.run(connection);
            }
        } catch (SQLException e) {
            throw translate(e);
        }
    }

    private static void rollback(Connection connection, Throwable original) {
        try {
            connection.rollback();
        } catch (SQLException e) {
            // If the server is gone, MySQL cancels the transaction by itself.
            original.addSuppressed(e);
        }
    }

    /** Turns technical SQL errors into exceptions with a message the user can understand. */
    private static RuntimeException translate(SQLException e) {
        if (isConnectionProblem(e)) {
            return new DatabaseUnavailableException(e);
        }
        if (e.getErrorCode() == MYSQL_DUPLICATE_KEY) {
            return new DuplicateException("This record already exists (code, name or number already used).");
        }
        return new DataAccessException("The database refused the operation. Nothing was saved.", e);
    }

    /** SQL states that start with 08 are reserved for connection errors. */
    private static boolean isConnectionProblem(SQLException e) {
        return e instanceof SQLTransientConnectionException
                || e instanceof SQLNonTransientConnectionException
                || (e.getSQLState() != null && e.getSQLState().startsWith("08"));
    }
}
