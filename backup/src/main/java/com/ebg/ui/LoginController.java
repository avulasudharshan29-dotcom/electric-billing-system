package com.ebg.ui;

import com.ebg.model.User;
import com.ebg.service.AuthService;
import com.ebg.util.Session;
import com.ebg.util.DataSourceProvider;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.Optional;

/**
 * Login controller using AuthService to authenticate and navigate by role.
 */
public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Label messageLabel;

    private final AuthService authService = new AuthService();

    @FXML
    private void onLogin(ActionEvent event) {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            messageLabel.setText("Please enter username and password.");
            return;
        }

        try {
            Optional<User> userOpt = authService.login(username, password);
            if (userOpt.isEmpty()) {
                messageLabel.setText("Invalid credentials.");
                return;
            }

            User user = userOpt.get();
            Session.setCurrentUser(user);
            String fxml = user.getRole() == User.Role.ADMIN ? "/fxml/UnifiedAdminPanel.fxml" : "/fxml/ConsumerDashboard.fxml";
            
            URL fxmlUrl = getClass().getResource(fxml);
            if (fxmlUrl == null) {
                messageLabel.setText("Dashboard file not found: " + fxml);
                return;
            }
            
            Parent root = FXMLLoader.load(fxmlUrl);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            
            // Set appropriate size based on role
            if (user.getRole() == User.Role.ADMIN) {
                stage.setScene(new Scene(root, 1200, 800));
                stage.setTitle("⚡ Admin Panel - Electric Bill Generator");
            } else {
                stage.setScene(new Scene(root, 800, 600));
                stage.setTitle("Consumer Dashboard - Electric Bill Generator");
            }
            
            stage.setResizable(true);
            stage.show();
        } catch (Exception e) {
            messageLabel.setText("Login failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}


