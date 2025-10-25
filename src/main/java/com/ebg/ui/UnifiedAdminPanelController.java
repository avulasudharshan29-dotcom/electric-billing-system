package com.ebg.ui;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import com.ebg.util.Session;

import java.io.IOException;
import java.net.URL;

/**
 * Unified Admin Panel Controller
 * Main dashboard for the Voltoria Power Management System
 * Provides centralized access to all administrative features
 */
public class UnifiedAdminPanelController {
    
    @FXML
    public void initialize() {
        System.out.println("🚀 Unified Admin Panel Controller initialized successfully!");
    }
    
    /**
     * Open Customer Management window
     */
    @FXML
    private void onCustomerManagement(ActionEvent event) {
        System.out.println("👥 Customer Management button clicked!");
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/UserManagementWindow.fxml"));
            Parent root = loader.load();
            
            Stage stage = new Stage();
            stage.setTitle("👥 Customer Management - Voltoria");
            stage.setScene(new Scene(root, 900, 600));
            stage.setResizable(true);
            stage.show();
            
            System.out.println("✅ Customer Management window opened successfully!");
        } catch (IOException e) {
            System.err.println("❌ Error opening Customer Management: " + e.getMessage());
            showAlert("Error", "Failed to open Customer Management: " + e.getMessage());
        }
    }
    
    /**
     * Open Reports window
     */
    @FXML
    private void onViewReports(ActionEvent event) {
        System.out.println("📊 View Reports button clicked!");
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/ReportsWindow.fxml"));
            Parent root = loader.load();
            
            Stage stage = new Stage();
            stage.setTitle("📊 Reports Dashboard - Voltoria");
            stage.setScene(new Scene(root, 1000, 700));
            stage.setResizable(true);
            stage.show();
            
            System.out.println("✅ Reports window opened successfully!");
        } catch (IOException e) {
            System.err.println("❌ Error opening Reports: " + e.getMessage());
            showAlert("Error", "Failed to open Reports: " + e.getMessage());
        }
    }
    
    /**
     * Open System Settings window
     */
    @FXML
    private void onSystemSettings(ActionEvent event) {
        System.out.println("⚙️ System Settings button clicked!");
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/SystemSettings.fxml"));
            Parent root = loader.load();
            
            Stage stage = new Stage();
            stage.setTitle("⚙️ System Settings - Voltoria");
            stage.setScene(new Scene(root, 1000, 700));
            stage.setResizable(true);
            stage.show();
            
            System.out.println("✅ System Settings window opened successfully!");
        } catch (IOException e) {
            System.err.println("❌ Error opening System Settings: " + e.getMessage());
            showAlert("Error", "Failed to open System Settings: " + e.getMessage());
        }
    }
    
    /**
     * Open Enter Usage Data window
     */
    @FXML
    private void onEnterUsage(ActionEvent event) {
        System.out.println("📊 Enter Usage Data button clicked!");
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/ErrorFreeEnterUsage.fxml"));
            Parent root = loader.load();
            
            Stage stage = new Stage();
            stage.setTitle("📊 Enter Usage Data - Voltoria");
            stage.setScene(new Scene(root, 800, 600));
            stage.setResizable(true);
            stage.show();
            
            System.out.println("✅ Enter Usage Data window opened successfully!");
        } catch (IOException e) {
            System.err.println("❌ Error opening Enter Usage Data: " + e.getMessage());
            showAlert("Error", "Failed to open Enter Usage Data: " + e.getMessage());
        }
    }
    
    /**
     * Open Voltage Monitoring window (Admin Only)
     */
    @FXML
    private void onVoltageMonitoring(ActionEvent event) {
        System.out.println("⚠️ Voltage Monitoring button clicked!");
        
        // Check if user is admin
        if (!isAdminUser()) {
            showAccessDeniedAlert();
            return;
        }
        
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/VoltageAlertsWindow.fxml"));
            Parent root = loader.load();
            
            Stage stage = new Stage();
            stage.setTitle("⚠️ Voltage Monitoring - Voltoria (Admin)");
            stage.setScene(new Scene(root, 1000, 700));
            stage.setResizable(true);
            stage.show();
            
            System.out.println("✅ Voltage Monitoring window opened successfully!");
        } catch (IOException e) {
            System.err.println("❌ Error opening Voltage Monitoring: " + e.getMessage());
            showAlert("Error", "Failed to open Voltage Monitoring: " + e.getMessage());
        }
    }
    
    /**
     * Check if current user is admin
     */
    private boolean isAdminUser() {
        try {
            com.ebg.model.User currentUser = com.ebg.util.Session.getCurrentUser();
            return currentUser != null && currentUser.getRole() == com.ebg.model.User.Role.ADMIN;
        } catch (Exception e) {
            System.err.println("❌ Error checking user role: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Show access denied alert for non-admin users
     */
    private void showAccessDeniedAlert() {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Access Denied");
        alert.setHeaderText("Admin Access Required");
        alert.setContentText("Access Denied! Only Admin can view Voltage Monitoring data.");
        alert.setWidth(400);
        alert.setHeight(200);
        alert.showAndWait();
        System.out.println("🚫 Access denied: Non-admin user attempted to access Voltage Monitoring");
    }
    
    /**
     * Handle logout action
     */
    @FXML
    private void onLogout(ActionEvent event) {
        System.out.println("🚪 Logout button clicked!");
        
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Logout Confirmation");
        confirmAlert.setHeaderText("Are you sure you want to logout?");
        confirmAlert.setContentText("You will be redirected to the login screen.");
        
        if (confirmAlert.showAndWait().orElse(null) == ButtonType.OK) {
            try {
                // Clear session
                Session.clear();
                System.out.println("✅ Session cleared");
                
                // Navigate back to original login page (matching MainApp exactly)
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Login.fxml"));
                Parent root = loader.load();
                Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                Scene scene = new Scene(root, 500, 600);
                
                // Load the same CSS as MainApp
                scene.getStylesheets().add(getClass().getResource("/styles/login.css").toExternalForm());
                
                stage.setScene(scene);
                stage.setTitle("Voltoria - Login");
                stage.setResizable(false);
                stage.show();
                
                System.out.println("✅ Logout successful! Returned to login screen.");
            } catch (IOException e) {
                System.err.println("❌ Error during logout: " + e.getMessage());
                showAlert("Error", "Failed to logout: " + e.getMessage());
            }
        }
    }
    
    /**
     * Show alert dialog
     */
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
