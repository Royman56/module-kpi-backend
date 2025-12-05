package com.sixbell.monitoring.modulekpi.api.application.component;

import com.sixbell.monitoring.modulekpi.api.application.commons.GrafanaResponse;
import com.sixbell.monitoring.modulekpi.api.domain.model.metricdata.MetricData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.*;

@Slf4j
@Component
public class GrafanaMapper {

    public List<MetricData> mapToMetricData(GrafanaResponse response, String metricName) {
        List<MetricData> metrics = new ArrayList<>();

        response.getResults().forEach((key, result) -> 
            result.getFrames().forEach(frame -> {
                if (frame.getData() == null || frame.getData().getValues() == null || frame.getData().getValues().size() < 2) {
                    log.warn("Frame data no contiene valores suficientes para la métrica: {}", key);
                    return;
                }

                List<Object> rawTimestamps = frame.getData().getValues().get(0);
                List<Object> rawValues = frame.getData().getValues().get(1);

                if (rawTimestamps.isEmpty() || rawValues.isEmpty()) {
                    log.warn("Los valores o timestamps están vacíos para la métrica: {}", key);
                    return;
                }

                // Convertir Object a Long y Double
                List<Long> timestamps = rawTimestamps.stream()
                        .filter(Objects::nonNull)
                        .map(obj -> ((Number) obj).longValue())
                        .toList();

                List<Double> values = rawValues.stream()
                        .filter(Objects::nonNull)
                        .map(obj -> ((Number) obj).doubleValue())
                        .toList();

                if (timestamps.size() != values.size()) {
                    log.info("Inconsistencia en la cantidad de timestamps y valores para la métrica: {}", key);
                    return;
                }

                for (int i = 0; i < timestamps.size(); i++) {
                    Instant timestamp = Instant.ofEpochMilli(timestamps.get(i));

                    Map<String, String> tags = new HashMap<>();
                    frame.getSchema().getFields().stream()
                            .filter(field -> field.getLabels() != null && !field.getLabels().isEmpty())
                            .findFirst()
                            .ifPresent(field -> tags.putAll(field.getLabels()));

                    metrics.add(new MetricData(metricName, values.get(i), timestamp, tags));
                }
            }));

        return metrics;
    }
}