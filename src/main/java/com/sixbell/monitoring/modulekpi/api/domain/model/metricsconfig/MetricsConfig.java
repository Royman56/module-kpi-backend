package com.sixbell.monitoring.modulekpi.api.domain.model.metricsconfig;

import com.sixbell.monitoring.modulekpi.api.domain.model.kpi.Kpi;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Table(name = "plausible_metric_config")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MetricsConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String siteId;

    private String dateRange;

    @OneToMany(mappedBy = "config", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Kpi> kpis;

    @OneToMany(mappedBy = "config", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Dimension> dimensions;
}
