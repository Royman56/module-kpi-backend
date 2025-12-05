package com.sixbell.monitoring.modulekpi.api.infrastructure.web.controllers;

import com.sixbell.monitoring.modulekpi.api.domain.model.datasource.DataSource;
import com.sixbell.monitoring.modulekpi.api.domain.model.ftpserver.FTPServer;
import com.sixbell.monitoring.modulekpi.api.domain.model.dataoutput.DataOutput;
import com.sixbell.monitoring.modulekpi.api.domain.model.kpi.Kpi;
import com.sixbell.monitoring.modulekpi.api.domain.model.category.Category;
import com.sixbell.monitoring.modulekpi.api.domain.model.summary.SummaryDTO;
import com.sixbell.monitoring.modulekpi.api.domain.model.metricsconfig.MetricsConfig;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.DataSourceRepository;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.FTPServerRepository;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.DataOutputRepository;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.KpiRepository;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.CategoryRepository;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.MetricsConfigRepository;
import com.sixbell.monitoring.modulekpi.api.infrastructure.util.HttpUtil;
import com.sixbell.monitoring.modulekpi.api.infrastructure.util.TestDataCleanupListener;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.*;
import jakarta.persistence.EntityManager;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@Transactional
@ExtendWith(TestDataCleanupListener.class)
class SummaryControllerTest {

    @Autowired
    private HttpUtil httpUtil;
    @Autowired
    private DataSourceRepository dataSourceRepository;
    @Autowired
    private FTPServerRepository ftpServerRepository;
    @Autowired
    private DataOutputRepository dataOutputRepository;
    @Autowired
    private KpiRepository kpiRepository;
    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private MetricsConfigRepository metricsConfigRepository;
    @Autowired
    private EntityManager entityManager;

    private Long savedDataSourceId;

