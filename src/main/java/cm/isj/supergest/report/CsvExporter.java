package cm.isj.supergest.report;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

/** Writes any Report to a CSV file that Excel opens correctly. */
public class CsvExporter {

    private static final String SEPARATOR = ";";
    /** Tells Excel that the file is in UTF-8, so accents are displayed correctly. */
    private static final char BYTE_ORDER_MARK = '\uFEFF';

    public void export(Report report, Path file) {
        try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            writer.write(BYTE_ORDER_MARK);
            writer.write(line(List.of(report.title())));
            writer.write(line(report.headers()));
            for (List<String> row : report.rows()) {
                writer.write(line(row));
            }
        } catch (IOException e) {
            throw new UncheckedIOException("The file could not be written. Is it open in Excel?", e);
        }
    }

    private static String line(List<String> cells) {
        return cells.stream().map(CsvExporter::escape).collect(Collectors.joining(SEPARATOR)) + "\r\n";
    }

    private static String escape(String cell) {
        // A cell starting with = + @ would be executed as a formula by Excel.
        String safe = cell.matches("^[=+@].*") ? "'" + cell : cell;
        if (safe.contains(SEPARATOR) || safe.contains("\"") || safe.contains("\n")) {
            return "\"" + safe.replace("\"", "\"\"") + "\"";
        }
        return safe;
    }
}
