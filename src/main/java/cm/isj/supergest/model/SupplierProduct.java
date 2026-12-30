package cm.isj.supergest.model;

/** Link between a supplier and a product it can supply, with this supplier's price. */
public record SupplierProduct(Product product, long supplyPrice) {
}
