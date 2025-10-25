package com.ebg.ui;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.event.ActionEvent;

import java.io.IOException;
import java.net.URL;

/**
 * Error-free Enter Usage Controller
 * Handles usage data entry with proper validation and error handling
 */
public class ErrorFreeEnterUsageController {
    
    @FXML private ComboBox<String> customerCombo;
    @FXML private TextField monthField;
    @FXML private TextField yearField;
    @FXML private TextField unitsField;
    @FXML private TextArea notesArea;
    @FXML private Label statusLabel;
    
    /**
     * Initialize the usage entry form
     * Sets up the UI and loads sample data
     */
    @FXML
    public void initialize() {
        System.out.println("📊 Error-Free Enter Usage Controller initialized successfully!");
        
        // Load sample customers
        loadSampleCustomers();
        
        // Set current month and year
        setCurrentDate();
        
        // Initialize status
        if (statusLabel != null) {
            statusLabel.setText("Ready to enter usage data");
        }
    }
    
    /**
     * Load sample customer data for testing
     */
    private void loadSampleCustomers() {
        if (customerCombo != null) {
            customerCombo.getItems().addAll(
                "John Smith (ACC001)",
                "Jane Doe (ACC002)", 
                "Bob Johnson (ACC003)",
                "Alice Brown (ACC004)",
                "Charlie Wilson (ACC005)"
            );
        }
    }
    
    /**
     * Set current month and year
     */
    private void setCurrentDate() {
        java.time.LocalDate now = java.time.LocalDate.now();
        if (monthField != null) {
            monthField.setText(String.valueOf(now.getMonthValue()));
        }
        if (yearField != null) {
            yearField.setText(String.valueOf(now.getYear()));
        }
    }
    
    /**
     * Handle Save button click
     * Validates and saves usage data
     */
    @FXML
    private void onSave(ActionEvent event) {
        System.out.println("💾 Save button clicked!");
        
        // Validate input
        if (!validateInput()) {
            return;
        }
        
        try {
            // Simulate saving data
            String customer = customerCombo.getValue();
            String month = monthField.getText();
            String year = yearField.getText();
            String units = unitsField.getText();
            String notes = notesArea.getText();
            
            // Show success message
            showSuccessDialog("Usage Data Saved", 
                "Usage data has been saved successfully!\n\n" +
                "Customer: " + customer + "\n" +
                "Period: " + month + "/" + year + "\n" +
                "Units: " + units + " kWh\n" +
                "Notes: " + (notes.isEmpty() ? "None" : notes));
            
            // Clear form
            clearForm();
            
            System.out.println("✅ Usage data saved successfully");
            
        } catch (Exception e) {
            System.err.println("❌ Error saving usage data: " + e.getMessage());
            e.printStackTrace();
            showErrorDialog("Error", "Failed to save usage data: " + e.getMessage());
        }
    }
    
    /**
     * Handle Back button click
     * Returns to admin dashboard
     */
    @FXML
    private void onBack(ActionEvent event) {
        System.out.println("🔙 Back button clicked!");
        
        try {
            URL fxmlUrl = getClass().getResource("/fxml/UnifiedAdminPanel.fxml");
            if (fxmlUrl == null) {
                showErrorDialog("Error", "Admin dashboard not found!");
                return;
            }
            
            Parent root = FXMLLoader.load(fxmlUrl);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root, 1000, 700));
            stage.setTitle("Admin Dashboard - Electric Bill Generator");
            stage.show();
            
            System.out.println("✅ Returned to admin dashboard");
        } catch (IOException e) {
            System.err.println("❌ Error returning to dashboard: " + e.getMessage());
            e.printStackTrace();
            showErrorDialog("Error", "Failed to return to dashboard: " + e.getMessage());
        }
    }
    
    /**
     * Handle Clear button click
     * Clears all form fields
     */
    @FXML
    private void onClear(ActionEvent event) {
        System.out.println("🧹 Clear button clicked!");
        clearForm();
    }
    
    /**
     * Validate user input
     * @return true if input is valid, false otherwise
     */
    private boolean validateInput() {
        StringBuilder errors = new StringBuilder();
        
        // Validate customer selection
        if (customerCombo.getValue() == null || customerCombo.getValue().isEmpty()) {
            errors.append("• Please select a customer\n");
        }
        
        // Validate month
        if (monthField.getText().isEmpty()) {
            errors.append("• Please enter a month (1-12)\n");
        } else {
            try {
                int month = Integer.parseInt(monthField.getText());
                if (month < 1 || month > 12) {
                    errors.append("• Month must be between 1 and 12\n");
                }
            } catch (NumberFormatException e) {
                errors.append("• Month must be a valid number\n");
            }
        }
        
        // Validate year
        if (yearField.getText().isEmpty()) {
            errors.append("• Please enter a year\n");
        } else {
            try {
                int year = Integer.parseInt(yearField.getText());
                int currentYear = java.time.LocalDate.now().getYear();
                if (year < 2000 || year > currentYear + 1) {
                    errors.append("• Year must be between 2000 and " + (currentYear + 1) + "\n");
                }
            } catch (NumberFormatException e) {
                errors.append("• Year must be a valid number\n");
            }
        }
        
        // Validate units
        if (unitsField.getText().isEmpty()) {
            errors.append("• Please enter units consumed\n");
        } else {
            try {
                double units = Double.parseDouble(unitsField.getText());
                if (units < 0) {
                    errors.append("• Units consumed cannot be negative\n");
                } else if (units > 10000) {
                    errors.append("• Units consumed seems too high (max 10,000)\n");
                }
            } catch (NumberFormatException e) {
                errors.append("• Units consumed must be a valid number\n");
            }
        }
        
        // Show errors if any
        if (errors.length() > 0) {
            showErrorDialog("Validation Error", "Please fix the following errors:\n\n" + errors.toString());
            return false;
        }
        
        return true;
    }
    
    /**
     * Clear all form fields
     */
    private void clearForm() {
        if (customerCombo != null) {
            customerCombo.setValue(null);
        }
        if (monthField != null) {
            monthField.clear();
        }
        if (yearField != null) {
            yearField.clear();
        }
        if (unitsField != null) {
            unitsField.clear();
        }
        if (notesArea != null) {
            notesArea.clear();
        }
        if (statusLabel != null) {
            statusLabel.setText("Form cleared");
        }
        
        // Reset to current date
        setCurrentDate();
    }
    
    /**
     * Show success dialog
     * @param title Dialog title
     * @param message Success message
     */
    private void showSuccessDialog(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.getDialogPane().setPrefWidth(500);
        alert.showAndWait();
    }
    
    /**
     * Show error dialog
     * @param title Dialog title
     * @param message Error message
     */
    private void showErrorDialog(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.getDialogPane().setPrefWidth(500);
        alert.showAndWait();
    }
}
