package com.sixbell.monitoring.modulekpi.api.domain.model.kpi;

import com.sixbell.monitoring.modulekpi.api.domain.model.category.CategoryDTO;

public record KpiDTO (
    Long id,
    String name,
    Boolean status,
    CategoryDTO category
) {}
