# 🌾 Agricultural Monitoring System - Enterprise Edition

A enterprise-grade agricultural monitoring system with modern UI/UX design, comprehensive analytics, and real-time data management. Built using Java AWT with PostgreSQL for robust data storage, and Open-Meteo API for accurate weather data.

## ✨ Key Features

### 🏢 **Enterprise Dashboard**
- **Metrics Dashboard** with real-time KPIs
- **Dynamic Weather Refresh** with manual update capability
- **Color-coded Status Indicators** for system health
- **Real-time Crop & Alert Counters** with automatic updates

### 🌱 **Advanced Crop Management**
- **Crop Manager** with enterprise-grade UI
- **Comprehensive Harvest Tracking** with unit conversion support
- **Smart Soil Type Management** with dropdown selections
- **Location Integration** (Perundurai, Tamilnadu)
- **Multi-unit Yield Support** (kg, tonnes, bushels, pounds)

### 📊 **Harvest Analytics Dashboard**
- **Real-time Harvest Metrics** with automatic calculations
- **Unit Conversion Engine** for accurate yield totals
- **Analytics View** with performance indicators
- **Harvest Record Management** with detailed tracking
- **Average Yield per Hectare** calculations

### 🌦️ **Weather Integration**
- **Live Weather Data** from Open-Meteo API
- **Manual Weather Refresh** with feedback
- **Weather-based Alerts** and recommendations
- **Historical Weather Tracking** with visualization

### 🔔 **Smart Alert System**
- **Multi-level Alert Management** (Warning, Critical)
- **Database-integrated Alerts** with persistent storage
- **Alert Dialogs** with color coding
- **Automated Threshold Monitoring**

### 📈 **Data Visualization & Reports**
- **Interactive Data Graphs** with trend analysis
- **Report Generation**
- **Historical Data Analysis**

## 🛠️ System Requirements

- **Java**: JDK 8+ (Java 11+ recommended for optimal performance)
- **Database**: PostgreSQL Server 12+ 
- **JDBC Driver**: PostgreSQL JDBC Driver (included in lib folder)
- **Memory**: Minimum 512MB RAM (1GB+ recommended)
- **Network**: Internet connection for weather data
- **Display**: Minimum 1024x768 resolution (1200x800+ recommended)

## 🚀 Quick Start Guide

### Prerequisites Setup

1. **Install PostgreSQL Server**
   ```bash
   # Download from https://www.postgresql.org/download/
   # Or via package manager (Windows/macOS/Linux)
   ```

2. **Create Database & User**
   ```sql
   -- Connect as postgres superuser
   CREATE DATABASE agro_monitoring;
   CREATE USER agro_user WITH PASSWORD 'password';
   GRANT ALL PRIVILEGES ON DATABASE agro_monitoring TO agro_user;
   ```

3. **Configure Database Connection (Optional)**
   ```java
   private static final String URL = "jdbc:postgresql://localhost:5432/agro_monitoring";
   private static final String USER = "agro_user";
   private static final String PASSWORD = "password";
   ```

### Installation & Launch

#### Windows PowerShell:
```powershell
# Clone or download the project
cd Agricultural_Monitoring_System

# Compile all components
javac -cp "lib/*" src/*.java

# Launch the application
java -cp "lib/*;src" MainFrame
```

#### Linux/macOS:
```bash
# Clone or download the project
cd Agricultural_Monitoring_System

# Compile all components
javac -cp "lib/*" src/*.java

# Launch the application
java -cp "lib/*:src" MainFrame
```

## 🎯 Core Features & Capabilities

### 📊 Metrics Dashboard
- **Real-time Harvest Analytics**: Dynamic calculation with automatic unit conversion (kg ↔ tonnes ↔ pounds ↔ bushels)
- **Performance KPIs**: Yield per hectare, harvest efficiency, seasonal trends
- **Financial Tracking**: Revenue analysis, cost optimization, profit margins
- **Visual Indicators**: Color-coded status bars, progress meters, trend visualization

### 🌱 Advanced Crop Management  
- **Enterprise Crop Registration**: Crop database with detailed specifications
- **Smart Planting Scheduler**: Optimal timing based on weather and soil conditions
- **Growth Stage Monitoring**: Complete lifecycle tracking from seed to harvest
- **Resource Optimization**: Water, fertilizer, and pesticide usage management

### 🚜 Harvest Analytics Dashboard
- **Harvest Interface**: Enterprise dialogs with validation and error handling
- **Multi-Unit Conversion**: Seamless metric (kg/tonnes) ↔ imperial (pounds/bushels) conversion
- **Batch Processing**: Efficient large-scale harvest operation handling
- **Quality Assessment**: Harvest scoring and categorization system
- **Full Traceability**: Complete history with timestamps and operator tracking

### 🌤️ Intelligent Weather Integration
- **Real-time Data**: Open-Meteo API integration for accurate weather information
- **Extended Forecasting**: 7-day predictions for strategic planning
- **Smart Alerts**: Automated notifications for adverse weather conditions
- **Historical Analysis**: Weather pattern insights for seasonal optimization
- **Manual Refresh**: On-demand updates with UI feedback

### 🚨 Smart Alert & Notification System
- **Context-aware Alerts**: Intelligent notifications based on crop and weather conditions
- **Priority Management**: Critical, warning, and informational categorization
- **Custom Thresholds**: Configurable parameters for different crop types
- **Comprehensive Logging**: Complete alert history and tracking

### 📈 Advanced Data Visualization
- **Interactive Analytics**: Charts with trend analysis and insights
- **Multi-format Export**: Generate reports in PDF, CSV, and Excel formats  
- **Performance Metrics**: Detailed farm productivity and efficiency analysis
- **Comparative Reports**: Year-over-year and seasonal performance comparisons

