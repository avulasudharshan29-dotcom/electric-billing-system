package com.ebg.service;

import com.ebg.dao.SettingDAO;
import com.ebg.dao.impl.SettingDAOImpl;

public class CarbonService {
    private final SettingDAO settingDAO;

    public CarbonService() { this.settingDAO = new SettingDAOImpl(); }
    public CarbonService(SettingDAO settingDAO) { this.settingDAO = settingDAO; }

    public double computeCO2(double kwh) {
        double factor = settingDAO.findByName("co2_factor_kg_per_kwh")
                .map(s -> parseDoubleSafe(s.getValue(), 0.82))
                .orElse(0.82);
        return round2(kwh * factor);
    }

    private static double parseDoubleSafe(String s, double def) {
        try { return Double.parseDouble(s); } catch (Exception e) { return def; }
    }

    private static double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}


