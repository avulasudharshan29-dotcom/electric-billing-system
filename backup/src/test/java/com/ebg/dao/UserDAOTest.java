package com.ebg.dao;

import com.ebg.dao.impl.UserDAOImpl;
import com.ebg.model.User;
import com.ebg.util.DataSourceProvider;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Optional;

public class UserDAOTest {

    private static UserDAO userDAO;

    @BeforeAll
    static void setup() throws Exception {
        // Assumes test DB properties are set in application.properties
        // and schema + seed have been applied.
        DataSource ds = DataSourceProvider.get();
        try (Connection c = ds.getConnection(); Statement st = c.createStatement()) {
            // sanity query
            try (ResultSet rs = st.executeQuery("SELECT 1")) {
                if (!rs.next()) throw new IllegalStateException("DB not reachable");
            }
        }
        userDAO = new UserDAOImpl();
    }

    @AfterAll
    static void tearDown() {
        DataSourceProvider.close();
    }

    @Test
    void testFindByUsernameAdminExists() {
        Optional<User> admin = userDAO.findByUsername("admin");
        Assertions.assertTrue(admin.isPresent());
        Assertions.assertEquals(User.Role.ADMIN, admin.get().getRole());
    }

    @Test
    void testCreateAndDeleteUser() {
        User u = new User();
        u.setUsername("testuser_junit");
        u.setPasswordHash("dummyhash");
        u.setRole(User.Role.CONSUMER);
        long id = userDAO.create(u);
        Assertions.assertTrue(id > 0);

        Optional<User> fetched = userDAO.findById(id);
        Assertions.assertTrue(fetched.isPresent());
        Assertions.assertEquals("testuser_junit", fetched.get().getUsername());

        boolean deleted = userDAO.delete(id);
        Assertions.assertTrue(deleted);
        Assertions.assertTrue(userDAO.findById(id).isEmpty());
    }
}


