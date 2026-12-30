package cm.isj.supergest.model;

import cm.isj.supergest.exception.BusinessRuleException;
import cm.isj.supergest.exception.NotFoundException;
import cm.isj.supergest.model.enums.PurchaseOrderStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * An order placed with a supplier. The order owns its lines (composition) and
 * protects its own status: there is no public setter that could break the state machine.
 */
public class PurchaseOrder extends BaseEntity {

    private final String orderNumber;
    private final long createdBy;
    private Supplier supplier;
    private final LocalDate orderDate;
    private LocalDate expectedDate;
    private String notes;
    private PurchaseOrderStatus status;
    private Long approvedBy;
    private LocalDateTime sentAt;
    private final List<PurchaseOrderLine> lines = new ArrayList<>();

    /** Creates a new draft. */
    public PurchaseOrder(String orderNumber, Supplier supplier, LocalDate orderDate, long createdBy) {
        this(orderNumber, supplier, orderDate, createdBy, PurchaseOrderStatus.DRAFT, null, null);
    }

    /** Rebuilds an order read from the database. */
    public PurchaseOrder(String orderNumber, Supplier supplier, LocalDate orderDate, long createdBy,
                         PurchaseOrderStatus status, Long approvedBy, LocalDateTime sentAt) {
        this.orderNumber = orderNumber;
        this.supplier = supplier;
        this.orderDate = orderDate;
        this.createdBy = createdBy;
        this.status = status;
        this.approvedBy = approvedBy;
        this.sentAt = sentAt;
    }

    // ----- state machine -------------------------------------------------

    public void send(long managerId, LocalDateTime when) {
        if (lines.isEmpty()) {
            throw new BusinessRuleException("An order without any product cannot be sent.");
        }
        moveTo(PurchaseOrderStatus.SENT);
        this.approvedBy = managerId;
        this.sentAt = when;
    }

    public void cancel() {
        moveTo(PurchaseOrderStatus.CANCELLED);
    }

    /** Adds a delivered quantity to one line. Call {@link #updateReceptionStatus()} afterwards. */
    public void receive(long lineId, int quantity) {
        requireReceivable();
        PurchaseOrderLine line = getLine(lineId);
        if (quantity <= 0) {
            throw new BusinessRuleException("The quantity received must be greater than zero.");
        }
        if (quantity > line.getQuantityOutstanding()) {
            throw new BusinessRuleException("Only " + line.getQuantityOutstanding() + " of "
                    + line.getProduct().getName() + " are still expected, but " + quantity
                    + " were entered.");
        }
        line.setQuantityReceived(line.getQuantityReceived() + quantity);
    }

    /** Becomes RECEIVED when nothing is outstanding, otherwise PARTIALLY_RECEIVED. */
    public void updateReceptionStatus() {
        boolean complete = lines.stream().allMatch(line -> line.getQuantityOutstanding() == 0);
        moveTo(complete ? PurchaseOrderStatus.RECEIVED : PurchaseOrderStatus.PARTIALLY_RECEIVED);
    }

    /** Business rule BR5. */
    public void requireReceivable() {
        if (!status.canBeReceived()) {
            throw new BusinessRuleException("Order " + orderNumber + " is \"" + status
                    + "\". Only sent or partially received orders can be received.");
        }
    }

    public void requireDraft() {
        if (status != PurchaseOrderStatus.DRAFT) {
            throw new BusinessRuleException("Order " + orderNumber + " is \"" + status
                    + "\". Only a draft can be modified.");
        }
    }

    private void moveTo(PurchaseOrderStatus target) {
        if (!status.canMoveTo(target)) {
            throw new BusinessRuleException("Order " + orderNumber + " cannot go from \""
                    + status + "\" to \"" + target + "\".");
        }
        status = target;
    }

    // ----- lines and totals ----------------------------------------------

    public void addLine(PurchaseOrderLine line) {
        boolean alreadyPresent = lines.stream()
                .anyMatch(existing -> existing.getProduct().equals(line.getProduct()));
        if (alreadyPresent) {
            throw new BusinessRuleException(line.getProduct().getName()
                    + " is already in this order. Change its quantity instead.");
        }
        lines.add(line);
    }

    public void replaceLines(List<PurchaseOrderLine> newLines) {
        requireDraft();
        lines.clear();
        newLines.forEach(this::addLine);
    }

    public PurchaseOrderLine getLine(long lineId) {
        return lines.stream()
                .filter(line -> line.getId() == lineId)
                .findFirst()
                .orElseThrow(() -> new NotFoundException("This line does not belong to order " + orderNumber + "."));
    }

    /** Read-only view: lines can only be changed through the methods of the order. */
    public List<PurchaseOrderLine> getLines() {
        return Collections.unmodifiableList(lines);
    }

    public long getTotalExcludingVat() {
        return lines.stream().mapToLong(PurchaseOrderLine::getTotalExcludingVat).sum();
    }

    public long getTotalVat() {
        return lines.stream().mapToLong(PurchaseOrderLine::getVat).sum();
    }

    public long getTotalIncludingVat() {
        return getTotalExcludingVat() + getTotalVat();
    }

    public long getReceivedValue() {
        return lines.stream().mapToLong(PurchaseOrderLine::getReceivedValue).sum();
    }

    // ----- accessors -----------------------------------------------------

    public String getOrderNumber() {
        return orderNumber;
    }

    public Supplier getSupplier() {
        return supplier;
    }

    public void setSupplier(Supplier supplier) {
        requireDraft();
        this.supplier = supplier;
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public LocalDate getExpectedDate() {
        return expectedDate;
    }

    public void setExpectedDate(LocalDate expectedDate) {
        this.expectedDate = expectedDate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public PurchaseOrderStatus getStatus() {
        return status;
    }

    public long getCreatedBy() {
        return createdBy;
    }

    public Long getApprovedBy() {
        return approvedBy;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    @Override
    public String toString() {
        return orderNumber;
    }
}
