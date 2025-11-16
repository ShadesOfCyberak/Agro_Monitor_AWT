import java.sql.*;

/**
 * Database connection utility for PostgreSQL
 */
public class DBConnection {
    // JDBC connection parameters
    private static final String URL = "jdbc:postgresql://localhost:5432/agro_monitoring";
    private static final String USER = "postgres"; // Change to default PostgreSQL user
    private static final String PASSWORD = "password";  // Change to default PostgreSQL password
    
    private static Connection connection = null;
    private static boolean demoMode = false;
    
    /**
     * Test the database connection without establishing a persistent connection
     * @return true if connection successful, false otherwise
     */
    public static boolean testConnection() {
        try {
            Class.forName("org.postgresql.Driver");
            try (Connection testConn = DriverManager.getConnection(URL, USER, PASSWORD)) {
                return true;
            }
        } catch (Exception e) {
            System.err.println("Database connection test failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Get a database connection
     * @return Connection object or null if in demo mode
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        if (demoMode) {
            System.out.println("Running in demo mode: database operations will not be performed");
            return null;
        }
        
        if (connection == null || connection.isClosed()) {
            try {
                // Load the PostgreSQL JDBC driver
                Class.forName("org.postgresql.Driver");
                
                try {
                    // Try to connect to the agro_monitoring database
                    connection = DriverManager.getConnection(URL, USER, PASSWORD);
                } catch (SQLException e) {
                    // If database doesn't exist, connect to the default 'postgres' database and create our database
                    if (e.getMessage().contains("database \"agro_monitoring\" does not exist")) {
                        System.out.println("Database 'agro_monitoring' does not exist. Creating it now...");
                        
                        // Connect to the default postgres database
                        Connection tempConn = DriverManager.getConnection(
                            "jdbc:postgresql://localhost:5432/postgres", USER, PASSWORD);
                        
                        Statement stmt = tempConn.createStatement();
                        // Create the agro_monitoring database
                        stmt.execute("CREATE DATABASE agro_monitoring");
                        stmt.close();
                        tempConn.close();
                        
                        // Now connect to the newly created database
                        connection = DriverManager.getConnection(URL, USER, PASSWORD);
                        System.out.println("Database 'agro_monitoring' created successfully!");
                    } else {
                        // For authentication errors or connection failures, switch to demo mode
                        if (e.getMessage().contains("password authentication failed") || 
                            e.getMessage().contains("Connection refused")) {
                            System.err.println("Database connection error: " + e.getMessage());
                            System.out.println("Switching to demo mode");
                            demoMode = true;
                            return null;
                        }
                        // For other errors, throw the exception
                        throw e;
                    }
                }
            } catch (ClassNotFoundException e) {
                System.err.println("PostgreSQL JDBC Driver not found: " + e.getMessage());
                System.out.println("Switching to demo mode");
                demoMode = true;
                return null;
            }
        }
        return connection;
    }
    
    /**
     * Initialize database schema if it doesn't exist
     */
    public static void initializeDatabase() {
        // In PostgreSQL, we need to create the database separately
        // We'll assume the database already exists and just create tables
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Check if crops table already exists
            boolean cropsTableExists = false;
            try (ResultSet rs = conn.getMetaData().getTables(null, null, "crops", null)) {
                cropsTableExists = rs.next();
            }
            
            // If exists, check if status column exists, if not, add it
            if (cropsTableExists) {
                boolean statusColumnExists = false;
                try (ResultSet rs = conn.getMetaData().getColumns(null, null, "crops", "status")) {
                    statusColumnExists = rs.next();
                }
                
                if (!statusColumnExists) {
                    // Add status column to existing table
                    stmt.execute("ALTER TABLE crops ADD COLUMN status VARCHAR(20) DEFAULT 'growing'");
                    stmt.execute("ALTER TABLE crops ADD COLUMN planting_date DATE");
                    System.out.println("Added status and planting_date columns to crops table");
                }
            } else {
                // Create crops table
                stmt.execute("CREATE TABLE IF NOT EXISTS crops (" +
                             "id SERIAL PRIMARY KEY, " +  // SERIAL is PostgreSQL's auto-incrementing int
                             "crop_name VARCHAR(50), " +
                             "area DECIMAL(10,2), " +
                             "soil_type VARCHAR(30), " +
                             "planting_date DATE, " +
                             "status VARCHAR(20) DEFAULT 'growing', " +  // growing, ready, harvested
                             "irrigation_needed BOOLEAN, " +
                             "last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
                System.out.println("Created crops table");
            }
            
            // Create harvests table
            stmt.execute("CREATE TABLE IF NOT EXISTS harvests (" +
                         "id SERIAL PRIMARY KEY, " +
                         "crop_id INTEGER REFERENCES crops(id), " +
                         "crop_name VARCHAR(50), " +
                         "area DECIMAL(10,2), " +
                         "yield_amount DECIMAL(10,2), " +
                         "yield_unit VARCHAR(20), " +
                         "harvest_date DATE, " +
                         "notes TEXT, " +
                         "harvest_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
            
            // Create alerts table
            stmt.execute("CREATE TABLE IF NOT EXISTS alerts (" +
                         "id SERIAL PRIMARY KEY, " +
                         "message TEXT, " +
                         "time TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                         "level VARCHAR(20))");
            
            // Create settings table
            stmt.execute("CREATE TABLE IF NOT EXISTS settings (" +
                         "id SERIAL PRIMARY KEY, " +
                         "setting_name VARCHAR(50) UNIQUE, " +
                         "setting_value VARCHAR(100), " +
                         "last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
            
            // Insert default settings if not exist - PostgreSQL syntax
            String insertDefaultSettings = 
                "INSERT INTO settings (setting_name, setting_value) " +
                "VALUES ('soil_moisture_threshold', '30'), " +
                "       ('temperature_threshold', '35'), " +
                "       ('rainfall_threshold', '50') " +
                "ON CONFLICT (setting_name) DO NOTHING";
            stmt.execute(insertDefaultSettings);
            
            System.out.println("Database initialized successfully");
            
        } catch (SQLException e) {
            System.err.println("Database initialization error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Close the database connection
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
}