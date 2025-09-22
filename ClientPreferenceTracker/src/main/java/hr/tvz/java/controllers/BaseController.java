package hr.tvz.java.controllers;

import hr.tvz.java.entities.User;
import hr.tvz.java.services.AuthenticationService;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Bazni kontroler koji sadrži zajedničke funkcionalnosti.
 */
public class BaseController {
    private static final Logger logger = LoggerFactory.getLogger(BaseController.class);

    protected User currentUser;
    protected final AuthenticationService authService = AuthenticationService.getInstance();

    @FXML protected Label userLabel;
    @FXML protected Label roleLabel;
    /**
     * Postavlja trenutnog korisnika.
     */
    public void setCurrentUser(User user) {
        this.currentUser = user;
        updateUserInfo();
    }
    /**
     * Ažurira prikaz korisničkih informacija.
     */
    protected void updateUserInfo() {
        if (userLabel != null && currentUser != null) {
            userLabel.setText(currentUser.getName());
        }
        if (roleLabel != null && currentUser != null) {
            roleLabel.setText(currentUser.getUserRole().getDisplayName());
        }
    }

    /**
     * Handler za odjavu.
     */
    @FXML
    protected void handleLogout() {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Potvrda odjave");
        confirmAlert.setHeaderText("Jeste li sigurni da se želite odjaviti?");
        confirmAlert.setContentText("Svi nespremljeni podaci bit će izgubljeni.");

        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                logger.info("Korisnik {} se odjavljuje", currentUser.getUsername());
                authService.logout();
                loadLoginScreen();
            }
        });
    }

    /**
     * Učitava login ekran.
     */
    private void loadLoginScreen() {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                    getClass().getResource("/fxml/login.fxml"));
            javafx.scene.Parent root = loader.load();

            Stage stage = (Stage) userLabel.getScene().getWindow();
            javafx.scene.Scene scene = new javafx.scene.Scene(root, 400, 500);
            scene.getStylesheets().add(
                    getClass().getResource("/css/style.css").toExternalForm());

            stage.setTitle("Client Preference Tracker - Prijava");
            stage.setScene(scene);
            stage.setResizable(false);
            stage.centerOnScreen();

        } catch (Exception e) {
            logger.error("Greška pri učitavanju login ekrana", e);
        }
    }

    /**
     * Prikazuje error dialog.
     */
    protected void showError(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    /**
     * Prikazuje info dialog.
     */
    protected void showInfo(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    /**
     * Prikazuje confirmation dialog.
     */
    protected boolean showConfirmation(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);

        return alert.showAndWait()
                .map(response -> response == ButtonType.OK)
                .orElse(false);
    }
}
