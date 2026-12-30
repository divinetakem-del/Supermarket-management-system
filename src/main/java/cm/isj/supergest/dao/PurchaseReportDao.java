package cm.isj.supergest.dao;

import cm.isj.supergest.report.SupplierPurchaseRow;

import java.time.LocalDate;
import java.util.List;

public interface PurchaseReportDao {

    List<SupplierPurchaseRow> purchasesBySupplier(LocalDate from, LocalDate to);
}
