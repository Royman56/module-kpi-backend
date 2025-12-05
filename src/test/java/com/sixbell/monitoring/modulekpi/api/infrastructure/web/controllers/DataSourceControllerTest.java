package com.sixbell.monitoring.modulekpi.api.infrastructure.web.controllers;

import com.sixbell.monitoring.modulekpi.api.domain.model.datasource.DataSource;
import com.sixbell.monitoring.modulekpi.api.domain.model.DataRequestDTO;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.DataSourceRepository;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.FTPServerRepository;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.DataOutputRepository;
import com.sixbell.monitoring.modulekpi.api.infrastructure.util.HttpUtil;
import com.sixbell.monitoring.modulekpi.api.infrastructure.util.TestDataCleanupListener;
import com.sixbell.monitoring.modulekpi.api.infrastructure.util.TestDataCleanupUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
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
class DataSourceControllerTest {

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

    private DataSource testDataSource;
    private DataRequestDTO testDataRequestDTO;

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
    void getAllDataSources_ShouldReturn200AndDataSources() {
        var result = httpUtil.getWithList("/datasources", DataSource.class);

        assertEquals(200, result.getStatus());
        assertTrue(result.isSuccess());

        var dataSources = result.getSuccessResponse().getContent();
        assertNotNull(dataSources);
        assertTrue(dataSources instanceof List);
        
        // Verify the list contains our test DataSource
        assertTrue(dataSources.size() >= 1);
        assertTrue(dataSources.stream().anyMatch(ds -> ds.getIdWeb().equals("test-web-id")));
    }

    @ParameterizedTest
    @CsvSource({
        "new-web-id,https://new-api.test.com,newapitoken,ftp://new-ftp.test.com,22,new-user,newftppassword,json",
        "test-web-id,https://api.test.com,test-token,ftp://test.com,21,user,pass,csv"
    })
    void saveData_ShouldReturn200AndSuccessMessage(String idWeb, String apiUrl, String apiToken, String ftpUrl, int ftpPort, String ftpUser, String ftpPassword, String outputExtension) {
        DataRequestDTO dataRequest = new DataRequestDTO();
        dataRequest.setIdWeb(idWeb);
        dataRequest.setApiUrl(apiUrl);
        dataRequest.setApiToken(apiToken);
        dataRequest.setFtpUrl(ftpUrl);
        dataRequest.setFtpPort(ftpPort);
        dataRequest.setFtpUser(ftpUser);
        dataRequest.setFtpPassword(ftpPassword);
        dataRequest.setOutputExtension(outputExtension);

        var result = httpUtil.post("/datasources", dataRequest, String.class);

        assertEquals(200, result.getStatus());
        assertTrue(result.isSuccess());

        var message = result.getSuccessResponse().getContent();
        assertNotNull(message);
        assertEquals("Datos guardados correctamente", message);

        // Verify data was actually saved to database
        var savedDataSources = dataSourceRepository.findAll();
        assertEquals(2, savedDataSources.size()); // Original + new one

        var newDataSource = savedDataSources.stream()
                .filter(ds -> ds.getIdWeb().equals(idWeb))
                .findFirst()
                .orElse(null);
        assertNotNull(newDataSource);
        assertEquals(apiUrl, newDataSource.getApiUrl());

        // Verify related entities were also created
        var savedFtpServers = ftpServerRepository.findAll();
        assertEquals(1, savedFtpServers.size()); // New FTPServer

        var savedDataOutputs = dataOutputRepository.findAll();
        assertEquals(1, savedDataOutputs.size()); // New DataOutput
    }

    @ParameterizedTest
    @CsvSource({
        "invalid-url, https://api.test.com, token, ftp://test.com, 21, user, pass, csv",
        "'', https://api.test.com, token, ftp://test.com, 21, user, pass, csv",
        "null, https://api.test.com, token, ftp://test.com, 21, user, pass, csv"
    })
    void saveData_ShouldReturn200WhenInvalidData(String idWeb, String apiUrl, String apiToken, String ftpUrl, int ftpPort, String ftpUser, String ftpPassword, String outputExtension) {
        DataRequestDTO dataRequest = new DataRequestDTO();
        if (!"null".equals(idWeb)) {
            dataRequest.setIdWeb(idWeb);
        }
        dataRequest.setApiUrl(apiUrl);
        dataRequest.setApiToken(apiToken);
        dataRequest.setFtpUrl(ftpUrl);
        dataRequest.setFtpPort(ftpPort);
        dataRequest.setFtpUser(ftpUser);
        dataRequest.setFtpPassword(ftpPassword);
        dataRequest.setOutputExtension(outputExtension);

        var result = httpUtil.post("/datasources", dataRequest, String.class);

        assertEquals(200, result.getStatus());
        assertTrue(result.isSuccess());
    }

    @Test
    void saveData_ShouldReturn500WhenInvalidJson() {
        var result = httpUtil.post("/datasources", "invalid json string", String.class);

        assertEquals(500, result.getStatus());
        assertTrue(result.isServerError());
    }

    @Test
    void saveData_ShouldCreateAllRelatedEntities() {
        long initialDataSourceCount = dataSourceRepository.count();
        long initialFtpServerCount = ftpServerRepository.count();
        long initialDataOutputCount = dataOutputRepository.count();

        var result = httpUtil.post("/datasources", testDataRequestDTO, String.class);

        assertEquals(200, result.getStatus());
        assertTrue(result.isSuccess());

        // Verify all entities were created
        assertEquals(initialDataSourceCount + 1, dataSourceRepository.count());
        assertEquals(initialFtpServerCount + 1, ftpServerRepository.count());
        assertEquals(initialDataOutputCount + 1, dataOutputRepository.count());
    }
} 