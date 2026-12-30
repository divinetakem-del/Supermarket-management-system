package cm.isj.supergest.dao.jdbc;

import cm.isj.supergest.dao.StockDao;
import cm.isj.supergest.dao.TransactionManager;
import cm.isj.supergest.model.Location;
import cm.isj.supergest.model.enums.MovementType;

import java.util.List;

public class JdbcStockDao extends JdbcDao implements StockDao {

    public JdbcStockDao(TransactionManager transactions) {
        super(transactions);
    }

    @Override
    public List<Location> findActiveLocations() {
        return queryList("SELECT id, name FROM location WHERE active ORDER BY id",
                row -> new Location(row.getLong("id"), row.getString("name")));
    }

    /** MySQL adds the quantity itself in one atomic statement, so no update can be lost. */
    @Override
    public void increase(long productId, long locationId, int quantity) {
        update("""
                INSERT INTO stock (product_id, location_id, quantity) VALUES (?, ?, ?)
                ON DUPLICATE KEY UPDATE quantity = quantity + ?
                """, productId, locationId, quantity, quantity);
    }

    @Override
    public void insertMovement(long productId, long locationId, MovementType type, int quantity,
                               String reason, long userId) {
        update("""
                INSERT INTO stock_movement (product_id, location_id, type, quantity, reason, user_id)
                VALUES (?, ?, ?, ?, ?, ?)
                """, productId, locationId, type, quantity, reason, userId);
    }

    @Override
    public int getQuantity(long productId, long locationId) {
        return (int) queryNumber("SELECT quantity FROM stock WHERE product_id = ? AND location_id = ?",
                productId, locationId);
    }
}
