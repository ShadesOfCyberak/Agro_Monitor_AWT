import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Settings window for configuring thresholds and application preferences
 */
public class SettingsWindow extends Frame {
    private Map<String, TextField> settingsFields;
    private Button saveButton, cancelButton;
    
    public SettingsWindow() {
        // Initialize the frame
        setTitle("Settings");
        setSize(400, 300);
        setLayout(new BorderLayout());
        
        // Initialize components
        initializeComponents();
        loadSettings();
        
        // Add window listener for closing
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                dispose();
            }
        });
        
        // Make the frame visible
        setVisible(true);
    }
    
    private void initializeComponents() {
        // Title panel
        Panel titlePanel = new Panel();
        Label titleLabel = new Label("System Settings", Label.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);
        
        // Settings panel
        Panel settingsPanel = new Panel(new GridLayout(0, 2, 10, 10));
        
        // Create a map to store settings fields
        settingsFields = new HashMap<>();
        
        // Add settings fields
        addSettingField(settingsPanel, "Soil Moisture Threshold (%)", "soil_moisture_threshold");
        addSettingField(settingsPanel, "Temperature Threshold (°C)", "temperature_threshold");
        addSettingField(settingsPanel, "Rainfall Threshold (%)", "rainfall_threshold");
        
        // Add settings panel to frame
        add(settingsPanel, BorderLayout.CENTER);
        
        // Button panel
        Panel buttonPanel = new Panel();
        saveButton = new Button("Save Settings");
        cancelButton = new Button("Cancel");
        
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveSettings();
            }
        });
        
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void addSettingField(Panel panel, String label, String settingName) {
        panel.add(new Label(label));
        TextField field = new TextField(10);
        panel.add(field);
        settingsFields.put(settingName, field);
    }
    
    private void loadSettings() {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT setting_name, setting_value FROM settings")) {
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                String settingName = rs.getString("setting_name");
                String settingValue = rs.getString("setting_value");
                
                TextField field = settingsFields.get(settingName);
                if (field != null) {
                    field.setText(settingValue);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error loading settings: " + e.getMessage());
            showErrorDialog("Database Error", "Failed to load settings: " + e.getMessage());
        }
    }
    
    private void saveSettings() {
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement(
                    "UPDATE settings SET setting_value = ? WHERE setting_name = ?");
            
            for (Map.Entry<String, TextField> entry : settingsFields.entrySet()) {
                String settingName = entry.getKey();
                String settingValue = entry.getValue().getText();
                
                // Validate input as number
                try {
                    Integer.parseInt(settingValue);
                } catch (NumberFormatException e) {
                    showErrorDialog("Input Error", "Value for " + settingName + " must be a number.");
                    return;
                }
                
                stmt.setString(1, settingValue);
                stmt.setString(2, settingName);
                stmt.executeUpdate();
            }
            
            showInfoDialog("Success", "Settings saved successfully!");
            dispose();
            
        } catch (SQLException e) {
            System.err.println("Error saving settings: " + e.getMessage());
            showErrorDialog("Database Error", "Failed to save settings: " + e.getMessage());
        }
    }
    
    private void showErrorDialog(String title, String message) {
        Dialog dialog = new Dialog(this, title, true);
        dialog.setLayout(new BorderLayout());
        dialog.add(new Label(message), BorderLayout.CENTER);
        
        Button okButton = new Button("OK");
        okButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });
        
        Panel buttonPanel = new Panel();
        buttonPanel.add(okButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.setSize(300, 150);
        dialog.setVisible(true);
    }
    
    private void showInfoDialog(String title, String message) {
        Dialog dialog = new Dialog(this, title, true);
        dialog.setLayout(new BorderLayout());
        dialog.add(new Label(message), BorderLayout.CENTER);
        
        Button okButton = new Button("OK");
        okButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });
        
        Panel buttonPanel = new Panel();
        buttonPanel.add(okButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.setSize(300, 150);
        dialog.setVisible(true);
    }
}