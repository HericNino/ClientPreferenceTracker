package hr.tvz.java.entities;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entitet koji predstavlja uslugu.
 */
public class Service implements Serializable, Trackable {
    private Long id;
    private String name;
    private String category;
    private String description;
    private BigDecimal monthlyFee;
    private boolean active;
    private StringBuilder changeHistory;

    public Service(Long id, String name, String category,
                   String description, BigDecimal monthlyFee) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.description = description;
        this.monthlyFee = monthlyFee;
        this.active = true;
        this.changeHistory = new StringBuilder();
    }

    @Override
    public void trackChange(String fieldName, Object oldValue, Object newValue) {
        changeHistory.append(String.format("[%s] %s: %s -> %s%n",
                LocalDateTime.now(), fieldName, oldValue, newValue));
    }

    @Override
    public boolean hasChanges() {
        return !changeHistory.isEmpty();
    }

    @Override
    public String getChangeHistory() {
        return changeHistory.toString();
    }

    // Getteri i setteri
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) {
        trackChange("name", this.name, name);
        this.name = name;
    }

    public String getCategory() { return category; }
    public void setCategory(String category) {
        trackChange("category", this.category, category);
        this.category = category;
    }

    public String getDescription() { return description; }
    public void setDescription(String description) {
        trackChange("description", this.description, description);
        this.description = description;
    }

    public BigDecimal getMonthlyFee() { return monthlyFee; }
    public void setMonthlyFee(BigDecimal monthlyFee) {
        trackChange("monthlyFee", this.monthlyFee, monthlyFee);
        this.monthlyFee = monthlyFee;
    }

    public boolean isActive() { return active; }
    public void setActive(boolean active) {
        trackChange("active", this.active, active);
        this.active = active;
    }

    @Override
    public String toString() {
        return name + " (" + category + ")";
    }
}
