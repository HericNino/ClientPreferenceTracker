package hr.tvz.java.exceptions;

import java.util.List;

/**
 * Označena iznimka za validacijske greške.
 */
public class ValidationException extends Exception{
    private final List<String> validationErrors;

    public ValidationException(String message, List<String> errors) {
        super(message);
        this.validationErrors = errors;
    }

    public ValidationException(String message) {
        super(message);
        this.validationErrors = List.of(message);
    }

    public List<String> getValidationErrors() {
        return validationErrors;
    }

    public String getFormattedErrors() {
        return String.join("\n", validationErrors);
    }


}
