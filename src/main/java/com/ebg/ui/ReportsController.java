package com.ebg.ui;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.Node;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;

import java.net.URL;
import java.util.*;

public class ReportsController implements Initializable {
    
    @FXML private ComboBox<String> periodComboBox;
    @FXML private ComboBox<String> revenuePeriodComboBox;
    @FXML private TextField customerIdField;
    @FXML private LineChart<String, Number> consumptionChart;
    @FXML private BarChart<String, Number> revenueChart;
    @FXML private PieChart customerUsageChart;
    @FXML private TableView<ConsumptionData> consumptionTable;
    @FXML private TableView<CustomerAnalytics> customerAnalyticsTable;
    @FXML private Label totalRevenueLabel;
    @FXML private Label avgMonthlyLabel;
    @FXML private Label growthRateLabel;
    @FXML private Label statusLabel;
    
    // Table columns
    @FXML private TableColumn<ConsumptionData, String> customerIdColumn;
    @FXML private TableColumn<ConsumptionData, String> customerNameColumn;
    @FXML private TableColumn<ConsumptionData, Double> consumptionColumn;
    @FXML private TableColumn<ConsumptionData, Double> billAmountColumn;
    @FXML private TableColumn<ConsumptionData, String> monthColumn;
    
    @FXML private TableColumn<CustomerAnalytics, String> analyticsCustomerIdColumn;
    @FXML private TableColumn<CustomerAnalytics, String> analyticsCustomerNameColumn;
    @FXML private TableColumn<CustomerAnalytics, Double> totalUsageColumn;
    @FXML private TableColumn<CustomerAnalytics, Double> avgMonthlyUsageColumn;
    @FXML private TableColumn<CustomerAnalytics, String> peakUsageMonthColumn;
    @FXML private TableColumn<CustomerAnalytics, Integer> totalBillsColumn;
    
    // Services will be initialized when needed
    // private ReportService reportService;
    // private BillingService billingService;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        System.out.println("📊 Reports Controller initialized");
        
        // Initialize services (services will be used when needed)
        // reportService = new ReportService();
        // billingService = new BillingService();
        
        // Set default values
        periodComboBox.setValue("This Month");
        revenuePeriodComboBox.setValue("This Month");
        
        // Initialize table columns
        initializeTableColumns();
        
        // Load initial data
        loadConsumptionData();
        loadRevenueData();
        loadCustomerAnalytics();
        
