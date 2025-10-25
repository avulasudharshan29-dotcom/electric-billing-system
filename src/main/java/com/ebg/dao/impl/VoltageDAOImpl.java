package com.ebg.dao.impl;

import com.ebg.dao.VoltageDAO;
import com.ebg.model.VoltageReading;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * CSV-based implementation of VoltageDAO.
 * Reads and writes voltage data from/to a CSV file.
 */
public class VoltageDAOImpl implements VoltageDAO {
    
    private static final String CSV_FILE_PATH = "voltage_data.csv";
    private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final String CSV_HEADER = "meter_id,house_name,voltage_value,timestamp,status";
    
    @Override
    public List<VoltageReading> getAllVoltageReadings() {
        List<VoltageReading> readings = new ArrayList<>();
        try {
            if (!Files.exists(Paths.get(CSV_FILE_PATH))) {
                System.out.println("⚠️ Voltage data file not found: " + CSV_FILE_PATH);
                return readings;
            }
            
            List<String> lines = Files.readAllLines(Paths.get(CSV_FILE_PATH));
            if (lines.size() <= 1) {
                System.out.println("⚠️ No voltage data found in file");
                return readings;
            }
            
            // Skip header line
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (!line.isEmpty()) {
                    VoltageReading reading = parseCSVLine(line);
                    if (reading != null) {
                        readings.add(reading);
                    }
                }
            }
            
            System.out.println("📊 Loaded " + readings.size() + " voltage readings from CSV");
            
        } catch (IOException e) {
            System.err.println("❌ Error reading voltage data: " + e.getMessage());
            e.printStackTrace();
        }
        
