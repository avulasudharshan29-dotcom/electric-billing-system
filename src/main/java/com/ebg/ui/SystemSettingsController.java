package com.ebg.ui;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import java.net.URL;
import java.util.*;

public class SystemSettingsController implements Initializable {
    
    // General Settings
    @FXML private TextField appNameField;
    @FXML private TextField versionField;
    @FXML private TextField dbUrlField;
    @FXML private CheckBox autoSaveCheckBox;
    
    // UI Settings
    @FXML private ComboBox<String> themeComboBox;
    @FXML private ComboBox<String> languageComboBox;
    @FXML private Slider fontSizeSlider;
    @FXML private Label fontSizeLabel;
    
    // Security Settings
    @FXML private TextField sessionTimeoutField;
    @FXML private ComboBox<String> passwordPolicyComboBox;
    @FXML private CheckBox twoFactorCheckBox;
    
    // Notification Settings
    @FXML private CheckBox emailNotificationsCheckBox;
    @FXML private CheckBox smsNotificationsCheckBox;
    @FXML private ComboBox<String> notificationFrequencyComboBox;
    
    // Action and Status
    @FXML private Label statusLabel;
    
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        System.out.println("⚙️ System Settings Controller initialized");
        
        // Initialize UI components
        initializeComboBoxes();
        initializeSlider();
        loadCurrentSettings();
    }
    
    private void initializeComboBoxes() {
        // Theme ComboBox
        themeComboBox.getItems().addAll("Light", "Dark", "Auto");
        themeComboBox.setValue("Light");
        
        // Language ComboBox
        languageComboBox.getItems().addAll("English", "Spanish", "French");
        languageComboBox.setValue("English");
        
        // Password Policy ComboBox
        passwordPolicyComboBox.getItems().addAll("Basic", "Medium", "Strong");
        passwordPolicyComboBox.setValue("Medium");
        
        // Notification Frequency ComboBox
        notificationFrequencyComboBox.getItems().addAll("Immediate", "Daily", "Weekly");
        notificationFrequencyComboBox.setValue("Immediate");
    }
    
    private void initializeSlider() {
        // Font size slider
        fontSizeSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            fontSizeLabel.setText(String.format("%.0fpx", newVal));
        });
    }
    
    private void loadCurrentSettings() {
        // Load current settings (in a real app, this would come from a config file or database)
        appNameField.setText("Electric Bill Generator");
        versionField.setText("1.0.0");
        dbUrlField.setText("jdbc:mysql://localhost:3306/ebg");
        autoSaveCheckBox.setSelected(true);
        
        themeComboBox.setValue("Light");
        languageComboBox.setValue("English");
        fontSizeSlider.setValue(14);
        
        sessionTimeoutField.setText("30");
        passwordPolicyComboBox.setValue("Medium");
        twoFactorCheckBox.setSelected(false);
        
        emailNotificationsCheckBox.setSelected(true);
        smsNotificationsCheckBox.setSelected(false);
        notificationFrequencyComboBox.setValue("Immediate");
        
        statusLabel.setText("Settings loaded successfully");
    }
    
    @FXML
    private void onSaveSettings(ActionEvent event) {
        System.out.println("💾 Save Settings clicked");
        
        try {
            // Validate settings
            if (!validateSettings()) {
                return;
            }
            
            // Save settings (in a real app, this would save to config file or database)
            saveSettingsToConfig();
            
            statusLabel.setText("Settings saved successfully!");
            showAlert("Success", "Settings have been saved successfully.");
            
        } catch (Exception e) {
            System.err.println("❌ Error saving settings: " + e.getMessage());
            e.printStackTrace();
            statusLabel.setText("Error saving settings: " + e.getMessage());
            showAlert("Error", "Failed to save settings: " + e.getMessage());
        }
    }
    
    @FXML
    private void onResetDefaults(ActionEvent event) {
        System.out.println("🔄 Reset to Defaults clicked");
        
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Reset to Defaults");
        alert.setHeaderText("Are you sure you want to reset all settings to their default values?");
        alert.setContentText("This action cannot be undone.");
        
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            loadDefaultSettings();
            statusLabel.setText("Settings reset to defaults");
            showAlert("Success", "Settings have been reset to their default values.");
        }
    }
    
    @FXML
    private void onCancel(ActionEvent event) {
        System.out.println("❌ Cancel clicked");
        closeWindow(event);
    }
    
    @FXML
    private void onClose(ActionEvent event) {
        System.out.println("❌ Close clicked");
        closeWindow(event);
    }
    
    private boolean validateSettings() {
        // Validate application name
        if (appNameField.getText().trim().isEmpty()) {
            showAlert("Validation Error", "Application name cannot be empty.");
            return false;
        }
        
        // Validate version
        if (versionField.getText().trim().isEmpty()) {
            showAlert("Validation Error", "Version cannot be empty.");
            return false;
        }
        
        // Validate database URL
        if (dbUrlField.getText().trim().isEmpty()) {
            showAlert("Validation Error", "Database URL cannot be empty.");
            return false;
        }
        
        // Validate session timeout
        try {
            int timeout = Integer.parseInt(sessionTimeoutField.getText().trim());
            if (timeout < 1 || timeout > 1440) { // 1 minute to 24 hours
                showAlert("Validation Error", "Session timeout must be between 1 and 1440 minutes.");
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert("Validation Error", "Session timeout must be a valid number.");
            return false;
        }
        
        return true;
    }
    
    private void saveSettingsToConfig() {
        // In a real application, this would save to a configuration file or database
        System.out.println("💾 Saving settings to configuration...");
        
        // Simulate saving
        try {
            Thread.sleep(500); // Simulate processing time
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        System.out.println("✅ Settings saved successfully");
    }
    
    private void loadDefaultSettings() {
        // Load default settings
        appNameField.setText("Electric Bill Generator");
        versionField.setText("1.0.0");
        dbUrlField.setText("jdbc:mysql://localhost:3306/ebg");
        autoSaveCheckBox.setSelected(true);
        
        themeComboBox.setValue("Light");
        languageComboBox.setValue("English");
        fontSizeSlider.setValue(14);
        
        sessionTimeoutField.setText("30");
        passwordPolicyComboBox.setValue("Medium");
        twoFactorCheckBox.setSelected(false);
        
        emailNotificationsCheckBox.setSelected(true);
        smsNotificationsCheckBox.setSelected(false);
        notificationFrequencyComboBox.setValue("Immediate");
    }
    
    private void closeWindow(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
        System.out.println("✅ System Settings window closed");
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
