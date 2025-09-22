package hr.tvz.java.threads;

import javafx.application.Platform;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
/**
 * Nit za osvježavanje podataka na UI.
 */
public class DataRefreshThread extends Thread{ // uses virtual thread for sleeping/waiting
    private static final Logger logger = LoggerFactory.getLogger(DataRefreshThread.class);

    private final AtomicBoolean running = new AtomicBoolean(true);
    private final List<Consumer<Void>> refreshCallbacks;
    private final int refreshIntervalMs;
    private final Object lock = new Object();

    public DataRefreshThread(int refreshIntervalMs) {
        this.refreshIntervalMs = refreshIntervalMs;
        this.refreshCallbacks = new ArrayList<>();
        this.setName("DataRefreshThread");
        this.setDaemon(true);
    }

    @Override
    public void run() {
        logger.info("DataRefreshThread pokrenuta s intervalom {} ms", refreshIntervalMs);

        while (running.get()) {
            try {
                // Park this carrier thread quickly; schedule blocking sleep on a virtual thread
                Thread vt = Thread.startVirtualThread(() -> {
                    try {
                        Thread.sleep(refreshIntervalMs);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                    }
                });
                vt.join();

                synchronized (lock) {
                    refreshData();
                }

            } catch (InterruptedException e) {
                logger.info("DataRefreshThread prekinuta");
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                logger.error("Greška u DataRefreshThread", e);
            }
        }

        logger.info("DataRefreshThread završena");
    }

    /**
     * Osvježava podatke.
     */
    private void refreshData() {
        logger.debug("Osvježavanje podataka...");

        // Pozovi sve registrirane callback funkcije
        for (Consumer<Void> callback : refreshCallbacks) {
            try {
                // Izvršava na JavaFX UI thread-u
                Platform.runLater(() -> callback.accept(null));
            } catch (Exception e) {
                logger.error("Greška pri izvršavanju callback funkcije", e);
            }
        }
    }

    /**
     * Registrira callback za osvježavanje.
     */
    public void registerRefreshCallback(Consumer<Void> callback) {
        synchronized (lock) {
            refreshCallbacks.add(callback);
            logger.debug("Registriran novi callback za osvježavanje");
        }
    }

    /**
     * Uklanja callback.
     */
    public void unregisterRefreshCallback(Consumer<Void> callback) {
        synchronized (lock) {
            refreshCallbacks.remove(callback);
        }
    }

    /**
     * Forsira trenutno osvježavanje.
     */
    public void forceRefresh() {
        synchronized (lock) {
            refreshData();
        }
    }

    /**
     * Zaustavlja nit.
     */
    public void shutdown() {
        running.set(false);
        this.interrupt();
        logger.info("DataRefreshThread zaustavljena");
    }
}
