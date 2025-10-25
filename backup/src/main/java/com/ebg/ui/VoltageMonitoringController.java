package com.ebg.ui;

import com.ebg.model.VoltageReading;
import com.ebg.service.VoltageMonitor;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.paint.Color;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.layout.VBox;
import javafx.scene.control.Label;

import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Controller for the Voltage Monitoring UI.
 * Manages the table view and line chart for voltage monitoring.
 */
public class VoltageMonitoringController implements Initializable {
    
    @FXML private TableView<VoltageReading> voltageTable;
    @FXML private TableColumn<VoltageReading, String> meterIdColumn;
    @FXML private TableColumn<VoltageReading, String> houseNameColumn;
    @FXML private TableColumn<VoltageReading, Double> voltageValueColumn;
    @FXML private TableColumn<VoltageReading, String> statusColumn;
    @FXML private TableColumn<VoltageReading, String> timestampColumn;
    
    @FXML private LineChart<String, Number> voltageChart;
    @FXML private VBox chartContainer;
    @FXML private Label statusLabel;
    @FXML private Button refreshButton;
    @FXML private Button startMonitoringButton;
    @FXML private Button stopMonitoringButton;
    @FXML private ComboBox<String> meterFilterComboBox;
    @FXML private ComboBox<VoltageReading.VoltageStatus> statusFilterComboBox;
    
    private final VoltageMonitor voltageMonitor;
    private final ObservableList<VoltageReading> voltageData;
    private final ScheduledExecutorService uiUpdateScheduler;
    private final Map<String, XYChart.Series<String, Number>> chartSeries;
    
    public VoltageMonitoringController() {
        this.voltageMonitor = new VoltageMonitor();
        this.voltageData = FXCollections.observableArrayList();
        this.uiUpdateScheduler = Executors.newScheduledThreadPool(1);
        this.chartSeries = new HashMap<>();
    }
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        System.out.println("🔌 Initializing Voltage Monitoring Controller...");
        
        setupTableColumns();
        setupChart();
        setupFilters();
        setupButtons();
        
        // Load initial data
        refreshData();
        
        // Start UI update scheduler
        startUIUpdates();
        
