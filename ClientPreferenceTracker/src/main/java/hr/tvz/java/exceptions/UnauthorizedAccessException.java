package hr.tvz.java.exceptions;
/**
 * Neoznačena iznimka za neovlašteni pristup.
 */
public class UnauthorizedAccessException extends RuntimeException{
    private final String username;
    private final String requiredRole;

    public UnauthorizedAccessException(String username, String requiredRole) {
        super(String.format("Korisnik %s nema potrebnu ulogu: %s",
                username, requiredRole));
        this.username = username;
        this.requiredRole = requiredRole;
    }

    public String getUsername() {
        return username;
    }

    public String getRequiredRole() {
        return requiredRole;
    }
}
