// AnalystDashboardController.java - package hr.tvz.java.controllers
package hr.tvz.java.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import hr.tvz.java.threads.ReportGeneratorThread;
import java.io.IOException;
import java.io.File;
import java.util.Arrays;
import java.util.Optional;
/**
 * Kontroler za analyst dashboard - samo read-only pristup.
 */
public class AnalystDashboardController extends BaseController {
    private static final Logger logger = LoggerFactory.getLogger(AnalystDashboardController.class);

    @FXML private TabPane mainTabPane;

    @FXML
    public void initialize() {
        logger.info("Inicijalizacija Analyst Dashboard kontrolera");
    }
    @FXML
    private void showPreferences() {
        logger.info("Otvaranje pregleda preferencija");
        openInNewTab("Pregled preferencija", "/fxml/preference_view.fxml");
    }
    @FXML
    private void showChangeHistory() {
        logger.info("Otvaranje povijesti promjena");
        openInNewTab("Povijest promjena", "/fxml/change_history.fxml");
    }
    @FXML
    private void showReports() {
        logger.info("Prikaz opcija za izvještaje");

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Izvještaji");
        alert.setHeaderText("Opcije za izvještaje");
        alert.setContentText("Odaberite akciju:");

        ButtonType generateBtn = new ButtonType("Generiraj novi izvještaj");
        ButtonType viewBtn = new ButtonType("Pregledaj postojeće");
        ButtonType cancelBtn = new ButtonType("Odustani", ButtonBar.ButtonData.CANCEL_CLOSE);

        alert.getButtonTypes().setAll(generateBtn, viewBtn, cancelBtn);

        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent()) {
            if (result.get() == generateBtn) {
                generateNewReport();
            } else if (result.get() == viewBtn) {
                showExistingReports();
            }
        }
    }

    private void generateNewReport() {
        logger.info("Generiranje novog izvještaja");

        ReportGeneratorThread reportThread = ReportGeneratorThread.getInstance();
        ReportGeneratorThread.Report report = reportThread.generateReportManually();

        if (report != null) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Izvještaj generiran");
            alert.setHeaderText("Uspješno generiran novi izvještaj");

            File reportsDir = new File("reports");
            String content = "Izvještaj je spremljen u:\n" +
                    reportsDir.getAbsolutePath() + "\n\n" +
                    "Pronađeno top proizvoda/usluga: " + report.topItems.size();

            if (!report.topItems.isEmpty()) {
                content += "\n\nNajbolje ocijenjeno:\n" + report.topItems.get(0).getSummary();
            }

            alert.setContentText(content);
            alert.showAndWait();
        } else {
            showError("Greška", "Neuspješno generiranje izvještaja");
        }
    }

    private void showExistingReports() {
        logger.info("Prikaz postojećih izvještaja");

        File reportsDir = new File("reports");
        if (!reportsDir.exists()) {
            reportsDir.mkdirs();
        }

        File[] reportFiles = reportsDir.listFiles((dir, name) -> name.endsWith(".txt"));

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Postojeći izvještaji");
        alert.setHeaderText("Generirani izvještaji");

        if (reportFiles == null || reportFiles.length == 0) {
            alert.setContentText("Nema generiranih izvještaja.\n\n" +
                    "Lokacija: " + reportsDir.getAbsolutePath());
        } else {
            StringBuilder content = new StringBuilder();
            content.append("Pronađeno izvještaja: ").append(reportFiles.length).append("\n");
            content.append("Lokacija: ").append(reportsDir.getAbsolutePath()).append("\n\n");
            content.append("Datoteke:\n");

            int count = Math.min(5, reportFiles.length);
            Arrays.sort(reportFiles, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));

            for (int i = 0; i < count; i++) {
                content.append("• ").append(reportFiles[i].getName()).append("\n");
            }

            if (reportFiles.length > 5) {
                content.append("... i još ").append(reportFiles.length - 5).append(" izvještaja");
            }

            alert.setContentText(content.toString());
        }

        alert.showAndWait();
    }
    @FXML
    private void showAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("O aplikaciji");
        alert.setHeaderText("Client Preference Tracker");
        alert.setContentText("""
                Aplikacija za praćenje preferencija klijenata
                TVZ - Programiranje u Javi 2024/2025

                Analyst role - samo read-only pristup
                """);
        alert.showAndWait();
    }
    private void openInNewTab(String title, String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent content = loader.load();

            Object controller = loader.getController();
            if (controller instanceof BaseController baseController) {
                baseController.setCurrentUser(currentUser);
            }

            Tab tab = new Tab(title);
            tab.setContent(content);
            tab.setClosable(true);

            mainTabPane.getTabs().add(tab);
            mainTabPane.getSelectionModel().select(tab);

        } catch (IOException e) {
            logger.error("Greška pri otvaranju: " + title, e);
            showError("Greška", "Neuspješno otvaranje: " + title);
        }
    }
}