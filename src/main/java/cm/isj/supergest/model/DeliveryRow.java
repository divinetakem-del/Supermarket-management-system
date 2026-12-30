package cm.isj.supergest.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** One row of the delivery history shown on an order. */
public record DeliveryRow(String receiptNumber, LocalDateTime receivedAt, String receivedBy,
                          String location, String product, int quantity, LocalDate expiryDate) {
}
