package com.ebg.service;

import com.ebg.dao.*;
import com.ebg.dao.impl.*;
import com.ebg.model.*;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.common.BitMatrix;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * PDF export using PDFBox with slab/TOU breakdown and QR code for payment.
 */
public class ReportService {
    private final BillDAO billDAO = new BillDAOImpl();
    private final CustomerDAO customerDAO = new CustomerDAOImpl();
    private final TariffPlanDAO planDAO = new TariffPlanDAOImpl();
    private final TariffSlabDAO slabDAO = new TariffSlabDAOImpl();
    private final TOUWindowDAO touDAO = new TOUWindowDAOImpl();
    private final ConsumptionReadingDAO readingDAO = new ConsumptionReadingDAOImpl();

    public String exportBillPdf(long billId, String outputPath) throws IOException {
        Bill bill = billDAO.findById(billId).orElseThrow(() -> new IllegalArgumentException("Bill not found: " + billId));
        Customer customer = customerDAO.findById(bill.getCustomerId()).orElse(null);
        TariffPlan plan = planDAO.findById(bill.getTariffPlanId()).orElse(null);
        List<TariffSlab> slabs = plan == null ? List.of() : slabDAO.findByPlanId(plan.getId());
        slabs.sort(Comparator.comparingInt(TariffSlab::getSortOrder));
        List<TOUWindow> windows = plan != null && plan.isTou() ? touDAO.findByPlanId(plan.getId()) : List.of();
        List<ConsumptionReading> monthReadings = readingDAO.findByCustomerAndRange(bill.getCustomerId(), bill.getBillingMonth(), bill.getBillingMonth().plusMonths(1));

        List<Row> rows = buildBreakdownRows(slabs, windows, monthReadings);

        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);
            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                float y = 800;
                // Header
                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA_BOLD, 18);
                cs.newLineAtOffset(50, y);
                cs.showText("Electric Bill Generator");
                cs.endText();
                y -= 24;

                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA, 11);
                cs.newLineAtOffset(50, y);
                String cust = customer == null ? ("Customer ID: " + bill.getCustomerId()) : (customer.getName() + " (" + customer.getAccountNumber() + ")");
                cs.showText(cust);
                cs.endText();
                y -= 16;

                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA, 11);
                cs.newLineAtOffset(50, y);
                cs.showText("Billing Month: " + bill.getBillingMonth().format(DateTimeFormatter.ofPattern("MMM yyyy")));
                cs.endText();
                y -= 24;

                // Table header
                float tableLeft = 50;
                float[] colWidths = new float[]{220, 80, 80, 100}; // desc, units, rate, cost
                drawTableHeader(cs, tableLeft, y, colWidths, new String[]{"Description", "kWh", "Rate", "Cost"});
                y -= 20;

                // Rows
                for (Row r : rows) {
                    drawRow(cs, tableLeft, y, colWidths, new String[]{r.desc, fmt(r.kwh), r.rate == null ? "-" : ("$" + fmt(r.rate)), "$" + fmt(r.cost)});
                    y -= 18;
                }
                y -= 6;

                // Totals
                double subtotal = rows.stream().mapToDouble(rr -> rr.cost).sum() + (plan != null ? plan.getFixedCharge() : 0.0);
                double gstPercent = 0.0; // for brevity; could pull from settings
                double tax = round2(subtotal * gstPercent / 100.0);
                double total = round2(subtotal + tax);

                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA_BOLD, 12);
                cs.newLineAtOffset(tableLeft, y);
                cs.showText("Fixed Charge: $" + fmt(plan == null ? 0.0 : plan.getFixedCharge()));
                cs.endText();
                y -= 18;

                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA, 12);
                cs.newLineAtOffset(tableLeft, y);
                cs.showText("Subtotal: $" + fmt(subtotal));
                cs.endText();
                y -= 16;

                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA, 12);
                cs.newLineAtOffset(tableLeft, y);
                cs.showText("Tax (GST): $" + fmt(tax));
                cs.endText();
                y -= 16;

                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA_BOLD, 13);
                cs.newLineAtOffset(tableLeft, y);
                cs.showText("Total: $" + fmt(total));
                cs.endText();

                // CO2 badge
                y -= 26;
                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA, 11);
                cs.newLineAtOffset(tableLeft, y);
                cs.showText("CO2: " + fmt(bill.getCo2Kg() == null ? 0.0 : bill.getCo2Kg()) + " kg");
                cs.endText();

                // QR Code
                String payUrl = "https://pay.example/bill/" + bill.getId();
                PDImageXObject qrImg = toQrImage(doc, payUrl, 150);
                cs.drawImage(qrImg, 400, y - 60);

                // Footer URL
                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA_OBLIQUE, 9);
                cs.newLineAtOffset(400, y - 70 - 10);
                cs.showText(payUrl);
                cs.endText();
            }
            doc.save(outputPath);
        }
        return outputPath;
    }

    private static class Row {
        String desc; Double kwh; Double rate; Double cost;
    }

    private List<Row> buildBreakdownRows(List<TariffSlab> slabs, List<TOUWindow> windows, List<ConsumptionReading> monthReadings) {
        double total = monthReadings.stream().filter(r -> r.getTouWindowId() == null).mapToDouble(ConsumptionReading::getKwh).sum();
        List<Row> rows = new ArrayList<>();
        if (windows != null && !windows.isEmpty() && monthReadings.stream().anyMatch(r -> r.getTouWindowId() != null)) {
            // Per-TOU rows
            for (TOUWindow w : windows) {
                double kwh = monthReadings.stream().filter(r -> w.getId().equals(r.getTouWindowId())).mapToDouble(ConsumptionReading::getKwh).sum();
                if (kwh <= 0) continue;
                double cost = 0.0;
                double remaining = kwh;
                for (TariffSlab s : slabs) {
                    double lower = s.getMinKwh();
                    Double upperObj = s.getMaxKwh();
                    double band = upperObj == null ? Double.MAX_VALUE : Math.max(0.0, upperObj - lower);
                    double applicable = Math.max(0.0, Math.min(remaining, band));
                    if (kwh <= lower) continue;
                    cost += applicable * s.getRatePerKwh() * w.getRateMultiplier();
                    remaining -= applicable;
                    if (remaining <= 1e-9) break;
                }
                Row r = new Row();
                r.desc = w.getName(); r.kwh = round2(kwh); r.rate = null; r.cost = round2(cost);
                rows.add(r);
            }
        } else {
            // Slab rows based on total
            double remaining = total;
            for (TariffSlab s : slabs) {
                double lower = s.getMinKwh();
                Double upperObj = s.getMaxKwh();
                double band = upperObj == null ? Double.MAX_VALUE : Math.max(0.0, upperObj - lower);
                double applicable = Math.max(0.0, Math.min(remaining, band));
                if (total <= lower || applicable <= 0) continue;
                Row r = new Row();
                r.desc = slabLabel(lower, upperObj);
                r.kwh = round2(applicable);
                r.rate = s.getRatePerKwh();
                r.cost = round2(applicable * s.getRatePerKwh());
                rows.add(r);
                remaining -= applicable;
                if (remaining <= 1e-9) break;
            }
        }
        return rows;
    }

    private static String slabLabel(double lower, Double upper) {
        if (upper == null) return String.format("%.0f+ kWh", lower);
        return String.format("%.0f–%.0f kWh", lower, upper);
    }

    private static void drawTableHeader(PDPageContentStream cs, float left, float y, float[] colWidths, String[] headers) throws IOException {
        drawRow(cs, left, y, colWidths, headers);
    }

    private static void drawRow(PDPageContentStream cs, float left, float y, float[] colWidths, String[] values) throws IOException {
        float x = left;
        for (int i = 0; i < values.length; i++) {
            cs.beginText();
            cs.setFont(PDType1Font.HELVETICA, 11);
            cs.newLineAtOffset(x, y);
            cs.showText(values[i] == null ? "" : values[i]);
            cs.endText();
            x += colWidths[i];
        }
    }

    private static PDImageXObject toQrImage(PDDocument doc, String content, int size) throws IOException {
        try {
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix matrix = writer.encode(content, BarcodeFormat.QR_CODE, size, size);
            BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
            for (int x = 0; x < size; x++) {
                for (int y = 0; y < size; y++) {
                    img.setRGB(x, y, matrix.get(x, y) ? Color.BLACK.getRGB() : Color.WHITE.getRGB());
                }
            }
            return LosslessFactory.createFromImage(doc, img);
        } catch (WriterException e) {
            throw new IOException("Failed to generate QR", e);
        }
    }

    private static String fmt(double v) { return String.format("%.2f", v); }
    private static double round2(double v) { return Math.round(v * 100.0) / 100.0; }
}


