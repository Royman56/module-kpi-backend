package com.sixbell.monitoring.modulekpi.api.domain.model.metricdata;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MetricData {
    private String kpiName;
    private double value;
    private Instant timestamp;
    private Map<String, String> tags;
}

