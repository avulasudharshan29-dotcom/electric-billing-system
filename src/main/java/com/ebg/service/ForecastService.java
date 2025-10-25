package com.ebg.service;

import com.ebg.dao.ConsumptionReadingDAO;
import com.ebg.dao.impl.ConsumptionReadingDAOImpl;
import com.ebg.model.ConsumptionReading;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class ForecastService {
    public static class ForecastPoint {
        public LocalDate month;
        public double mean;
        public double sigma;
        public double lower() { return mean - sigma; }
        public double upper() { return mean + sigma; }
    }

    private final ConsumptionReadingDAO readingDAO;

    public ForecastService() { this.readingDAO = new ConsumptionReadingDAOImpl(); }
    public ForecastService(ConsumptionReadingDAO readingDAO) { this.readingDAO = readingDAO; }

    public List<ForecastPoint> forecastNextMonths(long customerId, int months) {
        LocalDate now = LocalDate.now().withDayOfMonth(1);
        LocalDate from = now.minusMonths(36);
        List<ConsumptionReading> readings = readingDAO.findByCustomerAndRange(customerId, from, now.plusMonths(1));
        // Aggregate monthly totals ignoring TOU splits
        Map<LocalDate, Double> monthly = new TreeMap<>();
        for (ConsumptionReading r : readings) {
            if (r.getTouWindowId() != null) continue;
            monthly.merge(r.getReadingMonth(), r.getKwh(), Double::sum);
        }

        // Build month-of-year seasonal multipliers relative to global mean
        double globalMean = monthly.values().stream().mapToDouble(d -> d).average().orElse(0.0);
        double[] moyMean = new double[12];
        int[] moyCount = new int[12];
        for (Map.Entry<LocalDate, Double> e : monthly.entrySet()) {
            int m = e.getKey().getMonthValue() - 1;
            moyMean[m] += e.getValue();
            moyCount[m] += 1;
        }
        double[] seasonMult = new double[12];
        for (int i = 0; i < 12; i++) {
            double mean = moyCount[i] == 0 ? globalMean : (moyMean[i] / moyCount[i]);
            seasonMult[i] = globalMean == 0 ? 1.0 : (mean / globalMean);
            if (!Double.isFinite(seasonMult[i]) || seasonMult[i] <= 0) seasonMult[i] = 1.0;
        }

        // Forecast loop
        List<ForecastPoint> out = new ArrayList<>();
        LocalDate lastMonth = monthly.isEmpty() ? now.minusMonths(1) : monthly.keySet().stream().max(LocalDate::compareTo).get();
        Map<LocalDate, Double> series = new TreeMap<>(monthly);
        for (int i = 1; i <= months; i++) {
            LocalDate target = lastMonth.plusMonths(i);
            // SMA: use last 3 months if available; else use all so far
            List<Double> lastVals = new ArrayList<>();
            for (int back = 1; back <= 3; back++) {
                Double v = series.get(target.minusMonths(back));
                if (v != null) lastVals.add(v);
            }
            if (lastVals.isEmpty()) lastVals.addAll(series.values());
            double sma = lastVals.stream().mapToDouble(d -> d).average().orElse(globalMean);
            double seasonal = seasonMult[target.getMonthValue() - 1];
            double mean = sma * seasonal;
            // variance: std of lastVals
            double variance = 0.0;
            if (!lastVals.isEmpty()) {
                double lvMean = lastVals.stream().mapToDouble(d -> d).average().orElse(0);
                for (double v : lastVals) variance += Math.pow(v - lvMean, 2);
                variance = variance / lastVals.size();
            }
            double sigma = Math.sqrt(variance);
            ForecastPoint fp = new ForecastPoint();
            fp.month = target;
            fp.mean = round1(mean);
            fp.sigma = round1(sigma);
            out.add(fp);
            series.put(target, mean);
        }
        return out;
    }

    public List<String[]> getChartSeriesWithForecast(long customerId) {
        LocalDate now = LocalDate.now().withDayOfMonth(1);
        LocalDate from = now.minusMonths(12);
        List<ConsumptionReading> readings = readingDAO.findByCustomerAndRange(customerId, from, now.plusMonths(1));
        Map<LocalDate, Double> monthly = new TreeMap<>();
        for (ConsumptionReading r : readings) if (r.getTouWindowId() == null) monthly.merge(r.getReadingMonth(), r.getKwh(), Double::sum);

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM");
        List<String[]> points = new ArrayList<>();
        for (int i = 11; i >= 0; i--) {
            LocalDate m = now.minusMonths(i);
            Double v = monthly.get(m);
            points.add(new String[]{fmt.format(m), v == null ? "0" : String.format("%.1f", v)});
        }
        for (ForecastPoint fp : forecastNextMonths(customerId, 3)) {
            points.add(new String[]{fmt.format(fp.month), String.format("%.1f", fp.mean), String.format("%.1f", fp.lower()), String.format("%.1f", fp.upper())});
        }
        return points;
    }

    private static double round1(double v) { return Math.round(v * 10.0) / 10.0; }
}


