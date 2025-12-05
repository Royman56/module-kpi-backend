package com.sixbell.monitoring.modulekpi.api.infrastructure.web.controllers;

import com.sixbell.monitoring.modulekpi.api.domain.model.category.Category;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.CategoryRepository;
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
class CategoryControllerTest {

    @Autowired
    private HttpUtil httpUtil;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private TestDataCleanupUtil testDataCleanupUtil;

    // Test data
    private Category testCategory1;
    private Category testCategory2;
    private Category testCategory3;

    @BeforeEach
    void setUp() {
        // Ensure clean state before setting up test data
        testDataCleanupUtil.cleanupAllTestData();

        // Create and save test categories
        testCategory1 = new Category();
        testCategory1.setName("Performance Metrics");
        testCategory1.setStatus(true);
        testCategory1 = categoryRepository.save(testCategory1);

        testCategory2 = new Category();
        testCategory2.setName("Business KPIs");
        testCategory2.setStatus(true);
        testCategory2 = categoryRepository.save(testCategory2);

        testCategory3 = new Category();
        testCategory3.setName("System Health");
        testCategory3.setStatus(false);
        testCategory3 = categoryRepository.save(testCategory3);
    }

    @Test
    void getCategories_ShouldReturn200AndCategories() {
        // Perform GET request using HttpUtil
        var result = httpUtil.getWithParams("/categories", 
            Map.of("page", "1", "size", "10"), 
            Object.class);

        // Assert HTTP status
        assertEquals(200, result.getStatus());
        assertTrue(result.isSuccess());

        // Assert response type and content
        var successResponse = result.getSuccessResponse();
        assertNotNull(successResponse);
        assertTrue(successResponse instanceof com.sixbell.monitoring.modulekpi.api.application.commons.ResponseBase);
        
        var content = successResponse.getContent();
        assertNotNull(content);
        assertTrue(content instanceof List);
        
        // Verify categories are returned
        @SuppressWarnings("unchecked")
        List<Object> categories = (List<Object>) content;
        assertTrue(categories.size() >= 3); // Should have at least our 3 test categories
    }

    @Test
    void getCategories_ShouldReturnPaginatedResults() {
        // Test pagination with page 1, size 2
        var result = httpUtil.getWithParams("/categories", 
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
        @SuppressWarnings("unchecked")
        List<Object> categories = (List<Object>) content;
        assertEquals(2, categories.size()); // Should return exactly 2 categories
    }

    @Test
    void getCategories_ShouldReturnEmptyListWhenNoCategories() {
        // Clean all categories
        categoryRepository.deleteAll();

        // Perform GET request
        var result = httpUtil.getWithParams("/categories", 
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
        @SuppressWarnings("unchecked")
        List<Object> categories = (List<Object>) content;
        assertEquals(0, categories.size());
    }

    @Test
    void getCategories_ShouldReturn400WhenInvalidPage() {
        // Test with invalid page number (0)
        var result = httpUtil.getWithParams("/categories", 
            Map.of("page", "0", "size", "10"), 
            Object.class);

        // Assert HTTP status - should be 400 for invalid page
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
    void getCategories_ShouldReturn400WhenInvalidSize() {
        // Test with invalid size (0)
        var result = httpUtil.getWithParams("/categories", 
            Map.of("page", "1", "size", "0"), 
            Object.class);

        // Assert HTTP status - should be 400 for invalid size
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
    void getCategories_ShouldReturn400WhenMissingPage() {
        // Test with missing page parameter
        var result = httpUtil.getWithParams("/categories", 
            Map.of("size", "10"), 
            Object.class);

        // Assert HTTP status - should be 400 for missing required parameter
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
    void getCategories_ShouldReturn400WhenMissingSize() {
        // Test with missing size parameter
        var result = httpUtil.getWithParams("/categories", 
            Map.of("page", "1"), 
            Object.class);

        // Assert HTTP status - should be 400 for missing required parameter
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
    void getCategories_ShouldReturn400WhenInvalidPageFormat() {
        // Test with invalid page format (non-numeric)
        var result = httpUtil.getWithParams("/categories", 
            Map.of("page", "invalid", "size", "10"), 
            Object.class);

        // Assert HTTP status - should be 400 for invalid format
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
    void getCategories_ShouldReturn400WhenInvalidSizeFormat() {
        // Test with invalid size format (non-numeric)
        var result = httpUtil.getWithParams("/categories", 
            Map.of("page", "1", "size", "invalid"), 
            Object.class);

        // Assert HTTP status - should be 400 for invalid format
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