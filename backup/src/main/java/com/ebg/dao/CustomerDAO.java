package com.ebg.dao;

import com.ebg.model.Customer;
import java.util.List;
import java.util.Optional;

public interface CustomerDAO {
    Optional<Customer> findById(long id);
    Optional<Customer> findByAccountNumber(String accountNumber);
    List<Customer> searchByName(String like, int limit, int offset);
    List<Customer> findAll(int limit, int offset);
    long create(Customer customer);
    boolean update(Customer customer);
    boolean delete(long id);
}


