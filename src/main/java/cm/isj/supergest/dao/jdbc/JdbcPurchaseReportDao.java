package cm.isj.supergest.dao.jdbc;

import cm.isj.supergest.dao.PurchaseReportDao;
import cm.isj.supergest.dao.TransactionManager;
import cm.isj.supergest.report.SupplierPurchaseRow;

import java.time.LocalDate;
import java.util.List;

public class JdbcPurchaseReportDao extends JdbcDao implements PurchaseReportDao {

    /*
     * Each WITH block calculates one amount per order, so every order appears once in each block.
     * Joining lines, invoices and payments directly would repeat rows and count amounts twice.
     */
    private static final String PURCHASES_BY_SUPPLIER = """
            WITH delivered AS (
                SELECT purchase_order_line_id AS line_id, SUM(quantity) AS quantity
                FROM goods_receipt_line
                GROUP BY purchase_order_line_id
            ),
            order_value AS (
                SELECT l.purchase_order_id AS order_id,
                       SUM(l.quantity_ordered * l.unit_cost
                           + ROUND(l.quantity_ordered * l.unit_cost * l.vat_rate / 100)) AS ordered,
                       SUM(COALESCE(d.quantity, 0) * l.unit_cost
                           + ROUND(COALESCE(d.quantity, 0) * l.unit_cost * l.vat_rate / 100)) AS received
                FROM purchase_order_line l
                LEFT JOIN delivered d ON d.line_id = l.id
                GROUP BY l.purchase_order_id
            ),
            invoice_value AS (
                SELECT purchase_order_id AS order_id, SUM(amount) AS invoiced
                FROM supplier_invoice
                GROUP BY purchase_order_id
            ),
            payment_value AS (
                SELECT i.purchase_order_id AS order_id, SUM(p.amount) AS paid
                FROM supplier_payment p
                JOIN supplier_invoice i ON i.id = p.invoice_id
                GROUP BY i.purchase_order_id
            )
            SELECT s.name,
                   COUNT(*) AS orders,
                   SUM(v.ordered) AS ordered,
                   SUM(v.received) AS received,
                   COALESCE(SUM(iv.invoiced), 0) AS invoiced,
                   COALESCE(SUM(pv.paid), 0) AS paid
            FROM purchase_order o
            JOIN supplier s ON s.id = o.supplier_id
            JOIN order_value v ON v.order_id = o.id
            LEFT JOIN invoice_value iv ON iv.order_id = o.id
            LEFT JOIN payment_value pv ON pv.order_id = o.id
            WHERE o.order_date BETWEEN ? AND ?
              AND o.status IN ('SENT', 'PARTIALLY_RECEIVED', 'RECEIVED')
            GROUP BY s.id, s.name
            ORDER BY ordered DESC, s.name
            """;

    public JdbcPurchaseReportDao(TransactionManager transactions) {
        super(transactions);
    }

    @Override
    public List<SupplierPurchaseRow> purchasesBySupplier(LocalDate from, LocalDate to) {
        return queryList(PURCHASES_BY_SUPPLIER,
                row -> new SupplierPurchaseRow(
                        row.getString("name"),
                        row.getInt("orders"),
                        row.getLong("ordered"),
                        row.getLong("received"),
                        row.getLong("invoiced"),
                        row.getLong("paid")),
                from, to);
    }
}
