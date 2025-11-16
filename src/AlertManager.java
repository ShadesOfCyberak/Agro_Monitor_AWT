import java.awt.Dialog;
import java.awt.Frame;
import java.awt.Label;
import java.awt.Button;
import java.awt.BorderLayout;
import java.awt.Panel;
import java.awt.Color;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Manages alerts and notifications for the Agricultural Monitoring System
 */
public class AlertManager {
    private Frame parentFrame;
    
    public AlertManager() {
        this(null);
    }
    
    public AlertManager(Frame parentFrame) {
        this.parentFrame = parentFrame;
    }
    
    /**
     * Trigger an alert with the given message and level
     * @param message Alert message
     * @param level Alert level (CRITICAL, WARNING, INFO)
     */
    public void triggerAlert(String message, AlertLevel level) {
        // Print alert to console in all cases
        System.out.println("ALERT [" + level + "]: " + message);
        
        try {
            // Log the alert to database
            logAlert(message, level);
        } catch (Exception e) {
            // Silently handle database errors
            System.err.println("Could not log alert to database: " + e.getMessage());
        }
        
        // Display alert dialog if parent frame is available
        if (parentFrame != null) {
            showAlertDialog(message, level);
        }
    }
    
    /**
     * Log the alert to the database
     * @param message Alert message
     * @param level Alert level
     */
    private void logAlert(String message, AlertLevel level) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "INSERT INTO alerts (message, level, time) VALUES (?, ?, ?)")) {
            
            if (conn == null) {
                // Skip database logging in demo mode
                return;
            }
            
            stmt.setString(1, message);
            stmt.setString(2, level.toString());
            stmt.setTimestamp(3, new java.sql.Timestamp(System.currentTimeMillis()));
            
            stmt.executeUpdate();
            
        } catch (SQLException e) {
            // Just log the error but don't crash the application
            System.err.println("Error logging alert: " + e.getMessage());
            // Continue without database in demo mode
        } catch (Exception e) {
            // Handle any other exceptions
            System.err.println("Unexpected error when logging alert: " + e.getMessage());
        }
    }
    
    /**
     * Show alert dialog with appropriate color based on level
     * @param message Alert message
     * @param level Alert level
     */
    private void showAlertDialog(String message, AlertLevel level) {
        Dialog alertDialog = new Dialog(parentFrame, "Alert: " + level, true);
        alertDialog.setLayout(new BorderLayout());
        
        // Create message label
        Label messageLabel = new Label(message, Label.CENTER);
        messageLabel.setForeground(getColorForLevel(level));
        
        // Add components to dialog
        alertDialog.add(messageLabel, BorderLayout.CENTER);
        
        Button okButton = new Button("OK");
        okButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                alertDialog.dispose();
            }
        });
        
        Panel buttonPanel = new Panel();
        buttonPanel.add(okButton);
        alertDialog.add(buttonPanel, BorderLayout.SOUTH);
        
        // Set dialog properties
        alertDialog.setSize(300, 150);
        alertDialog.setVisible(true);
    }
    
    /**
     * Get color for alert level
     * @param level Alert level
     * @return Color for the alert level
     */
    private Color getColorForLevel(AlertLevel level) {
        switch (level) {
            case CRITICAL:
                return Color.RED;
            case WARNING:
                return Color.YELLOW;
            case INFO:
            default:
                return Color.GREEN;
        }
    }
}

/**
 * Enum for alert levels
 */
enum AlertLevel {
    CRITICAL,
    WARNING,
    INFO
}