package com.ebg.dao;

import com.ebg.model.VoltageReading;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Data Access Object interface for voltage reading operations.
 * Provides methods to interact with voltage data from various sources.
 */
public interface VoltageDAO {
    
    /**
     * Retrieves all voltage readings from the data source.
     * @return List of all voltage readings
     */
    List<VoltageReading> getAllVoltageReadings();
    
    /**
     * Retrieves voltage readings for a specific meter.
     * @param meterId The meter ID to filter by
     * @return List of voltage readings for the specified meter
     */
    List<VoltageReading> getVoltageReadingsByMeter(String meterId);
    
    /**
     * Retrieves voltage readings within a time range.
     * @param startTime Start of the time range
     * @param endTime End of the time range
     * @return List of voltage readings within the specified time range
     */
    List<VoltageReading> getVoltageReadingsByTimeRange(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * Retrieves the latest voltage reading for each meter.
     * @return List of latest voltage readings per meter
     */
    List<VoltageReading> getLatestVoltageReadings();
    
    /**
     * Retrieves voltage readings with a specific status.
     * @param status The voltage status to filter by
     * @return List of voltage readings with the specified status
     */
    List<VoltageReading> getVoltageReadingsByStatus(VoltageReading.VoltageStatus status);
    
    /**
     * Adds a new voltage reading to the data source.
     * @param reading The voltage reading to add
     * @return true if the reading was added successfully, false otherwise
     */
    boolean addVoltageReading(VoltageReading reading);
    
    /**
     * Updates an existing voltage reading.
     * @param reading The voltage reading to update
     * @return true if the reading was updated successfully, false otherwise
     */
    boolean updateVoltageReading(VoltageReading reading);
    
    /**
     * Deletes a voltage reading from the data source.
     * @param meterId The meter ID of the reading to delete
     * @param timestamp The timestamp of the reading to delete
     * @return true if the reading was deleted successfully, false otherwise
     */
    boolean deleteVoltageReading(String meterId, LocalDateTime timestamp);
    
    /**
     * Gets the count of voltage readings for a specific meter.
     * @param meterId The meter ID to count readings for
     * @return Number of voltage readings for the specified meter
     */
    int getVoltageReadingCount(String meterId);
    
    /**
     * Gets the average voltage for a specific meter over a time period.
     * @param meterId The meter ID to calculate average for
     * @param startTime Start of the time period
     * @param endTime End of the time period
     * @return Average voltage value, or 0.0 if no readings found
     */
    double getAverageVoltage(String meterId, LocalDateTime startTime, LocalDateTime endTime);
}
