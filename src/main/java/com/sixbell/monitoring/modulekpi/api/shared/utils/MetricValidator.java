package com.sixbell.monitoring.modulekpi.api.shared.utils;

import com.sixbell.monitoring.modulekpi.api.domain.model.metricdata.MetricData;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class MetricValidator {

    private MetricValidator() {
        // Utility class - prevent instantiation
    }

    public static boolean isDurationMetric(String kpiName) {
        if (kpiName == null) {
            return false;
        }
        return kpiName.equalsIgnoreCase("Duration_of_stay_per_view") ||
                kpiName.equalsIgnoreCase("Duration_of_stay_on_the_portal");
    }

    public static String formatMetricValue(MetricData metric) {
        if (isDurationMetric(metric.getKpiName())) {
            long totalSeconds = Math.round(metric.getValue()); // Convertir a segundos
            Duration duration = Duration.ofSeconds(totalSeconds);

            long hours = duration.toHours();
            long minutes = duration.toMinutesPart();
            long seconds = duration.toSecondsPart();

            if (hours > 0) {
                return String.format("%02d:%02d:%02d", hours, minutes, seconds); // Formato HH:mm:ss
            } else {
                return String.format("%02d:%02d", minutes, seconds); // Formato MM:ss
            }
        }
        return String.valueOf(metric.getValue());
    }

    public static String[] buildHeaders(Set<String> kpiNames) {
        List<String> headers = new ArrayList<>();
        headers.add("Time");
        headers.addAll(kpiNames);
        return headers.toArray(new String[0]);
    }
}
