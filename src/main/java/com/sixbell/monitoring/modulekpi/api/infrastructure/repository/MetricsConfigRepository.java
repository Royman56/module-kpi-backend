package com.sixbell.monitoring.modulekpi.api.infrastructure.repository;

import com.sixbell.monitoring.modulekpi.api.domain.model.kpi.Kpi;
import com.sixbell.monitoring.modulekpi.api.domain.model.metricsconfig.MetricsConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MetricsConfigRepository extends JpaRepository<MetricsConfig, Long> {

    @Query("SELECT k FROM Kpi k JOIN FETCH k.metrics WHERE k.status = true")
    List<Kpi> findActiveKpis();

    @Query("SELECT DISTINCT mc FROM MetricsConfig mc JOIN mc.kpis k WHERE k.status = true")
    List<MetricsConfig> findAllConfigsWithActiveKpis();

    @Query("SELECT mc FROM MetricsConfig mc")
    List<MetricsConfig> findAllConfigs();

    @Query(value = "SELECT metric FROM plausible_metrics WHERE config_id = :configId", nativeQuery = true)
    List<String> findMetricsByConfigId(@Param("configId") Long configId);

    @Query("SELECT km FROM Kpi k JOIN k.metrics km WHERE k.config.id = :configId AND k.status = true")
    List<String> findActiveMetricsByConfigId(@Param("configId") Long configId);


    @Query(value = "SELECT dimension FROM plausible_dimensions WHERE config_id = :configId", nativeQuery = true)
    List<String> findDimensionsByConfigId(@Param("configId") Long configId);
}
