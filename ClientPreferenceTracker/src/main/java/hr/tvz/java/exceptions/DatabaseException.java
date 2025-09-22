package hr.tvz.java.exceptions;
/**
 * Označena iznimka za probleme s bazom podataka.
 */
public class DatabaseException extends Exception{
    private final String errorCode;

    public DatabaseException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public DatabaseException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
