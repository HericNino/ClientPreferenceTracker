package hr.tvz.java.controllers;

import hr.tvz.java.entities.PreferenceChange;
import hr.tvz.java.entities.User;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
/**
 * Kontroler za prikaz povijesti promjena iz serijaliziranih podataka.
 */
public class ChangeHistoryController extends BaseController {
    private static final Logger logger = LoggerFactory.getLogger(ChangeHistoryController.class);
    private static final String CHANGES_FILE = "data/changes.dat";

    @FXML private TableView<PreferenceChange> changesTable;
    @FXML private TableColumn<PreferenceChange, LocalDateTime> timestampColumn;
    @FXML private TableColumn<PreferenceChange, String> entityTypeColumn;
    @FXML private TableColumn<PreferenceChange, Long> entityIdColumn;
    @FXML private TableColumn<PreferenceChange, String> fieldNameColumn;
    @FXML private TableColumn<PreferenceChange, Object> oldValueColumn;
    @FXML private TableColumn<PreferenceChange, Object> newValueColumn;
    @FXML private TableColumn<PreferenceChange, String> changedByColumn;
    @FXML private Label countLabel;

    private ObservableList<PreferenceChange> allChanges;
    private FilteredList<PreferenceChange> filteredChanges;

    /**
     * Inicijalizacija kontrolera.
     */
    @FXML
    public void initialize() {
        logger.info("Inicijalizacija Change History kontrolera");
        setupTableColumns();
        loadChanges();
    }

    private void setupTableColumns() {
        timestampColumn.setCellValueFactory(new PropertyValueFactory<>("timestamp"));
        entityTypeColumn.setCellValueFactory(new PropertyValueFactory<>("entityType"));
        entityIdColumn.setCellValueFactory(new PropertyValueFactory<>("entityId"));
        fieldNameColumn.setCellValueFactory(new PropertyValueFactory<>("fieldName"));
        oldValueColumn.setCellValueFactory(new PropertyValueFactory<>("oldValue"));
        newValueColumn.setCellValueFactory(new PropertyValueFactory<>("newValue"));
        changedByColumn.setCellValueFactory(new PropertyValueFactory<>("changedBy"));

        // Format timestamp
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");
        timestampColumn.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.format(formatter));
            }
        });

        // Format null vrijednosti
        formatNullableColumn(oldValueColumn);
        formatNullableColumn(newValueColumn);
    }

    private void formatNullableColumn(TableColumn<PreferenceChange, Object> column) {
        column.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Object item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "-" : item.toString());
            }
        });
    }

    /**
     * Učitava promjene iz serijalizirane datoteke.
     */
    @SuppressWarnings("unchecked")
    private void loadChanges() {
        allChanges = FXCollections.observableArrayList();

        File file = new File(CHANGES_FILE);
        if (!file.exists()) {
            logger.info("Datoteka promjena još ne postoji");
            setupEmptyTable();
            return;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            List<PreferenceChange> changes = (List<PreferenceChange>) ois.readObject();
            allChanges.addAll(changes);
            logger.info("Učitano {} promjena", changes.size());
        } catch (IOException | ClassNotFoundException e) {
            logger.error("Greška pri učitavanju promjena", e);
            showError("Greška", "Neuspješno učitavanje promjena");
        }

        setupFilteredList();
    }

    private void setupEmptyTable() {
        filteredChanges = new FilteredList<>(allChanges);
        changesTable.setItems(filteredChanges);
        updateCount();
    }

    private void setupFilteredList() {
        filteredChanges = new FilteredList<>(allChanges, this::shouldShowChange);
        changesTable.setItems(filteredChanges);

        // Sortiraj po vremenu (najnovije prvo)
        changesTable.getSortOrder().add(timestampColumn);
        timestampColumn.setSortType(TableColumn.SortType.DESCENDING);

        updateCount();
    }

    private boolean shouldShowChange(PreferenceChange change) {
        // Analyst vidi samo svoje promjene
        return !(currentUser != null &&
                currentUser.getUserRole() == User.Role.ANALYST &&
                !change.getChangedBy().equals(currentUser.getUsername()));
    }

    /**
     * Osvježava podatke.
     */
    @FXML
    private void refreshData() {
        logger.info("Osvježavanje podataka");
        loadChanges();
    }

    private void updateCount() {
        countLabel.setText("Ukupno promjena: " + filteredChanges.size());
    }

    @Override
    public void setCurrentUser(User user) {
        super.setCurrentUser(user);
        if (user.getUserRole() == User.Role.ANALYST && filteredChanges != null) {
            filteredChanges.setPredicate(this::shouldShowChange);
            updateCount();
        }
    }
}