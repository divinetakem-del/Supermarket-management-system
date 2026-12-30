package cm.isj.supergest.service;

import cm.isj.supergest.dao.StockDao;
import cm.isj.supergest.dao.TransactionManager;
import cm.isj.supergest.model.Location;
import cm.isj.supergest.model.enums.MovementType;

import java.util.List;

/** Simple implementation that lets Module 2 work before Module 3 is delivered. */
public class BasicStockService implements StockService {

    private final StockDao stockDao;
    private final TransactionManager transactions;

    public BasicStockService(StockDao stockDao, TransactionManager transactions) {
        this.stockDao = stockDao;
        this.transactions = transactions;
    }

    @Override
    public List<Location> findActiveLocations() {
        return stockDao.findActiveLocations();
    }

    @Override
    public void recordPurchase(long productId, long locationId, int quantity, String reason, long userId) {
        transactions.runInTransaction(() -> {
            stockDao.increase(productId, locationId, quantity);
            stockDao.insertMovement(productId, locationId, MovementType.PURCHASE, quantity, reason, userId);
        });
    }
}
