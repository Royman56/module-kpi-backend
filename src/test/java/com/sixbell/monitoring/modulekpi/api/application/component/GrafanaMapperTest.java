package com.sixbell.monitoring.modulekpi.api.application.component;

import com.sixbell.monitoring.modulekpi.api.application.commons.GrafanaResponse;
import com.sixbell.monitoring.modulekpi.api.domain.model.metricdata.MetricData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class GrafanaMapperTest {
    private GrafanaMapper grafanaMapper;

    @BeforeEach
    void setUp() {
        grafanaMapper = new GrafanaMapper();
    }

    @Test
    void mapToMetricData_shouldReturnEmptyListIfNoResults() {
        GrafanaResponse response = new GrafanaResponse();
        response.setResults(new HashMap<>());
        List<MetricData> result = grafanaMapper.mapToMetricData(response, "metric");
        assertTrue(result.isEmpty());
    }

    @Test
    void mapToMetricData_shouldReturnEmptyListIfFrameDataIsNull() {
        GrafanaResponse response = new GrafanaResponse();
        GrafanaResponse.Result result = new GrafanaResponse.Result();
        GrafanaResponse.Frame frame = new GrafanaResponse.Frame();
        frame.setData(null);
        result.setFrames(List.of(frame));
        response.setResults(Map.of("key", result));
        List<MetricData> metrics = grafanaMapper.mapToMetricData(response, "metric");
        assertTrue(metrics.isEmpty());
    }

    @Test
    void mapToMetricData_shouldReturnEmptyListIfValuesSizeLessThan2() {
        GrafanaResponse response = new GrafanaResponse();
        GrafanaResponse.Result result = new GrafanaResponse.Result();
        GrafanaResponse.Frame frame = new GrafanaResponse.Frame();
        GrafanaResponse.Data data = new GrafanaResponse.Data();
        data.setValues(List.of(List.of(1L)));
        frame.setData(data);
        result.setFrames(List.of(frame));
        response.setResults(Map.of("key", result));
        List<MetricData> metrics = grafanaMapper.mapToMetricData(response, "metric");
        assertTrue(metrics.isEmpty());
    }

    @Test
    void mapToMetricData_shouldReturnEmptyListIfTimestampsOrValuesEmpty() {
        GrafanaResponse response = new GrafanaResponse();
        GrafanaResponse.Result result = new GrafanaResponse.Result();
        GrafanaResponse.Frame frame = new GrafanaResponse.Frame();
        GrafanaResponse.Data data = new GrafanaResponse.Data();
        data.setValues(List.of(Collections.emptyList(), Collections.emptyList()));
        frame.setData(data);
        result.setFrames(List.of(frame));
        response.setResults(Map.of("key", result));
        List<MetricData> metrics = grafanaMapper.mapToMetricData(response, "metric");
        assertTrue(metrics.isEmpty());
    }

    @Test
    void mapToMetricData_shouldReturnEmptyListIfTimestampsAndValuesSizeMismatch() {
        GrafanaResponse response = new GrafanaResponse();
        GrafanaResponse.Result result = new GrafanaResponse.Result();
        GrafanaResponse.Frame frame = new GrafanaResponse.Frame();
        GrafanaResponse.Data data = new GrafanaResponse.Data();
        data.setValues(List.of(List.of(1L, 2L), List.of(1.0)));
        frame.setData(data);
        result.setFrames(List.of(frame));
        response.setResults(Map.of("key", result));
        List<MetricData> metrics = grafanaMapper.mapToMetricData(response, "metric");
        assertTrue(metrics.isEmpty());
    }

    @Test
    void mapToMetricData_shouldMapValidDataWithTags() {
        GrafanaResponse response = new GrafanaResponse();
        GrafanaResponse.Result result = new GrafanaResponse.Result();
        GrafanaResponse.Frame frame = new GrafanaResponse.Frame();
        GrafanaResponse.Data data = new GrafanaResponse.Data();
        data.setValues(List.of(List.of(1000L), List.of(42.0)));
        frame.setData(data);
        GrafanaResponse.Schema schema = new GrafanaResponse.Schema();
        GrafanaResponse.Field field = new GrafanaResponse.Field();
        field.setLabels(Map.of("env", "prod"));
        schema.setFields(List.of(field));
        frame.setSchema(schema);
        result.setFrames(List.of(frame));
        response.setResults(Map.of("key", result));
        List<MetricData> metrics = grafanaMapper.mapToMetricData(response, "metric");
        assertEquals(1, metrics.size());
        MetricData md = metrics.get(0);
        assertEquals("metric", md.getKpiName());
        assertEquals(42.0, md.getValue());
        assertEquals(Instant.ofEpochMilli(1000L), md.getTimestamp());
        assertEquals("prod", md.getTags().get("env"));
    }

    @Test
    void mapToMetricData_shouldMapValidDataWithoutTags() {
        GrafanaResponse response = new GrafanaResponse();
        GrafanaResponse.Result result = new GrafanaResponse.Result();
        GrafanaResponse.Frame frame = new GrafanaResponse.Frame();
        GrafanaResponse.Data data = new GrafanaResponse.Data();
        data.setValues(List.of(List.of(1000L), List.of(42.0)));
        frame.setData(data);
        GrafanaResponse.Schema schema = new GrafanaResponse.Schema();
        GrafanaResponse.Field field = new GrafanaResponse.Field();
        field.setLabels(null);
        schema.setFields(List.of(field));
        frame.setSchema(schema);
        result.setFrames(List.of(frame));
        response.setResults(Map.of("key", result));
        List<MetricData> metrics = grafanaMapper.mapToMetricData(response, "metric");
        assertEquals(1, metrics.size());
        MetricData md = metrics.get(0);
        assertEquals("metric", md.getKpiName());
        assertEquals(42.0, md.getValue());
        assertEquals(Instant.ofEpochMilli(1000L), md.getTimestamp());
        assertTrue(md.getTags().isEmpty());
    }
} 