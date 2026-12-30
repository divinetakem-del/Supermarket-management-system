package cm.isj.supergest.model.enums;

/** Why a stock quantity changed. Module 2 only creates PURCHASE movements. */
public enum MovementType {
    PURCHASE, SALE, RETURN, TRANSFER, ADJUSTMENT
}
