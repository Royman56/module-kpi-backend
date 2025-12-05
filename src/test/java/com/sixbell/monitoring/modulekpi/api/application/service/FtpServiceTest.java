package com.sixbell.monitoring.modulekpi.api.application.service;

import com.sixbell.monitoring.modulekpi.api.domain.model.ftpserver.FTPServer;
import org.apache.ftpserver.FtpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;
import org.apache.commons.net.ftp.FTPClient;

@ExtendWith(MockitoExtension.class)
class FtpServiceTest {

    private FtpService ftpService;
    private EmbeddedFtpServerConfig embeddedFtpServerConfig;
    private FtpServer embeddedFtpServer;
    private FTPServer ftpConfig;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        try {
            // Create the FTP service manually
            ftpService = new FtpService();
            
            // Create and start the embedded FTP server
            embeddedFtpServerConfig = new EmbeddedFtpServerConfig();
            embeddedFtpServer = embeddedFtpServerConfig.embeddedFtpServer();
            embeddedFtpServer.start();
            
            // Wait for the server to start using a more reliable approach
            waitForServerToStart();
            
            // Configure FTP client for testing
            ftpConfig = new FTPServer();
            ftpConfig.setUrl("localhost");
            ftpConfig.setPort(2121);
            ftpConfig.setUsername("testuser");
            ftpConfig.setPassword("testpass");
            ftpConfig.setPath("/");
        } catch (Exception e) {
            fail("Failed to start embedded FTP server: " + e.getMessage());
        }
    }

    private void waitForServerToStart() {
        int maxAttempts = 10;
        int attempt = 0;
        while (attempt < maxAttempts && embeddedFtpServer.isStopped()) {
            // Small delay without using sleep
            long startTime = System.currentTimeMillis();
            while (System.currentTimeMillis() - startTime < 50) {
                // Busy wait for 50ms
            }
            attempt++;
        }
    }

    @AfterEach
    void tearDown() {
        if (embeddedFtpServer != null && !embeddedFtpServer.isStopped()) {
            embeddedFtpServer.stop();
        }
    }

    @Test
    void testUploadFile_Success() throws IOException {
        // Arrange
        FTPServer testFtpConfig = createTestFtpConfig();
        File testFile = createTestFile("test.txt", "Hello World");

        // Act
        boolean result = ftpService.uploadFile(testFile.getAbsolutePath(), testFtpConfig, new FTPClient());

        // Assert
        assertTrue(result);
        
        // Verify file was uploaded to FTP server
        Path uploadedFile = Path.of(EmbeddedFtpServerConfig.getFtpHomeDir(), "upload", testFile.getName());
        assertTrue(Files.exists(uploadedFile));
        assertEquals("Hello World", Files.readString(uploadedFile));
    }

    @Test
    void testUploadFile_FileNotFound() {
        // Arrange
        FTPServer testFtpConfig = createTestFtpConfig();
        String nonExistentFile = "/path/to/nonexistent/file.txt";

        // Act
        boolean result = ftpService.uploadFile(nonExistentFile, testFtpConfig, new FTPClient());

        // Assert
        assertFalse(result);
    }

    @Test
    void testUploadFile_NullFtpConfig() throws IOException {
        // Arrange
        File testFile = createTestFile("test.txt", "Hello World");

        // Act
        boolean result = ftpService.uploadFile(testFile.getAbsolutePath(), null, new FTPClient());

        // Assert
        assertFalse(result);
    }

    @Test
    void testUploadFile_EmptyCredentials() throws IOException {
        // Arrange
        FTPServer testFtpConfig = createTestFtpConfig();
        testFtpConfig.setUsername("");
        testFtpConfig.setPassword("");
        File testFile = createTestFile("test.txt", "Hello World");

        // Act
        boolean result = ftpService.uploadFile(testFile.getAbsolutePath(), testFtpConfig, new FTPClient());

        // Assert
        assertFalse(result);
    }

    @Test
    void testUploadFile_InvalidPort() throws IOException {
        // Arrange
        FTPServer testFtpConfig = createTestFtpConfig();
        testFtpConfig.setPort(-1);
        File testFile = createTestFile("test.txt", "Hello World");

        // Act
        boolean result = ftpService.uploadFile(testFile.getAbsolutePath(), testFtpConfig, new FTPClient());

        // Assert
        assertFalse(result);
    }

    @Test
    void testUploadFile_EmptyUrl() throws IOException {
        // Arrange
        FTPServer testFtpConfig = createTestFtpConfig();
        testFtpConfig.setUrl("");
        File testFile = createTestFile("test.txt", "Hello World");

        // Act
        boolean result = ftpService.uploadFile(testFile.getAbsolutePath(), testFtpConfig, new FTPClient());

        // Assert
        assertFalse(result);
    }

    @Test
    void testUploadFile_EmptyFile() throws IOException {
        // Arrange
        FTPServer testFtpConfig = createTestFtpConfig();
        File emptyFile = createTestFile("empty.txt", "");

        // Act
        boolean result = ftpService.uploadFile(emptyFile.getAbsolutePath(), testFtpConfig, new FTPClient());

        // Assert
        assertTrue(result);
        
        // Verify empty file was uploaded
        Path uploadedFile = Path.of(EmbeddedFtpServerConfig.getFtpHomeDir(), "upload", emptyFile.getName());
        assertTrue(Files.exists(uploadedFile));
        assertEquals("", Files.readString(uploadedFile));
    }

    @Test
    void testUploadFile_LargeFile() throws IOException {
        // Arrange
        FTPServer testFtpConfig = createTestFtpConfig();
        File largeFile = createLargeTestFile("large.txt", 1024 * 1024); // 1MB

        // Act
        boolean result = ftpService.uploadFile(largeFile.getAbsolutePath(), testFtpConfig, new FTPClient());

        // Assert
        assertTrue(result);
        
        // Verify large file was uploaded
        Path uploadedFile = Path.of(EmbeddedFtpServerConfig.getFtpHomeDir(), "upload", largeFile.getName());
        assertTrue(Files.exists(uploadedFile));
        assertEquals(largeFile.length(), Files.size(uploadedFile));
    }

    @Test
    void testUploadFile_BinaryFile() throws IOException {
        // Arrange
        FTPServer testFtpConfig = createTestFtpConfig();
        File binaryFile = createBinaryTestFile("binary.dat");

        // Act
        boolean result = ftpService.uploadFile(binaryFile.getAbsolutePath(), testFtpConfig, new FTPClient());

        // Assert
        assertTrue(result);
        
        // Verify binary file was uploaded
        Path uploadedFile = Path.of(EmbeddedFtpServerConfig.getFtpHomeDir(), "upload", binaryFile.getName());
        assertTrue(Files.exists(uploadedFile));
        assertEquals(binaryFile.length(), Files.size(uploadedFile));
    }

    @Test
    void testUploadFile_RelativePath() throws IOException {
        // Arrange
        FTPServer testFtpConfig = createTestFtpConfig();
        testFtpConfig.setPath("relative/path");
        File testFile = createTestFile("test.txt", "Hello World");

        // Act
        boolean result = ftpService.uploadFile(testFile.getAbsolutePath(), testFtpConfig, new FTPClient());

        // Assert
        assertTrue(result);
        
        // Verify file was uploaded to relative path
        Path uploadedFile = Path.of(EmbeddedFtpServerConfig.getFtpHomeDir(), "relative", "path", testFile.getName());
        assertTrue(Files.exists(uploadedFile));
        assertEquals("Hello World", Files.readString(uploadedFile));
    }

    @Test
    void testUploadFile_RootPath() throws IOException {
        // Arrange
        FTPServer testFtpConfig = createTestFtpConfig();
        testFtpConfig.setPath("/");
        File testFile = createTestFile("test.txt", "Hello World");

        // Act
        boolean result = ftpService.uploadFile(testFile.getAbsolutePath(), testFtpConfig, new FTPClient());

        // Assert
        assertTrue(result);
        
        // Verify file was uploaded to root path
        Path uploadedFile = Path.of(EmbeddedFtpServerConfig.getFtpHomeDir(), testFile.getName());
        assertTrue(Files.exists(uploadedFile));
        assertEquals("Hello World", Files.readString(uploadedFile));
    }

    @Test
    void testUploadFile_FileWithSpecialCharacters() throws IOException {
        // Arrange
        FTPServer testFtpConfig = createTestFtpConfig();
        File testFile = createTestFile("test@#$%^&*().txt", "Hello World");

        // Act
        boolean result = ftpService.uploadFile(testFile.getAbsolutePath(), testFtpConfig, new FTPClient());

        // Assert
        assertTrue(result);
        
        // Verify file with special characters was uploaded
        Path uploadedFile = Path.of(EmbeddedFtpServerConfig.getFtpHomeDir(), "upload", testFile.getName());
        assertTrue(Files.exists(uploadedFile));
        assertEquals("Hello World", Files.readString(uploadedFile));
    }

    @Test
    void testUploadFile_SpecialCharactersInPath() throws IOException {
        // Arrange
        FTPServer testFtpConfig = createTestFtpConfig();
        testFtpConfig.setPath("/special@#$%^&*()/path");
        File testFile = createTestFile("test.txt", "Hello World");

        // Act
        boolean result = ftpService.uploadFile(testFile.getAbsolutePath(), testFtpConfig, new FTPClient());

        // Assert
        assertTrue(result);
        
        // Verify file was uploaded to path with special characters
        Path uploadedFile = Path.of(EmbeddedFtpServerConfig.getFtpHomeDir(), "special@#$%^&*()", "path", testFile.getName());
        assertTrue(Files.exists(uploadedFile));
        assertEquals("Hello World", Files.readString(uploadedFile));
    }

    @Test
    void testUploadFile_WrongCredentials() throws IOException {
        // Arrange
        FTPServer testFtpConfig = createTestFtpConfig();
        testFtpConfig.setUsername("wronguser");
        testFtpConfig.setPassword("wrongpass");
        File testFile = createTestFile("test.txt", "Hello World");

        // Act
        boolean result = ftpService.uploadFile(testFile.getAbsolutePath(), testFtpConfig, new FTPClient());

        // Assert
        assertFalse(result);
    }

    @Test
    void testUploadFile_MultipleFiles() throws IOException {
        // Arrange
        FTPServer testFtpConfig = createTestFtpConfig();
        File file1 = createTestFile("file1.txt", "Content 1");
        File file2 = createTestFile("file2.txt", "Content 2");
        File file3 = createTestFile("file3.txt", "Content 3");

        // Act
        boolean result1 = ftpService.uploadFile(file1.getAbsolutePath(), testFtpConfig, new FTPClient());
        boolean result2 = ftpService.uploadFile(file2.getAbsolutePath(), testFtpConfig, new FTPClient());
        boolean result3 = ftpService.uploadFile(file3.getAbsolutePath(), testFtpConfig, new FTPClient());

        // Assert
        assertTrue(result1);
        assertTrue(result2);
        assertTrue(result3);
        
        // Verify all files were uploaded
        Path uploadedFile1 = Path.of(EmbeddedFtpServerConfig.getFtpHomeDir(), "upload", file1.getName());
        Path uploadedFile2 = Path.of(EmbeddedFtpServerConfig.getFtpHomeDir(), "upload", file2.getName());
        Path uploadedFile3 = Path.of(EmbeddedFtpServerConfig.getFtpHomeDir(), "upload", file3.getName());
        
        assertTrue(Files.exists(uploadedFile1));
        assertTrue(Files.exists(uploadedFile2));
        assertTrue(Files.exists(uploadedFile3));
        
        assertEquals("Content 1", Files.readString(uploadedFile1));
        assertEquals("Content 2", Files.readString(uploadedFile2));
        assertEquals("Content 3", Files.readString(uploadedFile3));
    }

    private FTPServer createTestFtpConfig() {
        FTPServer config = new FTPServer();
        config.setUrl("localhost");
        config.setPort(2121);
        config.setUsername("testuser");
        config.setPassword("testpass");
        config.setPath("/upload");
        return config;
    }

    private File createTestFile(String fileName, String content) throws IOException {
        File file = tempDir.resolve(fileName).toFile();
        Files.write(file.toPath(), content.getBytes());
        return file;
    }

    private File createLargeTestFile(String fileName, int sizeInBytes) throws IOException {
        File file = tempDir.resolve(fileName).toFile();
        byte[] data = new byte[sizeInBytes];
        // Fill with some pattern
        for (int i = 0; i < sizeInBytes; i++) {
            data[i] = (byte) (i % 256);
        }
        Files.write(file.toPath(), data);
        return file;
    }

    private File createBinaryTestFile(String fileName) throws IOException {
        File file = tempDir.resolve(fileName).toFile();
        byte[] data = {0x00, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x09};
        Files.write(file.toPath(), data);
        return file;
    }
} 