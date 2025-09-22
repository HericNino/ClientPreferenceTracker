package hr.tvz.java.utils;

import hr.tvz.java.entities.Client;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

/**
 * Pomoćna klasa za kreiranje dialoga.
 */
public class DialogUtils {
    private DialogUtils() {
        // Utility class; prevent instantiation
    }

    /**
     * Kreira dialog za unos/uređivanje klijenta.
     */
    public static Dialog<Client> createClientDialog(Client client) {
        Dialog<Client> dialog = new Dialog<>();
        dialog.setTitle(client == null ? "Novi klijent" : "Uredi klijenta");
        dialog.setHeaderText(client == null ?
                "Unesite podatke za novog klijenta" : "Uredite podatke klijenta");

        ButtonType saveButtonType = new ButtonType("Spremi", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        TextField nameField = new TextField();
        TextField emailField = new TextField();
        TextField phoneField = new TextField();
        TextField companyField = new TextField();
        TextField addressField = new TextField();

        if (client != null) {
            nameField.setText(client.getName());
            emailField.setText(client.getEmail());
            phoneField.setText(client.getPhone());
            companyField.setText(client.getCompany());
            addressField.setText(client.getAddress());
        }

        grid.add(new Label("Ime:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Email:"), 0, 1);
        grid.add(emailField, 1, 1);
        grid.add(new Label("Telefon:"), 0, 2);
        grid.add(phoneField, 1, 2);
        grid.add(new Label("Tvrtka:"), 0, 3);
        grid.add(companyField, 1, 3);
        grid.add(new Label("Adresa:"), 0, 4);
        grid.add(addressField, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                return new Client.Builder(nameField.getText(), emailField.getText())
                        .phone(phoneField.getText())
                        .company(companyField.getText())
                        .address(addressField.getText())
                        .build();
            }
            return null;
        });

        return dialog;
    }
}