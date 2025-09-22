package hr.tvz.java.utils;

import hr.tvz.java.entities.Preference;
import hr.tvz.java.entities.PreferenceAnalysis;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Pomoćna klasa za mapiranje preferencija.
 */
public class PreferenceMapper {

    private PreferenceMapper() {
        // Utility class; prevent instantiation
    }

    /**
     * Mapira ResultSet u Preference.
     */
    public static Preference mapResultSetToPreference(ResultSet rs) throws SQLException {
        Preference pref = new Preference(
                rs.getLong("client_id"),
                Preference.ItemType.valueOf(rs.getString("item_type")),
                rs.getLong("item_id"),
                rs.getInt("rating"),
                rs.getString("notes")
        );
        pref.setId(rs.getLong("id"));
        return pref;
    }

    /**
     * Mapira ResultSet u PreferenceAnalysis.
     */
    public static PreferenceAnalysis mapToAnalysis(ResultSet rs, String itemName, String itemType)
            throws SQLException {
        return new PreferenceAnalysis(
                itemName,
                itemType,
                rs.getDouble("avg_rating"),
                rs.getInt("total"),
                rs.getInt("five_stars"),
                rs.getInt("one_star")
        );
    }

    /**
     * SQL upit za dohvat najbolje ocijenjenih stavki; koristi parametrizirani LIMIT ("?").
     * Budući da je vrijednost konstantna, izložena je kao konstanta umjesto metode (Sonar preporuka).
     */
    public static final String TOP_RATED_QUERY = """
            SELECT item_type, item_id, AVG(rating) as avg_rating, 
                   COUNT(*) as total, 
                   SUM(CASE WHEN rating = 5 THEN 1 ELSE 0 END) as five_stars,
                   SUM(CASE WHEN rating = 1 THEN 1 ELSE 0 END) as one_star
            FROM preferences 
            GROUP BY item_type, item_id 
            HAVING COUNT(*) >= 3
            ORDER BY avg_rating DESC 
            LIMIT ?
            """;
}