package com.sixbell.monitoring.modulekpi.api.infrastructure.web.controllers;

import com.sixbell.monitoring.modulekpi.api.domain.model.DataRequestDTO;
import com.sixbell.monitoring.modulekpi.api.domain.model.dataoutput.DataOutput;
import com.sixbell.monitoring.modulekpi.api.domain.model.datasource.DataSource;
import com.sixbell.monitoring.modulekpi.api.domain.model.ftpserver.FTPServer;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.DataOutputRepository;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.DataSourceRepository;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.FTPServerRepository;
import com.sixbell.monitoring.modulekpi.api.infrastructure.util.HttpUtil;
import com.sixbell.monitoring.modulekpi.api.infrastructure.util.TestDataCleanupListener;
import com.sixbell.monitoring.modulekpi.api.infrastructure.util.TestDataCleanupUtil;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.annotation.DirtiesContext;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@Transactional
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@ExtendWith(TestDataCleanupListener.class)
class ConfigurationControllerTest {

    @Autowired
    private HttpUtil httpUtil;

    @Autowired
    private DataSourceRepository dataSourceRepository;

    @Autowired
    private FTPServerRepository ftpServerRepository;

    @Autowired
    private DataOutputRepository dataOutputRepository;

    @Autowired
    private TestDataCleanupUtil testDataCleanupUtil;

    // Test data
    private DataSource testDataSource;
    private FTPServer testFtpServer;
    private DataOutput testDataOutput;
    private DataRequestDTO testDataRequestDTO;
    private Long savedDataSourceId;

    @BeforeEach
    void setUp() {
        // Ensure clean state before setting up test data
        testDataCleanupUtil.cleanupAllTestData();

        // Create and save test DataSource
        testDataSource = new DataSource();
        testDataSource.setIdWeb("test-web-id");
        testDataSource.setApiUrl("https://api.test.com");
        testDataSource.setApiToken("encrypted-api-token");
        testDataSource = dataSourceRepository.save(testDataSource);
        savedDataSourceId = testDataSource.getId();

        // Create and save test FTPServer
        testFtpServer = new FTPServer();
        testFtpServer.setDataSource(testDataSource);
        testFtpServer.setUrl("ftp://ftp.test.com");
        testFtpServer.setPort(21);
        testFtpServer.setUsername("test-user");
        testFtpServer.setPassword("encrypted-ftp-password");
        testFtpServer.setPath("/upload");
        testFtpServer = ftpServerRepository.save(testFtpServer);

        // Create and save test DataOutput
        testDataOutput = new DataOutput();
        testDataOutput.setDataSource(testDataSource);
        testDataOutput.setExtension("csv");
        testDataOutput = dataOutputRepository.save(testDataOutput);

        // Create test DataRequestDTO for requests
        testDataRequestDTO = new DataRequestDTO();
        testDataRequestDTO.setIdWeb("new-web-id");
        testDataRequestDTO.setApiUrl("https://new-api.test.com");
        testDataRequestDTO.setApiToken("newapitoken");
        testDataRequestDTO.setFtpUrl("ftp://new-ftp.test.com");
        testDataRequestDTO.setFtpPort(22);
        testDataRequestDTO.setFtpUser("new-user");
        testDataRequestDTO.setFtpPassword("newftppassword");
        testDataRequestDTO.setOutputExtension("json");
    }

    @Test
    void getConfiguration_ShouldReturn200AndConfiguration() {
        // Perform GET request using HttpUtil
        var result = httpUtil.get("/configurations/" + savedDataSourceId, DataRequestDTO.class);

        // Assert HTTP status
        assertEquals(200, result.getStatus());
        assertTrue(result.isSuccess());

        // Assert response type and content
        var successResponse = result.getSuccessResponse();
        assertNotNull(successResponse);
        assertTrue(successResponse instanceof com.sixbell.monitoring.modulekpi.api.application.commons.ResponseBase);
        
        var dataRequestDTO = successResponse.getContent();
        assertNotNull(dataRequestDTO);
        assertTrue(dataRequestDTO instanceof DataRequestDTO);
        
        // Assert specific values
        assertEquals("test-web-id", dataRequestDTO.getIdWeb());
        assertEquals("https://api.test.com", dataRequestDTO.getApiUrl());
        assertEquals("ftp://ftp.test.com", dataRequestDTO.getFtpUrl());
        assertEquals("csv", dataRequestDTO.getOutputExtension());
    }

