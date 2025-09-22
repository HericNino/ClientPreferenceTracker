package hr.tvz.java.services;


import hr.tvz.java.database.DatabaseConnection;
import hr.tvz.java.entities.ChangeTracker;
import hr.tvz.java.entities.Client;
import hr.tvz.java.entities.Repository;
import hr.tvz.java.entities.User;
import hr.tvz.java.exceptions.DatabaseException;
import hr.tvz.java.exceptions.PreferenceNotFoundException;
import hr.tvz.java.exceptions.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;


/**
 * Servis za rad s klijentima.
 */
public class ClientService {
    private static final Logger logger = LoggerFactory.getLogger(ClientService.class);

    private final DatabaseConnection dbConnection;
    private final Repository<Client> repository;
    private final ChangeTracker<Client, User> changeTracker;

    public ClientService() throws DatabaseException {
        this.dbConnection = DatabaseConnection.getInstance();
        this.repository = new Repository<>(Client.class);
        this.changeTracker = new ChangeTracker<>("data/client_changes.dat");
    }

    /**
     * Dohvaća sve klijente iz baze.
     */
    public List<Client> getAllClients() throws DatabaseException {
        String query = "SELECT * FROM clients ORDER BY name";
        List<Client> clients = new ArrayList<>();

        try (ResultSet rs = dbConnection.executeQuery(query)) {
            while (rs.next()) {
                clients.add(mapResultSetToClient(rs));
            }
            logger.info("Dohvaćeno {} klijenata", clients.size());
        } catch (SQLException e) {
            // Rethrow with contextual information; avoid logging here to prevent duplicate logs (SonarQube rule)
            throw new DatabaseException("Greška pri dohvaćanju klijenata za upit: " + query, "SELECT_ERROR", e);
        }

        return clients;
    }

    /**
     * Sprema novog klijenta.
     */
    public Client saveClient(Client client, User user) throws DatabaseException, ValidationException {
        validateClient(client);

        String query = "INSERT INTO clients (name, email, phone, company, address) VALUES (?, ?, ?, ?, ?)";

        int result = dbConnection.executeUpdate(query,
                client.getName(),
                client.getEmail(),
                client.getPhone(),
                client.getCompany(),
                client.getAddress()
        );

        if (result > 0) {
            repository.save(client);
            changeTracker.recordChange(client, "created", null, client.getName(), user);
            logger.info("Klijent {} uspješno spremljen", client.getName());
        }

        return client;
    }

    /**
     * Ažurira postojećeg klijenta.
     */
    public Client updateClient(Long id, Client client, User user)
            throws DatabaseException, ValidationException {
        validateClient(client);

        // Dohvati stare podatke za praćenje promjena
        Client oldClient = findById(id)
                .orElseThrow(() -> new PreferenceNotFoundException(id, 0L));

        String query = "UPDATE clients SET name = ?, email = ?, phone = ?, company = ?, address = ? WHERE id = ?";

        int result = dbConnection.executeUpdate(query,
                client.getName(),
                client.getEmail(),
                client.getPhone(),
                client.getCompany(),
                client.getAddress(),
                id
        );

        if (result > 0) {
            // Zabilježi promjene
            if (!oldClient.getName().equals(client.getName())) {
                changeTracker.recordChange(client, "name", oldClient.getName(), client.getName(), user);
            }
            if (!oldClient.getEmail().equals(client.getEmail())) {
                changeTracker.recordChange(client, "email", oldClient.getEmail(), client.getEmail(), user);
            }

            repository.update(id, client);
            logger.info("Klijent ID {} uspješno ažuriran", id);
        }

        return client;
    }

    /**
     * Briše klijenta.
     */
    public boolean deleteClient(Long id, User user) throws DatabaseException {
        String query = "DELETE FROM clients WHERE id = ?";

        Client client = findById(id).orElse(null);
        if (client != null) {
            int result = dbConnection.executeUpdate(query, id);
            if (result > 0) {
                repository.delete(id);
                changeTracker.recordChange(client, "deleted", client.getName(), null, user);
                logger.info("Klijent ID {} uspješno obrisan", id);
                return true;
            }
        }

        return false;
    }

    /**
     * Pronalazi klijenta po ID-u.
     */
    public Optional<Client> findById(Long id) throws DatabaseException {
        String query = "SELECT * FROM clients WHERE id = ?";

        try (ResultSet rs = dbConnection.executeQuery(query, id)) {
            if (rs.next()) {
                return Optional.of(mapResultSetToClient(rs));
            }
        } catch (SQLException e) {
            logger.error("Greška pri dohvaćanju klijenta ID: {}", id, e);
        }

        return Optional.empty();
    }

    /**
     * Filtrira klijente po kriteriju.
     */
    public List<Client> filterClients(String searchTerm) throws DatabaseException {
        return getAllClients().stream()
                .filter(c -> c.getName().toLowerCase().contains(searchTerm.toLowerCase()) ||
                        c.getEmail().toLowerCase().contains(searchTerm.toLowerCase()) ||
                        (c.getCompany() != null &&
                                c.getCompany().toLowerCase().contains(searchTerm.toLowerCase())))
                .sorted(Comparator.comparing(Client::getName))
                .toList();
    }

    private Client mapResultSetToClient(ResultSet rs) throws SQLException {
        return new Client.Builder(rs.getString("name"), rs.getString("email"))
                .id(rs.getLong("id"))
                .phone(rs.getString("phone"))
                .company(rs.getString("company"))
                .address(rs.getString("address"))
                .build();
    }

    private void validateClient(Client client) throws ValidationException {
        List<String> errors = new ArrayList<>();

        if (client.getName() == null || client.getName().trim().isEmpty()) {
            errors.add("Ime klijenta je obavezno");
        }

        if (client.getEmail() == null || !client.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            errors.add("Email adresa nije ispravna");
        }

        if (!errors.isEmpty()) {
            throw new ValidationException("Validacijska greška", errors);
        }
    }
}