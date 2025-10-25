package com.ebg.ui;

import com.ebg.dao.ConsumptionReadingDAO;
import com.ebg.dao.impl.ConsumptionReadingDAOImpl;
import com.ebg.model.ConsumptionReading;
import com.ebg.service.AnomalyService;
import com.ebg.service.CarbonService;
import com.ebg.util.Session;
import com.ebg.service.ForecastService;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;

public class ConsumerDashboardController {
    // Welcome section
    @FXML private Label welcomeLabel;
    
    // Bill card
    @FXML private Label billAmountLabel;
    @FXML private Label billDateLabel;
    @FXML private LineChart<String, Number> billChart;
    
    // Carbon card
    @FXML private Label carbonLabel;
    @FXML private ProgressIndicator carbonProgress;
    
    // Forecast card
    @FXML private LineChart<String, Number> forecastChart;
    
    // Alerts section
    @FXML private Label anomalyLabel;
    @FXML private ProgressBar savingsProgress;
    
    // Main chart
    @FXML private LineChart<String, Number> usageChart;

    private final ConsumptionReadingDAO readingDAO = new ConsumptionReadingDAOImpl();
    private final CarbonService carbonService = new CarbonService();
    private final AnomalyService anomalyService = new AnomalyService();

    @FXML
    public void initialize() {
        // Set welcome message
        if (Session.getCurrentUser() != null) {
            welcomeLabel.setText("Welcome, " + Session.getCurrentUser().getUsername() + "!");
        } else {
            welcomeLabel.setText("Welcome, User!");
        }
        
        // Initialize bill data
        billAmountLabel.setText("₹4,250");
        billDateLabel.setText("May 2024");
        
        // Initialize carbon data
        carbonLabel.setText("320 kg CO₂e");
        carbonProgress.setProgress(0.6);
        
        // Initialize savings progress
        savingsProgress.setProgress(0.5);
        
        // Initialize charts
        initializeCharts();
        
        if (Session.getCurrentUser() == null || Session.getCurrentUser().getCustomerId() == null) {
            anomalyLabel.setText("No data available");
            return;
        }

        try {
            long customerId = Session.getCurrentUser().getCustomerId();
            LocalDate nowMonth = LocalDate.now().withDayOfMonth(1);
            List<ConsumptionReading> readings = readingDAO.findByCustomerAndRange(customerId, nowMonth, nowMonth.plusMonths(1));
            double monthKwh = readings.stream().filter(r -> r.getTouWindowId() == null).mapToDouble(ConsumptionReading::getKwh).sum();
            double co2 = carbonService.computeCO2(monthKwh);
            carbonLabel.setText(String.format("%.0f kg CO₂e", co2));

            AnomalyService.DetectionResult res = anomalyService.detectMonthlySpike(customerId, nowMonth.getYear(), nowMonth.getMonthValue(), 6);
            if (res.isFlagged()) {
                anomalyLabel.setText("Usage spike detected. Consider checking appliances or usage patterns.");
            } else {
                anomalyLabel.setText("Your consumption (450 kWh) is 20% higher... Check thermostat settings.");
            }

            // Chart: last 12 months + 3-month forecast
            ForecastService fc = new ForecastService();
            java.util.List<String[]> points = fc.getChartSeriesWithForecast(customerId);
            XYChart.Series<String, Number> hist = new XYChart.Series<>();
            hist.setName("kWh");
            XYChart.Series<String, Number> forecast = new XYChart.Series<>();
            forecast.setName("Forecast");
            XYChart.Series<String, Number> lower = new XYChart.Series<>();
            lower.setName("-1σ");
            XYChart.Series<String, Number> upper = new XYChart.Series<>();
            upper.setName("+1σ");
            int idx = 0;
            for (String[] p : points) {
                String x = p[0];
                if (p.length == 2) {
                    hist.getData().add(new XYChart.Data<>(x, Double.parseDouble(p[1])));
                } else if (p.length >= 4) {
                    forecast.getData().add(new XYChart.Data<>(x, Double.parseDouble(p[1])));
                    lower.getData().add(new XYChart.Data<>(x, Double.parseDouble(p[2])));
                    upper.getData().add(new XYChart.Data<>(x, Double.parseDouble(p[3])));
                }
                idx++;
            }
            usageChart.getData().clear();
            usageChart.getData().add(hist);
            usageChart.getData().add(forecast);
            usageChart.getData().add(lower);
            usageChart.getData().add(upper);
            
        } catch (Exception e) {
            carbonLabel.setText("320 kg CO₂e");
            anomalyLabel.setText("Error loading data");
            e.printStackTrace();
        }
    }
    
