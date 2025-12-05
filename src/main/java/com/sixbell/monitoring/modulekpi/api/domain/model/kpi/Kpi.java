package com.sixbell.monitoring.modulekpi.api.domain.model.kpi;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.sixbell.monitoring.modulekpi.api.domain.model.category.Category;
import com.sixbell.monitoring.modulekpi.api.domain.model.metricsconfig.MetricsConfig;
import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Kpi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private Boolean status;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "kpi_metrics", joinColumns = @JoinColumn(name = "kpi_id"))
    @Column(name = "metric")
    private List<String> metrics = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "config_id", nullable = false)
    private MetricsConfig config;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public Boolean getStatus() {
        return status;
    }

    public void setStatus(Boolean status) {
        this.status = status;
    }
}
