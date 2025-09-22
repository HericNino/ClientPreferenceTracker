package hr.tvz.java.services;

import hr.tvz.java.database.DatabaseConnection;
import hr.tvz.java.entities.*;
import hr.tvz.java.exceptions.DatabaseException;
import hr.tvz.java.exceptions.PreferenceNotFoundException;
import hr.tvz.java.exceptions.ValidationException;
import hr.tvz.java.utils.PreferenceMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
/**
 * Servis za rad s preferencijama.
 */
public class PreferenceService {
    private static final Logger logger = LoggerFactory.getLogger(PreferenceService.class);

    private final DatabaseConnection dbConnection;
    private final Repository<Preference> repository;
    private final ChangeTracker<Preference, User> changeTracker;

    public PreferenceService() throws DatabaseException {
        this.dbConnection = DatabaseConnection.getInstance();
        this.repository = new Repository<>(Preference.class);
        this.changeTracker = new ChangeTracker<>("data/preference_changes.dat");
    }

    /**
     * Sprema novu preferenciju.
     */
    public Preference savePreference(Preference preference, User user)
            throws DatabaseException, ValidationException {

        validatePreference(preference);

        Long existingId = checkExistingPreference(preference);
        if (existingId != null) {
            preference.setId(existingId);
            return updatePreference(existingId, preference, user);
        }

        String query = "INSERT INTO preferences (client_id, item_type, item_id, rating, notes) " +
                "VALUES (?, ?, ?, ?, ?)";

        int result = dbConnection.executeUpdate(query,
                preference.getClientId(),
                preference.getItemType().name(),
                preference.getItemId(),
                preference.getRating(),
                preference.getNotes()
        );

        if (result > 0) {
            repository.save(preference);
            changeTracker.recordChange(preference, "created", null,
                    "Rating: " + preference.getRating(), user);
            logger.info("Nova preferencija spremljena za klijenta ID: {}",
                    preference.getClientId());
        }

        return preference;
    }

    /**
     * Ažurira postojeću preferenciju.
     */
    public Preference updatePreference(Long id, Preference preference, User user)
            throws DatabaseException, ValidationException {

        validatePreference(preference);

        Preference oldPref = findById(id)
                .orElseThrow(() -> new PreferenceNotFoundException(
                        preference.getClientId(), preference.getItemId()));

        String query = "UPDATE preferences SET rating = ?, notes = ? WHERE id = ?";

        int result = dbConnection.executeUpdate(query,
                preference.getRating(), preference.getNotes(), id);

        if (result > 0) {
            if (!oldPref.getRating().equals(preference.getRating())) {
                changeTracker.recordChange(preference, "rating",
                        oldPref.getRating(), preference.getRating(), user);
            }
            repository.update(id, preference);
            logger.info("Preferencija ID {} ažurirana", id);
        }

        return preference;
    }

    /**
     * Briše preferenciju.
     */
    public boolean deletePreference(Long id, User user) throws DatabaseException {
        Preference preference = findById(id).orElse(null);

        if (preference != null) {
            String query = "DELETE FROM preferences WHERE id = ?";
            int result = dbConnection.executeUpdate(query, id);

            if (result > 0) {
                repository.delete(id);
                changeTracker.recordChange(preference, "deleted",
                        "Rating: " + preference.getRating(), null, user);
                logger.info("Preferencija ID {} obrisana", id);
                return true;
            }
        }
        return false;
    }

    /**
     * Dohvaća sve preferencije.
     */
    public List<Preference> getAllPreferences() throws DatabaseException {
        String query = "SELECT * FROM preferences ORDER BY created_at DESC";
        return executeQueryAndMapResults(query);
    }

    /**
     * Dohvaća preferencije za klijenta.
     */
    public List<Preference> getClientPreferences(Long clientId) throws DatabaseException {
        String query = "SELECT * FROM preferences WHERE client_id = ? ORDER BY created_at DESC";
        return executeQueryAndMapResults(query, clientId);
    }

