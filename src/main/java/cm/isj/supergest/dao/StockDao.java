package cm.isj.supergest.dao;

import cm.isj.supergest.model.Location;
import cm.isj.supergest.model.enums.MovementType;

import java.util.List;

/** Minimum stock access needed by Module 2. Module 3 owns and extends it. */
public interface StockDao {

    List<Location> findActiveLocations();

    void increase(long productId, long locationId, int quantity);

    void insertMovement(long productId, long locationId, MovementType type, int quantity,
                        String reason, long userId);

    int getQuantity(long productId, long locationId);
}
