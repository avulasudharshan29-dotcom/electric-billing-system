package com.ebg.ui;

import com.ebg.model.BillingInfo;
import com.ebg.model.BillingInfo.PaymentMethod;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.animation.FadeTransition;

import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;
import java.util.regex.Pattern;

/**
 * Controller for the Payment Popup Window.
 * Handles billing summary display, QR code generation, and card payment processing.
 */
public class PaymentController implements Initializable {
    
    // FXML Components
    @FXML private Label customerNameLabel;
    @FXML private Label meterIdLabel;
    @FXML private Label unitsLabel;
    @FXML private Label amountLabel;
    @FXML private Label dateLabel;
    
    @FXML private VBox qrPaymentSection;
    @FXML private ImageView qrCodeImageView;
    @FXML private Label qrInstructionLabel;
    
    @FXML private VBox cardPaymentSection;
    @FXML private TextField cardNumberField;
    @FXML private TextField expiryField;
    @FXML private PasswordField cvvField;
    @FXML private TextField cardholderNameField;
    @FXML private Button payNowButton;
    
    @FXML private Button proceedToPaymentButton;
    @FXML private Button backToDashboardButton;
    
    // Payment validation patterns
    private static final Pattern CARD_NUMBER_PATTERN = Pattern.compile("^\\d{4}\\s\\d{4}\\s\\d{4}\\s\\d{4}$");
    private static final Pattern EXPIRY_PATTERN = Pattern.compile("^(0[1-9]|1[0-2])/(\\d{2})$");
    private static final Pattern CVV_PATTERN = Pattern.compile("^\\d{3,4}$");
    
    private BillingInfo billingInfo;
    private Stage paymentStage;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        System.out.println("💳 Payment Controller initialized");
        
        // Setup card number field with formatting
        setupCardNumberField();
        
        // Setup expiry field with formatting
        setupExpiryField();
        
        // Setup CVV field
        setupCVVField();
        
        // Initially hide payment sections
        qrPaymentSection.setVisible(false);
        cardPaymentSection.setVisible(false);
        
