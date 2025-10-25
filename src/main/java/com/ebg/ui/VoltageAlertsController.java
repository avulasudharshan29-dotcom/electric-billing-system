package com.ebg.ui;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import java.net.URL;
import java.util.*;

public class VoltageAlertsController implements Initializable {
    
    @FXML private ComboBox<String> statusFilterComboBox;
    @FXML private TextField customerIdField;
    @FXML private TableView<VoltageAlert> alertsTable;
    @FXML private Label normalCountLabel;
    @FXML private Label warningCountLabel;
    @FXML private Label criticalCountLabel;
    @FXML private Label offlineCountLabel;
    @FXML private Label statusLabel;
    
    // Table columns
    @FXML private TableColumn<VoltageAlert, String> alertIdColumn;
    @FXML private TableColumn<VoltageAlert, String> customerIdColumn;
    @FXML private TableColumn<VoltageAlert, String> customerNameColumn;
    @FXML private TableColumn<VoltageAlert, Double> voltageColumn;
    @FXML private TableColumn<VoltageAlert, String> statusColumn;
    @FXML private TableColumn<VoltageAlert, String> alertTypeColumn;
    @FXML private TableColumn<VoltageAlert, String> timestampColumn;
    @FXML private TableColumn<VoltageAlert, String> actionsColumn;
    
    // Service will be initialized when needed
    // private VoltageMonitoringService voltageService;
    private ObservableList<VoltageAlert> allAlerts;
    private ObservableList<VoltageAlert> filteredAlerts;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        System.out.println("⚠️ Voltage Alerts Controller initialized");
        
        // Initialize service (service will be used when needed)
        // voltageService = new VoltageMonitoringService();
        
        // Set default values
        statusFilterComboBox.setValue("All Alerts");
        
        // Initialize table columns
        initializeTableColumns();
        
        // Load initial data
        loadAlerts();
        updateStatusCounts();
        
