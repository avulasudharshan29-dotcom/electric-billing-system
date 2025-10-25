package com.ebg.ui;

import com.ebg.service.VoltageMonitoringService.VoltageAlert;
import com.ebg.service.VoltageMonitoringService.VoltageStatus;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * Custom popup for displaying voltage alerts
 */
public class VoltageAlertPopup {
    
    private Stage popupStage;
    private Timeline blinkTimeline;
    private Timeline autoCloseTimeline;
    
    /**
     * Show voltage alert popup
     */
    public void showVoltageAlert(VoltageAlert alert) {
        // Ensure we're on the JavaFX Application Thread
        if (!javafx.application.Platform.isFxApplicationThread()) {
            javafx.application.Platform.runLater(() -> showVoltageAlert(alert));
            return;
        }
        
        try {
            System.out.println("🔔 Creating voltage popup for: " + alert.getStatus());
            
            // Close existing popup if any
            closePopup();
            
            // Create new popup stage
            popupStage = new Stage();
            popupStage.initStyle(StageStyle.UNDECORATED);
            popupStage.initModality(Modality.NONE);
            popupStage.setAlwaysOnTop(true);
            popupStage.setResizable(false);
            
            // Create popup content
            VBox root = createPopupContent(alert);
            Scene scene = new Scene(root);
            popupStage.setScene(scene);
            
            // Position popup in top-right corner
            popupStage.setX(javafx.stage.Screen.getPrimary().getVisualBounds().getWidth() - 400);
            popupStage.setY(50);
            
            // Show popup
            popupStage.show();
            System.out.println("✅ Voltage popup displayed successfully");
            
            // Add entrance animation
            FadeTransition fadeIn = new FadeTransition(Duration.millis(300), root);
            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);
            fadeIn.play();
            
            // Add blinking effect for critical alerts
            if (alert.getStatus() == VoltageStatus.CRITICAL_HIGH || 
                alert.getStatus() == VoltageStatus.CRITICAL_LOW) {
                startBlinking();
            }
            
            // Auto-close after 10 seconds for non-critical alerts
            if (alert.getStatus() != VoltageStatus.CRITICAL_HIGH && 
                alert.getStatus() != VoltageStatus.CRITICAL_LOW) {
                startAutoClose();
            }
            
        } catch (Exception e) {
            System.err.println("❌ Error showing voltage popup: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Create popup content based on alert type
     */
    private VBox createPopupContent(VoltageAlert alert) {
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.setPrefSize(350, 200);
        root.setMaxSize(350, 200);
        
        // Set background color based on alert severity
        Color bgColor = getBackgroundColor(alert.getStatus());
        root.setBackground(new Background(new BackgroundFill(bgColor, new CornerRadii(10), Insets.EMPTY)));
        
        // Add drop shadow
        DropShadow shadow = new DropShadow();
        shadow.setRadius(10);
        shadow.setOffsetX(0);
        shadow.setOffsetY(5);
        shadow.setColor(Color.BLACK.deriveColor(0, 0, 0, 0.3));
        root.setEffect(shadow);
        
        // Header with icon and title
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        
        Label iconLabel = new Label(getIcon(alert.getStatus()));
        iconLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        iconLabel.setTextFill(getTextColor(alert.getStatus()));
        
        Label titleLabel = new Label(getTitle(alert.getStatus()));
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        titleLabel.setTextFill(getTextColor(alert.getStatus()));
        
        header.getChildren().addAll(iconLabel, titleLabel);
        
        // Voltage value
        Label voltageLabel = new Label(String.format("%.1f V", alert.getVoltage()));
        voltageLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        voltageLabel.setTextFill(getTextColor(alert.getStatus()));
        voltageLabel.setAlignment(Pos.CENTER);
        
        // Alert message
        Label messageLabel = new Label(alert.getMessage());
        messageLabel.setFont(Font.font("Arial", 12));
        messageLabel.setTextFill(getTextColor(alert.getStatus()));
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(300);
        
        // Timestamp
        LocalDateTime timestamp = LocalDateTime.ofInstant(
            Instant.ofEpochMilli(alert.getTimestamp()), 
            ZoneId.systemDefault()
        );
        Label timeLabel = new Label("Detected: " + timestamp.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        timeLabel.setFont(Font.font("Arial", 10));
        timeLabel.setTextFill(getTextColor(alert.getStatus()).deriveColor(0, 0, 0, 0.7));
        
        // Action buttons
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);
        
        Button acknowledgeBtn = new Button("Acknowledge");
        acknowledgeBtn.setStyle(getButtonStyle(alert.getStatus()));
        acknowledgeBtn.setOnAction(e -> closePopup());
        
        Button dismissBtn = new Button("Dismiss");
        dismissBtn.setStyle("-fx-background-color: #666666; -fx-text-fill: white; -fx-background-radius: 5;");
        dismissBtn.setOnAction(e -> closePopup());
        
        buttonBox.getChildren().addAll(acknowledgeBtn, dismissBtn);
        
        // Add all components to root
        root.getChildren().addAll(header, voltageLabel, messageLabel, timeLabel, buttonBox);
        root.setAlignment(Pos.CENTER);
        
        return root;
    }
    
    /**
     * Get background color based on voltage status
     */
    private Color getBackgroundColor(VoltageStatus status) {
        if (status == VoltageStatus.NORMAL) {
            return Color.LIGHTGREEN;
        } else if (status == VoltageStatus.HIGH || status == VoltageStatus.LOW) {
            return Color.ORANGE;
        } else if (status == VoltageStatus.CRITICAL_HIGH || status == VoltageStatus.CRITICAL_LOW) {
            return Color.LIGHTCORAL;
        } else {
            return Color.LIGHTGRAY;
        }
    }
    
    /**
     * Get text color based on voltage status
     */
    private Color getTextColor(VoltageStatus status) {
        if (status == VoltageStatus.NORMAL) {
            return Color.DARKGREEN;
        } else if (status == VoltageStatus.HIGH || status == VoltageStatus.LOW) {
            return Color.DARKORANGE;
        } else if (status == VoltageStatus.CRITICAL_HIGH || status == VoltageStatus.CRITICAL_LOW) {
            return Color.DARKRED;
        } else {
            return Color.BLACK;
        }
    }
    
    /**
     * Get icon based on voltage status
     */
    private String getIcon(VoltageStatus status) {
        if (status == VoltageStatus.NORMAL) {
            return "✅";
        } else if (status == VoltageStatus.HIGH || status == VoltageStatus.LOW) {
            return "⚠️";
        } else if (status == VoltageStatus.CRITICAL_HIGH || status == VoltageStatus.CRITICAL_LOW) {
            return "🚨";
        } else {
            return "⚡";
        }
    }
    
    /**
     * Get title based on voltage status
     */
    private String getTitle(VoltageStatus status) {
        switch (status) {
            case NORMAL:
                return "Voltage Normal";
            case HIGH:
                return "Voltage High";
            case LOW:
                return "Voltage Low";
            case CRITICAL_HIGH:
                return "CRITICAL: High Voltage";
            case CRITICAL_LOW:
                return "CRITICAL: Low Voltage";
            default:
                return "Voltage Alert";
        }
    }
    
    /**
     * Get button style based on voltage status
     */
    private String getButtonStyle(VoltageStatus status) {
        switch (status) {
            case NORMAL:
                return "-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-background-radius: 5;";
            case HIGH:
            case LOW:
                return "-fx-background-color: #FF9800; -fx-text-fill: white; -fx-background-radius: 5;";
            case CRITICAL_HIGH:
            case CRITICAL_LOW:
                return "-fx-background-color: #F44336; -fx-text-fill: white; -fx-background-radius: 5;";
            default:
                return "-fx-background-color: #2196F3; -fx-text-fill: white; -fx-background-radius: 5;";
        }
    }
    
    /**
     * Start blinking animation for critical alerts
     */
    private void startBlinking() {
        if (blinkTimeline != null) {
            blinkTimeline.stop();
        }
        
        blinkTimeline = new Timeline(
            new KeyFrame(Duration.millis(500), e -> {
                if (popupStage != null) {
                    popupStage.setOpacity(popupStage.getOpacity() == 1.0 ? 0.3 : 1.0);
                }
            })
        );
        blinkTimeline.setCycleCount(Timeline.INDEFINITE);
        blinkTimeline.play();
    }
    
    /**
     * Start auto-close timer
     */
    private void startAutoClose() {
        if (autoCloseTimeline != null) {
            autoCloseTimeline.stop();
        }
        
        autoCloseTimeline = new Timeline(
            new KeyFrame(Duration.seconds(10), e -> closePopup())
        );
        autoCloseTimeline.play();
    }
    
    /**
     * Close the popup
     */
    public void closePopup() {
        if (blinkTimeline != null) {
            blinkTimeline.stop();
        }
        if (autoCloseTimeline != null) {
            autoCloseTimeline.stop();
        }
        if (popupStage != null) {
            popupStage.close();
            popupStage = null;
        }
    }
    
    /**
     * Check if popup is currently showing
     */
    public boolean isShowing() {
        return popupStage != null && popupStage.isShowing();
    }
}
