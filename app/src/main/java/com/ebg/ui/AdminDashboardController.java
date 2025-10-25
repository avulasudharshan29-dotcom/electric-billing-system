package com.ebg.ui;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import com.ebg.util.Session;

import java.io.IOException;
import java.net.URL;

public class AdminDashboardController {
    
    @FXML
    private void onOpenAdminPanel(ActionEvent event) {
        try {
            URL fxmlUrl = getClass().getResource("/fxml/AdminPanel.fxml");
            Parent root = FXMLLoader.load(fxmlUrl);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root, 800, 600));
            stage.setTitle("Admin Panel");
            stage.show();
        } catch (IOException e) {
            showAlert("Error", "Failed to open admin panel: " + e.getMessage());
        }
    }
    
    @FXML
    private void onEnterUsage(ActionEvent event) {
        try {
            URL fxmlUrl = getClass().getResource("/fxml/EnterUsage.fxml");
            Parent root = FXMLLoader.load(fxmlUrl);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root, 600, 500));
            stage.setTitle("Enter Monthly Usage");
            stage.show();
        } catch (IOException e) {
            showAlert("Error", "Failed to open usage entry form: " + e.getMessage());
        }
    }
    
    @FXML
    private void onViewReports(ActionEvent event) {
        showAlert("Reports", "System reports will be displayed here.\n\nAvailable reports:\n- Customer Usage Reports\n- Billing Reports\n- Revenue Reports\n- System Performance Reports");
    }
    
    @FXML
    private void onCustomerManagement(ActionEvent event) {
        showAlert("Customer Management", "Customer management features will be available here:\n\n- Add new customers\n- Edit customer information\n- View customer details\n- Manage customer accounts");
    }
    
    @FXML
    private void onBillingSystem(ActionEvent event) {
        showAlert("Billing System", "Billing system features will be available here:\n\n- Process monthly bills\n- Generate bill reports\n- Manage billing cycles\n- Handle payment processing");
    }
    
    @FXML
    private void onSystemSettings(ActionEvent event) {
        showAlert("System Settings", "System configuration options will be available here:\n\n- Tariff plan management\n- System parameters\n- User permissions\n- Database settings");
    }
    
    @FXML
    private void onLogout(ActionEvent event) {
        try {
            Session.setCurrentUser(null);
            URL fxmlUrl = getClass().getResource("/fxml/Login.fxml");
            Parent root = FXMLLoader.load(fxmlUrl);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root, 420, 260));
            stage.setTitle("Login");
            stage.show();
        } catch (IOException e) {
            showAlert("Error", "Failed to logout: " + e.getMessage());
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
