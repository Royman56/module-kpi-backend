package com.sixbell.monitoring.modulekpi.api.infrastructure.util;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.springframework.test.context.junit.jupiter.SpringExtension;

/**
 * Test listener that ensures each individual test method starts with a clean database.
 * This provides complete test isolation by cleaning up data before each test method.
 */
@Slf4j
public class TestDataCleanupListener implements BeforeEachCallback {

    @Override
    public void beforeEach(ExtensionContext context) throws Exception {
        // Only run for test methods that use Spring context
        if (SpringExtension.getApplicationContext(context) != null) {
            try {
                TestDataCleanupUtil cleanupUtil = SpringExtension.getApplicationContext(context)
                        .getBean(TestDataCleanupUtil.class);
                
                // Only clean up if there's existing data that might interfere
                if (cleanupUtil.hasExistingData()) {
                    cleanupUtil.cleanupAllTestData();
                }
            } catch (Exception e) {
                // Log but don't fail the test - this is just a safety measure
                log.warn("Could not perform test cleanup: {}", e.getMessage());
            }
        }
    }
} 