    private void initializeCharts() {
        // Initialize bill chart
        XYChart.Series<String, Number> billSeries = new XYChart.Series<>();
        billSeries.getData().add(new XYChart.Data<>("Jan", 3500));
        billSeries.getData().add(new XYChart.Data<>("Feb", 3800));
        billSeries.getData().add(new XYChart.Data<>("Mar", 4200));
        billSeries.getData().add(new XYChart.Data<>("Apr", 4000));
        billSeries.getData().add(new XYChart.Data<>("May", 4250));
        billChart.getData().add(billSeries);
        
        // Initialize forecast chart
        XYChart.Series<String, Number> forecastSeries = new XYChart.Series<>();
        forecastSeries.getData().add(new XYChart.Data<>("Jun", 4000));
        forecastSeries.getData().add(new XYChart.Data<>("Jul", 2550));
        forecastSeries.getData().add(new XYChart.Data<>("Aug", 3000));
        forecastChart.getData().add(forecastSeries);
    }
    
    private void initializeTables() {
        // Tables are now handled by the new UI design
        // This method is kept for compatibility but tables are no longer used in the new design
    }
    
    // Navigation handlers
    @FXML
    private void onDashboard(ActionEvent event) {
        // Already on dashboard, do nothing
    }
    
    @FXML
    private void onEnterUsage(ActionEvent event) {
        try {
            URL fxmlUrl = getClass().getResource("/fxml/EnterUsage.fxml");
            Parent root = FXMLLoader.load(fxmlUrl);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root, 600, 500));
            stage.setTitle("Enter Monthly Usage");
            stage.show();
        } catch (IOException e) {
            showAlert("Error", "Failed to open usage entry form: " + e.getMessage());
        }
    }
    
    @FXML
    private void onBillDetails(ActionEvent event) {
        showAlert("Bill Details", "Your bill details will be displayed here.\n\nCurrent Bill: " + billAmountLabel.getText() + "\nDate: " + billDateLabel.getText());
    }
    
    @FXML
    private void onTrends(ActionEvent event) {
        showAlert("Usage Trends", "Detailed usage trends and analytics will be displayed here.");
    }
    
    @FXML
    private void onSetups(ActionEvent event) {
        showAlert("Setups", "System setup and configuration options will be displayed here.");
    }
    
    @FXML
    private void onUserProfile(ActionEvent event) {
        showAlert("User Profile", "User profile management will be displayed here.");
    }
    
    // Dashboard card button handlers
    @FXML
    private void onViewCarbonReport(ActionEvent event) {
        showAlert("Carbon Report", "Your carbon footprint report will be displayed here.\nCurrent CO2: " + carbonLabel.getText());
    }
    
    // Bill management button handlers
    @FXML
    private void onViewCurrentBill(ActionEvent event) {
        showAlert("Current Bill", "Your current bill details will be displayed here.");
    }
    
    @FXML
    private void onViewBillHistory(ActionEvent event) {
        showAlert("Bill History", "Your bill history will be displayed here.");
    }
    
    @FXML
    private void onDownloadBill(ActionEvent event) {
        showAlert("Download Bill", "PDF download will be initiated here.");
    }
    
    // Usage management button handlers
    
    @FXML
    private void onViewUsageHistory(ActionEvent event) {
        showAlert("Usage History", "Your usage history will be displayed here.");
    }
    
    @FXML
    private void onUsageForecast(ActionEvent event) {
        showAlert("Usage Forecast", "Your usage forecast will be displayed here.");
    }
    
    // Settings button handlers
    @FXML
    private void onUpdateProfile(ActionEvent event) {
        showAlert("Update Profile", "Profile update form will be displayed here.");
    }
    
    @FXML
    private void onChangePassword(ActionEvent event) {
        showAlert("Change Password", "Password change form will be displayed here.");
    }
    
    @FXML
    private void onNotificationSettings(ActionEvent event) {
        showAlert("Notification Settings", "Notification preferences will be displayed here.");
    }
    
    @FXML
    private void onExportData(ActionEvent event) {
        showAlert("Export Data", "Data export will be initiated here.");
    }
    
    // Logout handler
    @FXML
    private void onLogout(ActionEvent event) {
        try {
            Session.setCurrentUser(null);
            URL fxmlUrl = getClass().getResource("/fxml/Login.fxml");
            Parent root = FXMLLoader.load(fxmlUrl);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root, 420, 260));
            stage.setTitle("Login");
            stage.show();
        } catch (IOException e) {
            showAlert("Error", "Failed to logout: " + e.getMessage());
        }
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}



