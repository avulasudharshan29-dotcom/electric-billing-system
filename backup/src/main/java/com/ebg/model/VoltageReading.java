package com.ebg.model;

import java.time.LocalDateTime;

/**
 * Model class representing a voltage reading from a smart meter.
 * Contains voltage data, meter information, and status classification.
 */
public class VoltageReading {
    
    public enum VoltageStatus {
        LOW("Low"),
        MEDIUM("Medium"),
        HIGH("High");
        
        private final String displayName;
        
        VoltageStatus(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
        
        @Override
        public String toString() {
            return displayName;
        }
    }
    
    private String meterId;
    private String houseName;
    private double voltageValue;
    private LocalDateTime timestamp;
    private VoltageStatus status;
    
    // Default constructor
    public VoltageReading() {
    }
    
    // Constructor with all fields
    public VoltageReading(String meterId, String houseName, double voltageValue, 
                         LocalDateTime timestamp, VoltageStatus status) {
        this.meterId = meterId;
        this.houseName = houseName;
        this.voltageValue = voltageValue;
        this.timestamp = timestamp;
        this.status = status;
    }
    
    // Getters and Setters
    public String getMeterId() {
        return meterId;
    }
    
    public void setMeterId(String meterId) {
        this.meterId = meterId;
    }
    
    public String getHouseName() {
        return houseName;
    }
    
    public void setHouseName(String houseName) {
        this.houseName = houseName;
    }
    
    public double getVoltageValue() {
        return voltageValue;
    }
    
    public void setVoltageValue(double voltageValue) {
        this.voltageValue = voltageValue;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    public VoltageStatus getStatus() {
        return status;
    }
    
    public void setStatus(VoltageStatus status) {
        this.status = status;
    }
    
    /**
     * Determines the voltage status based on the voltage value.
     * Low: <210V, Medium: 210V-240V, High: >240V
     */
    public static VoltageStatus determineStatus(double voltage) {
        if (voltage < 210.0) {
            return VoltageStatus.LOW;
        } else if (voltage > 240.0) {
            return VoltageStatus.HIGH;
        } else {
            return VoltageStatus.MEDIUM;
        }
    }
    
    /**
     * Updates the status based on the current voltage value.
     */
    public void updateStatus() {
        this.status = determineStatus(this.voltageValue);
    }
    
    @Override
    public String toString() {
        return String.format("VoltageReading{meterId='%s', houseName='%s', voltageValue=%.1fV, timestamp=%s, status=%s}",
                meterId, houseName, voltageValue, timestamp, status);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        VoltageReading that = (VoltageReading) obj;
        return Double.compare(that.voltageValue, voltageValue) == 0 &&
               java.util.Objects.equals(meterId, that.meterId) &&
               java.util.Objects.equals(houseName, that.houseName) &&
               java.util.Objects.equals(timestamp, that.timestamp) &&
               status == that.status;
    }
    
    @Override
    public int hashCode() {
        return java.util.Objects.hash(meterId, houseName, voltageValue, timestamp, status);
    }
}
