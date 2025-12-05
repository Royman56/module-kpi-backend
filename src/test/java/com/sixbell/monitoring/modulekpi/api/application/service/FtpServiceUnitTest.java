package com.sixbell.monitoring.modulekpi.api.application.service;

import com.sixbell.monitoring.modulekpi.api.domain.model.ftpserver.FTPServer;
import org.apache.commons.net.ftp.FTPClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.eq;

class FtpServiceUnitTest {

    private FtpService ftpService;
    private FTPServer ftpConfig;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        ftpService = new FtpService();
        
        ftpConfig = new FTPServer();
        ftpConfig.setUrl("localhost");
        ftpConfig.setPort(21);
        ftpConfig.setUsername("testuser");
        ftpConfig.setPassword("testpass");
        ftpConfig.setPath("/upload");
    }

    @Test
    void testUploadFile_Success() throws IOException {
        // Arrange
        File testFile = createTestFile("test.txt", "Hello World");

        try (MockedConstruction<FTPClient> mocked = Mockito.mockConstruction(FTPClient.class, (mock, context) -> {
            when(mock.storeFile(eq("test.txt"), any())).thenReturn(true);
            when(mock.isConnected()).thenReturn(true);
            when(mock.changeWorkingDirectory(anyString())).thenReturn(true);
        })) {
            // Act
            boolean result = ftpService.uploadFile(testFile.getAbsolutePath(), ftpConfig);

            // Assert
            assertTrue(result);
            
            // Verify FTPClient was used correctly
            FTPClient mockClient = mocked.constructed().get(0);
            verify(mockClient).connect("localhost", 21);
            verify(mockClient).login("testuser", "testpass");
            verify(mockClient).enterLocalPassiveMode();
            verify(mockClient).setFileType(org.apache.commons.net.ftp.FTP.BINARY_FILE_TYPE);
            verify(mockClient).storeFile(eq("test.txt"), any());
            verify(mockClient).isConnected();
            verify(mockClient).logout();
            verify(mockClient).disconnect();
        }
    }

    @Test
    void testUploadFile_StoreFileReturnsFalse() throws IOException {
        // Arrange
        File testFile = createTestFile("test.txt", "Hello World");

        try (MockedConstruction<FTPClient> mocked = Mockito.mockConstruction(FTPClient.class, (mock, context) -> {
            when(mock.storeFile(eq("test.txt"), any())).thenReturn(false);
            when(mock.isConnected()).thenReturn(true);
            when(mock.changeWorkingDirectory(anyString())).thenReturn(true);
        })) {
            // Act
            boolean result = ftpService.uploadFile(testFile.getAbsolutePath(), ftpConfig);

            // Assert
            assertFalse(result);
            
            // Verify disconnect was called even when upload fails
            FTPClient mockClient = mocked.constructed().get(0);
            verify(mockClient).isConnected();
            verify(mockClient).logout();
            verify(mockClient).disconnect();
        }
    }

    @Test
    void testUploadFile_ConnectionException() throws IOException {
        // Arrange
        File testFile = createTestFile("test.txt", "Hello World");

        try (MockedConstruction<FTPClient> mocked = Mockito.mockConstruction(FTPClient.class, (mock, context) -> {
            doThrow(new IOException("Connection failed")).when(mock).connect(anyString(), anyInt());
            when(mock.isConnected()).thenReturn(false);
        })) {
            // Act
            boolean result = ftpService.uploadFile(testFile.getAbsolutePath(), ftpConfig);

            // Assert
            assertFalse(result);
            
            // Verify disconnect was not called since client was never connected
            FTPClient mockClient = mocked.constructed().get(0);
            verify(mockClient).isConnected();
            verify(mockClient, never()).logout();
            verify(mockClient, never()).disconnect();
        }
    }

    @Test
    void testUploadFile_LoginException() throws IOException {
        // Arrange
        File testFile = createTestFile("test.txt", "Hello World");

        try (MockedConstruction<FTPClient> mocked = Mockito.mockConstruction(FTPClient.class, (mock, context) -> {
            when(mock.login(anyString(), anyString())).thenThrow(new IOException("Login failed"));
            when(mock.isConnected()).thenReturn(true);
        })) {
            // Act
            boolean result = ftpService.uploadFile(testFile.getAbsolutePath(), ftpConfig);

            // Assert
            assertFalse(result);
            
            // Verify disconnect was called even on exception since client was connected
            FTPClient mockClient = mocked.constructed().get(0);
            verify(mockClient).isConnected();
            verify(mockClient).logout();
            verify(mockClient).disconnect();
        }
    }

    @Test
    void testUploadFile_StoreFileException() throws IOException {
        // Arrange
        File testFile = createTestFile("test.txt", "Hello World");

        try (MockedConstruction<FTPClient> mocked = Mockito.mockConstruction(FTPClient.class, (mock, context) -> {
            when(mock.storeFile(anyString(), any())).thenThrow(new IOException("Store failed"));
            when(mock.isConnected()).thenReturn(true);
            when(mock.changeWorkingDirectory(anyString())).thenReturn(true);
        })) {
            // Act
            boolean result = ftpService.uploadFile(testFile.getAbsolutePath(), ftpConfig);

            // Assert
            assertFalse(result);
            
            // Verify disconnect was called even on exception since client was connected
            FTPClient mockClient = mocked.constructed().get(0);
            verify(mockClient).isConnected();
            verify(mockClient).logout();
            verify(mockClient).disconnect();
        }
    }

    @Test
    void testUploadFile_WithRootPath() throws IOException {
        // Arrange
        ftpConfig.setPath("/");
        File testFile = createTestFile("test.txt", "Hello World");

        try (MockedConstruction<FTPClient> mocked = Mockito.mockConstruction(FTPClient.class, (mock, context) -> {
            when(mock.storeFile(eq("test.txt"), any())).thenReturn(true);
            when(mock.isConnected()).thenReturn(true);
        })) {
            // Act
            boolean result = ftpService.uploadFile(testFile.getAbsolutePath(), ftpConfig);

            // Assert
            assertTrue(result);
            
            // Verify the correct remote path was used
            FTPClient mockClient = mocked.constructed().get(0);
            verify(mockClient).storeFile(eq("test.txt"), any());
            verify(mockClient).isConnected();
            verify(mockClient).logout();
            verify(mockClient).disconnect();
        }
    }

    @Test
    void testUploadFile_WithNestedPath() throws IOException {
        // Arrange
        ftpConfig.setPath("/upload/nested");
        File testFile = createTestFile("test.txt", "Hello World");

        try (MockedConstruction<FTPClient> mocked = Mockito.mockConstruction(FTPClient.class, (mock, context) -> {
            when(mock.storeFile(eq("test.txt"), any())).thenReturn(true);
            when(mock.isConnected()).thenReturn(true);
            when(mock.changeWorkingDirectory(anyString())).thenReturn(true);
            when(mock.makeDirectory(anyString())).thenReturn(true);
        })) {
            // Act
            boolean result = ftpService.uploadFile(testFile.getAbsolutePath(), ftpConfig);

            // Assert
            assertTrue(result);
            
            // Verify the correct remote path was used
            FTPClient mockClient = mocked.constructed().get(0);
            verify(mockClient).storeFile(eq("test.txt"), any());
            verify(mockClient).isConnected();
            verify(mockClient).logout();
            verify(mockClient).disconnect();
        }
    }

    @Test
    void testUploadFile_WithSpecialCharactersInFileName() throws IOException {
        // Arrange
        String fileName = "test@file#name$with%special&chars.txt";
        File testFile = createTestFile(fileName, "Hello World");

        try (MockedConstruction<FTPClient> mocked = Mockito.mockConstruction(FTPClient.class, (mock, context) -> {
            when(mock.storeFile(eq(fileName), any())).thenReturn(true);
            when(mock.isConnected()).thenReturn(true);
            when(mock.changeWorkingDirectory(anyString())).thenReturn(true);
        })) {
            // Act
            boolean result = ftpService.uploadFile(testFile.getAbsolutePath(), ftpConfig);

            // Assert
            assertTrue(result);
            
            // Verify the correct remote path was used
            FTPClient mockClient = mocked.constructed().get(0);
            verify(mockClient).storeFile(eq(fileName), any());
            verify(mockClient).isConnected();
            verify(mockClient).logout();
            verify(mockClient).disconnect();
        }
    }

    private File createTestFile(String fileName, String content) throws IOException {
        File file = tempDir.resolve(fileName).toFile();
        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(content.getBytes());
        }
        return file;
    }
} 