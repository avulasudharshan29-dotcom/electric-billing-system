package com.ebg.integration;

import com.ebg.dao.impl.*;
import com.ebg.model.Bill;
import com.ebg.model.TariffPlan;
import com.ebg.service.BillingService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

public class BillingIntegrationTest {
    static BillingService svc;

    @BeforeAll
    static void setup() {
        svc = new BillingService(new TariffPlanDAOImpl(), new TariffSlabDAOImpl(), new TOUWindowDAOImpl(), new ConsumptionReadingDAOImpl(), new SettingDAOImpl(), new BillDAOImpl());
    }

    @Test
    void calculateAndPersistBill_forDemoCustomer_persistsBill() {
        long customerId = new CustomerDAOImpl().findByAccountNumber("ACC1001").orElseThrow().getId();
        TariffPlan plan = new TariffPlanDAOImpl().findByName("Residential-Std").orElseThrow();
        LocalDate lastMonth = LocalDate.now().withDayOfMonth(1).minusMonths(1);
        Bill bill = svc.calculateBill(customerId, lastMonth.getYear(), lastMonth.getMonthValue(), plan.getId());
        long id = svc.persistBill(bill);
        Assertions.assertTrue(id > 0);
        Assertions.assertTrue(new BillDAOImpl().findById(id).isPresent());
    }
}


