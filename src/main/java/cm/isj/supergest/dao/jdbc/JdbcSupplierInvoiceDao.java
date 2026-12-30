package cm.isj.supergest.dao.jdbc;

import cm.isj.supergest.dao.SupplierInvoiceDao;
import cm.isj.supergest.dao.TransactionManager;
import cm.isj.supergest.model.SupplierInvoice;
import cm.isj.supergest.model.enums.PaymentMethod;
import cm.isj.supergest.model.payment.Payment;
import cm.isj.supergest.util.Page;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class JdbcSupplierInvoiceDao extends JdbcDao implements SupplierInvoiceDao {

    private static final String AMOUNT_PAID =
            "COALESCE((SELECT SUM(pay.amount) FROM supplier_payment pay WHERE pay.invoice_id = i.id), 0)";

    private static final String FROM = """
             FROM supplier_invoice i
             JOIN supplier s ON s.id = i.supplier_id
             JOIN purchase_order o ON o.id = i.purchase_order_id
            """;

    private static final String SELECT = """
            SELECT i.id, i.invoice_number, i.invoice_date, i.due_date, i.amount,
                   s.id AS supplier_id, s.name AS supplier_name,
                   o.id AS order_id, o.order_number,
            """ + AMOUNT_PAID + " AS amount_paid" + FROM;

    public JdbcSupplierInvoiceDao(TransactionManager transactions) {
        super(transactions);
    }

    @Override
    public Optional<SupplierInvoice> findByIdForUpdate(long id) {
        // First lock the invoice, then read the payments: the total is then up to date.
        queryNumber("SELECT id FROM supplier_invoice WHERE id = ? FOR UPDATE", id);
        return queryOne(SELECT + " WHERE i.id = ?", JdbcSupplierInvoiceDao::map, id);
    }

    @Override
    public Page<SupplierInvoice> search(String keyword, boolean unpaidOnly, int page, int size) {
        SearchFilter filter = new SearchFilter();
        if (keyword != null) {
            String text = like(keyword);
            filter.and("(i.invoice_number LIKE ? OR s.name LIKE ? OR o.order_number LIKE ?)", text, text, text);
        }
        if (unpaidOnly) {
            filter.and("i.amount > " + AMOUNT_PAID);
        }
        long total = queryNumber("SELECT COUNT(*)" + FROM + filter.where(), filter.parameters());
        List<SupplierInvoice> items = queryList(
                SELECT + filter.where() + " ORDER BY i.due_date, i.id LIMIT ? OFFSET ?",
                JdbcSupplierInvoiceDao::map, filter.parametersWithPage(page, size));
        return new Page<>(items, page, size, total);
    }

    @Override
    public boolean numberExists(long supplierId, String invoiceNumber) {
        return queryNumber("SELECT COUNT(*) FROM supplier_invoice WHERE supplier_id = ? AND invoice_number = ?",
                supplierId, invoiceNumber) > 0;
    }

    @Override
    public long totalInvoiced(long orderId) {
        return queryNumber("SELECT COALESCE(SUM(amount), 0) FROM supplier_invoice WHERE purchase_order_id = ?",
                orderId);
    }

    @Override
    public void insert(SupplierInvoice invoice, long userId) {
        invoice.setId(insertAndGetId("""
                        INSERT INTO supplier_invoice (supplier_id, invoice_number, purchase_order_id,
                                                      invoice_date, due_date, amount, created_by)
                        VALUES (?, ?, ?, ?, ?, ?, ?)
                        """,
                invoice.getSupplierId(), invoice.getInvoiceNumber(), invoice.getOrderId(),
                invoice.getInvoiceDate(), invoice.getDueDate(), invoice.getAmount(), userId));
    }

    @Override
    public void insertPayment(long invoiceId, Payment payment, long userId) {
        payment.setId(insertAndGetId("""
                        INSERT INTO supplier_payment (invoice_id, method, amount, reference,
                                                      payment_date, recorded_by)
                        VALUES (?, ?, ?, ?, ?, ?)
                        """,
                invoiceId, payment.getMethod(), payment.getAmount(), payment.getReference(),
                payment.getDate(), userId));
    }

    @Override
    public List<Payment> findPayments(long invoiceId) {
        return queryList("""
                        SELECT id, method, amount, reference, payment_date
                        FROM supplier_payment WHERE invoice_id = ? ORDER BY payment_date, id
                        """,
                row -> {
                    Payment payment = Payment.of(
                            PaymentMethod.valueOf(row.getString("method")),
                            row.getLong("amount"),
                            row.getObject("payment_date", LocalDate.class),
                            row.getString("reference"));
                    payment.setId(row.getLong("id"));
                    return payment;
                }, invoiceId);
    }

    private static SupplierInvoice map(ResultSet row) throws SQLException {
        SupplierInvoice invoice = new SupplierInvoice(
                row.getString("invoice_number"),
                row.getLong("supplier_id"),
                row.getString("supplier_name"),
                row.getLong("order_id"),
                row.getString("order_number"),
                row.getObject("invoice_date", LocalDate.class),
                row.getObject("due_date", LocalDate.class),
                row.getLong("amount"),
                row.getLong("amount_paid"));
        invoice.setId(row.getLong("id"));
        return invoice;
    }
}
