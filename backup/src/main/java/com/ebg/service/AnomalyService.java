package com.ebg.service;

import com.ebg.dao.ConsumptionReadingDAO;
import com.ebg.dao.SettingDAO;
import com.ebg.dao.impl.ConsumptionReadingDAOImpl;
import com.ebg.dao.impl.SettingDAOImpl;
import com.ebg.model.ConsumptionReading;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.DoubleSummaryStatistics;
import java.util.List;

public class AnomalyService {
    public static class DetectionResult {
        private boolean flagged;
        private double mean;
        private double stddev;
        private double thresholdSigma;
        private double currentKwh;

        public boolean isFlagged() { return flagged; }
        public double getMean() { return mean; }
        public double getStddev() { return stddev; }
        public double getThresholdSigma() { return thresholdSigma; }
        public double getCurrentKwh() { return currentKwh; }
    }

    private final ConsumptionReadingDAO readingDAO;
    private final SettingDAO settingDAO;

    public AnomalyService() {
        this.readingDAO = new ConsumptionReadingDAOImpl();
        this.settingDAO = new SettingDAOImpl();
    }

    public AnomalyService(ConsumptionReadingDAO readingDAO, SettingDAO settingDAO) {
        this.readingDAO = readingDAO;
        this.settingDAO = settingDAO;
    }

    public DetectionResult detectMonthlySpike(long customerId, int year, int month, int windowMonths) {
        double sigmaThreshold = settingDAO.findByName("anomaly_sigma_threshold").map(s -> parseDoubleSafe(s.getValue(), 2.0)).orElse(2.0);
        LocalDate currentMonth = LocalDate.of(year, month, 1);
        LocalDate from = currentMonth.minusMonths(windowMonths);
        List<ConsumptionReading> readings = readingDAO.findByCustomerAndRange(customerId, from, currentMonth.plusMonths(1));

        // Separate current from history
        Double current = null;
        List<Double> history = new ArrayList<>();
        for (ConsumptionReading r : readings) {
            if (r.getReadingMonth().equals(currentMonth) && r.getTouWindowId() == null) {
                current = (current == null ? r.getKwh() : current + r.getKwh());
            } else if (r.getReadingMonth().isBefore(currentMonth)) {
                // use monthly totals only (aggregate per month)
                if (r.getTouWindowId() == null) history.add(r.getKwh());
            }
        }

        DetectionResult res = new DetectionResult();
        double mean = 0.0, stddev = 0.0;
        if (!history.isEmpty()) {
            DoubleSummaryStatistics stats = history.stream().mapToDouble(Double::doubleValue).summaryStatistics();
            mean = stats.getAverage();
            double variance = 0.0;
            for (double v : history) variance += Math.pow(v - mean, 2);
            variance = variance / history.size();
            stddev = Math.sqrt(variance);
        }
        double currentVal = current == null ? 0.0 : current;
        boolean flagged = current != null && currentVal > mean + sigmaThreshold * stddev && history.size() >= Math.max(3, windowMonths / 2);

        res.flagged = flagged;
        res.mean = round2(mean);
        res.stddev = round2(stddev);
        res.thresholdSigma = sigmaThreshold;
        res.currentKwh = round2(currentVal);
        return res;
    }

    private static double parseDoubleSafe(String s, double def) { try { return Double.parseDouble(s); } catch (Exception e) { return def; } }
    private static double round2(double v) { return Math.round(v * 100.0) / 100.0; }
}


