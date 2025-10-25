package com.ebg.test;

import com.ebg.service.VoltageMonitoringService;
import com.ebg.service.VoltageMonitoringService.VoltageAlert;
import com.ebg.service.VoltageMonitoringService.VoltageStatus;
import com.ebg.ui.VoltageAlertPopup;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Test class to verify popup functionality independently
 */
public class PopupTest extends Application {
    
    private VoltageAlertPopup popup = new VoltageAlertPopup();
    
    @Override
    public void start(Stage primaryStage) {
        System.out.println("🧪 Starting Popup Test Application");
        
        VBox root = new VBox(20);
        root.setStyle("-fx-padding: 20; -fx-background-color: #f0f0f0;");
        
        Label title = new Label("Voltage Alert Popup Test");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        Button testNormalBtn = new Button("Test Normal Alert");
        testNormalBtn.setOnAction(e -> testNormalAlert());
        
        Button testHighBtn = new Button("Test High Voltage Alert");
        testHighBtn.setOnAction(e -> testHighVoltageAlert());
        
        Button testCriticalBtn = new Button("Test Critical Voltage Alert");
        testCriticalBtn.setOnAction(e -> testCriticalVoltageAlert());
        
        Button testLowBtn = new Button("Test Low Voltage Alert");
        testLowBtn.setOnAction(e -> testLowVoltageAlert());
        
        Button closeBtn = new Button("Close Test");
        closeBtn.setOnAction(e -> primaryStage.close());
        
        root.getChildren().addAll(title, testNormalBtn, testHighBtn, testCriticalBtn, testLowBtn, closeBtn);
        
        Scene scene = new Scene(root, 300, 300);
        primaryStage.setTitle("Voltage Alert Test");
        primaryStage.setScene(scene);
        primaryStage.show();
        
        System.out.println("✅ Test application started - click buttons to test popups");
    }
    
    private void testNormalAlert() {
        System.out.println("Testing normal voltage alert...");
        VoltageAlert alert = new VoltageAlert(230.0, VoltageStatus.NORMAL, "⚡ Voltage: 230.0V");
        popup.showVoltageAlert(alert);
    }
    
    private void testHighVoltageAlert() {
        System.out.println("Testing high voltage alert...");
        VoltageAlert alert = new VoltageAlert(250.0, VoltageStatus.HIGH, "⚠️ Voltage High: 250.0V detected. Check electrical connections.");
        popup.showVoltageAlert(alert);
    }
    
    private void testCriticalVoltageAlert() {
        System.out.println("Testing critical high voltage alert...");
        VoltageAlert alert = new VoltageAlert(290.0, VoltageStatus.CRITICAL_HIGH, "🚨 CRITICAL: Voltage dangerously high at 290.0V! Turn off appliances immediately!");
        popup.showVoltageAlert(alert);
    }
    
    private void testLowVoltageAlert() {
        System.out.println("Testing low voltage alert...");
        VoltageAlert alert = new VoltageAlert(180.0, VoltageStatus.CRITICAL_LOW, "🚨 CRITICAL: Voltage critically low at 180.0V! Check main power supply!");
        popup.showVoltageAlert(alert);
    }
    
    public static void main(String[] args) {
        System.out.println("🚀 Launching Voltage Alert Popup Test");
        launch(args);
    }
}
