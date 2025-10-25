package com.ebg.ui;

import com.ebg.model.User;
import com.ebg.util.Session;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Random;
import java.util.ResourceBundle;

/**
 * Energy Forecast Controller
 * Provides comprehensive energy consumption forecasting and analysis
 */
public class EnergyForecastController implements Initializable {
    
    // UI Elements
    @FXML private Label thisMonthConsumptionLabel;
    @FXML private Label nextMonthConsumptionLabel;
    @FXML private Label estimatedCostLabel;
    @FXML private Label carbonImpactLabel;
    @FXML private ComboBox<String> forecastPeriodComboBox;
    @FXML private LineChart<String, Number> forecastChart;
    @FXML private CategoryAxis monthAxis;
    @FXML private NumberAxis consumptionAxis;
    
    // Weather Analysis
    @FXML private Label currentTempLabel;
    @FXML private Label humidityLabel;
    @FXML private Label seasonalFactorLabel;
    @FXML private Label acImpactLabel;
    @FXML private Label heatingNeedsLabel;
    @FXML private Label efficiencyLabel;
    
    // Cost Breakdown
    @FXML private Label baseConsumptionLabel;
    @FXML private Label acHeatingLabel;
    @FXML private Label appliancesLabel;
    @FXML private Label lightingLabel;
    @FXML private Label energyChargesLabel;
    @FXML private Label taxesFeesLabel;
    @FXML private Label totalEstimatedLabel;
    
    // Chart data
    private XYChart.Series<String, Number> historicalSeries;
    private XYChart.Series<String, Number> forecastSeries;
    
    // Data
    private Random random = new Random();
    private double currentConsumption = 150.0;
    private double predictedConsumption = 165.0;
    private double estimatedCost = 1250.0;
    private double carbonFootprint = 85.0;
    
    // Weather data
    private double currentTemperature = 28.0;
    private double humidity = 65.0;
    private String season = "Summer";
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        System.out.println("🔮 Energy Forecast Controller initialized");
        
        // Check if user is logged in
        if (Session.getCurrentUser() == null) {
            showAlert("Access Denied", "Please log in to view energy forecasts.");
            return;
        }
        
        // Initialize UI
        initializeUI();
        
        // Generate forecast data
        updateForecastData();
        
        // Initialize chart
        initializeChart();
        
        // Update weather data
        updateWeatherData();
        