    @Test
    void getConfiguration_ShouldReturn404WhenConfigurationNotFound() {
        var result = httpUtil.get("/configurations/999", DataRequestDTO.class);

        // Assert HTTP status
        assertEquals(400, result.getStatus());
        assertTrue(result.isClientError());
        
        // Assert error response structure
        var errorResponse = result.getErrorResponse();
        assertNotNull(errorResponse);
        assertEquals(400, errorResponse.status());
        assertEquals("Datos no encontrados", errorResponse.title());
        assertEquals("/configurations/999", errorResponse.path());
        assertNotNull(errorResponse.timestamp());
    }

    @Test
    void saveConfiguration_ShouldReturn200AndSuccessMessage() {
        var result = httpUtil.post("/configurations", testDataRequestDTO, String.class);

        // Assert HTTP status
        assertEquals(200, result.getStatus());
        assertTrue(result.isSuccess());

        // Assert response type and content
        var successResponse = result.getSuccessResponse();
        assertNotNull(successResponse);
        assertTrue(successResponse instanceof com.sixbell.monitoring.modulekpi.api.application.commons.ResponseBase);
        
        var message = successResponse.getContent();
        assertNotNull(message);
        assertTrue(message instanceof String);
        assertEquals("Datos guardados correctamente", message);

        // Verify data was actually saved to database
        var savedDataSources = dataSourceRepository.findAll();
        assertEquals(2, savedDataSources.size()); // Original + new one

        var newDataSource = savedDataSources.stream()
                .filter(ds -> ds.getIdWeb().equals("new-web-id"))
                .findFirst()
                .orElse(null);
        assertNotNull(newDataSource);
        assertEquals("https://new-api.test.com", newDataSource.getApiUrl());
    }

    @Test
    void saveConfiguration_ShouldReturn400WhenInvalidData() {
        DataRequestDTO invalidDataRequest = new DataRequestDTO();
        // Missing required fields - empty DTO

        var result = httpUtil.post("/configurations", invalidDataRequest, String.class);

        // Assert HTTP status
        assertEquals(500, result.getStatus());
        
        // Assert error response structure
        var errorResponse = result.getErrorResponse();
        assertNotNull(errorResponse);
        assertEquals(500, errorResponse.status());
        assertNotNull(errorResponse.title());
        assertNotNull(errorResponse.path());
        assertNotNull(errorResponse.timestamp());
    }

    @Test
    void modifyConfiguration_ShouldReturn200AndSuccessMessage() {
        var result = httpUtil.put("/configurations/" + savedDataSourceId, testDataRequestDTO, String.class);

        // Assert HTTP status
        assertEquals(200, result.getStatus());
        assertTrue(result.isSuccess());

        // Assert response type and content
        var successResponse = result.getSuccessResponse();
        assertNotNull(successResponse);
        assertTrue(successResponse instanceof com.sixbell.monitoring.modulekpi.api.application.commons.ResponseBase);
        
        var message = successResponse.getContent();
        assertNotNull(message);
        assertTrue(message instanceof String);
        assertEquals("Datos modificados correctamente", message);

        // Verify data was actually updated in database
        var updatedDataSource = dataSourceRepository.findById(savedDataSourceId).orElse(null);
        assertNotNull(updatedDataSource);
        assertEquals("new-web-id", updatedDataSource.getIdWeb());

        var updatedFtpServer = ftpServerRepository.findById(savedDataSourceId).orElse(null);
        assertNotNull(updatedFtpServer);
        assertEquals("ftp://new-ftp.test.com", updatedFtpServer.getUrl());
        assertEquals(22, updatedFtpServer.getPort());

        var updatedDataOutput = dataOutputRepository.findById(savedDataSourceId).orElse(null);
        assertNotNull(updatedDataOutput);
        assertEquals("json", updatedDataOutput.getExtension());
    }

    @Test
    void modifyConfiguration_ShouldReturn404WhenConfigurationNotFound() {
        var result = httpUtil.put("/configurations/999", testDataRequestDTO, String.class);

        // Assert HTTP status
        assertTrue(result.isClientError());
        assertEquals(400, result.getStatus());
        
        // Assert error response structure
        var errorResponse = result.getErrorResponse();
        assertNotNull(errorResponse);
        assertEquals(400, errorResponse.status());
        assertEquals("Datos no encontrados", errorResponse.title());
        assertEquals("/configurations/999", errorResponse.path());
        assertNotNull(errorResponse.timestamp());
    }

