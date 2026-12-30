package cm.isj.supergest.model;

import java.time.LocalDate;

/** Quantity delivered for one line of the order. The expiry date is null when not tracked. */
public record GoodsReceiptLine(long orderLineId, int quantity, LocalDate expiryDate) {
}
