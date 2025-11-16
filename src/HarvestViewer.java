import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.JOptionPane;

/**
 * Professional Enterprise Harvest Viewer
 * Displays harvested crops data with modern UI
 */
public class HarvestViewer extends Frame {
    private java.awt.List harvestList;
    private TextArea detailsArea;
    
    // Metrics components
    private Label totalHarvestsLabel;
    private Label totalYieldLabel;
    private Label avgYieldLabel;
    private Label lastHarvestLabel;
    
    // Professional color scheme
    private static final Color PRIMARY_COLOR = new Color(34, 45, 65);
    private static final Color SECONDARY_COLOR = new Color(52, 73, 94);
    private static final Color ACCENT_COLOR = new Color(52, 152, 219);
    private static final Color SUCCESS_COLOR = new Color(46, 204, 113);
    private static final Color WARNING_COLOR = new Color(230, 126, 34);
    private static final Color DANGER_COLOR = new Color(231, 76, 60);
    private static final Color LIGHT_GRAY = new Color(245, 245, 245);
    private static final Color HARVEST_COLOR = new Color(155, 89, 182);
    
    public HarvestViewer(Frame parent) {
        // Initialize frame with professional styling
        setTitle("Harvest Records - Analytics");
        setSize(1100, 750);
        setLayout(new BorderLayout());
        setBackground(LIGHT_GRAY);
        
        // Initialize components
        initializeComponents();
        loadHarvestData();
        
        // Center window on screen
        setLocationRelativeTo(parent);
        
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
        // Professional header
        Panel headerPanel = new Panel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        
        // Main title with professional styling
        Panel titleContainer = new Panel(new BorderLayout());
        titleContainer.setBackground(PRIMARY_COLOR);
        
        Label titleLabel = new Label("📊 HARVEST ANALYTICS DASHBOARD", Label.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleContainer.add(titleLabel, BorderLayout.CENTER);
        
        Label subtitleLabel = new Label("Harvest Management & Analytics", Label.CENTER);
        subtitleLabel.setFont(new Font("Arial", Font.ITALIC, 14));
        subtitleLabel.setForeground(new Color(200, 200, 200));
        titleContainer.add(subtitleLabel, BorderLayout.SOUTH);
        
        headerPanel.add(titleContainer, BorderLayout.CENTER);
        
        // Status bar
        Panel statusBar = new Panel();
        statusBar.setBackground(SECONDARY_COLOR);
        Label statusLabel = new Label("● HARVEST DATA READY", Label.CENTER);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 12));
        statusLabel.setForeground(SUCCESS_COLOR);
        statusBar.add(statusLabel);
        headerPanel.add(statusBar, BorderLayout.SOUTH);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // Main content area with professional styling
        Panel mainContainer = new Panel(new BorderLayout());
        mainContainer.setBackground(LIGHT_GRAY);
        
        // Metrics bar
        Panel metricsBar = createHarvestMetricsBar();
        mainContainer.add(metricsBar, BorderLayout.NORTH);
        
        // Content panels
        Panel contentPanel = new Panel(new GridLayout(1, 2, 20, 0));
        contentPanel.setBackground(LIGHT_GRAY);
        
