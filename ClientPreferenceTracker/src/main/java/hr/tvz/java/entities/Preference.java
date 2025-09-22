package hr.tvz.java.entities;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Map;

public class Preference implements Serializable,Analyzable {
    private Long id;
    private Long clientId;
    private ItemType itemType;
    private Long itemId;
    private Integer rating; // 1-5
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public enum ItemType {
        PRODUCT, SERVICE;
    }

    public Preference(Long clientId, ItemType itemType, Long itemId, Integer rating, String notes) {
        this.clientId = clientId;
        this.itemType = itemType;
        this.itemId = itemId;
        setRating(rating);
        this.notes = notes;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @Override
    public Map<String,Object> analyze() {
        return Map.of(
                "clientId",clientId,
                "itemType",itemType,
                "itemId",itemId,
                "rating",rating,
                "daysOld", ChronoUnit.DAYS.between(createdAt, LocalDateTime.now())
        );

    }

    @Override
    public double getAverageRating() {
        return rating.doubleValue();
    }

    @Override
    public int getTotalCount() {
        return 1; // Pojedinačna preferencija
    }

    // Getteri i setteri
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getClientId() { return clientId; }
    public void setClientId(Long clientId) { this.clientId = clientId; }

    public ItemType getItemType() { return itemType; }
    public void setItemType(ItemType itemType) { this.itemType = itemType; }

    public Long getItemId() { return itemId; }
    public void setItemId(Long itemId) { this.itemId = itemId; }

    public Integer getRating() { return rating; }
    public void setRating(Integer rating) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating mora biti između 1 i 5");
        }
        this.rating = rating;
        this.updatedAt = LocalDateTime.now();
    }

    public String getNotes() { return notes; }
    public void setNotes(String notes) {
        this.notes = notes;
        this.updatedAt = LocalDateTime.now();
    }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
