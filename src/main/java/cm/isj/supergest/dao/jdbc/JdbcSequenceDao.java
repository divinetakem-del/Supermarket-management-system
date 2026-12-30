package cm.isj.supergest.dao.jdbc;

import cm.isj.supergest.dao.SequenceDao;
import cm.isj.supergest.dao.TransactionManager;

public class JdbcSequenceDao extends JdbcDao implements SequenceDao {

    public JdbcSequenceDao(TransactionManager transactions) {
        super(transactions);
    }

    @Override
    public String next(String prefix, int year) {
        update("""
                INSERT INTO document_sequence (prefix, year, last_number) VALUES (?, ?, 1)
                ON DUPLICATE KEY UPDATE last_number = last_number + 1
                """, prefix, year);
        long number = queryNumber("SELECT last_number FROM document_sequence WHERE prefix = ? AND year = ?",
                prefix, year);
        return String.format("%s-%d-%04d", prefix, year, number);
    }
}
