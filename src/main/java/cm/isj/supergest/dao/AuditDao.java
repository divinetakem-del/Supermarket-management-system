package cm.isj.supergest.dao;

public interface AuditDao {

    /** @param userId null when the user is unknown (failed login) */
    void insert(Long userId, String action, String details);
}
