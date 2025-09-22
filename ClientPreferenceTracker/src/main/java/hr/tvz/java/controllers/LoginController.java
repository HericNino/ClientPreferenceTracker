package hr.tvz.java.controllers;

import hr.tvz.java.entities.User;
import hr.tvz.java.exceptions.ValidationException;
import hr.tvz.java.services.AuthenticationService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
/**
 * Kontroler za login ekran.
 */
public class LoginController {
    private static final Logger logger = LoggerFactory.getLogger(LoginController.class);

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Label errorLabel;
    @FXML private VBox loginBox;
    @FXML private CheckBox rememberMeCheck;
    @FXML private ProgressIndicator loadingIndicator;

    private final AuthenticationService authService = AuthenticationService.getInstance();

    /**
     * Inicijalizacija kontrolera.
     */
    @FXML
    public void initialize() {
        logger.info("Inicijalizacija login kontrolera");

        // Sakrij error label i loading indicator
        errorLabel.setVisible(false);
        loadingIndicator.setVisible(false);

        // Postavi enter key za login
        passwordField.setOnAction(e -> handleLogin());

        // Fokusiraj username polje
        usernameField.requestFocus();
    }

    /**
     * Handler za login dugme.
     */
    @FXML
    private void handleLogin() {
        logger.debug("Pokušaj prijave");

        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        // Validacija na UI
        if (username.isEmpty() || password.isEmpty()) {
            showError("Molimo unesite korisničko ime i lozinku");
            return;
        }

        // Prikaži loading
        showLoading(true);
        errorLabel.setVisible(false);

        try {
            // Pokušaj prijave
            User user = authService.login(username, password);

            logger.info("Uspješna prijava korisnika: {}", user.getUsername());

            // Učitaj glavni ekran ovisno o ulozi
            loadMainScreen(user);

        } catch (ValidationException e) {
            logger.warn("Neuspješna prijava: {}", e.getMessage());
            showError(e.getMessage());
        } catch (Exception e) {
            logger.error("Greška pri prijavi", e);
            showError("Dogodila se greška pri prijavi");
        } finally {
            showLoading(false);
        }
    }

    /**
     * Učitava glavni ekran nakon uspješne prijave.
     */
    private void loadMainScreen(User user) {
        try {
            String fxmlFile = (user.getUserRole() == User.Role.ADMIN)
                    ? "/fxml/admin_dashboard.fxml"
                    : "/fxml/analyst_dashboard.fxml";

            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            Parent root = loader.load();

            // Postavi korisnika u kontroler
            Object controller = loader.getController();
            if (controller instanceof BaseController baseController) {
                baseController.setCurrentUser(user);
            }

            Stage stage = (Stage) loginButton.getScene().getWindow();
            Scene scene = new Scene(root, 1200, 800);
            scene.getStylesheets().add(
                    getClass().getResource("/css/style.css").toExternalForm());

            stage.setTitle("Client Preference Tracker - " + user.getUserRole().getDisplayName());
            stage.setScene(scene);
            stage.setResizable(true);
            stage.centerOnScreen();

        } catch (Exception e) {
            logger.error("Greška pri učitavanju glavnog ekrana", e);
            showError("Greška pri učitavanju aplikacije");
        }
    }

    /**
     * Prikazuje poruku greške.
     */
    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);

        // Animacija shake za login box
        shakeLoginBox();
    }

    /**
     * Animacija za shake efekt.
     */
    private void shakeLoginBox() {
        // Jednostavna shake animacija - koristi virtualne niti za blokirajuće čekanje
        Thread.startVirtualThread(() -> {
            try {
                for (int i = 0; i < 3; i++) {
                    javafx.application.Platform.runLater(() -> loginBox.setTranslateX(5));
                    Thread.sleep(50);
                    javafx.application.Platform.runLater(() -> loginBox.setTranslateX(-5));
                    Thread.sleep(50);
                }
                javafx.application.Platform.runLater(() -> loginBox.setTranslateX(0));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }

    /**
     * Prikazuje/sakriva loading indicator.
     */
    private void showLoading(boolean show) {
        loadingIndicator.setVisible(show);
        loginButton.setDisable(show);
        usernameField.setDisable(show);
        passwordField.setDisable(show);
    }

    /**
     * Handler za "Zaboravili ste lozinku?" link.
     */
    @FXML
    private void handleForgotPassword() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Zaboravljena lozinka");
        alert.setHeaderText("Resetiranje lozinke");
        alert.setContentText("Molimo kontaktirajte administratora za resetiranje lozinke.\n" +
                "Email: admin@tvz.hr");
        alert.showAndWait();
    }
}