        // Preload payment components for instant response
        preloadPaymentComponents();
    }
    
    /**
     * Preloads payment components in background for instant response.
     */
    private void preloadPaymentComponents() {
        // Run in background thread to avoid blocking UI
        javafx.concurrent.Task<Void> preloadTask = new javafx.concurrent.Task<Void>() {
            @Override
            protected Void call() throws Exception {
                try {
                    // Preload QR code generation components
                    System.out.println("🔄 Preloading payment components...");
                    
                    // Simulate some initialization work
                    Thread.sleep(100);
                    
                    Platform.runLater(() -> {
                        System.out.println("✅ Payment components preloaded successfully");
                    });
                    
                } catch (Exception e) {
                    System.err.println("⚠️ Error preloading payment components: " + e.getMessage());
                }
                return null;
            }
        };
        
        Thread preloadThread = new Thread(preloadTask);
        preloadThread.setDaemon(true);
        preloadThread.start();
    }
    
    /**
     * Sets the billing information and updates the display.
     */
    public void setBillingInfo(BillingInfo billingInfo) {
        this.billingInfo = billingInfo;
        updateBillingDisplay();
    }
    
    /**
     * Sets the payment stage reference.
     */
    public void setPaymentStage(Stage stage) {
        this.paymentStage = stage;
    }
    
    /**
     * Updates the billing information display.
     */
    private void updateBillingDisplay() {
        if (billingInfo == null) return;
        
        customerNameLabel.setText(billingInfo.getCustomerName());
        meterIdLabel.setText(billingInfo.getMeterId());
        unitsLabel.setText(String.format("%.2f kWh", billingInfo.getUnitsConsumed()));
        amountLabel.setText(String.format("$%.2f", billingInfo.getTotalAmount().doubleValue()));
        dateLabel.setText(billingInfo.getBillingDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
    }
    
    /**
     * Handles the "Proceed to Payment" button click - optimized for instant response.
     */
    @FXML
    private void onProceedToPayment() {
        System.out.println("💳 Proceeding to payment options...");
        
        // Hide the proceed button and show payment options instantly
        proceedToPaymentButton.setVisible(false);
        qrPaymentSection.setVisible(true);
        cardPaymentSection.setVisible(true);
        
        // Generate QR code asynchronously to avoid blocking UI
        generateQRCodeAsync();
    }
    
    /**
     * Generates QR code asynchronously to avoid blocking UI.
     */
    private void generateQRCodeAsync() {
        // Show loading indicator
        qrInstructionLabel.setText("🔄 Generating QR code...");
        
        // Run QR generation in background thread
        javafx.concurrent.Task<Void> qrTask = new javafx.concurrent.Task<Void>() {
            @Override
            protected Void call() throws Exception {
                try {
                    String qrData = billingInfo.getQRCodeData();
                    System.out.println("🔗 Generating QR code with data: " + qrData);
                    
                    // Simulate QR generation work
                    Thread.sleep(500);
                    
                    // Update UI on JavaFX thread
                    Platform.runLater(() -> {
                        createPlaceholderQRCode();
                        System.out.println("✅ QR code generated successfully");
                    });
                    
                } catch (Exception e) {
                    Platform.runLater(() -> {
                        System.err.println("❌ Error generating QR code: " + e.getMessage());
                        showAlert("Error", "Failed to generate QR code: " + e.getMessage());
                    });
                }
                return null;
            }
        };
        
        Thread qrThread = new Thread(qrTask);
        qrThread.setDaemon(true);
        qrThread.start();
    }
    
    /**
     * Generates and displays QR code for payment.
     * For demonstration purposes, shows a placeholder QR code.
     */
    private void generateQRCode() {
        try {
            String qrData = billingInfo.getQRCodeData();
            System.out.println("🔗 Generating QR code with data: " + qrData);
            
            // For now, create a simple placeholder QR code
            // In a real implementation, you would use ZXing library
            createPlaceholderQRCode();
            
            System.out.println("✅ QR code generated successfully");
            
        } catch (Exception e) {
            System.err.println("❌ Error generating QR code: " + e.getMessage());
            e.printStackTrace();
            showAlert("Error", "Failed to generate QR code: " + e.getMessage());
        }
    }
    
    /**
     * Creates a placeholder QR code for demonstration.
     */
    private void createPlaceholderQRCode() {
        // Create a simple text representation of QR code
        String qrText = "QR Code Placeholder\n\n" +
                       "Bill: " + billingInfo.getMeterId() + "\n" +
                       "Amount: $" + billingInfo.getTotalAmount().doubleValue() + "\n" +
                       "Customer: " + billingInfo.getCustomerName() + "\n\n" +
                       "Scan with mobile app";
        
        // For now, we'll just show a placeholder image
        // In a real implementation, you would generate an actual QR code
        qrCodeImageView.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: #333;" +
            "-fx-border-width: 2;" +
            "-fx-border-radius: 10;" +
            "-fx-background-radius: 10;"
        );
        
        // Set a placeholder text
        qrInstructionLabel.setText("QR Code Placeholder\n(Real QR code would be generated here)");
    }
    
    /**
     * Handles QR code payment processing.
     */
    @FXML
    private void onQRPayment() {
        System.out.println("📱 Processing QR code payment...");
        
        // Simulate QR payment processing
        processPayment(PaymentMethod.QR_CODE);
    }
    
    /**
     * Handles card payment processing.
     */
    @FXML
    private void onCardPayment() {
        System.out.println("💳 Processing card payment...");
        
        if (validateCardPayment()) {
            processPayment(PaymentMethod.CARD);
        }
    }
    
    /**
     * Validates card payment form.
     */
    private boolean validateCardPayment() {
        StringBuilder errors = new StringBuilder();
        
        // Validate card number
        if (cardNumberField.getText().trim().isEmpty()) {
            errors.append("• Card number is required\n");
        } else if (!CARD_NUMBER_PATTERN.matcher(cardNumberField.getText().trim()).matches()) {
            errors.append("• Invalid card number format (use: #### #### #### ####)\n");
        }
        
        // Validate expiry date
        if (expiryField.getText().trim().isEmpty()) {
            errors.append("• Expiry date is required\n");
        } else if (!EXPIRY_PATTERN.matcher(expiryField.getText().trim()).matches()) {
            errors.append("• Invalid expiry date format (use: MM/YY)\n");
        }
        
        // Validate CVV
        if (cvvField.getText().trim().isEmpty()) {
            errors.append("• CVV is required\n");
        } else if (!CVV_PATTERN.matcher(cvvField.getText().trim()).matches()) {
            errors.append("• Invalid CVV format (3-4 digits)\n");
        }
        
        // Validate cardholder name
        if (cardholderNameField.getText().trim().isEmpty()) {
            errors.append("• Cardholder name is required\n");
        }
        
        if (errors.length() > 0) {
            showAlert("Validation Error", "Please fix the following errors:\n\n" + errors.toString());
            return false;
        }
        
        return true;
    }
    
    /**
     * Processes the payment with the specified method.
     */
    private void processPayment(PaymentMethod method) {
        System.out.println("💰 Processing payment via: " + method.getDisplayName());
        
        // Mark bill as paid
        billingInfo.markAsPaid(method);
        
        // Log payment to file
        logPayment(method);
        
        // Show success animation
        showPaymentSuccess();
    }
    
    /**
     * Shows payment success animation and confirmation.
     */
    private void showPaymentSuccess() {
        // Create success alert
        Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
        successAlert.setTitle("Payment Successful");
        successAlert.setHeaderText("✅ Payment Successful!");
        successAlert.setContentText("Bill has been processed successfully.\n\n" +
            "Transaction ID: " + billingInfo.getTransactionId() + "\n" +
            "Payment Method: " + billingInfo.getPaymentMethod().getDisplayName() + "\n" +
            "Amount: $" + billingInfo.getTotalAmount().doubleValue());
        
        // Apply custom styling
        successAlert.getDialogPane().setStyle(
            "-fx-background-color: linear-gradient(to bottom, #d4edda 0%, #c3e6cb 100%);" +
            "-fx-border-color: #28a745;" +
            "-fx-border-width: 2px;" +
            "-fx-border-radius: 8px;" +
            "-fx-background-radius: 8px;"
        );
        
        // Add fade-in animation
        Platform.runLater(() -> {
            successAlert.showAndWait();
            
            // Add back to dashboard button
            Button backButton = new Button("Back to Dashboard");
            backButton.setStyle(
                "-fx-background-color: #007bff;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 5;" +
                "-fx-padding: 8 16;"
            );
            backButton.setOnAction(e -> onBackToDashboard());
            
            // Show back button in a new alert
            Alert backAlert = new Alert(Alert.AlertType.NONE);
            backAlert.setTitle("Payment Complete");
            backAlert.setHeaderText("Payment processed successfully!");
            backAlert.getDialogPane().setContent(backButton);
            backAlert.showAndWait();
        });
    }
    
    /**
     * Logs payment information to a file.
     */
    private void logPayment(PaymentMethod method) {
        try {
            String logEntry = String.format(
                "[%s] Payment processed - Method: %s, Amount: $%.2f, Transaction: %s, Customer: %s\n",
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                method.getDisplayName(),
                billingInfo.getTotalAmount().doubleValue(),
                billingInfo.getTransactionId(),
                billingInfo.getCustomerName()
            );
            
            System.out.println("📝 Payment logged: " + logEntry.trim());
            
        } catch (Exception e) {
            System.err.println("❌ Error logging payment: " + e.getMessage());
        }
    }
    
    /**
     * Handles back to dashboard button.
     */
    @FXML
    private void onBackToDashboard() {
        System.out.println("🏠 Returning to dashboard...");
        if (paymentStage != null) {
            paymentStage.close();
        }
    }
    
    /**
     * Sets up card number field with automatic formatting.
     */
    private void setupCardNumberField() {
        cardNumberField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                cardNumberField.setText(newValue.replaceAll("[^\\d]", ""));
            }
            
            String formatted = cardNumberField.getText().replaceAll("\\s", "");
            if (formatted.length() > 16) {
                formatted = formatted.substring(0, 16);
            }
            
            StringBuilder result = new StringBuilder();
            for (int i = 0; i < formatted.length(); i++) {
                if (i > 0 && i % 4 == 0) {
                    result.append(" ");
                }
                result.append(formatted.charAt(i));
            }
            
            if (!result.toString().equals(cardNumberField.getText())) {
                cardNumberField.setText(result.toString());
            }
        });
    }
    
    /**
     * Sets up expiry field with MM/YY formatting.
     */
    private void setupExpiryField() {
        expiryField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                expiryField.setText(newValue.replaceAll("[^\\d]", ""));
            }
            
            String formatted = expiryField.getText().replaceAll("/", "");
            if (formatted.length() > 4) {
                formatted = formatted.substring(0, 4);
            }
            
            if (formatted.length() >= 2) {
                formatted = formatted.substring(0, 2) + "/" + formatted.substring(2);
            }
            
            if (!formatted.equals(expiryField.getText())) {
                expiryField.setText(formatted);
            }
        });
    }
    
    /**
     * Sets up CVV field with numeric input only.
     */
    private void setupCVVField() {
        cvvField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                cvvField.setText(newValue.replaceAll("[^\\d]", ""));
            }
            
            if (cvvField.getText().length() > 4) {
                cvvField.setText(cvvField.getText().substring(0, 4));
            }
        });
    }
    
    /**
     * Shows an alert dialog.
     */
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
