package com.ebg.service;

import com.ebg.dao.*;
import com.ebg.dao.impl.BillDAOImpl;
import com.ebg.model.*;
import com.ebg.util.Config;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Calculates monthly bills using slab rates with optional TOU multipliers.
 * MVP supports monthly totals; if per-TOU readings exist they are used.
 */
public class BillingService {
    private final TariffPlanDAO tariffPlanDAO;
    private final TariffSlabDAO tariffSlabDAO;
    private final TOUWindowDAO touWindowDAO;
    private final ConsumptionReadingDAO readingDAO;
    private final SettingDAO settingDAO;
    private final BillDAO billDAO;

    public BillingService(TariffPlanDAO tariffPlanDAO,
                          TariffSlabDAO tariffSlabDAO,
                          TOUWindowDAO touWindowDAO,
                          ConsumptionReadingDAO readingDAO,
                          SettingDAO settingDAO,
                          BillDAO billDAO) {
        this.tariffPlanDAO = tariffPlanDAO;
        this.tariffSlabDAO = tariffSlabDAO;
        this.touWindowDAO = touWindowDAO;
        this.readingDAO = readingDAO;
        this.settingDAO = settingDAO;
        this.billDAO = billDAO;
    }

    public BillingService(TariffPlanDAO tariffPlanDAO,
                          TariffSlabDAO tariffSlabDAO,
                          TOUWindowDAO touWindowDAO,
                          ConsumptionReadingDAO readingDAO,
                          SettingDAO settingDAO) {
        this(tariffPlanDAO, tariffSlabDAO, touWindowDAO, readingDAO, settingDAO, new BillDAOImpl());
    }

    public Bill calculateBill(long customerId, int year, int month, long tariffPlanId) {
        LocalDate billingMonth = LocalDate.of(year, month, 1);
        TariffPlan plan = tariffPlanDAO.findById(tariffPlanId).orElseThrow(() -> new IllegalArgumentException("Tariff plan not found"));
        List<TariffSlab> slabs = tariffSlabDAO.findByPlanId(plan.getId());
        slabs.sort(Comparator.comparingInt(TariffSlab::getSortOrder));

        // Read monthly readings; allow optional per-TOU breakdown
        List<ConsumptionReading> readings = readingDAO.findByCustomerAndRange(customerId, billingMonth, billingMonth.plusMonths(1));
        double totalKwh = readings.stream().mapToDouble(ConsumptionReading::getKwh).sum();

        // Compute energy charges: if per-TOU readings are present, apply multiplier per TOU window
        double energyCharges = 0.0;
        if (plan.isTou()) {
            List<TOUWindow> windows = touWindowDAO.findByPlanId(plan.getId());
            if (readings.stream().anyMatch(r -> r.getTouWindowId() != null)) {
                // Sum charges per TOU window with multiplier on slabbed base price proportionally to kWh
                for (ConsumptionReading r : readings) {
                    double baseCharge = applySlabs(slabs, r.getKwh());
                    double multiplier = 1.0;
                    if (r.getTouWindowId() != null) {
                        Optional<TOUWindow> w = windows.stream().filter(t -> t.getId().equals(r.getTouWindowId())).findFirst();
                        if (w.isPresent()) multiplier = w.get().getRateMultiplier();
                    }
                    energyCharges += baseCharge * multiplier;
                }
            } else if (!windows.isEmpty()) {
                // Fallback: split monthly kWh by simple ratio: OFF-PEAK 40%, PEAK 60% if names match, else average multiplier
                double peakMult = windows.stream().filter(w -> w.getName().toUpperCase().contains("PEAK")).mapToDouble(TOUWindow::getRateMultiplier).findFirst().orElse(1.0);
                double offPeakMult = windows.stream().filter(w -> w.getName().toUpperCase().contains("OFF")).mapToDouble(TOUWindow::getRateMultiplier).findFirst().orElse(1.0);
                double peakShare = 0.60;
                double offShare = 0.40;
                double basePeak = applySlabs(slabs, totalKwh * peakShare);
                double baseOff = applySlabs(slabs, totalKwh * offShare);
                energyCharges = basePeak * peakMult + baseOff * offPeakMult;
            } else {
                energyCharges = applySlabs(slabs, totalKwh);
            }
        } else {
            energyCharges = applySlabs(slabs, totalKwh);
        }

        // Fixed charge and tax (GST)
        double fixed = round(plan.getFixedCharge());
        double subtotal = round(energyCharges + fixed);
        // Read gst_percent from settings or plan description; default 0 for MVP
        double gstPercent = settingDAO.findByName("gst_percent").map(s -> parseDoubleSafe(s.getValue(), 0.0)).orElse(0.0);
        double tax = round(subtotal * gstPercent / 100.0);
        double total = round(subtotal + tax);

        Bill bill = new Bill();
        bill.setCustomerId(customerId);
        bill.setBillingMonth(billingMonth);
        bill.setIssueDate(billingMonth.plusDays(1));
        bill.setDueDate(billingMonth.plusDays(15));
        bill.setTariffPlanId(plan.getId());
        bill.setTotalKwh(totalKwh);
        bill.setAmountDue(total);
        bill.setStatus(Bill.Status.ISSUED);
        // Optional CO2 computation
        double co2Factor = parseDoubleSafe(Config.getOrDefault("co2_factor", "0.82"), 0.82);
        bill.setCo2Kg(round(totalKwh * co2Factor));

        return bill;
    }

    public long persistBill(Bill bill) {
        return billDAO.saveBill(bill);
    }

    private static double applySlabs(List<TariffSlab> slabs, double kwh) {
        double remaining = kwh;
        double cost = 0.0;
        for (TariffSlab s : slabs) {
            double lower = s.getMinKwh();
            Double upperObj = s.getMaxKwh();
            double band = upperObj == null ? Double.MAX_VALUE : Math.max(0.0, upperObj - lower);
            double applicable = Math.max(0.0, Math.min(remaining, band));
            if (kwh <= lower) continue; // below this slab's start
            cost += applicable * s.getRatePerKwh();
            remaining -= applicable;
            if (remaining <= 1e-9) break;
        }
        return round(cost);
    }

    private static double round(double v) {
        return BigDecimal.valueOf(v).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    private static double parseDoubleSafe(String s, double def) {
        try { return Double.parseDouble(s); } catch (Exception e) { return def; }
    }
}


