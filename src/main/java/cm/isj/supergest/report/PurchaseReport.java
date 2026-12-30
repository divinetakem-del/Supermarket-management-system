package cm.isj.supergest.report;

import cm.isj.supergest.util.Formats;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.ToLongFunction;

/** Purchases and supplier report, for the orders placed during a period. */
public record PurchaseReport(LocalDate from, LocalDate to, List<SupplierPurchaseRow> suppliers)
        implements Report {

    public PurchaseReport {
        suppliers = List.copyOf(suppliers);
    }

    public long total(ToLongFunction<SupplierPurchaseRow> column) {
        return suppliers.stream().mapToLong(column).sum();
    }

    @Override
    public String title() {
        return "Purchases by supplier, orders from " + Formats.date(from) + " to " + Formats.date(to);
    }

    @Override
    public List<String> headers() {
        return List.of("Supplier", "Orders", "Ordered (FCFA incl. VAT)", "Received (FCFA incl. VAT)",
                "Invoiced (FCFA)", "Paid (FCFA)", "Balance due (FCFA)");
    }

    @Override
    public List<List<String>> rows() {
        List<List<String>> rows = new ArrayList<>();
        for (SupplierPurchaseRow row : suppliers) {
            rows.add(line(row.supplier(), row.orders(), row.ordered(), row.received(),
                    row.invoiced(), row.paid(), row.balance()));
        }
        rows.add(line("TOTAL", total(SupplierPurchaseRow::orders), total(SupplierPurchaseRow::ordered),
                total(SupplierPurchaseRow::received), total(SupplierPurchaseRow::invoiced),
                total(SupplierPurchaseRow::paid), total(SupplierPurchaseRow::balance)));
        return rows;
    }

    private static List<String> line(String label, long... values) {
        List<String> cells = new ArrayList<>();
        cells.add(label);
        for (long value : values) {
            cells.add(Long.toString(value));
        }
        return cells;
    }
}
