package cm.isj.supergest.exception;

import java.util.LinkedHashMap;
import java.util.Map;

/** One or more form fields are invalid. Keeps one message per field for inline display. */
public class ValidationException extends SuperGestException {

    private final Map<String, String> fieldErrors;

    public ValidationException(Map<String, String> fieldErrors) {
        super(String.join("\n", fieldErrors.values()));
        this.fieldErrors = new LinkedHashMap<>(fieldErrors);
    }

    public Map<String, String> getFieldErrors() {
        return Map.copyOf(fieldErrors);
    }
}
