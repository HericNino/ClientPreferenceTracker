package hr.tvz.java.threads;

import hr.tvz.java.entities.PreferenceAnalysis;
import hr.tvz.java.exceptions.DatabaseException;
import hr.tvz.java.services.PreferenceService;
import hr.tvz.java.exceptions.ReportInitializationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
/**
        * Nit za automatsko i ručno generiranje izvještaja.
 */
public class ReportGeneratorThread extends Thread {
    private static final Logger logger = LoggerFactory.getLogger(ReportGeneratorThread.class);
    private static final String SEP_LINE = "=====================================";

    private final ScheduledExecutorService scheduler;
    private final PreferenceService preferenceService;
    private volatile boolean running = true;
    private final List<Report> generatedReports;
    private static ReportGeneratorThread instance;

    private ReportGeneratorThread() {
        this.scheduler = Executors.newScheduledThreadPool(1);
        this.generatedReports = new CopyOnWriteArrayList<>();
        this.setName("ReportGeneratorThread");
        this.setDaemon(true);

        try {
            this.preferenceService = new PreferenceService();
        } catch (DatabaseException e) {
            // Rethrow with contextual information using a dedicated exception (avoid double logging)
            throw new ReportInitializationException("Greška pri inicijalizaciji PreferenceService u ReportGeneratorThread", e);
        }
    }

    /**
     * Singleton instance.
     */
    public static synchronized ReportGeneratorThread getInstance() {
        if (instance == null) {
            instance = new ReportGeneratorThread();
            instance.start();
        }
        return instance;
    }

    @Override
    public void run() {
        logger.info("ReportGeneratorThread pokrenuta");

        // Automatsko generiranje svakih 60 minuta
        scheduler.scheduleAtFixedRate(
                this::generateReport,
                0,
                60,
                TimeUnit.MINUTES
        );

        while (running) {
            try {
                Thread vt = Thread.startVirtualThread(() -> {
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                    }
                });
                vt.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        logger.info("ReportGeneratorThread završena");
    }

    /**
     * Ručno generira izvještaj (poziva se iz UI).
     */
    public Report generateReportManually() {
        logger.info("Ručno generiranje izvještaja");
        return generateReport();
    }

    /**
     * Generira izvještaj.
     */
    private Report generateReport() {
        logger.info("Početak generiranja izvještaja");

        try {
            // Dohvati top 3 proizvoda/usluge
            List<PreferenceAnalysis> topItems = preferenceService.getTopRatedItems(3);

            Report report = new Report(
                    LocalDateTime.now(),
                    "Izvještaj preferencija",
                    topItems
            );

            generatedReports.add(report);

            // Spremi u datoteku
            saveReportToFile(report);

            logger.info("Izvještaj generiran s {} stavki", topItems.size());

            // Obavijesti korisnike
            notifyUsersAboutReport(report);

            return report;

        } catch (DatabaseException e) {
            logger.error("Greška pri generiranju izvještaja", e);
            return null;
        }
    }

    /**
     * Sprema izvještaj u datoteku.
     */
    private void saveReportToFile(Report report) {
        File reportsDir = new File("reports");
        if (!reportsDir.exists()) {
            reportsDir.mkdirs();
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
        String filename = String.format("report_%s.txt",
                report.timestamp.format(formatter));

        File reportFile = new File(reportsDir, filename);

        try (PrintWriter writer = new PrintWriter(reportFile)) {
            writer.println(report.getFormattedReport());
            logger.info("Izvještaj spremljen: {}", reportFile.getAbsolutePath());
        } catch (IOException e) {
            logger.error("Greška pri spremanju izvještaja", e);
        }
    }

    /**
     * Obavještava korisnike o novom izvještaju.
     */
    private void notifyUsersAboutReport(Report report) {
        NotificationThread notificationThread = NotificationThread.getInstance();

        String content = String.format(
                "Novi izvještaj generiran: %s%nTop proizvod: %s",
                report.title,
                report.topItems.isEmpty() ? "Nema podataka" : report.topItems.get(0).getSummary()
        );

        notificationThread.addNotification("REPORT", content, new ArrayList<>());
    }

    /**
     * Dohvaća zadnji generirani izvještaj.
     */
    public Report getLastReport() {
        if (generatedReports.isEmpty()) {
            return null;
        }
        return generatedReports.get(generatedReports.size() - 1);
    }

    /**
     * Dohvaća sve generirane izvještaje.
     */
    public List<Report> getGeneratedReports() {
        return new ArrayList<>(generatedReports);
    }

    /**
     * Zaustavlja nit.
     */
    public void shutdown() {
        running = false;
        scheduler.shutdown();

        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }

        logger.info("ReportGeneratorThread zaustavljena");
    }

    /**
     * Klasa za izvještaje.
     */
    public static class Report {
        public final LocalDateTime timestamp;
        public final String title;
        public final List<PreferenceAnalysis> topItems;

        Report(LocalDateTime timestamp, String title, List<PreferenceAnalysis> topItems) {
            this.timestamp = timestamp;
            this.title = title;
            this.topItems = new ArrayList<>(topItems);
        }

        public String getFormattedReport() {
            StringBuilder sb = new StringBuilder();
            sb.append(SEP_LINE).append('\n');
            sb.append("         ").append(title).append("\n");
            sb.append(SEP_LINE).append('\n');
            sb.append("Generirano: ").append(timestamp.format(
                    DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"))).append("\n\n");

            if (topItems.isEmpty()) {
                sb.append("Nema podataka o preferencijama.\n");
            } else {
                sb.append("TOP PROIZVODI/USLUGE PO OCJENI:\n");
                sb.append("--------------------------------\n");

                for (int i = 0; i < topItems.size(); i++) {
                    PreferenceAnalysis item = topItems.get(i);
                    sb.append(String.format("%2d. %s%n", i + 1, item.getSummary()));
                    sb.append(String.format("    Tip: %s%n", item.itemType()));
                    sb.append(String.format("    Prosječna ocjena: %.2f ⭐%n", item.averageRating()));
                    sb.append(String.format("    Broj ocjena: %d%n", item.totalClients()));
                    sb.append(String.format("    5 zvjezdica: %d | 1 zvjezdica: %d%n%n",
                            item.fiveStarCount(), item.oneStarCount()));
                }
            }

            sb.append(SEP_LINE).append('\n');
            sb.append("Kraj izvještaja\n");

            return sb.toString();
        }
    }
}