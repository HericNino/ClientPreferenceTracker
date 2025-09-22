package hr.tvz.java.entities;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Entitet za praćenje promjena preferencija.
 */
public class PreferenceChange implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String entityType;
    private final Long entityId;
    private final String fieldName;
    private final Serializable oldValue;
    private final Serializable newValue;
    private final String changedBy;
    private final LocalDateTime timestamp;

    public PreferenceChange(String entityType, Long entityId, String fieldName,
                            Serializable oldValue, Serializable newValue, String changedBy) {
        this.entityType = entityType;
        this.entityId = entityId;
        this.fieldName = fieldName;
        this.oldValue = oldValue;
        this.newValue = newValue;
        this.changedBy = changedBy;
        this.timestamp = LocalDateTime.now();
    }

    public String getFormattedChange() {
        return String.format("[%s] %s ID:%d - %s: %s -> %s (by %s)",
                timestamp, entityType, entityId, fieldName,
                oldValue, newValue, changedBy);
    }

    // Getteri
    public String getEntityType() { return entityType; }
    public Long getEntityId() { return entityId; }
    public String getFieldName() { return fieldName; }
    public Serializable getOldValue() { return oldValue; }
    public Serializable getNewValue() { return newValue; }
    public String getChangedBy() { return changedBy; }
    public LocalDateTime getTimestamp() { return timestamp; }
}
