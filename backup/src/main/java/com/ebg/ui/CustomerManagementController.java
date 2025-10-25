package com.ebg.ui;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;

import java.io.IOException;

public class CustomerManagementController {
    
    @FXML
    private void onBackToDashboard(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/UnifiedAdminPanel.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root, 1000, 700));
            stage.setTitle("Admin Dashboard");
            stage.show();
        } catch (IOException e) {
            showAlert("Error", "Failed to return to dashboard: " + e.getMessage());
        }
    }
    
    @FXML
    private void onAddCustomer(ActionEvent event) {
        showAlert("Add Customer", "Add customer functionality will be implemented here.");
    }
    
    @FXML
    private void onEditCustomer(ActionEvent event) {
        showAlert("Edit Customer", "Edit customer functionality will be implemented here.");
    }
    
    @FXML
    private void onViewCustomers(ActionEvent event) {
        showAlert("View Customers", "View customers functionality will be implemented here.");
    }
    
    @FXML
    private void onDeleteCustomer(ActionEvent event) {
        showAlert("Delete Customer", "Delete customer functionality will be implemented here.");
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
