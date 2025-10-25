package com.ebg.ui;

import com.ebg.model.Customer;
import com.ebg.model.User;
import com.ebg.util.Session;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Customer Dashboard Controller
 * Handles customer-facing features like usage entry, billing, and account management
 */
public class CustomerDashboardController {
    
    // Account status labels
    @FXML private Label currentBillLabel;
    @FXML private Label lastPaymentLabel;
    @FXML private Label accountStatusLabel;
    @FXML private Label customerNameLabel;
    
    /**
     * Initialize the customer dashboard
     */
    @FXML
    private void initialize() {
        System.out.println("👤 Customer Dashboard Controller initialized");
        loadCustomerName();
        loadAccountStatus();
    }
    
    /**
     * Load customer name from the logged-in user
     */
    private void loadCustomerName() {
        try {
            User currentUser = Session.getCurrentUser();
            if (currentUser != null && currentUser.getCustomerId() != null) {
                // For now, use the username as the display name
                // In a real application, you would fetch the customer details from the database
                String displayName = currentUser.getUsername();
                if (customerNameLabel != null) {
                    customerNameLabel.setText("👋 Welcome, " + displayName + "!");
                }
                System.out.println("👤 Customer name loaded: " + displayName);
            } else {
                if (customerNameLabel != null) {
                    customerNameLabel.setText("👋 Welcome, Customer!");
                }
                System.out.println("⚠️ No customer ID found, using default name");
            }
        } catch (Exception e) {
            System.err.println("❌ Error loading customer name: " + e.getMessage());
            if (customerNameLabel != null) {
                customerNameLabel.setText("👋 Welcome, Customer!");
            }
        }
    }

    /**
     * Load account status information
     */
    private void loadAccountStatus() {
        // In a real application, this would load from the database
        currentBillLabel.setText("₹1,250.00");
        lastPaymentLabel.setText("2025-10-15");
        accountStatusLabel.setText("Active");
    }
    
    /**
     * Open Customer Voltage Dashboard
     */
    @FXML
    private void onVoltageSpikeAlerts(ActionEvent event) {
        System.out.println("⚡ Voltage Spike Alerts button clicked!");
        openCustomerVoltageDashboard();
    }
    
    /**
     * Open Billing System window
     */
    @FXML
    private void onBillingSystem(ActionEvent event) {
        System.out.println("💳 Billing System button clicked!");
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/TestPaymentPopup.fxml"));
            Parent root = loader.load();
            
            Stage stage = new Stage();
            stage.setTitle("💳 Billing System - Voltoria");
            stage.setScene(new Scene(root, 800, 700));
            stage.setResizable(true);
            stage.show();
            
            System.out.println("✅ Billing System window opened successfully!");
        } catch (IOException e) {
            System.err.println("❌ Error opening Billing System: " + e.getMessage());
            showAlert("Error", "Failed to open Billing System: " + e.getMessage());
        }
    }
    
    /**
     * Open Energy Forecast window
     */
    @FXML
    private void onEnergyForecast(ActionEvent event) {
        System.out.println("📈 Energy Forecast button clicked!");
        showEnergyForecast();
    }
    
    /**
     * Open Carbon Footprint window
     */
    @FXML
    private void onCarbonFootprint(ActionEvent event) {
        System.out.println("🌍 Carbon Footprint button clicked!");
        showCarbonFootprint();
    }
    
    /**
     * Open Energy Tips window
     */
    @FXML
    private void onEnergyTips(ActionEvent event) {
        System.out.println("💡 Energy Tips button clicked!");
        showEnergyTips();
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
     * Open Customer Voltage Dashboard
     */
    private void openCustomerVoltageDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/CustomerVoltageDashboard.fxml"));
            Parent root = loader.load();
            
            Stage stage = new Stage();
            stage.setTitle("⚡ Your Voltage Dashboard - Voltoria");
            stage.setScene(new Scene(root, 1000, 700));
            stage.setResizable(true);
            stage.show();
            
            System.out.println("✅ Customer Voltage Dashboard opened successfully!");
        } catch (IOException e) {
            System.err.println("❌ Error opening Customer Voltage Dashboard: " + e.getMessage());
            showAlert("Error", "Failed to open Customer Voltage Dashboard: " + e.getMessage());
        }
    }
    
    /**
     * Show energy forecast with predictions
     */
    private void showEnergyForecast() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/EnergyForecastWindow.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("🔮 Energy Forecast - Voltoria");
            stage.setScene(new Scene(root, 1200, 800));
            stage.setResizable(true);
            stage.show();
            System.out.println("✅ Energy Forecast window opened successfully!");
        } catch (IOException e) {
            System.err.println("❌ Error opening Energy Forecast: " + e.getMessage());
            showAlert("Error", "Failed to open Energy Forecast: " + e.getMessage());
        }
    }
    
    /**
     * Show carbon footprint analysis
     */
    private void showCarbonFootprint() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/CarbonFootprintWindow.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("🌱 Carbon Footprint Analysis - Voltoria");
            stage.setScene(new Scene(root, 1200, 800));
            stage.setResizable(true);
            stage.show();
            System.out.println("✅ Carbon Footprint window opened successfully!");
        } catch (IOException e) {
            System.err.println("❌ Error opening Carbon Footprint: " + e.getMessage());
            showAlert("Error", "Failed to open Carbon Footprint: " + e.getMessage());
        }
    }
    
    /**
     * Show energy saving tips
     */
    private void showEnergyTips() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("💡 Energy Saving Tips");
        alert.setHeaderText("Smart Energy Conservation");
        alert.setContentText("Top Energy Saving Tips:\n\n" +
                           "🏠 Home Efficiency:\n" +
                           "• Set AC temperature to 24-26°C\n" +
                           "• Use ceiling fans with AC\n" +
                           "• Insulate windows and doors\n\n" +
                           "💡 Lighting:\n" +
                           "• Switch to LED bulbs\n" +
                           "• Use natural light during day\n" +
                           "• Turn off lights when not needed\n\n" +
                           "🔌 Appliances:\n" +
                           "• Unplug chargers when not in use\n" +
                           "• Use energy-efficient appliances\n" +
                           "• Run full loads in washing machine\n\n" +
                           "📱 Smart Usage:\n" +
                           "• Monitor usage with our app\n" +
                           "• Set usage alerts\n" +
                           "• Track your savings");
        alert.setWidth(500);
        alert.setHeight(500);
        alert.showAndWait();
    }
    
    /**
     * Show alert dialog
     */
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
