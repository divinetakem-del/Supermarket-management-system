package cm.isj.supergest.dao.jdbc;

import cm.isj.supergest.dao.TransactionManager;
import cm.isj.supergest.dao.UserDao;
import cm.isj.supergest.model.User;
import cm.isj.supergest.model.enums.Role;

import java.util.Optional;

public class JdbcUserDao extends JdbcDao implements UserDao {

    public JdbcUserDao(TransactionManager transactions) {
        super(transactions);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return queryOne("""
                        SELECT id, username, password_hash, full_name, role, active
                        FROM app_user WHERE username = ?
                        """,
                row -> new User(
                        row.getLong("id"),
                        row.getString("username"),
                        row.getString("password_hash"),
                        row.getString("full_name"),
                        Role.valueOf(row.getString("role")),
                        row.getBoolean("active")),
                username);
    }
}
