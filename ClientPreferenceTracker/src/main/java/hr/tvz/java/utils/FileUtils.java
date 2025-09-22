package hr.tvz.java.utils;

import at.favre.lib.crypto.bcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

/**
 * Pomoćna klasa za rad s datotekama.
 */
public class FileUtils {
    private FileUtils() {
        // Utility class; prevent instantiation
    }
    private static final Logger logger = LoggerFactory.getLogger(FileUtils.class);

    /**
     * Kreira data direktorij.
     */
    public static void createDataDirectory() {
        try {
            Path dataDir = Paths.get("data");
            if (!Files.exists(dataDir)) {
                Files.createDirectories(dataDir);
                logger.info("Kreiran data direktorij");
            }
        } catch (IOException e) {
            logger.error("Greška pri kreiranju data direktorija", e);
        }
    }

    /**
     * Kreira datoteku s default korisnicima.
     */
    public static void createDefaultUsersFile(Path path) throws IOException {
        Files.createDirectories(path.getParent());

        String adminHash = BCrypt.withDefaults().hashToString(12, "admin123".toCharArray());
        String analystHash = BCrypt.withDefaults().hashToString(12, "analyst123".toCharArray());

        List<String> lines = Arrays.asList(
                "# Format: ID|USERNAME|PASSWORD_HASH|FULL_NAME|EMAIL|ROLE",
                "1|admin|" + adminHash + "|Administrator|admin@tvz.hr|ADMIN",
                "2|analyst|" + analystHash + "|Ana Litic|ana.litic@tvz.hr|ANALYST"
        );

        Files.write(path, lines);
        logger.info("Kreirana datoteka s default korisnicima");
    }
}