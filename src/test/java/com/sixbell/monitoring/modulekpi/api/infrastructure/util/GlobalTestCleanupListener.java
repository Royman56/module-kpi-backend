package com.sixbell.monitoring.modulekpi.api.infrastructure.util;

import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.springframework.test.context.junit.jupiter.SpringExtension;

/**
 * Global test listener that ensures all tests start with a clean database.
 * This is a fallback mechanism to ensure no test data persists between test classes.
 */
public class GlobalTestCleanupListener implements BeforeAllCallback {

    @Override
    public void beforeAll(ExtensionContext context) throws Exception {
        // Only run for test classes that use Spring context
        if (SpringExtension.getApplicationContext(context) != null) {
            try {
                TestDataCleanupUtil cleanupUtil = SpringExtension.getApplicationContext(context)
                        .getBean(TestDataCleanupUtil.class);
                cleanupUtil.cleanupAllTestData();
            } catch (Exception e) {
                // Log but don't fail the test - this is just a safety measure
                System.err.println("Warning: Could not perform global test cleanup: " + e.getMessage());
            }
        }
    }
} 