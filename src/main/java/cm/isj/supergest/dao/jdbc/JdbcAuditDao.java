package cm.isj.supergest.dao.jdbc;

import cm.isj.supergest.dao.AuditDao;
import cm.isj.supergest.dao.TransactionManager;

public class JdbcAuditDao extends JdbcDao implements AuditDao {

    public JdbcAuditDao(TransactionManager transactions) {
        super(transactions);
    }

    @Override
    public void insert(Long userId, String action, String details) {
        update("INSERT INTO audit_log (user_id, action, details) VALUES (?, ?, ?)", userId, action, details);
    }
}
