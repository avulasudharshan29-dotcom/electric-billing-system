package com.ebg.ui;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.IOException;
import java.net.URL;

public class AdminPanelController {
    
    // Tariff management
    @FXML private TableView<Object> tariffTable;
    @FXML private TableColumn<Object, String> tariffIdColumn;
    @FXML private TableColumn<Object, String> tariffNameColumn;
    @FXML private TableColumn<Object, String> tariffRateColumn;
    @FXML private TableColumn<Object, String> tariffActionsColumn;
    
    // Customer management
    @FXML private TableView<Object> customerTable;
    @FXML private TableColumn<Object, String> customerIdColumn;
    @FXML private TableColumn<Object, String> customerNameColumn;
    @FXML private TableColumn<Object, String> customerEmailColumn;
    @FXML private TableColumn<Object, String> customerTariffColumn;
    
    @FXML
    public void initialize() {
        initializeTables();
    }
    
    private void initializeTables() {
        // Initialize tariff table
        tariffIdColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty("T001"));
        tariffNameColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty("Residential"));
        tariffRateColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty("$0.12/kWh"));
        tariffActionsColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty("Edit"));
        
        // Initialize customer table
        customerIdColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty("C001"));
        customerNameColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty("John Doe"));
        customerEmailColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty("john@example.com"));
        customerTariffColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty("Residential"));
        
        // Add sample data
        ObservableList<Object> tariffData = FXCollections.observableArrayList("Sample Tariff");
        tariffTable.setItems(tariffData);
        
        ObservableList<Object> customerData = FXCollections.observableArrayList("Sample Customer");
        customerTable.setItems(customerData);
    }
    
    // Navigation
    @FXML
    private void onBackToDashboard(ActionEvent event) {
        try {
            URL fxmlUrl = getClass().getResource("/fxml/AdminDashboard.fxml");
            Parent root = FXMLLoader.load(fxmlUrl);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root, 800, 600));
            stage.setTitle("Admin Dashboard");
            stage.show();
        } catch (IOException e) {
            showAlert("Error", "Failed to return to dashboard: " + e.getMessage());
        }
    }
    
    // Tariff management
    @FXML
    private void onAddTariff(ActionEvent event) {
        showAlert("Add Tariff", "Add new tariff plan form will be displayed here.\n\nFeatures:\n- Set tariff name\n- Configure rates per kWh\n- Set validity period\n- Add special conditions");
    }
    
    @FXML
    private void onEditTariff(ActionEvent event) {
        showAlert("Edit Tariff", "Edit existing tariff plan form will be displayed here.\n\nYou can modify:\n- Tariff rates\n- Validity period\n- Special conditions\n- Tariff name");
    }
    
    @FXML
    private void onDeleteTariff(ActionEvent event) {
        showAlert("Delete Tariff", "Delete tariff confirmation dialog will be displayed here.\n\nWarning: This action cannot be undone!");
    }
    
    // Customer management
    @FXML
    private void onAddCustomer(ActionEvent event) {
        showAlert("Add Customer", "Add new customer form will be displayed here.\n\nRequired information:\n- Customer name\n- Email address\n- Contact details\n- Tariff plan assignment");
    }
    
    @FXML
    private void onEditCustomer(ActionEvent event) {
        showAlert("Edit Customer", "Edit customer information form will be displayed here.\n\nYou can modify:\n- Personal details\n- Contact information\n- Tariff plan\n- Account status");
    }
    
    @FXML
    private void onViewCustomer(ActionEvent event) {
        showAlert("View Customer", "Customer details view will be displayed here.\n\nInformation shown:\n- Personal details\n- Usage history\n- Billing information\n- Account status");
    }
    
    // System settings
    @FXML
    private void onConfigureBilling(ActionEvent event) {
        showAlert("Configure Billing", "Billing cycle configuration will be displayed here.\n\nSettings:\n- Billing frequency\n- Due dates\n- Late payment penalties\n- Payment methods");
    }
    
    @FXML
    private void onSetDefaultRates(ActionEvent event) {
        showAlert("Set Default Rates", "Default rate configuration will be displayed here.\n\nOptions:\n- Base electricity rates\n- Peak/off-peak rates\n- Seasonal adjustments\n- Tax rates");
    }
    
    @FXML
    private void onDatabaseSettings(ActionEvent event) {
        showAlert("Database Settings", "Database configuration will be displayed here.\n\nSettings:\n- Connection parameters\n- Backup schedules\n- Data retention policies\n- Performance tuning");
    }
    
    @FXML
    private void onBackupData(ActionEvent event) {
        showAlert("Backup Data", "Data backup process will be initiated here.\n\nBackup includes:\n- Customer data\n- Usage records\n- Billing information\n- System settings");
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}