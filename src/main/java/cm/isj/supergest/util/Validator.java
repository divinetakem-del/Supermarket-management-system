package cm.isj.supergest.util;

import cm.isj.supergest.exception.ValidationException;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Collects every invalid field, then throws a single ValidationException,
 * so the user sees all the mistakes of a form at once.
 */
public class Validator {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern PHONE = Pattern.compile("^\\+?[0-9 ]{9,18}$");

    private final Map<String, String> errors = new LinkedHashMap<>();

    /** Records the message when the condition is false. The first error of a field is kept. */
    public Validator check(boolean condition, String field, String message) {
        if (!condition) {
            errors.putIfAbsent(field, message);
        }
        return this;
    }

    public Validator required(String value, String field, String label, int maxLength) {
        check(!isBlank(value), field, label + " is required.");
        return optional(value, field, label, maxLength);
    }

    public Validator optional(String value, String field, String label, int maxLength) {
        return check(value == null || value.length() <= maxLength, field,
                label + " must not exceed " + maxLength + " characters.");
    }

    public Validator email(String value, String field) {
        return check(isBlank(value) || EMAIL.matcher(value).matches(), field,
                "Email address is not valid.");
    }

    public Validator phone(String value, String field) {
        return check(isBlank(value) || PHONE.matcher(value).matches(), field,
                "Phone must contain 9 to 18 digits, for example +237 677 00 00 00.");
    }

    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    public void throwIfInvalid() {
        if (hasErrors()) {
            throw new ValidationException(errors);
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