    /**
     * Pronalazi po ID-u.
     */
    public Optional<Preference> findById(Long id) throws DatabaseException {
        String query = "SELECT * FROM preferences WHERE id = ?";
        List<Preference> results = executeQueryAndMapResults(query, id);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    /**
     * Analiza po proizvodu/usluzi.
     */
    public PreferenceAnalysis analyzeItem(Preference.ItemType itemType, Long itemId, String itemName)
            throws DatabaseException {

        String query = "SELECT AVG(rating) as avg_rating, COUNT(*) as total, " +
                "SUM(CASE WHEN rating = 5 THEN 1 ELSE 0 END) as five_stars, " +
                "SUM(CASE WHEN rating = 1 THEN 1 ELSE 0 END) as one_star " +
                "FROM preferences WHERE item_type = ? AND item_id = ?";

        try (ResultSet rs = dbConnection.executeQuery(query, itemType.name(), itemId)) {
            if (rs.next()) {
                return PreferenceMapper.mapToAnalysis(rs, itemName, itemType.name());
            }
        } catch (SQLException e) {
            logger.error("Greška pri analizi preferencija", e);
        }

        return new PreferenceAnalysis(itemName, itemType.name(), 0.0, 0, 0, 0);
    }

    /**
     * Top proizvodi/usluge.
     */
    public List<PreferenceAnalysis> getTopRatedItems(int limit) throws DatabaseException {
        String query = PreferenceMapper.TOP_RATED_QUERY;
        List<PreferenceAnalysis> results = new ArrayList<>();

        try (ResultSet rs = dbConnection.executeQuery(query, limit)) {
            while (rs.next()) {
                String itemName = rs.getString("item_type") + " #" + rs.getLong("item_id");
                results.add(PreferenceMapper.mapToAnalysis(rs, itemName, rs.getString("item_type")));
            }
        } catch (SQLException e) {
            logger.error("Greška pri dohvaćanju top proizvoda", e);
        }

        return results;
    }

    /**
     * Statistike.
     */
    public int countPreferences() throws DatabaseException {
        return executeCountQuery("SELECT COUNT(*) FROM preferences");
    }

    public double getAverageRating() throws DatabaseException {
        String query = "SELECT AVG(rating) FROM preferences";
        try (ResultSet rs = dbConnection.executeQuery(query)) {
            return rs.next() ? rs.getDouble(1) : 0.0;
        } catch (SQLException e) {
            logger.error("Greška pri računanju prosjeka", e);
            return 0.0;
        }
    }

    private Long checkExistingPreference(Preference pref) throws DatabaseException {
        String query = "SELECT id FROM preferences WHERE client_id = ? AND item_type = ? AND item_id = ?";
        try (ResultSet rs = dbConnection.executeQuery(query,
                pref.getClientId(), pref.getItemType().name(), pref.getItemId())) {
            return rs.next() ? rs.getLong("id") : null;
        } catch (SQLException e) {
            logger.error("Greška pri provjeri", e);
            return null;
        }
    }

    private List<Preference> executeQueryAndMapResults(String query, Object... params)
            throws DatabaseException {
        List<Preference> preferences = new ArrayList<>();
        try (ResultSet rs = dbConnection.executeQuery(query, params)) {
            while (rs.next()) {
                preferences.add(PreferenceMapper.mapResultSetToPreference(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Greška pri dohvaćanju preferencija za upit: " + query, "SELECT_ERROR", e);
        }
        return preferences;
    }

    private int executeCountQuery(String query) throws DatabaseException {
        try (ResultSet rs = dbConnection.executeQuery(query)) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            logger.error("Greška pri brojanju", e);
            return 0;
        }
    }

    private void validatePreference(Preference preference) throws ValidationException {
        List<String> errors = new ArrayList<>();
        if (preference.getClientId() == null) errors.add("ID klijenta je obavezan");
        if (preference.getItemId() == null) errors.add("ID stavke je obavezan");
        if (preference.getRating() == null || preference.getRating() < 1 || preference.getRating() > 5) {
            errors.add("Rating mora biti između 1 i 5");
        }
        if (!errors.isEmpty()) throw new ValidationException("Validacijska greška", errors);
    }
}