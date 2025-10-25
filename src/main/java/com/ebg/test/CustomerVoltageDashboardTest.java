package com.ebg.test;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Test class for Customer Voltage Dashboard
 */
public class CustomerVoltageDashboardTest extends Application {
    
    @Override
    public void start(Stage primaryStage) throws Exception {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/CustomerVoltageDashboard.fxml"));
            Parent root = loader.load();
            
            Scene scene = new Scene(root, 1000, 700);
            scene.getStylesheets().add(getClass().getResource("/styles/enhanced-ui.css").toExternalForm());
            
            primaryStage.setTitle("Customer Voltage Dashboard Test");
            primaryStage.setScene(scene);
            primaryStage.setResizable(true);
            primaryStage.show();
            
            System.out.println("✅ Customer Voltage Dashboard Test opened successfully!");
        } catch (Exception e) {
            System.err.println("❌ Error opening Customer Voltage Dashboard Test: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
