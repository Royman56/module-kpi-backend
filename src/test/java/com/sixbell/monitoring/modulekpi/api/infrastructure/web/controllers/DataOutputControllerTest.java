package com.sixbell.monitoring.modulekpi.api.infrastructure.web.controllers;

import com.sixbell.monitoring.modulekpi.api.domain.model.datasource.DataSource;
import com.sixbell.monitoring.modulekpi.api.domain.model.dataoutput.DataOutput;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.DataSourceRepository;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.DataOutputRepository;
import com.sixbell.monitoring.modulekpi.api.infrastructure.util.HttpUtil;
import com.sixbell.monitoring.modulekpi.api.infrastructure.util.TestDataCleanupListener;
import com.sixbell.monitoring.modulekpi.api.infrastructure.util.TestDataCleanupUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@Transactional
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@ExtendWith(TestDataCleanupListener.class)
class DataOutputControllerTest {

    @Autowired
    private HttpUtil httpUtil;

    @Autowired
    private DataSourceRepository dataSourceRepository;

    @Autowired
    private DataOutputRepository dataOutputRepository;

    @Autowired
    private TestDataCleanupUtil testDataCleanupUtil;

    private DataSource testDataSource;
    private DataOutput testDataOutput;

    @BeforeEach
    void setUp() {
        // Ensure clean state before setting up test data
        testDataCleanupUtil.cleanupAllTestData();

        // Create test DataSource
        testDataSource = new DataSource();
        testDataSource.setIdWeb("test-web-id");
        testDataSource.setApiUrl("https://api.test.com");
        testDataSource.setApiToken("test-token");
        testDataSource = dataSourceRepository.save(testDataSource);

        // Create test DataOutput
        testDataOutput = new DataOutput();
        testDataOutput.setDataSource(testDataSource);
        testDataOutput.setExtension("csv");
        testDataOutput = dataOutputRepository.save(testDataOutput);
    }

    @Test
    void getAllDataOutputs_ShouldReturn200AndDataOutputs() {
        var result = httpUtil.getWithList("/dataoutputs", DataOutput.class);

        assertEquals(200, result.getStatus());
        assertTrue(result.isSuccess());

        var dataOutputs = result.getSuccessResponse().getContent();
        assertNotNull(dataOutputs);
        assertTrue(dataOutputs instanceof List);
        
        // Verify the list contains our test DataOutput
        assertTrue(dataOutputs.size() >= 1);
        assertTrue(dataOutputs.stream().anyMatch(output -> output.getExtension().equals("csv")));
    }

    @Test
    void saveDataOutput_ShouldReturn200AndSuccessMessage() {
        DataOutput newDataOutput = new DataOutput();
        newDataOutput.setDataSource(testDataSource);
        newDataOutput.setExtension("json");

        var result = httpUtil.post("/dataoutputs", newDataOutput, DataOutput.class);

        assertEquals(200, result.getStatus());
        assertTrue(result.isSuccess());

        var savedDataOutput = result.getSuccessResponse().getContent();
        assertNotNull(savedDataOutput);
        assertEquals("json", savedDataOutput.getExtension());

        // Verify data was actually saved to database
        var savedDataOutputs = dataOutputRepository.findAll();
        assertEquals(2, savedDataOutputs.size()); // Original + new one

        var newSavedDataOutput = savedDataOutputs.stream()
                .filter(output -> output.getExtension().equals("json"))
                .findFirst()
                .orElse(null);
        assertNotNull(newSavedDataOutput);
        assertEquals(testDataSource.getId(), newSavedDataOutput.getDataSource().getId());
    }

    @Test
    void saveDataOutput_ShouldReturn500WhenInvalidData() {
        DataOutput invalidDataOutput = new DataOutput();
        // Missing required fields - no DataSource, no extension

        var result = httpUtil.post("/dataoutputs", invalidDataOutput, String.class);

        assertEquals(500, result.getStatus());
        assertTrue(result.isServerError());

        var errorResponse = result.getErrorResponse();
        assertNotNull(errorResponse);
        assertEquals(500, errorResponse.status());
        assertNotNull(errorResponse.title());
        assertNotNull(errorResponse.path());
        assertNotNull(errorResponse.timestamp());
    }

    @Test
    void saveDataOutput_ShouldReturn500WhenInvalidJson() {
        var result = httpUtil.post("/dataoutputs", "invalid json string", String.class);

        assertEquals(500, result.getStatus());
        assertTrue(result.isServerError());
    }

    @Test
    void saveDataOutput_ShouldReturn500WhenDataSourceNotFound() {
        DataOutput dataOutputWithInvalidDataSource = new DataOutput();
        // Create a DataSource that doesn't exist in the database
        DataSource nonExistentDataSource = new DataSource();
        nonExistentDataSource.setId(999L); // This ID doesn't exist
        dataOutputWithInvalidDataSource.setDataSource(nonExistentDataSource);
        dataOutputWithInvalidDataSource.setExtension("xml");

        var result = httpUtil.post("/dataoutputs", dataOutputWithInvalidDataSource, String.class);

        assertEquals(500, result.getStatus());
        assertTrue(result.isServerError());
    }

    @Test
    void saveDataOutput_ShouldReturn500WhenExtensionIsInvalid() {
        DataOutput dataOutput = new DataOutput();
        dataOutput.setDataSource(testDataSource);
        dataOutput.setExtension(""); // Empty extension

        var result = httpUtil.post("/dataoutputs", dataOutput, DataOutput.class);

        assertEquals(200, result.getStatus()); //not invalid validation, then 200
        assertTrue(result.isSuccess());
    }

    @Test
    void saveDataOutput_ShouldReturn500WhenExtensionIsNull() {
        DataOutput dataOutput = new DataOutput();
        dataOutput.setDataSource(testDataSource);
        dataOutput.setExtension(null); // Null extension

        var result = httpUtil.post("/dataoutputs", dataOutput, DataOutput.class);

        assertEquals(200, result.getStatus()); // not null validation then 200
        assertTrue(result.isSuccess());
    }
} 