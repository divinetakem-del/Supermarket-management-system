package cm.isj.supergest.dao.jdbc;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds the WHERE part of a search. Only fixed SQL written by the developer is added to
 * the text; the values typed by the user stay in the parameter list.
 */
class SearchFilter {

    private final List<String> conditions = new ArrayList<>();
    private final List<Object> parameters = new ArrayList<>();

    /** Adds a condition and the values of its ? markers. */
    void and(String condition, Object... values) {
        conditions.add(condition);
        parameters.addAll(List.of(values));
    }

    String where() {
        return conditions.isEmpty() ? "" : " WHERE " + String.join(" AND ", conditions);
    }

    Object[] parameters() {
        return parameters.toArray();
    }

    /** The parameters of the filter followed by those of LIMIT ? OFFSET ?. */
    Object[] parametersWithPage(int page, int size) {
        List<Object> all = new ArrayList<>(parameters);
        all.add(size);
        all.add((long) page * size);
        return all.toArray();
    }
}
