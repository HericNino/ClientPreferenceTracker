package hr.tvz.java.controllers;

import hr.tvz.java.exceptions.DatabaseException;
import hr.tvz.java.services.ClientService;
import hr.tvz.java.services.PreferenceService;
import hr.tvz.java.services.ProductService;
import hr.tvz.java.threads.DataRefreshThread;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;

/**
 * Kontroler za admin dashboard.
 */
public class AdminDashboardController extends BaseController {
    private static final Logger logger = LoggerFactory.getLogger(AdminDashboardController.class);

    @FXML private TabPane mainTabPane;
    @FXML private Label totalClientsLabel;
    @FXML private Label totalProductsLabel;
    @FXML private Label totalPreferencesLabel;
    @FXML private Label avgRatingLabel;

    private DataRefreshThread refreshThread;
    private ClientService clientService;
    private ProductService productService;
    private PreferenceService preferenceService;

    @FXML
    public void initialize() {
        logger.info("Inicijalizacija Admin Dashboard kontrolera");

        try {
            clientService = new ClientService();
            productService = new ProductService();
            preferenceService = new PreferenceService();
            loadStatistics();
            startRefreshThread();
        } catch (DatabaseException e) {
            logger.error("Greška pri inicijalizaciji servisa", e);
        }
    }

    private void loadStatistics() {
        try {
            int clientCount = clientService.getAllClients().size();
            int productCount = productService.getAllProducts().size();
            int preferenceCount = preferenceService.countPreferences();
            double avgRating = preferenceService.getAverageRating();

            totalClientsLabel.setText(String.valueOf(clientCount));
            totalProductsLabel.setText(String.valueOf(productCount));
            totalPreferencesLabel.setText(String.valueOf(preferenceCount));
            avgRatingLabel.setText(String.format("%.1f", avgRating));

            logger.info("Statistike učitane: {} klijenata, {} proizvoda, {} preferencija",
                    clientCount, productCount, preferenceCount);

        } catch (DatabaseException e) {
            logger.error("Greška pri učitavanju statistika", e);
            // Postavi default vrijednosti ako ne uspije
            totalClientsLabel.setText("0");
            totalProductsLabel.setText("0");
            totalPreferencesLabel.setText("0");
            avgRatingLabel.setText("0.0");
        }
    }

    private void startRefreshThread() {
        refreshThread = new DataRefreshThread(30000);
        refreshThread.registerRefreshCallback(v -> loadStatistics());
        refreshThread.start();
    }

    @FXML
    private void handleNewClient() {
        openInNewTab("Upravljanje klijentima", "/fxml/client_management.fxml");
    }

    @FXML
    private void handleNewPreference() {
        openInNewTab("Nova preferencija", "/fxml/preference_form.fxml");
    }

    @FXML
    private void showClients() {
        openInNewTab("Klijenti", "/fxml/client_management.fxml");
    }

    @FXML
    private void showChangeHistory() {
        openInNewTab("Povijest promjena", "/fxml/change_history.fxml");
    }

    @FXML
    private void showPreferences() {
        openInNewTab("Pregled preferencija", "/fxml/preference_view.fxml");
    }

    @FXML
    private void showAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("O aplikaciji");
        alert.setHeaderText("Client Preference Tracker");
        alert.setContentText("Aplikacija za praćenje preferencija klijenata\n" +
                "TVZ - Programiranje u Javi 2024/2025");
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

    public void cleanup() {
        if (refreshThread != null) {
            refreshThread.shutdown();
        }
    }
}