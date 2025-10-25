package com.ebg.ui;

import com.ebg.dao.*;
import com.ebg.dao.impl.*;
import com.ebg.model.Bill;
import com.ebg.model.Customer;
import com.ebg.service.BillingService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;

public class EnterUsageController {
    @FXML private ComboBox<Customer> customerCombo;
    @FXML private TextField yearField;
    @FXML private TextField monthField;
    @FXML private TextField unitsImportField;
    @FXML private TextField unitsExportField;
    @FXML private Label messageLabel;

    private final CustomerDAO customerDAO = new CustomerDAOImpl();
    private final ConsumptionReadingDAO readingDAO = new ConsumptionReadingDAOImpl();
    private final TariffPlanDAO planDAO = new TariffPlanDAOImpl();
    private final TariffSlabDAO slabDAO = new TariffSlabDAOImpl();
    private final TOUWindowDAO touDAO = new TOUWindowDAOImpl();
    private final SettingDAO settingDAO = null; // not used in this controller

    @FXML
    public void initialize() {
        List<Customer> customers = customerDAO.findAll(100, 0);
        ObservableList<Customer> items = FXCollections.observableArrayList(customers);
        customerCombo.setItems(items);
        customerCombo.setConverter(new javafx.util.StringConverter<>() {
            @Override public String toString(Customer c) { return c == null ? "" : c.getAccountNumber() + " - " + c.getName(); }
            @Override public Customer fromString(String s) { return null; }
        });
    }

    @FXML
    private void onBack(ActionEvent e) throws IOException {
        // Simple back to login for MVP
        URL fxmlUrl = getClass().getResource("/fxml/Login.fxml");
        Parent root = FXMLLoader.load(fxmlUrl);
        Stage stage = (Stage) customerCombo.getScene().getWindow();
        stage.setScene(new Scene(root, 420, 260));
    }

    @FXML
    private void onSubmit(ActionEvent e) {
        Customer customer = customerCombo.getValue();
        if (customer == null) { messageLabel.setText("Select a customer"); return; }
        int year;
        int month;
        double importKwh;
        double exportKwh = 0.0;
        try {
            year = Integer.parseInt(yearField.getText());
            month = Integer.parseInt(monthField.getText());
            importKwh = Double.parseDouble(unitsImportField.getText());
            if (!unitsExportField.getText().isBlank()) exportKwh = Double.parseDouble(unitsExportField.getText());
        } catch (Exception ex) { messageLabel.setText("Invalid numeric input"); return; }

        LocalDate m = LocalDate.of(year, month, 1);
        double netKwh = Math.max(0.0, importKwh - exportKwh);
        readingDAO.insertMonthly(customer.getId(), m, netKwh, null);

        // Resolve an active plan: pick the latest by effective_from
        long planId = planDAO.findAll(1, 0).stream().findFirst().map(com.ebg.model.TariffPlan::getId).orElseThrow(() -> new IllegalStateException("No tariff plan"));
        BillingService svc = new BillingService(planDAO, slabDAO, touDAO, readingDAO, settingName -> java.util.Optional.empty());
        Bill bill = svc.calculateBill(customer.getId(), year, month, planId);
        new BillDAOImpl().saveBill(bill);

        try {
            URL fxmlUrl = getClass().getResource("/fxml/BillDetails.fxml");
            Parent root = FXMLLoader.load(fxmlUrl);
            Stage stage = (Stage) customerCombo.getScene().getWindow();
            stage.setScene(new Scene(root, 700, 500));
        } catch (IOException ex) {
            messageLabel.setText("Failed to open bill details: " + ex.getMessage());
        }
    }
}


