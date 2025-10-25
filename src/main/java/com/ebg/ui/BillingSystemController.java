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

public class BillingSystemController {
    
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
    private void onGenerateBills(ActionEvent event) {
        showAlert("Generate Bills", "Generate bills functionality will be implemented here.");
    }
    
    @FXML
    private void onProcessPayments(ActionEvent event) {
        showAlert("Process Payments", "Process payments functionality will be implemented here.");
    }
    
    @FXML
    private void onViewBills(ActionEvent event) {
        showAlert("View Bills", "View bills functionality will be implemented here.");
    }
    
    @FXML
    private void onBillingReports(ActionEvent event) {
        showAlert("Billing Reports", "Billing reports functionality will be implemented here.");
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
