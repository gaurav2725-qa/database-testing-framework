package com.db.automation.base;

import com.db.automation.connection.DatabaseManager;
import com.db.automation.utils.DatabaseUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

public class BaseTest {

    private static final Logger logger =
            LoggerFactory.getLogger(BaseTest.class);

    protected DatabaseUtils dbUtils;

    @BeforeClass
    public void setUp() {
        logger.info("===== TEST CLASS STARTING =====");
        DatabaseManager.getInstance();
        dbUtils = new DatabaseUtils();
        logger.info("Database initialised and schema loaded");
    }

    @AfterClass
    public void tearDown() {
        logger.info("===== TEST CLASS COMPLETE =====");
    }

    @AfterSuite(alwaysRun = true)
    public void closeDatabase() {
        DatabaseManager.getInstance().closeConnection();
    }
}