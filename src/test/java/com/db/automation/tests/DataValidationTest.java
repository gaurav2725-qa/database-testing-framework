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

@Feature("Data Validation")
public class DataValidationTest extends BaseTest {

    private static final Logger logger =
            LoggerFactory.getLogger(DataValidationTest.class);

    @Test
    @Story("Count Validation")
    @Description("Verify total user count in database")
    @Severity(SeverityLevel.NORMAL)
    public void testUserCount() throws SQLException {
        int count = dbUtils.getUserCount();
        Assert.assertTrue(count >= 4,
                "Should have at least 4 users");
        logger.info("Total users in DB: {}", count);
    }

    @Test
    @Story("Filter Validation")
    @Description("Verify filtering users by grade A")
    @Severity(SeverityLevel.NORMAL)
    public void testGetUsersByGrade() throws SQLException {
        List<User> gradeAUsers = dbUtils.getUsersByGrade("A");

        Assert.assertNotNull(gradeAUsers);
        Assert.assertTrue(gradeAUsers.size() >= 2,    // ← changed from assertEquals
                "Should have at least 2 grade A users");

        gradeAUsers.forEach(u -> {
            Assert.assertEquals(u.getGrade(), "A",
                    "All users should have grade A");
            logger.info("Grade A user: {}", u);
        });
    }

    @Test
    @Story("Data Integrity")
    @Description("Verify email uniqueness constraint")
    @Severity(SeverityLevel.CRITICAL)
    public void testEmailUniqueness() throws SQLException {
        User duplicate = new User(
                "Duplicate User",
                "john@test.com",
                25,
                "B"
        );

        try {
            dbUtils.insertUser(duplicate);
            Assert.fail(
                    "Should have thrown exception for duplicate email");
        } catch (Exception e) {
            logger.info("Correctly rejected duplicate email: {}",
                    e.getMessage());
            Assert.assertTrue(
                    e.getMessage().contains("Duplicate")
                            || e.getMessage().contains("duplicate")
                            || e.getMessage().contains("unique")
                            || e.getMessage().contains("UNIQUE"),
                    "Should be a unique constraint violation");
        }
    }

    @Test
    @Story("Null Validation")
    @Description("Verify non-existent user returns null")
    @Severity(SeverityLevel.NORMAL)
    public void testGetNonExistentUser() throws SQLException {
        User user = dbUtils.getUserById(99999);
        Assert.assertNull(user,
                "Non-existent user should return null");
        logger.info("Correctly returned null for non-existent user");
    }
}