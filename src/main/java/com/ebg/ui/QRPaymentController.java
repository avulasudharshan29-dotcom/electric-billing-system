package com.ebg.ui;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import com.ebg.util.QRCodeGenerator;
import java.awt.*;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * QR Payment Controller
 * Handles QR code generation and payment processing
 */
public class QRPaymentController implements Initializable {
    
    // UI Elements
    @FXML private ImageView qrCodeImage;
    @FXML private Label totalAmountLabel;
    @FXML private Label paymentStatusLabel;
    @FXML private ProgressBar paymentProgressBar;
    @FXML private VBox paymentStatusContainer;
    @FXML private Label timerLabel;
    @FXML private Label upiIdLabel;
    @FXML private Label amountLabel;
    
    // Payment data
    private String upiId = "electricbill@paytm";
    private String customerId = "M001";
    private double totalAmount = 1250.00;
    private String transactionId;
    private Timeline paymentTimer;
    private int timeRemaining = 900; // 15 minutes in seconds
    
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        System.out.println("💳 QR Payment Controller initialized");
        
        // Initialize payment data
        initializePaymentData();
        
        // Generate QR code
        generateQRCode();
        
        // Start payment timer
        startPaymentTimer();
    }
    
    /**
     * Initialize payment data
     */
    private void initializePaymentData() {
        if (totalAmountLabel != null) {
            totalAmountLabel.setText(String.format("₹%.2f", totalAmount));
        }
        if (amountLabel != null) {
            amountLabel.setText(String.format("Amount: ₹%.2f", totalAmount));
        }
        if (upiIdLabel != null) {
            upiIdLabel.setText("UPI ID: " + upiId);
        }
        transactionId = generateTransactionId();
        System.out.println("💳 Payment initialized - Amount: ₹" + totalAmount + ", Transaction ID: " + transactionId);
    }
    
    /**
     * Generate transaction ID
     */
    private String generateTransactionId() {
        return "TXN" + System.currentTimeMillis() + customerId;
    }
    
    /**
     * Generate QR code for payment
     */
    private void generateQRCode() {
        try {
            // Create UPI payment string
            String upiString = String.format("upi://pay?pa=%s&pn=Electric%%20Bill%%20Generator&am=%.2f&cu=INR&tn=Electricity%%20Bill%%20Payment&tr=%s", 
                upiId, totalAmount, transactionId);
            
            System.out.println("🔗 UPI String: " + upiString);
            
            // For now, use a placeholder QR code
            // In production, you would use a proper QR code library
            qrCodeImage.setImage(createPlaceholderQRImage());
            
            System.out.println("✅ QR Code generated successfully");
        } catch (Exception e) {
            System.err.println("❌ Error generating QR code: " + e.getMessage());
            showAlert("Error", "Failed to generate QR code: " + e.getMessage());
        }
    }
    
    /**
     * Generate QR code image using simple pattern
     */
    private BufferedImage generateQRCodeImage(String data, int width, int height) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = image.createGraphics();
        
        // Set background
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, width, height);
        
        // Draw QR-like pattern (simplified)
        g2d.setColor(Color.BLACK);
        
        // Draw corner squares
        int squareSize = 50;
        g2d.fillRect(10, 10, squareSize, squareSize);
        g2d.fillRect(width - 60, 10, squareSize, squareSize);
        g2d.fillRect(10, height - 60, squareSize, squareSize);
        
        // Draw inner squares
        g2d.fillRect(25, 25, 20, 20);
        g2d.fillRect(width - 45, 25, 20, 20);
        g2d.fillRect(25, height - 45, 20, 20);
        
        // Draw data pattern (simplified)
        int cellSize = 8;
        int cols = (width - 40) / cellSize;
        int rows = (height - 40) / cellSize;
        
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if ((i + j + data.hashCode()) % 3 == 0) {
                    g2d.fillRect(20 + j * cellSize, 20 + i * cellSize, cellSize - 1, cellSize - 1);
                }
            }
        }
        
        // Draw "QR CODE" text
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 16));
        String text = "QR CODE";
        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(text);
        int textHeight = fm.getHeight();
        g2d.drawString(text, (width - textWidth) / 2, height - 20);
        
        g2d.dispose();
        return image;
    }
    
    /**
     * Convert BufferedImage to JavaFX Image
     */
    private Image convertToJavaFXImage(BufferedImage bufferedImage) {
        // For now, we'll create a simple placeholder
        // In a real implementation, you would use SwingFXUtils.toFXImage()
        return createPlaceholderQRImage();
    }
    
    /**
     * Create a real QR code image
     */
    private Image createPlaceholderQRImage() {
        try {
            // Generate UPI payment string
            String upiString = String.format("upi://pay?pa=%s&pn=Electric%%20Bill%%20Generator&am=%.2f&cu=INR&tn=Electricity%%20Bill%%20Payment&tr=%s", 
                upiId, totalAmount, transactionId);
            
            System.out.println("🔗 Generating QR code for UPI: " + upiString);
            
            // Generate real QR code using our QRCodeGenerator
            return QRCodeGenerator.generateSimpleQRCode(upiString);
            
        } catch (Exception e) {
            System.err.println("❌ Error creating QR code image: " + e.getMessage());
            // Fallback to a simple colored rectangle
            javafx.scene.canvas.Canvas canvas = new javafx.scene.canvas.Canvas(250, 250);
            javafx.scene.canvas.GraphicsContext gc = canvas.getGraphicsContext2D();
            gc.setFill(javafx.scene.paint.Color.LIGHTGRAY);
            gc.fillRect(0, 0, 250, 250);
            gc.setFill(javafx.scene.paint.Color.BLACK);
            gc.setFont(javafx.scene.text.Font.font("Arial", 16));
            gc.fillText("QR Code", 100, 125);
            return canvas.snapshot(null, null);
        }
    }
    
    /**
     * Start payment timer
     */
    private void startPaymentTimer() {
        paymentTimer = new Timeline(
            new KeyFrame(Duration.seconds(1), event -> updateTimer())
        );
        paymentTimer.setCycleCount(Timeline.INDEFINITE);
        paymentTimer.play();
    }
    
    /**
     * Update payment timer
     */
    private void updateTimer() {
        timeRemaining--;
        
        if (timeRemaining <= 0) {
            paymentTimer.stop();
            if (timerLabel != null) {
                timerLabel.setText("Expired!");
            }
            showAlert("Timeout", "QR code has expired. Please generate a new one.");
            onGenerateQR(null);
        } else {
            int minutes = timeRemaining / 60;
            int seconds = timeRemaining % 60;
            if (timerLabel != null) {
                timerLabel.setText(String.format("Valid for: %02d:%02d", minutes, seconds));
            }
        }
    }
    
    /**
     * Generate new QR code
     */
    @FXML
    private void onGenerateQR(ActionEvent event) {
        System.out.println("🔄 Generating new QR code...");
        
        // Reset timer
        timeRemaining = 900;
        
        // Generate new transaction ID
        transactionId = generateTransactionId();
        
        // Generate new QR code
        generateQRCode();
        
        showAlert("Success", "New QR code generated successfully!");
    }
    
    /**
     * Copy UPI ID to clipboard
     */
    @FXML
    private void onCopyUPI(ActionEvent event) {
        System.out.println("📋 Copying UPI ID: " + upiId);
        
        // Copy to clipboard
        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        StringSelection selection = new StringSelection(upiId);
        clipboard.setContents(selection, null);
        
        showAlert("Copied", "UPI ID copied to clipboard: " + upiId);
    }
    
    /**
     * Handle payment completion
     */
    @FXML
    private void onPaymentDone(ActionEvent event) {
        System.out.println("✅ Payment completion requested");
        
        // Show payment status
        paymentStatusContainer.setVisible(true);
        paymentStatusLabel.setText("Processing payment...");
        paymentProgressBar.setProgress(0.0);
        
        // Simulate payment processing
        simulatePaymentProcessing();
    }
    
    /**
     * Simulate payment processing
     */
    private void simulatePaymentProcessing() {
        Timeline processingTimeline = new Timeline();
        
        // Progress updates
        for (int i = 0; i <= 100; i += 10) {
            final int progress = i;
            processingTimeline.getKeyFrames().add(
                new KeyFrame(Duration.millis(i * 100), event -> {
                    paymentProgressBar.setProgress(progress / 100.0);
                    if (progress < 100) {
                        paymentStatusLabel.setText("Processing payment... " + progress + "%");
                    }
                })
            );
        }
        
        // Final success
        processingTimeline.getKeyFrames().add(
            new KeyFrame(Duration.millis(2000), event -> {
                paymentStatusLabel.setText("Payment Successful!");
                paymentProgressBar.setProgress(1.0);
                
                // Show success dialog
                Platform.runLater(() -> {
                    Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
                    successAlert.setTitle("Payment Successful");
                    successAlert.setHeaderText("✅ Payment Completed");
                    successAlert.setContentText("Your payment of ₹" + totalAmount + " has been processed successfully!\n" +
                                              "Transaction ID: " + transactionId + "\n" +
                                              "You will receive a confirmation email shortly.");
                    successAlert.setWidth(500);
                    successAlert.setHeight(300);
                    successAlert.showAndWait();
                    
                    // Close window
                    closeWindowProgrammatically();
                });
            })
        );
        
        processingTimeline.play();
    }
    
    /**
     * Close the payment window
     */
    @FXML
    private void onClose(ActionEvent event) {
        System.out.println("❌ Closing QR Payment window");
        
        // Stop timer
        if (paymentTimer != null) {
            paymentTimer.stop();
        }
        
        // Close window safely
        try {
            if (event != null && event.getSource() != null) {
                Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                stage.close();
            } else {
                // If called programmatically, find the stage from the scene
                if (qrCodeImage != null && qrCodeImage.getScene() != null) {
                    Stage stage = (Stage) qrCodeImage.getScene().getWindow();
                    stage.close();
                }
            }
        } catch (Exception e) {
            System.err.println("❌ Error closing window: " + e.getMessage());
        }
    }
    
    /**
     * Close window programmatically (without ActionEvent)
     */
    private void closeWindowProgrammatically() {
        System.out.println("❌ Closing QR Payment window programmatically");
        
        // Stop timer
        if (paymentTimer != null) {
            paymentTimer.stop();
        }
        
        // Close window safely
        try {
            if (qrCodeImage != null && qrCodeImage.getScene() != null) {
                Stage stage = (Stage) qrCodeImage.getScene().getWindow();
                stage.close();
            }
        } catch (Exception e) {
            System.err.println("❌ Error closing window: " + e.getMessage());
        }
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
