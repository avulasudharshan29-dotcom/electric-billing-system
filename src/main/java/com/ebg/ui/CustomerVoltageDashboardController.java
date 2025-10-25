package com.ebg.ui;

import com.ebg.util.Session;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;
import java.util.ResourceBundle;

/**
 * Customer Voltage Dashboard Controller
 * Provides personalized voltage monitoring for individual customers
 */
public class CustomerVoltageDashboardController implements Initializable {
    
    // UI Elements
    @FXML private Label voltageValueLabel;
    @FXML private Label statusIndicatorLabel;
    @FXML private Label statusTextLabel;
    @FXML private Label statusMessageLabel;
    @FXML private Label averageVoltageLabel;
    @FXML private Label peakVoltageLabel;
    @FXML private Label efficiencyScoreLabel;
    @FXML private LineChart<String, Number> voltageChart;
    @FXML private CategoryAxis timeAxis;
    @FXML private NumberAxis voltageAxis;
    
    // Chart data
    private XYChart.Series<String, Number> voltageSeries;
    
    // Data
    private ObservableList<XYChart.Data<String, Number>> voltageData;
    private Random random = new Random();
    private Timeline voltageUpdateTimeline;
    private double currentVoltage = 220.0;
    private double averageVoltage = 218.0;
    private double peakVoltage = 245.0;
    
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        System.out.println("⚡ Customer Voltage Dashboard Controller initialized");
        
        // Initialize chart
        initializeChart();
        
        // Initialize data
        initializeData();
        
        // Start real-time updates
        startVoltageUpdates();
        
