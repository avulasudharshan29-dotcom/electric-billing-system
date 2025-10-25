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
 * Carbon Footprint Controller
 * Provides comprehensive environmental impact analysis and sustainability tracking
 */
public class CarbonFootprintController implements Initializable {
    
    // UI Elements
    @FXML private Label totalEmissionsLabel;
    @FXML private Label treesEquivalentLabel;
    @FXML private Label renewableEnergyLabel;
    @FXML private Label greenScoreLabel;
    @FXML private ComboBox<String> timeframeComboBox;
    @FXML private LineChart<String, Number> carbonChart;
    @FXML private CategoryAxis monthAxis;
    @FXML private NumberAxis emissionsAxis;
    
    // Energy Source Breakdown
    @FXML private Label solarLabel;
    @FXML private ProgressBar solarProgress;
    @FXML private Label windLabel;
    @FXML private ProgressBar windProgress;
    @FXML private Label gridCleanLabel;
    @FXML private ProgressBar gridCleanProgress;
    @FXML private Label fossilLabel;
    @FXML private ProgressBar fossilProgress;
    
    // Usage Categories
    @FXML private Label homeLabel;
    @FXML private ProgressBar homeProgress;
    @FXML private Label transportLabel;
    @FXML private ProgressBar transportProgress;
    @FXML private Label consumptionLabel;
    @FXML private ProgressBar consumptionProgress;
    
    // Goals Progress
    @FXML private Label reduceGoalLabel;
    @FXML private ProgressBar reduceGoalProgress;
    @FXML private Label renewableGoalLabel;
    @FXML private ProgressBar renewableGoalProgress;
    @FXML private Label netZeroGoalLabel;
    @FXML private ProgressBar netZeroGoalProgress;
    
    // Calculator
    @FXML private TextField usageInput;
    @FXML private ComboBox<String> energySourceCombo;
    @FXML private Label calculatedEmissionsLabel;
    @FXML private Label calculatedTreesLabel;
    @FXML private Label calculatedScoreLabel;
    
    // Chart data
    private XYChart.Series<String, Number> emissionsSeries;
    
    // Data
    private Random random = new Random();
    private double totalEmissions = 180.0; // kg CO₂
    private double treesEquivalent = 0.8;
    private double renewableEnergyPercentage = 60.0;
    private double greenScore = 7.5;
    
    // Energy source percentages
    private double solarPercentage = 40.0;
    private double windPercentage = 20.0;
    private double gridCleanPercentage = 25.0;
    private double fossilPercentage = 15.0;
    
    // Usage category percentages
    private double homePercentage = 65.0;
    private double transportPercentage = 20.0;
    private double consumptionPercentage = 15.0;
    
    // Goals progress
    private double reduceGoalProgressValue = 15.0; // 15% of 20% goal
    private double renewableGoalProgressValue = 60.0; // 60% of 80% goal
    private double netZeroGoalProgressValue = 25.0; // 25% of 100% goal
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        System.out.println("🌱 Carbon Footprint Controller initialized");
        
        // Check if user is logged in
        if (Session.getCurrentUser() == null) {
            showAlert("Access Denied", "Please log in to view carbon footprint analysis.");
            return;
        }
        
        // Initialize UI
        initializeUI();
        
        // Generate carbon footprint data
        generateCarbonFootprintData();
        
        // Initialize chart
        initializeChart();
        
        // Update progress bars
        updateProgressBars();
        
