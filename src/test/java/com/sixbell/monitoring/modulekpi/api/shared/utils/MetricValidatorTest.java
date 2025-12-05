package com.sixbell.monitoring.modulekpi.api.shared.utils;

import com.sixbell.monitoring.modulekpi.api.domain.model.metricdata.MetricData;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class MetricValidatorTest {
    @Test
    void isDurationMetric_shouldReturnTrueForDurationNames() {
        assertTrue(MetricValidator.isDurationMetric("Duration_of_stay_per_view"));
        assertTrue(MetricValidator.isDurationMetric("Duration_of_stay_on_the_portal"));
        assertTrue(MetricValidator.isDurationMetric("duration_of_stay_per_view")); // case-insensitive
    }

    @Test
    void isDurationMetric_shouldReturnFalseForOtherNames() {
        assertFalse(MetricValidator.isDurationMetric("CPU_Usage"));
        assertFalse(MetricValidator.isDurationMetric("duration"));
        assertFalse(MetricValidator.isDurationMetric(""));
        assertFalse(MetricValidator.isDurationMetric(null));
    }

    @Test
    void formatMetricValue_shouldFormatDurationAsHHmmss() {
        MetricData metric = new MetricData("Duration_of_stay_per_view", 3661, Instant.now(), Map.of());
        assertEquals("01:01:01", MetricValidator.formatMetricValue(metric));
    }

    @Test
    void formatMetricValue_shouldFormatDurationAsMMss() {
        MetricData metric = new MetricData("Duration_of_stay_per_view", 59, Instant.now(), Map.of());
        assertEquals("00:59", MetricValidator.formatMetricValue(metric));
    }

    @Test
    void formatMetricValue_shouldFormatNonDurationAsString() {
        MetricData metric = new MetricData("CPU_Usage", 75.5, Instant.now(), Map.of());
        assertEquals("75.5", MetricValidator.formatMetricValue(metric));
    }

    @Test
    void buildHeaders_shouldReturnHeadersWithTimeAndKpis() {
        Set<String> kpis = new LinkedHashSet<>();
        kpis.add("CPU_Usage");
        kpis.add("Memory_Usage");
        String[] headers = MetricValidator.buildHeaders(kpis);
        assertArrayEquals(new String[]{"Time", "CPU_Usage", "Memory_Usage"}, headers);
    }

    @Test
    void buildHeaders_shouldReturnOnlyTimeIfNoKpis() {
        Set<String> kpis = new LinkedHashSet<>();
        String[] headers = MetricValidator.buildHeaders(kpis);
        assertArrayEquals(new String[]{"Time"}, headers);
    }
} 