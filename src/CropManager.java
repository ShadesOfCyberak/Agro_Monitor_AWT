import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages crop data in the MySQL database
 * Provides UI for CRUD operations
 */
public class CropManager extends Frame {
    private List<Component> inputFields; // Changed to Component to support both TextField and Choice
    private java.awt.List cropList;
    private Button addButton, updateButton, deleteButton, closeButton;
    
    public CropManager() {
        // Initialize frame
        setTitle("Crop Management");
        setSize(600, 500);
        setLayout(new BorderLayout());
        
        // Initialize components
        initializeComponents();
        loadCropData();
        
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
        Label titleLabel = new Label("Crop Management", Label.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);
        
        // Form panel for input fields
        Panel formPanel = new Panel(new GridLayout(7, 2, 5, 10));
        formPanel.add(new Label("Crop Name:"));
        TextField cropNameField = new TextField(20);
        formPanel.add(cropNameField);
        
        formPanel.add(new Label("Area (hectares):"));
        TextField areaField = new TextField(20);
        formPanel.add(areaField);
        
        formPanel.add(new Label("Soil Type:"));
        Choice soilTypeChoice = new Choice();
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
        
        formPanel.add(new Label("Planting Date (YYYY-MM-DD):"));
        TextField plantingDateField = new TextField(20);
        // Default to today's date
        plantingDateField.setText(java.time.LocalDate.now().toString());
        formPanel.add(plantingDateField);
        
        formPanel.add(new Label("Status:"));
        Choice statusChoice = new Choice();
        statusChoice.add("growing");
        statusChoice.add("ready");
        statusChoice.add("harvested");
        formPanel.add(statusChoice);
        
        formPanel.add(new Label("Irrigation Needed:"));
        Checkbox irrigationCheckbox = new Checkbox("Yes");
        formPanel.add(irrigationCheckbox);
        
        // Store input fields in a list for easy access
        inputFields = new ArrayList<>();
        inputFields.add(cropNameField);
        inputFields.add(areaField);
        inputFields.add(soilTypeChoice); // Use the Choice component instead
        inputFields.add(plantingDateField);
        
        // Button panel
        Panel buttonPanel = new Panel();
        addButton = new Button("Add Crop");
        updateButton = new Button("Update Selected");
        deleteButton = new Button("Delete Selected");
        Button harvestButton = new Button("Harvest Crop");
        Button viewHarvestsButton = new Button("View Harvests");
        closeButton = new Button("Close");
        
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String cropName = cropNameField.getText();
                String areaStr = areaField.getText();
                String soilType = soilTypeChoice.getSelectedItem();
                boolean irrigationNeeded = irrigationCheckbox.getState();
                addCrop(cropName, areaStr, soilType, irrigationNeeded);
            }
        });
        
        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String cropName = cropNameField.getText();
                String areaStr = areaField.getText();
                String soilType = soilTypeChoice.getSelectedItem();
                boolean irrigationNeeded = irrigationCheckbox.getState();
                updateSelectedCrop(cropName, areaStr, soilType, irrigationNeeded);
            }
        });
        
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteSelectedCrop();
            }
        });
        
        harvestButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                harvestSelectedCrop();
            }
        });
        
        viewHarvestsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                viewHarvests();
            }
        });
        
        closeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(harvestButton);
        buttonPanel.add(viewHarvestsButton);
        buttonPanel.add(closeButton);
        
        // Create list for crops
        cropList = new java.awt.List(10);
        cropList.addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
                selectCrop();
            }
        });
        
        // Center panel with form and list
        Panel centerPanel = new Panel(new BorderLayout());
        centerPanel.add(formPanel, BorderLayout.NORTH);
        centerPanel.add(cropList, BorderLayout.CENTER);
        
        add(centerPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void loadCropData() {
        cropList.removeAll();
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM crops ORDER BY status, id")) {
            
            while (rs.next()) {
                int id = rs.getInt("id");
                String cropName = rs.getString("crop_name");
                double area = rs.getDouble("area");
                String soilType = rs.getString("soil_type");
                boolean irrigationNeeded = rs.getBoolean("irrigation_needed");
                String status = rs.getString("status");
                
                // Format date if present
                java.sql.Date plantingDate = rs.getDate("planting_date");
                String plantingDateStr = plantingDate != null ? plantingDate.toString() : "N/A";
                
                String listItem = String.format("[%d] %s - %.2f ha - %s - Status: %s - Planted: %s",
                                              id, cropName, area, soilType, status, plantingDateStr);
                cropList.add(listItem);
            }
            
        } catch (SQLException e) {
            System.err.println("Error loading crop data: " + e.getMessage());
            showErrorDialog("Database Error", "Failed to load crop data: " + e.getMessage());
        }
    }
    
    private void selectCrop() {
        int selectedIndex = cropList.getSelectedIndex();
        
        if (selectedIndex != -1) {
            try (Connection conn = DBConnection.getConnection();
                 Statement stmt = conn.createStatement()) {
                
                String selectedItem = cropList.getItem(selectedIndex);
                int id = Integer.parseInt(selectedItem.substring(1, selectedItem.indexOf(']')));
                
                ResultSet rs = stmt.executeQuery("SELECT * FROM crops WHERE id = " + id);
                
                if (rs.next()) {
                    // Update form fields
                    ((TextField)inputFields.get(0)).setText(rs.getString("crop_name"));
                    ((TextField)inputFields.get(1)).setText(String.valueOf(rs.getDouble("area")));
                    
                    // Update soil type dropdown
                    String soilType = rs.getString("soil_type");
                    Choice soilTypeChoice = (Choice)inputFields.get(2);
                    for (int i = 0; i < soilTypeChoice.getItemCount(); i++) {
                        if (soilTypeChoice.getItem(i).equals(soilType)) {
                            soilTypeChoice.select(i);
                            break;
                        }
                    }
                    
                    // Update planting date field
                    java.sql.Date plantingDate = rs.getDate("planting_date");
                    if (plantingDate != null) {
                        ((TextField)inputFields.get(3)).setText(plantingDate.toString());
                    } else {
                        ((TextField)inputFields.get(3)).setText(java.time.LocalDate.now().toString());
                    }
                    
                    // Update status Choice component
                    String status = rs.getString("status");
                    for (Component comp : ((Panel)getComponent(1)).getComponents()) {
                        if (comp instanceof Choice) {
                            Choice statusChoice = (Choice)comp;
                            for (int i = 0; i < statusChoice.getItemCount(); i++) {
                                if (statusChoice.getItem(i).equals(status)) {
                                    statusChoice.select(i);
                                    break;
                                }
                            }
                            break;
                        }
                    }
                    
                    // Find and update the checkbox
                    for (Component comp : ((Panel)getComponent(1)).getComponents()) {
                        if (comp instanceof Checkbox) {
                            ((Checkbox)comp).setState(rs.getBoolean("irrigation_needed"));
                            break;
                        }
                    }
                }
                
            } catch (SQLException e) {
                System.err.println("Error selecting crop: " + e.getMessage());
                showErrorDialog("Selection Error", "Failed to select crop: " + e.getMessage());
            }
        }
    }
    
    private void addCrop(String cropName, String areaStr, String soilType, boolean irrigationNeeded) {
        TextField plantingDateField = (TextField)inputFields.get(3);
        String plantingDateStr = plantingDateField.getText();
        
        if (cropName.isEmpty() || areaStr.isEmpty() || soilType.isEmpty() || plantingDateStr.isEmpty()) {
            showErrorDialog("Input Error", "Please fill all required fields");
            return;
        }
        
        try {
            double area = Double.parseDouble(areaStr);
            
            // Get the status from the Choice component
            String status = "growing";
            for (Component comp : ((Panel)getComponent(1)).getComponents()) {
                if (comp instanceof Choice) {
                    status = ((Choice)comp).getSelectedItem();
                    break;
                }
            }
            
            String sql = "INSERT INTO crops (crop_name, area, soil_type, planting_date, status, irrigation_needed) VALUES (?, ?, ?, ?, ?, ?)";
            
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                
                pstmt.setString(1, cropName);
                pstmt.setDouble(2, area);
                pstmt.setString(3, soilType);
                pstmt.setDate(4, java.sql.Date.valueOf(plantingDateStr));
                pstmt.setString(5, status);
                pstmt.setBoolean(6, irrigationNeeded);
                
                int rowsAffected = pstmt.executeUpdate();
                
                if (rowsAffected > 0) {
                    loadCropData();
                    clearForm();
                    showInfoDialog("Success", "Crop added successfully!");
                }
                
            } catch (SQLException e) {
                System.err.println("Error adding crop: " + e.getMessage());
                showErrorDialog("Database Error", "Failed to add crop: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                showErrorDialog("Input Error", "Invalid date format. Please use YYYY-MM-DD");
            }
            
        } catch (NumberFormatException e) {
            showErrorDialog("Input Error", "Area must be a valid number");
        }
    }
    
    private void updateSelectedCrop(String cropName, String areaStr, String soilType, boolean irrigationNeeded) {
        int selectedIndex = cropList.getSelectedIndex();
        
        if (selectedIndex == -1) {
            showErrorDialog("Selection Error", "Please select a crop to update");
            return;
        }
        
        TextField plantingDateField = (TextField)inputFields.get(3);
        String plantingDateStr = plantingDateField.getText();
        
        if (cropName.isEmpty() || areaStr.isEmpty() || soilType.isEmpty() || plantingDateStr.isEmpty()) {
            showErrorDialog("Input Error", "Please fill all required fields");
            return;
        }
        
        try {
            double area = Double.parseDouble(areaStr);
            
            String selectedItem = cropList.getItem(selectedIndex);
            int id = Integer.parseInt(selectedItem.substring(1, selectedItem.indexOf(']')));
            
            // Get the status from the Choice component
            String status = "growing";
            for (Component comp : ((Panel)getComponent(1)).getComponents()) {
                if (comp instanceof Choice) {
                    status = ((Choice)comp).getSelectedItem();
                    break;
                }
            }
            
            String sql = "UPDATE crops SET crop_name = ?, area = ?, soil_type = ?, planting_date = ?, status = ?, irrigation_needed = ? WHERE id = ?";
            
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                
                pstmt.setString(1, cropName);
                pstmt.setDouble(2, area);
                pstmt.setString(3, soilType);
                pstmt.setDate(4, java.sql.Date.valueOf(plantingDateStr));
                pstmt.setString(5, status);
                pstmt.setBoolean(6, irrigationNeeded);
                pstmt.setInt(7, id);
                
                int rowsAffected = pstmt.executeUpdate();
                
                if (rowsAffected > 0) {
                    loadCropData();
                    showInfoDialog("Success", "Crop updated successfully!");
                }
                
            } catch (SQLException e) {
                System.err.println("Error updating crop: " + e.getMessage());
                showErrorDialog("Database Error", "Failed to update crop: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                showErrorDialog("Input Error", "Invalid date format. Please use YYYY-MM-DD");
            }
            
        } catch (NumberFormatException e) {
            showErrorDialog("Input Error", "Area must be a valid number");
        }
    }
    
    private void deleteSelectedCrop() {
        int selectedIndex = cropList.getSelectedIndex();
        
        if (selectedIndex == -1) {
            showErrorDialog("Selection Error", "Please select a crop to delete");
            return;
        }
        
        String selectedItem = cropList.getItem(selectedIndex);
        int id = Integer.parseInt(selectedItem.substring(1, selectedItem.indexOf(']')));
        
        Dialog confirmDialog = new Dialog(this, "Confirm Delete", true);
        confirmDialog.setLayout(new BorderLayout());
        confirmDialog.add(new Label("Are you sure you want to delete this crop?"), BorderLayout.CENTER);
        
        Panel buttonPanel = new Panel();
        Button yesButton = new Button("Yes");
        Button noButton = new Button("No");
        
        yesButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                confirmDialog.dispose();
                
                try (Connection conn = DBConnection.getConnection();
                     PreparedStatement pstmt = conn.prepareStatement("DELETE FROM crops WHERE id = ?")) {
                    
                    pstmt.setInt(1, id);
                    int rowsAffected = pstmt.executeUpdate();
                    
                    if (rowsAffected > 0) {
                        loadCropData();
                        clearForm();
                        showInfoDialog("Success", "Crop deleted successfully!");
                    }
                    
                } catch (SQLException ex) {
                    System.err.println("Error deleting crop: " + ex.getMessage());
                    showErrorDialog("Database Error", "Failed to delete crop: " + ex.getMessage());
                }
            }
        });
        
        noButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                confirmDialog.dispose();
            }
        });
        
        buttonPanel.add(yesButton);
        buttonPanel.add(noButton);
        confirmDialog.add(buttonPanel, BorderLayout.SOUTH);
        
        confirmDialog.setSize(300, 150);
        confirmDialog.setVisible(true);
    }
    
    private void clearForm() {
        // Clear text fields
        ((TextField)inputFields.get(0)).setText(""); // crop name
        ((TextField)inputFields.get(1)).setText(""); // area
        
        // Reset soil type choice to first item
        ((Choice)inputFields.get(2)).select(0);
        
        // Reset planting date to today
        ((TextField)inputFields.get(3)).setText(java.time.LocalDate.now().toString());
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
    
    /**
     * Harvest the selected crop - moves the crop to harvested status
     * and adds an entry to the harvests table
     */
    private void harvestSelectedCrop() {
        int selectedIndex = cropList.getSelectedIndex();
        
        if (selectedIndex == -1) {
            showErrorDialog("Selection Error", "Please select a crop to harvest");
            return;
        }
        
        String selectedItem = cropList.getItem(selectedIndex);
        int id = Integer.parseInt(selectedItem.substring(1, selectedItem.indexOf(']')));
        
        // Create harvest dialog
        Dialog harvestDialog = new Dialog(this, "Harvest Crop", true);
        harvestDialog.setLayout(new BorderLayout());
        
        Panel formPanel = new Panel(new GridLayout(5, 2, 5, 10));
        
        formPanel.add(new Label("Crop:"));
        Label cropLabel = new Label("");
        formPanel.add(cropLabel);
        
        formPanel.add(new Label("Area (hectares):"));
        TextField areaField = new TextField(20);
        formPanel.add(areaField);
        
        formPanel.add(new Label("Yield Amount:"));
        TextField yieldField = new TextField(20);
        formPanel.add(yieldField);
        
        formPanel.add(new Label("Yield Unit:"));
        Choice unitChoice = new Choice();
        unitChoice.add("kg");
        unitChoice.add("tonnes");
        unitChoice.add("bushels");
        formPanel.add(unitChoice);
        
        formPanel.add(new Label("Notes:"));
        TextField notesField = new TextField(20);
        formPanel.add(notesField);
        
        harvestDialog.add(formPanel, BorderLayout.CENTER);
        
        // Load crop data
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("SELECT * FROM crops WHERE id = ?")) {
            
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                String cropName = rs.getString("crop_name");
                double area = rs.getDouble("area");
                
                cropLabel.setText(cropName);
                areaField.setText(String.valueOf(area));
            }
            
        } catch (SQLException e) {
            System.err.println("Error loading crop for harvest: " + e.getMessage());
            harvestDialog.dispose();
            showErrorDialog("Database Error", "Failed to load crop data: " + e.getMessage());
            return;
        }
        
        // Buttons
        Panel buttonPanel = new Panel();
        Button harvestButton = new Button("Harvest");
        Button cancelButton = new Button("Cancel");
        
        harvestButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    double area = Double.parseDouble(areaField.getText());
                    double yield = Double.parseDouble(yieldField.getText());
                    String unit = unitChoice.getSelectedItem();
                    String notes = notesField.getText();
                    
                    // Update crop status to harvested
                    try (Connection conn = DBConnection.getConnection()) {
                        // Begin transaction
                        conn.setAutoCommit(false);
                        
                        // Update crop status
                        try (PreparedStatement pstmt = conn.prepareStatement(
                                "UPDATE crops SET status = 'harvested' WHERE id = ?")) {
                            pstmt.setInt(1, id);
                            pstmt.executeUpdate();
                        }
                        
                        // Get crop name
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
                            pstmt.setString(7, notes);
                            pstmt.executeUpdate();
                        }
                        
                        // Commit transaction
                        conn.commit();
                        
                        harvestDialog.dispose();
                        loadCropData();
                        showInfoDialog("Success", "Crop harvested successfully!");
                        
                    } catch (SQLException ex) {
                        System.err.println("Error harvesting crop: " + ex.getMessage());
                        showErrorDialog("Database Error", "Failed to harvest crop: " + ex.getMessage());
                    }
                    
                } catch (NumberFormatException ex) {
                    showErrorDialog("Input Error", "Area and yield must be valid numbers");
                }
            }
        });
        
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                harvestDialog.dispose();
            }
        });
        
        buttonPanel.add(harvestButton);
        buttonPanel.add(cancelButton);
        harvestDialog.add(buttonPanel, BorderLayout.SOUTH);
        
        harvestDialog.setSize(400, 250);
        harvestDialog.setVisible(true);
    }
    
    /**
     * View all harvested crops
     */
    private void viewHarvests() {
        new HarvestViewer(this);
    }
}