package com.ebg.dao;

import com.ebg.model.Bill;
import java.util.List;
import java.util.Optional;

public interface BillDAO {
    Optional<Bill> findById(long id);
    Optional<Bill> findByCustomerAndMonth(long customerId, java.time.LocalDate billingMonth);
    List<Bill> findByCustomer(long customerId, int limit, int offset);
    long saveBill(Bill bill);
}


