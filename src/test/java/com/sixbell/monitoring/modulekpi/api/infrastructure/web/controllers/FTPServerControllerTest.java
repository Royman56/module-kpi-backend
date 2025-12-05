package com.sixbell.monitoring.modulekpi.api.infrastructure.web.controllers;

import com.sixbell.monitoring.modulekpi.api.domain.model.datasource.DataSource;
import com.sixbell.monitoring.modulekpi.api.domain.model.ftpserver.FTPServer;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.DataSourceRepository;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.FTPServerRepository;
import com.sixbell.monitoring.modulekpi.api.infrastructure.util.HttpUtil;
import com.sixbell.monitoring.modulekpi.api.infrastructure.util.TestDataCleanupListener;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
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
@ExtendWith(TestDataCleanupListener.class)
class FTPServerControllerTest {

    @Autowired
    private HttpUtil httpUtil;

    @Autowired
    private DataSourceRepository dataSourceRepository;

    @Autowired
    private FTPServerRepository ftpServerRepository;

    private DataSource testDataSource;
    private FTPServer testFtpServer;

    @BeforeEach
    void setUp() {
        // Data is automatically cleaned by TestDataCleanupListener before each test
        // Just create the test data for this test

        // Create test DataSource
        testDataSource = new DataSource();
        testDataSource.setIdWeb("test-web-id");
        testDataSource.setApiUrl("https://api.test.com");
        testDataSource.setApiToken("test-token");
        testDataSource = dataSourceRepository.save(testDataSource);

        // Create test FTPServer
        testFtpServer = new FTPServer();
        testFtpServer.setDataSource(testDataSource);
        testFtpServer.setUrl("ftp://ftp.test.com");
        testFtpServer.setPort(21);
        testFtpServer.setUsername("test-user");
        testFtpServer.setPassword("test-password");
        testFtpServer.setPath("/upload");
        testFtpServer = ftpServerRepository.save(testFtpServer);
    }

    @Test
    void getAllFTPServers_ShouldReturn200AndFTPServers() {
        var result = httpUtil.getWithList("/ftpservers", FTPServer.class);

        assertEquals(200, result.getStatus());
        assertTrue(result.isSuccess());

        var ftpServers = result.getSuccessResponse().getContent();
        assertNotNull(ftpServers);
        assertTrue(ftpServers instanceof List);
        
        // Verify the list contains our test FTP server
        assertTrue(ftpServers.size() >= 1);
        assertTrue(ftpServers.stream().anyMatch(ftp -> ftp.getUrl().equals("ftp://ftp.test.com")));
    }

    @ParameterizedTest
    @CsvSource({
        "ftp://new-ftp.test.com, 22, new-user, new-password, /new-upload",
        "ftp://test.com, 21, user, pass, /path"
    })
    void saveFTPServer_ShouldReturn200AndSuccessMessage(String url, int port, String username, String password, String path) {
        FTPServer newFtpServer = new FTPServer();
        newFtpServer.setDataSource(testDataSource);
        newFtpServer.setUrl(url);
        newFtpServer.setPort(port);
        newFtpServer.setUsername(username);
        newFtpServer.setPassword(password);
        newFtpServer.setPath(path);

        var result = httpUtil.post("/ftpservers", newFtpServer, FTPServer.class);

        assertEquals(200, result.getStatus());
        assertTrue(result.isSuccess());

        var savedFtpServer = result.getSuccessResponse().getContent();
        assertNotNull(savedFtpServer);
        assertEquals(url, savedFtpServer.getUrl());
        assertEquals(port, savedFtpServer.getPort());
        assertEquals(username, savedFtpServer.getUsername());

        // Verify data was actually saved to database
        var savedFtpServers = ftpServerRepository.findAll();
        assertEquals(2, savedFtpServers.size()); // Original + new one

        var newSavedFtpServer = savedFtpServers.stream()
                .filter(ftp -> ftp.getUrl().equals(url))
                .findFirst()
                .orElse(null);
        assertNotNull(newSavedFtpServer);
        assertEquals(port, newSavedFtpServer.getPort());
        assertEquals(username, newSavedFtpServer.getUsername());
    }

    @Test
    void saveFTPServer_ShouldReturn500WhenInvalidData() {
        FTPServer invalidFtpServer = new FTPServer();
        // Missing required fields - no DataSource, no URL, etc.

        var result = httpUtil.post("/ftpservers", invalidFtpServer, String.class);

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
    void saveFTPServer_ShouldReturn500WhenInvalidJson() {
        // Note: This test might need adjustment based on how HttpUtil handles invalid JSON
        // For now, we'll test with a malformed object
        var result = httpUtil.post("/ftpservers", "invalid json string", String.class);

        assertEquals(500, result.getStatus());
        assertTrue(result.isServerError());
    }

    @Test
    void saveFTPServer_ShouldReturn500WhenDataSourceNotFound() {
        FTPServer ftpServerWithInvalidDataSource = new FTPServer();
        // Create a DataSource that doesn't exist in the database
        DataSource nonExistentDataSource = new DataSource();
        nonExistentDataSource.setId(999L); // This ID doesn't exist
        ftpServerWithInvalidDataSource.setDataSource(nonExistentDataSource);
        ftpServerWithInvalidDataSource.setUrl("ftp://test.com");
        ftpServerWithInvalidDataSource.setPort(21);
        ftpServerWithInvalidDataSource.setUsername("user");
        ftpServerWithInvalidDataSource.setPassword("pass");
        ftpServerWithInvalidDataSource.setPath("/path");

        var result = httpUtil.post("/ftpservers", ftpServerWithInvalidDataSource, String.class);

        assertEquals(500, result.getStatus());
        assertTrue(result.isServerError());
    }

    @ParameterizedTest
    @CsvSource({
        "invalid-url, 21, user, pass, /path",
        "ftp://test.com, 99999, user, pass, /path",
        "ftp://test.com, 21, , pass, /path",
        "ftp://test.com, 21, user, , /path"
    })
    void saveFTPServer_ShouldReturn200WhenInvalidData(String url, int port, String username, String password, String path) {
        FTPServer ftpServer = new FTPServer();
        ftpServer.setDataSource(testDataSource);
        ftpServer.setUrl(url);
        ftpServer.setPort(port);
        ftpServer.setUsername(username);
        ftpServer.setPassword(password);
        ftpServer.setPath(path);

        var result = httpUtil.post("/ftpservers", ftpServer, FTPServer.class);

        assertEquals(200, result.getStatus()); // actually the service doesnt verify this, then is 200
        assertTrue(result.isSuccess());
    }
} 