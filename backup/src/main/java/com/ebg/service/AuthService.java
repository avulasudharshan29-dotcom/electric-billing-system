package com.ebg.service;

import com.ebg.dao.UserDAO;
import com.ebg.dao.impl.UserDAOImpl;
import com.ebg.model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.util.Optional;

/**
 * Authentication service using jBCrypt for password hashing.
 */
public class AuthService {
    private final UserDAO userDAO;

    public AuthService() {
        this.userDAO = new UserDAOImpl();
    }

    public AuthService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public String hashPassword(String plain) {
        return BCrypt.hashpw(plain, BCrypt.gensalt(10));
    }

    public boolean verify(String plain, String hash) {
        if (plain == null || hash == null || hash.isBlank()) return false;
        return BCrypt.checkpw(plain, hash);
    }

    public long register(User user, String plainPassword) {
        user.setPasswordHash(hashPassword(plainPassword));
        return userDAO.create(user);
    }

    public Optional<User> login(String username, String password) {
        Optional<User> userOpt = userDAO.findByUsername(username);
        if (userOpt.isPresent() && verify(password, userOpt.get().getPasswordHash())) {
            return userOpt;
        }
        return Optional.empty();
    }
}


