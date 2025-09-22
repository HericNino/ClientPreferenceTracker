package hr.tvz.java.controllers;

import hr.tvz.java.entities.Preference;
import hr.tvz.java.exceptions.DatabaseException;
import hr.tvz.java.services.PreferenceService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Kontroler za pregled svih preferencija.
 */
public class PreferenceViewController extends BaseController {
    private static final Logger logger = LoggerFactory.getLogger(PreferenceViewController.class);

    @FXML private TableView<PreferenceDisplay> preferenceTable;
    @FXML private TableColumn<PreferenceDisplay, Long> idColumn;
    @FXML private TableColumn<PreferenceDisplay, String> clientColumn;
    @FXML private TableColumn<PreferenceDisplay, String> itemTypeColumn;
    @FXML private TableColumn<PreferenceDisplay, String> itemColumn;
    @FXML private TableColumn<PreferenceDisplay, Integer> ratingColumn;
    @FXML private TableColumn<PreferenceDisplay, String> notesColumn;
    @FXML private Label totalLabel;
    @FXML private Label avgRatingLabel;

    private PreferenceService preferenceService;
    private ObservableList<PreferenceDisplay> preferenceList;

    @FXML
    public void initialize() {
        logger.info("Inicijalizacija Preference View kontrolera");

        try {
            preferenceService = new PreferenceService();
            setupTableColumns();
            loadPreferences();
        } catch (DatabaseException e) {
            logger.error("Greška pri inicijalizaciji", e);
            showError("Greška", "Neuspješno povezivanje s bazom");
        }
    }

    private void setupTableColumns() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        clientColumn.setCellValueFactory(new PropertyValueFactory<>("clientName"));
        itemTypeColumn.setCellValueFactory(new PropertyValueFactory<>("itemType"));
        itemColumn.setCellValueFactory(new PropertyValueFactory<>("itemName"));
        ratingColumn.setCellValueFactory(new PropertyValueFactory<>("rating"));
        notesColumn.setCellValueFactory(new PropertyValueFactory<>("notes"));

        // Prikaz ratinga sa zvjezdicama
        ratingColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Integer rating, boolean empty) {
                super.updateItem(rating, empty);
                if (empty || rating == null) {
                    setText(null);
                } else {
                    setText(rating + " " + "⭐".repeat(rating));
                }
            }
        });
    }

    private void loadPreferences() {
        try {
            preferenceList = FXCollections.observableArrayList();

            // Dohvati sve preferencije iz baze
            var allPrefs = preferenceService.getAllPreferences();

            // Pretvori u display objekte
            for (var pref : allPrefs) {
                preferenceList.add(new PreferenceDisplay(pref));
            }

            preferenceTable.setItems(preferenceList);
            updateStatistics();

            logger.info("Učitano {} preferencija", preferenceList.size());

        } catch (DatabaseException e) {
            logger.error("Greška pri učitavanju preferencija", e);
            showError("Greška", "Neuspješno učitavanje preferencija");
        }
    }

    private void updateStatistics() {
        int total = preferenceList.size();
        totalLabel.setText("Ukupno preferencija: " + total);

        if (total > 0) {
            double avgRating = preferenceList.stream()
                    .mapToInt(PreferenceDisplay::getRating)
                    .average()
                    .orElse(0.0);
            avgRatingLabel.setText(String.format("Prosječna ocjena: %.2f", avgRating));
        } else {
            avgRatingLabel.setText("Prosječna ocjena: 0.0");
        }
    }

    @FXML
    private void refreshData() {
        logger.info("Osvježavanje podataka");
        loadPreferences();
    }

    /**
     * Pomoćna klasa za prikaz u tablici.
     */
    public static class PreferenceDisplay {
        private final Long id;
        private final String clientName;
        private final String itemType;
        private final String itemName;
        private final Integer rating;
        private final String notes;

        public PreferenceDisplay(Preference pref) {
            this.id = pref.getId();
            this.clientName = "Klijent #" + pref.getClientId(); // U produkciji bi dohvatili ime
            this.itemType = pref.getItemType().name();
            this.itemName = itemType + " #" + pref.getItemId(); // U produkciji bi dohvatili naziv
            this.rating = pref.getRating();
            this.notes = pref.getNotes();
        }

        // Getteri
        public Long getId() { return id; }
        public String getClientName() { return clientName; }
        public String getItemType() { return itemType; }
        public String getItemName() { return itemName; }
        public Integer getRating() { return rating; }
        public String getNotes() { return notes; }
    }
}