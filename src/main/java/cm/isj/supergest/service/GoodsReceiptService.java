package cm.isj.supergest.service;

import cm.isj.supergest.dao.GoodsReceiptDao;
import cm.isj.supergest.dao.PurchaseOrderDao;
import cm.isj.supergest.dao.SequenceDao;
import cm.isj.supergest.dao.TransactionManager;
import cm.isj.supergest.exception.BusinessRuleException;
import cm.isj.supergest.exception.NotFoundException;
import cm.isj.supergest.model.GoodsReceipt;
import cm.isj.supergest.model.GoodsReceiptLine;
import cm.isj.supergest.model.Location;
import cm.isj.supergest.model.Product;
import cm.isj.supergest.model.PurchaseOrder;
import cm.isj.supergest.model.User;
import cm.isj.supergest.model.enums.Permission;
import cm.isj.supergest.security.SessionManager;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/** Records deliveries. This is the most important transaction of Module 2. */
public class GoodsReceiptService {

    private static final String NUMBER_PREFIX = "GR";

    private final PurchaseOrderDao orderDao;
    private final GoodsReceiptDao receiptDao;
    private final SequenceDao sequenceDao;
    private final StockService stockService;
    private final TransactionManager transactions;
    private final SessionManager session;
    private final AuditService audit;
    private final Clock clock;

    public GoodsReceiptService(PurchaseOrderDao orderDao, GoodsReceiptDao receiptDao, SequenceDao sequenceDao,
                               StockService stockService, TransactionManager transactions,
                               SessionManager session, AuditService audit, Clock clock) {
        this.orderDao = orderDao;
        this.receiptDao = receiptDao;
        this.sequenceDao = sequenceDao;
        this.stockService = stockService;
        this.transactions = transactions;
        this.session = session;
        this.audit = audit;
        this.clock = clock;
    }

    public List<Location> findLocations() {
        session.require(Permission.GOODS_RECEIVE);
        return stockService.findActiveLocations();
    }

    /**
     * Records one delivery. In a single transaction: locks the order, checks the rules, saves the
     * delivery, increases the stock and changes the status. If any step fails, nothing is saved.
     */
    public GoodsReceipt receive(long orderId, long locationId, List<GoodsReceiptLine> delivered) {
        User user = session.require(Permission.GOODS_RECEIVE);
        if (delivered.isEmpty()) {
            throw new BusinessRuleException("Enter the quantity received for at least one product.");
        }
        return transactions.inTransaction(() -> {
            // The lock makes a second user wait here, then see the quantities saved by the first one.
            PurchaseOrder order = orderDao.findByIdForUpdate(orderId)
                    .orElseThrow(() -> new NotFoundException("This purchase order does not exist."));
            order.requireReceivable();
            for (GoodsReceiptLine line : delivered) {
                checkExpiryDate(order, line);
                order.receive(line.orderLineId(), line.quantity());
            }
            order.updateReceptionStatus();

            LocalDateTime now = LocalDateTime.now(clock);
            GoodsReceipt receipt = new GoodsReceipt(sequenceDao.next(NUMBER_PREFIX, now.getYear()),
                    orderId, locationId, user.getId(), now, delivered);
            receiptDao.insert(receipt);
            increaseStock(order, receipt);
            orderDao.updateStatus(order);
            audit.record(user.getId(), "GOODS_RECEIVED",
                    receipt.getReceiptNumber() + " for " + order.getOrderNumber());
            return receipt;
        });
    }

    private void checkExpiryDate(PurchaseOrder order, GoodsReceiptLine line) {
        Product product = order.getLine(line.orderLineId()).getProduct();
        if (!product.isExpiryTracked()) {
            return;
        }
        if (line.expiryDate() == null) {
            throw new BusinessRuleException("Enter the expiry date of " + product.getName() + ".");
        }
        if (!line.expiryDate().isAfter(LocalDate.now(clock))) {
            throw new BusinessRuleException(product.getName() + " is already expired and must be refused.");
        }
    }

    /** Stock rows are always updated in product order, so two transactions cannot block each other. */
    private void increaseStock(PurchaseOrder order, GoodsReceipt receipt) {
        String reason = "Delivery " + receipt.getReceiptNumber() + " (" + order.getOrderNumber() + ")";
        receipt.getLines().stream()
                .sorted(Comparator.comparingLong(line -> productId(order, line)))
                .forEach(line -> stockService.recordPurchase(productId(order, line),
                        receipt.getLocationId(), line.quantity(), reason, receipt.getReceivedBy()));
    }

    private static long productId(PurchaseOrder order, GoodsReceiptLine line) {
        return order.getLine(line.orderLineId()).getProduct().getId();
    }
}
