package hr.tvz.java.entities;

/**
 * Record za analizu preferencija.
 */
public record PreferenceAnalysis(
        String itemName,
        String itemType,
        Double averageRating,
        Integer totalClients,
        Integer fiveStarCount,
        Integer oneStarCount
) {
    public PreferenceAnalysis {
        if (averageRating < 1.0 || averageRating > 5.0) {
            throw new IllegalArgumentException("Rating mora biti između 1 i 5");
        }
        if (totalClients < 0) {
            throw new IllegalArgumentException("Broj klijenata ne može biti negativan");
        }
    }

    public String getSummary() {
        return String.format("%s (%.1f⭐ od %d klijenata)",
                itemName, averageRating, totalClients);
    }
}
