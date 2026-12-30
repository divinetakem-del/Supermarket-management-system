package cm.isj.supergest.dao;

import cm.isj.supergest.util.AppConfig;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * The single place of the application that opens JDBC connections.
 *
 * <p>Connections come from a pool: opening one is slow, so they are reused. The pool also
 * replaces dead connections, which lets the application recover by itself after MySQL restarts.</p>
 */
public class Database implements AutoCloseable {

    private static final int MAX_CONNECTIONS = 5;
    private static final long TIMEOUT_MS = 3_000;

    private final HikariDataSource pool;

    public Database(AppConfig config) {
        HikariConfig settings = new HikariConfig();
        settings.setJdbcUrl(config.url());
        settings.setUsername(config.user());
        settings.setPassword(config.password());
        settings.setMaximumPoolSize(MAX_CONNECTIONS);
        settings.setConnectionTimeout(TIMEOUT_MS);
        // Start even when MySQL is down: the login screen then shows a clear message.
        settings.setInitializationFailTimeout(-1);
        // READ COMMITTED: after waiting for a row lock, a transaction sees the latest committed data.
        settings.setTransactionIsolation("TRANSACTION_READ_COMMITTED");
        pool = new HikariDataSource(settings);
    }

    public Connection getConnection() throws SQLException {
        return pool.getConnection();
    }

    @Override
    public void close() {
        pool.close();
    }
}