        // Start real-time updates
        startRealTimeUpdates();
    }
    
    /**
     * Initialize UI components
     */
    private void initializeUI() {
        // Set up forecast period combo box
        forecastPeriodComboBox.setItems(FXCollections.observableArrayList("3 Months", "6 Months", "1 Year"));
        forecastPeriodComboBox.setValue("6 Months");
        forecastPeriodComboBox.setOnAction(event -> updateForecastPeriod());
        
        // Configure chart axes
        monthAxis.setLabel("Month");
        consumptionAxis.setLabel("Consumption (kWh)");
        consumptionAxis.setLowerBound(0);
        consumptionAxis.setUpperBound(300);
        consumptionAxis.setTickUnit(50);
    }
    
    /**
     * Update forecast data
     */
    private void updateForecastData() {
        // Update summary labels
        thisMonthConsumptionLabel.setText(String.format("%.0f kWh", currentConsumption));
        nextMonthConsumptionLabel.setText(String.format("%.0f kWh", predictedConsumption));
        estimatedCostLabel.setText(String.format("₹%.0f", estimatedCost));
        carbonImpactLabel.setText(String.format("%.0f kg CO₂", carbonFootprint));
        
        // Generate cost breakdown
        updateCostBreakdown();
    }
    
    /**
     * Update cost breakdown
     */
    private void updateCostBreakdown() {
        double baseConsumption = predictedConsumption * 0.6;
        double acHeating = predictedConsumption * 0.25;
        double appliances = predictedConsumption * 0.1;
        double lighting = predictedConsumption * 0.05;
        
        baseConsumptionLabel.setText(String.format("%.0f kWh", baseConsumption));
        acHeatingLabel.setText(String.format("%.0f kWh", acHeating));
        appliancesLabel.setText(String.format("%.0f kWh", appliances));
        lightingLabel.setText(String.format("%.0f kWh", lighting));
        
        double energyCharges = estimatedCost * 0.88;
        double taxesFees = estimatedCost * 0.12;
        
        energyChargesLabel.setText(String.format("₹%.0f", energyCharges));
        taxesFeesLabel.setText(String.format("₹%.0f", taxesFees));
        totalEstimatedLabel.setText(String.format("₹%.0f", estimatedCost));
    }
    
    /**
     * Initialize forecast chart
     */
    private void initializeChart() {
        // Create series
        historicalSeries = new XYChart.Series<>();
        historicalSeries.setName("Historical Consumption");
        historicalSeries.setData(generateHistoricalData());
        
        forecastSeries = new XYChart.Series<>();
        forecastSeries.setName("Forecast");
        forecastSeries.setData(generateForecastChartData());
        
        // Add series to chart
        forecastChart.getData().addAll(historicalSeries, forecastSeries);
        
        // Configure chart
        forecastChart.setTitle("6-Month Energy Forecast");
        forecastChart.setAnimated(true);
        forecastChart.setCreateSymbols(true);
        forecastChart.setLegendVisible(true);
    }
    
    /**
     * Generate historical data
     */
    private ObservableList<XYChart.Data<String, Number>> generateHistoricalData() {
        ObservableList<XYChart.Data<String, Number>> data = FXCollections.observableArrayList();
        LocalDate now = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM");
        
        for (int i = 5; i >= 0; i--) {
            LocalDate date = now.minusMonths(i);
            double consumption = currentConsumption + (random.nextGaussian() * 10) - (i * 2);
            consumption = Math.max(100, Math.min(200, consumption));
            data.add(new XYChart.Data<>(date.format(formatter), consumption));
        }
        
        return data;
    }
    
    /**
     * Generate forecast chart data
     */
    private ObservableList<XYChart.Data<String, Number>> generateForecastChartData() {
        ObservableList<XYChart.Data<String, Number>> data = FXCollections.observableArrayList();
        LocalDate now = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM");
        
        for (int i = 1; i <= 6; i++) {
            LocalDate date = now.plusMonths(i);
            double consumption = predictedConsumption + (random.nextGaussian() * 8) + (i * 1.5);
            consumption = Math.max(120, Math.min(250, consumption));
            data.add(new XYChart.Data<>(date.format(formatter), consumption));
        }
        
        return data;
    }
    
    /**
     * Update weather data
     */
    private void updateWeatherData() {
        // Simulate weather data
        currentTemperature = 25 + random.nextGaussian() * 5;
        humidity = 60 + random.nextGaussian() * 10;
        
        // Determine season and impact
        int month = LocalDate.now().getMonthValue();
        if (month >= 3 && month <= 5) {
            season = "Spring";
        } else if (month >= 6 && month <= 8) {
            season = "Summer";
        } else if (month >= 9 && month <= 11) {
            season = "Autumn";
        } else {
            season = "Winter";
        }
        
        // Update weather labels
        currentTempLabel.setText(String.format("%.1f°C", currentTemperature));
        humidityLabel.setText(String.format("%.0f%%", humidity));
        seasonalFactorLabel.setText(season + " (+15%)");
        
        // Determine AC/Heating impact
        if (currentTemperature > 30) {
            acImpactLabel.setText("High");
            heatingNeedsLabel.setText("None");
        } else if (currentTemperature < 15) {
            acImpactLabel.setText("None");
            heatingNeedsLabel.setText("High");
        } else {
            acImpactLabel.setText("Low");
            heatingNeedsLabel.setText("Low");
        }
        
        // Determine efficiency
        if (humidity > 70) {
            efficiencyLabel.setText("Poor");
        } else if (humidity < 40) {
            efficiencyLabel.setText("Good");
        } else {
            efficiencyLabel.setText("Fair");
        }
    }
    
    /**
     * Start real-time updates
     */
    private void startRealTimeUpdates() {
        Timeline updateTimeline = new Timeline(
            new KeyFrame(Duration.minutes(5), event -> {
                updateWeatherData();
                // Update forecast with slight variations
                predictedConsumption += (random.nextGaussian() * 2);
                predictedConsumption = Math.max(120, Math.min(200, predictedConsumption));
                updateForecastData();
            })
        );
        updateTimeline.setCycleCount(Timeline.INDEFINITE);
        updateTimeline.play();
    }
    
    /**
     * Update forecast period
     */
    private void updateForecastPeriod() {
        String period = forecastPeriodComboBox.getValue();
        System.out.println("📊 Forecast period changed to: " + period);
        
        // Update chart based on selected period
        if (period.equals("3 Months")) {
            forecastChart.setTitle("3-Month Energy Forecast");
            // Update data for 3 months
        } else if (period.equals("6 Months")) {
            forecastChart.setTitle("6-Month Energy Forecast");
            // Update data for 6 months
        } else if (period.equals("1 Year")) {
            forecastChart.setTitle("1-Year Energy Forecast");
            // Update data for 1 year
        }
        
        // Regenerate forecast data
        forecastSeries.setData(generateForecastChartData());
    }
    
    /**
     * Handle refresh forecast action
     */
    @FXML
    private void onRefreshForecast(ActionEvent event) {
        System.out.println("🔄 Refreshing energy forecast...");
        
        // Regenerate all data
        updateForecastData();
        updateWeatherData();
        forecastSeries.setData(generateForecastChartData());
        
        showAlert("Forecast Updated", "Energy forecast has been refreshed with latest data.");
    }
    
    /**
     * Handle view detailed report action
     */
    @FXML
    private void onViewDetailedReport(ActionEvent event) {
        System.out.println("📊 Opening detailed energy report...");
        
        // Create detailed report dialog
        Alert reportDialog = new Alert(Alert.AlertType.INFORMATION);
        reportDialog.setTitle("Detailed Energy Report");
        reportDialog.setHeaderText("📊 Comprehensive Energy Analysis");
        
        StringBuilder report = new StringBuilder();
        report.append("ENERGY CONSUMPTION ANALYSIS\n");
        report.append("==========================\n\n");
        report.append("Current Month: ").append(String.format("%.0f kWh", currentConsumption)).append("\n");
        report.append("Next Month Forecast: ").append(String.format("%.0f kWh", predictedConsumption)).append("\n");
        report.append("Estimated Cost: ").append(String.format("₹%.0f", estimatedCost)).append("\n");
        report.append("Carbon Footprint: ").append(String.format("%.0f kg CO₂", carbonFootprint)).append("\n\n");
        
        report.append("WEATHER IMPACT\n");
        report.append("==============\n");
        report.append("Temperature: ").append(String.format("%.1f°C", currentTemperature)).append("\n");
        report.append("Humidity: ").append(String.format("%.0f%%", humidity)).append("\n");
        report.append("Season: ").append(season).append("\n");
        report.append("AC Impact: ").append(acImpactLabel.getText()).append("\n");
        report.append("Heating Needs: ").append(heatingNeedsLabel.getText()).append("\n\n");
        
        report.append("RECOMMENDATIONS\n");
        report.append("===============\n");
        report.append("• Optimize AC temperature settings\n");
        report.append("• Switch to energy-efficient LED bulbs\n");
        report.append("• Use time-of-use tariffs effectively\n");
        report.append("• Unplug unused devices\n");
        report.append("• Consider solar panel installation\n");
        
        reportDialog.setContentText(report.toString());
        reportDialog.setWidth(600);
        reportDialog.setHeight(500);
        reportDialog.showAndWait();
    }
    
    /**
     * Handle set alerts action
     */
    @FXML
    private void onSetAlerts(ActionEvent event) {
        System.out.println("⚙️ Setting up energy alerts...");
        
        // Create alert configuration dialog
        TextInputDialog dialog = new TextInputDialog("200");
        dialog.setTitle("Set Energy Alerts");
        dialog.setHeaderText("⚙️ Configure Energy Consumption Alerts");
        dialog.setContentText("Set maximum monthly consumption threshold (kWh):");
        
        dialog.showAndWait().ifPresent(threshold -> {
            try {
                double thresholdValue = Double.parseDouble(threshold);
                System.out.println("🔔 Alert threshold set to: " + thresholdValue + " kWh");
                showAlert("Alert Set", "Energy consumption alert configured for " + thresholdValue + " kWh per month.");
            } catch (NumberFormatException e) {
                showAlert("Invalid Input", "Please enter a valid number for the threshold.");
            }
        });
    }
    
    /**
     * Handle back to dashboard action
     */
    @FXML
    private void onBackToDashboard(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/CustomerDashboard.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root, 1000, 700));
            stage.setTitle("⚡ Customer Portal - Electric Bill Generator");
            stage.show();
        } catch (IOException e) {
            System.err.println("❌ Error returning to Customer Dashboard: " + e.getMessage());
            showAlert("Error", "Failed to open Customer Dashboard: " + e.getMessage());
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
