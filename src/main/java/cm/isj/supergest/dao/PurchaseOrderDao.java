package cm.isj.supergest.dao;

import cm.isj.supergest.model.PurchaseOrder;
import cm.isj.supergest.model.enums.PurchaseOrderStatus;
import cm.isj.supergest.util.Page;

import java.time.LocalDate;
import java.util.Optional;

public interface PurchaseOrderDao {

    Optional<PurchaseOrder> findById(long id);

    /** Reads the order and locks its row until the end of the transaction. */
    Optional<PurchaseOrder> findByIdForUpdate(long id);

    void insert(PurchaseOrder order);

    /** Saves a modified draft: header and lines. */
    void updateDraft(PurchaseOrder order);

    void updateStatus(PurchaseOrder order);

    Page<PurchaseOrder> search(String keyword, PurchaseOrderStatus status,
                               LocalDate from, LocalDate to, int page, int size);
}