        statusLabel.setText("Reports loaded successfully");
    }
    
    private void initializeTableColumns() {
        // Consumption table columns
        customerIdColumn.setCellValueFactory(new PropertyValueFactory<>("customerId"));
        customerNameColumn.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        consumptionColumn.setCellValueFactory(new PropertyValueFactory<>("consumption"));
        billAmountColumn.setCellValueFactory(new PropertyValueFactory<>("billAmount"));
        monthColumn.setCellValueFactory(new PropertyValueFactory<>("month"));
        
        // Customer analytics table columns
        analyticsCustomerIdColumn.setCellValueFactory(new PropertyValueFactory<>("customerId"));
        analyticsCustomerNameColumn.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        totalUsageColumn.setCellValueFactory(new PropertyValueFactory<>("totalUsage"));
        avgMonthlyUsageColumn.setCellValueFactory(new PropertyValueFactory<>("avgMonthlyUsage"));
        peakUsageMonthColumn.setCellValueFactory(new PropertyValueFactory<>("peakUsageMonth"));
        totalBillsColumn.setCellValueFactory(new PropertyValueFactory<>("totalBills"));
    }
    
    @FXML
    private void onGenerateConsumptionReport(ActionEvent event) {
        System.out.println("📈 Generating consumption report for: " + periodComboBox.getValue());
        loadConsumptionData();
        statusLabel.setText("Consumption report generated");
    }
    
    @FXML
    private void onGenerateRevenueReport(ActionEvent event) {
        System.out.println("💰 Generating revenue report for: " + revenuePeriodComboBox.getValue());
        loadRevenueData();
        statusLabel.setText("Revenue report generated");
    }
    
    @FXML
    private void onViewCustomerAnalytics(ActionEvent event) {
        String customerId = customerIdField.getText().trim();
        if (customerId.isEmpty()) {
            showAlert("Error", "Please enter a Customer ID");
            return;
        }
        System.out.println("👥 Viewing analytics for customer: " + customerId);
        loadCustomerAnalytics(customerId);
        statusLabel.setText("Customer analytics loaded for: " + customerId);
    }
    
    @FXML
    private void onViewAllCustomers(ActionEvent event) {
        System.out.println("👥 Viewing all customers analytics");
        loadCustomerAnalytics(null);
        statusLabel.setText("All customers analytics loaded");
    }
    
    @FXML
    private void onRefresh(ActionEvent event) {
        System.out.println("🔄 Refreshing all reports");
        loadConsumptionData();
        loadRevenueData();
        loadCustomerAnalytics();
        statusLabel.setText("All reports refreshed");
    }
    
    @FXML
    private void onExport(ActionEvent event) {
        System.out.println("📤 Exporting reports");
        showAlert("Export", "Reports export feature will be implemented soon!");
        statusLabel.setText("Export initiated");
    }
    
    @FXML
    private void onClose(ActionEvent event) {
        System.out.println("❌ Closing reports window");
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }
    
    private void loadConsumptionData() {
        try {
            // Sample data for demonstration
            ObservableList<ConsumptionData> consumptionData = FXCollections.observableArrayList();
            
            // Add sample consumption data
            consumptionData.add(new ConsumptionData("M001", "John Smith", 150.5, 125.50, "2024-01"));
            consumptionData.add(new ConsumptionData("M002", "Jane Doe", 200.3, 180.25, "2024-01"));
            consumptionData.add(new ConsumptionData("M003", "Bob Johnson", 175.8, 155.75, "2024-01"));
            consumptionData.add(new ConsumptionData("M001", "John Smith", 165.2, 140.30, "2024-02"));
            consumptionData.add(new ConsumptionData("M002", "Jane Doe", 185.7, 165.40, "2024-02"));
            consumptionData.add(new ConsumptionData("M003", "Bob Johnson", 190.1, 170.85, "2024-02"));
            
            consumptionTable.setItems(consumptionData);
            
            // Update chart
            updateConsumptionChart(consumptionData);
            
        } catch (Exception e) {
            System.err.println("❌ Error loading consumption data: " + e.getMessage());
            showAlert("Error", "Failed to load consumption data: " + e.getMessage());
        }
    }
    
    private void loadRevenueData() {
        try {
            // Sample revenue data
            double totalRevenue = 1250.50;
            double avgMonthly = 625.25;
            double growthRate = 12.5;
            
            totalRevenueLabel.setText("₹" + String.format("%.2f", totalRevenue));
            avgMonthlyLabel.setText("₹" + String.format("%.2f", avgMonthly));
            growthRateLabel.setText(String.format("%.1f%%", growthRate));
            
            // Update revenue chart
            updateRevenueChart();
            
        } catch (Exception e) {
            System.err.println("❌ Error loading revenue data: " + e.getMessage());
            showAlert("Error", "Failed to load revenue data: " + e.getMessage());
        }
    }
    
    private void loadCustomerAnalytics() {
        loadCustomerAnalytics(null);
    }
    
    private void loadCustomerAnalytics(String customerId) {
        try {
            ObservableList<CustomerAnalytics> analyticsData = FXCollections.observableArrayList();
            
            // Add sample analytics data
            analyticsData.add(new CustomerAnalytics("M001", "John Smith", 315.7, 157.85, "2024-02", 2));
            analyticsData.add(new CustomerAnalytics("M002", "Jane Doe", 386.0, 193.00, "2024-02", 2));
            analyticsData.add(new CustomerAnalytics("M003", "Bob Johnson", 365.9, 182.95, "2024-02", 2));
            analyticsData.add(new CustomerAnalytics("M004", "Alice Brown", 280.5, 140.25, "2024-02", 2));
            analyticsData.add(new CustomerAnalytics("M005", "Charlie Wilson", 420.3, 210.15, "2024-02", 2));
            
            customerAnalyticsTable.setItems(analyticsData);
            
            // Update pie chart
            updateCustomerUsageChart(analyticsData);
            
        } catch (Exception e) {
            System.err.println("❌ Error loading customer analytics: " + e.getMessage());
            showAlert("Error", "Failed to load customer analytics: " + e.getMessage());
        }
    }
    
    private void updateConsumptionChart(ObservableList<ConsumptionData> data) {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Consumption (kWh)");
        
        Map<String, Double> monthlyTotals = new HashMap<>();
        for (ConsumptionData item : data) {
            monthlyTotals.merge(item.getMonth(), item.getConsumption(), Double::sum);
        }
        
        for (Map.Entry<String, Double> entry : monthlyTotals.entrySet()) {
            series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }
        
        consumptionChart.getData().clear();
        consumptionChart.getData().add(series);
    }
    
    private void updateRevenueChart() {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Revenue (₹)");
        
        series.getData().add(new XYChart.Data<>("2024-01", 1250.50));
        series.getData().add(new XYChart.Data<>("2024-02", 1380.75));
        series.getData().add(new XYChart.Data<>("2024-03", 1450.25));
        
        revenueChart.getData().clear();
        revenueChart.getData().add(series);
    }
    
    private void updateCustomerUsageChart(ObservableList<CustomerAnalytics> data) {
        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
        
        for (CustomerAnalytics item : data) {
            pieData.add(new PieChart.Data(item.getCustomerName(), item.getTotalUsage()));
        }
        
        customerUsageChart.setData(pieData);
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    // Data classes for table display
    public static class ConsumptionData {
        private String customerId;
        private String customerName;
        private Double consumption;
        private Double billAmount;
        private String month;
        
        public ConsumptionData(String customerId, String customerName, Double consumption, Double billAmount, String month) {
            this.customerId = customerId;
            this.customerName = customerName;
            this.consumption = consumption;
            this.billAmount = billAmount;
            this.month = month;
        }
        
        // Getters
        public String getCustomerId() { return customerId; }
        public String getCustomerName() { return customerName; }
        public Double getConsumption() { return consumption; }
        public Double getBillAmount() { return billAmount; }
        public String getMonth() { return month; }
    }
    
    public static class CustomerAnalytics {
        private String customerId;
        private String customerName;
        private Double totalUsage;
        private Double avgMonthlyUsage;
        private String peakUsageMonth;
        private Integer totalBills;
        
        public CustomerAnalytics(String customerId, String customerName, Double totalUsage, 
                               Double avgMonthlyUsage, String peakUsageMonth, Integer totalBills) {
            this.customerId = customerId;
            this.customerName = customerName;
            this.totalUsage = totalUsage;
            this.avgMonthlyUsage = avgMonthlyUsage;
            this.peakUsageMonth = peakUsageMonth;
            this.totalBills = totalBills;
        }
        
        // Getters
        public String getCustomerId() { return customerId; }
        public String getCustomerName() { return customerName; }
        public Double getTotalUsage() { return totalUsage; }
        public Double getAvgMonthlyUsage() { return avgMonthlyUsage; }
        public String getPeakUsageMonth() { return peakUsageMonth; }
        public Integer getTotalBills() { return totalBills; }
    }
}
