package com.sixbell.monitoring.modulekpi.api.application.service;

import com.sixbell.monitoring.modulekpi.api.domain.model.ftpserver.FTPServer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPSClient;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

@Service
@RequiredArgsConstructor
@Slf4j
public class FtpService {

    private static final int DEFAULT_FTP_PORT = 21;
    private static final int MAX_PORT = 65535;

    public boolean uploadFile(String filePath, FTPServer ftpConfig) {
        return uploadFile(filePath, ftpConfig, new FTPClient());
    }

    public boolean uploadFile(String filePath, FTPServer ftpConfig, FTPClient ftpClient) {
        if (ftpConfig == null) {
            log.error("FTP configuration is null");
            return false;
        }
        if (!isValidFtpConfig(ftpConfig)) {
            return false;
        }
        File file = new File(filePath);
        if (!isValidFile(file)) {
            return false;
        }
        try {
            return performUpload(ftpClient, file, ftpConfig);
        } catch (IOException e) {
            log.error("Error uploading file to FTP: {}", e.getMessage(), e);
            return false;
        } finally {
            closeFtpClient(ftpClient);
        }
    }

    private boolean isValidFtpConfig(FTPServer ftpConfig) {
        if (ftpConfig.getUrl() == null || ftpConfig.getUrl().trim().isEmpty()) {
            log.error("FTP URL is null or empty");
            return false;
        }
        
        if (ftpConfig.getPort() <= 0 || ftpConfig.getPort() > MAX_PORT) {
            log.error("Invalid FTP port: {}", ftpConfig.getPort());
            return false;
        }
        
        if (ftpConfig.getUsername() == null || ftpConfig.getUsername().trim().isEmpty()) {
            log.error("FTP username is null or empty");
            return false;
        }
        
        if (ftpConfig.getPassword() == null) {
            log.error("FTP password is null");
            return false;
        }
        
        return true;
    }

    private boolean isValidFile(File file) {
        if (!file.exists()) {
            log.error("File does not exist: {}", file.getAbsolutePath());
            return false;
        }
        
        if (!file.canRead()) {
            log.error("Cannot read file: {}", file.getAbsolutePath());
            return false;
        }
        
        if (file.length() == 0) {
            log.warn("File is empty: {}", file.getAbsolutePath());
        }
        
        return true;
    }

    private boolean performUpload(FTPClient ftpClient, File file, FTPServer ftpConfig) throws IOException {
        try (FileInputStream fis = new FileInputStream(file)) {
            ftpClient.connect(ftpConfig.getUrl(), ftpConfig.getPort());
            ftpClient.login(ftpConfig.getUsername(), ftpConfig.getPassword());
            ftpClient.enterLocalPassiveMode();
            ftpClient.setFileType(FTP.BINARY_FILE_TYPE);

            // Ensure remote directory exists
            String remoteDir = ftpConfig.getPath();
            if (remoteDir != null && !remoteDir.isEmpty() && !remoteDir.equals("/")) {
                String[] dirs = remoteDir.split("/");
                StringBuilder currentPath = new StringBuilder();
                for (String dir : dirs) {
                    if (dir.isEmpty()) continue;
                    currentPath.append("/").append(dir);
                    if (!ftpClient.changeWorkingDirectory(currentPath.toString())) {
                        ftpClient.makeDirectory(currentPath.toString());
                        ftpClient.changeWorkingDirectory(currentPath.toString());
                    }
                }
            }

            // Use just the filename since we're already in the correct directory
            String remoteFilePath = file.getName();
            boolean uploadSuccess = ftpClient.storeFile(remoteFilePath, fis);
            if (uploadSuccess) {
                log.info("File uploaded successfully: {} to {}", file.getName(), remoteFilePath);
            } else {
                log.error("Failed to upload file: {} to {}", file.getName(), remoteFilePath);
            }
            return uploadSuccess;
        } catch (IOException e) {
            log.error("Error during FTP upload: {}", e.getMessage(), e);
            throw e;
        }
    }

    private void closeFtpClient(FTPClient ftpClient) {
        if (ftpClient != null && ftpClient.isConnected()) {
            try {
                ftpClient.logout();
                ftpClient.disconnect();
                log.debug("FTP client connection closed successfully");
            } catch (IOException e) {
                log.error("Error closing FTP client connection: {}", e.getMessage(), e);
            }
        }
    }
}