        // Left panel - Harvest list with professional card styling
        Panel listContainer = createProfessionalCard("🌾 HARVEST RECORDS");
        harvestList = new java.awt.List(18);
        harvestList.setFont(new Font("Arial", Font.PLAIN, 11));
        harvestList.setBackground(Color.WHITE);
        harvestList.addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
                showHarvestDetails();
            }
        });
        
        listContainer.add(harvestList, BorderLayout.CENTER);
        
        // Right panel - Details with professional styling
        Panel detailsContainer = createProfessionalCard("📋 HARVEST DETAILS");
        detailsArea = new TextArea("Select a harvest record to view detailed information...", 20, 40, TextArea.SCROLLBARS_VERTICAL_ONLY);
        detailsArea.setEditable(false);
        detailsArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        detailsArea.setBackground(Color.WHITE);
        detailsArea.setForeground(SECONDARY_COLOR);
        
        detailsContainer.add(detailsArea, BorderLayout.CENTER);
        
        contentPanel.add(listContainer);
        contentPanel.add(detailsContainer);
        
        // Add padding around content
        Panel paddedContent = new Panel(new BorderLayout());
        paddedContent.setBackground(LIGHT_GRAY);
        paddedContent.add(new Label("   "), BorderLayout.NORTH);
        paddedContent.add(new Label("   "), BorderLayout.SOUTH);
        paddedContent.add(new Label("   "), BorderLayout.EAST);
        paddedContent.add(new Label("   "), BorderLayout.WEST);
        paddedContent.add(contentPanel, BorderLayout.CENTER);
        
        mainContainer.add(paddedContent, BorderLayout.CENTER);
        add(mainContainer, BorderLayout.CENTER);
        
        // Professional action buttons
        Panel buttonPanel = new Panel(new GridLayout(1, 4, 10, 0));
        buttonPanel.setBackground(SECONDARY_COLOR);
        
        Button refreshButton = createProfessionalButton("🔄 Refresh Data", ACCENT_COLOR);
        Button exportButton = createProfessionalButton("📊 Export Analytics", SUCCESS_COLOR);
        Button reportButton = createProfessionalButton("📈 Generate Report", HARVEST_COLOR);
        Button closeButton = createProfessionalButton("❌ Close", DANGER_COLOR);
        
        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadHarvestData();
                showInfoDialog("Data Refresh", "✅ Harvest data refreshed successfully!");
            }
        });
        
        exportButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                exportHarvestData();
            }
        });
        
        reportButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                generateHarvestReport();
            }
        });
        
        closeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        
        buttonPanel.add(refreshButton);
        buttonPanel.add(exportButton);
        buttonPanel.add(reportButton);
        buttonPanel.add(closeButton);
        
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    /**
     * Create professional card-style panel
     */
    private Panel createProfessionalCard(String title) {
        Panel card = new Panel(new BorderLayout());
        card.setBackground(Color.WHITE);
        
        // Title bar
        Panel titleBar = new Panel();
        titleBar.setBackground(SECONDARY_COLOR);
        Label titleLabel = new Label(" " + title, Label.LEFT);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        titleLabel.setForeground(Color.WHITE);
        titleBar.add(titleLabel);
        
        card.add(titleBar, BorderLayout.NORTH);
        return card;
    }
    
    /**
     * Create professional styled button
     */
    private Button createProfessionalButton(String text, Color backgroundColor) {
        Button button = new Button(text);
        button.setBackground(backgroundColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        return button;
    }
    
    /**
     * Create harvest metrics bar
     */
    private Panel createHarvestMetricsBar() {
        Panel metricsBar = new Panel(new GridLayout(1, 4, 10, 0));
        metricsBar.setBackground(Color.WHITE);
        
        // Calculate actual metrics from database
        HarvestMetrics metrics = calculateHarvestMetrics();
        
        Panel totalHarvestsMetric = createMetricCard("Total Harvests", String.valueOf(metrics.totalHarvests), HARVEST_COLOR);
        Panel totalYieldMetric = createMetricCard("Total Yield", metrics.totalYieldDisplay, SUCCESS_COLOR);
        Panel avgYieldMetric = createMetricCard("Avg Yield/Ha", metrics.avgYieldPerHa, ACCENT_COLOR);
        Panel lastHarvestMetric = createMetricCard("Last Harvest", metrics.lastHarvestDate, WARNING_COLOR);
        
        // Store references to the value labels for updates
        totalHarvestsLabel = getMetricValueLabel(totalHarvestsMetric);
        totalYieldLabel = getMetricValueLabel(totalYieldMetric);
        avgYieldLabel = getMetricValueLabel(avgYieldMetric);
        lastHarvestLabel = getMetricValueLabel(lastHarvestMetric);
        
        metricsBar.add(totalHarvestsMetric);
        metricsBar.add(totalYieldMetric);
        metricsBar.add(avgYieldMetric);
        metricsBar.add(lastHarvestMetric);
        
        return metricsBar;
    }
    
    /**
     * Data class to hold harvest metrics
     */
    private static class HarvestMetrics {
        int totalHarvests;
        String totalYieldDisplay;
        String avgYieldPerHa;
        String lastHarvestDate;
        double totalYieldInKg; // For calculations
        
        HarvestMetrics(int totalHarvests, String totalYieldDisplay, String avgYieldPerHa, String lastHarvestDate, double totalYieldInKg) {
            this.totalHarvests = totalHarvests;
            this.totalYieldDisplay = totalYieldDisplay;
            this.avgYieldPerHa = avgYieldPerHa;
            this.lastHarvestDate = lastHarvestDate;
            this.totalYieldInKg = totalYieldInKg;
        }
    }
    
    /**
     * Calculate harvest metrics from database
     */
    private HarvestMetrics calculateHarvestMetrics() {
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                // Demo mode
                return new HarvestMetrics(2, "1.5 tonnes", "750 kg/ha", "Today", 1500.0);
            }
            
            int totalHarvests = 0;
            double totalYieldInKg = 0.0;
            double totalArea = 0.0;
            String lastHarvestDate = "N/A";
            
            // Get harvest data
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(
                     "SELECT COUNT(*) as count, " +
                     "SUM(CASE " +
                     "    WHEN yield_unit = 'tonnes' THEN yield_amount * 1000 " +
                     "    WHEN yield_unit = 'pounds' THEN yield_amount * 0.453592 " +
                     "    WHEN yield_unit = 'bushels' THEN yield_amount * 25.4 " +  // approximate for wheat
                     "    ELSE yield_amount " +
                     "END) as total_yield_kg, " +
                     "SUM(area) as total_area " +
                     "FROM harvests")) {
                
                if (rs.next()) {
                    totalHarvests = rs.getInt("count");
                    totalYieldInKg = rs.getDouble("total_yield_kg");
                    totalArea = rs.getDouble("total_area");
                }
            }
            
            // Get last harvest date
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(
                     "SELECT harvest_date FROM harvests ORDER BY harvest_date DESC LIMIT 1")) {
                
                if (rs.next()) {
                    Date date = rs.getDate("harvest_date");
                    if (date != null) {
                        SimpleDateFormat sdf = new SimpleDateFormat("MMM d");
                        lastHarvestDate = sdf.format(date);
                    }
                }
            }
            
            // Format total yield display
            String totalYieldDisplay;
            if (totalYieldInKg >= 1000) {
                totalYieldDisplay = String.format("%.1f tonnes", totalYieldInKg / 1000.0);
            } else {
                totalYieldDisplay = String.format("%.0f kg", totalYieldInKg);
            }
            
            // Calculate average yield per hectare
            String avgYieldPerHa;
            if (totalArea > 0) {
                double avgKgPerHa = totalYieldInKg / totalArea;
                if (avgKgPerHa >= 1000) {
                    avgYieldPerHa = String.format("%.1f t/ha", avgKgPerHa / 1000.0);
                } else {
                    avgYieldPerHa = String.format("%.0f kg/ha", avgKgPerHa);
                }
            } else {
                avgYieldPerHa = "N/A";
            }
            
            return new HarvestMetrics(totalHarvests, totalYieldDisplay, avgYieldPerHa, lastHarvestDate, totalYieldInKg);
            
        } catch (SQLException e) {
            System.err.println("Error calculating harvest metrics: " + e.getMessage());
            return new HarvestMetrics(0, "0 kg", "0 kg/ha", "N/A", 0.0);
        }
    }
    
    /**
     * Get the value label from a metric card panel
     */
    private Label getMetricValueLabel(Panel metricCard) {
        for (Component comp : metricCard.getComponents()) {
            if (comp instanceof Label) {
                Label label = (Label) comp;
                // The value label is the one with large font (assuming createMetricCard uses different font sizes)
                if (label.getFont() != null && label.getFont().getSize() >= 18) {
                    return label;
                }
            }
        }
        // Fallback: return the first label found
        for (Component comp : metricCard.getComponents()) {
            if (comp instanceof Label) {
                return (Label) comp;
            }
        }
        return null;
    }
    
    /**
     * Update harvest metrics with current data
     */
    private void updateHarvestMetrics() {
        HarvestMetrics metrics = calculateHarvestMetrics();
        
        if (totalHarvestsLabel != null) {
            totalHarvestsLabel.setText(String.valueOf(metrics.totalHarvests));
        }
        
        if (totalYieldLabel != null) {
            totalYieldLabel.setText(metrics.totalYieldDisplay);
        }
        
        if (avgYieldLabel != null) {
            avgYieldLabel.setText(metrics.avgYieldPerHa);
        }
        
        if (lastHarvestLabel != null) {
            lastHarvestLabel.setText(metrics.lastHarvestDate);
        }
    }
    
    /**
     * Create individual metric card
     */
    private Panel createMetricCard(String label, String value, Color color) {
        Panel card = new Panel(new BorderLayout());
        card.setBackground(Color.WHITE);
        
        Label valueLabel = new Label(value, Label.CENTER);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 18));
        valueLabel.setForeground(color);
        
        Label labelText = new Label(label, Label.CENTER);
        labelText.setFont(new Font("Arial", Font.PLAIN, 10));
        labelText.setForeground(new Color(127, 140, 141));
        
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(labelText, BorderLayout.SOUTH);
        
        return card;
    }
    
    /**
     * Generate harvest report
     */
    private void generateHarvestReport() {
        showInfoDialog("Report Generation", "📈 Comprehensive harvest report generation feature will be available in the next version.");
    }
    
    /**
     * Show info dialog with professional styling
     */
    private void showInfoDialog(String title, String message) {
        showInfoDialog(title, message, ACCENT_COLOR);
    }
    
    /**
     * Show info dialog with professional styling and custom color
     */
    private void showInfoDialog(String title, String message, Color backgroundColor) {
        Dialog dialog = new Dialog(this, title, true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(400, 200);
        dialog.setBackground(LIGHT_GRAY);
        
        // Header
        Panel headerPanel = new Panel(new FlowLayout(FlowLayout.CENTER));
        headerPanel.setBackground(backgroundColor);
        Label headerLabel = new Label(title);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 14));
        headerLabel.setForeground(Color.WHITE);
        headerPanel.add(headerLabel);
        dialog.add(headerPanel, BorderLayout.NORTH);
        
        // Content
        Panel contentPanel = new Panel(new GridBagLayout());
        contentPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);
        
        // Handle multi-line messages
        String[] lines = message.split("\n");
        gbc.gridy = 0;
        for (String line : lines) {
            Label messageLabel = new Label(line);
            messageLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            contentPanel.add(messageLabel, gbc);
            gbc.gridy++;
        }
        
        dialog.add(contentPanel, BorderLayout.CENTER);
        
        // Button
        Panel buttonPanel = new Panel(new FlowLayout());
        buttonPanel.setBackground(LIGHT_GRAY);
        Button okButton = createProfessionalButton("OK", SUCCESS_COLOR);
        okButton.addActionListener(e -> dialog.dispose());
        buttonPanel.add(okButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    private void loadHarvestData() {
        harvestList.removeAll();
        detailsArea.setText("Loading harvest data...");
        
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                // Demo mode with professional styling
                harvestList.add("📦 [1] Sample Wheat - 2024-10-15 - 1250.5 kg");
                harvestList.add("📦 [2] Sample Corn - 2024-10-10 - 987.3 kg");
                harvestList.add("📦 [3] Sample Rice - 2024-09-28 - 1456.7 kg");
                detailsArea.setText("DEMO MODE\n=========\n\nShowing sample harvest data.\nConnect to database for real data.\n\nFor accurate metrics, see the metrics bar above.");
                
                // Update metrics in demo mode
                updateHarvestMetrics();
                return;
            }
            
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(
                         "SELECT h.id, h.crop_name, h.harvest_date, h.yield_amount, h.yield_unit " +
                         "FROM harvests h " +
                         "ORDER BY h.harvest_date DESC")) {
                
                SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy");
                int totalHarvests = 0;
                double totalYield = 0;
                
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String cropName = rs.getString("crop_name");
                    Date harvestDate = rs.getDate("harvest_date");
                    double yield = rs.getDouble("yield_amount");
                    String unit = rs.getString("yield_unit");
                    
                    String dateStr = harvestDate != null ? dateFormat.format(harvestDate) : "N/A";
                    String emoji = getCropEmoji(cropName);
                    
                    String listItem = String.format("%s [%d] %s - %s - %.1f %s",
                                                 emoji, id, cropName, dateStr, yield, unit);
                    harvestList.add(listItem);
                    
                    totalHarvests++;
                    totalYield += yield;
                }
                
                // Update details area with summary if no item selected
                if (totalHarvests == 0) {
                    detailsArea.setText("HARVEST SUMMARY\n===============\n\nNo harvest records found.\n\nClick 'Manage Crops' to add crops and record harvests.");
                } else {
                    // Note: This summary uses raw values, metrics bar handles proper conversion
                    detailsArea.setText(String.format(
                        "HARVEST SUMMARY\n===============\n\nTotal Harvests: %d\nSelect a harvest record from the list to view detailed information.\n\nFor accurate yield totals with unit conversions, see the metrics bar above.",
                        totalHarvests));
                }
                
                // Update harvest metrics bar with current data
                updateHarvestMetrics();
                
            } catch (SQLException e) {
                System.err.println("Error loading harvest data: " + e.getMessage());
                showError("Database Error", "Failed to load harvest data: " + e.getMessage());
                detailsArea.setText("ERROR LOADING DATA\n==================\n\n" + e.getMessage());
            }
        } catch (SQLException e) {
            System.err.println("Error connecting to database: " + e.getMessage());
            showError("Connection Error", "Failed to connect to database: " + e.getMessage());
            detailsArea.setText("CONNECTION ERROR\n================\n\n" + e.getMessage());
        }
    }
    
    /**
     * Get appropriate emoji for crop type
     */
    private String getCropEmoji(String cropName) {
        if (cropName == null) return "🌾";
        
        String crop = cropName.toLowerCase();
        if (crop.contains("wheat")) return "🌾";
        if (crop.contains("corn") || crop.contains("maize")) return "🌽";
        if (crop.contains("rice")) return "🍚";
        if (crop.contains("potato")) return "🥔";
        if (crop.contains("tomato")) return "🍅";
        if (crop.contains("carrot")) return "🥕";
        if (crop.contains("bean")) return "🫘";
        return "📦"; // Default harvest box
    }
    
    private void showHarvestDetails() {
        int selectedIndex = harvestList.getSelectedIndex();
        
        if (selectedIndex != -1) {
            String selectedItem = harvestList.getItem(selectedIndex);
            
            try {
                // Extract ID from the formatted string (between [ and ])
                int startIndex = selectedItem.indexOf('[') + 1;
                int endIndex = selectedItem.indexOf(']');
                int id = Integer.parseInt(selectedItem.substring(startIndex, endIndex));
                
                try (Connection conn = DBConnection.getConnection()) {
                    if (conn == null) {
                        // Demo mode detailed view
                        detailsArea.setText(String.format(
                            "HARVEST DETAILS (DEMO)\n" +
                            "======================\n\n" +
                            "Harvest ID: %d\n" +
                            "Crop: Sample Crop\n" +
                            "Harvest Date: October 15, 2024\n" +
                            "Planting Date: June 1, 2024\n" +
                            "Growing Period: 136 days\n\n" +
                            "YIELD INFORMATION\n" +
                            "-----------------\n" +
                            "Total Area: 5.0 hectares\n" +
                            "Total Yield: 1,250.5 kg\n" +
                            "Yield per Hectare: 250.1 kg/ha\n" +
                            "Soil Type: Clay\n\n" +
                            "QUALITY METRICS\n" +
                            "---------------\n" +
                            "Grade: Premium A\n" +
                            "Moisture Content: 12.5%%\n" +
                            "Quality Score: 95/100\n\n" +
                            "FINANCIAL DATA\n" +
                            "--------------\n" +
                            "Market Price: $2.50/kg\n" +
                            "Total Value: $3,126.25\n" +
                            "Profit Margin: 65%%\n\n" +
                            "Notes: Excellent harvest quality.\n" +
                            "Weather conditions were optimal.\n" +
                            "No pest or disease issues.", id));
                        return;
                    }
                    
                    try (PreparedStatement pstmt = conn.prepareStatement(
                             "SELECT h.*, c.soil_type, c.planting_date " +
                             "FROM harvests h " +
                             "LEFT JOIN crops c ON h.crop_id = c.id " +
                             "WHERE h.id = ?")) {
                        
                        pstmt.setInt(1, id);
                        ResultSet rs = pstmt.executeQuery();
                        
                        if (rs.next()) {
                            StringBuilder details = new StringBuilder();
                            details.append("HARVEST DETAILS\n");
                            details.append("===============\n\n");
                            
                            // Basic Information
                            String emoji = getCropEmoji(rs.getString("crop_name"));
                            details.append(String.format("🆔 Harvest ID: %d\n", id));
                            details.append(String.format("%s Crop: %s\n", emoji, rs.getString("crop_name")));
                            
                            // Date Information
                            Date plantingDate = rs.getDate("planting_date");
                            Date harvestDate = rs.getDate("harvest_date");
                            SimpleDateFormat displayFormat = new SimpleDateFormat("MMMM d, yyyy");
                            
                            if (harvestDate != null) {
                                details.append(String.format("📅 Harvest Date: %s\n", displayFormat.format(harvestDate)));
                            }
                            
                            if (plantingDate != null) {
                                details.append(String.format("🌱 Planting Date: %s\n", displayFormat.format(plantingDate)));
                                
                                // Calculate growing period
                                if (harvestDate != null) {
                                    long daysToHarvest = (harvestDate.getTime() - plantingDate.getTime()) / (1000 * 60 * 60 * 24);
                                    details.append(String.format("⏱️ Growing Period: %d days\n", daysToHarvest));
                                }
                            }
                            
                            details.append("\nYIELD INFORMATION\n");
                            details.append("-----------------\n");
                            details.append(String.format("📏 Total Area: %.2f hectares\n", rs.getDouble("area")));
                            details.append(String.format("⚖️ Total Yield: %.2f %s\n", 
                                rs.getDouble("yield_amount"), rs.getString("yield_unit")));
                            
                            // Calculate yield per hectare
                            double area = rs.getDouble("area");
                            if (area > 0) {
                                double yieldPerHectare = rs.getDouble("yield_amount") / area;
                                details.append(String.format("📊 Yield per Hectare: %.2f %s/hectare\n", 
                                    yieldPerHectare, rs.getString("yield_unit")));
                            }
                            
                            String soilType = rs.getString("soil_type");
                            if (soilType != null) {
                                details.append(String.format("🏔️ Soil Type: %s\n", soilType));
                            }
                            
                            // Performance Analysis
                            details.append("\nPERFORMANCE ANALYSIS\n");
                            details.append("--------------------\n");
                            
                            double yieldAmount = rs.getDouble("yield_amount");
                            if (yieldAmount > 1000) {
                                details.append("🏆 Performance: Excellent\n");
                            } else if (yieldAmount > 500) {
                                details.append("✅ Performance: Good\n");
                            } else {
                                details.append("⚠️ Performance: Below Average\n");
                            }
                            
                            // Notes
                            String notes = rs.getString("notes");
                            if (notes != null && !notes.trim().isEmpty()) {
                                details.append("\nNOTES\n");
                                details.append("-----\n");
                                details.append(notes);
                            } else {
                                details.append("\nNOTES\n");
                                details.append("-----\n");
                                details.append("No additional notes recorded.");
                            }
                            
                            // Recommendations
                            details.append("\n\nRECOMMENDations\n");
                            details.append("---------------\n");
                            if (area > 0) {
                                double yieldPerHa = yieldAmount / area;
                                if (yieldPerHa > 200) {
                                    details.append("🌟 Excellent yield achieved!\n");
                                    details.append("Consider replicating conditions\n");
                                    details.append("for future plantings.");
                                } else {
                                    details.append("💡 Consider soil improvement\n");
                                    details.append("and optimized fertilization\n");
                                    details.append("for better yields.");
                                }
                            }
                            
                            detailsArea.setText(details.toString());
                        }
                        
                    } catch (SQLException e) {
                        System.err.println("Error loading harvest details: " + e.getMessage());
                        detailsArea.setText("ERROR LOADING DETAILS\n" +
                                          "=====================\n\n" +
                                          "Failed to load harvest details:\n" + e.getMessage());
                    }
                } catch (SQLException e) {
                    System.err.println("Database connection error: " + e.getMessage());
                    detailsArea.setText("CONNECTION ERROR\n" +
                                      "================\n\n" +
                                      "Failed to connect to database:\n" + e.getMessage());
                }
            } catch (NumberFormatException e) {
                detailsArea.setText("ERROR\n" +
                                  "=====\n\n" +
                                  "Invalid harvest ID format in selected item.");
            }
        }
    }
    
    private void exportHarvestData() {
        Dialog dialog = new Dialog(this, "📤 Export Harvest Data", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(400, 200);
        dialog.setBackground(LIGHT_GRAY);
        
        // Header
        Panel headerPanel = new Panel(new FlowLayout(FlowLayout.CENTER));
        headerPanel.setBackground(PRIMARY_COLOR);
        Label headerLabel = new Label("📊 EXPORT OPTIONS");
        headerLabel.setFont(new Font("Arial", Font.BOLD, 14));
        headerLabel.setForeground(Color.WHITE);
        headerPanel.add(headerLabel);
        dialog.add(headerPanel, BorderLayout.NORTH);
        
        // Content
        Panel contentPanel = new Panel(new GridBagLayout());
        contentPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        gbc.gridx = 0; gbc.gridy = 0;
        Label messageLabel = new Label("📋 Export functionality coming soon!");
        messageLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        contentPanel.add(messageLabel, gbc);
        
        gbc.gridy = 1;
        Label featuresLabel = new Label("Features will include: CSV, PDF, Excel exports");
        featuresLabel.setFont(new Font("Arial", Font.ITALIC, 10));
        featuresLabel.setForeground(SECONDARY_COLOR);
        contentPanel.add(featuresLabel, gbc);
        
        dialog.add(contentPanel, BorderLayout.CENTER);
        
        // Button
        Panel buttonPanel = new Panel(new FlowLayout());
        buttonPanel.setBackground(LIGHT_GRAY);
        Button okButton = createProfessionalButton("✅ OK", SUCCESS_COLOR);
        okButton.addActionListener(e -> dialog.dispose());
        buttonPanel.add(okButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    private void deleteSelectedCrop() {
        int selectedIndex = harvestList.getSelectedIndex();
        
        if (selectedIndex == -1) {
            showInfoDialog("⚠️ No Selection", 
                          "Please select a harvest record to delete.", 
                          WARNING_COLOR);
            return;
        }
        
        // Get the crop name for confirmation
        String selectedItem = harvestList.getItem(selectedIndex);
        
        try {
            // Extract ID and crop name from the formatted string
            int startIndex = selectedItem.indexOf('[') + 1;
            int endIndex = selectedItem.indexOf(']');
            int id = Integer.parseInt(selectedItem.substring(startIndex, endIndex));
            
            // Extract crop name (after the emoji and ID)
            String cropName = "Unknown Crop";
            if (selectedItem.contains(" - ")) {
                cropName = selectedItem.substring(selectedItem.indexOf(" - ") + 3);
                if (cropName.contains(" (")) {
                    cropName = cropName.substring(0, cropName.indexOf(" ("));
                }
            }
            
            // Professional confirmation dialog
            int choice = JOptionPane.showConfirmDialog(
                this,
                String.format(
                    "⚠️ DELETE HARVEST RECORD\n\n" +
                    "Are you sure you want to delete this harvest record?\n\n" +
                    "🆔 Harvest ID: %d\n" +
                    "🌾 Crop: %s\n\n" +
                    "⚠️ This action cannot be undone!", 
                    id, cropName),
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
            );
            
            if (choice == JOptionPane.YES_OPTION) {
                try (Connection conn = DBConnection.getConnection()) {
                    if (conn == null) {
                        // Demo mode - just remove from list
                        harvestList.remove(selectedIndex);
                        detailsArea.setText("DEMO MODE\n" +
                                          "=========\n\n" +
                                          "✅ Harvest record deleted successfully!\n" +
                                          "(Demo mode - no actual database changes)");
                        
                        showInfoDialog("✅ Success", 
                                      "Harvest record deleted successfully!\n(Demo mode)", 
                                      SUCCESS_COLOR);
                        return;
                    }
                    
                    try (PreparedStatement pstmt = conn.prepareStatement(
                             "DELETE FROM harvests WHERE id = ?")) {
                        
                        pstmt.setInt(1, id);
                        int rowsAffected = pstmt.executeUpdate();
                        
                        if (rowsAffected > 0) {
                            // Remove from list and update display
                            harvestList.remove(selectedIndex);
                            detailsArea.setText("DELETION SUCCESSFUL\n" +
                                              "==================\n\n" +
                                              "✅ Harvest record deleted successfully!\n\n" +
                                              String.format("🆔 Deleted Harvest ID: %d\n", id) +
                                              String.format("🌾 Crop: %s\n", cropName) +
                                              String.format("📅 Deleted on: %s", 
                                                  new SimpleDateFormat("MMMM d, yyyy 'at' HH:mm").format(new Date())));
                            
                            showInfoDialog("✅ Success", 
                                          "Harvest record deleted successfully!", 
                                          SUCCESS_COLOR);
                            
                            // Refresh the harvest list to update metrics
                            loadHarvestData();
                            
                        } else {
                            showInfoDialog("❌ Error", 
                                          "Failed to delete harvest record.\nRecord may not exist.", 
                                          DANGER_COLOR);
                        }
                        
                    } catch (SQLException e) {
                        System.err.println("Error deleting harvest: " + e.getMessage());
                        showInfoDialog("❌ Database Error", 
                                      "Error deleting harvest record:\n" + e.getMessage(), 
                                      DANGER_COLOR);
                    }
                } catch (SQLException e) {
                    System.err.println("Database connection error: " + e.getMessage());
                    showInfoDialog("❌ Connection Error", 
                                  "Failed to connect to database:\n" + e.getMessage(), 
                                  DANGER_COLOR);
                }
            }
        } catch (NumberFormatException e) {
            showInfoDialog("❌ Error", 
                          "Invalid harvest ID format in selected item.", 
                          DANGER_COLOR);
        }
    }
    
    private void updateSelectedCrop() {
        int selectedIndex = harvestList.getSelectedIndex();
        
        if (selectedIndex == -1) {
            showInfoDialog("⚠️ No Selection", 
                          "Please select a harvest record to update.", 
                          WARNING_COLOR);
            return;
        }
        
        String selectedItem = harvestList.getItem(selectedIndex);
        
        try {
            // Extract ID from the formatted string
            int startIndex = selectedItem.indexOf('[') + 1;
            int endIndex = selectedItem.indexOf(']');
            int id = Integer.parseInt(selectedItem.substring(startIndex, endIndex));
            
            // Create update dialog
            Dialog updateDialog = new Dialog(this, "Update Harvest Record", true);
            updateDialog.setLayout(new BorderLayout());
            updateDialog.setSize(500, 400);
            updateDialog.setBackground(LIGHT_GRAY);
            
            // Header panel
            Panel headerPanel = new Panel(new FlowLayout(FlowLayout.LEFT));
            headerPanel.setBackground(PRIMARY_COLOR);
            Label headerLabel = new Label("📝 UPDATE HARVEST RECORD");
            headerLabel.setFont(new Font("Arial", Font.BOLD, 16));
            headerLabel.setForeground(Color.WHITE);
            headerPanel.add(headerLabel);
            updateDialog.add(headerPanel, BorderLayout.NORTH);
            
            // Form panel
            Panel formPanel = new Panel(new GridBagLayout());
            formPanel.setBackground(Color.WHITE);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(10, 10, 5, 10);
            gbc.anchor = GridBagConstraints.WEST;
            
            // Load current data
            TextField yieldField = new TextField(20);
            TextField notesField = new TextField(20);
            
            try (Connection conn = DBConnection.getConnection()) {
                if (conn != null) {
                    try (PreparedStatement pstmt = conn.prepareStatement(
                             "SELECT yield_amount, notes FROM harvests WHERE id = ?")) {
                        
                        pstmt.setInt(1, id);
                        ResultSet rs = pstmt.executeQuery();
                        
                        if (rs.next()) {
                            yieldField.setText(String.valueOf(rs.getDouble("yield_amount")));
                            String notes = rs.getString("notes");
                            notesField.setText(notes != null ? notes : "");
                        }
                    }
                } else {
                    // Demo mode defaults
                    yieldField.setText("250.5");
                    notesField.setText("Sample harvest notes");
                }
            } catch (SQLException e) {
                System.err.println("Error loading current data: " + e.getMessage());
            }
            
            // Form fields
            gbc.gridx = 0; gbc.gridy = 0;
            formPanel.add(new Label("🆔 Harvest ID:"), gbc);
            gbc.gridx = 1;
            Label idLabel = new Label(String.valueOf(id));
            idLabel.setFont(new Font("Arial", Font.BOLD, 12));
            formPanel.add(idLabel, gbc);
            
            gbc.gridx = 0; gbc.gridy = 1;
            formPanel.add(new Label("⚖️ Yield Amount:"), gbc);
            gbc.gridx = 1;
            formPanel.add(yieldField, gbc);
            
            gbc.gridx = 0; gbc.gridy = 2;
            formPanel.add(new Label("📝 Notes:"), gbc);
            gbc.gridx = 1;
            formPanel.add(notesField, gbc);
            
            updateDialog.add(formPanel, BorderLayout.CENTER);
            
            // Button panel
            Panel buttonPanel = new Panel(new FlowLayout());
            buttonPanel.setBackground(LIGHT_GRAY);
            
            Button updateBtn = createProfessionalButton("✅ Update", SUCCESS_COLOR);
            Button cancelBtn = createProfessionalButton("❌ Cancel", SECONDARY_COLOR);
            
            updateBtn.addActionListener(e -> {
                try {
                    double newYield = Double.parseDouble(yieldField.getText());
                    String newNotes = notesField.getText().trim();
                    
                    try (Connection conn = DBConnection.getConnection()) {
                        if (conn == null) {
                            // Demo mode
                            updateDialog.dispose();
                            detailsArea.setText("DEMO MODE UPDATE\n" +
                                              "================\n\n" +
                                              "✅ Harvest record updated successfully!\n" +
                                              "(Demo mode - no actual database changes)\n\n" +
                                              String.format("🆔 Harvest ID: %d\n", id) +
                                              String.format("⚖️ New Yield: %.2f kg\n", newYield) +
                                              String.format("📝 Notes: %s", newNotes.isEmpty() ? "No notes" : newNotes));
                            
                            showInfoDialog("✅ Success", 
                                          "Harvest record updated successfully!\n(Demo mode)", 
                                          SUCCESS_COLOR);
                            return;
                        }
                        
                        try (PreparedStatement pstmt = conn.prepareStatement(
                                 "UPDATE harvests SET yield_amount = ?, notes = ? WHERE id = ?")) {
                            
                            pstmt.setDouble(1, newYield);
                            pstmt.setString(2, newNotes.isEmpty() ? null : newNotes);
                            pstmt.setInt(3, id);
                            
                            int rowsAffected = pstmt.executeUpdate();
                            
                            if (rowsAffected > 0) {
                                updateDialog.dispose();
                                
                                detailsArea.setText("UPDATE SUCCESSFUL\n" +
                                                  "================\n\n" +
                                                  "✅ Harvest record updated successfully!\n\n" +
                                                  String.format("🆔 Harvest ID: %d\n", id) +
                                                  String.format("⚖️ Updated Yield: %.2f kg\n", newYield) +
                                                  String.format("📝 Updated Notes: %s\n", newNotes.isEmpty() ? "No notes" : newNotes) +
                                                  String.format("📅 Updated on: %s", 
                                                      new SimpleDateFormat("MMMM d, yyyy 'at' HH:mm").format(new Date())));
                                
                                showInfoDialog("✅ Success", 
                                              "Harvest record updated successfully!", 
                                              SUCCESS_COLOR);
                                
                                // Refresh the data
                                loadHarvestData();
                                showHarvestDetails(); // Refresh details view
                                
                            } else {
                                showInfoDialog("❌ Error", 
                                              "Failed to update harvest record.\nRecord may not exist.", 
                                              DANGER_COLOR);
                            }
                            
                        } catch (SQLException ex) {
                            System.err.println("Error updating harvest: " + ex.getMessage());
                            showInfoDialog("❌ Database Error", 
                                          "Error updating harvest record:\n" + ex.getMessage(), 
                                          DANGER_COLOR);
                        }
                    } catch (SQLException ex) {
                        System.err.println("Database connection error: " + ex.getMessage());
                        showInfoDialog("❌ Connection Error", 
                                      "Failed to connect to database:\n" + ex.getMessage(), 
                                      DANGER_COLOR);
                    }
                    
                } catch (NumberFormatException ex) {
                    showInfoDialog("❌ Invalid Input", 
                                  "Please enter a valid number for yield amount.", 
                                  DANGER_COLOR);
                }
            });
            
            cancelBtn.addActionListener(e -> updateDialog.dispose());
            
            buttonPanel.add(updateBtn);
            buttonPanel.add(cancelBtn);
            updateDialog.add(buttonPanel, BorderLayout.SOUTH);
            
            // Center the dialog
            updateDialog.setLocationRelativeTo(this);
            updateDialog.setVisible(true);
            
        } catch (NumberFormatException e) {
            showInfoDialog("❌ Error", 
                          "Invalid harvest ID format in selected item.", 
                          DANGER_COLOR);
        }
    }
    
    private void harvestSelectedCrop() {
        showInfoDialog("🚧 Coming Soon", 
                      "Harvest functionality will be available\nin the next version!", 
                      PRIMARY_COLOR);
    }
    
    private void showError(String title, String message) {
        showInfoDialog("❌ " + title, message, DANGER_COLOR);
    }
}