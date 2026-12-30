package cm.isj.supergest.service;

import cm.isj.supergest.dao.GoodsReceiptDao;
import cm.isj.supergest.dao.PurchaseOrderDao;
import cm.isj.supergest.dao.SequenceDao;
import cm.isj.supergest.dao.SupplierDao;
import cm.isj.supergest.dao.TransactionManager;
import cm.isj.supergest.exception.BusinessRuleException;
import cm.isj.supergest.exception.NotFoundException;
import cm.isj.supergest.model.DeliveryRow;
import cm.isj.supergest.model.Product;
import cm.isj.supergest.model.PurchaseOrder;
import cm.isj.supergest.model.PurchaseOrderLine;
import cm.isj.supergest.model.Supplier;
import cm.isj.supergest.model.SupplierProduct;
import cm.isj.supergest.model.User;
import cm.isj.supergest.model.enums.Permission;
import cm.isj.supergest.model.enums.PurchaseOrderStatus;
import cm.isj.supergest.security.SessionManager;
import cm.isj.supergest.util.Formats;
import cm.isj.supergest.util.Page;
import cm.isj.supergest.util.Validator;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Life cycle of purchase orders before the goods arrive: draft, send, cancel. */
public class PurchaseOrderService {

    private static final String NUMBER_PREFIX = "PO";
    private static final int MAX_QUANTITY = 100_000;
    private static final long MAX_UNIT_COST = 100_000_000;

    private final PurchaseOrderDao orderDao;
    private final SupplierDao supplierDao;
    private final GoodsReceiptDao receiptDao;
    private final SequenceDao sequenceDao;
    private final TransactionManager transactions;
    private final SessionManager session;
    private final AuditService audit;
    private final Clock clock;

    public PurchaseOrderService(PurchaseOrderDao orderDao, SupplierDao supplierDao, GoodsReceiptDao receiptDao,
                                SequenceDao sequenceDao, TransactionManager transactions,
                                SessionManager session, AuditService audit, Clock clock) {
        this.orderDao = orderDao;
        this.supplierDao = supplierDao;
        this.receiptDao = receiptDao;
        this.sequenceDao = sequenceDao;
        this.transactions = transactions;
        this.session = session;
        this.audit = audit;
        this.clock = clock;
    }

    public Page<PurchaseOrder> search(String keyword, PurchaseOrderStatus status,
                                      LocalDate from, LocalDate to, int page, int size) {
        session.require(Permission.PURCHASE_ORDER_VIEW);
        return orderDao.search(keyword, status, from, to, page, size);
    }

    public PurchaseOrder findById(long orderId) {
        session.require(Permission.PURCHASE_ORDER_VIEW);
        return orderDao.findById(orderId).orElseThrow(PurchaseOrderService::notFound);
    }

    public List<DeliveryRow> findDeliveries(long orderId) {
        session.require(Permission.PURCHASE_ORDER_VIEW);
        return receiptDao.findDeliveries(orderId);
    }

    public PurchaseOrder createDraft(long supplierId, LocalDate expectedDate, String notes, List<OrderItem> items) {
        User user = session.require(Permission.PURCHASE_ORDER_CREATE);
        LocalDate today = LocalDate.now(clock);
        validate(expectedDate, today, notes, items);
        return transactions.inTransaction(() -> {
            Supplier supplier = findActiveSupplier(supplierId);
            List<PurchaseOrderLine> lines = buildLines(supplier, items);
            String number = sequenceDao.next(NUMBER_PREFIX, today.getYear());
            PurchaseOrder order = new PurchaseOrder(number, supplier, today, user.getId());
            order.setExpectedDate(expectedDate);
            order.setNotes(notes);
            order.replaceLines(lines);
            orderDao.insert(order);
            return order;
        });
    }

    public PurchaseOrder updateDraft(long orderId, long supplierId, LocalDate expectedDate, String notes,
                                     List<OrderItem> items) {
        session.require(Permission.PURCHASE_ORDER_CREATE);
        return transactions.inTransaction(() -> {
            PurchaseOrder order = findAndLock(orderId);
            order.requireDraft();
            validate(expectedDate, order.getOrderDate(), notes, items);
            Supplier supplier = findActiveSupplier(supplierId);
            order.setSupplier(supplier);
            order.setExpectedDate(expectedDate);
            order.setNotes(notes);
            order.replaceLines(buildLines(supplier, items));
            orderDao.updateDraft(order);
            return order;
        });
    }

