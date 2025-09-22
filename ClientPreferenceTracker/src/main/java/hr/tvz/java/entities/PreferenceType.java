package hr.tvz.java.entities;

/**
 * Zapečaćeno sučelje koje definira tipove preferencija.
 */
public sealed interface PreferenceType permits ProductPreference,ServicePreference {
    String getTypeName();
    Long getItemId();
    String getItemDescription();
}
