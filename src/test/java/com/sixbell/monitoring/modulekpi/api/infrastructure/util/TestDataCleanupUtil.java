package com.sixbell.monitoring.modulekpi.api.infrastructure.util;

import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Utility class for cleaning up test data across all repositories.
 * Ensures all tests start with a clean database state.
 */
@Component
public class TestDataCleanupUtil {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private DataOutputRepository dataOutputRepository;

    @Autowired
    private DataSourceRepository dataSourceRepository;

    @Autowired
    private FTPServerRepository ftpServerRepository;

    @Autowired
    private KpiRepository kpiRepository;

    @Autowired
    private MetricsConfigRepository metricsConfigRepository;

    /**
     * Cleans up all test data from all repositories in the correct order
     * to respect foreign key constraints.
     */
    public void cleanupAllTestData() {
        // Clean up in order to respect foreign key constraints
        // 1. First clean up entities that depend on others
        kpiRepository.deleteAll();
        dataOutputRepository.deleteAll();
        ftpServerRepository.deleteAll();
        
        // 2. Then clean up independent entities
        categoryRepository.deleteAll();
        metricsConfigRepository.deleteAll();
        dataSourceRepository.deleteAll();
    }

    /**
     * Verifies that all repositories are empty.
     * Useful for debugging test data issues.
     */
    public void verifyDatabaseIsClean() {
        long kpiCount = kpiRepository.count();
        long dataOutputCount = dataOutputRepository.count();
        long ftpServerCount = ftpServerRepository.count();
        long categoryCount = categoryRepository.count();
        long metricsConfigCount = metricsConfigRepository.count();
        long dataSourceCount = dataSourceRepository.count();

        if (kpiCount > 0 || dataOutputCount > 0 || ftpServerCount > 0 || 
            categoryCount > 0 || metricsConfigCount > 0 || dataSourceCount > 0) {
            throw new RuntimeException("Database is not clean! Found: " +
                    "KPI=" + kpiCount + ", " +
                    "DataOutput=" + dataOutputCount + ", " +
                    "FTPServer=" + ftpServerCount + ", " +
                    "Category=" + categoryCount + ", " +
                    "MetricsConfig=" + metricsConfigCount + ", " +
                    "DataSource=" + dataSourceCount);
        }
    }

    /**
     * Checks if there's any existing data in the repositories that might interfere with tests.
     * @return true if there's existing data, false if all repositories are empty
     */
    public boolean hasExistingData() {
        long totalCount = kpiRepository.count() + 
                         dataOutputRepository.count() + 
                         ftpServerRepository.count() + 
                         categoryRepository.count() + 
                         metricsConfigRepository.count() + 
                         dataSourceRepository.count();
        return totalCount > 0;
    }

    /**
     * Cleans up only the repositories used by a specific test class.
     * Use this when you only need to clean specific entities.
     */
    public void cleanupConfigurationTestData() {
        dataOutputRepository.deleteAll();
        ftpServerRepository.deleteAll();
        dataSourceRepository.deleteAll();
    }

    public void cleanupSummaryTestData() {
        kpiRepository.deleteAll();
        categoryRepository.deleteAll();
        dataOutputRepository.deleteAll();
        ftpServerRepository.deleteAll();
        dataSourceRepository.deleteAll();
        metricsConfigRepository.deleteAll();
    }

    public void cleanupFTPServerTestData() {
        ftpServerRepository.deleteAll();
        dataSourceRepository.deleteAll();
    }
} 