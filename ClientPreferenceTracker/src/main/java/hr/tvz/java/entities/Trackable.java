package hr.tvz.java.entities;

/**
 * Sučelje za entitete koji se mogu pratiti u sustavu.
 */
public interface Trackable {
    void trackChange(String fieldName, Object oldValue, Object newValue);
    boolean hasChanges();
    String getChangeHistory();
}
