## Electric Bill Generator

Java 17 + JavaFX desktop app with MySQL, HikariCP, PDF (PDFBox), QR (ZXing), bcrypt, forecasting, anomaly detection, and admin tools.

### Prerequisites
- Java 17 (JDK)
- Maven 3.8+
- MySQL 8.x (create database `ebg` and user as needed)

### Configure
Edit `src/main/resources/application.properties`:
- `db.url=jdbc:mysql://localhost:3306/ebg`
- `db.user`, `db.pass`
- `co2_factor=0.82` (or set `settings.co2_factor_kg_per_kwh` in DB)

### Initialize Database
```bash
mysql -u root -p ebg < db/schema.sql
mysql -u ebg_user -p ebg < db/seed_demo.sql
```

### Build
```bash
mvn clean package
```

This produces application artifacts under `target/`. To run the app, prefer the JavaFX plugin:

### Run (JavaFX plugin)
```bash
mvn javafx:run
```

Main class: `com.ebg.MainApp`. Login screen: `fxml/Login.fxml`.

### Demo
See `demo.md` for step-by-step demo (admin + consumer) and credentials.

### Project Structure
- `com.ebg.model` — domain models
- `com.ebg.dao` — data access layer (interfaces + JDBC impls)
- `com.ebg.service` — business logic (Auth, Billing, Report, Carbon, Anomaly, Forecast)
- `com.ebg.ui` — JavaFX controllers and UI screens
- `com.ebg.util` — utilities (Config, DataSource, DemoDataLoader)