        return readings;
    }
    
    @Override
    public List<VoltageReading> getVoltageReadingsByMeter(String meterId) {
        return getAllVoltageReadings().stream()
                .filter(reading -> reading.getMeterId().equals(meterId))
                .collect(Collectors.toList());
    }
    
    @Override
    public List<VoltageReading> getVoltageReadingsByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        return getAllVoltageReadings().stream()
                .filter(reading -> reading.getTimestamp().isAfter(startTime) && 
                                 reading.getTimestamp().isBefore(endTime))
                .collect(Collectors.toList());
    }
    
    @Override
    public List<VoltageReading> getLatestVoltageReadings() {
        Map<String, VoltageReading> latestReadings = new HashMap<>();
        
        for (VoltageReading reading : getAllVoltageReadings()) {
            String meterId = reading.getMeterId();
            if (!latestReadings.containsKey(meterId) || 
                reading.getTimestamp().isAfter(latestReadings.get(meterId).getTimestamp())) {
                latestReadings.put(meterId, reading);
            }
        }
        
        return new ArrayList<>(latestReadings.values());
    }
    
    @Override
    public List<VoltageReading> getVoltageReadingsByStatus(VoltageReading.VoltageStatus status) {
        return getAllVoltageReadings().stream()
                .filter(reading -> reading.getStatus() == status)
                .collect(Collectors.toList());
    }
    
    @Override
    public boolean addVoltageReading(VoltageReading reading) {
        try {
            // Ensure the file exists and has proper header
            ensureCSVFileExists();
            
            // Append the new reading to the file
            try (FileWriter writer = new FileWriter(CSV_FILE_PATH, true);
                 PrintWriter printWriter = new PrintWriter(writer)) {
                
                String csvLine = formatReadingAsCSV(reading);
                printWriter.println(csvLine);
                printWriter.flush();
            }
            
            System.out.println("✅ Added voltage reading: " + reading);
            return true;
            
        } catch (IOException e) {
            System.err.println("❌ Error adding voltage reading: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public boolean updateVoltageReading(VoltageReading reading) {
        // For CSV implementation, we'll read all, update, and rewrite
        List<VoltageReading> allReadings = getAllVoltageReadings();
        
        // Find and update the reading
        boolean found = false;
        for (int i = 0; i < allReadings.size(); i++) {
            VoltageReading existing = allReadings.get(i);
            if (existing.getMeterId().equals(reading.getMeterId()) && 
                existing.getTimestamp().equals(reading.getTimestamp())) {
                allReadings.set(i, reading);
                found = true;
                break;
            }
        }
        
        if (!found) {
            System.out.println("⚠️ Voltage reading not found for update: " + reading);
            return false;
        }
        
        // Rewrite the entire file
        return writeAllReadingsToCSV(allReadings);
    }
    
    @Override
    public boolean deleteVoltageReading(String meterId, LocalDateTime timestamp) {
        List<VoltageReading> allReadings = getAllVoltageReadings();
        
        // Remove the reading
        boolean removed = allReadings.removeIf(reading -> 
            reading.getMeterId().equals(meterId) && 
            reading.getTimestamp().equals(timestamp));
        
        if (!removed) {
            System.out.println("⚠️ Voltage reading not found for deletion: " + meterId + " at " + timestamp);
            return false;
        }
        
        // Rewrite the file
        return writeAllReadingsToCSV(allReadings);
    }
    
    @Override
    public int getVoltageReadingCount(String meterId) {
        return (int) getAllVoltageReadings().stream()
                .filter(reading -> reading.getMeterId().equals(meterId))
                .count();
    }
    
    @Override
    public double getAverageVoltage(String meterId, LocalDateTime startTime, LocalDateTime endTime) {
        List<VoltageReading> readings = getVoltageReadingsByMeter(meterId).stream()
                .filter(reading -> reading.getTimestamp().isAfter(startTime) && 
                                 reading.getTimestamp().isBefore(endTime))
                .collect(Collectors.toList());
        
        if (readings.isEmpty()) {
            return 0.0;
        }
        
        double sum = readings.stream()
                .mapToDouble(VoltageReading::getVoltageValue)
                .sum();
        
        return sum / readings.size();
    }
    
    /**
     * Parses a CSV line into a VoltageReading object.
     */
    private VoltageReading parseCSVLine(String line) {
        try {
            String[] parts = line.split(",");
            if (parts.length != 5) {
                System.err.println("⚠️ Invalid CSV line format: " + line);
                return null;
            }
            
            String meterId = parts[0].trim();
            String houseName = parts[1].trim();
            double voltageValue = Double.parseDouble(parts[2].trim());
            LocalDateTime timestamp = LocalDateTime.parse(parts[3].trim(), TIMESTAMP_FORMATTER);
            VoltageReading.VoltageStatus status = VoltageReading.VoltageStatus.valueOf(parts[4].trim().toUpperCase());
            
            return new VoltageReading(meterId, houseName, voltageValue, timestamp, status);
            
        } catch (Exception e) {
            System.err.println("❌ Error parsing CSV line: " + line + " - " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Formats a VoltageReading object as a CSV line.
     */
    private String formatReadingAsCSV(VoltageReading reading) {
        return String.format("%s,%s,%.1f,%s,%s",
                reading.getMeterId(),
                reading.getHouseName(),
                reading.getVoltageValue(),
                reading.getTimestamp().format(TIMESTAMP_FORMATTER),
                reading.getStatus().name());
    }
    
    /**
     * Ensures the CSV file exists with proper header.
     */
    private void ensureCSVFileExists() throws IOException {
        if (!Files.exists(Paths.get(CSV_FILE_PATH))) {
            try (FileWriter writer = new FileWriter(CSV_FILE_PATH);
                 PrintWriter printWriter = new PrintWriter(writer)) {
                printWriter.println(CSV_HEADER);
                printWriter.flush();
            }
            System.out.println("📄 Created voltage data file: " + CSV_FILE_PATH);
        }
    }
    
    /**
     * Writes all readings to the CSV file.
     */
    private boolean writeAllReadingsToCSV(List<VoltageReading> readings) {
        try {
            try (FileWriter writer = new FileWriter(CSV_FILE_PATH);
                 PrintWriter printWriter = new PrintWriter(writer)) {
                
                printWriter.println(CSV_HEADER);
                for (VoltageReading reading : readings) {
                    printWriter.println(formatReadingAsCSV(reading));
                }
                printWriter.flush();
            }
            
            System.out.println("✅ Updated voltage data file with " + readings.size() + " readings");
            return true;
            
        } catch (IOException e) {
            System.err.println("❌ Error writing voltage data: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}
