package hr.tvz.java.threads;

import hr.tvz.java.entities.PreferenceChange;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Nit za serijalizaciju promjena (sinkronizirano).
 */
public class ChangeLoggerThread extends Thread {
    private static final Logger logger = LoggerFactory.getLogger(ChangeLoggerThread.class);

    private final BlockingQueue<PreferenceChange> changeQueue;
    private final String fileName;
    private volatile boolean running = true;
    private final Object fileLock = new Object();
    private final List<PreferenceChange> allChanges;

    public ChangeLoggerThread(String fileName) {
        this.changeQueue = new LinkedBlockingQueue<>();
        this.fileName = fileName;
        this.allChanges = new CopyOnWriteArrayList<>();
        this.setName("ChangeLoggerThread");
        this.setDaemon(true);

        loadExistingChanges();
    }

    @Override
    public void run() {
        logger.info("ChangeLoggerThread pokrenuta");

        while (running) {
            try {
                PreferenceChange change = changeQueue.poll(1, TimeUnit.SECONDS);

                if (change != null) {
                    synchronized (fileLock) {
                        saveChange(change);
                    }
                }

            } catch (InterruptedException e) {
                logger.info("ChangeLoggerThread prekinuta");
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                logger.error("Greška u ChangeLoggerThread", e);
            }
        }

        // Spremi sve preostale promjene prije gašenja
        flushRemainingChanges();
        logger.info("ChangeLoggerThread završena");
    }

    /**
     * Dodaje promjenu u red za serijalizaciju.
     */
    public void logChange(PreferenceChange change) {
        try {
            boolean offered = changeQueue.offer(change, 1, TimeUnit.SECONDS);
            if (!offered) {
                // Queue might be full; try once more with a blocking put for a short time
                logger.warn("Red je pun, ponovni pokušaj dodavanja promjene: {}", change.getEntityType());
                boolean secondTry = changeQueue.offer(change, 2, TimeUnit.SECONDS);
                if (!secondTry) {
                    // If still not enqueued, log and drop to avoid blocking caller indefinitely
                    logger.error("Neuspjelo dodavanje promjene u red nakon ponovnog pokušaja: {}", change.getEntityType());
                    return;
                }
            }
            logger.debug("Promjena dodana u red: {}", change.getEntityType());
        } catch (InterruptedException e) {
            logger.info("ChangeLoggerThread logChange prekinut tijekom dodavanja u red");
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Sprema promjenu u datoteku.
     */
    private void saveChange(PreferenceChange change) {
        allChanges.add(change);

        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(fileName))) {
            oos.writeObject(new ArrayList<>(allChanges));
            logger.debug("Promjena serijalizirana: {}", change.getFormattedChange());
        } catch (IOException e) {
            logger.error("Greška pri serijalizaciji promjene", e);
        }
    }

    /**
     * Učitava postojeće promjene iz datoteke.
     */
    @SuppressWarnings("unchecked")
    private void loadExistingChanges() {
        File file = new File(fileName);
        if (file.exists()) {
            synchronized (fileLock) {
                try (ObjectInputStream ois = new ObjectInputStream(
                        new FileInputStream(fileName))) {
                    List<PreferenceChange> loaded = (List<PreferenceChange>) ois.readObject();
                    allChanges.addAll(loaded);
                    logger.info("Učitano {} postojećih promjena", loaded.size());
                } catch (IOException | ClassNotFoundException e) {
                    logger.error("Greška pri učitavanju promjena", e);
                }
            }
        }
    }

    /**
     * Dohvaća sve promjene.
     */
    public List<PreferenceChange> getAllChanges() {
        synchronized (fileLock) {
            return new ArrayList<>(allChanges);
        }
    }

    /**
     * Sprema sve preostale promjene prije gašenja.
     */
    private void flushRemainingChanges() {
        while (!changeQueue.isEmpty()) {
            try {
                PreferenceChange change = changeQueue.poll();
                if (change != null) {
                    synchronized (fileLock) {
                        saveChange(change);
                    }
                }
            } catch (Exception e) {
                logger.error("Greška pri spremanju preostalih promjena", e);
            }
        }
    }

    /**
     * Zaustavlja nit.
     */
    public void shutdown() {
        running = false;
        this.interrupt();
        logger.info("ChangeLoggerThread zaustavljena");
    }
}
