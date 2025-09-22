package hr.tvz.java.controllers;

import hr.tvz.java.entities.Client;
import hr.tvz.java.exceptions.DatabaseException;
import hr.tvz.java.services.ClientService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import hr.tvz.java.utils.DialogUtils;


/**
 * Kontroler za upravljanje klijentima.
 */
public class ClientManagementController extends BaseController {
    private static final Logger logger = LoggerFactory.getLogger(ClientManagementController.class);
    private static final String ERROR_TITLE = "Greška";
    private static final String SUCCESS_TITLE = "Uspjeh";

    @FXML
    private TextField searchField;
    @FXML private TableView<Client> clientTable;
    @FXML private TableColumn<Client, Long> idColumn;
    @FXML private TableColumn<Client, String> nameColumn;
    @FXML private TableColumn<Client, String> emailColumn;
    @FXML private TableColumn<Client, String> phoneColumn;
    @FXML private TableColumn<Client, String> companyColumn;
    @FXML private TableColumn<Client, Void> actionsColumn;

    private ObservableList<Client> clientList;
    private FilteredList<Client> filteredList;
    private ClientService clientService;

    /**
     * Inicijalizacija kontrolera.
     */
    @FXML
    public void initialize() {
        logger.info("Inicijalizacija Client Management kontrolera");
        try {
            clientService = new ClientService();
            setupTableColumns();
            loadClients();
            setupSearch();
        } catch (DatabaseException e) {
            logger.error("Greška pri inicijalizaciji", e);
            showError(ERROR_TITLE, "Neuspješno povezivanje s bazom podataka");
        }
    }

    private void setupTableColumns() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        companyColumn.setCellValueFactory(new PropertyValueFactory<>("company"));
        setupActionButtons();
    }

    private void setupActionButtons() {
        actionsColumn.setCellFactory(column -> new ActionCell());
    }

    private class ActionCell extends TableCell<Client, Void> {
        private final Button editBtn = new Button("Uredi");
        private final Button deleteBtn = new Button("Obriši");
        private final HBox hbox = new HBox(5, editBtn, deleteBtn);

        ActionCell() {
            editBtn.setOnAction(e -> {
                Client rowItem = getTableView().getItems().get(getIndex());
                handleEdit(rowItem);
            });
            deleteBtn.setOnAction(e -> {
                Client rowItem = getTableView().getItems().get(getIndex());
                handleDelete(rowItem);
            });
        }

        private void handleEdit(Client client) {
            Dialog<Client> dialog = DialogUtils.createClientDialog(client);
            dialog.showAndWait().ifPresent(updated -> {
                try {
                    Client saved = clientService.updateClient(client.getId(), updated, currentUser);
                    int index = clientList.indexOf(client);
                    clientList.set(index, saved);
                    clientTable.refresh();
                    showInfo(SUCCESS_TITLE, "Klijent uspješno ažuriran");
                    logger.info("Ažuriran klijent: {}", saved.getName());
                } catch (Exception e) {
                    logger.error("Greška pri ažuriranju", e);
                    showError(ERROR_TITLE, "Neuspješno ažuriranje: " + e.getMessage());
                }
            });
        }

        private void handleDelete(Client client) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Potvrda brisanja");
            alert.setHeaderText("Brisanje klijenta");
            alert.setContentText("Jeste li sigurni da želite obrisati: " + client.getName() + "?");

            alert.showAndWait().ifPresent(btn -> {
                if (btn == ButtonType.OK) {
                    try {
                        clientService.deleteClient(client.getId(), currentUser);
                        clientList.remove(client);
                        showInfo(SUCCESS_TITLE, "Klijent obrisan");
                        logger.info("Obrisan klijent: {}", client.getName());
                    } catch (DatabaseException e) {
                        logger.error("Greška pri brisanju", e);
                        showError(ERROR_TITLE, "Neuspješno brisanje: " + e.getMessage());
                    }
                }
            });
        }

        @Override
        public void updateItem(Void item, boolean empty) {
            super.updateItem(item, empty);
            if (empty) {
                setGraphic(null);
            } else {
                setGraphic(hbox);
            }
        }
    }

    private void loadClients() {
        try {
            clientList = FXCollections.observableArrayList(clientService.getAllClients());
            filteredList = new FilteredList<>(clientList, p -> true);
            clientTable.setItems(filteredList);
            logger.info("Učitano {} klijenata", clientList.size());
        } catch (DatabaseException e) {
            logger.error("Greška pri učitavanju klijenata", e);
            showError(ERROR_TITLE, "Neuspješno učitavanje klijenata");
        }
    }

    private void setupSearch() {
        searchField.textProperty().addListener((obs, old, text) ->
            filteredList.setPredicate(client -> {
                if (text == null || text.isEmpty()) return true;
                String lower = text.toLowerCase();
                return client.getName().toLowerCase().contains(lower) ||
                        client.getEmail().toLowerCase().contains(lower) ||
                        (client.getCompany() != null &&
                                client.getCompany().toLowerCase().contains(lower));
            })
        );
    }

    /**
     * Handler za dodavanje novog klijenta.
     */
    @FXML
    private void handleNewClient() {
        Dialog<Client> dialog = DialogUtils.createClientDialog(null);
        dialog.showAndWait().ifPresent(client -> {
            try {
                Client saved = clientService.saveClient(client, currentUser);
                clientList.add(saved);
                showInfo(SUCCESS_TITLE, "Klijent uspješno dodan");
                logger.info("Dodan novi klijent: {}", saved.getName());
            } catch (Exception e) {
                logger.error("Greška pri dodavanju klijenta", e);
                showError(ERROR_TITLE, "Neuspješno dodavanje: " + e.getMessage());
            }
        });
    }

}