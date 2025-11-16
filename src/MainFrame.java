import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Timer;
import java.util.TimerTask;

/**
 * Main dashboard for the Agricultural Monitoring System
 * Displays weather data and sensor overview
 */
public class MainFrame extends Frame {
    // UI components
    private Label titleLabel;
    private Panel weatherPanel;
    private Panel sensorPanel;
    private Panel navigationPanel;
    
    // Weather data components
    private Label temperatureLabel;
    private Label humidityLabel;
    private Label rainfallLabel;
    
    // Sensor data components
    private Label soilMoistureLabel;
    private Label lightIntensityLabel;
    private Label irrigationStatusLabel;
    
    // Metrics components
    private Label totalCropsMetricLabel;
    private Label activeAlertsMetricLabel;
    private Label systemHealthMetricLabel;
    private Label lastUpdateMetricLabel;
    
    // Data handlers
    private WeatherFetcher weatherFetcher;
    private IrrigationController irrigationController;
    private AlertManager alertManager;
    private DataVisualizer dataVisualizer;
    
    // Update timer
    private Timer updateTimer;
    
    public MainFrame() {
        // Initialize the frame with enterprise styling
        setTitle("Agricultural Monitoring System");
        setSize(1200, 800);
        setLayout(new BorderLayout());
        
        // Set professional look
        setBackground(new Color(245, 245, 245)); // Light gray background
        
        // Initialize data handlers first
        weatherFetcher = new WeatherFetcher();
        irrigationController = new IrrigationController();
        alertManager = new AlertManager();
        dataVisualizer = new DataVisualizer();
        
        // Initialize UI components
        initializeComponents();
        
        // Add window listener for closing
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                dispose();
                System.exit(0);
            }
        });
        
        // Set up update timer (update every 5 minutes)
        updateTimer = new Timer();
        updateTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                updateDashboard();
            }
        }, 0, 5 * 60 * 1000);
        
        // Initial update
        updateDashboard();
        
        // Update visualization panel with the canvas
        updateVisualizationPanel();
        
        // Center window on screen
        setLocationRelativeTo(null);
        
        // Make the frame visible
        setVisible(true);
    }
    
    private void initializeComponents() {
        // Enhanced header with professional styling
        Panel headerPanel = new Panel(new BorderLayout());
        headerPanel.setBackground(new Color(34, 45, 65)); // Dark blue professional color
        headerPanel.setForeground(Color.WHITE);
        
        // Main title with enhanced styling
        Panel titleContainer = new Panel(new BorderLayout());
        titleContainer.setBackground(new Color(34, 45, 65));
        
        titleLabel = new Label("AGRICULTURAL MONITORING SYSTEM", Label.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        titleContainer.add(titleLabel, BorderLayout.CENTER);
        
        // Subtitle with enterprise branding
        Label subtitleLabel = new Label("AK Farm Management Platform", Label.CENTER);
        subtitleLabel.setFont(new Font("Arial", Font.ITALIC, 16));
        subtitleLabel.setForeground(new Color(200, 200, 200));
        titleContainer.add(subtitleLabel, BorderLayout.SOUTH);
        
        headerPanel.add(titleContainer, BorderLayout.CENTER);
        
        // Enhanced location panel with professional styling
        Panel locationContainer = new Panel(new BorderLayout());
        locationContainer.setBackground(new Color(52, 73, 94)); // Slightly lighter blue
        
        Panel locationPanel = new Panel();
        locationPanel.setBackground(new Color(52, 73, 94));
        Label locationIcon = new Label("📍", Label.CENTER);
        locationIcon.setFont(new Font("Arial", Font.PLAIN, 18));
        locationIcon.setForeground(Color.WHITE);
        
        Label locationLabel = new Label("Perundurai, Tamil Nadu, India", Label.CENTER);
        locationLabel.setFont(new Font("Arial", Font.BOLD, 14));
        locationLabel.setForeground(Color.WHITE);
        
        // Status indicator
        Label statusLabel = new Label("● ONLINE", Label.CENTER);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 12));
        statusLabel.setForeground(new Color(46, 204, 113)); // Green color for online status
        
        locationPanel.add(locationIcon);
        locationPanel.add(locationLabel);
        locationPanel.add(new Label("  |  "));
        locationPanel.add(statusLabel);
        
        locationContainer.add(locationPanel, BorderLayout.CENTER);
        headerPanel.add(locationContainer, BorderLayout.SOUTH);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // Professional main content area
        Panel mainContainer = new Panel(new BorderLayout());
        mainContainer.setBackground(new Color(245, 245, 245));
        
        // Top metrics bar
        Panel metricsBar = createMetricsBar();
        mainContainer.add(metricsBar, BorderLayout.NORTH);
        
        // Center panel with professional card-style layout
        Panel centerPanel = new Panel(new GridLayout(1, 3, 20, 20));
        centerPanel.setBackground(new Color(245, 245, 245));
        
        // Weather panel with professional card styling
        weatherPanel = createProfessionalCard("WEATHER CONDITIONS", new Color(52, 152, 219));
        weatherPanel.setLayout(new BorderLayout());
        
        // Weather content panel
        Panel weatherContentPanel = new Panel(new GridLayout(4, 1, 5, 5));
        weatherContentPanel.setBackground(Color.WHITE);
        
        Label weatherTitle = new Label("Weather Monitoring", Label.CENTER);
        weatherTitle.setFont(new Font("Arial", Font.BOLD, 14));
        weatherTitle.setForeground(new Color(52, 152, 219));
        weatherContentPanel.add(weatherTitle);
        
        temperatureLabel = new Label("Temperature: --°C");
        temperatureLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        weatherContentPanel.add(temperatureLabel);
        
        humidityLabel = new Label("Humidity: --%");
        humidityLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        weatherContentPanel.add(humidityLabel);
        
        rainfallLabel = new Label("Rainfall: -- mm");
        rainfallLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        weatherContentPanel.add(rainfallLabel);
        
        weatherPanel.add(weatherContentPanel, BorderLayout.CENTER);
        
        // Weather refresh button panel
        Panel weatherButtonPanel = new Panel(new FlowLayout(FlowLayout.CENTER));
        weatherButtonPanel.setBackground(Color.WHITE);
        
        Button refreshWeatherButton = createProfessionalButton("🔄 Refresh", new Color(52, 152, 219));
        refreshWeatherButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshWeatherData();
            }
        });
        
        weatherButtonPanel.add(refreshWeatherButton);
        weatherPanel.add(weatherButtonPanel, BorderLayout.SOUTH);
        
        // Sensor panel with professional card styling
        sensorPanel = createProfessionalCard("SENSOR DATA", new Color(46, 204, 113));
        sensorPanel.setLayout(new BorderLayout());

        // Sensor content panel
        Panel sensorContentPanel = new Panel(new GridLayout(4, 1, 5, 5));
        sensorContentPanel.setBackground(Color.WHITE);
        
        Label sensorTitle = new Label("Farm Sensors", Label.CENTER);
        sensorTitle.setFont(new Font("Arial", Font.BOLD, 14));
        sensorTitle.setForeground(new Color(46, 204, 113));
        sensorContentPanel.add(sensorTitle);
        
        soilMoistureLabel = new Label("Soil Moisture: --%");
        soilMoistureLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        sensorContentPanel.add(soilMoistureLabel);
        
        lightIntensityLabel = new Label("Light Intensity: -- lux");
        lightIntensityLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        sensorContentPanel.add(lightIntensityLabel);
        
        irrigationStatusLabel = new Label("Irrigation: OFF");
        irrigationStatusLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        sensorContentPanel.add(irrigationStatusLabel);

        sensorPanel.add(sensorContentPanel, BorderLayout.CENTER);
        
        // Crops panel with professional card styling
        Panel cropsPanel = createProfessionalCard("CROP MANAGEMENT", new Color(230, 126, 34));
        cropsPanel.setLayout(new BorderLayout());
        
        Label cropsTitle = new Label("Active Crops", Label.CENTER);
        cropsTitle.setFont(new Font("Arial", Font.BOLD, 14));
        cropsTitle.setForeground(new Color(230, 126, 34));
        
        java.awt.List cropsList = new java.awt.List(6);
        cropsList.setFont(new Font("Arial", Font.PLAIN, 11));
        loadCropsForDashboard(cropsList);
        
        Button refreshCropsButton = createProfessionalButton("Refresh", new Color(149, 165, 166));
        refreshCropsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadCropsForDashboard(cropsList);
            }
        });
        
        Panel cropsHeaderPanel = new Panel(new BorderLayout());
        cropsHeaderPanel.setBackground(Color.WHITE);
        cropsHeaderPanel.add(cropsTitle, BorderLayout.CENTER);
        cropsHeaderPanel.add(refreshCropsButton, BorderLayout.EAST);
        
        cropsPanel.add(cropsHeaderPanel, BorderLayout.NORTH);
        cropsPanel.add(cropsList, BorderLayout.CENTER);
        
        Button manageCropsButton = createProfessionalButton("Manage Crops", new Color(230, 126, 34));
        Button viewHarvestsButton = createProfessionalButton("View Harvests", new Color(155, 89, 182));
        
        manageCropsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openCropManagement();
            }
        });
        
        viewHarvestsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new HarvestViewer(MainFrame.this);
            }
        });
        
        Panel cropsButtonPanel = new Panel(new GridLayout(2, 1, 5, 5));
        cropsButtonPanel.setBackground(Color.WHITE);
        cropsButtonPanel.add(manageCropsButton);
        cropsButtonPanel.add(viewHarvestsButton);
        cropsPanel.add(cropsButtonPanel, BorderLayout.SOUTH);
        
        centerPanel.add(weatherPanel);
        centerPanel.add(sensorPanel);
        centerPanel.add(cropsPanel);
        
        // Add padding around center panel
        Panel paddedCenter = new Panel(new BorderLayout());
        paddedCenter.setBackground(new Color(245, 245, 245));
        paddedCenter.add(new Label("   "), BorderLayout.NORTH);
        paddedCenter.add(new Label("   "), BorderLayout.SOUTH);
        paddedCenter.add(new Label("   "), BorderLayout.EAST);
        paddedCenter.add(new Label("   "), BorderLayout.WEST);
        paddedCenter.add(centerPanel, BorderLayout.CENTER);
        
        mainContainer.add(paddedCenter, BorderLayout.CENTER);
        add(mainContainer, BorderLayout.CENTER);
        
        // Create an empty panel for visualization (will be replaced later)
        Panel visualizationPanel = new Panel();
        visualizationPanel.setBackground(Color.WHITE);
        visualizationPanel.setSize(800, 200);
        add(visualizationPanel, BorderLayout.SOUTH);
        
        // Professional navigation panel
        navigationPanel = new Panel(new GridLayout(1, 4, 10, 0));
        navigationPanel.setBackground(new Color(44, 62, 80));
        
        Button cropManagementButton = createProfessionalNavButton("🌾 Crop Management", new Color(46, 204, 113));
        Button settingsButton = createProfessionalNavButton("⚙️ Settings", new Color(52, 152, 219));
        Button reportButton = createProfessionalNavButton("📊 Reports", new Color(155, 89, 182));
        Button aboutButton = createProfessionalNavButton("ℹ️ About", new Color(149, 165, 166));
        
        cropManagementButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openCropManagement();
            }
        });
        settingsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openSettings();
            }
        });
        reportButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                generateReport();
            }
        });
        aboutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openAbout();
            }
        });
        
        navigationPanel.add(cropManagementButton);
        navigationPanel.add(settingsButton);
        navigationPanel.add(reportButton);
        navigationPanel.add(aboutButton);
        
        add(navigationPanel, BorderLayout.SOUTH);
    }
    
    /**
     * Create a professional card-style panel
     */
    private Panel createProfessionalCard(String title, Color accentColor) {
        Panel card = new Panel(new BorderLayout());
        card.setBackground(Color.WHITE);
        
        // Add subtle border effect with colored top bar
        Panel topBar = new Panel();
        topBar.setBackground(accentColor);
        topBar.setSize(0, 3);
        card.add(topBar, BorderLayout.NORTH);
        
        return card;
    }
    
    /**
     * Create a professional styled button
     */
    private Button createProfessionalButton(String text, Color backgroundColor) {
        Button button = new Button(text);
        button.setBackground(backgroundColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 11));
        return button;
    }
    
    /**
     * Create metrics bar showing key performance indicators
     */
    private Panel createMetricsBar() {
        Panel metricsBar = new Panel(new GridLayout(1, 4, 10, 0));
        metricsBar.setBackground(Color.WHITE);
        
        // Get initial metrics data
        int totalCrops = getTotalCropsCount();
        int activeAlerts = getActiveAlertsCount();
        
        // Total Crops metric
        Panel totalCropsMetric = createMetricCard("Total Crops", String.valueOf(totalCrops), new Color(52, 152, 219));
        
        // Active Alerts metric
        Panel alertsMetric = createMetricCard("Active Alerts", String.valueOf(activeAlerts), new Color(231, 76, 60));
        
        // System Health metric
        Panel healthMetric = createMetricCard("System Health", "100%", new Color(46, 204, 113));
        
        // Last Update metric
        Panel updateMetric = createMetricCard("Last Update", "Now", new Color(149, 165, 166));
        
        // Store references to the value labels for updates
        totalCropsMetricLabel = getMetricValueLabel(totalCropsMetric);
        activeAlertsMetricLabel = getMetricValueLabel(alertsMetric);
        systemHealthMetricLabel = getMetricValueLabel(healthMetric);
        lastUpdateMetricLabel = getMetricValueLabel(updateMetric);
        
        metricsBar.add(totalCropsMetric);
        metricsBar.add(alertsMetric);
        metricsBar.add(healthMetric);
        metricsBar.add(updateMetric);
        
        return metricsBar;
    }
    
    /**
     * Create individual metric card
     */
    private Panel createMetricCard(String label, String value, Color color) {
        Panel card = new Panel(new BorderLayout());
        card.setBackground(Color.WHITE);
        
        Label valueLabel = new Label(value, Label.CENTER);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 20));
        valueLabel.setForeground(color);
        
        Label labelText = new Label(label, Label.CENTER);
        labelText.setFont(new Font("Arial", Font.PLAIN, 11));
        labelText.setForeground(new Color(127, 140, 141));
        
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(labelText, BorderLayout.SOUTH);
        
        return card;
    }
    
    /**
     * Get the value label from a metric card panel
     */
    private Label getMetricValueLabel(Panel metricCard) {
        for (Component comp : metricCard.getComponents()) {
            if (comp instanceof Label) {
                Label label = (Label) comp;
                // The value label is the one with large font
                if (label.getFont().getSize() == 20) {
                    return label;
                }
            }
        }
        return null;
    }
    
    /**
     * Get total count of crops from database
     */
    private int getTotalCropsCount() {
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                // Demo mode - return demo count
                return 3;
            }
            
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM crops")) {
                
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting crops count: " + e.getMessage());
        }
        return 0;
    }
    
    /**
     * Get count of active alerts
     */
    private int getActiveAlertsCount() {
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                // Demo mode - return demo count
                return 1;
            }
            
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM alerts WHERE level IN ('WARNING', 'CRITICAL')")) {
                
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting alerts count: " + e.getMessage());
        }
        return 0;
    }
    
    /**
     * Update the metrics bar with current data
     */
    private void updateMetrics() {
        if (totalCropsMetricLabel != null) {
            int totalCrops = getTotalCropsCount();
            totalCropsMetricLabel.setText(String.valueOf(totalCrops));
        }
        
        if (activeAlertsMetricLabel != null) {
            int activeAlerts = getActiveAlertsCount();
            activeAlertsMetricLabel.setText(String.valueOf(activeAlerts));
        }
        
        if (lastUpdateMetricLabel != null) {
            // Update the timestamp
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("HH:mm");
            lastUpdateMetricLabel.setText(sdf.format(new java.util.Date()));
        }
    }
    
    /**
     * Create professional navigation button
     */
    private Button createProfessionalNavButton(String text, Color backgroundColor) {
        Button button = new Button(text);
        button.setBackground(backgroundColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        return button;
    }
    
    /**
     * Updates the visualization panel with the canvas from dataVisualizer
     */
    private void updateVisualizationPanel() {
        if (dataVisualizer != null) {
            // Get the visualization canvas
            Canvas visualizationCanvas = dataVisualizer.getCanvas();
            if (visualizationCanvas != null) {
                // Remove the placeholder panel
                remove(getComponent(2)); // BorderLayout.SOUTH component
                
                // Add the actual visualization canvas
                visualizationCanvas.setSize(800, 200);
                add(visualizationCanvas, BorderLayout.SOUTH);
                
                // Refresh the layout
                validate();
            }
        }
    }
    
    /**
     * Load crops data for dashboard display
     * @param cropsList The List component to populate with crop data
     */
    private void loadCropsForDashboard(java.awt.List cropsList) {
        if (cropsList == null) return;
        
        cropsList.removeAll();
        
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                // In demo mode
                cropsList.add("Demo Mode: Sample Wheat - 5.00 ha - Ready");
                cropsList.add("Demo Mode: Sample Corn - 3.50 ha - Growing");
                cropsList.add("Demo Mode: Sample Soybeans - 2.75 ha - Growing");
                return;
            }
            
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(
                        "SELECT crop_name, area, status FROM crops ORDER BY status, crop_name")) {
                
                while (rs.next()) {
                    String cropName = rs.getString("crop_name");
                    double area = rs.getDouble("area");
                    String status = rs.getString("status");
                    
                    String listItem = String.format("%s - %.2f ha - %s", 
                                                  cropName, area, 
                                                  status.substring(0, 1).toUpperCase() + status.substring(1));
                    cropsList.add(listItem);
                }
                
                // Add a message if no crops
                if (cropsList.getItemCount() == 0) {
                    cropsList.add("No crops found. Click 'Manage Crops' to add crops.");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading crops for dashboard: " + e.getMessage());
            cropsList.add("Error loading crops: " + e.getMessage());
        }
    }

    /**
     * Refresh weather data manually
     */
    private void refreshWeatherData() {
        try {
            // Show loading state
            temperatureLabel.setText("🌡️ Temperature: Loading...");
            humidityLabel.setText("💧 Humidity: Loading...");
            rainfallLabel.setText("🌧️ Rainfall: Loading...");
            
            // Fetch fresh weather data
            WeatherData weatherData = weatherFetcher.fetchCurrentWeather();
            
            // Update weather labels with professional styling
            temperatureLabel.setText("🌡️ Temperature: " + weatherData.getTemperature() + "°C");
            temperatureLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            
            humidityLabel.setText("💧 Humidity: " + weatherData.getHumidity() + "%");
            humidityLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            
            rainfallLabel.setText("🌧️ Rainfall: " + weatherData.getRainfall() + " mm");
            rainfallLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            
            // Update the last update time in metrics
            updateMetrics();
            
            // Show success message
            showWeatherRefreshMessage("✅ Weather data refreshed successfully!");
            
        } catch (Exception e) {
            System.err.println("Error refreshing weather data: " + e.getMessage());
            
            // Show error state
            temperatureLabel.setText("🌡️ Temperature: Error");
            humidityLabel.setText("💧 Humidity: Error");
            rainfallLabel.setText("🌧️ Rainfall: Error");
            
            // Show error message
            showWeatherRefreshMessage("❌ Failed to refresh weather data");
        }
    }
    
    /**
     * Show weather refresh status message
     */
    private void showWeatherRefreshMessage(String message) {
        // Create a temporary status label
        Label statusLabel = new Label(message, Label.CENTER);
        statusLabel.setFont(new Font("Arial", Font.ITALIC, 10));
        statusLabel.setForeground(message.startsWith("✅") ? 
            new Color(46, 204, 113) : new Color(231, 76, 60));
        
        // Find the weather button panel and temporarily show status
        for (Component comp : weatherPanel.getComponents()) {
            if (comp instanceof Panel) {
                Panel panel = (Panel) comp;
                if (panel.getLayout() instanceof FlowLayout) {
                    // This is likely the button panel
                    panel.removeAll();
                    panel.add(statusLabel);
                    panel.validate();
                    panel.repaint();
                    
                    // Restore the refresh button after 2 seconds
                    Timer statusTimer = new Timer();
                    statusTimer.schedule(new TimerTask() {
                        @Override
                        public void run() {
                            panel.removeAll();
                            Button refreshWeatherButton = createProfessionalButton("🔄 Refresh", new Color(52, 152, 219));
                            refreshWeatherButton.addActionListener(new ActionListener() {
                                @Override
                                public void actionPerformed(ActionEvent e) {
                                    refreshWeatherData();
                                }
                            });
                            panel.add(refreshWeatherButton);
                            panel.validate();
                            panel.repaint();
                        }
                    }, 2000);
                    break;
                }
            }
        }
    }

    private void updateDashboard() {
        try {
            // Fetch weather data
            WeatherData weatherData = weatherFetcher.fetchCurrentWeather();
            
            // Update weather labels with professional styling
            temperatureLabel.setText("🌡️ Temperature: " + weatherData.getTemperature() + "°C");
            temperatureLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            
            humidityLabel.setText("💧 Humidity: " + weatherData.getHumidity() + "%");
            humidityLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            
            rainfallLabel.setText("🌧️ Rainfall: " + weatherData.getRainfall() + " mm");
            rainfallLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            
            // Simulate sensor data
            int soilMoisture = irrigationController.getSoilMoisture();
            int lightIntensity = (int)(Math.random() * 1000);
            
            // Update sensor labels with professional styling and icons
            soilMoistureLabel.setText("🌱 Soil Moisture: " + soilMoisture + "%");
            soilMoistureLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            
            lightIntensityLabel.setText("☀️ Light Intensity: " + lightIntensity + " lux");
            lightIntensityLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            
            // Update irrigation status based on soil moisture and rainfall
            boolean irrigationOn = irrigationController.updateIrrigationStatus(soilMoisture, weatherData.getRainfall());
            irrigationStatusLabel.setText("💦 Irrigation: " + (irrigationOn ? "ON" : "OFF"));
            irrigationStatusLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            
            // Enhanced color-coded alerts with professional styling
            if (soilMoisture < 20 || weatherData.getTemperature() > 35) {
                alertManager.triggerAlert("🚨 Critical condition detected!", AlertLevel.CRITICAL);
                soilMoistureLabel.setForeground(new Color(231, 76, 60)); // Professional red
                soilMoistureLabel.setFont(new Font("Arial", Font.BOLD, 12));
            } else if (soilMoisture < 30) {
                alertManager.triggerAlert("⚠️ Caution: Low soil moisture!", AlertLevel.WARNING);
                soilMoistureLabel.setForeground(new Color(230, 126, 34)); // Professional orange
                soilMoistureLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            } else {
                soilMoistureLabel.setForeground(new Color(46, 204, 113)); // Professional green
                soilMoistureLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            }
            
            // Color code irrigation status
            if (irrigationOn) {
                irrigationStatusLabel.setForeground(new Color(52, 152, 219)); // Professional blue
                irrigationStatusLabel.setFont(new Font("Arial", Font.BOLD, 12));
            } else {
                irrigationStatusLabel.setForeground(new Color(149, 165, 166)); // Professional gray
            }
            
            // Update visualization
            dataVisualizer.addDataPoint(weatherData.getTemperature(), soilMoisture, weatherData.getHumidity());
            
            // Update metrics bar
            updateMetrics();
            
            // Refresh the crops list with professional styling
            for (Component comp : getComponents()) {
                if (comp instanceof Panel) {
                    Panel centerPanel = (Panel) comp;
                    for (Component panelComp : centerPanel.getComponents()) {
                        if (panelComp instanceof Panel) {
                            Panel possibleCropsPanel = (Panel) panelComp;
                            for (Component possibleList : possibleCropsPanel.getComponents()) {
                                if (possibleList instanceof java.awt.List) {
                                    loadCropsForDashboard((java.awt.List) possibleList);
                                    break;
                                }
                            }
                        }
                    }
                }
            }
            
        } catch (Exception e) {
            System.err.println("Error updating dashboard: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void openCropManagement() {
        new ProfessionalCropManager();
    }
    
    private void openSettings() {
        new SettingsWindow();
    }
    
    private void generateReport() {
        ReportGenerator reportGenerator = new ReportGenerator();
        reportGenerator.generateDailyReport();
        
        Dialog dialog = new Dialog(this, "Report Generated", true);
        dialog.setLayout(new FlowLayout());
        dialog.add(new Label("Report has been generated successfully!"));
        Button okButton = new Button("OK");
        okButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });
        dialog.add(okButton);
        dialog.setSize(300, 100);
        dialog.setVisible(true);
    }
    
    private void openAbout() {
        Dialog aboutDialog = new Dialog(this, "About", true);
        aboutDialog.setLayout(new BorderLayout());
        
        Label aboutLabel = new Label("Agricultural Monitoring System v1.0", Label.CENTER);
        Label developerLabel = new Label("Developed by Your Name, " + java.time.Year.now().getValue(), Label.CENTER);
        
        aboutDialog.add(aboutLabel, BorderLayout.NORTH);
        aboutDialog.add(developerLabel, BorderLayout.CENTER);
        
        Button closeButton = new Button("Close");
        closeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                aboutDialog.dispose();
            }
        });
        
        Panel buttonPanel = new Panel();
        buttonPanel.add(closeButton);
        aboutDialog.add(buttonPanel, BorderLayout.SOUTH);
        
        aboutDialog.setSize(300, 150);
        aboutDialog.setVisible(true);
    }
    
    public static void main(String[] args) {
        try {
            // Try to initialize database
            try {
                DBConnection.initializeDatabase();
                System.out.println("Database connection established successfully.");
            } catch (Exception dbError) {
                System.err.println("WARNING: Database connection failed. Running in demo mode without database.");
                System.err.println("Reason: " + dbError.getMessage());
                System.err.println("Some features like crop management and settings will not work properly.");
            }
            
            // Start the application
            new MainFrame();
        } catch (Exception e) {
            System.err.println("Error starting application: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
