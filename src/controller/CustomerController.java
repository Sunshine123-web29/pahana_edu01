package controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import model.Customer;
import dao.DBConnection;

import java.sql.*;

public class CustomerController {

    @FXML private TextField searchField;
    @FXML private TableView<Customer> customerTable;
    @FXML private TableColumn<Customer, Integer> idColumn;
    @FXML private TableColumn<Customer, String> nameColumn;
    @FXML private TableColumn<Customer, String> emailColumn;
    @FXML private TableColumn<Customer, String> phoneColumn;
    @FXML private TableColumn<Customer, String> addressColumn;
    @FXML private Label placeholderLabel;

    private final ObservableList<Customer> customers = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        addressColumn.setCellValueFactory(new PropertyValueFactory<>("address"));

        customerTable.setItems(customers);
        loadCustomers();
    }

    private void loadCustomers() {
        customers.clear();
        String query = "SELECT * FROM customers";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                customers.add(new Customer(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("address")
                ));
            }

            placeholderLabel.setVisible(customers.isEmpty());

        } catch (SQLException e) {
            showAlert("Error", "Failed to load customers:\n" + e.getMessage());
        }
    }

    @FXML
    public void onSearch() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            loadCustomers();
            return;
        }

        customers.clear();
        String query = "SELECT * FROM customers WHERE name LIKE ? OR email LIKE ? OR phone LIKE ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            String like = "%" + keyword + "%";
            stmt.setString(1, like);
            stmt.setString(2, like);
            stmt.setString(3, like);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                customers.add(new Customer(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("address")
                ));
            }

            placeholderLabel.setVisible(customers.isEmpty());

        } catch (SQLException e) {
            showAlert("Error", "Search failed:\n" + e.getMessage());
        }
    }

    // =========================
    // Unified ADD (single dialog)
    // =========================
    @FXML
    public void onAdd() {
        CustomerData data = promptCustomerData("Add Customer", null);
        if (data == null) return;

        String query = "INSERT INTO customers (name, email, phone, address) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, data.name);
            stmt.setString(2, data.email);
            stmt.setString(3, data.phone);
            stmt.setString(4, data.address);
            stmt.executeUpdate();

            loadCustomers();

        } catch (SQLException e) {
            showAlert("Error", "Failed to add customer:\n" + e.getMessage());
        }
    }

    // ============================
    // Unified UPDATE (single dialog)
    // ============================
    @FXML
    public void onUpdate() {
        Customer selected = customerTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Warning", "Please select a customer to update.");
            return;
        }

        CustomerData data = promptCustomerData("Update Customer", selected);
        if (data == null) return;

        String query = "UPDATE customers SET name=?, email=?, phone=?, address=? WHERE id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, data.name);
            stmt.setString(2, data.email);
            stmt.setString(3, data.phone);
            stmt.setString(4, data.address);
            stmt.setInt(5, selected.getId());

            stmt.executeUpdate();
            loadCustomers();
            customerTable.getSelectionModel().clearSelection();

        } catch (SQLException e) {
            showAlert("Error", "Failed to update customer:\n" + e.getMessage());
        }
    }

    @FXML
    public void onDelete() {
        Customer selected = customerTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Warning", "Please select a customer to delete.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Are you sure to delete this customer?",
                ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText("Delete Confirmation");
        confirm.showAndWait();

        if (confirm.getResult() == ButtonType.YES) {
            String query = "DELETE FROM customers WHERE id=?";

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(query)) {

                stmt.setInt(1, selected.getId());
                stmt.executeUpdate();

                loadCustomers();
                customerTable.getSelectionModel().clearSelection();

            } catch (SQLException e) {
                showAlert("Error", "Failed to delete customer:\n" + e.getMessage());
            }
        }
    }

    // =========================
    // Dialog + Validation helpers
    // =========================

    /** Simple DTO for dialog result */
    private static class CustomerData {
        String name, email, phone, address;
        CustomerData(String n, String e, String p, String a) {
            this.name = n; this.email = e; this.phone = p; this.address = a;
        }
    }

    /** One dialog to add/update; returns null if cancelled */
    private CustomerData promptCustomerData(String title, Customer existing) {
        Dialog<CustomerData> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(null);

        ButtonType saveBtnType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtnType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        TextField nameField    = new TextField(existing == null ? "" : existing.getName());
        TextField emailField   = new TextField(existing == null ? "" : existing.getEmail());
        TextField phoneField   = new TextField(existing == null ? "" : existing.getPhone());
        TextField addressField = new TextField(existing == null ? "" : existing.getAddress());

        nameField.setPromptText("Full name");
        emailField.setPromptText("email@example.com");
        phoneField.setPromptText("Phone number");
        addressField.setPromptText("Address");

        grid.addRow(0, new Label("Name:"),    nameField);
        grid.addRow(1, new Label("Email:"),   emailField);
        grid.addRow(2, new Label("Phone:"),   phoneField);
        grid.addRow(3, new Label("Address:"), addressField);

        dialog.getDialogPane().setContent(grid);

        Node saveBtn = dialog.getDialogPane().lookupButton(saveBtnType);
        saveBtn.setDisable(true);

        Runnable validate = () -> {
            String name = safe(nameField.getText());
            String email = safe(emailField.getText());
            String phone = safe(phoneField.getText());
            // Basic validation: name non-empty; email pattern; phone digits(7-15)
            boolean ok = !name.isEmpty()
                    && (email.isEmpty() || isValidEmail(email))
                    && (phone.isEmpty() || isValidPhone(phone));
            saveBtn.setDisable(!ok);
        };

        nameField.textProperty().addListener((o, a, b) -> validate.run());
        emailField.textProperty().addListener((o, a, b) -> validate.run());
        phoneField.textProperty().addListener((o, a, b) -> validate.run());
        addressField.textProperty().addListener((o, a, b) -> validate.run());
        validate.run();

        dialog.setResultConverter(btn -> {
            if (btn == saveBtnType) {
                return new CustomerData(
                        safe(nameField.getText()),
                        safe(emailField.getText()),
                        safe(phoneField.getText()),
                        safe(addressField.getText())
                );
            }
            return null;
        });

        var result = dialog.showAndWait();
        return result.orElse(null);
    }

    private String safe(String s) {
        return s == null ? "" : s.trim();
    }

    private boolean isValidEmail(String email) {
        // very simple email check; you can tighten if you want
        return email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    }

    private boolean isValidPhone(String phone) {
        // allow + and digits; 7-15 digits typical international range
        return phone.matches("^[+]?\\d{7,15}$");
    }

    // Legacy prompt helpers (unused now but kept if other screens rely on them)
    private String prompt(String message) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setHeaderText(message);
        return dialog.showAndWait().orElse(null);
    }

    private String prompt(String message, String defaultValue) {
        TextInputDialog dialog = new TextInputDialog(defaultValue);
        dialog.setHeaderText(message);
        return dialog.showAndWait().orElse(null);
    }

    private boolean isEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
