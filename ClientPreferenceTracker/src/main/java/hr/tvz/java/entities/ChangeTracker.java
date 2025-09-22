package hr.tvz.java.entities;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Generička klasa za praćenje promjena s dva parametra.
 * @param <T> tip entiteta koji se mijenja
 * @param <U> tip korisnika koji vrši promjenu
 */
public class ChangeTracker<T,U> implements Serializable {
    private static final Logger logger= LoggerFactory.getLogger(ChangeTracker.class);
    private static final long serialVersionUID = 1L;

    private final List<ChangeRecord<T,U>> changes= new ArrayList<>();
    private final String fileName;

    public ChangeTracker(String fileName) {
        this.fileName=fileName;
        loadChanges();
    }
    /**
     * Zapisuje promjenu entiteta.
     */
    public void recordChange(T entity,String fieldName,
                             Object oldValue,Object newValue,U changedBy) {
        ChangeRecord<T,U> changeRec=new ChangeRecord<>(
                entity,fieldName,oldValue,newValue,changedBy, LocalDateTime.now()
        );
        changes.add(changeRec);
        saveChanges();
        logger.info("Zaobilježena promjena: {} -> {} za polje {}",
                oldValue,newValue,fieldName);
    }

    /**
     * Dohvaća sve promjene.
     */
    public List<ChangeRecord<T, U>> getAllChanges() {
        return new ArrayList<>(changes);
    }

    /**
     * Dohvaća promjene filtrirane po entitetu.
     */
    public List<ChangeRecord<T, U>> getChangesByEntity(T entity) {
        return changes.stream()
                .filter(c -> c.entity.equals(entity))
                .toList();
    }

    /**
     * Dohvaća promjene filtrirane po korisniku.
     */
    public List<ChangeRecord<T, U>> getChangesByUser(U user) {
        return changes.stream()
                .filter(c -> c.changedBy.equals(user))
                .toList();
    }

    /**
     * Sprema promjene u binarnu datoteku.
     */
    private void saveChanges() {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(fileName))) {
            oos.writeObject(changes);
            logger.info("Promjene spremljene u datoteku: {}", fileName);
        } catch (IOException e) {
            logger.error("Greška pri spremanju promjena", e);
        }
    }

    /**
     * Učitava promjene iz binarne datoteke.
     */
    @SuppressWarnings("unchecked")
    private void loadChanges() {
        File file = new File(fileName);
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(
                    new FileInputStream(fileName))) {
                List<ChangeRecord<T, U>> loaded =
                        (List<ChangeRecord<T, U>>) ois.readObject();
                changes.addAll(loaded);
                logger.info("Učitano {} promjena iz datoteke", changes.size());
            } catch (IOException | ClassNotFoundException e) {
                logger.error("Greška pri učitavanju promjena", e);
            }
        }
    }

    /**
     * Interni record za čuvanje podataka o promjeni.
     */
    public record ChangeRecord<T, U>(
            T entity,
            String fieldName,
            Object oldValue,
            Object newValue,
            U changedBy,
            LocalDateTime timestamp
    ) implements Serializable {

        public String getFormattedChange() {
            return String.format("[%s] %s: %s -> %s (by %s)",
                    timestamp, fieldName, oldValue, newValue, changedBy);
        }
    }
}
