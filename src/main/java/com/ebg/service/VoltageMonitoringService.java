package com.ebg.service;

import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * Service for monitoring voltage levels and detecting anomalies
 */
public class VoltageMonitoringService {
    
    // Voltage thresholds (in Volts)
    private static final double NORMAL_VOLTAGE_MIN = 220.0;
    private static final double NORMAL_VOLTAGE_MAX = 240.0;
    private static final double CRITICAL_VOLTAGE_MIN = 180.0;
    private static final double CRITICAL_VOLTAGE_MAX = 280.0;
    
    private final Random random = new Random();
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    private Consumer<VoltageAlert> alertCallback;
    private boolean isMonitoring = false;
    
    public enum VoltageStatus {
        NORMAL,
        HIGH,
        LOW,
        CRITICAL_HIGH,
        CRITICAL_LOW
    }
    
    public static class VoltageAlert {
        private final double voltage;
        private final VoltageStatus status;
        private final String message;
        private final long timestamp;
        
        public VoltageAlert(double voltage, VoltageStatus status, String message) {
            this.voltage = voltage;
            this.status = status;
            this.message = message;
            this.timestamp = System.currentTimeMillis();
        }
        
        public double getVoltage() { return voltage; }
        public VoltageStatus getStatus() { return status; }
        public String getMessage() { return message; }
        public long getTimestamp() { return timestamp; }
        
        @Override
        public String toString() {
            return String.format("VoltageAlert{voltage=%.1fV, status=%s, message='%s'}", 
                voltage, status, message);
        }
    }
    
    /**
     * Start monitoring voltage levels
     * @param alertCallback Function to call when voltage alert is detected
     */
    public void startMonitoring(Consumer<VoltageAlert> alertCallback) {
        this.alertCallback = alertCallback;
        this.isMonitoring = true;
        
        // Simulate voltage readings every 5 seconds
        scheduler.scheduleAtFixedRate(this::checkVoltage, 0, 5, TimeUnit.SECONDS);
        
        System.out.println("🔌 Voltage monitoring started");
    }
    
    /**
     * Stop monitoring voltage levels
     */
    public void stopMonitoring() {
        this.isMonitoring = false;
        scheduler.shutdown();
        System.out.println("🔌 Voltage monitoring stopped");
    }
    
    /**
     * Simulate voltage reading and check for anomalies
     */
    private void checkVoltage() {
        if (!isMonitoring || alertCallback == null) {
            return;
        }
        
        try {
            // Simulate voltage reading (in real implementation, this would read from hardware)
            double voltage = simulateVoltageReading();
            VoltageStatus status = determineVoltageStatus(voltage);
            
            // Only trigger alert if voltage is not normal
            if (status != VoltageStatus.NORMAL) {
                String message = generateAlertMessage(voltage, status);
                VoltageAlert alert = new VoltageAlert(voltage, status, message);
                
                // Trigger alert callback on JavaFX Application Thread
                if (javafx.application.Platform.isFxApplicationThread()) {
                    alertCallback.accept(alert);
                } else {
                    javafx.application.Platform.runLater(() -> alertCallback.accept(alert));
                }
            }
        } catch (Exception e) {
            System.err.println("❌ Error in voltage monitoring: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Simulate voltage reading (replace with actual hardware reading)
     */
    private double simulateVoltageReading() {
        // Simulate realistic voltage variations
        // 95% of the time, voltage is normal (reduced from 90% to 95%)
        // 5% of the time, voltage has anomalies (reduced from 10% to 5%)
        
        if (random.nextDouble() < 0.95) {
            // Normal voltage range
            return NORMAL_VOLTAGE_MIN + random.nextDouble() * (NORMAL_VOLTAGE_MAX - NORMAL_VOLTAGE_MIN);
        } else {
            // Anomaly - either too high or too low
            if (random.nextBoolean()) {
                // High voltage
                return CRITICAL_VOLTAGE_MAX + random.nextDouble() * 50; // 280-330V
            } else {
                // Low voltage
                return CRITICAL_VOLTAGE_MIN - random.nextDouble() * 50; // 130-180V
            }
        }
    }
    
    /**
     * Determine voltage status based on reading
     */
    private VoltageStatus determineVoltageStatus(double voltage) {
        if (voltage >= NORMAL_VOLTAGE_MIN && voltage <= NORMAL_VOLTAGE_MAX) {
            return VoltageStatus.NORMAL;
        } else if (voltage > NORMAL_VOLTAGE_MAX && voltage <= CRITICAL_VOLTAGE_MAX) {
            return VoltageStatus.HIGH;
        } else if (voltage < NORMAL_VOLTAGE_MIN && voltage >= CRITICAL_VOLTAGE_MIN) {
            return VoltageStatus.LOW;
        } else if (voltage > CRITICAL_VOLTAGE_MAX) {
            return VoltageStatus.CRITICAL_HIGH;
        } else {
            return VoltageStatus.CRITICAL_LOW;
        }
    }
    
    /**
     * Generate appropriate alert message based on voltage status
     */
    private String generateAlertMessage(double voltage, VoltageStatus status) {
        switch (status) {
            case HIGH:
                return String.format("⚠️ Voltage High: %.1fV detected. Check electrical connections.", voltage);
            case LOW:
                return String.format("⚠️ Voltage Low: %.1fV detected. Check power supply.", voltage);
            case CRITICAL_HIGH:
                return String.format("🚨 CRITICAL: Voltage dangerously high at %.1fV! Turn off appliances immediately!", voltage);
            case CRITICAL_LOW:
                return String.format("🚨 CRITICAL: Voltage critically low at %.1fV! Check main power supply!", voltage);
            default:
                return String.format("⚡ Voltage: %.1fV", voltage);
        }
    }
    
    /**
     * Get current voltage status (for testing purposes)
     */
    public VoltageAlert getCurrentVoltageStatus() {
        double voltage = simulateVoltageReading();
        VoltageStatus status = determineVoltageStatus(voltage);
        String message = generateAlertMessage(voltage, status);
        return new VoltageAlert(voltage, status, message);
    }
    
    /**
     * Check if monitoring is active
     */
    public boolean isMonitoring() {
        return isMonitoring;
    }
}