        System.out.println("✅ Voltage Monitoring Controller initialized successfully");
    }
    
    /**
     * Sets up the table columns with proper cell value factories.
     */
    private void setupTableColumns() {
        meterIdColumn.setCellValueFactory(new PropertyValueFactory<>("meterId"));
        houseNameColumn.setCellValueFactory(new PropertyValueFactory<>("houseName"));
        voltageValueColumn.setCellValueFactory(new PropertyValueFactory<>("voltageValue"));
        timestampColumn.setCellValueFactory(new PropertyValueFactory<>("timestamp"));
        
        // Custom cell factory for status column with color coding
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusColumn.setCellFactory(column -> new TableCell<VoltageReading, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    
                    // Apply color coding based on status with enhanced indicators
                    switch (item) {
                        case "Medium":
                            setTextFill(Color.WHITE);
                            setStyle("-fx-background-color: #00C853; -fx-font-weight: bold; -fx-background-radius: 5;");
                            break;
                        case "High":
                            setTextFill(Color.WHITE);
                            setStyle("-fx-background-color: #f44336; -fx-font-weight: bold; -fx-background-radius: 5;");
                            break;
                        case "Low":
                            setTextFill(Color.BLACK);
                            setStyle("-fx-background-color: #ffeb3b; -fx-font-weight: bold; -fx-background-radius: 5;");
                            break;
                        default:
                            setTextFill(Color.BLACK);
                            setStyle("-fx-background-color: #f5f5f5; -fx-background-radius: 5;");
                    }
                }
            }
        });
        
        // Custom cell factory for voltage value column
        voltageValueColumn.setCellFactory(column -> new TableCell<VoltageReading, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(String.format("%.1fV", item));
                    
                    // Apply color coding based on voltage value with enhanced indicators
                    if (item < 210.0) {
                        setTextFill(Color.BLACK);
                        setStyle("-fx-background-color: #ffeb3b; -fx-font-weight: bold; -fx-background-radius: 5;");
                    } else if (item > 240.0) {
                        setTextFill(Color.WHITE);
                        setStyle("-fx-background-color: #f44336; -fx-font-weight: bold; -fx-background-radius: 5;");
                    } else {
                        setTextFill(Color.WHITE);
                        setStyle("-fx-background-color: #00C853; -fx-font-weight: bold; -fx-background-radius: 5;");
                    }
                }
            }
        });
        
        // Custom cell factory for timestamp column
        timestampColumn.setCellFactory(column -> new TableCell<VoltageReading, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                }
            }
        });
        
        voltageTable.setItems(voltageData);
    }
    
    /**
     * Sets up the line chart for voltage trends.
     */
    private void setupChart() {
        voltageChart.setTitle("Voltage Trends Over Time");
        voltageChart.setAnimated(true);
        voltageChart.setCreateSymbols(true);
        voltageChart.setLegendVisible(true);
        
        // Set up axes
        NumberAxis yAxis = (NumberAxis) voltageChart.getYAxis();
        yAxis.setLabel("Voltage (V)");
        yAxis.setLowerBound(150);
        yAxis.setUpperBound(280);
        yAxis.setTickUnit(20);
        
        // Add reference lines for normal voltage range
        yAxis.setMinorTickCount(4);
        yAxis.setMinorTickLength(5);
    }
    
    /**
     * Sets up filter controls.
     */
    private void setupFilters() {
        // Meter filter
        meterFilterComboBox.getItems().addAll("All Meters", "M001", "M002", "M003", "M004", "M005", 
                                            "M006", "M007", "M008", "M009", "M010");
        meterFilterComboBox.setValue("All Meters");
        meterFilterComboBox.setOnAction(e -> applyFilters());
        
        // Status filter
        statusFilterComboBox.getItems().addAll(VoltageReading.VoltageStatus.MEDIUM, 
                                             VoltageReading.VoltageStatus.HIGH, 
                                             VoltageReading.VoltageStatus.LOW);
        statusFilterComboBox.setValue(null);
        statusFilterComboBox.setOnAction(e -> applyFilters());
    }
    
    /**
     * Sets up button event handlers.
     */
    private void setupButtons() {
        refreshButton.setOnAction(e -> refreshData());
        startMonitoringButton.setOnAction(e -> startMonitoring());
        stopMonitoringButton.setOnAction(e -> stopMonitoring());
    }
    
    /**
     * Refreshes the voltage data from the data source.
     */
    @FXML
    private void refreshData() {
        System.out.println("🔄 Refreshing voltage data...");
        
        Platform.runLater(() -> {
            List<VoltageReading> latestReadings = voltageMonitor.getLatestVoltageReadings();
            voltageData.clear();
            voltageData.addAll(latestReadings);
            
            updateChart();
            updateStatusLabel();
            
            System.out.println("✅ Refreshed " + latestReadings.size() + " voltage readings");
        });
    }
    
    /**
     * Starts voltage monitoring.
     */
    @FXML
    private void startMonitoring() {
        System.out.println("🚀 Starting voltage monitoring...");
        voltageMonitor.startMonitoring();
        
        Platform.runLater(() -> {
            startMonitoringButton.setDisable(true);
            stopMonitoringButton.setDisable(false);
            statusLabel.setText("Status: Monitoring Active");
            statusLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
        });
    }
    
    /**
     * Stops voltage monitoring.
     */
    @FXML
    private void stopMonitoring() {
        System.out.println("🛑 Stopping voltage monitoring...");
        voltageMonitor.stopMonitoring();
        
        Platform.runLater(() -> {
            startMonitoringButton.setDisable(false);
            stopMonitoringButton.setDisable(true);
            statusLabel.setText("Status: Monitoring Stopped");
            statusLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
        });
    }
    
    /**
     * Applies filters to the table data.
     */
    private void applyFilters() {
        String selectedMeter = meterFilterComboBox.getValue();
        VoltageReading.VoltageStatus selectedStatus = statusFilterComboBox.getValue();
        
        List<VoltageReading> filteredData = voltageMonitor.getLatestVoltageReadings();
        
        if (selectedMeter != null && !selectedMeter.equals("All Meters")) {
            filteredData = filteredData.stream()
                    .filter(reading -> reading.getMeterId().equals(selectedMeter))
                    .collect(java.util.stream.Collectors.toList());
        }
        
        if (selectedStatus != null) {
            final List<VoltageReading> finalFilteredData = filteredData.stream()
                    .filter(reading -> reading.getStatus() == selectedStatus)
                    .collect(java.util.stream.Collectors.toList());
            
            Platform.runLater(() -> {
                voltageData.clear();
                voltageData.addAll(finalFilteredData);
            });
        } else {
            final List<VoltageReading> finalFilteredData = filteredData;
            Platform.runLater(() -> {
                voltageData.clear();
                voltageData.addAll(finalFilteredData);
            });
        }
    }
    
    /**
     * Updates the line chart with current voltage data.
     */
    private void updateChart() {
        Platform.runLater(() -> {
            voltageChart.getData().clear();
            chartSeries.clear();
            
            // Get voltage readings for the last hour
            LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
            List<VoltageReading> recentReadings = voltageMonitor.getVoltageReadingsByTimeRange(oneHourAgo, LocalDateTime.now());
            
            // Group readings by meter ID
            Map<String, List<VoltageReading>> readingsByMeter = new HashMap<>();
            for (VoltageReading reading : recentReadings) {
                readingsByMeter.computeIfAbsent(reading.getMeterId(), k -> new ArrayList<>()).add(reading);
            }
            
            // Create series for each meter (limit to 5 meters for readability)
            int meterCount = 0;
            for (Map.Entry<String, List<VoltageReading>> entry : readingsByMeter.entrySet()) {
                if (meterCount >= 5) break; // Limit to 5 series for readability
                
                String meterId = entry.getKey();
                List<VoltageReading> readings = entry.getValue();
                
                // Sort by timestamp
                readings.sort(Comparator.comparing(VoltageReading::getTimestamp));
                
                XYChart.Series<String, Number> series = new XYChart.Series<>();
                series.setName(meterId);
                
                for (VoltageReading reading : readings) {
                    String timeLabel = reading.getTimestamp().format(DateTimeFormatter.ofPattern("HH:mm"));
                    series.getData().add(new XYChart.Data<>(timeLabel, reading.getVoltageValue()));
                }
                
                voltageChart.getData().add(series);
                chartSeries.put(meterId, series);
                meterCount++;
            }
        });
    }
    
    /**
     * Updates the status label with current monitoring information.
     */
    private void updateStatusLabel() {
        Platform.runLater(() -> {
            int totalReadings = voltageData.size();
            long mediumCount = voltageData.stream().filter(r -> r.getStatus() == VoltageReading.VoltageStatus.MEDIUM).count();
            long highCount = voltageData.stream().filter(r -> r.getStatus() == VoltageReading.VoltageStatus.HIGH).count();
            long lowCount = voltageData.stream().filter(r -> r.getStatus() == VoltageReading.VoltageStatus.LOW).count();
            
            String statusText = String.format("Total: %d | Medium: %d | High: %d | Low: %d", 
                                            totalReadings, mediumCount, highCount, lowCount);
            statusLabel.setText(statusText);
        });
    }
    
    /**
     * Starts periodic UI updates.
     */
    private void startUIUpdates() {
        uiUpdateScheduler.scheduleAtFixedRate(() -> {
            if (voltageMonitor.isMonitoring()) {
                Platform.runLater(() -> {
                    refreshData();
                });
            }
        }, 5, 5, TimeUnit.SECONDS);
    }
    
    /**
     * Cleanup method for proper shutdown.
     */
    public void shutdown() {
        voltageMonitor.shutdown();
        uiUpdateScheduler.shutdown();
    }
}
