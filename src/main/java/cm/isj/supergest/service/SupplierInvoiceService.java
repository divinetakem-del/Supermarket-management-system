package cm.isj.supergest.service;

import cm.isj.supergest.dao.PurchaseOrderDao;
import cm.isj.supergest.dao.SupplierInvoiceDao;
import cm.isj.supergest.dao.TransactionManager;
import cm.isj.supergest.exception.BusinessRuleException;
import cm.isj.supergest.exception.DuplicateException;
import cm.isj.supergest.exception.NotFoundException;
import cm.isj.supergest.model.PurchaseOrder;
import cm.isj.supergest.model.Supplier;
import cm.isj.supergest.model.SupplierInvoice;
import cm.isj.supergest.model.User;
import cm.isj.supergest.model.enums.Permission;
import cm.isj.supergest.model.payment.Payment;
import cm.isj.supergest.security.SessionManager;
import cm.isj.supergest.util.Formats;
import cm.isj.supergest.util.Page;
import cm.isj.supergest.util.Validator;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/** Supplier invoices and their payments. */
public class SupplierInvoiceService {

    private final SupplierInvoiceDao invoiceDao;
    private final PurchaseOrderDao orderDao;
    private final TransactionManager transactions;
    private final SessionManager session;
    private final AuditService audit;
    private final Clock clock;

    public SupplierInvoiceService(SupplierInvoiceDao invoiceDao, PurchaseOrderDao orderDao,
                                  TransactionManager transactions, SessionManager session,
                                  AuditService audit, Clock clock) {
        this.invoiceDao = invoiceDao;
        this.orderDao = orderDao;
        this.transactions = transactions;
        this.session = session;
        this.audit = audit;
        this.clock = clock;
    }

    public Page<SupplierInvoice> search(String keyword, boolean unpaidOnly, int page, int size) {
        session.require(Permission.INVOICE_MANAGE);
        return invoiceDao.search(keyword, unpaidOnly, page, size);
    }

    /** What can still be invoiced: the value delivered minus the invoices already registered. */
    public long amountToInvoice(PurchaseOrder order) {
        session.require(Permission.INVOICE_MANAGE);
        return order.getReceivedValue() - invoiceDao.totalInvoiced(order.getId());
    }

    /** Registers an invoice. The store never accepts to pay for goods it has not received. */
    public SupplierInvoice register(long orderId, String invoiceNumber, LocalDate invoiceDate, long amount) {
        User user = session.require(Permission.INVOICE_MANAGE);
        new Validator()
                .required(invoiceNumber, "invoiceNumber", "Invoice number", 40)
                .check(invoiceDate != null, "invoiceDate", "Invoice date is required.")
                .check(invoiceDate == null || !invoiceDate.isAfter(LocalDate.now(clock)), "invoiceDate",
                        "Invoice date cannot be in the future.")
                .check(amount > 0, "amount", "Amount must be greater than zero.")
                .throwIfInvalid();
        return transactions.inTransaction(() -> {
            PurchaseOrder order = orderDao.findByIdForUpdate(orderId)
                    .orElseThrow(() -> new NotFoundException("This purchase order does not exist."));
            Supplier supplier = order.getSupplier();
            long remaining = amountToInvoice(order);
            if (amount > remaining) {
                throw new BusinessRuleException("The invoice exceeds the value of the goods received. "
                        + "Maximum for " + order.getOrderNumber() + ": " + Formats.money(remaining) + ".");
            }
            if (invoiceDao.numberExists(supplier.getId(), invoiceNumber)) {
                throw new DuplicateException("Invoice " + invoiceNumber + " of " + supplier.getName()
                        + " is already registered.");
            }
            LocalDate dueDate = invoiceDate.plusDays(supplier.getPaymentTermsDays());
            SupplierInvoice invoice = new SupplierInvoice(invoiceNumber, supplier.getId(), supplier.getName(),
                    orderId, order.getOrderNumber(), invoiceDate, dueDate, amount, 0);
            invoiceDao.insert(invoice, user.getId());
            return invoice;
        });
    }

    /** Records a payment, full or partial. The payment object validates its own details. */
    public void pay(long invoiceId, Payment payment) {
        User user = session.require(Permission.INVOICE_MANAGE);
        Validator validator = new Validator();
        payment.validate(validator);
        validator.check(payment.getDate() == null || !payment.getDate().isAfter(LocalDate.now(clock)), "date",
                "Payment date cannot be in the future.");
        validator.throwIfInvalid();
        transactions.runInTransaction(() -> {
            SupplierInvoice invoice = invoiceDao.findByIdForUpdate(invoiceId)
                    .orElseThrow(() -> new NotFoundException("This invoice does not exist."));
            if (payment.getAmount() > invoice.getBalance()) {
                throw new BusinessRuleException("The payment exceeds the balance due ("
                        + Formats.money(invoice.getBalance()) + ").");
            }
            invoiceDao.insertPayment(invoiceId, payment, user.getId());
            audit.record(user.getId(), "SUPPLIER_PAYMENT", invoice.getInvoiceNumber() + ": "
                    + Formats.money(payment.getAmount()) + " by " + payment.getMethod());
        });
    }

    public List<Payment> findPayments(long invoiceId) {
        session.require(Permission.INVOICE_MANAGE);
        return invoiceDao.findPayments(invoiceId);
    }
}