    @BeforeEach
    void setUp() {
        // Data is automatically cleaned by TestDataCleanupListener before each test
        // Reset the H2 sequence to ensure all entities get sequential IDs starting from 1
        entityManager.createNativeQuery("ALTER TABLE data_source ALTER COLUMN id RESTART WITH 1").executeUpdate();
        entityManager.createNativeQuery("ALTER TABLE ftpserver ALTER COLUMN id RESTART WITH 1").executeUpdate();
        entityManager.createNativeQuery("ALTER TABLE data_output ALTER COLUMN id RESTART WITH 1").executeUpdate();
        entityManager.flush();

        // DataSource - let the sequence generate ID
        var dataSource = new DataSource();
        dataSource.setIdWeb("test-web-id");
        dataSource.setApiUrl("https://api.test.com");
        dataSource.setApiToken("token");
        dataSource = dataSourceRepository.save(dataSource);
        savedDataSourceId = dataSource.getId();

        // FTPServer - let the sequence generate ID
        var ftpServer = new FTPServer();
        ftpServer.setDataSource(dataSource);
        ftpServer.setUrl("ftp://ftp.test.com");
        ftpServer.setPort(21);
        ftpServer.setUsername("user");
        ftpServer.setPassword("pass");
        ftpServer.setPath("/upload");
        ftpServerRepository.save(ftpServer);

        // DataOutput - let the sequence generate ID
        var dataOutput = new DataOutput();
        dataOutput.setDataSource(dataSource);
        dataOutput.setExtension("csv");
        dataOutputRepository.save(dataOutput);

        // MetricsConfig
        var metricsConfig = new MetricsConfig();
        metricsConfig.setSiteId("site-1");
        metricsConfig.setDateRange("last30days");
        metricsConfig = metricsConfigRepository.save(metricsConfig);

        // Categories
        var enabledCategory = new Category();
        enabledCategory.setName("Enabled Category");
        enabledCategory.setStatus(true);
        categoryRepository.save(enabledCategory);

        var disabledCategory = new Category();
        disabledCategory.setName("Disabled Category");
        disabledCategory.setStatus(false);
        categoryRepository.save(disabledCategory);

        // KPIs
        var enabledKpi = new Kpi();
        enabledKpi.setName("Enabled KPI");
        enabledKpi.setStatus(true);
        enabledKpi.setConfig(metricsConfig);
        kpiRepository.save(enabledKpi);

        var disabledKpi = new Kpi();
        disabledKpi.setName("Disabled KPI");
        disabledKpi.setStatus(false);
        disabledKpi.setConfig(metricsConfig);
        kpiRepository.save(disabledKpi);

        // Flush and clear to ensure all entities are persisted
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void getSummary_ShouldReturn200AndSummary() {
        var result = httpUtil.get("/summary/" + savedDataSourceId, SummaryDTO.class);

        assertEquals(200, result.getStatus());
        assertTrue(result.isSuccess());

        var summary = result.getSuccessResponse().getContent();
        assertNotNull(summary);
        assertEquals("test-web-id", summary.getIdWeb());
        assertEquals("https://api.test.com", summary.getApiUrl());
        assertEquals(true, summary.getConfigurationFTP());
        assertEquals("csv", summary.getExtension());
        assertEquals(1L, summary.getEnabledKpis());
        assertEquals(1L, summary.getDisabledKpis());
        assertEquals(1L, summary.getEnabledCategories());
        assertEquals(1L, summary.getDisabledCategories());
    }

    @Test
    void getSummary_ShouldReturn400WhenDataSourceNotFound() {
        // Use an ID that does not exist
        var result = httpUtil.get("/summary/99999", SummaryDTO.class);
        assertEquals(400, result.getStatus());
        assertTrue(result.isClientError());
        var errorResponse = result.getErrorResponse();
        assertNotNull(errorResponse);
        assertEquals(400, errorResponse.status());
        assertTrue(errorResponse.title().contains("DataSource not found"));
        assertEquals("/summary/99999", errorResponse.path());
        assertNotNull(errorResponse.timestamp());
    }

    @Test
    void getSummary_ShouldReturn400WhenDataOutputNotFound() {
        // Remove DataOutput for the valid DataSource
        dataOutputRepository.deleteAll();
        var result = httpUtil.get("/summary/" + savedDataSourceId, SummaryDTO.class);
        assertEquals(400, result.getStatus());
        assertTrue(result.isClientError());
        var errorResponse = result.getErrorResponse();
        assertNotNull(errorResponse);
        assertEquals(400, errorResponse.status());
        assertTrue(errorResponse.title().contains("DataOutput not found"));
        assertEquals("/summary/" + savedDataSourceId, errorResponse.path());
        assertNotNull(errorResponse.timestamp());
    }

    @Test
    void getSummary_ShouldReturn200AndConfigurationFTPIsFalseWhenFTPServerNotFound() {
        // Remove FTPServer for the valid DataSource
        ftpServerRepository.deleteAll();
        var result = httpUtil.get("/summary/" + savedDataSourceId, SummaryDTO.class);
        assertEquals(200, result.getStatus());
        assertTrue(result.isSuccess());
        var summary = result.getSuccessResponse().getContent();
        assertNotNull(summary);
        assertEquals(false, summary.getConfigurationFTP());
    }

    @Test
    void getSummary_ShouldReturn400WhenInvalidIdFormat() {
        var result = httpUtil.get("/summary/invalid-id", SummaryDTO.class);
        assertEquals(500, result.getStatus());
        assertTrue(result.isServerError());
    }

    @Test
    void getSummary_ShouldReturn400WhenIdIsNegative() {
        var result = httpUtil.get("/summary/-1", SummaryDTO.class);
        assertEquals(400, result.getStatus());
        assertTrue(result.isClientError());
    }

    @Test
    void getSummary_ShouldReturn400WhenIdIsZero() {
        var result = httpUtil.get("/summary/0", SummaryDTO.class);
        assertEquals(400, result.getStatus());
        assertTrue(result.isClientError());
    }
} 