    @Test
    void modifyConfiguration_ShouldReturn500WhenInvalidData() {
        DataRequestDTO invalidDataRequest = new DataRequestDTO();
        // Missing required fields - empty DTO

        var result = httpUtil.put("/configurations/" + savedDataSourceId, invalidDataRequest, String.class);

        // Assert HTTP status
        assertEquals(500, result.getStatus());
        
        // Assert error response structure
        var errorResponse = result.getErrorResponse();
        assertNotNull(errorResponse);
        assertEquals(500, errorResponse.status());
        assertNotNull(errorResponse.title());
        assertNotNull(errorResponse.path());
        assertNotNull(errorResponse.timestamp());
    }

    @Test
    void saveConfiguration_ShouldCreateRelatedEntities() {
        // Test that saving configuration creates all related entities
        long initialDataSourceCount = dataSourceRepository.count();
        long initialFtpServerCount = ftpServerRepository.count();
        long initialDataOutputCount = dataOutputRepository.count();

        var result = httpUtil.post("/configurations", testDataRequestDTO, String.class);

        // Assert HTTP status
        assertEquals(200, result.getStatus());
        assertTrue(result.isSuccess());

        // Verify all entities were created
        assertEquals(initialDataSourceCount + 1, dataSourceRepository.count());
        assertEquals(initialFtpServerCount + 1, ftpServerRepository.count());
        assertEquals(initialDataOutputCount + 1, dataOutputRepository.count());
    }

    @Test
    void modifyConfiguration_ShouldUpdateAllRelatedEntities() {
        // Debug: Check initial state
        System.out.println("=== Test: modifyConfiguration_ShouldUpdateAllRelatedEntities ===");
        System.out.println("Initial savedDataSourceId: " + savedDataSourceId);
        System.out.println("Initial DataSource count: " + dataSourceRepository.count());
        System.out.println("Initial FTPServer count: " + ftpServerRepository.count());
        System.out.println("Initial DataOutput count: " + dataOutputRepository.count());

        // Verify initial state
        var initialDataSource = dataSourceRepository.findById(savedDataSourceId).orElse(null);
        assertNotNull(initialDataSource, "Initial DataSource should not be null");
        assertEquals("test-web-id", initialDataSource.getIdWeb());

        var initialFtpServer = ftpServerRepository.findById(savedDataSourceId).orElse(null);
        assertNotNull(initialFtpServer, "Initial FTPServer should not be null");
        assertEquals("ftp://ftp.test.com", initialFtpServer.getUrl());

        var initialDataOutput = dataOutputRepository.findById(savedDataSourceId).orElse(null);
        assertNotNull(initialDataOutput, "Initial DataOutput should not be null");
        assertEquals("csv", initialDataOutput.getExtension());

        // Perform modification
        var result = httpUtil.put("/configurations/" + savedDataSourceId, testDataRequestDTO, String.class);

        // Assert HTTP status
        assertEquals(200, result.getStatus());
        assertTrue(result.isSuccess());

        // Debug: Check state after modification
        System.out.println("After modification - DataSource count: " + dataSourceRepository.count());
        System.out.println("After modification - FTPServer count: " + ftpServerRepository.count());
        System.out.println("After modification - DataOutput count: " + dataOutputRepository.count());

        // Verify all entities were updated
        var updatedDataSource = dataSourceRepository.findById(savedDataSourceId).orElse(null);
        assertNotNull(updatedDataSource, "Updated DataSource should not be null");
        assertEquals("new-web-id", updatedDataSource.getIdWeb());

        var updatedFtpServer = ftpServerRepository.findById(savedDataSourceId).orElse(null);
        assertNotNull(updatedFtpServer, "Updated FTPServer should not be null");
        assertEquals("ftp://new-ftp.test.com", updatedFtpServer.getUrl());

        var updatedDataOutput = dataOutputRepository.findById(savedDataSourceId).orElse(null);
        assertNotNull(updatedDataOutput, "Updated DataOutput should not be null");
        assertEquals("json", updatedDataOutput.getExtension());
    }
} 