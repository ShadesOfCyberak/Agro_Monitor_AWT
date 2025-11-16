import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Visualizes data trends for temperature, humidity, and soil moisture
 */
public class DataVisualizer {
    private Canvas canvas;
    private List<Double> temperatureData;
    private List<Double> moistureData;
    private List<Double> humidityData;
    
    // Maximum number of data points to show
    private static final int MAX_DATA_POINTS = 24;
    
    public DataVisualizer() {
        canvas = new Canvas() {
            @Override
            public void paint(Graphics g) {
                drawGraph(g);
            }
        };
        
        // Initialize ArrayLists with proper capacity
        temperatureData = new ArrayList<>(MAX_DATA_POINTS);
        moistureData = new ArrayList<>(MAX_DATA_POINTS);
        humidityData = new ArrayList<>(MAX_DATA_POINTS);
        
        canvas.setBackground(Color.WHITE);
        canvas.setSize(800, 200);
    }
    
    /**
     * Add a new data point to the graphs
     * @param temperature Temperature in celsius
     * @param moisture Soil moisture percentage
     * @param humidity Humidity percentage
     */
    public void addDataPoint(double temperature, double moisture, double humidity) {
        try {
            // Ensure lists are initialized
            if (temperatureData == null) temperatureData = new ArrayList<>();
            if (moistureData == null) moistureData = new ArrayList<>();
            if (humidityData == null) humidityData = new ArrayList<>();
            
            temperatureData.add(temperature);
            moistureData.add(moisture);
            humidityData.add(humidity);
            
            // Limit data points to keep graph size manageable
            if (temperatureData.size() > MAX_DATA_POINTS) {
                temperatureData.remove(0);
                moistureData.remove(0);
                humidityData.remove(0);
            }
            
            // Trigger repaint if canvas exists
            if (canvas != null) {
                canvas.repaint();
            }
        } catch (Exception e) {
            System.err.println("Error adding data point: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Draw the graph on the canvas
     * @param g Graphics context
     */
    private void drawGraph(Graphics g) {
        int width = canvas.getWidth();
        int height = canvas.getHeight();
        
        // Clear the canvas
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);
        
        // Draw axes
        g.setColor(Color.BLACK);
        g.drawLine(50, height - 30, width - 50, height - 30); // X-axis
        g.drawLine(50, 30, 50, height - 30); // Y-axis
        
        // Draw axis labels
        g.drawString("Time", width / 2, height - 10);
        g.drawString("Values", 10, height / 2);
        
        // Draw legend
        g.setColor(Color.RED);
        g.fillRect(width - 120, 20, 10, 10);
        g.drawString("Temperature", width - 100, 30);
        
        g.setColor(Color.BLUE);
        g.fillRect(width - 120, 40, 10, 10);
        g.drawString("Soil Moisture", width - 100, 50);
        
        g.setColor(Color.GREEN);
        g.fillRect(width - 120, 60, 10, 10);
        g.drawString("Humidity", width - 100, 70);
        
        // Check if we have data to draw
        if (temperatureData.isEmpty()) {
            return;
        }
        
        // Calculate scaling factors
        int graphWidth = width - 100;
        int graphHeight = height - 60;
        int numPoints = temperatureData.size();
        
        double xStep = graphWidth / (double) (Math.max(1, numPoints - 1));
        
        // Find max values for scaling
        double maxTemp = getMaxValue(temperatureData);
        double maxMoisture = 100.0; // Moisture is always 0-100%
        double maxHumidity = 100.0; // Humidity is always 0-100%
        
        // Draw temperature graph
        drawLine(g, temperatureData, Color.RED, xStep, graphHeight, maxTemp, width, height);
        
        // Draw moisture graph
        drawLine(g, moistureData, Color.BLUE, xStep, graphHeight, maxMoisture, width, height);
        
        // Draw humidity graph
        drawLine(g, humidityData, Color.GREEN, xStep, graphHeight, maxHumidity, width, height);
    }
    
    /**
     * Draw a line graph for the given data
     * @param g Graphics context
     * @param data List of data points
     * @param color Line color
     * @param xStep Horizontal step size
     * @param graphHeight Height of graph area
     * @param maxValue Maximum value for scaling
     * @param width Canvas width
     * @param height Canvas height
     */
    private void drawLine(Graphics g, List<Double> data, Color color, double xStep, 
                         int graphHeight, double maxValue, int width, int height) {
        g.setColor(color);
        
        for (int i = 0; i < data.size() - 1; i++) {
            int x1 = 50 + (int) (i * xStep);
            int y1 = height - 30 - (int) ((data.get(i) / maxValue) * graphHeight);
            int x2 = 50 + (int) ((i + 1) * xStep);
            int y2 = height - 30 - (int) ((data.get(i + 1) / maxValue) * graphHeight);
            
            g.drawLine(x1, y1, x2, y2);
        }
        
        // Draw data points
        for (int i = 0; i < data.size(); i++) {
            int x = 50 + (int) (i * xStep);
            int y = height - 30 - (int) ((data.get(i) / maxValue) * graphHeight);
            g.fillOval(x - 3, y - 3, 6, 6);
        }
    }
    
    /**
     * Get the maximum value from a list of data points
     * @param data List of data points
     * @return Maximum value (with minimum of 1.0 to avoid division by zero)
     */
    private double getMaxValue(List<Double> data) {
        double max = 1.0; // Default minimum to avoid division by zero
        
        for (Double value : data) {
            max = Math.max(max, value);
        }
        
        return max;
    }
    
    /**
     * Get the canvas for adding to a container
     * @return Canvas component
     */
    public Canvas getCanvas() {
        return canvas;
    }
}