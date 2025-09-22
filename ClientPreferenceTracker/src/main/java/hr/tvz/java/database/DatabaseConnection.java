package hr.tvz.java.database;

import hr.tvz.java.exceptions.DatabaseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.Properties;

public class DatabaseConnection {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseConnection.class);

    private static final String DB_URL = "jdbc:mysql://localhost:3306/preference_tracker";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "rootroot";
    private static DatabaseConnection instance;
    private Connection connection;

    private DatabaseConnection() throws DatabaseException {
        try {
            Properties props = new Properties();
            props.setProperty("user",DB_USER);
            props.setProperty("password",DB_PASSWORD);
            props.setProperty("useSSL","false");
            props.setProperty("serverTimezone","UTC");

            connection= DriverManager.getConnection(DB_URL,props);
            logger.info("Uspjesno povezano s bazom podataka");
        }catch (SQLException e){
            // Rethrow with contextual information instead of double logging here
            throw new DatabaseException("Neuspjesno povezivanje s bazom","DB_CONNECTION_ERROR",e);
        }
    }
    public static synchronized DatabaseConnection getInstance() throws DatabaseException {
        if(instance==null || !isConnectionValid()){
            instance=new DatabaseConnection();
        }
        return instance;
    }
    private static boolean isConnectionValid(){
        try {
            return instance != null &&
                    instance.connection != null &&
                    !instance.connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
    public Connection getConnection() {
        return connection;
    }
    public void closeConnection(){
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                logger.info("Konekcija s bazom zatvorena");
            }
        }catch (SQLException e) {
            logger.error("Greška pri zatvaranju konekcije", e);
        }
    }

    /**
     * Izvršava SELECT upit.
     * Napomena: Vraćeni ResultSet treba zatvoriti u pozivatelju (try-with-resources).
     * PreparedStatement je vezan uz ResultSet kroz closeOnCompletion kada je podržano od strane drivera.
     */
    public ResultSet executeQuery(String query, Object... params) throws DatabaseException {
        try {
            PreparedStatement stmt = prepareStatement(query, params);
            enableCloseOnCompletion(stmt);
            return stmt.executeQuery();
        } catch (SQLException e) {
            // Rethrow with contextual information instead of double logging
            throw new DatabaseException("Greška pri izvršavanju upita: " + query, "QUERY_ERROR", e);
        }
    }

    /**
     * Izvršava INSERT, UPDATE ili DELETE upit.
     */
    public int executeUpdate(String query, Object... params) throws DatabaseException {
        try (PreparedStatement stmt = prepareStatement(query, params)) {
            int result = stmt.executeUpdate();
            logger.info("Izvršen update, broj promjena: {}", result);
            return result;
        } catch (SQLException e) {
            // Rethrow with contextual information instead of double logging
            throw new DatabaseException("Greška pri izvršavanju update upita: " + query, "UPDATE_ERROR", e);
        }
    }

    private void enableCloseOnCompletion(PreparedStatement stmt) {
        try {
            stmt.closeOnCompletion();
        } catch (AbstractMethodError | SQLException ignored) {
            // Fallback: drivers that don't support this will typically close the Statement when the ResultSet is closed.
        }
    }

    /**
     * Helper that prepares a statement and binds parameters.
     * Resource handling note (Sonar S2095): this method returns the PreparedStatement to the caller,
     * therefore it must NOT close it here. Callers are responsible for closing the statement:
     * - executeUpdate uses try-with-resources on the PreparedStatement;
     * - executeQuery binds the statement lifecycle to the ResultSet via closeOnCompletion (when supported),
     *   and callers close the ResultSet in try-with-resources.
     */
    @SuppressWarnings("java:S2095") // Statement is intentionally returned; managed by callers as documented above
    private PreparedStatement prepareStatement(String query, Object... params)
            throws SQLException {
        PreparedStatement stmt = connection.prepareStatement(query);
        for (int i = 0; i < params.length; i++) {
            stmt.setObject(i + 1, params[i]);
        }
        return stmt;
    }
}
