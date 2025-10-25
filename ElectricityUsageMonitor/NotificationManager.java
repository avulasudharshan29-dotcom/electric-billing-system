import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Timestamp;

public class NotificationManager {
    
    public static void showAnomalyAlert(double usage, Timestamp timestamp) {
        // Create a popup window
        JFrame popup = new JFrame("⚠️ Electricity Usage Alert");
        popup.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        popup.setSize(400, 300);
        popup.setLocationRelativeTo(null); // Center on screen
        popup.setAlwaysOnTop(true);
        popup.setResizable(false);
        
        // Set up the layout
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(255, 245, 245)); // Light red background
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Warning icon
        JLabel iconLabel = new JLabel("⚠️", SwingConstants.CENTER);
        iconLabel.setFont(new Font("Arial", Font.BOLD, 48));
        iconLabel.setForeground(new Color(220, 20, 20));
        
        // Alert message
        JLabel titleLabel = new JLabel("HIGH ELECTRICITY USAGE DETECTED!", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(new Color(180, 0, 0));
        
        // Usage details
        JPanel detailsPanel = new JPanel(new GridLayout(3, 2, 10, 5));
        detailsPanel.setBackground(new Color(255, 245, 245));
        
        JLabel usageLabel = new JLabel("Current Usage:");
        JLabel usageValue = new JLabel(String.format("%.2f kWh", usage));
        usageValue.setFont(new Font("Arial", Font.BOLD, 14));
        usageValue.setForeground(new Color(220, 20, 20));
        
        JLabel timeLabel = new JLabel("Time:");
        JLabel timeValue = new JLabel(timestamp.toString());
        
        JLabel messageLabel = new JLabel("Status:");
        JLabel messageValue = new JLabel("ANOMALY DETECTED");
        messageValue.setFont(new Font("Arial", Font.BOLD, 12));
        messageValue.setForeground(new Color(220, 20, 20));
        
        detailsPanel.add(usageLabel);
        detailsPanel.add(usageValue);
        detailsPanel.add(timeLabel);
        detailsPanel.add(timeValue);
        detailsPanel.add(messageLabel);
        detailsPanel.add(messageValue);
        
        // Action buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton acknowledgeBtn = new JButton("Acknowledge");
        JButton closeBtn = new JButton("Close");
        
        acknowledgeBtn.setBackground(new Color(220, 20, 20));
        acknowledgeBtn.setForeground(Color.WHITE);
        acknowledgeBtn.setFocusPainted(false);
        
        closeBtn.setBackground(new Color(100, 100, 100));
        closeBtn.setForeground(Color.WHITE);
        closeBtn.setFocusPainted(false);
        
        // Button actions
        acknowledgeBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(popup, 
                    "Alert acknowledged. Please check your electrical appliances.", 
                    "Alert Acknowledged", 
                    JOptionPane.INFORMATION_MESSAGE);
                popup.dispose();
            }
        });
        
        closeBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                popup.dispose();
            }
        });
        
        buttonPanel.add(acknowledgeBtn);
        buttonPanel.add(closeBtn);
        
        // Add components to main panel
        mainPanel.add(iconLabel, BorderLayout.NORTH);
        mainPanel.add(titleLabel, BorderLayout.CENTER);
        mainPanel.add(detailsPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        popup.add(mainPanel);
        
        // Show the popup
        popup.setVisible(true);
        
        // Make it blink for attention
        Timer blinkTimer = new Timer(1000, new ActionListener() {
            private boolean visible = true;
            @Override
            public void actionPerformed(ActionEvent e) {
                popup.setVisible(visible);
                visible = !visible;
            }
        });
        blinkTimer.start();
        
        // Stop blinking after 5 seconds
        Timer stopBlinkTimer = new Timer(5000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                blinkTimer.stop();
                popup.setVisible(true);
            }
        });
        stopBlinkTimer.setRepeats(false);
        stopBlinkTimer.start();
    }
    
    public static void showNormalUsage(double usage, Timestamp timestamp) {
        // Create a smaller notification for normal usage
        JFrame popup = new JFrame("✅ Normal Usage");
        popup.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        popup.setSize(300, 150);
        popup.setLocationRelativeTo(null);
        popup.setAlwaysOnTop(true);
        popup.setResizable(false);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 255, 245)); // Light green background
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel messageLabel = new JLabel("Usage: " + String.format("%.2f kWh", usage), SwingConstants.CENTER);
        messageLabel.setFont(new Font("Arial", Font.BOLD, 14));
        messageLabel.setForeground(new Color(0, 120, 0));
        
        JLabel timeLabel = new JLabel(timestamp.toString(), SwingConstants.CENTER);
        timeLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        
        JButton closeBtn = new JButton("OK");
        closeBtn.setBackground(new Color(0, 120, 0));
        closeBtn.setForeground(Color.WHITE);
        closeBtn.setFocusPainted(false);
        closeBtn.addActionListener(e -> popup.dispose());
        
        mainPanel.add(messageLabel, BorderLayout.CENTER);
        mainPanel.add(timeLabel, BorderLayout.CENTER);
        mainPanel.add(closeBtn, BorderLayout.SOUTH);
        
        popup.add(mainPanel);
        popup.setVisible(true);
        
        // Auto-close after 3 seconds
        Timer autoCloseTimer = new Timer(3000, e -> popup.dispose());
        autoCloseTimer.setRepeats(false);
        autoCloseTimer.start();
    }
}
