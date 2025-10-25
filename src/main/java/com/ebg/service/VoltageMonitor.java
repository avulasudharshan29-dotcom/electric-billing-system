package com.ebg.service;

import com.ebg.dao.VoltageDAO;
import com.ebg.dao.impl.VoltageDAOImpl;
import com.ebg.model.VoltageReading;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Voltage monitoring service that periodically checks voltage readings
 * and displays alerts for abnormal voltage conditions.
 */
public class VoltageMonitor {
    
    private static final int MONITORING_INTERVAL_SECONDS = 10; // Check every 10 seconds
    
    private final VoltageDAO voltageDAO;
    private final ScheduledExecutorService scheduler;
    private final Map<String, VoltageReading.VoltageStatus> lastKnownStatus;
    private final Map<String, LocalDateTime> lastAlertTime;
    private final long ALERT_COOLDOWN_MINUTES = 5; // Don't show same alert for 5 minutes
    
    private volatile boolean isMonitoring = false;
    
    public VoltageMonitor() {
        this.voltageDAO = new VoltageDAOImpl();
        this.scheduler = Executors.newScheduledThreadPool(2);
        this.lastKnownStatus = new HashMap<>();
        this.lastAlertTime = new HashMap<>();
        
        System.out.println("🔌 Voltage Monitor initialized");
    }
    
    /**
     * Starts the voltage monitoring service.
     */
    public void startMonitoring() {
        if (isMonitoring) {
            System.out.println("⚠️ Voltage monitoring is already running");
            return;
        }
        
        isMonitoring = true;
        System.out.println("🚀 Starting voltage monitoring service...");
        
        // Start the monitoring task
        scheduler.scheduleAtFixedRate(this::checkVoltageReadings, 0, MONITORING_INTERVAL_SECONDS, TimeUnit.SECONDS);
        
        // Start a task to generate random voltage data for demonstration
        scheduler.scheduleAtFixedRate(this::generateRandomVoltageData, 0, 15, TimeUnit.SECONDS);
        
        System.out.println("✅ Voltage monitoring started successfully");
    }
    
    /**
     * Stops the voltage monitoring service.
     */
    public void stopMonitoring() {
        if (!isMonitoring) {
            System.out.println("⚠️ Voltage monitoring is not running");
            return;
        }
        
        isMonitoring = false;
        scheduler.shutdown();
        
        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
        
        System.out.println("🛑 Voltage monitoring stopped");
    }
    
