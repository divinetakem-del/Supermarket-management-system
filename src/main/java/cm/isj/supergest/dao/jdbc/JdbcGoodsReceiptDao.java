package cm.isj.supergest.dao.jdbc;

import cm.isj.supergest.dao.GoodsReceiptDao;
import cm.isj.supergest.dao.TransactionManager;
import cm.isj.supergest.model.DeliveryRow;
import cm.isj.supergest.model.GoodsReceipt;
import cm.isj.supergest.model.GoodsReceiptLine;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class JdbcGoodsReceiptDao extends JdbcDao implements GoodsReceiptDao {

    public JdbcGoodsReceiptDao(TransactionManager transactions) {
        super(transactions);
    }

    @Override
    public void insert(GoodsReceipt receipt) {
        receipt.setId(insertAndGetId("""
                        INSERT INTO goods_receipt (receipt_number, purchase_order_id, location_id,
                                                   received_by, received_at)
                        VALUES (?, ?, ?, ?, ?)
                        """,
                receipt.getReceiptNumber(), receipt.getOrderId(), receipt.getLocationId(),
                receipt.getReceivedBy(), receipt.getReceivedAt()));
        for (GoodsReceiptLine line : receipt.getLines()) {
            update("""
                            INSERT INTO goods_receipt_line (goods_receipt_id, purchase_order_line_id,
                                                            quantity, expiry_date)
                            VALUES (?, ?, ?, ?)
                            """,
                    receipt.getId(), line.orderLineId(), line.quantity(), line.expiryDate());
        }
    }

    @Override
    public List<DeliveryRow> findDeliveries(long orderId) {
        return queryList("""
                        SELECT g.receipt_number, g.received_at, u.full_name, loc.name AS location,
                               p.name AS product, r.quantity, r.expiry_date
                        FROM goods_receipt g
                        JOIN goods_receipt_line r ON r.goods_receipt_id = g.id
                        JOIN purchase_order_line l ON l.id = r.purchase_order_line_id
                        JOIN product p ON p.id = l.product_id
                        JOIN app_user u ON u.id = g.received_by
                        JOIN location loc ON loc.id = g.location_id
                        WHERE g.purchase_order_id = ?
                        ORDER BY g.id, r.id
                        """,
                row -> new DeliveryRow(
                        row.getString("receipt_number"),
                        row.getObject("received_at", LocalDateTime.class),
                        row.getString("full_name"),
                        row.getString("location"),
                        row.getString("product"),
                        row.getInt("quantity"),
                        row.getObject("expiry_date", LocalDate.class)),
                orderId);
    }
}
