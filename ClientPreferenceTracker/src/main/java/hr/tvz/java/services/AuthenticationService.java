package hr.tvz.java.services;

import at.favre.lib.crypto.bcrypt.BCrypt;
import hr.tvz.java.entities.User;
import hr.tvz.java.exceptions.UnauthorizedAccessException;
import hr.tvz.java.exceptions.ValidationException;
import hr.tvz.java.utils.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
/**
 * Servis za autentifikaciju korisnika.
 */
public class AuthenticationService {
    private static final Logger logger = LoggerFactory.getLogger(AuthenticationService.class);
    private static final String USERS_FILE = "data/users.txt";
    private static AuthenticationService instance;
    private User currentUser;
    private final Map<String, UserCredentials> credentials = new HashMap<>();

    private AuthenticationService() {
        FileUtils.createDataDirectory();
        loadUserCredentials();
    }

    /**
     * Singleton instance.
     */
    public static synchronized AuthenticationService getInstance() {
        if (instance == null) {
            instance = new AuthenticationService();
        }
        return instance;
    }

    /**
     * Prijava korisnika.
     */
    public User login(String username, String password) throws ValidationException {
        logger.info("Pokušaj prijave korisnika: {}", username);

        validateInput(username, password);
        UserCredentials creds = credentials.get(username);

        if (creds == null) {
            logger.warn("Nepostojeći korisnik: {}", username);
            throw new ValidationException("Neispravno korisničko ime ili lozinka");
        }

        if (!BCrypt.verifyer().verify(password.toCharArray(), creds.passwordHash).verified) {
            logger.warn("Neispravna lozinka za korisnika: {}", username);
            throw new ValidationException("Neispravno korisničko ime ili lozinka");
        }

        currentUser = new User(creds.id, creds.fullName, creds.email,
                creds.username, creds.passwordHash, creds.role);
        logger.info("Korisnik {} uspješno prijavljen", username);
        return currentUser;
    }

    /**
     * Odjava korisnika.
     */
    public void logout() {
        if (currentUser != null) {
            logger.info("Korisnik {} odjavljen", currentUser.getUsername());
            currentUser = null;
        }
    }

    /**
     * Dohvaća trenutnog korisnika.
     */
    public User getCurrentUser() {
        if (currentUser == null) {
            throw new UnauthorizedAccessException("Nijedan korisnik nije prijavljen", "ANY");
        }
        return currentUser;
    }

    /**
     * Provjerava ulogu.
     */
    public boolean hasRole(User.Role requiredRole) {
        return currentUser != null && currentUser.getUserRole() == requiredRole;
    }

    private void validateInput(String username, String password) throws ValidationException {
        if (username == null || username.trim().isEmpty()) {
            throw new ValidationException("Korisničko ime ne može biti prazno");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new ValidationException("Lozinka ne može biti prazna");
        }
    }

    private void loadUserCredentials() {
        try {
            Path path = Paths.get(USERS_FILE);
            if (!Files.exists(path)) {
                logger.info("Kreiram default korisnike");
                FileUtils.createDefaultUsersFile(path);
            }

            List<String> lines = Files.readAllLines(path);
            for (String line : lines) {
                if (line.trim().isEmpty() || line.startsWith("#")) continue;
                parseUserLine(line);
            }

            logger.info("Učitano {} korisnika", credentials.size());

            if (credentials.isEmpty()) {
                createDefaultUsersInMemory();
            }
        } catch (IOException e) {
            logger.error("Greška pri učitavanju korisnika", e);
            createDefaultUsersInMemory();
        }
    }

    private void parseUserLine(String line) {
        String[] parts = line.split("\\|");
        if (parts.length == 6) {
            try {
                UserCredentials creds = new UserCredentials(
                        Long.parseLong(parts[0].trim()),
                        parts[1].trim(),
                        parts[2].trim(),
                        parts[3].trim(),
                        parts[4].trim(),
                        User.Role.valueOf(parts[5].trim())
                );
                credentials.put(creds.username, creds);
            } catch (Exception e) {
                logger.error("Greška pri parsiranju: {}", line, e);
            }
        }
    }

    private void createDefaultUsersInMemory() {
        logger.info("Kreiram default korisnike u memoriji");
        String adminHash = BCrypt.withDefaults().hashToString(12, "admin123".toCharArray());
        String analystHash = BCrypt.withDefaults().hashToString(12, "analyst123".toCharArray());

        credentials.put("admin", new UserCredentials(
                1L, "admin", adminHash, "Administrator", "admin@tvz.hr", User.Role.ADMIN));
        credentials.put("analyst", new UserCredentials(
                2L, "analyst", analystHash, "Ana Litic", "ana.litic@tvz.hr", User.Role.ANALYST));
    }

    /**
     * Interna klasa za korisničke podatke.
     */
    private static class UserCredentials {
        final Long id;
        final String username;
        final String passwordHash;
        final String fullName;
        final String email;
        final User.Role role;

        UserCredentials(Long id, String username, String passwordHash,
                        String fullName, String email, User.Role role) {
            this.id = id;
            this.username = username;
            this.passwordHash = passwordHash;
            this.fullName = fullName;
            this.email = email;
            this.role = role;
        }
    }
}