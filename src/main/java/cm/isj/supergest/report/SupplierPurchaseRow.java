package cm.isj.supergest.report;

/** One supplier of the purchases report. Amounts are in FCFA, including VAT. */
public record SupplierPurchaseRow(String supplier, int orders, long ordered, long received,
                                  long invoiced, long paid) {

    public long balance() {
        return invoiced - paid;
    }
}