    /** The manager approves a draft; it becomes an official order sent to the supplier. */
    public void send(long orderId) {
        User manager = session.require(Permission.PURCHASE_ORDER_APPROVE);
        transactions.runInTransaction(() -> {
            PurchaseOrder order = findAndLock(orderId);
            findActiveSupplier(order.getSupplier().getId());
            for (PurchaseOrderLine line : order.getLines()) {
                if (!line.getProduct().isActive()) {
                    throw new BusinessRuleException(line.getProduct().getName() + " is no longer active.");
                }
            }
            order.send(manager.getId(), LocalDateTime.now(clock));
            orderDao.updateStatus(order);
            audit.record(manager.getId(), "PURCHASE_ORDER_SENT", order.getOrderNumber());
        });
    }

    /** A draft can be cancelled by its author's role; an order already sent only by a manager. */
    public void cancel(long orderId) {
        User user = session.require(Permission.PURCHASE_ORDER_CREATE);
        transactions.runInTransaction(() -> {
            PurchaseOrder order = findAndLock(orderId);
            if (order.getStatus() != PurchaseOrderStatus.DRAFT) {
                session.require(Permission.PURCHASE_ORDER_APPROVE);
            }
            order.cancel();
            orderDao.updateStatus(order);
            audit.record(user.getId(), "PURCHASE_ORDER_CANCELLED", order.getOrderNumber());
        });
    }

    private static void validate(LocalDate expectedDate, LocalDate orderDate, String notes, List<OrderItem> items) {
        Validator validator = new Validator()
                .check(expectedDate == null || !expectedDate.isBefore(orderDate), "expectedDate",
                        "Expected date cannot be before the order date.")
                .optional(notes, "notes", "Notes", 300)
                .check(!items.isEmpty(), "lines", "Add at least one product to the order.");
        for (OrderItem item : items) {
            validator.check(item.quantity() > 0 && item.quantity() <= MAX_QUANTITY, "lines",
                    "Every quantity must be between 1 and " + Formats.number(MAX_QUANTITY) + ".");
            validator.check(item.unitCost() > 0 && item.unitCost() <= MAX_UNIT_COST, "lines",
                    "Every unit cost must be between 1 and " + Formats.money(MAX_UNIT_COST) + ".");
        }
        validator.throwIfInvalid();
    }

    /** Only products linked to the supplier can be ordered. The VAT rate comes from the product. */
    private List<PurchaseOrderLine> buildLines(Supplier supplier, List<OrderItem> items) {
        Map<Long, Product> supplied = new HashMap<>();
        for (SupplierProduct link : supplierDao.findProducts(supplier.getId())) {
            supplied.put(link.product().getId(), link.product());
        }
        List<PurchaseOrderLine> lines = new ArrayList<>();
        for (OrderItem item : items) {
            Product product = supplied.get(item.productId());
            if (product == null) {
                throw new BusinessRuleException("One of the products is not supplied by " + supplier.getName() + ".");
            }
            if (!product.isActive()) {
                throw new BusinessRuleException(product.getName() + " is not active.");
            }
            lines.add(new PurchaseOrderLine(product, item.quantity(), item.unitCost(), product.getVatRate()));
        }
        return lines;
    }

    private Supplier findActiveSupplier(long supplierId) {
        Supplier supplier = supplierDao.findById(supplierId)
                .orElseThrow(() -> new NotFoundException("This supplier does not exist."));
        if (!supplier.isActive()) {
            throw new BusinessRuleException("The supplier " + supplier.getName() + " is not active.");
        }
        return supplier;
    }

    private PurchaseOrder findAndLock(long orderId) {
        return orderDao.findByIdForUpdate(orderId).orElseThrow(PurchaseOrderService::notFound);
    }

    private static NotFoundException notFound() {
        return new NotFoundException("This purchase order does not exist.");
    }
}