## 🎨 UI Design

### Enterprise-Grade Interface
- **Modern Color Scheme**: Blue-gray theme with accent colors
- **Responsive Layout**: Adaptive design for different screen sizes
- **Intuitive Navigation**: User-friendly menu system and quick access buttons
- **Typography**: Clean, readable fonts optimized for data display

### Advanced User Experience
- **Real-time Updates**: Live data synchronization across all components
- **Error Handling**: Comprehensive validation and user-friendly error messages
- **Demo Mode Support**: Full functionality demonstration without database setup
- **Accessibility**: Keyboard navigation and screen reader compatibility

## 🏗️ System Architecture

### Core Components
- **`MainFrame.java`** — Enterprise dashboard with weather integration and metrics bar
- **`ProfessionalCropManager.java`** — Advanced crop management with harvest functionality
- **`HarvestViewer.java`** — Harvest analytics dashboard with real-time metrics
- **`DBConnection.java`** — Robust PostgreSQL connection with transaction support
- **`WeatherFetcher.java`** — Open-Meteo API integration with error handling
- **`DataVisualizer.java`** — Enhanced data visualization with charts
- **`AlertManager.java`** — Intelligent alert system with priority management
- **`ReportGenerator.java`** — Advanced reporting with multiple export formats
- **`SettingsWindow.java`** — configuration interface

### Database Schema
```sql
-- Crops table with enhanced tracking
CREATE TABLE crops (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(50),
    planted_date DATE,
    expected_harvest DATE,
    status VARCHAR(30) DEFAULT 'planted'
);

-- Harvests table with metrics
CREATE TABLE harvests (
    id SERIAL PRIMARY KEY,
    crop_id INTEGER REFERENCES crops(id),
    harvest_date DATE NOT NULL,
    quantity DECIMAL(10,3) NOT NULL,
    unit VARCHAR(20) NOT NULL,
    quality_score INTEGER CHECK (quality_score BETWEEN 1 AND 10),
    notes TEXT,
    operator_name VARCHAR(100)
);

-- Alerts table for comprehensive tracking
CREATE TABLE alerts (
    id SERIAL PRIMARY KEY,
    message TEXT NOT NULL,
    severity VARCHAR(20) DEFAULT 'info',
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    acknowledged BOOLEAN DEFAULT FALSE
);
```

## 📖 User Guide

### Getting Started
1. **Launch Application**: Run the compiled JAR or execute `MainFrame`
2. **Dashboard Overview**: View real-time weather, metrics, and system status
3. **Setup**: Configure database connection and system preferences

### Crop Management Workflow
1. **Add New Crops**: Use the crop registration interface
2. **Monitor Growth**: Track crop stages and resource requirements
3. **Schedule Activities**: Plan planting, maintenance, and harvest operations
4. **Record Harvests**: Use the enterprise harvest dialog with unit conversion

### Harvest Analytics
1. **View Metrics**: Monitor total harvest, yield rates, and performance KPIs
2. **Unit Conversion**: Switch between metric and imperial units seamlessly
3. **Generate Reports**: Export detailed analytics in multiple formats
4. **Track Quality**: Record and analyze harvest quality scores

### Weather Integration
1. **Real-time Updates**: View current weather conditions and forecasts
2. **Manual Refresh**: Update weather data on-demand with feedback
3. **Weather Alerts**: Receive notifications for adverse conditions
4. **Historical Data**: Analyze weather patterns for better planning

## 🔧 Technical Specifications

### Performance Characteristics
- **Database Queries**: Optimized SQL with indexing for fast data retrieval
- **Memory Usage**: Efficient memory management with garbage collection optimization
- **Response Time**: Sub-second response for most operations
- **Scalability**: Supports thousands of crops and harvest records

### API Integration
- **Weather API**: Open-Meteo REST API with JSON parsing
- **Rate Limiting**: Respectful API usage with built-in throttling
- **Error Handling**: Comprehensive fallback mechanisms and retry logic
- **Offline Mode**: Graceful degradation when API is unavailable

## 🚀 Advanced Features

### Capabilities
- **Multi-language Support**: Extensible localization framework
- **Custom Themes**: color schemes and branding options
- **Plugin Architecture**: Extensible system for custom modules
- **Enterprise Integration**: API endpoints for third-party system integration

### Security & Reliability
- **Data Validation**: Comprehensive input validation and sanitization
- **Transaction Safety**: ACID-compliant database operations
- **Error Recovery**: Automatic recovery from common failure scenarios
- **Audit Logging**: Complete activity tracking for compliance

## 📊 Sample Data & Demo Mode

The system includes comprehensive demo data showcasing all features:
- **Sample Crops**: Wheat, Corn, Tomatoes with realistic growth cycles
- **Harvest Records**: Historical data with various units and quality scores
- **Weather Simulation**: Realistic weather patterns and forecasts
- **Alert Examples**: Different alert types and severity levels

## 🛠️ Troubleshooting & Support

### Common Issues
- **Database Connection**: Verify PostgreSQL service and credentials
- **Weather API**: Check internet connection and API availability
- **Unit Conversion**: Ensure proper numeric formats for harvest quantities
- **UI Rendering**: Verify Java AWT support and display settings

### Performance Optimization
- **Database Tuning**: Index optimization and query performance
- **Memory Settings**: JVM heap size configuration for large datasets
- **Network Configuration**: Optimize API calls and connection pooling
- **UI Responsiveness**: Event dispatch thread optimization

### Getting Help
- **Debug Mode**: Enable detailed logging for troubleshooting
- **Error Reports**: Comprehensive error messages with solutions
- **Documentation**: Built-in help system and user guides
- **Community Support**: Active development and user community