    /**
     * Checks all voltage readings and triggers alerts for abnormal conditions.
     */
    private void checkVoltageReadings() {
        try {
            List<VoltageReading> latestReadings = voltageDAO.getLatestVoltageReadings();
            
            for (VoltageReading reading : latestReadings) {
                String meterId = reading.getMeterId();
                VoltageReading.VoltageStatus currentStatus = reading.getStatus();
                VoltageReading.VoltageStatus lastStatus = lastKnownStatus.get(meterId);
                
                // Update the last known status
                lastKnownStatus.put(meterId, currentStatus);
                
                // Check if this is a new abnormal condition
                if (isAbnormalStatus(currentStatus) && 
                    (lastStatus == null || lastStatus != currentStatus)) {
                    
                    // Check if enough time has passed since last alert for this meter
                    if (shouldShowAlert(meterId)) {
                        showVoltageAlert(reading);
                        lastAlertTime.put(meterId, LocalDateTime.now());
                    }
                }
                
                // Log the voltage status
                logVoltageStatus(reading);
            }
            
        } catch (Exception e) {
            System.err.println("❌ Error during voltage monitoring: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Generates random voltage data for demonstration purposes.
     */
    private void generateRandomVoltageData() {
        try {
            String[] meterIds = {"M001", "M002", "M003", "M004", "M005", "M006", "M007", "M008", "M009", "M010"};
            String[] houseNames = {
                "Smith Residence", "Johnson Villa", "Williams House", "Brown Apartment", "Davis Mansion",
                "Miller Cottage", "Wilson Estate", "Moore Residence", "Taylor House", "Anderson Villa"
            };
            
            Random random = new Random();
            
            for (int i = 0; i < meterIds.length; i++) {
                // Generate voltage with some randomness and occasional spikes
                double baseVoltage = 220.0 + (random.nextGaussian() * 15.0);
                
                // Occasionally create high or low voltage conditions
                if (random.nextDouble() < 0.1) { // 10% chance
                    if (random.nextBoolean()) {
                        baseVoltage = 250.0 + random.nextDouble() * 20.0; // High voltage
                    } else {
                        baseVoltage = 180.0 + random.nextDouble() * 25.0; // Low voltage
                    }
                }
                
                // Ensure voltage is within reasonable bounds
                baseVoltage = Math.max(150.0, Math.min(280.0, baseVoltage));
                
                VoltageReading reading = new VoltageReading(
                    meterIds[i],
                    houseNames[i],
                    Math.round(baseVoltage * 10.0) / 10.0, // Round to 1 decimal place
                    LocalDateTime.now(),
                    VoltageReading.VoltageStatus.MEDIUM // Will be updated by updateStatus()
                );
                
                reading.updateStatus();
                voltageDAO.addVoltageReading(reading);
            }
            
        } catch (Exception e) {
            System.err.println("❌ Error generating voltage data: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Checks if a voltage status is abnormal (Low or High voltage).
     */
    private boolean isAbnormalStatus(VoltageReading.VoltageStatus status) {
        return status == VoltageReading.VoltageStatus.LOW || status == VoltageReading.VoltageStatus.HIGH;
    }
    
    /**
     * Determines if an alert should be shown for a meter (considering cooldown period).
     */
    private boolean shouldShowAlert(String meterId) {
        LocalDateTime lastAlert = lastAlertTime.get(meterId);
        if (lastAlert == null) {
            return true;
        }
        
        LocalDateTime now = LocalDateTime.now();
        return lastAlert.isBefore(now.minusMinutes(ALERT_COOLDOWN_MINUTES));
    }
    
    /**
     * Shows a voltage alert popup for abnormal voltage conditions.
     * Enhanced with better formatting and color-coded status indicators.
     */
    private void showVoltageAlert(VoltageReading reading) {
        String statusIcon = getStatusIcon(reading.getStatus());
        String alertMessage = String.format(
            "⚠️ House %s (Meter ID: %s) has abnormal voltage: %.1fV — Status: %s %s",
            reading.getHouseName(),
            reading.getMeterId(),
            reading.getVoltageValue(),
            reading.getStatus().getDisplayName(),
            statusIcon
        );
        
        System.out.println("🚨 " + alertMessage);
        
        // Show alert on JavaFX Application Thread to prevent UI freezing
        Platform.runLater(() -> {
            Alert alert = new Alert(AlertType.WARNING);
            alert.setTitle("⚡ Voltage Alert - Abnormal Voltage Detected");
            alert.setHeaderText(String.format("House: %s (Meter: %s)", 
                reading.getHouseName(), reading.getMeterId()));
            alert.setContentText(alertMessage);
            
            // Set custom styling for the alert
            alert.getDialogPane().setStyle(
                "-fx-background-color: linear-gradient(to bottom, #fff3cd 0%, #ffeaa7 100%);" +
                "-fx-border-color: #f39c12;" +
                "-fx-border-width: 2px;" +
                "-fx-border-radius: 8px;" +
                "-fx-background-radius: 8px;"
            );
            
            alert.showAndWait();
        });
    }
    
    /**
     * Logs voltage status information.
     */
    private void logVoltageStatus(VoltageReading reading) {
        String statusIcon = getStatusIcon(reading.getStatus());
        System.out.printf("🔌 %s %s: %.1fV (%s)%n", 
            statusIcon, 
            reading.getHouseName(), 
            reading.getVoltageValue(), 
            reading.getStatus().getDisplayName());
    }
    
    /**
     * Gets an icon for the voltage status with enhanced color indicators.
     */
    private String getStatusIcon(VoltageReading.VoltageStatus status) {
        switch (status) {
            case MEDIUM: return "🟢"; // Eco Green for Medium/Normal voltage
            case HIGH: return "🔴";   // Red for High voltage
            case LOW: return "🟡";    // Yellow for Low voltage
            default: return "⚪";
        }
    }
    
    /**
     * Gets the current monitoring status.
     */
    public boolean isMonitoring() {
        return isMonitoring;
    }
    
    /**
     * Gets all latest voltage readings.
     */
    public List<VoltageReading> getLatestVoltageReadings() {
        return voltageDAO.getLatestVoltageReadings();
    }
    
    /**
     * Gets voltage readings by status.
     */
    public List<VoltageReading> getVoltageReadingsByStatus(VoltageReading.VoltageStatus status) {
        return voltageDAO.getVoltageReadingsByStatus(status);
    }
    
    /**
     * Gets voltage readings for a specific meter.
     */
    public List<VoltageReading> getVoltageReadingsByMeter(String meterId) {
        return voltageDAO.getVoltageReadingsByMeter(meterId);
    }
    
    /**
     * Gets voltage readings within a time range.
     */
    public List<VoltageReading> getVoltageReadingsByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        return voltageDAO.getVoltageReadingsByTimeRange(startTime, endTime);
    }
    
    /**
     * Cleanup method to ensure proper shutdown.
     */
    public void shutdown() {
        stopMonitoring();
    }
}
