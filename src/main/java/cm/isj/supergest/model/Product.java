package cm.isj.supergest.model;

import cm.isj.supergest.model.enums.UnitOfMeasure;

import java.math.BigDecimal;

/** An article sold by the store. Prices are in whole FCFA, excluding VAT. */
public class Product extends BaseEntity {

    /** Standard Cameroonian VAT rate (business rule BR8). */
    public static final BigDecimal STANDARD_VAT_RATE = new BigDecimal("19.25");

    private String code;
    private String barcode;
    private String name;
    private Category category;
    private UnitOfMeasure unit = UnitOfMeasure.PIECE;
    private long purchasePrice;
    private long sellingPrice;
    private BigDecimal vatRate = STANDARD_VAT_RATE;
    private int reorderLevel;
    private boolean expiryTracked;
    private boolean active = true;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public UnitOfMeasure getUnit() {
        return unit;
    }

    public void setUnit(UnitOfMeasure unit) {
        this.unit = unit;
    }

    public long getPurchasePrice() {
        return purchasePrice;
    }

    public void setPurchasePrice(long purchasePrice) {
        this.purchasePrice = purchasePrice;
    }

    public long getSellingPrice() {
        return sellingPrice;
    }

    public void setSellingPrice(long sellingPrice) {
        this.sellingPrice = sellingPrice;
    }

    public BigDecimal getVatRate() {
        return vatRate;
    }

    public void setVatRate(BigDecimal vatRate) {
        this.vatRate = vatRate;
    }

    public int getReorderLevel() {
        return reorderLevel;
    }

    public void setReorderLevel(int reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    public boolean isExpiryTracked() {
        return expiryTracked;
    }

    public void setExpiryTracked(boolean expiryTracked) {
        this.expiryTracked = expiryTracked;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return code + " - " + name;
    }
}
