package hr.tvz.java.entities;

/**
 * Sučelje za slanje notifikacija.
 */
public interface Notifiable {
    void sendNotification(String message);
    boolean isNotificationEnabled();
    void setNotificationEnabled(boolean enabled);
}
