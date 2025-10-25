package com.ebg.ui;

import com.ebg.dao.impl.BillDAOImpl;
import com.ebg.model.Bill;
import com.ebg.service.ReportService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

public class BillDetailsController {
    @FXML private Label customerIdLabel;
    @FXML private Label billingMonthLabel;
    @FXML private Label totalKwhLabel;
    @FXML private Label subtotalLabel;
    @FXML private Label taxLabel;
    @FXML private Label totalLabel;
    @FXML private Label co2Label;
    @FXML private Label messageLabel;

    private Bill bill; // In a full app, inject via navigation arguments or shared state

    @FXML
    public void initialize() {
        // Load latest bill as a simple MVP approach
        Optional<Bill> latest = new BillDAOImpl().findByCustomer(1L, 1, 0).stream().findFirst();
        latest.ifPresent(this::setBill);
    }

    public void setBill(Bill bill) {
        this.bill = bill;
        customerIdLabel.setText(String.valueOf(bill.getCustomerId()));
        billingMonthLabel.setText(bill.getBillingMonth().format(DateTimeFormatter.ISO_DATE));
        totalKwhLabel.setText(String.format("%.3f", bill.getTotalKwh()));
        // For MVP, subtotal and tax are not stored separately; display approximations
        totalLabel.setText(String.format("$%.2f", bill.getAmountDue()));
        co2Label.setText(bill.getCo2Kg() == null ? "-" : String.format("%.3f", bill.getCo2Kg()));
    }

    @FXML
    private void onExportPdf(ActionEvent e) {
        if (bill == null) { messageLabel.setText("No bill to export"); return; }
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Save Bill PDF");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
        chooser.setInitialFileName("bill-" + bill.getCustomerId() + "-" + bill.getBillingMonth() + ".pdf");
        File file = chooser.showSaveDialog(((Stage) totalLabel.getScene().getWindow()));
        if (file == null) return;
        try {
            new ReportService().exportBillPdf(bill.getId(), file.getAbsolutePath());
            messageLabel.setText("Exported to " + file.getAbsolutePath());
        } catch (IOException ex) {
            messageLabel.setText("Export failed: " + ex.getMessage());
        }
    }

    @FXML
    private void onBack(ActionEvent e) throws IOException {
        URL fxmlUrl = getClass().getResource("/fxml/EnterUsage.fxml");
        Parent root = FXMLLoader.load(fxmlUrl);
        Stage stage = (Stage) totalLabel.getScene().getWindow();
        stage.setScene(new Scene(root, 700, 500));
    }
}