        // Start real-time updates
        startRealTimeUpdates();
    }
    
    /**
     * Initialize UI components
     */
    private void initializeUI() {
        // Set up timeframe combo box
        timeframeComboBox.setItems(FXCollections.observableArrayList("6 Months", "12 Months", "2 Years"));
        timeframeComboBox.setValue("12 Months");
        timeframeComboBox.setOnAction(event -> updateTimeframe());
        
        // Set up energy source combo box
        energySourceCombo.setItems(FXCollections.observableArrayList("Mixed Grid", "100% Renewable", "Solar + Grid", "Wind + Grid"));
        energySourceCombo.setValue("Mixed Grid");
        
        // Configure chart axes
        monthAxis.setLabel("Month");
        emissionsAxis.setLabel("CO₂ Emissions (kg)");
        emissionsAxis.setLowerBound(0);
        emissionsAxis.setUpperBound(300);
        emissionsAxis.setTickUnit(50);
    }
    
    /**
     * Generate carbon footprint data
     */
    private void generateCarbonFootprintData() {
        // Update summary labels
        totalEmissionsLabel.setText(String.format("%.0f kg", totalEmissions));
        treesEquivalentLabel.setText(String.format("%.1f trees", treesEquivalent));
        renewableEnergyLabel.setText(String.format("%.0f%%", renewableEnergyPercentage));
        greenScoreLabel.setText(String.format("%.1f/10", greenScore));
        
        // Update energy source labels
        solarLabel.setText(String.format("%.0f%%", solarPercentage));
        windLabel.setText(String.format("%.0f%%", windPercentage));
        gridCleanLabel.setText(String.format("%.0f%%", gridCleanPercentage));
        fossilLabel.setText(String.format("%.0f%%", fossilPercentage));
        
        // Update usage category labels
        homeLabel.setText(String.format("%.0f%%", homePercentage));
        transportLabel.setText(String.format("%.0f%%", transportPercentage));
        consumptionLabel.setText(String.format("%.0f%%", consumptionPercentage));
        
        // Update goals progress
        reduceGoalLabel.setText(String.format("Progress: %.0f/20%%", reduceGoalProgressValue));
        renewableGoalLabel.setText(String.format("Progress: %.0f/80%%", renewableGoalProgressValue));
        netZeroGoalLabel.setText(String.format("Progress: %.0f/100%%", netZeroGoalProgressValue));
    }
    
    /**
     * Initialize carbon footprint chart
     */
    private void initializeChart() {
        // Create series
        emissionsSeries = new XYChart.Series<>();
        emissionsSeries.setName("CO₂ Emissions");
        emissionsSeries.setData(generateEmissionsData());
        
        // Add series to chart
        carbonChart.getData().add(emissionsSeries);
        
        // Configure chart
        carbonChart.setTitle("12-Month Carbon Footprint Trend");
        carbonChart.setAnimated(true);
        carbonChart.setCreateSymbols(true);
        carbonChart.setLegendVisible(true);
    }
    
    /**
     * Generate emissions data for chart
     */
    private ObservableList<XYChart.Data<String, Number>> generateEmissionsData() {
        ObservableList<XYChart.Data<String, Number>> data = FXCollections.observableArrayList();
        LocalDate now = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM");
        
        for (int i = 11; i >= 0; i--) {
            LocalDate date = now.minusMonths(i);
            double emissions = totalEmissions + (random.nextGaussian() * 20) - (i * 2);
            emissions = Math.max(100, Math.min(250, emissions));
            data.add(new XYChart.Data<>(date.format(formatter), emissions));
        }
        
        return data;
    }
    
    /**
     * Update progress bars
     */
    private void updateProgressBars() {
        // Energy source progress bars
        solarProgress.setProgress(solarPercentage / 100.0);
        windProgress.setProgress(windPercentage / 100.0);
        gridCleanProgress.setProgress(gridCleanPercentage / 100.0);
        fossilProgress.setProgress(fossilPercentage / 100.0);
        
        // Usage category progress bars
        homeProgress.setProgress(homePercentage / 100.0);
        transportProgress.setProgress(transportPercentage / 100.0);
        consumptionProgress.setProgress(consumptionPercentage / 100.0);
        
        // Goals progress bars
        reduceGoalProgress.setProgress(reduceGoalProgressValue / 20.0);
        renewableGoalProgress.setProgress(renewableGoalProgressValue / 80.0);
        netZeroGoalProgress.setProgress(netZeroGoalProgressValue / 100.0);
    }
    
    /**
     * Start real-time updates
     */
    private void startRealTimeUpdates() {
        Timeline updateTimeline = new Timeline(
            new KeyFrame(Duration.minutes(10), event -> {
                // Update data with slight variations
                totalEmissions += (random.nextGaussian() * 5);
                totalEmissions = Math.max(150, Math.min(220, totalEmissions));
                
                // Update trees equivalent (1 tree absorbs ~22 kg CO₂ per year)
                treesEquivalent = totalEmissions / 22.0;
                
                // Update renewable energy percentage
                renewableEnergyPercentage += (random.nextGaussian() * 2);
                renewableEnergyPercentage = Math.max(50, Math.min(80, renewableEnergyPercentage));
                
                // Update green score
                greenScore = (renewableEnergyPercentage / 10.0) + (random.nextGaussian() * 0.5);
                greenScore = Math.max(5.0, Math.min(10.0, greenScore));
                
                // Regenerate data
                generateCarbonFootprintData();
                emissionsSeries.setData(generateEmissionsData());
                updateProgressBars();
            })
        );
        updateTimeline.setCycleCount(Timeline.INDEFINITE);
        updateTimeline.play();
    }
    
    /**
     * Update timeframe
     */
    private void updateTimeframe() {
        String timeframe = timeframeComboBox.getValue();
        System.out.println("📊 Timeframe changed to: " + timeframe);
        
        // Update chart based on selected timeframe
        if (timeframe.equals("6 Months")) {
            carbonChart.setTitle("6-Month Carbon Footprint Trend");
            // Update data for 6 months
        } else if (timeframe.equals("12 Months")) {
            carbonChart.setTitle("12-Month Carbon Footprint Trend");
            // Update data for 12 months
        } else if (timeframe.equals("2 Years")) {
            carbonChart.setTitle("2-Year Carbon Footprint Trend");
            // Update data for 2 years
        }
        
        // Regenerate emissions data
        emissionsSeries.setData(generateEmissionsData());
    }
    
    /**
     * Handle calculate impact action
     */
    @FXML
    private void onCalculateImpact(ActionEvent event) {
        try {
            double usage = Double.parseDouble(usageInput.getText());
            String energySource = energySourceCombo.getValue();
            
            // Calculate CO₂ emissions based on energy source
            double co2Factor = getCO2Factor(energySource);
            double emissions = usage * co2Factor;
            
            // Calculate trees equivalent (1 tree absorbs ~22 kg CO₂ per year)
            double trees = emissions / 22.0;
            
            // Calculate environmental score
            double score = calculateEnvironmentalScore(emissions, energySource);
            
            // Update calculator results
            calculatedEmissionsLabel.setText(String.format("%.1f kg", emissions));
            calculatedTreesLabel.setText(String.format("%.1f trees", trees));
            calculatedScoreLabel.setText(String.format("%.1f/10", score));
            
            System.out.println("🧮 Calculated impact - Usage: " + usage + " kWh, Emissions: " + emissions + " kg CO₂");
            
        } catch (NumberFormatException e) {
            showAlert("Invalid Input", "Please enter a valid number for monthly usage.");
        }
    }
    
    /**
     * Get CO₂ factor based on energy source
     */
    private double getCO2Factor(String energySource) {
        switch (energySource) {
            case "100% Renewable":
                return 0.05; // Very low emissions
            case "Solar + Grid":
                return 0.3; // Low emissions
            case "Wind + Grid":
                return 0.4; // Low emissions
            case "Mixed Grid":
            default:
                return 0.6; // Average emissions
        }
    }
    
    /**
     * Calculate environmental score
     */
    private double calculateEnvironmentalScore(double emissions, String energySource) {
        double baseScore = 10.0 - (emissions / 20.0); // Lower emissions = higher score
        
        // Bonus for renewable energy
        if (energySource.equals("100% Renewable")) {
            baseScore += 2.0;
        } else if (energySource.contains("Solar") || energySource.contains("Wind")) {
            baseScore += 1.0;
        }
        
        return Math.max(0.0, Math.min(10.0, baseScore));
    }
    
    /**
     * Handle refresh data action
     */
    @FXML
    private void onRefreshData(ActionEvent event) {
        System.out.println("🔄 Refreshing carbon footprint data...");
        
        // Regenerate all data
        generateCarbonFootprintData();
        emissionsSeries.setData(generateEmissionsData());
        updateProgressBars();
        
        showAlert("Data Updated", "Carbon footprint data has been refreshed with latest information.");
    }
    
    /**
     * Handle view detailed report action
     */
    @FXML
    private void onViewDetailedReport(ActionEvent event) {
        System.out.println("📊 Opening detailed carbon footprint report...");
        
        // Create detailed report dialog
        Alert reportDialog = new Alert(Alert.AlertType.INFORMATION);
        reportDialog.setTitle("Detailed Carbon Footprint Report");
        reportDialog.setHeaderText("🌱 Comprehensive Environmental Impact Analysis");
        
        StringBuilder report = new StringBuilder();
        report.append("CARBON FOOTPRINT ANALYSIS\n");
        report.append("========================\n\n");
        report.append("Total CO₂ Emissions: ").append(String.format("%.0f kg", totalEmissions)).append("\n");
        report.append("Trees Equivalent: ").append(String.format("%.1f trees", treesEquivalent)).append("\n");
        report.append("Renewable Energy: ").append(String.format("%.0f%%", renewableEnergyPercentage)).append("\n");
        report.append("Green Score: ").append(String.format("%.1f/10", greenScore)).append("\n\n");
        
        report.append("ENERGY SOURCE BREAKDOWN\n");
        report.append("======================\n");
        report.append("Solar: ").append(String.format("%.0f%%", solarPercentage)).append("\n");
        report.append("Wind: ").append(String.format("%.0f%%", windPercentage)).append("\n");
        report.append("Grid (Clean): ").append(String.format("%.0f%%", gridCleanPercentage)).append("\n");
        report.append("Fossil Fuels: ").append(String.format("%.0f%%", fossilPercentage)).append("\n\n");
        
        report.append("USAGE CATEGORIES\n");
        report.append("================\n");
        report.append("Home: ").append(String.format("%.0f%%", homePercentage)).append("\n");
        report.append("Transport: ").append(String.format("%.0f%%", transportPercentage)).append("\n");
        report.append("Consumption: ").append(String.format("%.0f%%", consumptionPercentage)).append("\n\n");
        
        report.append("SUSTAINABILITY GOALS\n");
        report.append("===================\n");
        report.append("Reduce CO₂ by 20%: ").append(String.format("%.0f%%", reduceGoalProgressValue)).append(" complete\n");
        report.append("Renewable Energy 80%: ").append(String.format("%.0f%%", renewableGoalProgressValue)).append(" complete\n");
        report.append("Net Zero by 2030: ").append(String.format("%.0f%%", netZeroGoalProgressValue)).append(" complete\n\n");
        
        report.append("RECOMMENDATIONS\n");
        report.append("===============\n");
        report.append("• Switch to renewable energy sources\n");
        report.append("• Optimize energy consumption patterns\n");
        report.append("• Consider carbon offset programs\n");
        report.append("• Invest in energy-efficient appliances\n");
        report.append("• Plant trees to offset emissions\n");
        
        reportDialog.setContentText(report.toString());
        reportDialog.setWidth(600);
        reportDialog.setHeight(500);
        reportDialog.showAndWait();
    }
    
    /**
     * Handle set goals action
     */
    @FXML
    private void onSetGoals(ActionEvent event) {
        System.out.println("🎯 Setting up sustainability goals...");
        
        // Create goals configuration dialog
        TextInputDialog dialog = new TextInputDialog("20");
        dialog.setTitle("Set Sustainability Goals");
        dialog.setHeaderText("🎯 Configure Your Environmental Goals");
        dialog.setContentText("Set CO₂ reduction target (%):");
        
        dialog.showAndWait().ifPresent(target -> {
            try {
                double targetValue = Double.parseDouble(target);
                System.out.println("🎯 CO₂ reduction target set to: " + targetValue + "%");
                showAlert("Goal Set", "CO₂ reduction goal configured for " + targetValue + "% reduction.");
            } catch (NumberFormatException e) {
                showAlert("Invalid Input", "Please enter a valid number for the reduction target.");
            }
        });
    }
    
    /**
     * Handle share progress action
     */
    @FXML
    private void onShareProgress(ActionEvent event) {
        System.out.println("📱 Sharing carbon footprint progress...");
        
        String shareMessage = String.format(
            "🌱 My Carbon Footprint Progress:\n" +
            "CO₂ Emissions: %.0f kg\n" +
            "Renewable Energy: %.0f%%\n" +
            "Green Score: %.1f/10\n" +
            "Trees Equivalent: %.1f trees\n\n" +
            "Let's work together for a sustainable future! 🌍",
            totalEmissions, renewableEnergyPercentage, greenScore, treesEquivalent
        );
        
        // Copy to clipboard
        javafx.scene.input.Clipboard clipboard = javafx.scene.input.Clipboard.getSystemClipboard();
        javafx.scene.input.ClipboardContent content = new javafx.scene.input.ClipboardContent();
        content.putString(shareMessage);
        clipboard.setContent(content);
        
        showAlert("Progress Shared", "Your carbon footprint progress has been copied to clipboard!");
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
