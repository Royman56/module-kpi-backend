package com.sixbell.monitoring.modulekpi.api.infrastructure.repository;

import com.sixbell.monitoring.modulekpi.api.domain.model.category.Category;
import com.sixbell.monitoring.modulekpi.api.domain.model.kpi.Kpi;
import com.sixbell.monitoring.modulekpi.api.domain.model.metricsconfig.MetricsConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class KpiRepositoryTest {

    @Autowired
    private KpiRepository kpiRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private MetricsConfigRepository metricsConfigRepository;

    @Test
    void whenFindAll_thenReturnKpis() {
        // Crear y guardar Category
        Category category = new Category();
        category.setName("Test Category");
        category = categoryRepository.save(category);

        // Crear y guardar MetricsConfig
        MetricsConfig config = new MetricsConfig();
        config.setSiteId("site-123");
        config.setDateRange("last-30-days");
        config = metricsConfigRepository.save(config);

        // Crear y guardar KPIs
        Kpi kpi1 = new Kpi();
        kpi1.setName("KPI 1");
        kpi1.setCategory(category);
        kpi1.setConfig(config);

        Kpi kpi2 = new Kpi();
        kpi2.setName("KPI 2");
        kpi2.setCategory(category);
        kpi2.setConfig(config);

        kpiRepository.save(kpi1);
        kpiRepository.save(kpi2);

        List<Kpi> kpis = kpiRepository.findAll();

        assertThat(kpis).hasSize(2);
    }

    @Test
    void whenSaveKpi_thenKpiIsPersisted() {
        // Arrange: Crear y guardar Category
        Category category = new Category();
        category.setName("Test Category");
        category = categoryRepository.save(category);

        // Arrange: Crear y guardar MetricsConfig
        MetricsConfig config = new MetricsConfig();
        config.setSiteId("site-456");
        config.setDateRange("last-7-days");
        config = metricsConfigRepository.save(config);

        // Act: Crear e insertar KPI
        Kpi kpi = new Kpi();
        kpi.setName("New KPI");
        kpi.setCategory(category);
        kpi.setConfig(config);

        Kpi savedKpi = kpiRepository.save(kpi);

        // Assert: Verificar que el KPI se guardó correctamente
        assertThat(savedKpi.getId()).isNotNull();
        assertThat(savedKpi.getName()).isEqualTo("New KPI");
        assertThat(savedKpi.getCategory().getName()).isEqualTo("Test Category");
        assertThat(savedKpi.getConfig().getSiteId()).isEqualTo("site-456");
    }
}
