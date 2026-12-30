package cm.isj.supergest.service;

/** What the user enters for one line of a purchase order. */
public record OrderItem(long productId, int quantity, long unitCost) {
}
