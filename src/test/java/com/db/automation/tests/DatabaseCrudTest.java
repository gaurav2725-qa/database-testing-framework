package com.db.automation.tests;

import com.db.automation.base.BaseTest;
import com.db.automation.models.User;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.sql.SQLException;
import java.util.List;

@Feature("Database CRUD Operations")
public class DatabaseCrudTest extends BaseTest {

    private static final Logger logger =
            LoggerFactory.getLogger(DatabaseCrudTest.class);

    @Test
    @Story("Read")
    @Description("Verify all seeded users are retrievable")
    @Severity(SeverityLevel.CRITICAL)
    public void testGetAllUsers() throws SQLException {
        List<User> users = dbUtils.getAllUsers();

        Assert.assertNotNull(users,
                "Users list should not be null");
        Assert.assertEquals(users.size(), 4,
                "Should have 4 seeded users");

        logger.info("Retrieved {} users", users.size());
        users.forEach(u -> logger.info("  → {}", u));
    }

    @Test
    @Story("Read")
    @Description("Verify single user retrieval by ID")
    @Severity(SeverityLevel.CRITICAL)
    public void testGetUserById() throws SQLException {
        User user = dbUtils.getUserById(1);

        Assert.assertNotNull(user,
                "User should not be null");
        Assert.assertEquals(user.getName(), "John Smith");
        Assert.assertEquals(user.getEmail(), "john@test.com");
        Assert.assertEquals(user.getAge(), 20);
        Assert.assertEquals(user.getGrade(), "A");

        logger.info("Retrieved user: {}", user);
    }

    @Test
    @Story("Read")
    @Description("Verify user retrieval by email")
    @Severity(SeverityLevel.NORMAL)
    public void testGetUserByEmail() throws SQLException {
        User user = dbUtils.getUserByEmail("sarah@test.com");

        Assert.assertNotNull(user,
                "User should not be null");
        Assert.assertEquals(user.getName(), "Sarah Connor");
        Assert.assertEquals(user.getGrade(), "B");

        logger.info("Retrieved user by email: {}", user);
    }

    @Test
    @Story("Create")
    @Description("Verify new user insertion")
    @Severity(SeverityLevel.CRITICAL)
    public void testInsertUser() throws SQLException {
        User newUser = new User(
                "Gaurav SDET",
                "gaurav@test.com",
                28,
                "A"
        );

        int id = dbUtils.insertUser(newUser);

        Assert.assertTrue(id > 0,
                "Generated ID should be greater than 0");

        User retrieved = dbUtils.getUserById(id);
        Assert.assertNotNull(retrieved);
        Assert.assertEquals(retrieved.getName(), "Gaurav SDET");
        Assert.assertEquals(retrieved.getEmail(), "gaurav@test.com");
        Assert.assertEquals(retrieved.getAge(), 28);

        logger.info("Inserted and verified user with id: {}", id);
    }

    @Test
    @Story("Update")
    @Description("Verify user update operation")
    @Severity(SeverityLevel.NORMAL)
    public void testUpdateUser() throws SQLException {
        boolean updated = dbUtils.updateUser(1, "John Updated");

        Assert.assertTrue(updated,
                "Update should return true");

        User user = dbUtils.getUserById(1);
        Assert.assertEquals(user.getName(), "John Updated",
                "Name should be updated");

        logger.info("Updated user: {}", user);
    }

    @Test
    @Story("Delete")
    @Description("Verify user deletion operation")
    @Severity(SeverityLevel.NORMAL)
    public void testDeleteUser() throws SQLException {
        User toDelete = new User(
                "Delete Me",
                "delete@test.com",
                25,
                "C"
        );
        int id = dbUtils.insertUser(toDelete);
        Assert.assertTrue(id > 0);

        boolean deleted = dbUtils.deleteUser(id);
        Assert.assertTrue(deleted,
                "Delete should return true");

        User user = dbUtils.getUserById(id);
        Assert.assertNull(user,
                "User should be null after deletion");

        logger.info("Deleted user with id: {}", id);
    }
}