package com.ebg.dao;

import com.ebg.model.Payment;
import java.util.List;

public interface PaymentDAO {
    List<Payment> findByBill(long billId);
}


