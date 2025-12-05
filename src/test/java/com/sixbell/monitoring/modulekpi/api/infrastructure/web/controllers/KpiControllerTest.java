package com.sixbell.monitoring.modulekpi.api.infrastructure.web.controllers;

import com.sixbell.monitoring.modulekpi.api.application.commons.ResponseBase;
import com.sixbell.monitoring.modulekpi.api.domain.model.category.Category;
import com.sixbell.monitoring.modulekpi.api.domain.model.kpi.Kpi;
import com.sixbell.monitoring.modulekpi.api.domain.model.metricsconfig.MetricsConfig;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.CategoryRepository;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.KpiRepository;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.MetricsConfigRepository;
import com.sixbell.monitoring.modulekpi.api.infrastructure.util.HttpUtil;
import com.sixbell.monitoring.modulekpi.api.infrastructure.util.TestDataCleanupListener;
import com.sixbell.monitoring.modulekpi.api.infrastructure.util.TestDataCleanupUtil;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@Transactional
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@ExtendWith(TestDataCleanupListener.class)
class KpiControllerTest {

    @Autowired
    private HttpUtil httpUtil;

    @Autowired
    private KpiRepository kpiRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private MetricsConfigRepository metricsConfigRepository;

    @Autowired
    private TestDataCleanupUtil testDataCleanupUtil;

    // Test data
    private Category testCategory;
    private MetricsConfig testMetricsConfig;
    private Kpi testKpi1;
    private Kpi testKpi2;
    private Kpi testKpi3;

    @BeforeEach
    void setUp() {
        // Ensure clean state before setting up test data
        testDataCleanupUtil.cleanupAllTestData();

        // Create and save test Category
        testCategory = new Category();
        testCategory.setName("Performance Metrics");
        testCategory.setStatus(true);
        testCategory = categoryRepository.save(testCategory);

        // Create and save test MetricsConfig
        testMetricsConfig = new MetricsConfig();
        testMetricsConfig.setSiteId("test-site-123");
        testMetricsConfig.setDateRange("last_30_days");
        testMetricsConfig = metricsConfigRepository.save(testMetricsConfig);

        // Create and save test KPIs
        testKpi1 = new Kpi();
        testKpi1.setName("Response Time KPI");
        testKpi1.setStatus(true);
        testKpi1.setCategory(testCategory);
        testKpi1.setConfig(testMetricsConfig);
        testKpi1.setMetrics(new ArrayList<>(List.of("response_time", "latency")));
        testKpi1 = kpiRepository.save(testKpi1);

        testKpi2 = new Kpi();
        testKpi2.setName("Throughput KPI");
        testKpi2.setStatus(true);
        testKpi2.setCategory(testCategory);
        testKpi2.setConfig(testMetricsConfig);
        testKpi2.setMetrics(new ArrayList<>(List.of("requests_per_second", "transactions_per_second")));
        testKpi2 = kpiRepository.save(testKpi2);

        testKpi3 = new Kpi();
        testKpi3.setName("Error Rate KPI");
        testKpi3.setStatus(false);
        testKpi3.setCategory(testCategory);
        testKpi3.setConfig(testMetricsConfig);
        testKpi3.setMetrics(new ArrayList<>(List.of("error_rate", "failure_rate")));
        testKpi3 = kpiRepository.save(testKpi3);
    }

    @Test
    void getKpis_ShouldReturn200AndKpis() {
        // Perform GET request using HttpUtil
        var result = httpUtil.getWithParams("/kpis",
            Map.of("page", "1", "size", "10"),
            Object.class);

        // Assert HTTP status
        assertEquals(200, result.getStatus());
        assertTrue(result.isSuccess());

        // Assert response type and content
        var successResponse = result.getSuccessResponse();
        assertNotNull(successResponse);
        assertTrue(successResponse instanceof ResponseBase);

        var content = successResponse.getContent();
        var page = successResponse.getPage();
        assertNotNull(content);
        assertTrue(content instanceof List); // Page object from Spring Data
        assertTrue(page instanceof ResponseBase.KPage);

        // Verify KPIs are returned

        ResponseBase.KPage pageContent = (ResponseBase.KPage) page;
        assertNotNull(pageContent);
        assertEquals(1, pageContent.number());
        assertEquals(3, pageContent.totalElements());
        assertEquals(1, pageContent.totalPages());
        assertEquals(10, pageContent.size());

        List<Object> kpis = (List<Object>) content;
        assertEquals(3, kpis.size()); // Should have our 3 test KPIs
    }

    @Test
    void getKpis_ShouldReturnPaginatedResults() {
        // Test pagination with page 1, size 2
        var result = httpUtil.getWithParams("/kpis", 
            Map.of("page", "1", "size", "2"), 
            Object.class);

        // Assert HTTP status
        assertEquals(200, result.getStatus());
        assertTrue(result.isSuccess());

        // Assert response type and content
        var successResponse = result.getSuccessResponse();
        assertNotNull(successResponse);
        
        var content = successResponse.getContent();
        assertNotNull(content);
        assertTrue(content instanceof List);
        
        // Verify pagination works
        List<Object> kpis = (List<Object>) content;
        assertEquals(2, kpis.size()); // Should return exactly 2 KPIs
    }

