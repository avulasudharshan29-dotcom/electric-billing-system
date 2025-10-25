# Smart Electricity Usage Monitor

A Java application that connects to a MySQL database, reads electricity usage data, detects anomalies (spikes), and shows desktop popup alerts when unusual usage is detected.

## Features

- 🔌 **Database Integration**: Connects to MySQL database to read usage data
- 📊 **Anomaly Detection**: Detects usage spikes using statistical analysis
- 🚨 **Popup Notifications**: Shows desktop alerts for anomalies
- 🎮 **Interactive Mode**: Test custom usage values
- 📈 **Historical Analysis**: Analyzes past usage patterns

## Project Structure

```
ElectricityUsageMonitor/
├── DBConnection.java              # Database connection handler
├── ElectricityUsageAnalyzer.java  # Core analysis logic
├── NotificationManager.java       # Popup notification system
├── Main.java                     # Application entry point
├── database_setup.sql            # Database schema and sample data
├── pom.xml                       # Maven configuration
└── README.md                     # This file
```

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- MySQL 8.0 or higher

## Setup Instructions

### 1. Database Setup

1. Start your MySQL server
2. Run the database setup script:
   ```sql
   mysql -u root -p < database_setup.sql
   ```
   Or copy and paste the contents of `database_setup.sql` into your MySQL client

### 2. Configure Database Connection

Edit `DBConnection.java` and update the database credentials:
```java
private static final String URL = "jdbc:mysql://localhost:3306/electricity_db";
private static final String USER = "root";
private static final String PASSWORD = "your_password"; // Change this
```

### 3. Build and Run

#### Using Maven:
```bash
# Compile the project
mvn clean compile

# Run the application
mvn exec:java -Dexec.mainClass="Main"

# Or create a fat JAR
mvn clean package
java -jar target/usage-monitor-1.0.0.jar
```

#### Using Java directly:
```bash
# Compile
javac -cp "mysql-connector-j-8.0.33.jar" *.java

# Run
java -cp ".:mysql-connector-j-8.0.33.jar" Main
```

## How It Works

1. **Data Loading**: The application loads historical usage data from the MySQL database
2. **Anomaly Detection**: For each data point, it compares against the average of the last 3 readings
3. **Threshold Analysis**: If current usage is 50% above the average, it's flagged as an anomaly
4. **Notifications**: 
   - **Anomaly**: Shows a blinking red popup with usage details
   - **Normal**: Shows a brief green notification
5. **Interactive Mode**: Allows testing with custom usage values

## Sample Data

The database includes sample data with a spike for testing:
- Normal usage: 4.2, 4.5, 5.0 kWh
- **Spike**: 9.8 kWh (triggers anomaly alert)
- Normal usage: 4.8, 5.2 kWh

## Customization

### Adjusting Anomaly Threshold
In `ElectricityUsageAnalyzer.java`, modify the threshold:
```java
double threshold = average * 1.5; // 50% above average
```

### Changing Notification Style
Modify `NotificationManager.java` to customize popup appearance, colors, and behavior.

### Adding More Data
Insert more records into the `usage_data` table:
```sql
INSERT INTO usage_data (timestamp, usage) VALUES
('2025-10-16 10:00:00', 4.1),
('2025-10-17 10:00:00', 12.5); -- Another spike
```

## Troubleshooting

### Database Connection Issues
- Ensure MySQL is running
- Check database credentials in `DBConnection.java`
- Verify the database and table exist

### Compilation Issues
- Ensure Java 17+ is installed
- Check Maven installation
- Verify MySQL connector JAR is available

### No Notifications Appearing
- Check if your system allows popup windows
- Ensure Java Swing is working properly
- Try running with administrator privileges

## License

This project is open source and available under the MIT License.
