package cm.isj.supergest.dao;

import cm.isj.supergest.model.SupplierInvoice;
import cm.isj.supergest.model.payment.Payment;
import cm.isj.supergest.util.Page;

import java.util.List;
import java.util.Optional;

public interface SupplierInvoiceDao {

    Optional<SupplierInvoice> findByIdForUpdate(long id);

    Page<SupplierInvoice> search(String keyword, boolean unpaidOnly, int page, int size);

    boolean numberExists(long supplierId, String invoiceNumber);

    long totalInvoiced(long orderId);

    void insert(SupplierInvoice invoice, long userId);

    void insertPayment(long invoiceId, Payment payment, long userId);

    List<Payment> findPayments(long invoiceId);
}
