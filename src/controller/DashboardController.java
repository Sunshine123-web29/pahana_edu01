package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.io.IOException;

public class DashboardController {

    @FXML private AnchorPane contentArea;

    // Sidebar buttons for highlighting active menu
    @FXML private Button btnDashboard;
    @FXML private Button btnCustomers;
    @FXML private Button btnItems;
    @FXML private Button btnBilling;
    @FXML private Button btnReports;
    @FXML private Button btnSettings;

    @FXML
    public void initialize() {
        // Show dashboard view by default
        loadView("/views/dashboard_view.fxml");
        highlight(btnDashboard);
    }

    /**
     * Loads an FXML view into the center content area.
     */
    private void loadView(String fxmlPath) {
        try {
            Parent view = FXMLLoader.load(getClass().getResource(fxmlPath));
            contentArea.getChildren().setAll(view);

            // Stretch to fill area
            AnchorPane.setTopAnchor(view, 0.0);
            AnchorPane.setRightAnchor(view, 0.0);
            AnchorPane.setBottomAnchor(view, 0.0);
            AnchorPane.setLeftAnchor(view, 0.0);

        } catch (IOException e) {
            showError("View Load Error", "Could not load: " + fxmlPath + "\n" + e.getMessage());
        }
    }

    /**
     * Highlights the active sidebar button.
     */
    private void highlight(Button active) {
        Button[] all = {btnDashboard, btnCustomers, btnItems, btnBilling, btnReports, btnSettings};
        for (Button b : all) {
            if (b != null) b.getStyleClass().remove("active");
        }
        if (active != null && !active.getStyleClass().contains("active")) {
            active.getStyleClass().add("active");
        }
    }

    // Sidebar navigation handlers
    @FXML public void loadDashboard()     { highlight(btnDashboard); loadView("/views/dashboard_view.fxml"); }
    @FXML public void loadViewCustomers() { highlight(btnCustomers); loadView("/views/customers_view.fxml"); }
    @FXML public void loadItems()         { highlight(btnItems); loadView("/views/items_view.fxml"); }
    @FXML public void loadBilling()       { highlight(btnBilling); loadView("/views/billing_view.fxml"); }
    @FXML public void loadReports()       { highlight(btnReports); loadView("/views/reports_view.fxml"); }
    @FXML public void loadSettings()      { highlight(btnSettings); loadView("/views/settings_view.fxml"); }

    @FXML
    public void logout() {
        try {
            Stage stage = (Stage) contentArea.getScene().getWindow();
            stage.close();
            Stage loginStage = new Stage();
            Scene scene = new Scene(FXMLLoader.load(getClass().getResource("/login.fxml")));
            loginStage.setTitle("Login");
            loginStage.setScene(scene);
            loginStage.show();
        } catch (IOException e) {
            showError("Logout Error", e.getMessage());
        }
    }

    private void showError(String title, String message) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle("Dashboard Error");
        a.setHeaderText(title);
        a.setContentText(message);
        a.showAndWait();
    }
}
