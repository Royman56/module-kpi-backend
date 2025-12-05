package com.sixbell.monitoring.modulekpi.api.application.component;

import com.sixbell.monitoring.modulekpi.api.application.commons.GrafanaResponse;
import com.sixbell.monitoring.modulekpi.api.application.service.CsvService;
import com.sixbell.monitoring.modulekpi.api.application.service.FtpService;
import com.sixbell.monitoring.modulekpi.api.domain.model.dataoutput.DataOutput;
import com.sixbell.monitoring.modulekpi.api.domain.model.ftpserver.FTPServer;
import com.sixbell.monitoring.modulekpi.api.domain.model.kpi.Kpi;
import com.sixbell.monitoring.modulekpi.api.domain.model.category.Category;
import com.sixbell.monitoring.modulekpi.api.domain.model.metricdata.MetricData;
import com.sixbell.monitoring.modulekpi.api.domain.port.ExternalApiPort;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.DataOutputRepository;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.FTPServerRepository;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.KpiRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FtpSchedulerTest {
    @Mock ThreadPoolTaskScheduler taskScheduler;
    @Mock KpiRepository kpiRepository;
    @Mock DataOutputRepository dataOutputRepository;
    @Mock FTPServerRepository ftpServerRepository;
    @Mock GrafanaMapper grafanaMapper;
    @Mock FtpService ftpService;
    @Mock CsvService csvService;
    @Mock ExternalApiPort externalApiPort;

    @InjectMocks FtpScheduler ftpScheduler;

    @BeforeEach
    void setup() {
        ftpScheduler = new FtpScheduler(taskScheduler, kpiRepository, dataOutputRepository, ftpServerRepository, grafanaMapper, ftpService, csvService, externalApiPort);
    }

    @Test
    void exportMetricsToFTP_shouldReturnIfNoFtpServer() {
        when(ftpServerRepository.findFirstByOrderByIdAsc()).thenReturn(Optional.empty());
        ftpScheduler.exportMetricsToFTP();
        verify(ftpServerRepository).findFirstByOrderByIdAsc();
        verifyNoMoreInteractions(ftpServerRepository);
    }

    @Test
    void exportMetricsToFTP_shouldReturnIfNoEnabledKpis() {
        when(ftpServerRepository.findFirstByOrderByIdAsc()).thenReturn(Optional.of(new FTPServer()));
        when(kpiRepository.findByStatusTrue()).thenReturn(Collections.emptyList());
        ftpScheduler.exportMetricsToFTP();
        verify(kpiRepository).findByStatusTrue();
    }

    @Test
    void exportMetricsToFTP_shouldSkipCategoryIfNoMetrics() {
        FTPServer ftpServer = new FTPServer();
        when(ftpServerRepository.findFirstByOrderByIdAsc()).thenReturn(Optional.of(ftpServer));
        DataOutput dataOutput = new DataOutput();
        dataOutput.setExtension(".csv");
        when(dataOutputRepository.findFirstByOrderByIdAsc()).thenReturn(Optional.of(dataOutput));
        Category category = new Category();
        category.setName("TestCat");
        Kpi kpi = new Kpi();
        kpi.setName("Test KPI");
        kpi.setCategory(category);
        when(kpiRepository.findByStatusTrue()).thenReturn(List.of(kpi));
        when(externalApiPort.fetchMetrics(anyString())).thenReturn(new GrafanaResponse());
        when(grafanaMapper.mapToMetricData(any(), any())).thenReturn(Collections.emptyList());
        ftpScheduler.exportMetricsToFTP();
        verify(grafanaMapper).mapToMetricData(any(), any());
        verifyNoInteractions(csvService, ftpService);
    }

    @Test
    void exportMetricsToFTP_shouldUploadFileAndLogSuccess() {
        FTPServer ftpServer = new FTPServer();
        when(ftpServerRepository.findFirstByOrderByIdAsc()).thenReturn(Optional.of(ftpServer));
        DataOutput dataOutput = new DataOutput();
        dataOutput.setExtension(".csv");
        when(dataOutputRepository.findFirstByOrderByIdAsc()).thenReturn(Optional.of(dataOutput));
        Category category = new Category();
        category.setName("Cat1");
        Kpi kpi = new Kpi();
        kpi.setName("KPI 1");
        kpi.setCategory(category);
        when(kpiRepository.findByStatusTrue()).thenReturn(List.of(kpi));
        MetricData metricData = mock(MetricData.class);
        when(externalApiPort.fetchMetrics(anyString())).thenReturn(new GrafanaResponse());
        when(grafanaMapper.mapToMetricData(any(), any())).thenReturn(List.of(metricData));
        when(csvService.generateCsvFile(anyList(), anyString(), anyString())).thenReturn("/tmp/file.csv");
        when(ftpService.uploadFile(anyString(), any())).thenReturn(true);
        ftpScheduler.exportMetricsToFTP();
        verify(ftpService).uploadFile("/tmp/file.csv", ftpServer);
    }

    @Test
    void exportMetricsToFTP_shouldLogErrorIfUploadFails() {
        FTPServer ftpServer = new FTPServer();
        when(ftpServerRepository.findFirstByOrderByIdAsc()).thenReturn(Optional.of(ftpServer));
        DataOutput dataOutput = new DataOutput();
        dataOutput.setExtension(".csv");
        when(dataOutputRepository.findFirstByOrderByIdAsc()).thenReturn(Optional.of(dataOutput));
        Category category = new Category();
        category.setName("Cat2");
        Kpi kpi = new Kpi();
        kpi.setName("KPI 2");
        kpi.setCategory(category);
        when(kpiRepository.findByStatusTrue()).thenReturn(List.of(kpi));
        MetricData metricData = mock(MetricData.class);
        when(externalApiPort.fetchMetrics(anyString())).thenReturn(new GrafanaResponse());
        when(grafanaMapper.mapToMetricData(any(), any())).thenReturn(List.of(metricData));
        when(csvService.generateCsvFile(anyList(), anyString(), anyString())).thenReturn("/tmp/file2.csv");
        when(ftpService.uploadFile(anyString(), any())).thenReturn(false);
        ftpScheduler.exportMetricsToFTP();
        verify(ftpService).uploadFile("/tmp/file2.csv", ftpServer);
    }

    @Test
    void exportMetricsToFTP_shouldUseDefaultExtensionIfNoDataOutput() {
        FTPServer ftpServer = new FTPServer();
        when(ftpServerRepository.findFirstByOrderByIdAsc()).thenReturn(Optional.of(ftpServer));
        when(dataOutputRepository.findFirstByOrderByIdAsc()).thenReturn(Optional.empty());
        Category category = new Category();
        category.setName("Cat3");
        Kpi kpi = new Kpi();
        kpi.setName("KPI 3");
        kpi.setCategory(category);
        when(kpiRepository.findByStatusTrue()).thenReturn(List.of(kpi));
        MetricData metricData = mock(MetricData.class);
        when(externalApiPort.fetchMetrics(anyString())).thenReturn(new GrafanaResponse());
        when(grafanaMapper.mapToMetricData(any(), any())).thenReturn(List.of(metricData));
        when(csvService.generateCsvFile(anyList(), anyString(), anyString())).thenReturn("/tmp/file3.csv");
        when(ftpService.uploadFile(anyString(), any())).thenReturn(true);
        ftpScheduler.exportMetricsToFTP();
        verify(csvService).generateCsvFile(anyList(), eq(".csv"), anyString());
    }

    @Test
    void convertKpiNameToGrafanaFormat_shouldReplaceSpacesWithUnderscores() {
        try {
            java.lang.reflect.Method method = FtpScheduler.class.getDeclaredMethod("convertKpiNameToGrafanaFormat", String.class);
            method.setAccessible(true);
            String result = (String) method.invoke(ftpScheduler, "Test KPI Name");
            assertEquals("Test_KPI_Name", result);
        } catch (NoSuchMethodException | IllegalAccessException | java.lang.reflect.InvocationTargetException e) {
            fail("Exception thrown: " + e.getMessage());
        }
    }

    @Test
    void recover_shouldLogError() {
        Exception ex = new RuntimeException("fail");
        assertDoesNotThrow(() -> ftpScheduler.recover(ex));
    }
} 