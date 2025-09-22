package hr.tvz.java.entities;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Apstraktna klasa koja predstavlja osobu u sustavu.
 * Služi kao bazna klasa za Client i User entitete.
 */
public abstract class Person implements Serializable {
    protected Long id;
    protected String name;
    protected String email;
    protected LocalDateTime createdAt;

    protected Person(Long id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.createdAt = LocalDateTime.now();
    }

    public abstract String getRole();

    public abstract String getFullInfo();

    // Getteri i setteri
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
