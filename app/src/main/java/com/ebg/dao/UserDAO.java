package com.ebg.dao;

import com.ebg.model.User;
import java.util.List;
import java.util.Optional;

public interface UserDAO {
    Optional<User> findById(long id);
    Optional<User> findByUsername(String username);
    List<User> findAll(int limit, int offset);
    long create(User user);
    boolean update(User user);
    boolean delete(long id);
}


