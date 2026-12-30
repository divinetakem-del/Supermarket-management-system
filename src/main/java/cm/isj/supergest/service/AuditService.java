package cm.isj.supergest.service;

import cm.isj.supergest.dao.AuditDao;

/** Records sensitive actions. Called inside the same transaction as the action itself. */
public class AuditService {

    private static final int MAX_DETAILS = 500;

    private final AuditDao auditDao;

    public AuditService(AuditDao auditDao) {
        this.auditDao = auditDao;
    }

    public void record(Long userId, String action, String details) {
        String shortened = details.length() <= MAX_DETAILS ? details : details.substring(0, MAX_DETAILS);
        auditDao.insert(userId, action, shortened);
    }
}
