package com.ebg.ui;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Simple test controller for PaymentPopup.fxml
 */
public class TestPaymentController implements Initializable {
    
    @FXML private Label customerNameLabel;
    @FXML private Label meterIdLabel;
    @FXML private Label unitsLabel;
    @FXML private Label amountLabel;
    @FXML private Label dateLabel;
    @FXML private Button proceedToPaymentButton;
    @FXML private VBox qrPaymentSection;
    @FXML private ImageView qrCodeImageView;
    @FXML private Label qrInstructionLabel;
    @FXML private VBox cardPaymentSection;
    @FXML private TextField cardNumberField;
    @FXML private TextField expiryField;
    @FXML private PasswordField cvvField;
    @FXML private TextField cardholderNameField;
    @FXML private Button payNowButton;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        System.out.println("✅ Test Payment Controller initialized successfully!");
        
        // Set sample data
        if (customerNameLabel != null) customerNameLabel.setText("Test Customer");
        if (meterIdLabel != null) meterIdLabel.setText("M001");
        if (unitsLabel != null) unitsLabel.setText("150.5 kWh");
        if (amountLabel != null) amountLabel.setText("$125.50");
        if (dateLabel != null) dateLabel.setText("2024-01-15 14:30");
        
        // Initially hide payment sections
        if (qrPaymentSection != null) qrPaymentSection.setVisible(false);
        if (cardPaymentSection != null) cardPaymentSection.setVisible(false);
    }
    
    @FXML
    private void onProceedToPayment() {
        System.out.println("💳 Proceed to Payment clicked!");
        if (qrPaymentSection != null) qrPaymentSection.setVisible(true);
        if (cardPaymentSection != null) cardPaymentSection.setVisible(true);
        if (proceedToPaymentButton != null) proceedToPaymentButton.setVisible(false);
    }
    
    @FXML
    private void onQRPayment() {
        System.out.println("📱 QR Payment clicked!");
        
        try {
            // Open QR Payment Window
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/fxml/QRPaymentWindow.fxml"));
            javafx.scene.Parent root = loader.load();
            
            javafx.stage.Stage stage = new javafx.stage.Stage();
            stage.setTitle("💳 QR Code Payment - Electric Bill Generator");
            stage.setScene(new javafx.scene.Scene(root, 800, 600));
            stage.setResizable(true);
            stage.show();
            
            System.out.println("✅ QR Payment window opened successfully!");
        } catch (Exception e) {
            System.err.println("❌ Error opening QR Payment window: " + e.getMessage());
            showAlert("Error", "Failed to open QR Payment window: " + e.getMessage());
        }
    }
    
    @FXML
    private void onCardPayment() {
        System.out.println("💳 Card Payment clicked!");
        showAlert("Success", "Card Payment successful!");
    }
    
    @FXML
    private void onBackToDashboard() {
        System.out.println("🏠 Back to Dashboard clicked!");
        Stage stage = (Stage) customerNameLabel.getScene().getWindow();
        stage.close();
    }
    
    private void showAlert(String title, String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

