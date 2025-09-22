package hr.tvz.java.exceptions;

/**
 * Neprovjerena (runtime) iznimka bačena kada inicijalizacija ReportGeneratorThread-a ne uspije.
 */
public class ReportInitializationException extends RuntimeException {
    public ReportInitializationException(String message, Throwable cause) {
        super(message, cause);
    }
}
