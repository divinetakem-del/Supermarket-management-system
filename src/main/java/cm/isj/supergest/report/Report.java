package cm.isj.supergest.report;

import java.util.List;

/**
 * Any report that can be shown or exported as a table. The reports of Modules 3 and 4
 * can implement it too: CsvExporter then works for them without modification.
 */
public interface Report {

    String title();

    List<String> headers();

    List<List<String>> rows();
}
