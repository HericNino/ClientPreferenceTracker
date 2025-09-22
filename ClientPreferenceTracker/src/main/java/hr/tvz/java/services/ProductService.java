package hr.tvz.java.services;

import hr.tvz.java.database.DatabaseConnection;
import hr.tvz.java.entities.Product;
import hr.tvz.java.exceptions.DatabaseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Servis za rad s proizvodima.
 */
public class ProductService {
    private static final Logger logger = LoggerFactory.getLogger(ProductService.class);
    private final DatabaseConnection dbConnection;

    public ProductService() throws DatabaseException {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    public List<Product> getAllProducts() throws DatabaseException {
        String query = "SELECT * FROM products WHERE active = true ORDER BY name";
        List<Product> products = new ArrayList<>();

        try (ResultSet rs = dbConnection.executeQuery(query)) {
            while (rs.next()) {
                products.add(new Product(
                        rs.getLong("id"),
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getString("description"),
                        rs.getBigDecimal("price")
                ));
            }
            logger.info("Dohvaćeno {} proizvoda", products.size());
        } catch (SQLException e) {
            // Rethrow with contextual info; avoid double logging per SonarQube recommendation
            throw new DatabaseException("Greška pri dohvaćanju proizvoda za upit: " + query, "SELECT_ERROR", e);
        }

        return products;
    }
}