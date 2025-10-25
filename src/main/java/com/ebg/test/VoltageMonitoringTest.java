package com.ebg.test;

import com.ebg.service.VoltageMonitoringService;
import com.ebg.service.VoltageMonitoringService.VoltageAlert;
import com.ebg.service.VoltageMonitoringService.VoltageStatus;

/**
 * Test class to demonstrate voltage monitoring functionality
 */
public class VoltageMonitoringTest {
    
    public static void main(String[] args) {
        System.out.println("🔌 Voltage Monitoring Test");
        System.out.println("==========================");
        
        VoltageMonitoringService voltageService = new VoltageMonitoringService();
        
        // Test different voltage scenarios
        testVoltageScenarios(voltageService);
        
        // Test real-time monitoring
        testRealTimeMonitoring(voltageService);
        
        voltageService.stopMonitoring();
    }
    
    private static void testVoltageScenarios(VoltageMonitoringService voltageService) {
        System.out.println("\n📊 Testing Voltage Scenarios:");
        System.out.println("-----------------------------");
        
        // Test normal voltage
        VoltageAlert normalAlert = voltageService.getCurrentVoltageStatus();
        System.out.println("Normal: " + normalAlert);
        
        // Test multiple readings
        for (int i = 0; i < 5; i++) {
            VoltageAlert alert = voltageService.getCurrentVoltageStatus();
            System.out.println("Reading " + (i + 1) + ": " + alert);
            
            // Simulate delay
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
    
    private static void testRealTimeMonitoring(VoltageMonitoringService voltageService) {
        System.out.println("\n⚡ Testing Real-time Monitoring:");
        System.out.println("--------------------------------");
        System.out.println("Starting voltage monitoring for 30 seconds...");
        System.out.println("Watch for voltage alerts and popups!");
        
        // Start monitoring with alert callback
        voltageService.startMonitoring(alert -> {
            System.out.println("🚨 VOLTAGE ALERT: " + alert);
            
            // Simulate popup behavior
            if (alert.getStatus() == VoltageStatus.CRITICAL_HIGH || 
                alert.getStatus() == VoltageStatus.CRITICAL_LOW) {
                System.out.println("   ⚠️  CRITICAL ALERT - Immediate action required!");
            } else if (alert.getStatus() == VoltageStatus.HIGH || 
                      alert.getStatus() == VoltageStatus.LOW) {
                System.out.println("   ⚠️  Warning - Check electrical connections");
            }
        });
        
        // Let it run for 30 seconds
        try {
            Thread.sleep(30000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        System.out.println("Monitoring test completed.");
    }
}
