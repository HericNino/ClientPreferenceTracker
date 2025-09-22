package hr.tvz.java.controllers;

import hr.tvz.java.entities.Client;
import hr.tvz.java.entities.Preference;
import hr.tvz.java.entities.Product;
import hr.tvz.java.entities.Service;
import hr.tvz.java.exceptions.DatabaseException;
import hr.tvz.java.services.ClientService;
import hr.tvz.java.services.PreferenceService;
import hr.tvz.java.services.ProductService;
import hr.tvz.java.services.ServiceService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Kontroler za formu unosa preferencija.
 */
public class PreferenceFormController extends BaseController {
    private static final String ERROR_TITLE = "Greška";
    private static final Logger logger = LoggerFactory.getLogger(PreferenceFormController.class);

    @FXML private ComboBox<Client> clientCombo;
    @FXML private ComboBox<String> itemTypeCombo;
    @FXML private ComboBox<Object> itemCombo;
    @FXML private Slider ratingSlider;
    @FXML private Label ratingLabel;
    @FXML private TextArea notesArea;
    @FXML private Button saveButton;
    @FXML private Button clearButton;

    private ClientService clientService;
    private ProductService productService;
    private ServiceService serviceService;
    private PreferenceService preferenceService;

    @FXML
    public void initialize() {
        logger.info("Inicijalizacija Preference Form kontrolera");

        try {
            initializeServices();
            setupControls();
            loadData();
        } catch (DatabaseException e) {
            logger.error("Greška pri inicijalizaciji", e);
            showError(ERROR_TITLE, "Neuspješno povezivanje s bazom");
        }
    }

    private void initializeServices() throws DatabaseException {
        clientService = new ClientService();
        productService = new ProductService();
        serviceService = new ServiceService();
        preferenceService = new PreferenceService();
    }

    private void setupControls() {
        // Postavi rating slider
        ratingSlider.setMin(1);
        ratingSlider.setMax(5);
        ratingSlider.setValue(3);
        ratingSlider.setMajorTickUnit(1);
        ratingSlider.setMinorTickCount(0);
        ratingSlider.setSnapToTicks(true);
        ratingSlider.setShowTickLabels(true);
        ratingSlider.setShowTickMarks(true);

        // Listener za prikaz ratinga
        ratingSlider.valueProperty().addListener((obs, old, val) -> {
            int rating = val.intValue();
            String stars = "⭐".repeat(rating);
            ratingLabel.setText(rating + " " + stars);
        });

        // Inicijalni prikaz
        ratingLabel.setText("3 ⭐⭐⭐");

        // Tipovi stavki
        itemTypeCombo.setItems(FXCollections.observableArrayList(
                "PRODUCT", "SERVICE"
        ));

        // Listener za promjenu tipa
        itemTypeCombo.valueProperty().addListener((obs, old, val) -> loadItems(val));
    }

    private void loadData() {
        try {
            // Učitaj klijente
            List<Client> clients = clientService.getAllClients();
            clientCombo.setItems(FXCollections.observableArrayList(clients));

            // Custom prikaz za combo
            clientCombo.setCellFactory(lv -> new ListCell<>() {
                @Override
                protected void updateItem(Client item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty ? null : item.getName() + " (" + item.getEmail() + ")");
                }
            });

            clientCombo.setButtonCell(new ListCell<>() {
                @Override
                protected void updateItem(Client item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty ? null : item.getName());
                }
            });

        } catch (DatabaseException e) {
            logger.error("Greška pri učitavanju podataka", e);
        }
    }

    private void loadItems(String type) {
        if (type == null) return;

        try {
            itemCombo.getItems().clear();

            if ("PRODUCT".equals(type)) {
                List<Product> products = productService.getAllProducts();
                itemCombo.setItems(FXCollections.observableArrayList(products));
            } else if ("SERVICE".equals(type)) {
                List<Service> services = serviceService.getAllServices();
                itemCombo.setItems(FXCollections.observableArrayList(services));
            }

            // Custom prikaz
            itemCombo.setCellFactory(lv -> new ListCell<>() {
                @Override
                protected void updateItem(Object item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText(item.toString());
                    }
                }
            });

        } catch (DatabaseException e) {
            logger.error("Greška pri učitavanju stavki", e);
        }
    }

    @FXML
    private void handleSave() {
        // Validacija
        if (clientCombo.getValue() == null) {
            showError(ERROR_TITLE, "Molimo odaberite klijenta");
            return;
        }

        if (itemTypeCombo.getValue() == null || itemCombo.getValue() == null) {
            showError(ERROR_TITLE, "Molimo odaberite stavku");
            return;
        }

        try {
            Client client = clientCombo.getValue();
            String itemType = itemTypeCombo.getValue();
            Object item = itemCombo.getValue();
            int rating = (int) ratingSlider.getValue();
            String notes = notesArea.getText();

            // Dohvati ID ovisno o tipu
            Long itemId = null;
            if (item instanceof Product product) {
                itemId = product.getId();
            } else if (item instanceof Service service) {
                itemId = service.getId();
            }

            // Kreiraj preferenciju
            Preference preference = new Preference(
                    client.getId(),
                    Preference.ItemType.valueOf(itemType),
                    itemId,
                    rating,
                    notes
            );

            // Spremi
            preferenceService.savePreference(preference, currentUser);

            showInfo("Uspjeh", "Preferencija uspješno spremljena!");
            handleClear();

            logger.info("Spremljena preferencija: Client {} - Item {} - Rating {}",
                    client.getName(), itemId, rating);

        } catch (Exception e) {
            logger.error("Greška pri spremanju preferencije", e);
            showError(ERROR_TITLE, "Neuspješno spremanje: " + e.getMessage());
        }
    }

    @FXML
    private void handleClear() {
        clientCombo.setValue(null);
        itemTypeCombo.setValue(null);
        itemCombo.getItems().clear();
        ratingSlider.setValue(3);
        notesArea.clear();
    }
}
