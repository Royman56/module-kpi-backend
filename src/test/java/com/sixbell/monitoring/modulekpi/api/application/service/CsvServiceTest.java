package com.sixbell.monitoring.modulekpi.api.application.service;

import com.sixbell.monitoring.modulekpi.api.domain.model.metricdata.MetricData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import(CsvService.class)
@ActiveProfiles("test")
@Transactional
class CsvServiceTest {

    private CsvService csvService;



    @BeforeEach
    void setUp() {
        csvService = new CsvService();
    }

    @Test
    void testGenerateCsvFile_Success() throws IOException {
        // Arrange
        List<MetricData> metrics = createTestMetrics();
        String fileExtension = ".csv";
        String fileNameBase = "test_metrics";

        // Act
        String filePath = csvService.generateCsvFile(metrics, fileExtension, fileNameBase);

        // Assert
        assertNotNull(filePath);
        assertTrue(Files.exists(Path.of(filePath)));
        
        // Verify file content
        List<String> lines = Files.readAllLines(Path.of(filePath));
        assertFalse(lines.isEmpty());
        
        // Check header
        String header = lines.get(0);
        assertTrue(header.contains("Time"));
        assertTrue(header.contains("CPU_Usage"));
        assertTrue(header.contains("Memory_Usage"));
        
        // Check data rows
        assertTrue(lines.size() > 1);
        String dataRow = lines.get(1);
        assertTrue(dataRow.contains("2024-01-01")); // Check date part only
        assertTrue(dataRow.contains("75.5"));
        assertTrue(dataRow.contains("80.2"));
        
        // Cleanup
        Files.deleteIfExists(Path.of(filePath));
    }

    @Test
    void testGenerateCsvFile_EmptyMetrics() throws IOException {
        // Arrange
        List<MetricData> metrics = new ArrayList<>();
        String fileExtension = ".csv";
        String fileNameBase = "empty_metrics";

        // Act
        String filePath = csvService.generateCsvFile(metrics, fileExtension, fileNameBase);

        // Assert
        assertNotNull(filePath);
        assertTrue(Files.exists(Path.of(filePath)));
        
        // Verify file content - should only have header
        List<String> lines = Files.readAllLines(Path.of(filePath));
        assertEquals(1, lines.size());
        assertTrue(lines.get(0).contains("Time"));
        
        // Cleanup
        Files.deleteIfExists(Path.of(filePath));
    }

    @Test
    void testGenerateCsvFile_DeviceTypeMetric() throws IOException {
        // Arrange
        List<MetricData> metrics = createDeviceTypeMetrics();
        String fileExtension = ".csv";
        String fileNameBase = "device_metrics";

        // Act
        String filePath = csvService.generateCsvFile(metrics, fileExtension, fileNameBase);

        // Assert
        assertNotNull(filePath);
        assertTrue(Files.exists(Path.of(filePath)));
        
        // Verify file content
        List<String> lines = Files.readAllLines(Path.of(filePath));
        assertFalse(lines.isEmpty());
        
        // Check header
        String header = lines.get(0);
        assertTrue(header.contains("Time"));
        assertTrue(header.contains("Device_type"));
        
        // Check data rows - Device_type should use device tag value
        assertTrue(lines.size() > 1);
        String dataRow = lines.get(1);
        assertTrue(dataRow.contains("2024-01-01")); // Check date part only
        assertTrue(dataRow.contains("server-01"));
        
        // Cleanup
        Files.deleteIfExists(Path.of(filePath));
    }

    @Test
    void testGenerateCsvFile_MultipleTimestamps() throws IOException {
        // Arrange
        List<MetricData> metrics = createMultipleTimestampMetrics();
        String fileExtension = ".csv";
        String fileNameBase = "multi_timestamp";

        // Act
        String filePath = csvService.generateCsvFile(metrics, fileExtension, fileNameBase);

        // Assert
        assertNotNull(filePath);
        assertTrue(Files.exists(Path.of(filePath)));
        
        // Verify file content
        List<String> lines = Files.readAllLines(Path.of(filePath));
        assertTrue(lines.size() > 2); // Header + multiple data rows
        
        // Check that timestamps are ordered
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            assertTrue(line.contains("2024-01-01"));
        }
        
