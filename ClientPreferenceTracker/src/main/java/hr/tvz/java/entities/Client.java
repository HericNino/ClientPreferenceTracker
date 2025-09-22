package hr.tvz.java.entities;


import java.time.LocalDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
/**
 * Entitet koji predstavlja klijenta.
 */
public class Client extends Person implements Trackable, Notifiable {
    private static final Logger LOGGER = LoggerFactory.getLogger(Client.class);

    private String phone;
    private String company;
    private String address;
    private boolean notificationEnabled;
    private StringBuilder changeHistory;

    private Client(Builder builder) {
        super(builder.id, builder.name, builder.email);
        this.phone = builder.phone;
        this.company = builder.company;
        this.address = builder.address;
        this.notificationEnabled = builder.notificationEnabled;
        this.changeHistory = new StringBuilder();
    }

    @Override
    public String getRole() {
        return "CLIENT";
    }

    @Override
    public String getFullInfo() {
        return String.format("Client: %s (%s) - Company: %s",
                name, email, company != null ? company : "N/A");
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

    @Override
    public void sendNotification(String message) {
        if (notificationEnabled) {
            // Implementacija slanja notifikacije
            LOGGER.info("Notification to {}: {}", email, message);
        }
    }

    @Override
    public boolean isNotificationEnabled() {
        return notificationEnabled;
    }

    @Override
    public void setNotificationEnabled(boolean enabled) {
        this.notificationEnabled = enabled;
    }

    // Builder pattern
    public static class Builder {
        private Long id;
        private String name;
        private String email;
        private String phone;
        private String company;
        private String address;
        private boolean notificationEnabled = true;

        public Builder(String name, String email) {
            this.name = name;
            this.email = email;
        }

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder phone(String phone) {
            this.phone = phone;
            return this;
        }

        public Builder company(String company) {
            this.company = company;
            return this;
        }

        public Builder address(String address) {
            this.address = address;
            return this;
        }

        public Builder notificationEnabled(boolean enabled) {
            this.notificationEnabled = enabled;
            return this;
        }

        public Client build() {
            return new Client(this);
        }
    }

    // Getteri i setteri
    public String getPhone() { return phone; }
    public void setPhone(String phone) {
        trackChange("phone", this.phone, phone);
        this.phone = phone;
    }

    public String getCompany() { return company; }
    public void setCompany(String company) {
        trackChange("company", this.company, company);
        this.company = company;
    }

    public String getAddress() { return address; }
    public void setAddress(String address) {
        trackChange("address", this.address, address);
        this.address = address;
    }
}