package cm.isj.supergest.service;

import cm.isj.supergest.dao.PurchaseReportDao;
import cm.isj.supergest.model.enums.Permission;
import cm.isj.supergest.report.PurchaseReport;
import cm.isj.supergest.security.SessionManager;
import cm.isj.supergest.util.Validator;

import java.time.LocalDate;

public class PurchaseReportService {

    private final PurchaseReportDao reportDao;
    private final SessionManager session;

    public PurchaseReportService(PurchaseReportDao reportDao, SessionManager session) {
        this.reportDao = reportDao;
        this.session = session;
    }

    public PurchaseReport purchasesBySupplier(LocalDate from, LocalDate to) {
        session.require(Permission.PURCHASE_REPORT_VIEW);
        new Validator()
                .check(from != null && to != null, "period", "Choose a start date and an end date.")
                .check(from == null || to == null || !from.isAfter(to), "period",
                        "The start date must be before the end date.")
                .throwIfInvalid();
        return new PurchaseReport(from, to, reportDao.purchasesBySupplier(from, to));
    }
}
