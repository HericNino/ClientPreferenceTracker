package hr.tvz.java.entities;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Product implements Serializable,Trackable {
    private Long id;
    private String name;
    private String category;
    private String description;
    private BigDecimal price;
    private boolean active;
    private StringBuilder changeHistory;

    public Product(Long id, String name, String category, String description, BigDecimal price) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.description = description;
        this.price = price;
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

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) {
        trackChange("price", this.price, price);
        this.price = price;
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
