package cm.isj.supergest.model;

import cm.isj.supergest.model.enums.InvoiceStatus;

import java.time.LocalDate;

/** An invoice sent by a supplier. Its status is calculated, so it can never be wrong. */
public class SupplierInvoice extends BaseEntity {

    private final String invoiceNumber;
    private final long supplierId;
    private final String supplierName;
    private final long orderId;
    private final String orderNumber;
    private final LocalDate invoiceDate;
    private final LocalDate dueDate;
    private final long amount;
    private final long amountPaid;

    public SupplierInvoice(String invoiceNumber, long supplierId, String supplierName, long orderId,
                           String orderNumber, LocalDate invoiceDate, LocalDate dueDate,
                           long amount, long amountPaid) {
        this.invoiceNumber = invoiceNumber;
        this.supplierId = supplierId;
        this.supplierName = supplierName;
        this.orderId = orderId;
        this.orderNumber = orderNumber;
        this.invoiceDate = invoiceDate;
        this.dueDate = dueDate;
        this.amount = amount;
        this.amountPaid = amountPaid;
    }

    public long getBalance() {
        return amount - amountPaid;
    }

    public InvoiceStatus getStatus() {
        if (amountPaid == 0) {
            return InvoiceStatus.UNPAID;
        }
        return getBalance() > 0 ? InvoiceStatus.PARTIALLY_PAID : InvoiceStatus.PAID;
    }

    public boolean isOverdue(LocalDate today) {
        return getBalance() > 0 && dueDate.isBefore(today);
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public long getSupplierId() {
        return supplierId;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public long getOrderId() {
        return orderId;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public LocalDate getInvoiceDate() {
        return invoiceDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public long getAmount() {
        return amount;
    }

    public long getAmountPaid() {
        return amountPaid;
    }
}
