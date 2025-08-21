package controller;

import dao.UserDAO;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.User;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    protected void onLoginClick() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        System.out.println("Entered Username: [" + username + "]");
        System.out.println("Entered Password: [" + password + "]");

        User user = UserDAO.login(username, password);

        if (user != null) {
            String role = user.getRole().trim();
            System.out.println("Login passed → Redirecting to dashboard for role: " + role);

            try {
                Stage stage = (Stage) usernameField.getScene().getWindow();
                FXMLLoader loader;

                if (role.equalsIgnoreCase("Admin")) {
                    loader = new FXMLLoader(getClass().getResource("/dashboard.fxml"));
                } else if (role.equalsIgnoreCase("Staff")) {
                    loader = new FXMLLoader(getClass().getResource("/staff_dashboard.fxml"));
                } else {
                    showAlert("Login Failed", "Unknown user role: " + role);
                    return;
                }

                Scene scene = new Scene(loader.load());
                stage.setScene(scene);
                stage.setTitle(role + " Dashboard");
                stage.show();

            } catch (Exception e) {
                e.printStackTrace();
                showAlert("Error", "Failed to load dashboard: " + e.getMessage());
            }

        } else {
            showAlert("Login Failed", "Invalid username or password.");
            System.out.println("Login failed → No matching user");
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