        // Update initial display
        updateVoltageDisplay();
    }
    
    /**
     * Initialize the voltage chart
     */
    private void initializeChart() {
        // Configure axes
        timeAxis.setLabel("Time");
        voltageAxis.setLabel("Voltage (V)");
        voltageAxis.setLowerBound(180);
        voltageAxis.setUpperBound(260);
        voltageAxis.setTickUnit(20);
        
        // Initialize series
        voltageSeries = new XYChart.Series<>();
        voltageSeries.setName("Voltage Reading");
        voltageData = FXCollections.observableArrayList();
        voltageSeries.setData(voltageData);
        
        // Add series to chart
        voltageChart.getData().add(voltageSeries);
        
        // Add initial data points (last 24 hours)
        generateHistoricalData();
        
        // Configure chart
        voltageChart.setTitle("Voltage Trend (Last 24 Hours)");
        voltageChart.setAnimated(true);
        voltageChart.setCreateSymbols(true);
        voltageChart.setLegendVisible(false);
    }
    
    /**
     * Generate historical voltage data for the last 24 hours
     */
    private void generateHistoricalData() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        
        for (int i = 23; i >= 0; i--) {
            LocalDateTime time = now.minusHours(i);
            String timeLabel = time.format(formatter);
            
            // Generate realistic voltage data with some variation
            double baseVoltage = 220.0;
            double variation = (random.nextGaussian() * 15) + (Math.sin(i * 0.3) * 10);
            double voltage = Math.max(180, Math.min(260, baseVoltage + variation));
            
            voltageData.add(new XYChart.Data<>(timeLabel, voltage));
        }
    }
    
    /**
     * Initialize data and statistics
     */
    private void initializeData() {
        // Calculate statistics from historical data
        double sum = 0;
        double max = 0;
        for (XYChart.Data<String, Number> data : voltageData) {
            double value = data.getYValue().doubleValue();
            sum += value;
            max = Math.max(max, value);
        }
        
        averageVoltage = sum / voltageData.size();
        peakVoltage = max;
        
        // Update labels
        averageVoltageLabel.setText(String.format("%.1fV", averageVoltage));
        peakVoltageLabel.setText(String.format("%.1fV", peakVoltage));
        
        // Calculate efficiency score (based on how close to 220V)
        double efficiency = Math.max(0, 100 - Math.abs(averageVoltage - 220) * 2);
        efficiencyScoreLabel.setText(String.format("%.0f%%", efficiency));
    }
    
    /**
     * Start real-time voltage updates
     */
    private void startVoltageUpdates() {
        voltageUpdateTimeline = new Timeline(
            new KeyFrame(Duration.seconds(5), event -> updateVoltage())
        );
        voltageUpdateTimeline.setCycleCount(Timeline.INDEFINITE);
        voltageUpdateTimeline.play();
    }
    
    /**
     * Update voltage reading
     */
    private void updateVoltage() {
        // Generate new voltage reading with realistic variation
        double variation = (random.nextGaussian() * 8) + (Math.sin(System.currentTimeMillis() * 0.001) * 5);
        currentVoltage = Math.max(180, Math.min(260, 220 + variation));
        
        // Update display
        updateVoltageDisplay();
        
        // Add new data point to chart
        addNewDataPoint();
        
        // Check for voltage alerts
        checkVoltageAlerts();
    }
    
    /**
     * Check for voltage alerts and show notifications
     */
    private void checkVoltageAlerts() {
        if (currentVoltage > 250) {
            showVoltageAlert("CRITICAL VOLTAGE ALERT!", 
                "Voltage is critically high: " + String.format("%.1fV", currentVoltage) + 
                "\nPlease check your electrical appliances immediately!", 
                Alert.AlertType.ERROR);
        } else if (currentVoltage > 240) {
            showVoltageAlert("HIGH VOLTAGE WARNING", 
                "Voltage is above normal: " + String.format("%.1fV", currentVoltage) + 
                "\nConsider reducing electrical load.", 
                Alert.AlertType.WARNING);
        } else if (currentVoltage < 190) {
            showVoltageAlert("LOW VOLTAGE WARNING", 
                "Voltage is below normal: " + String.format("%.1fV", currentVoltage) + 
                "\nCheck for power supply issues.", 
                Alert.AlertType.WARNING);
        }
    }
    
    /**
     * Show voltage alert with custom styling
     */
    private void showVoltageAlert(String title, String message, Alert.AlertType alertType) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText("⚡ Voltage Alert");
        alert.setContentText(message);
        alert.setWidth(500);
        alert.setHeight(300);
        
        // Custom styling for alerts
        if (alertType == Alert.AlertType.ERROR) {
            alert.getDialogPane().setStyle("-fx-background-color: #ffebee; -fx-border-color: #f44336;");
        } else if (alertType == Alert.AlertType.WARNING) {
            alert.getDialogPane().setStyle("-fx-background-color: #fff3e0; -fx-border-color: #ff9800;");
        }
        
        alert.showAndWait();
    }
    
    /**
     * Update voltage display and status
     */
    private void updateVoltageDisplay() {
        // Update voltage value
        voltageValueLabel.setText(String.format("%.1fV", currentVoltage));
        
        // Determine status based on voltage
        String statusIcon, statusText, statusMessage;
        String statusClass;
        
        if (currentVoltage < 200) {
            statusIcon = "🟢";
            statusText = "Eco Mode";
            statusMessage = "Running efficiently - Low voltage detected";
            statusClass = "eco-status";
        } else if (currentVoltage <= 240) {
            statusIcon = "🟡";
            statusText = "Medium Usage";
            statusMessage = "Medium load detected - Normal operation";
            statusClass = "medium-status";
        } else {
            statusIcon = "🔴";
            statusText = "Critical Usage";
            statusMessage = "Critical high voltage! Please check appliances";
            statusClass = "critical-status";
        }
        
        // Update status labels
        statusIndicatorLabel.setText(statusIcon);
        statusTextLabel.setText(statusText);
        statusMessageLabel.setText(statusMessage);
        
        // Apply status styling
        statusIndicatorLabel.getStyleClass().clear();
        statusIndicatorLabel.getStyleClass().addAll("status-icon", statusClass);
        statusTextLabel.getStyleClass().clear();
        statusTextLabel.getStyleClass().addAll("status-text", statusClass);
        statusMessageLabel.getStyleClass().clear();
        statusMessageLabel.getStyleClass().addAll("status-message", statusClass);
    }
    
    /**
     * Add new data point to the chart
     */
    private void addNewDataPoint() {
        LocalDateTime now = LocalDateTime.now();
        String timeLabel = now.format(DateTimeFormatter.ofPattern("HH:mm"));
        
        // Add new data point
        voltageData.add(new XYChart.Data<>(timeLabel, currentVoltage));
        
        // Keep only last 24 data points
        if (voltageData.size() > 24) {
            voltageData.remove(0);
        }
        
        // Update statistics
        updateStatistics();
    }
    
    /**
     * Update statistics based on current data
     */
    private void updateStatistics() {
        double sum = 0;
        double max = 0;
        for (XYChart.Data<String, Number> data : voltageData) {
            double value = data.getYValue().doubleValue();
            sum += value;
            max = Math.max(max, value);
        }
        
        averageVoltage = sum / voltageData.size();
        peakVoltage = max;
        
        // Update labels
        averageVoltageLabel.setText(String.format("%.1fV", averageVoltage));
        peakVoltageLabel.setText(String.format("%.1fV", peakVoltage));
        
        // Calculate efficiency score
        double efficiency = Math.max(0, 100 - Math.abs(averageVoltage - 220) * 2);
        efficiencyScoreLabel.setText(String.format("%.0f%%", efficiency));
    }
    
    /**
     * Refresh data manually
     */
    @FXML
    private void onRefresh(ActionEvent event) {
        System.out.println("🔄 Refresh button clicked!");
        updateVoltage();
        showAlert("Data Refreshed", "Voltage data has been updated successfully.");
    }
    
    /**
     * Close the dashboard
     */
    @FXML
    private void onClose(ActionEvent event) {
        System.out.println("❌ Close button clicked!");
        
        // Stop the timeline
        if (voltageUpdateTimeline != null) {
            voltageUpdateTimeline.stop();
        }
        
        // Close the window
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
        System.out.println("✅ Customer Voltage Dashboard closed");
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
    
    /**
     * Cleanup when controller is destroyed
     */
    public void cleanup() {
        if (voltageUpdateTimeline != null) {
            voltageUpdateTimeline.stop();
        }
    }
}
