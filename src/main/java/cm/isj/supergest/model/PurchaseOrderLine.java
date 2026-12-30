package cm.isj.supergest.model;

import cm.isj.supergest.util.Money;

import java.math.BigDecimal;

/** One product of a purchase order, with the price agreed at the time of the order. */
public class PurchaseOrderLine extends BaseEntity {

    private final Product product;
    private final int quantityOrdered;
    private final long unitCost;
    private final BigDecimal vatRate;
    private int quantityReceived;

    public PurchaseOrderLine(Product product, int quantityOrdered, long unitCost, BigDecimal vatRate) {
        this.product = product;
        this.quantityOrdered = quantityOrdered;
        this.unitCost = unitCost;
        this.vatRate = vatRate;
    }

    public long getTotalExcludingVat() {
        return quantityOrdered * unitCost;
    }

    public long getVat() {
        return Money.vat(getTotalExcludingVat(), vatRate);
    }

    /** Value, including VAT, of what has really been delivered. */
    public long getReceivedValue() {
        long value = quantityReceived * unitCost;
        return value + Money.vat(value, vatRate);
    }

    public int getQuantityOutstanding() {
        return quantityOrdered - quantityReceived;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantityOrdered() {
        return quantityOrdered;
    }

    public long getUnitCost() {
        return unitCost;
    }

    public BigDecimal getVatRate() {
        return vatRate;
    }

    public int getQuantityReceived() {
        return quantityReceived;
    }

    public void setQuantityReceived(int quantityReceived) {
        this.quantityReceived = quantityReceived;
    }
}
