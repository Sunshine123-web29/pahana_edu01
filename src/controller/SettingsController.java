package controller;

import dao.SettingsDAO;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import model.Settings;

import java.sql.SQLException;

public class SettingsController {

    @FXML private TextField nameField;
    @FXML private TextArea  addressArea;
    @FXML private TextField phoneField;
    @FXML private TextField taxField;
    @FXML private TextField discountField;
    @FXML private CheckBox  darkModeCheck;

    private Settings current;

    @FXML
    public void initialize() {
        onReload(); // load settings at startup
    }

    @FXML
    public void onReload() {
        try {
            current = SettingsDAO.get();
            nameField.setText(current.getCompanyName());
            addressArea.setText(current.getCompanyAddress());
            phoneField.setText(current.getCompanyPhone());
            taxField.setText(String.valueOf(current.getDefaultTaxPercent()));
            discountField.setText(String.valueOf(current.getDefaultDiscount()));
            darkModeCheck.setSelected(current.isDarkMode());
        } catch (SQLException e) {
            alert("Error", "Failed to load settings:\n" + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    public void onSave() {
        String name = safe(nameField.getText());
        if (name.isEmpty()) {
            alert("Validation", "Company name is required.", Alert.AlertType.WARNING);
            return;
        }

        Double tax = parseDouble(taxField.getText(), "Default Tax %");
        if (tax == null || tax < 0) return;

        Double disc = parseDouble(discountField.getText(), "Default Discount");
        if (disc == null || disc < 0) return;

        current.setCompanyName(name);
        current.setCompanyAddress(safe(addressArea.getText()));
        current.setCompanyPhone(safe(phoneField.getText()));
        current.setDefaultTaxPercent(tax);
        current.setDefaultDiscount(disc);
        current.setDarkMode(darkModeCheck.isSelected());

        try {
            SettingsDAO.save(current);
            alert("Success", "Settings saved.", Alert.AlertType.INFORMATION);
        } catch (SQLException e) {
            alert("Error", "Failed to save settings:\n" + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    // helpers
    private String safe(String s) { return s == null ? "" : s.trim(); }

    private Double parseDouble(String s, String field) {
        try { return Double.parseDouble(s.trim()); }
        catch (Exception e) {
            alert("Validation", "Invalid number in: " + field, Alert.AlertType.WARNING);
            return null;
        }
    }

    private void alert(String title, String msg, Alert.AlertType type) {
        Alert a = new Alert(type);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