    @Test
    void getKpis_ShouldReturnEmptyListWhenNoKpis() {
        // Clean all KPIs
        kpiRepository.deleteAll();

        // Perform GET request
        var result = httpUtil.getWithParams("/kpis", 
            Map.of("page", "1", "size", "10"), 
            Object.class);

        // Assert HTTP status
        assertEquals(200, result.getStatus());
        assertTrue(result.isSuccess());

        // Assert response type and content
        var successResponse = result.getSuccessResponse();
        assertNotNull(successResponse);
        
        var content = successResponse.getContent();
        assertNotNull(content);

        assertTrue(content instanceof List);
        
        // Verify empty list is returned
        List<Object> kpis = (List<Object>) content;
        assertEquals(0, kpis.size());
    }

    @Test
    void getKpis_ShouldReturn500WhenInvalidPage() {
        // Test with invalid page number (0)
        var result = httpUtil.getWithParams("/kpis", 
            Map.of("page", "0", "size", "10"), 
            Object.class);

        // Assert HTTP status - should be 500 for invalid page
        assertEquals(400, result.getStatus());
        assertTrue(result.isClientError());
        
        // Assert error response structure
        var errorResponse = result.getErrorResponse();
        assertNotNull(errorResponse);
        assertEquals(400, errorResponse.status());
        assertNotNull(errorResponse.title());
        assertNotNull(errorResponse.path());
        assertNotNull(errorResponse.timestamp());
    }

    @Test
    void getKpis_ShouldReturn500WhenInvalidSize() {
        // Test with invalid size (0)
        var result = httpUtil.getWithParams("/kpis", 
            Map.of("page", "1", "size", "0"), 
            Object.class);

        // Assert HTTP status - should be 500 for invalid size
        assertEquals(400, result.getStatus());
        assertTrue(result.isClientError());
        
        // Assert error response structure
        var errorResponse = result.getErrorResponse();
        assertNotNull(errorResponse);
        assertEquals(400, errorResponse.status());
        assertNotNull(errorResponse.title());
        assertNotNull(errorResponse.path());
        assertNotNull(errorResponse.timestamp());
    }

    @Test
    void getKpis_ShouldReturn500WhenMissingPage() {
        // Test with missing page parameter
        var result = httpUtil.getWithParams("/kpis", 
            Map.of("size", "10"), 
            Object.class);

        // Assert HTTP status - should be 500 for missing required parameter
        assertEquals(500, result.getStatus());
        assertTrue(result.isServerError());
        
        // Assert error response structure
        var errorResponse = result.getErrorResponse();
        assertNotNull(errorResponse);
        assertEquals(500, errorResponse.status());
        assertNotNull(errorResponse.title());
        assertNotNull(errorResponse.path());
        assertNotNull(errorResponse.timestamp());
    }

    @Test
    void getKpis_ShouldReturn500WhenMissingSize() {
        // Test with missing size parameter
        var result = httpUtil.getWithParams("/kpis", 
            Map.of("page", "1"), 
            Object.class);

        // Assert HTTP status - should be 500 for missing required parameter
        assertEquals(500, result.getStatus());
        assertTrue(result.isServerError());
        
        // Assert error response structure
        var errorResponse = result.getErrorResponse();
        assertNotNull(errorResponse);
        assertEquals(500, errorResponse.status());
        assertNotNull(errorResponse.title());
        assertNotNull(errorResponse.path());
        assertNotNull(errorResponse.timestamp());
    }

    @Test
    void getKpis_ShouldReturn500WhenInvalidPageFormat() {
        // Test with invalid page format (non-numeric)
        var result = httpUtil.getWithParams("/kpis", 
            Map.of("page", "invalid", "size", "10"), 
            Object.class);

        // Assert HTTP status - should be 500 for invalid format
        assertEquals(500, result.getStatus());
        assertTrue(result.isServerError());
        
        // Assert error response structure
        var errorResponse = result.getErrorResponse();
        assertNotNull(errorResponse);
        assertEquals(500, errorResponse.status());
        assertNotNull(errorResponse.title());
        assertNotNull(errorResponse.path());
        assertNotNull(errorResponse.timestamp());
    }

    @Test
    void getKpis_ShouldReturn500WhenInvalidSizeFormat() {
        // Test with invalid size format (non-numeric)
        var result = httpUtil.getWithParams("/kpis", 
            Map.of("page", "1", "size", "invalid"), 
            Object.class);

        // Assert HTTP status - should be 500 for invalid format
        assertEquals(500, result.getStatus());
        assertTrue(result.isServerError());
        
        // Assert error response structure
        var errorResponse = result.getErrorResponse();
        assertNotNull(errorResponse);
        assertEquals(500, errorResponse.status());
        assertNotNull(errorResponse.title());
        assertNotNull(errorResponse.path());
        assertNotNull(errorResponse.timestamp());
    }
}
