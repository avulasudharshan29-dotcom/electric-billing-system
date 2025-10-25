import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ElectricityUsageAnalyzer {
    private Connection connection;
    
    public ElectricityUsageAnalyzer() {
        this.connection = DBConnection.getConnection();
    }
    
    public List<UsageData> getAllUsageData() {
        List<UsageData> usageList = new ArrayList<>();
        
        try {
            String query = "SELECT id, timestamp, usage FROM usage_data ORDER BY timestamp";
            PreparedStatement statement = connection.prepareStatement(query);
            ResultSet resultSet = statement.executeQuery();
            
            while (resultSet.next()) {
                UsageData data = new UsageData(
                    resultSet.getInt("id"),
                    resultSet.getTimestamp("timestamp"),
                    resultSet.getDouble("usage")
                );
                usageList.add(data);
            }
            
            resultSet.close();
            statement.close();
            
        } catch (SQLException e) {
            System.out.println("Error fetching usage data: " + e.getMessage());
        }
        
        return usageList;
    }
    
    public boolean detectAnomaly(double currentUsage, List<UsageData> historicalData) {
        if (historicalData.size() < 3) {
            return false; // Need at least 3 data points for comparison
        }
        
        // Calculate average of last 3 readings (excluding current)
        double sum = 0;
        int count = 0;
        
        for (int i = historicalData.size() - 3; i < historicalData.size(); i++) {
            if (i >= 0) {
                sum += historicalData.get(i).getUsage();
                count++;
            }
        }
        
        double average = sum / count;
        double threshold = average * 1.5; // 50% above average is considered anomaly
        
        System.out.println("Current usage: " + currentUsage);
        System.out.println("Average of last 3 readings: " + average);
        System.out.println("Anomaly threshold: " + threshold);
        
        return currentUsage > threshold;
    }
    
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.out.println("Error closing connection: " + e.getMessage());
        }
    }
    
    // Inner class to represent usage data
    public static class UsageData {
        private int id;
        private Timestamp timestamp;
        private double usage;
        
        public UsageData(int id, Timestamp timestamp, double usage) {
            this.id = id;
            this.timestamp = timestamp;
            this.usage = usage;
        }
        
        public int getId() { return id; }
        public Timestamp getTimestamp() { return timestamp; }
        public double getUsage() { return usage; }
        
        @Override
        public String toString() {
            return "UsageData{id=" + id + ", timestamp=" + timestamp + ", usage=" + usage + "}";
        }
    }
}
