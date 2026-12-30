package cm.isj.supergest.dao.jdbc;

import cm.isj.supergest.dao.PurchaseOrderDao;
import cm.isj.supergest.dao.TransactionManager;
import cm.isj.supergest.model.Product;
import cm.isj.supergest.model.PurchaseOrder;
import cm.isj.supergest.model.PurchaseOrderLine;
import cm.isj.supergest.model.Supplier;
import cm.isj.supergest.model.enums.PurchaseOrderStatus;
import cm.isj.supergest.util.Page;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class JdbcPurchaseOrderDao extends JdbcDao implements PurchaseOrderDao {

    private static final String FROM = " FROM purchase_order o JOIN supplier s ON s.id = o.supplier_id ";

    private static final String SELECT = """
            SELECT o.id, o.order_number, o.order_date, o.expected_date, o.notes, o.status,
                   o.created_by, o.approved_by, o.sent_at,
                   s.id AS supplier_id, s.name AS supplier_name, s.payment_terms_days
            """ + FROM;

    // The quantity received is always calculated from the deliveries, never stored twice (3NF).
    private static final String SELECT_LINES = """
            SELECT l.id, l.quantity_ordered, l.unit_cost, l.vat_rate,
                   p.id AS product_id, p.code, p.name, p.expiry_tracked, p.active,
                   COALESCE((SELECT SUM(r.quantity) FROM goods_receipt_line r
                             WHERE r.purchase_order_line_id = l.id), 0) AS quantity_received
            FROM purchase_order_line l
            JOIN product p ON p.id = l.product_id
            WHERE l.purchase_order_id = ?
            ORDER BY l.id
            """;

    public JdbcPurchaseOrderDao(TransactionManager transactions) {
        super(transactions);
    }

    @Override
    public Optional<PurchaseOrder> findById(long id) {
        Optional<PurchaseOrder> order = queryOne(SELECT + " WHERE o.id = ?", JdbcPurchaseOrderDao::map, id);
        order.ifPresent(this::loadLines);
        return order;
    }

    @Override
    public Optional<PurchaseOrder> findByIdForUpdate(long id) {
        Optional<PurchaseOrder> order =
                queryOne(SELECT + " WHERE o.id = ? FOR UPDATE OF o", JdbcPurchaseOrderDao::map, id);
        order.ifPresent(this::loadLines);
        return order;
    }

    @Override
    public void insert(PurchaseOrder order) {
        order.setId(insertAndGetId("""
                        INSERT INTO purchase_order (order_number, supplier_id, status, order_date,
                                                    expected_date, notes, created_by)
                        VALUES (?, ?, ?, ?, ?, ?, ?)
                        """,
                order.getOrderNumber(), order.getSupplier().getId(), order.getStatus(), order.getOrderDate(),
                order.getExpectedDate(), order.getNotes(), order.getCreatedBy()));
        insertLines(order);
    }

    @Override
    public void updateDraft(PurchaseOrder order) {
        update("UPDATE purchase_order SET supplier_id = ?, expected_date = ?, notes = ? WHERE id = ?",
                order.getSupplier().getId(), order.getExpectedDate(), order.getNotes(), order.getId());
        update("DELETE FROM purchase_order_line WHERE purchase_order_id = ?", order.getId());
        insertLines(order);
    }

    @Override
    public void updateStatus(PurchaseOrder order) {
        update("UPDATE purchase_order SET status = ?, approved_by = ?, sent_at = ? WHERE id = ?",
                order.getStatus(), order.getApprovedBy(), order.getSentAt(), order.getId());
    }

    @Override
    public Page<PurchaseOrder> search(String keyword, PurchaseOrderStatus status,
                                      LocalDate from, LocalDate to, int page, int size) {
        SearchFilter filter = new SearchFilter();
        if (keyword != null) {
            String text = like(keyword);
            filter.and("(o.order_number LIKE ? OR s.name LIKE ?)", text, text);
        }
        if (status != null) {
            filter.and("o.status = ?", status);
        }
        if (from != null) {
            filter.and("o.order_date >= ?", from);
        }
        if (to != null) {
            filter.and("o.order_date <= ?", to);
        }
        long total = queryNumber("SELECT COUNT(*)" + FROM + filter.where(), filter.parameters());
        List<PurchaseOrder> items = queryList(
                SELECT + filter.where() + " ORDER BY o.order_date DESC, o.id DESC LIMIT ? OFFSET ?",
                JdbcPurchaseOrderDao::map, filter.parametersWithPage(page, size));
        items.forEach(this::loadLines);
        return new Page<>(items, page, size, total);
    }

    private void insertLines(PurchaseOrder order) {
        for (PurchaseOrderLine line : order.getLines()) {
            line.setId(insertAndGetId("""
                            INSERT INTO purchase_order_line (purchase_order_id, product_id, quantity_ordered,
                                                             unit_cost, vat_rate)
                            VALUES (?, ?, ?, ?, ?)
                            """,
                    order.getId(), line.getProduct().getId(), line.getQuantityOrdered(),
                    line.getUnitCost(), line.getVatRate()));
        }
    }

    private void loadLines(PurchaseOrder order) {
        queryList(SELECT_LINES, JdbcPurchaseOrderDao::mapLine, order.getId()).forEach(order::addLine);
    }

    private static PurchaseOrder map(ResultSet row) throws SQLException {
        Supplier supplier = new Supplier();
        supplier.setId(row.getLong("supplier_id"));
        supplier.setName(row.getString("supplier_name"));
        supplier.setPaymentTermsDays(row.getInt("payment_terms_days"));
        PurchaseOrder order = new PurchaseOrder(
                row.getString("order_number"),
                supplier,
                row.getObject("order_date", LocalDate.class),
                row.getLong("created_by"),
                PurchaseOrderStatus.valueOf(row.getString("status")),
                row.getObject("approved_by", Long.class),
                row.getObject("sent_at", LocalDateTime.class));
        order.setId(row.getLong("id"));
        order.setExpectedDate(row.getObject("expected_date", LocalDate.class));
        order.setNotes(row.getString("notes"));
        return order;
    }

    private static PurchaseOrderLine mapLine(ResultSet row) throws SQLException {
        Product product = new Product();
        product.setId(row.getLong("product_id"));
        product.setCode(row.getString("code"));
        product.setName(row.getString("name"));
        product.setExpiryTracked(row.getBoolean("expiry_tracked"));
        product.setActive(row.getBoolean("active"));
        PurchaseOrderLine line = new PurchaseOrderLine(product, row.getInt("quantity_ordered"),
                row.getLong("unit_cost"), row.getBigDecimal("vat_rate"));
        line.setId(row.getLong("id"));
        line.setQuantityReceived(row.getInt("quantity_received"));
        return line;
    }
}
