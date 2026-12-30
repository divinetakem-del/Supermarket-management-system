package cm.isj.supergest.util;

import java.math.BigDecimal;

/** Converts the text typed in a form into typed values. Errors go to the Validator. */
public class FormReader {

    private final Validator validator;

    public FormReader(Validator validator) {
        this.validator = validator;
    }

    /** Trims the text. An empty field becomes null. */
    public static String text(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    /** Reads a whole amount in FCFA. "12 500" and "12500" are both accepted. */
    public long amount(String value, String field, String label) {
        try {
            return Long.parseLong(digits(value));
        } catch (NumberFormatException e) {
            validator.check(false, field, label + " must be a whole number.");
            return 0;
        }
    }

    public int integer(String value, String field, String label) {
        try {
            return Integer.parseInt(digits(value));
        } catch (NumberFormatException e) {
            validator.check(false, field, label + " must be a whole number.");
            return 0;
        }
    }

    /** Reads a rate such as 19.25 (a comma is accepted too). */
    public BigDecimal decimal(String value, String field, String label) {
        try {
            return new BigDecimal(digits(value).replace(',', '.'));
        } catch (NumberFormatException e) {
            validator.check(false, field, label + " must be a number.");
            return BigDecimal.ZERO;
        }
    }

    private static String digits(String value) {
        return value == null ? "" : value.replaceAll("[\\s\\u00A0\\u202F]", "");
    }
}