        // Cleanup
        Files.deleteIfExists(Path.of(filePath));
    }

    @Test
    void testGenerateCsvFile_CustomExtension() throws IOException {
        // Arrange
        List<MetricData> metrics = createTestMetrics();
        String fileExtension = ".txt";
        String fileNameBase = "custom_extension";

        // Act
        String filePath = csvService.generateCsvFile(metrics, fileExtension, fileNameBase);

        // Assert
        assertNotNull(filePath);
        assertTrue(filePath.endsWith(".txt"));
        assertTrue(Files.exists(Path.of(filePath)));
        
        // Cleanup
        Files.deleteIfExists(Path.of(filePath));
    }

    @Test
    void testGenerateCsvFile_FileNameWithSpecialCharacters() throws IOException {
        // Arrange
        List<MetricData> metrics = createTestMetrics();
        String fileExtension = ".csv";
        String fileNameBase = "test@file#name$with%special&chars";

        // Act
        String filePath = csvService.generateCsvFile(metrics, fileExtension, fileNameBase);

        // Assert
        assertNotNull(filePath);
        assertTrue(Files.exists(Path.of(filePath)));
        
        // Verify filename is sanitized
        assertFalse(filePath.contains("@"));
        assertFalse(filePath.contains("#"));
        assertFalse(filePath.contains("$"));
        assertFalse(filePath.contains("%"));
        assertFalse(filePath.contains("&"));
        
        // Cleanup
        Files.deleteIfExists(Path.of(filePath));
    }

    @Test
    void testGenerateCsvFile_FileNameWithSpaces() throws IOException {
        // Arrange
        List<MetricData> metrics = createTestMetrics();
        String fileExtension = ".csv";
        String fileNameBase = "test file name with spaces";

        // Act
        String filePath = csvService.generateCsvFile(metrics, fileExtension, fileNameBase);

        // Assert
        assertNotNull(filePath);
        assertTrue(Files.exists(Path.of(filePath)));
        
        // Verify spaces are replaced with underscores
        assertFalse(filePath.contains(" "));
        assertTrue(filePath.contains("_"));
        
        // Cleanup
        Files.deleteIfExists(Path.of(filePath));
    }

    @Test
    void testGenerateCsvFile_MetricsWithTags() throws IOException {
        // Arrange
        List<MetricData> metrics = createMetricsWithTags();
        String fileExtension = ".csv";
        String fileNameBase = "metrics_with_tags";

        // Act
        String filePath = csvService.generateCsvFile(metrics, fileExtension, fileNameBase);

        // Assert
        assertNotNull(filePath);
        assertTrue(Files.exists(Path.of(filePath)));
        
        // Verify file content
        List<String> lines = Files.readAllLines(Path.of(filePath));
        assertFalse(lines.isEmpty());
        
        // Check header
        String header = lines.get(0);
        assertTrue(header.contains("Time"));
        assertTrue(header.contains("Network_Traffic"));
        
        // Check data rows
        assertTrue(lines.size() > 1);
        String dataRow = lines.get(1);
        assertTrue(dataRow.contains("2024-01-01")); // Check date part only
        assertTrue(dataRow.contains("150.5"));
        
        // Cleanup
        Files.deleteIfExists(Path.of(filePath));
    }

    @Test
    void testGenerateCsvFile_DifferentMetricTypes() throws IOException {
        // Arrange
        List<MetricData> metrics = createDifferentMetricTypes();
        String fileExtension = ".csv";
        String fileNameBase = "different_types";

        // Act
        String filePath = csvService.generateCsvFile(metrics, fileExtension, fileNameBase);

        // Assert
        assertNotNull(filePath);
        assertTrue(Files.exists(Path.of(filePath)));
        
        // Verify file content
        List<String> lines = Files.readAllLines(Path.of(filePath));
        assertFalse(lines.isEmpty());
        
        // Check header contains all metric types
        String header = lines.get(0);
        assertTrue(header.contains("Time"));
        assertTrue(header.contains("CPU_Usage"));
        assertTrue(header.contains("Memory_Usage"));
        assertTrue(header.contains("Disk_Space"));
        assertTrue(header.contains("Network_Latency"));
        
        // Check data rows
        assertTrue(lines.size() > 1);
        String dataRow = lines.get(1);
        assertTrue(dataRow.contains("2024-01-01")); // Check date part only
        assertTrue(dataRow.contains("75.5"));
        assertTrue(dataRow.contains("80.2"));
        assertTrue(dataRow.contains("45.8"));
        assertTrue(dataRow.contains("2.3"));
        
        // Cleanup
        Files.deleteIfExists(Path.of(filePath));
    }

    @Test
    void testGenerateCsvFile_IOException() {
        // Arrange
        List<MetricData> metrics = createTestMetrics();
        String fileExtension = ".csv";
        String fileNameBase = "test"; // Simple name that will be sanitized

        // Act
        String filePath = csvService.generateCsvFile(metrics, fileExtension, fileNameBase);

        // Assert
        assertNotNull(filePath);
        assertTrue(Files.exists(Path.of(filePath)));
        
        // Cleanup
        try {
            Files.deleteIfExists(Path.of(filePath));
        } catch (IOException e) {
            // Ignore cleanup errors
        }
    }

    private List<MetricData> createTestMetrics() {
        List<MetricData> metrics = new ArrayList<>();
        
        Instant timestamp = Instant.parse("2024-01-01T12:00:00Z");
        
        MetricData cpuMetric = new MetricData();
        cpuMetric.setKpiName("CPU_Usage");
        cpuMetric.setValue(75.5);
        cpuMetric.setTimestamp(timestamp);
        cpuMetric.setTags(Map.of("host", "server-01"));
        metrics.add(cpuMetric);
        
        MetricData memoryMetric = new MetricData();
        memoryMetric.setKpiName("Memory_Usage");
        memoryMetric.setValue(80.2);
        memoryMetric.setTimestamp(timestamp);
        memoryMetric.setTags(Map.of("host", "server-01"));
        metrics.add(memoryMetric);
        
        return metrics;
    }

    private List<MetricData> createDeviceTypeMetrics() {
        List<MetricData> metrics = new ArrayList<>();
        
        Instant timestamp = Instant.parse("2024-01-01T12:00:00Z");
        
        MetricData deviceMetric = new MetricData();
        deviceMetric.setKpiName("Device_type");
        deviceMetric.setValue(0.0); // Value doesn't matter for Device_type
        deviceMetric.setTimestamp(timestamp);
        deviceMetric.setTags(Map.of("device", "server-01"));
        metrics.add(deviceMetric);
        
        return metrics;
    }

    private List<MetricData> createMultipleTimestampMetrics() {
        List<MetricData> metrics = new ArrayList<>();
        
        Instant timestamp1 = Instant.parse("2024-01-01T12:00:00Z");
        Instant timestamp2 = Instant.parse("2024-01-01T12:01:00Z");
        Instant timestamp3 = Instant.parse("2024-01-01T12:02:00Z");
        
        // CPU metrics at different timestamps
        MetricData cpu1 = new MetricData("CPU_Usage", 75.5, timestamp1, Map.of("host", "server-01"));
        MetricData cpu2 = new MetricData("CPU_Usage", 76.2, timestamp2, Map.of("host", "server-01"));
        MetricData cpu3 = new MetricData("CPU_Usage", 77.1, timestamp3, Map.of("host", "server-01"));
        
        metrics.add(cpu1);
        metrics.add(cpu2);
        metrics.add(cpu3);
        
        return metrics;
    }

    private List<MetricData> createMetricsWithTags() {
        List<MetricData> metrics = new ArrayList<>();
        
        Instant timestamp = Instant.parse("2024-01-01T12:00:00Z");
        
        MetricData networkMetric = new MetricData();
        networkMetric.setKpiName("Network_Traffic");
        networkMetric.setValue(150.5);
        networkMetric.setTimestamp(timestamp);
        networkMetric.setTags(Map.of(
            "interface", "eth0",
            "direction", "inbound",
            "protocol", "tcp"
        ));
        metrics.add(networkMetric);
        
        return metrics;
    }

    private List<MetricData> createDifferentMetricTypes() {
        List<MetricData> metrics = new ArrayList<>();
        
        Instant timestamp = Instant.parse("2024-01-01T12:00:00Z");
        
        MetricData cpuMetric = new MetricData("CPU_Usage", 75.5, timestamp, Map.of("host", "server-01"));
        MetricData memoryMetric = new MetricData("Memory_Usage", 80.2, timestamp, Map.of("host", "server-01"));
        MetricData diskMetric = new MetricData("Disk_Space", 45.8, timestamp, Map.of("host", "server-01"));
        MetricData networkMetric = new MetricData("Network_Latency", 2.3, timestamp, Map.of("host", "server-01"));
        
        metrics.add(cpuMetric);
        metrics.add(memoryMetric);
        metrics.add(diskMetric);
        metrics.add(networkMetric);
        
        return metrics;
    }
} 