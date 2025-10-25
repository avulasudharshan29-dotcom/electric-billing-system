import java.sql.Timestamp;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.out.println("🔌 Smart Electricity Usage Monitor Starting...");
        System.out.println("================================================");
        
        ElectricityUsageAnalyzer analyzer = new ElectricityUsageAnalyzer();
        Scanner scanner = new Scanner(System.in);
        
        try {
            // Get all historical data
            List<ElectricityUsageAnalyzer.UsageData> historicalData = analyzer.getAllUsageData();
            
            if (historicalData.isEmpty()) {
                System.out.println("❌ No usage data found in database. Please run the database setup script first.");
                return;
            }
            
            System.out.println("📊 Historical data loaded: " + historicalData.size() + " records");
            
            // Display historical data
            System.out.println("\n📈 Historical Usage Data:");
            System.out.println("------------------------");
            for (ElectricityUsageAnalyzer.UsageData data : historicalData) {
                System.out.println(data);
            }
            
            // Analyze each data point for anomalies
            System.out.println("\n🔍 Analyzing for anomalies...");
            System.out.println("=============================");
            
            for (int i = 0; i < historicalData.size(); i++) {
                ElectricityUsageAnalyzer.UsageData currentData = historicalData.get(i);
                List<ElectricityUsageAnalyzer.UsageData> previousData = historicalData.subList(0, i);
                
                System.out.println("\nAnalyzing: " + currentData);
                
                if (analyzer.detectAnomaly(currentData.getUsage(), previousData)) {
                    System.out.println("🚨 ANOMALY DETECTED! Usage spike found.");
                    
                    // Show popup notification
                    NotificationManager.showAnomalyAlert(
                        currentData.getUsage(), 
                        currentData.getTimestamp()
                    );
                    
                    // Wait for user to acknowledge
                    System.out.println("Press Enter to continue...");
                    scanner.nextLine();
                } else {
                    System.out.println("✅ Normal usage detected.");
                    
                    // Show normal usage notification
                    NotificationManager.showNormalUsage(
                        currentData.getUsage(), 
                        currentData.getTimestamp()
                    );
                    
                    // Small delay for normal notifications
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            }
            
            // Interactive mode for manual testing
            System.out.println("\n🎮 Interactive Mode - Enter custom usage values to test:");
            System.out.println("Type 'quit' to exit");
            System.out.println("================================================");
            
            while (true) {
                System.out.print("\nEnter usage value (kWh): ");
                String input = scanner.nextLine().trim();
                
                if (input.equalsIgnoreCase("quit")) {
                    break;
                }
                
                try {
                    double usage = Double.parseDouble(input);
                    Timestamp currentTime = new Timestamp(System.currentTimeMillis());
                    
                    System.out.println("Testing usage: " + usage + " kWh at " + currentTime);
                    
                    if (analyzer.detectAnomaly(usage, historicalData)) {
                        System.out.println("🚨 ANOMALY DETECTED!");
                        NotificationManager.showAnomalyAlert(usage, currentTime);
                    } else {
                        System.out.println("✅ Normal usage.");
                        NotificationManager.showNormalUsage(usage, currentTime);
                    }
                    
                } catch (NumberFormatException e) {
                    System.out.println("❌ Invalid input. Please enter a valid number.");
                }
            }
            
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            analyzer.closeConnection();
            scanner.close();
            System.out.println("\n👋 Smart Electricity Usage Monitor stopped.");
        }
    }
}
