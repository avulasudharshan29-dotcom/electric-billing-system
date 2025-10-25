package com.ebg.dao;

import com.ebg.model.ConsumptionReading;
import java.time.LocalDate;
import java.util.List;

public interface ConsumptionReadingDAO {
    List<ConsumptionReading> findByCustomerAndRange(long customerId, LocalDate fromMonthInclusive, LocalDate toMonthExclusive);
    long insertMonthly(long customerId, LocalDate readingMonth, double kwh, Long touWindowId);
}


