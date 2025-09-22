package hr.tvz.java.entities;
/**
 * Entitet koji predstavlja korisnika aplikacije.
 */
public class User extends Person {
    private String username;
    private String passwordHash;
    private Role role;
    private boolean active;

    public enum Role {
        ADMIN("Administrator"),
        ANALYST("Analitičar");

        private final String displayName;

        Role(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    public User(Long id, String name, String email, String username,
                String passwordHash, Role role) {
        super(id, name, email);
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.active = true;
    }

    /**
     * Vraća string reprezentaciju uloge (za Person interface).
     */
    @Override
    public String getRole() {
        return role.name();
    }

    /**
     * Vraća Role enum.
     */
    public Role getUserRole() {  // PROMIJENJENO IME METODE!
        return role;
    }

    @Override
    public String getFullInfo() {
        return String.format("User: %s (%s) - Role: %s",
                name, username, role.getDisplayName());
    }

    public boolean hasPermission(String permission) {
        return switch (role) {
            case ADMIN -> true; // Admin ima sve dozvole
            case ANALYST -> permission.startsWith("READ") ||
                    permission.equals("ANALYZE");
        };
    }

    // Getteri i setteri
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void setRole(Role role) { this.role = role; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}