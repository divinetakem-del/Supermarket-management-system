package cm.isj.supergest.model;

import java.time.LocalDateTime;
import java.util.List;

/** One delivery. An order can have several of them. */
public class GoodsReceipt extends BaseEntity {

    private final String receiptNumber;
    private final long orderId;
    private final long locationId;
    private final long receivedBy;
    private final LocalDateTime receivedAt;
    private final List<GoodsReceiptLine> lines;

    public GoodsReceipt(String receiptNumber, long orderId, long locationId, long receivedBy,
                        LocalDateTime receivedAt, List<GoodsReceiptLine> lines) {
        this.receiptNumber = receiptNumber;
        this.orderId = orderId;
        this.locationId = locationId;
        this.receivedBy = receivedBy;
        this.receivedAt = receivedAt;
        this.lines = List.copyOf(lines);
    }

    public String getReceiptNumber() {
        return receiptNumber;
    }

    public long getOrderId() {
        return orderId;
    }

    public long getLocationId() {
        return locationId;
    }

    public long getReceivedBy() {
        return receivedBy;
    }

    public LocalDateTime getReceivedAt() {
        return receivedAt;
    }

    public List<GoodsReceiptLine> getLines() {
        return lines;
    }
}
