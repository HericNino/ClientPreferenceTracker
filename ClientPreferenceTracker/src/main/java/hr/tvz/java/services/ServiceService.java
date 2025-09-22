package hr.tvz.java.services;

import hr.tvz.java.database.DatabaseConnection;
import hr.tvz.java.entities.Service;
import hr.tvz.java.exceptions.DatabaseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Servis za rad s uslugama.
 */
public class ServiceService {
    private static final Logger logger = LoggerFactory.getLogger(ServiceService.class);
    private final DatabaseConnection dbConnection;

    public ServiceService() throws DatabaseException {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    public List<Service> getAllServices() throws DatabaseException {
        String query = "SELECT * FROM services WHERE active = true ORDER BY name";
        List<Service> services = new ArrayList<>();

        try (ResultSet rs = dbConnection.executeQuery(query)) {
            while (rs.next()) {
                services.add(new Service(
                        rs.getLong("id"),
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getString("description"),
                        rs.getBigDecimal("monthly_fee")
                ));
            }
            logger.info("Dohvaćeno {} usluga", services.size());
        } catch (SQLException e) {
            // Rethrow with contextual info; avoid double logging per SonarQube recommendation
            throw new DatabaseException("Greška pri dohvaćanju usluga za upit: " + query, "SELECT_ERROR", e);
        }

        return services;
    }
}