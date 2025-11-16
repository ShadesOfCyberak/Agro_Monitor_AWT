import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Fetches weather data from Open-Meteo API
 */
public class WeatherFetcher {
    // Open-Meteo API URL (free, no authentication required)
    private static final String API_URL = "https://api.open-meteo.com/v1/forecast?latitude=11.274188&longitude=77.604938&current_weather=true&hourly=temperature_2m,relative_humidity_2m,precipitation";
    
    private double latitude = 11.274188;  // Default latitude
    private double longitude = 77.604938; // Default longitude

    /**
     * Fetch current weather data from Open-Meteo API
     * @return WeatherData object containing temperature, humidity, and rainfall data
     * @throws IOException if connection or data parsing fails
     */
    public WeatherData fetchCurrentWeather() throws IOException {
        java.net.URI uri = java.net.URI.create(API_URL);
        URL url = uri.toURL();
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        
        int responseCode = connection.getResponseCode();
        if (responseCode != 200) {
            throw new IOException("API request failed with response code: " + responseCode);
        }
        
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
            
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            
            return parseWeatherData(response.toString());
        }
    }
    
    /**
     * Parse the JSON response from Open-Meteo API
     * Using simple regex pattern matching to avoid external JSON library dependencies
     * In a production environment, a proper JSON parser like org.json or Jackson would be better
     */
    private WeatherData parseWeatherData(String jsonResponse) {
        double temperature = extractDoubleValue(jsonResponse, "temperature\":(\\d+\\.?\\d*)");
        
        // Get current hour to find humidity and rainfall from hourly data
        int currentHour = java.time.LocalTime.now().getHour();
        
        // Extract the humidity and rainfall arrays
        String humidityArray = extractStringValue(jsonResponse, "relative_humidity_2m\":\\[(.*?)\\]");
        String rainfallArray = extractStringValue(jsonResponse, "precipitation\":\\[(.*?)\\]");
        
        // Split the arrays and get the current hour's values
        String[] humidityValues = humidityArray.split(",");
        String[] rainfallValues = rainfallArray.split(",");
        
        double humidity = 0;
        double rainfall = 0;
        
        if (humidityValues.length > currentHour) {
            humidity = Double.parseDouble(humidityValues[currentHour]);
        }
        
        if (rainfallValues.length > currentHour) {
            rainfall = Double.parseDouble(rainfallValues[currentHour]);
        }
        
        return new WeatherData(temperature, humidity, rainfall);
    }
    
    /**
     * Extract a double value from a JSON string using regex
     * @param json The JSON string
     * @param pattern The regex pattern to match
     * @return The extracted double value
     */
    private double extractDoubleValue(String json, String pattern) {
        Pattern p = Pattern.compile(pattern);
        Matcher m = p.matcher(json);
        if (m.find()) {
            return Double.parseDouble(m.group(1));
        }
        return 0.0; // Default value if not found
    }
    
    /**
     * Extract a string value from a JSON string using regex
     * @param json The JSON string
     * @param pattern The regex pattern to match
     * @return The extracted string value
     */
    private String extractStringValue(String json, String pattern) {
        Pattern p = Pattern.compile(pattern);
        Matcher m = p.matcher(json);
        if (m.find()) {
            return m.group(1);
        }
        return ""; // Default value if not found
    }
    
    /**
     * Update the coordinates for the weather API
     * @param latitude The latitude
     * @param longitude The longitude
     */
    public void setCoordinates(double latitude, double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
    }
}

/**
 * Data class to hold weather information
 */
class WeatherData {
    private double temperature;
    private double humidity;
    private double rainfall;
    
    public WeatherData(double temperature, double humidity, double rainfall) {
        this.temperature = temperature;
        this.humidity = humidity;
        this.rainfall = rainfall;
    }
    
    public double getTemperature() {
        return temperature;
    }
    
    public double getHumidity() {
        return humidity;
    }
    
    public double getRainfall() {
        return rainfall;
    }
}