import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Generates reports summarizing current readings, irrigation status, and recent alerts
 */
public class ReportGenerator {
    
    private String reportDirectory;
    
    public ReportGenerator() {
        // Default report directory is user's home directory
        reportDirectory = System.getProperty("user.home") + File.separator + "agro_reports";
        
        // Create directory if it doesn't exist
        File dir = new File(reportDirectory);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }
    
    /**
     * Generate a daily report with current sensor readings and status
     * @return Path to the generated report file
     */
    public String generateDailyReport() {
        LocalDateTime now = LocalDateTime.now();
        String timestamp = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
        String filename = "daily_report_" + timestamp + ".txt";
        String filePath = reportDirectory + File.separator + filename;
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            // Write report header
            writer.write("========================================\n");
            writer.write("   AGRICULTURAL MONITORING SYSTEM\n");
            writer.write("            DAILY REPORT\n");
            writer.write("========================================\n\n");
            writer.write("Generated: " + now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + "\n\n");
            
            // Write weather data
            writer.write("WEATHER CONDITIONS:\n");
            writer.write("------------------\n");
            
            try {
                WeatherFetcher weatherFetcher = new WeatherFetcher();
                WeatherData weather = weatherFetcher.fetchCurrentWeather();
                
                writer.write("Temperature: " + weather.getTemperature() + "°C\n");
                writer.write("Humidity: " + weather.getHumidity() + "%\n");
                writer.write("Rainfall: " + weather.getRainfall() + " mm\n\n");
            } catch (IOException e) {
                writer.write("Weather data unavailable: " + e.getMessage() + "\n\n");
            }
            
            // Write farm sensors data
            writer.write("FARM SENSORS:\n");
            writer.write("------------\n");
            
            IrrigationController irrigationController = new IrrigationController();
            int soilMoisture = irrigationController.getSoilMoisture();
            boolean irrigationStatus = irrigationController.isIrrigationOn();
            
            writer.write("Soil Moisture: " + soilMoisture + "%\n");
            writer.write("Irrigation System: " + (irrigationStatus ? "ON" : "OFF") + "\n\n");
            
            // Write crop summary
            writer.write("CROP SUMMARY:\n");
            writer.write("------------\n");
            
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(
                         "SELECT COUNT(*) as total_crops, SUM(area) as total_area FROM crops")) {
                
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    int totalCrops = rs.getInt("total_crops");
                    double totalArea = rs.getDouble("total_area");
                    
                    writer.write("Total Crops: " + totalCrops + "\n");
                    writer.write("Total Area: " + totalArea + " hectares\n\n");
                }
                
                // List all crops
                writer.write("CROP DETAILS:\n");
                try (PreparedStatement cropStmt = conn.prepareStatement(
                        "SELECT * FROM crops ORDER BY id")) {
                    
                    ResultSet cropRs = cropStmt.executeQuery();
                    while (cropRs.next()) {
                        writer.write(String.format("- %s: %.2f hectares, %s, Irrigation Needed: %s\n",
                                cropRs.getString("crop_name"),
                                cropRs.getDouble("area"),
                                cropRs.getString("soil_type"),
                                cropRs.getBoolean("irrigation_needed") ? "Yes" : "No"));
                    }
                }
                
                writer.write("\n");
                
            } catch (SQLException e) {
                writer.write("Database connection error: " + e.getMessage() + "\n\n");
            }
            
            // Write recent alerts
            writer.write("RECENT ALERTS (Last 24 hours):\n");
            writer.write("----------------------------\n");
            
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(
                         "SELECT * FROM alerts WHERE time >= NOW() - INTERVAL '24 hours' ORDER BY time DESC")) {
                
                ResultSet rs = stmt.executeQuery();
                boolean hasAlerts = false;
                
                while (rs.next()) {
                    hasAlerts = true;
                    String alertTime = rs.getString("time");
                    String message = rs.getString("message");
                    String level = rs.getString("level");
                    
                    writer.write(String.format("[%s] %s - %s\n", level, alertTime, message));
                }
                
                if (!hasAlerts) {
                    writer.write("No alerts in the last 24 hours.\n");
                }
                
            } catch (SQLException e) {
                writer.write("Could not retrieve alerts: " + e.getMessage() + "\n");
            }
            
            // Write footer
            writer.write("\n========================================\n");
            writer.write("End of Report\n");
            
            System.out.println("Report generated successfully: " + filePath);
            return filePath;
            
        } catch (IOException e) {
            System.err.println("Error generating report: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Set the directory where reports should be saved
     * @param directory The directory path
     */
    public void setReportDirectory(String directory) {
        this.reportDirectory = directory;
        
        // Create directory if it doesn't exist
        File dir = new File(reportDirectory);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }
}