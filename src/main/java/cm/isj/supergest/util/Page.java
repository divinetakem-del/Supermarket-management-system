package cm.isj.supergest.util;

import java.util.List;

/**
 * One page of search results. Generic: works for products, suppliers, orders...
 *
 * @param number index of the page, starting at 0
 */
public record Page<T>(List<T> items, int number, int size, long total) {

    public Page {
        items = List.copyOf(items);
    }

    public int pageCount() {
        return (int) Math.max(1, (total + size - 1) / size);
    }
}
