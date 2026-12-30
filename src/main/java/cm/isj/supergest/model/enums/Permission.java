package cm.isj.supergest.model.enums;

/** One operation that a role may or may not perform. Checked in the service layer. */
public enum Permission {
    PRODUCT_VIEW,
    PRODUCT_MANAGE,
    SUPPLIER_VIEW,
    SUPPLIER_MANAGE,
    PURCHASE_ORDER_VIEW,
    PURCHASE_ORDER_CREATE,
    /** Approve a draft and send it to the supplier, or cancel an order already sent. */
    PURCHASE_ORDER_APPROVE,
    GOODS_RECEIVE,
    INVOICE_MANAGE,
    PURCHASE_REPORT_VIEW
}
