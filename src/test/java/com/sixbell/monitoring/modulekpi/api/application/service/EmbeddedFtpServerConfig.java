package com.sixbell.monitoring.modulekpi.api.application.service;

import org.apache.ftpserver.FtpServer;
import org.apache.ftpserver.FtpServerFactory;
import org.apache.ftpserver.listener.ListenerFactory;
import org.apache.ftpserver.usermanager.ClearTextPasswordEncryptor;
import org.apache.ftpserver.usermanager.PropertiesUserManagerFactory;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Scope;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

@TestConfiguration
public class EmbeddedFtpServerConfig {

    private static final int FTP_PORT = 2121;
    private static final String FTP_USERNAME = "testuser";
    private static final String FTP_PASSWORD = "testpass";
    private static final String FTP_HOME_DIR = "target/ftp-home";

    @Bean
    @Scope("prototype")
    public FtpServer embeddedFtpServer() throws IOException {
        // Create FTP home directory
        Path ftpHome = Path.of(FTP_HOME_DIR);
        Files.createDirectories(ftpHome);
        Files.createDirectories(ftpHome.resolve("upload"));

        // Create user properties
        Properties userProps = new Properties();
        userProps.setProperty("ftpserver.user." + FTP_USERNAME + ".userpassword", FTP_PASSWORD);
        userProps.setProperty("ftpserver.user." + FTP_USERNAME + ".homedirectory", ftpHome.toAbsolutePath().toString());
        userProps.setProperty("ftpserver.user." + FTP_USERNAME + ".enableflag", "true");
        userProps.setProperty("ftpserver.user." + FTP_USERNAME + ".writepermission", "true");
        userProps.setProperty("ftpserver.user." + FTP_USERNAME + ".maxloginnumber", "0");
        userProps.setProperty("ftpserver.user." + FTP_USERNAME + ".maxloginperip", "0");
        userProps.setProperty("ftpserver.user." + FTP_USERNAME + ".idletime", "0");
        userProps.setProperty("ftpserver.user." + FTP_USERNAME + ".uploadrate", "0");
        userProps.setProperty("ftpserver.user." + FTP_USERNAME + ".downloadrate", "0");

        // Write user properties to a temp file
        File userPropsFile = File.createTempFile("ftp-users", ".properties");
        userPropsFile.deleteOnExit();
        try (FileOutputStream fos = new FileOutputStream(userPropsFile)) {
            userProps.store(fos, "FTP test users");
        }

        // Create user manager
        PropertiesUserManagerFactory userManagerFactory = new PropertiesUserManagerFactory();
        userManagerFactory.setPasswordEncryptor(new ClearTextPasswordEncryptor());
        userManagerFactory.setAdminName("admin");
        userManagerFactory.setFile(userPropsFile);

        // Create listener
        ListenerFactory listenerFactory = new ListenerFactory();
        listenerFactory.setPort(FTP_PORT);
        listenerFactory.setSslConfiguration(null); // Disable SSL for testing

        // Create server
        FtpServerFactory serverFactory = new FtpServerFactory();
        serverFactory.getListeners().put("default", listenerFactory.createListener());
        serverFactory.setUserManager(userManagerFactory.createUserManager());

        return serverFactory.createServer();
    }

    public static int getFtpPort() {
        return FTP_PORT;
    }

    public static String getFtpUsername() {
        return FTP_USERNAME;
    }

    public static String getFtpPassword() {
        return FTP_PASSWORD;
    }

    public static String getFtpHomeDir() {
        return FTP_HOME_DIR;
    }
} 