package cm.isj.supergest.service;

import cm.isj.supergest.model.Location;

import java.util.List;

/**
 * Contract between Module 2 and Module 3. Purchasing only says "these goods came in";
 * how stock is stored is Module 3's business. Student 3 can replace the implementation
 * without any change in Module 2.
 */
public interface StockService {

    List<Location> findActiveLocations();

    /** Adds purchased goods to stock and logs the movement. Joins the caller's transaction. */
    void recordPurchase(long productId, long locationId, int quantity, String reason, long userId);
}
