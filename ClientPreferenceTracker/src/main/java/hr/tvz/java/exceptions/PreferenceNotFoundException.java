package hr.tvz.java.exceptions;

/**
 * Neoznačena iznimka kada preferencija nije pronađena.
 */
public class PreferenceNotFoundException extends RuntimeException{
    private final Long clientId;
    private final Long itemId;

    public PreferenceNotFoundException(Long clientId, Long itemId) {
        super(String.format("Preferencija nije pronađena za klijenta %d i stavku %d",
                clientId, itemId));
        this.clientId = clientId;
        this.itemId = itemId;
    }

    public Long getClientId() {
        return clientId;
    }

    public Long getItemId() {
        return itemId;
    }
}
