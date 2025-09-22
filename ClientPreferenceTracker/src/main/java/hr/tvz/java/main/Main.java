package hr.tvz.java.main;

import hr.tvz.java.threads.ChangeLoggerThread;
import hr.tvz.java.threads.NotificationThread;
import hr.tvz.java.threads.ReportGeneratorThread;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/**
 * Glavna klasa aplikacije.
 */
public class Main extends Application {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    private static NotificationThread notificationThread;
    private static ReportGeneratorThread reportThread;
    private static ChangeLoggerThread changeLoggerThread;

    @Override
    public void start(Stage primaryStage) {
        try {
            logger.info("Pokretanje aplikacije Client Preference Tracker");

            // Učitaj login ekran
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/login.fxml"));
            Parent root = loader.load();

            Scene scene = new Scene(root, 400, 500);
            scene.getStylesheets().add(
                    getClass().getResource("/css/style.css").toExternalForm());

            primaryStage.setTitle("Client Preference Tracker - Prijava");
            primaryStage.setScene(scene);
            primaryStage.setResizable(false);
            primaryStage.show();

            // Pokreni pozadinske niti
            Main.startBackgroundThreads();

            // Postavi handler za zatvaranje
            primaryStage.setOnCloseRequest(event -> {
                logger.info("Zatvaranje aplikacije");
                Main.stopBackgroundThreads();
            });

        } catch (Exception e) {
            logger.error("Greška pri pokretanju aplikacije", e);
            e.printStackTrace();
        }
    }

    /**
     * Pokreće pozadinske niti.
     */
    private static void startBackgroundThreads() {
        logger.info("Pokretanje pozadinskih niti");

        // Notification thread
        notificationThread = NotificationThread.getInstance();

        // Report generator thread - koristi singleton
        reportThread = ReportGeneratorThread.getInstance();

        // Change logger thread
        changeLoggerThread = new ChangeLoggerThread("data/changes.dat");
        changeLoggerThread.start();
    }

    /**
     * Zaustavlja pozadinske niti.
     */
    private static void stopBackgroundThreads() {
        logger.info("Zaustavljanje pozadinskih niti");

        if (notificationThread != null) {
            notificationThread.shutdown();
        }

        if (reportThread != null) {
            reportThread.shutdown();
        }

        if (changeLoggerThread != null) {
            changeLoggerThread.shutdown();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}