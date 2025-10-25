package com.ebg.util;

import com.ebg.dao.impl.CustomerDAOImpl;
import com.ebg.dao.impl.TariffPlanDAOImpl;
import com.ebg.dao.impl.TariffSlabDAOImpl;
import com.ebg.dao.impl.TOUWindowDAOImpl;
import com.ebg.model.Customer;
import com.ebg.model.TariffPlan;
import com.ebg.model.TariffSlab;
import com.ebg.model.TOUWindow;

import java.time.LocalDate;

public final class DemoDataLoader {
    private DemoDataLoader() {}

    public static void load() {
        // Safe re-run: only add if missing minimal plan and one customer
        TariffPlanDAOImpl planDAO = new TariffPlanDAOImpl();
        TariffPlan plan = planDAO.findByName("Demo-Plan").orElseGet(() -> {
            TariffPlan p = new TariffPlan();
            p.setName("Demo-Plan");
            p.setCurrency("USD");
            p.setFixedCharge(5.0);
            p.setEffectiveFrom(LocalDate.now().minusYears(1));
            p.setTou(true);
            planDAO.create(p);
            TariffSlabDAOImpl slabDAO = new TariffSlabDAOImpl();
            TariffSlab s1 = new TariffSlab(); s1.setTariffPlanId(p.getId()); s1.setMinKwh(0); s1.setMaxKwh(100.0); s1.setRatePerKwh(0.10); s1.setSortOrder(1); slabDAO.create(s1);
            TariffSlab s2 = new TariffSlab(); s2.setTariffPlanId(p.getId()); s2.setMinKwh(100); s2.setMaxKwh(300.0); s2.setRatePerKwh(0.15); s2.setSortOrder(2); slabDAO.create(s2);
            TariffSlab s3 = new TariffSlab(); s3.setTariffPlanId(p.getId()); s3.setMinKwh(300); s3.setMaxKwh(null); s3.setRatePerKwh(0.20); s3.setSortOrder(3); slabDAO.create(s3);
            TOUWindowDAOImpl touDAO = new TOUWindowDAOImpl();
            TOUWindow peak = new TOUWindow(); peak.setTariffPlanId(p.getId()); peak.setName("PEAK"); peak.setStartTime(java.time.LocalTime.of(6,0)); peak.setEndTime(java.time.LocalTime.of(22,0)); peak.setRateMultiplier(1.1); touDAO.create(peak);
            TOUWindow off = new TOUWindow(); off.setTariffPlanId(p.getId()); off.setName("OFF-PEAK"); off.setStartTime(java.time.LocalTime.of(22,0)); off.setEndTime(java.time.LocalTime.of(6,0)); off.setRateMultiplier(0.9); touDAO.create(off);
            return p;
        });

        CustomerDAOImpl customerDAO = new CustomerDAOImpl();
        if (customerDAO.findByAccountNumber("ACC-DEMO-1").isEmpty()) {
            Customer c = new Customer();
            c.setAccountNumber("ACC-DEMO-1");
            c.setName("Demo Customer");
            c.setActive(true);
            customerDAO.create(c);
        }
    }
}


