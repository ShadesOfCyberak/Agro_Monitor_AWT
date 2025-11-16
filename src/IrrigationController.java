import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Random;

/**
 * Controls irrigation system based on soil moisture and rainfall data
 */
public class IrrigationController {
    private boolean irrigationOn;
    private int soilMoisture;
    private Random random;
    private boolean demoMode = false;
    
    // Threshold values (can be updated from settings)
    private int soilMoistureThreshold = 30;
    private int rainfallThreshold = 50;
    
    public IrrigationController() {
        irrigationOn = false;
        random = new Random();
        // Simulate initial soil moisture between 20% and 80%
        soilMoisture = 20 + random.nextInt(61);
        
        // Load thresholds from settings
        try {
            loadThresholds();
        } catch (Exception e) {
            System.err.println("Failed to load thresholds, using defaults: " + e.getMessage());
            demoMode = true;
        }
    }
    
    /**
     * Load threshold values from settings database
     */
    private void loadThresholds() {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT setting_name, setting_value FROM settings WHERE setting_name IN (?, ?)")) {
            
            stmt.setString(1, "soil_moisture_threshold");
            stmt.setString(2, "rainfall_threshold");
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                String settingName = rs.getString("setting_name");
                String settingValue = rs.getString("setting_value");
                
                if ("soil_moisture_threshold".equals(settingName)) {
                    soilMoistureThreshold = Integer.parseInt(settingValue);
                } else if ("rainfall_threshold".equals(settingName)) {
                    rainfallThreshold = Integer.parseInt(settingValue);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error loading thresholds: " + e.getMessage());
            // Continue with default values in demo mode
        } catch (Exception e) {
            System.err.println("Unexpected error when loading thresholds: " + e.getMessage());
            // Continue with default values
        }
    }
    
    /**
     * Update the irrigation status based on soil moisture and rainfall forecast
     * @param currentSoilMoisture Current soil moisture percentage
     * @param rainfallProbability Rainfall probability percentage
     * @return true if irrigation is turned on, false otherwise
     */
    public boolean updateIrrigationStatus(int currentSoilMoisture, double rainfallProbability) {
        this.soilMoisture = currentSoilMoisture;
        
        // Decision logic: Turn on irrigation if soil moisture is below threshold and 
        // rainfall probability is less than threshold
        if (soilMoisture < soilMoistureThreshold && rainfallProbability < rainfallThreshold) {
            irrigationOn = true;
        } else {
            irrigationOn = false;
        }
        
        // Simulate effect of irrigation on soil moisture
        if (irrigationOn) {
            // Soil moisture increases when irrigation is on
            soilMoisture += 1 + random.nextInt(2);
            // Cap at 100%
            soilMoisture = Math.min(soilMoisture, 100);
        } else {
            // Soil moisture naturally decreases over time
            soilMoisture -= random.nextInt(2);
            // Floor at 0%
            soilMoisture = Math.max(soilMoisture, 0);
        }
        
        return irrigationOn;
    }
    
    /**
     * Manually control irrigation
     * @param turnOn true to turn on irrigation, false to turn it off
     */
    public void manualControl(boolean turnOn) {
        irrigationOn = turnOn;
    }
    
    /**
     * Get the current soil moisture level
     * @return Current soil moisture percentage
     */
    public int getSoilMoisture() {
        return soilMoisture;
    }
    
    /**
     * Check if irrigation is currently on
     * @return true if irrigation is on, false otherwise
     */
    public boolean isIrrigationOn() {
        return irrigationOn;
    }
    
    /**
     * Set soil moisture threshold
     * @param threshold New threshold value
     */
    public void setSoilMoistureThreshold(int threshold) {
        this.soilMoistureThreshold = threshold;
        saveThreshold("soil_moisture_threshold", String.valueOf(threshold));
    }
    
    /**
     * Set rainfall threshold
     * @param threshold New threshold value
     */
    public void setRainfallThreshold(int threshold) {
        this.rainfallThreshold = threshold;
        saveThreshold("rainfall_threshold", String.valueOf(threshold));
    }
    
    /**
     * Save threshold values to settings database
     * @param settingName The name of the setting
     * @param settingValue The value to save
     */
    private void saveThreshold(String settingName, String settingValue) {
        if (demoMode) {
            System.out.println("Running in demo mode: threshold " + settingName + " updated to " + settingValue + " (not saved to database)");
            return;
        }
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "UPDATE settings SET setting_value = ? WHERE setting_name = ?")) {
            
            if (conn == null) {
                System.out.println("Database connection not available, running in demo mode");
                demoMode = true;
                return;
            }
            
            stmt.setString(1, settingValue);
            stmt.setString(2, settingName);
            stmt.executeUpdate();
            
        } catch (SQLException e) {
            System.err.println("Error saving threshold: " + e.getMessage());
            demoMode = true;
        } catch (Exception e) {
            System.err.println("Unexpected error saving threshold: " + e.getMessage());
            demoMode = true;
        }
    }
}