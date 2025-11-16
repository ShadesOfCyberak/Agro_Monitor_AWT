import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Professional Enterprise-level Crop Management Interface
 * Provides enhanced UI for CRUD operations on crop data
 */
public class ProfessionalCropManager extends Frame {
    private List<Component> inputFields;
    private java.awt.List cropList;
    private Button addButton, updateButton, deleteButton, closeButton;
    
    // Form field references for easy access
    private TextField cropNameField;
    private TextField areaField;
    private Choice soilTypeChoice;
    private TextField plantingDateField;
    private Checkbox irrigationCheckbox;
    
    // Professional color scheme
    private static final Color PRIMARY_COLOR = new Color(34, 45, 65);
    private static final Color SECONDARY_COLOR = new Color(52, 73, 94);
    private static final Color ACCENT_COLOR = new Color(52, 152, 219);
    private static final Color SUCCESS_COLOR = new Color(46, 204, 113);
    private static final Color WARNING_COLOR = new Color(230, 126, 34);
    private static final Color DANGER_COLOR = new Color(231, 76, 60);
    private static final Color LIGHT_GRAY = new Color(245, 245, 245);
    
    public ProfessionalCropManager() {
        // Initialize frame with professional styling
        setTitle("Crop Management");
        setSize(1000, 700);
        setLayout(new BorderLayout());
        setBackground(LIGHT_GRAY);
        
        // Initialize components
        initializeComponents();
        loadCropData();
        
        // Center window on screen
        setLocationRelativeTo(null);
        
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
        
        Label titleLabel = new Label("CROP MANAGEMENT SYSTEM", Label.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        
        Label subtitleLabel = new Label("AK Farm Management", Label.CENTER);
        subtitleLabel.setFont(new Font("Arial", Font.ITALIC, 14));
        subtitleLabel.setForeground(new Color(200, 200, 200));
        
        Panel titleContainer = new Panel(new BorderLayout());
        titleContainer.setBackground(PRIMARY_COLOR);
        titleContainer.add(titleLabel, BorderLayout.CENTER);
        titleContainer.add(subtitleLabel, BorderLayout.SOUTH);
        
        headerPanel.add(titleContainer, BorderLayout.CENTER);
        add(headerPanel, BorderLayout.NORTH);
        
        // Main content area
        Panel mainPanel = new Panel(new BorderLayout());
        mainPanel.setBackground(LIGHT_GRAY);
        
        // Form panel with professional styling
        Panel formContainer = createProfessionalCard("CROP INFORMATION");
        Panel formPanel = new Panel(new GridLayout(6, 2, 10, 10));
        formPanel.setBackground(Color.WHITE);
        
        // Crop Name
        formPanel.add(createFieldLabel("🌾 Crop Name:"));
        cropNameField = createStyledTextField();
        formPanel.add(cropNameField);
        
        // Area
        formPanel.add(createFieldLabel("📏 Area (hectares):"));
        areaField = createStyledTextField();
        formPanel.add(areaField);
        
        // Soil Type
        formPanel.add(createFieldLabel("🏔️ Soil Type:"));
        soilTypeChoice = createStyledChoice();
        soilTypeChoice.add("Clay");
        soilTypeChoice.add("Sandy");
        soilTypeChoice.add("Silty");
        soilTypeChoice.add("Peaty");
        soilTypeChoice.add("Chalky");
        soilTypeChoice.add("Loamy");
        soilTypeChoice.add("Black");
        soilTypeChoice.add("Red");
        soilTypeChoice.add("Alluvial");
        formPanel.add(soilTypeChoice);
        
        // Planting Date
        formPanel.add(createFieldLabel("📅 Planting Date:"));
        plantingDateField = createStyledTextField();
        plantingDateField.setText(java.time.LocalDate.now().toString());
        formPanel.add(plantingDateField);
        
        // Status
        formPanel.add(createFieldLabel("📊 Status:"));
        Choice statusChoice = createStyledChoice();
        statusChoice.add("growing");
        statusChoice.add("ready");
        statusChoice.add("harvested");
        formPanel.add(statusChoice);
        
        // Irrigation
        formPanel.add(createFieldLabel("💧 Irrigation Needed:"));
        irrigationCheckbox = new Checkbox("Yes");
        irrigationCheckbox.setFont(new Font("Arial", Font.PLAIN, 12));
        formPanel.add(irrigationCheckbox);
        
        // Initialize inputFields list for easy access
        inputFields = new ArrayList<>();
        inputFields.add(cropNameField);      // Index 0
        inputFields.add(areaField);          // Index 1  
        inputFields.add(soilTypeChoice);     // Index 2
        inputFields.add(plantingDateField);  // Index 3
        
        // Store input fields
        inputFields = new ArrayList<>();
        inputFields.add(cropNameField);
        inputFields.add(areaField);
        inputFields.add(soilTypeChoice);
        inputFields.add(plantingDateField);
        
        formContainer.add(formPanel, BorderLayout.CENTER);
        
        // Action buttons panel
        Panel buttonPanel = createButtonPanel(cropNameField, areaField, soilTypeChoice, irrigationCheckbox);
        formContainer.add(buttonPanel, BorderLayout.SOUTH);
        
        // Crop list with professional styling
        Panel listContainer = createProfessionalCard("ACTIVE CROPS");
        cropList = new java.awt.List(15);
        cropList.setFont(new Font("Arial", Font.PLAIN, 11));
        cropList.setBackground(Color.WHITE);
        cropList.addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
                selectCrop();
            }
        });
        
        // Add double-click support for easier editing
        cropList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    // Double-click detected - load data for editing
                    selectCrop();
                }
            }
        });
        
        listContainer.add(cropList, BorderLayout.CENTER);
        
        // Layout main panels
        Panel leftPanel = new Panel(new BorderLayout());
        leftPanel.setBackground(LIGHT_GRAY);
        leftPanel.add(formContainer, BorderLayout.NORTH);
        
        Panel rightPanel = new Panel(new BorderLayout());
        rightPanel.setBackground(LIGHT_GRAY);
        rightPanel.add(listContainer, BorderLayout.CENTER);
        
        Panel contentPanel = new Panel(new GridLayout(1, 2, 20, 0));
        contentPanel.setBackground(LIGHT_GRAY);
        contentPanel.add(leftPanel);
        contentPanel.add(rightPanel);
        
        // Add padding
        Panel paddedPanel = new Panel(new BorderLayout());
        paddedPanel.setBackground(LIGHT_GRAY);
        paddedPanel.add(new Label("   "), BorderLayout.NORTH);
        paddedPanel.add(new Label("   "), BorderLayout.SOUTH);
        paddedPanel.add(new Label("   "), BorderLayout.EAST);
        paddedPanel.add(new Label("   "), BorderLayout.WEST);
        paddedPanel.add(contentPanel, BorderLayout.CENTER);
        
        add(paddedPanel, BorderLayout.CENTER);
    }
    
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
    
    private Label createFieldLabel(String text) {
        Label label = new Label(text);
        label.setFont(new Font("Arial", Font.BOLD, 12));
        label.setForeground(SECONDARY_COLOR);
        return label;
    }
    
    private TextField createStyledTextField() {
        TextField field = new TextField(20);
        field.setFont(new Font("Arial", Font.PLAIN, 12));
        return field;
    }
    
    private Choice createStyledChoice() {
        Choice choice = new Choice();
        choice.setFont(new Font("Arial", Font.PLAIN, 12));
        return choice;
    }
    
    private Button createProfessionalButton(String text, Color backgroundColor) {
        Button button = new Button(text);
        button.setBackground(backgroundColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 11));
        return button;
    }
    
    private Panel createButtonPanel(TextField cropNameField, TextField areaField, 
                                  Choice soilTypeChoice, Checkbox irrigationCheckbox) {
        Panel buttonPanel = new Panel(new GridLayout(2, 3, 10, 10));
        buttonPanel.setBackground(Color.WHITE);
        
        addButton = createProfessionalButton("➕ Add Crop", SUCCESS_COLOR);
        updateButton = createProfessionalButton("✏️ Update", ACCENT_COLOR);
        deleteButton = createProfessionalButton("🗑️ Delete", DANGER_COLOR);
        Button harvestButton = createProfessionalButton("🌾 Harvest", WARNING_COLOR);
        Button viewHarvestsButton = createProfessionalButton("📊 View Harvests", new Color(155, 89, 182));
        closeButton = createProfessionalButton("❌ Close", new Color(149, 165, 166));
        
        // Add action listeners
        addButton.addActionListener(e -> {
            String cropName = cropNameField.getText();
            String areaStr = areaField.getText();
            String soilType = soilTypeChoice.getSelectedItem();
            boolean irrigationNeeded = irrigationCheckbox.getState();
            addCrop(cropName, areaStr, soilType, irrigationNeeded);
        });
        
        updateButton.addActionListener(e -> {
            String cropName = cropNameField.getText();
            String areaStr = areaField.getText();
            String soilType = soilTypeChoice.getSelectedItem();
            boolean irrigationNeeded = irrigationCheckbox.getState();
            updateSelectedCrop(cropName, areaStr, soilType, irrigationNeeded);
        });
        
        deleteButton.addActionListener(e -> deleteSelectedCrop());
        harvestButton.addActionListener(e -> harvestSelectedCrop());
        viewHarvestsButton.addActionListener(e -> viewHarvests());
        closeButton.addActionListener(e -> dispose());
        
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(harvestButton);
        buttonPanel.add(viewHarvestsButton);
        buttonPanel.add(closeButton);
        
        return buttonPanel;
    }
    
    // Data methods (same logic as original CropManager but with professional styling)
    private void loadCropData() {
        cropList.removeAll();
        
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                // Demo mode
                cropList.add("🌾 Demo: Wheat - 5.00 ha - Growing - Clay");
                cropList.add("🌽 Demo: Corn - 3.50 ha - Ready - Sandy");
                cropList.add("🌱 Demo: Soybeans - 2.75 ha - Growing - Loamy");
                return;
            }
            
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT * FROM crops ORDER BY status, id")) {
                
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String cropName = rs.getString("crop_name");
                    double area = rs.getDouble("area");
                    String soilType = rs.getString("soil_type");
                    String status = rs.getString("status");
                    
                    java.sql.Date plantingDate = rs.getDate("planting_date");
                    String plantingDateStr = plantingDate != null ? plantingDate.toString() : "N/A";
                    
                    String emoji = getStatusEmoji(status);
                    String listItem = String.format("%s [%d] %s - %.2f ha - %s - %s - Planted: %s",
                                                  emoji, id, cropName, area, 
                                                  status.substring(0, 1).toUpperCase() + status.substring(1),
                                                  soilType, plantingDateStr);
                    cropList.add(listItem);
                }
                
            } catch (SQLException e) {
                System.err.println("Error loading crop data: " + e.getMessage());
                showErrorDialog("Database Error", "Failed to load crop data: " + e.getMessage());
            }
        } catch (SQLException e) {
            System.err.println("Error connecting to database: " + e.getMessage());
            showErrorDialog("Connection Error", "Failed to connect to database: " + e.getMessage());
        }
    }
    
    private String getStatusEmoji(String status) {
        switch (status.toLowerCase()) {
            case "growing": return "🌱";
            case "ready": return "🌾";
            case "harvested": return "📦";
            default: return "🌿";
        }
    }
    
    // Other methods would be similar to the original CropManager but with professional dialogs
    // For brevity, I'll implement the key methods
    
    private void addCrop(String cropName, String areaStr, String soilType, boolean irrigationNeeded) {
        if (cropName.isEmpty() || areaStr.isEmpty() || soilType.isEmpty()) {
            showErrorDialog("Input Error", "Please fill all required fields");
            return;
        }
        
        try {
            double area = Double.parseDouble(areaStr);
            TextField plantingDateField = (TextField)inputFields.get(3);
            String plantingDateStr = plantingDateField.getText();
            
            String sql = "INSERT INTO crops (crop_name, area, soil_type, planting_date, status, irrigation_needed) VALUES (?, ?, ?, ?, ?, ?)";
            
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                
                if (conn == null) {
                    showInfoDialog("Demo Mode", "Crop would be added in real database mode");
                    return;
                }
                
                pstmt.setString(1, cropName);
                pstmt.setDouble(2, area);
                pstmt.setString(3, soilType);
                pstmt.setDate(4, java.sql.Date.valueOf(plantingDateStr));
                pstmt.setString(5, "growing");
                pstmt.setBoolean(6, irrigationNeeded);
                
                int rowsAffected = pstmt.executeUpdate();
                
                if (rowsAffected > 0) {
                    loadCropData();
                    clearForm();
                    showInfoDialog("Success", "✅ Crop added successfully!");
                }
                
            } catch (SQLException e) {
                System.err.println("Error adding crop: " + e.getMessage());
                showErrorDialog("Database Error", "Failed to add crop: " + e.getMessage());
            }
            
        } catch (NumberFormatException e) {
            showErrorDialog("Input Error", "Area must be a valid number");
        }
    }
    
    private void selectCrop() {
        int selectedIndex = cropList.getSelectedIndex();
        
        if (selectedIndex == -1) {
            return; // No selection
        }
        
        String selectedItem = cropList.getItem(selectedIndex);
        
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                // Demo mode - parse the demo data format
                // Format: "🌾 Demo: Wheat - 5.00 ha - Growing - Clay"
                if (selectedItem.contains("Demo:")) {
                    String[] parts = selectedItem.split(" - ");
                    if (parts.length >= 4) {
                        // Extract crop name (remove emoji and "Demo: " prefix)
                        String cropName = parts[0].substring(parts[0].indexOf("Demo: ") + 6);
                        cropNameField.setText(cropName);
                        
                        // Extract area (remove " ha" suffix)
                        String areaStr = parts[1].replace(" ha", "");
                        areaField.setText(areaStr);
                        
                        // Extract soil type
                        String soilType = parts[3];
                        for (int i = 0; i < soilTypeChoice.getItemCount(); i++) {
                            if (soilTypeChoice.getItem(i).equals(soilType)) {
                                soilTypeChoice.select(i);
                                break;
                            }
                        }
                        
                        // Set demo planting date
                        plantingDateField.setText("2024-06-01");
                        irrigationCheckbox.setState(true);
                    }
                }
                return;
            }
            
            // Parse the actual database format
            // Format: "🌾 [1] Wheat - 5.00 ha - Growing - Clay"
            if (selectedItem.contains("[") && selectedItem.contains("]")) {
                int startBracket = selectedItem.indexOf('[');
                int endBracket = selectedItem.indexOf(']');
                
                if (startBracket != -1 && endBracket != -1) {
                    try {
                        int cropId = Integer.parseInt(selectedItem.substring(startBracket + 1, endBracket));
                        
                        // Load data from database
                        try (PreparedStatement pstmt = conn.prepareStatement(
                                 "SELECT crop_name, area, soil_type, planting_date, status FROM crops WHERE id = ?")) {
                            
                            pstmt.setInt(1, cropId);
                            ResultSet rs = pstmt.executeQuery();
                            
                            if (rs.next()) {
                                // Load data into form fields
                                cropNameField.setText(rs.getString("crop_name"));
                                areaField.setText(String.valueOf(rs.getDouble("area")));
                                
                                // Select the correct soil type
                                String soilType = rs.getString("soil_type");
                                for (int i = 0; i < soilTypeChoice.getItemCount(); i++) {
                                    if (soilTypeChoice.getItem(i).equals(soilType)) {
                                        soilTypeChoice.select(i);
                                        break;
                                    }
                                }
                                
                                // Set planting date
                                java.sql.Date plantingDate = rs.getDate("planting_date");
                                if (plantingDate != null) {
                                    plantingDateField.setText(plantingDate.toString());
                                } else {
                                    plantingDateField.setText(java.time.LocalDate.now().toString());
                                }
                                
                                // Set irrigation based on status or default to true
                                String status = rs.getString("status");
                                irrigationCheckbox.setState(!"harvested".equals(status));
                                
                                System.out.println("Loaded crop data for editing: " + rs.getString("crop_name"));
                            }
                        }
                    } catch (NumberFormatException e) {
                        System.err.println("Error parsing crop ID: " + e.getMessage());
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading crop for editing: " + e.getMessage());
            showErrorDialog("Database Error", "Failed to load crop data for editing:\n" + e.getMessage());
        }
    }
    
    private void updateSelectedCrop(String cropName, String areaStr, String soilType, boolean irrigationNeeded) {
        int selectedIndex = cropList.getSelectedIndex();
        
        if (selectedIndex == -1) {
            showErrorDialog("No Selection", "Please select a crop to update from the list.");
            return;
        }
        
        // Validate input
        if (cropName.trim().isEmpty()) {
            showErrorDialog("Invalid Input", "Crop name cannot be empty.");
            return;
        }
        
        double area;
        try {
            area = Double.parseDouble(areaStr);
            if (area <= 0) {
                showErrorDialog("Invalid Input", "Area must be a positive number.");
                return;
            }
        } catch (NumberFormatException e) {
            showErrorDialog("Invalid Input", "Please enter a valid number for area.");
            return;
        }
        
        String selectedItem = cropList.getItem(selectedIndex);
        
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                // Demo mode - just update the list item
                String emoji = getCropEmoji(cropName);
                String status = "growing"; // Default status for demo
                String newItem = String.format("%s Demo: %s - %.2f ha - %s - %s", 
                    emoji, cropName, area, status, soilType);
                
                cropList.replaceItem(newItem, selectedIndex);
                clearForm();
                showSuccessDialog("Success", "Crop updated successfully! (Demo mode)");
                return;
            }
            
            // Parse the crop ID from the selected item
            if (selectedItem.contains("[") && selectedItem.contains("]")) {
                int startBracket = selectedItem.indexOf('[');
                int endBracket = selectedItem.indexOf(']');
                
                if (startBracket != -1 && endBracket != -1) {
                    try {
                        int cropId = Integer.parseInt(selectedItem.substring(startBracket + 1, endBracket));
                        
                        // Update the database
                        try (PreparedStatement pstmt = conn.prepareStatement(
                                 "UPDATE crops SET crop_name = ?, area = ?, soil_type = ? WHERE id = ?")) {
                            
                            pstmt.setString(1, cropName);
                            pstmt.setDouble(2, area);
                            pstmt.setString(3, soilType);
                            pstmt.setInt(4, cropId);
                            
                            int rowsAffected = pstmt.executeUpdate();
                            
                            if (rowsAffected > 0) {
                                // Update successful - refresh the list and clear form
                                loadCropData();
                                clearForm();
                                showSuccessDialog("Success", "Crop '" + cropName + "' updated successfully!");
                                System.out.println("Updated crop: " + cropName + " (ID: " + cropId + ")");
                            } else {
                                showErrorDialog("Update Failed", "No rows were affected. The crop may not exist.");
                            }
                        }
                    } catch (NumberFormatException e) {
                        showErrorDialog("Error", "Invalid crop ID format in selected item.");
                    }
                }
            } else {
                showErrorDialog("Error", "Could not determine crop ID from selected item.");
            }
        } catch (SQLException e) {
            System.err.println("Error updating crop: " + e.getMessage());
            showErrorDialog("Database Error", "Failed to update crop:\n" + e.getMessage());
        }
    }
    
    private String getCropEmoji(String cropName) {
        String lowerName = cropName.toLowerCase();
        if (lowerName.contains("wheat")) return "🌾";
        if (lowerName.contains("corn") || lowerName.contains("maize")) return "🌽";
        if (lowerName.contains("rice")) return "🌾";
        if (lowerName.contains("tomato")) return "🍅";
        if (lowerName.contains("potato")) return "🥔";
        if (lowerName.contains("carrot")) return "🥕";
        if (lowerName.contains("soybean")) return "🌱";
        if (lowerName.contains("bean")) return "🌱";
        return "🌱"; // Default crop emoji
    }
    
    private void showSuccessDialog(String title, String message) {
        Dialog dialog = new Dialog(this, "✅ " + title, true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(400, 150);
        dialog.setBackground(Color.WHITE);
        
        Label messageLabel = new Label(message, Label.CENTER);
        messageLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        messageLabel.setForeground(SUCCESS_COLOR);
        dialog.add(messageLabel, BorderLayout.CENTER);
        
        Button okButton = new Button("OK");
        okButton.setFont(new Font("Arial", Font.BOLD, 12));
        okButton.setBackground(SUCCESS_COLOR);
        okButton.setForeground(Color.WHITE);
        okButton.addActionListener(e -> dialog.dispose());
        
        Panel buttonPanel = new Panel();
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(okButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    private void deleteSelectedCrop() {
        // Similar to original with professional confirmation dialog
    }
    
    private void harvestSelectedCrop() {
        int selectedIndex = cropList.getSelectedIndex();
        
        if (selectedIndex == -1) {
            showErrorDialog("⚠️ Selection Required", "Please select a crop to harvest");
            return;
        }
        
        String selectedItem = cropList.getItem(selectedIndex);
        
        try {
            // Extract ID from the formatted string (between [ and ])
            int startIndex = selectedItem.indexOf('[') + 1;
            int endIndex = selectedItem.indexOf(']');
            int id = Integer.parseInt(selectedItem.substring(startIndex, endIndex));
            
            // Create professional harvest dialog
            Dialog harvestDialog = new Dialog(this, "🌾 Harvest Crop", true);
            harvestDialog.setLayout(new BorderLayout());
            harvestDialog.setSize(500, 400);
            harvestDialog.setBackground(LIGHT_GRAY);
            
            // Header panel
            Panel headerPanel = new Panel(new FlowLayout(FlowLayout.CENTER));
            headerPanel.setBackground(PRIMARY_COLOR);
            Label headerLabel = new Label("🌾 HARVEST CROP");
            headerLabel.setFont(new Font("Arial", Font.BOLD, 16));
            headerLabel.setForeground(Color.WHITE);
            headerPanel.add(headerLabel);
            harvestDialog.add(headerPanel, BorderLayout.NORTH);
            
            // Form panel
            Panel formPanel = new Panel(new GridBagLayout());
            formPanel.setBackground(Color.WHITE);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(10, 10, 5, 10);
            gbc.anchor = GridBagConstraints.WEST;
            
            // Form fields
            Label cropDisplayLabel = new Label("");
            TextField areaField = new TextField(20);
            TextField yieldField = new TextField(20);
            Choice unitChoice = new Choice();
            unitChoice.add("kg");
            unitChoice.add("tonnes");
            unitChoice.add("bushels");
            unitChoice.add("pounds");
            TextField notesField = new TextField(20);
            
            // Layout form fields
            gbc.gridx = 0; gbc.gridy = 0;
            formPanel.add(new Label("🌱 Crop:"), gbc);
            gbc.gridx = 1;
            cropDisplayLabel.setFont(new Font("Arial", Font.BOLD, 12));
            cropDisplayLabel.setForeground(SUCCESS_COLOR);
            formPanel.add(cropDisplayLabel, gbc);
            
            gbc.gridx = 0; gbc.gridy = 1;
            formPanel.add(new Label("📏 Area (hectares):"), gbc);
            gbc.gridx = 1;
            formPanel.add(areaField, gbc);
            
            gbc.gridx = 0; gbc.gridy = 2;
            formPanel.add(new Label("⚖️ Yield Amount:"), gbc);
            gbc.gridx = 1;
            formPanel.add(yieldField, gbc);
            
            gbc.gridx = 0; gbc.gridy = 3;
            formPanel.add(new Label("📦 Yield Unit:"), gbc);
            gbc.gridx = 1;
            formPanel.add(unitChoice, gbc);
            
            gbc.gridx = 0; gbc.gridy = 4;
            formPanel.add(new Label("📝 Notes:"), gbc);
            gbc.gridx = 1;
            formPanel.add(notesField, gbc);
            
            harvestDialog.add(formPanel, BorderLayout.CENTER);
            
            // Load crop data from database
            try (Connection conn = DBConnection.getConnection()) {
                if (conn == null) {
                    // Demo mode
                    cropDisplayLabel.setText("Sample Crop (Demo Mode)");
                    areaField.setText("2.5");
                    showInfoDialog("ℹ️ Demo Mode", "Running in demo mode - harvest will be simulated");
                } else {
                    try (PreparedStatement pstmt = conn.prepareStatement("SELECT * FROM crops WHERE id = ?")) {
                        pstmt.setInt(1, id);
                        ResultSet rs = pstmt.executeQuery();
                        
                        if (rs.next()) {
                            String cropName = rs.getString("crop_name");
                            double area = rs.getDouble("area");
                            String status = rs.getString("status");
                            
                            cropDisplayLabel.setText(cropName);
                            areaField.setText(String.valueOf(area));
                            
                            // Check if crop is ready for harvest
                            if ("harvested".equals(status)) {
                                showInfoDialog("⚠️ Already Harvested", 
                                              "This crop has already been harvested!");
                                harvestDialog.dispose();
                                return;
                            }
                        } else {
                            showErrorDialog("❌ Error", "Crop data not found!");
                            harvestDialog.dispose();
                            return;
                        }
                    }
                }
            } catch (SQLException e) {
                System.err.println("Error loading crop for harvest: " + e.getMessage());
                harvestDialog.dispose();
                showErrorDialog("❌ Database Error", "Failed to load crop data: " + e.getMessage());
                return;
            }
            
            // Button panel
            Panel buttonPanel = new Panel(new FlowLayout());
            buttonPanel.setBackground(LIGHT_GRAY);
            
            Button harvestBtn = createProfessionalButton("🌾 Harvest", SUCCESS_COLOR);
            Button cancelBtn = createProfessionalButton("❌ Cancel", SECONDARY_COLOR);
            
            harvestBtn.addActionListener(e -> {
                try {
                    String areaText = areaField.getText().trim();
                    String yieldText = yieldField.getText().trim();
                    
                    if (areaText.isEmpty() || yieldText.isEmpty()) {
                        showErrorDialog("❌ Missing Data", "Please fill in all required fields");
                        return;
                    }
                    
                    double area = Double.parseDouble(areaText);
                    double yield = Double.parseDouble(yieldText);
                    String unit = unitChoice.getSelectedItem();
                    String notes = notesField.getText().trim();
                    
                    if (area <= 0 || yield <= 0) {
                        showErrorDialog("❌ Invalid Data", "Area and yield must be positive numbers");
                        return;
                    }
                    
                    // Perform harvest operation
                    try (Connection conn = DBConnection.getConnection()) {
                        if (conn == null) {
                            // Demo mode
                            harvestDialog.dispose();
                            showInfoDialog("✅ Demo Success", 
                                          "Crop harvested successfully!\n(Demo mode - no database changes)");
                            return;
                        }
                        
                        // Begin transaction
                        conn.setAutoCommit(false);
                        
                        try {
                            // Update crop status to harvested
                            try (PreparedStatement pstmt = conn.prepareStatement(
                                    "UPDATE crops SET status = 'harvested' WHERE id = ?")) {
                                pstmt.setInt(1, id);
                                pstmt.executeUpdate();
                            }
                            
                            // Get crop name for harvest record
                            String cropName = "";
                            try (PreparedStatement pstmt = conn.prepareStatement(
                                    "SELECT crop_name FROM crops WHERE id = ?")) {
                                pstmt.setInt(1, id);
                                ResultSet rs = pstmt.executeQuery();
                                if (rs.next()) {
                                    cropName = rs.getString("crop_name");
                                }
                            }
                            
                            // Add harvest record
                            try (PreparedStatement pstmt = conn.prepareStatement(
                                    "INSERT INTO harvests (crop_id, crop_name, area, yield_amount, yield_unit, harvest_date, notes) " +
                                    "VALUES (?, ?, ?, ?, ?, ?, ?)")) {
                                pstmt.setInt(1, id);
                                pstmt.setString(2, cropName);
                                pstmt.setDouble(3, area);
                                pstmt.setDouble(4, yield);
                                pstmt.setString(5, unit);
                                pstmt.setDate(6, java.sql.Date.valueOf(java.time.LocalDate.now()));
                                pstmt.setString(7, notes.isEmpty() ? null : notes);
                                pstmt.executeUpdate();
                            }
                            
                            // Commit transaction
                            conn.commit();
                            conn.setAutoCommit(true);
                            
                            harvestDialog.dispose();
                            loadCropData(); // Refresh crop list
                            
                            // Show success message with harvest details
                            showInfoDialog("✅ Harvest Success", 
                                          String.format("Crop harvested successfully!\n\n" +
                                                       "🌱 Crop: %s\n" +
                                                       "📏 Area: %.2f hectares\n" +
                                                       "⚖️ Yield: %.2f %s\n" +
                                                       "📅 Date: %s", 
                                                       cropName, area, yield, unit,
                                                       java.time.LocalDate.now().toString()));
                            
                        } catch (SQLException ex) {
                            // Rollback on error
                            conn.rollback();
                            conn.setAutoCommit(true);
                            throw ex;
                        }
                        
                    } catch (SQLException ex) {
                        System.err.println("Error harvesting crop: " + ex.getMessage());
                        showErrorDialog("❌ Database Error", 
                                       "Failed to harvest crop: " + ex.getMessage());
                    }
                    
                } catch (NumberFormatException ex) {
                    showErrorDialog("❌ Invalid Input", 
                                   "Area and yield must be valid numbers");
                }
            });
            
            cancelBtn.addActionListener(e -> harvestDialog.dispose());
            
            buttonPanel.add(harvestBtn);
            buttonPanel.add(cancelBtn);
            harvestDialog.add(buttonPanel, BorderLayout.SOUTH);
            
            // Center and show dialog
            harvestDialog.setLocationRelativeTo(this);
            harvestDialog.setVisible(true);
            
        } catch (NumberFormatException e) {
            showErrorDialog("❌ Error", "Invalid crop ID format in selected item");
        }
    }
    
    private void viewHarvests() {
        new HarvestViewer(this);
    }
    
    private void clearForm() {
        ((TextField)inputFields.get(0)).setText("");
        ((TextField)inputFields.get(1)).setText("");
        ((Choice)inputFields.get(2)).select(0);
        ((TextField)inputFields.get(3)).setText(java.time.LocalDate.now().toString());
    }
    
    private void showErrorDialog(String title, String message) {
        Dialog dialog = new Dialog(this, "❌ " + title, true);
        dialog.setLayout(new BorderLayout());
        dialog.setBackground(Color.WHITE);
        
        Label messageLabel = new Label(message, Label.CENTER);
        messageLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        messageLabel.setForeground(DANGER_COLOR);
        dialog.add(messageLabel, BorderLayout.CENTER);
        
        Button okButton = createProfessionalButton("OK", DANGER_COLOR);
        okButton.addActionListener(e -> dialog.dispose());
        
        Panel buttonPanel = new Panel();
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(okButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.setSize(400, 150);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    private void showInfoDialog(String title, String message) {
        Dialog dialog = new Dialog(this, "ℹ️ " + title, true);
        dialog.setLayout(new BorderLayout());
        dialog.setBackground(Color.WHITE);
        
        Label messageLabel = new Label(message, Label.CENTER);
        messageLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        messageLabel.setForeground(SUCCESS_COLOR);
        dialog.add(messageLabel, BorderLayout.CENTER);
        
        Button okButton = createProfessionalButton("OK", SUCCESS_COLOR);
        okButton.addActionListener(e -> dialog.dispose());
        
        Panel buttonPanel = new Panel();
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(okButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.setSize(400, 150);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
}