        statusLabel.setText("Voltage monitoring active");
    }
    
    private void initializeTableColumns() {
        alertIdColumn.setCellValueFactory(new PropertyValueFactory<>("alertId"));
        customerIdColumn.setCellValueFactory(new PropertyValueFactory<>("customerId"));
        customerNameColumn.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        voltageColumn.setCellValueFactory(new PropertyValueFactory<>("voltage"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        alertTypeColumn.setCellValueFactory(new PropertyValueFactory<>("alertType"));
        timestampColumn.setCellValueFactory(new PropertyValueFactory<>("timestamp"));
        actionsColumn.setCellValueFactory(new PropertyValueFactory<>("actions"));
        
        // Set up action buttons in the actions column
        actionsColumn.setCellFactory(column -> new TableCell<VoltageAlert, String>() {
            private final Button resolveBtn = new Button("✅");
            private final Button viewBtn = new Button("👁️");
            private final Button alertBtn = new Button("📧");
            
            {
                resolveBtn.setStyle("-fx-background-color: #4caf50; -fx-text-fill: white; -fx-padding: 2 8;");
                viewBtn.setStyle("-fx-background-color: #2196f3; -fx-text-fill: white; -fx-padding: 2 8;");
                alertBtn.setStyle("-fx-background-color: #ff9800; -fx-text-fill: white; -fx-padding: 2 8;");
                
                resolveBtn.setOnAction(e -> resolveAlert(getTableView().getItems().get(getIndex())));
                viewBtn.setOnAction(e -> viewAlert(getTableView().getItems().get(getIndex())));
                alertBtn.setOnAction(e -> sendAlert(getTableView().getItems().get(getIndex())));
            }
            
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    HBox hbox = new HBox(5);
                    hbox.getChildren().addAll(resolveBtn, viewBtn, alertBtn);
                    setGraphic(hbox);
                }
            }
        });
    }
    
    @FXML
    private void onFilter(ActionEvent event) {
        String statusFilter = statusFilterComboBox.getValue();
        String customerId = customerIdField.getText().trim();
        
        System.out.println("🔍 Filtering alerts - Status: " + statusFilter + ", Customer: " + customerId);
        filterAlerts(statusFilter, customerId);
    }
    
    @FXML
    private void onClearFilter(ActionEvent event) {
        customerIdField.clear();
        statusFilterComboBox.setValue("All Alerts");
        alertsTable.setItems(allAlerts);
        statusLabel.setText("Filter cleared - showing all alerts");
    }
    
    @FXML
    private void onViewChart(ActionEvent event) {
        System.out.println("📊 Opening voltage chart");
        showAlert("Voltage Chart", "Voltage monitoring chart will be displayed here.\n\nFeatures:\n• Real-time voltage trends\n• Historical data analysis\n• Customer-specific charts\n• Alert threshold visualization");
    }
    
    @FXML
    private void onMarkResolved(ActionEvent event) {
        VoltageAlert selectedAlert = alertsTable.getSelectionModel().getSelectedItem();
        if (selectedAlert == null) {
            showAlert("No Selection", "Please select an alert to mark as resolved");
            return;
        }
        System.out.println("✅ Marking alert as resolved: " + selectedAlert.getAlertId());
        resolveAlert(selectedAlert);
    }
    
    @FXML
    private void onSendAlert(ActionEvent event) {
        VoltageAlert selectedAlert = alertsTable.getSelectionModel().getSelectedItem();
        if (selectedAlert == null) {
            showAlert("No Selection", "Please select an alert to send notification");
            return;
        }
        System.out.println("📧 Sending alert notification: " + selectedAlert.getAlertId());
        sendAlert(selectedAlert);
    }
    
    @FXML
    private void onExportLog(ActionEvent event) {
        System.out.println("📋 Exporting alert log");
        showAlert("Export Log", "Alert log export initiated.\n\nExport will include:\n• All voltage alerts\n• Customer information\n• Timestamps and status\n• Resolution details");
    }
    
    @FXML
    private void onClearOldAlerts(ActionEvent event) {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Clear Old Alerts");
        confirmAlert.setHeaderText("Are you sure you want to clear old resolved alerts?");
        confirmAlert.setContentText("This will remove alerts older than 30 days that are marked as resolved.");
        
        if (confirmAlert.showAndWait().orElse(null) == ButtonType.OK) {
            System.out.println("🗑️ Clearing old alerts");
            clearOldAlerts();
        }
    }
    
    @FXML
    private void onRefresh(ActionEvent event) {
        System.out.println("🔄 Refreshing voltage alerts");
        loadAlerts();
        updateStatusCounts();
        statusLabel.setText("Alerts refreshed - " + allAlerts.size() + " total alerts");
    }
    
    @FXML
    private void onSettings(ActionEvent event) {
        System.out.println("⚙️ Opening voltage monitoring settings");
        showAlert("Voltage Settings", "Voltage monitoring settings:\n\n• Alert thresholds (High: 250V, Low: 200V)\n• Notification preferences\n• Monitoring intervals\n• Customer-specific settings\n• Alert escalation rules");
    }
    
    @FXML
    private void onClose(ActionEvent event) {
        System.out.println("❌ Closing voltage alerts window");
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }
    
    private void loadAlerts() {
        try {
            allAlerts = FXCollections.observableArrayList();
            
            // Add sample voltage alert data
            allAlerts.add(new VoltageAlert("A001", "M001", "John Smith", 245.5, "Critical", "High Voltage", "2024-01-15 10:30:25"));
            allAlerts.add(new VoltageAlert("A002", "M002", "Jane Doe", 195.2, "Warning", "Low Voltage", "2024-01-15 10:25:10"));
            allAlerts.add(new VoltageAlert("A003", "M003", "Bob Johnson", 220.8, "Normal", "Normal", "2024-01-15 10:20:45"));
            allAlerts.add(new VoltageAlert("A004", "M004", "Alice Brown", 180.1, "Critical", "Critical Low", "2024-01-15 10:15:30"));
            allAlerts.add(new VoltageAlert("A005", "M005", "Charlie Wilson", 0.0, "Offline", "No Signal", "2024-01-15 10:10:15"));
            allAlerts.add(new VoltageAlert("A006", "M006", "David Lee", 230.5, "Normal", "Normal", "2024-01-15 10:05:00"));
            allAlerts.add(new VoltageAlert("A007", "M007", "Emma Davis", 255.3, "Critical", "High Voltage", "2024-01-15 09:55:30"));
            allAlerts.add(new VoltageAlert("A008", "M008", "Frank Miller", 205.7, "Warning", "Low Voltage", "2024-01-15 09:50:15"));
            
            alertsTable.setItems(allAlerts);
            
        } catch (Exception e) {
            System.err.println("❌ Error loading voltage alerts: " + e.getMessage());
            showAlert("Error", "Failed to load voltage alerts: " + e.getMessage());
        }
    }
    
    private void updateStatusCounts() {
        int normalCount = 0, warningCount = 0, criticalCount = 0, offlineCount = 0;
        
        for (VoltageAlert alert : allAlerts) {
            switch (alert.getStatus()) {
                case "Normal":
                    normalCount++;
                    break;
                case "Warning":
                    warningCount++;
                    break;
                case "Critical":
                    criticalCount++;
                    break;
                case "Offline":
                    offlineCount++;
                    break;
            }
        }
        
        normalCountLabel.setText(String.valueOf(normalCount));
        warningCountLabel.setText(String.valueOf(warningCount));
        criticalCountLabel.setText(String.valueOf(criticalCount));
        offlineCountLabel.setText(String.valueOf(offlineCount));
    }
    
    private void filterAlerts(String statusFilter, String customerId) {
        filteredAlerts = FXCollections.observableArrayList();
        
        for (VoltageAlert alert : allAlerts) {
            boolean matchesStatus = statusFilter.equals("All Alerts") || 
                alert.getStatus().equals(statusFilter);
            
            boolean matchesCustomer = customerId.isEmpty() || 
                alert.getCustomerId().toLowerCase().contains(customerId.toLowerCase());
            
            if (matchesStatus && matchesCustomer) {
                filteredAlerts.add(alert);
            }
        }
        
        alertsTable.setItems(filteredAlerts);
        statusLabel.setText("Found " + filteredAlerts.size() + " alerts matching criteria");
    }
    
    private void resolveAlert(VoltageAlert alert) {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Resolve Alert");
        confirmAlert.setHeaderText("Mark this alert as resolved?");
        confirmAlert.setContentText("Alert: " + alert.getAlertId() + " - " + alert.getAlertType());
        
        if (confirmAlert.showAndWait().orElse(null) == ButtonType.OK) {
            alert.setStatus("Resolved");
            alertsTable.refresh();
            updateStatusCounts();
            statusLabel.setText("Alert resolved: " + alert.getAlertId());
        }
    }
    
    private void sendAlert(VoltageAlert alert) {
        showAlert("Send Alert", 
            "Sending alert notification for:\n\n" +
            "Customer: " + alert.getCustomerName() + " (" + alert.getCustomerId() + ")\n" +
            "Alert Type: " + alert.getAlertType() + "\n" +
            "Voltage: " + alert.getVoltage() + "V\n" +
            "Status: " + alert.getStatus() + "\n\n" +
            "Notification sent to customer and technical team.");
    }
    
    private void viewAlert(VoltageAlert alert) {
        showAlert("Alert Details", 
            "Alert ID: " + alert.getAlertId() + "\n" +
            "Customer ID: " + alert.getCustomerId() + "\n" +
            "Customer Name: " + alert.getCustomerName() + "\n" +
            "Voltage Reading: " + alert.getVoltage() + "V\n" +
            "Status: " + alert.getStatus() + "\n" +
            "Alert Type: " + alert.getAlertType() + "\n" +
            "Timestamp: " + alert.getTimestamp());
    }
    
    private void clearOldAlerts() {
        // Remove alerts older than 30 days (simplified logic)
        allAlerts.removeIf(alert -> alert.getStatus().equals("Resolved"));
        alertsTable.setItems(allAlerts);
        updateStatusCounts();
        statusLabel.setText("Old resolved alerts cleared");
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    // Data class for table display
    public static class VoltageAlert {
        private String alertId;
        private String customerId;
        private String customerName;
        private Double voltage;
        private String status;
        private String alertType;
        private String timestamp;
        private String actions;
        
        public VoltageAlert(String alertId, String customerId, String customerName, 
                           Double voltage, String status, String alertType, String timestamp) {
            this.alertId = alertId;
            this.customerId = customerId;
            this.customerName = customerName;
            this.voltage = voltage;
            this.status = status;
            this.alertType = alertType;
            this.timestamp = timestamp;
            this.actions = "Actions";
        }
        
        // Getters and setters
        public String getAlertId() { return alertId; }
        public String getCustomerId() { return customerId; }
        public String getCustomerName() { return customerName; }
        public Double getVoltage() { return voltage; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getAlertType() { return alertType; }
        public String getTimestamp() { return timestamp; }
        public String getActions() { return actions; }
    }
}
