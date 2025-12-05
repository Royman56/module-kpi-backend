package com.sixbell.monitoring.modulekpi.api.application.service;

import com.sixbell.monitoring.modulekpi.api.application.commons.ExternalApiResponse;
import com.sixbell.monitoring.modulekpi.api.domain.model.kpi.Kpi;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.MetricsConfigRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.sixbell.monitoring.modulekpi.api.domain.constants.MessageConstants.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class MetricsProcessorService {

    private static final String DURATION_OF_STAY_KPI = "Duration of stay per view";
    private static final String CONVERSION_RATE_KPI = "Conversion rate";
    private static final String TIMESTAMP_PATTERN = "yyyy-MM-dd HH:00:00";
    private static final String TIMESTAMP_REGEX = "\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}";

    private final OpenTelemetryService openTelemetryService;
    private final MetricsConfigRepository configRepository;

    public void processMetrics(ExternalApiResponse response) {
        List<ExternalApiResponse.Result> results = response.getResults();
        if (results == null || results.isEmpty()) {
            log.info("No se encontraron resultados en la respuesta de Plausible.");
            return;
        }

        String targetTimestamp = getTargetTimestamp();
        ExternalApiResponse.Result selectedEntry = findEntryForTimestamp(results, targetTimestamp);
        Map<String, List<String>> activeMetrics = getActiveMetrics();
        Map<String, Double> extractedMetrics = extractMetricsFromEntry(selectedEntry, response.getQuery());

        logProcessingInfo(selectedEntry, targetTimestamp);
        processAllKpis(selectedEntry, results, targetTimestamp, extractedMetrics, activeMetrics, response.getQuery());
    }

    private String getTargetTimestamp() {
        LocalDateTime targetDateTime = LocalDateTime.now().minusHours(1).truncatedTo(ChronoUnit.HOURS);
        return targetDateTime.format(DateTimeFormatter.ofPattern(TIMESTAMP_PATTERN));
    }

    private ExternalApiResponse.Result findEntryForTimestamp(List<ExternalApiResponse.Result> results, String targetTimestamp) {
        return results.stream()
                .filter(result -> result.getDimensions() != null && !result.getDimensions().isEmpty())
                .filter(result -> targetTimestamp.equals(extractTimestamp(result.getDimensions())))
                .findFirst()
                .orElse(null);
    }

    private Map<String, List<String>> getActiveMetrics() {
        return configRepository.findActiveKpis().stream()
                .collect(Collectors.toMap(Kpi::getName, Kpi::getMetrics));
    }

    private Map<String, Double> extractMetricsFromEntry(ExternalApiResponse.Result selectedEntry, ExternalApiResponse.Query query) {
        return (selectedEntry != null) ? extractMetrics(selectedEntry, query) : Collections.emptyMap();
    }

    private void logProcessingInfo(ExternalApiResponse.Result selectedEntry, String targetTimestamp) {
        if (selectedEntry == null) {
            log.info("No hay datos en la API para la fecha {}. Enviando métricas con valor 0.", targetTimestamp);
        } else {
            log.info("Procesando métricas para la fecha {}", targetTimestamp);
        }
    }

    private void processAllKpis(ExternalApiResponse.Result selectedEntry, List<ExternalApiResponse.Result> results,
                               String targetTimestamp, Map<String, Double> extractedMetrics,
                               Map<String, List<String>> activeMetrics, ExternalApiResponse.Query query) {
        activeMetrics.forEach((kpiName, metricKeys) -> {
            if (DURATION_OF_STAY_KPI.equals(kpiName)) {
                processDurationOfStay(selectedEntry, results, targetTimestamp, extractedMetrics);
            } else if (CONVERSION_RATE_KPI.equals(kpiName)) {
                processConversionRate(query, results);
            } else {
                processStandardMetrics(kpiName, metricKeys, extractedMetrics);
            }
        });

        processDeviceTypeMetric(query, selectedEntry);
    }

    private void processStandardMetrics(String kpiName, List<String> metricKeys, Map<String, Double> extractedMetrics) {
        metricKeys.forEach(metricKey -> {
            if (extractedMetrics.containsKey(metricKey)) {
                openTelemetryService.sendMetric(kpiName, extractedMetrics.get(metricKey));
            }
        });
    }

    private void processDeviceTypeMetric(ExternalApiResponse.Query query, ExternalApiResponse.Result selectedEntry) {
        if (isDeviceTypeQuery(query) && selectedEntry != null) {
            String deviceType = selectedEntry.getDimensions().getFirst();
            openTelemetryService.sendMetric(DEVICE_TYPE, deviceType);
        }
    }

    private void processDurationOfStay(ExternalApiResponse.Result selectedEntry, List<ExternalApiResponse.Result> results,
                                       String formattedTargetTimestamp, Map<String, Double> extractedMetrics) {
        Double visitDuration = extractedMetrics.get("visit_duration");
        if (visitDuration == null || extractedMetrics.size() != 1) return;

        ExternalApiResponse.Result lastResult = results.getLast();
        String lastTimestampStr = extractTimestamp(lastResult.getDimensions());

        if (formattedTargetTimestamp.equals(lastTimestampStr)) {
            String pageView = selectedEntry.getDimensions().get(1);
            openTelemetryService.sendMetric(DURATION_OF_STAY_PER_VIEW, visitDuration, pageView);
        }
    }

    private void processConversionRate(ExternalApiResponse.Query query, List<ExternalApiResponse.Result> results) {
        if (query.getMetrics().contains("conversion_rate")) {
            results.forEach(result -> {
                List<Integer> metrics = result.getMetrics();
                List<String> dimensions = result.getDimensions();
                if (!metrics.isEmpty() && dimensions.size() > 1) {
                    double conversionRate = metrics.getFirst();
                    String goal = dimensions.getFirst();
                    openTelemetryService.sendMetric(CONVERSION_RATE, conversionRate, goal);
                }
            });
        }
    }

    private Map<String, Double> extractMetrics(ExternalApiResponse.Result result, ExternalApiResponse.Query query) {
        Map<String, Double> metricsMap = new HashMap<>();
        List<String> queryMetrics = query.getMetrics();
        List<Integer> metricsValues = result.getMetrics();

        if (queryMetrics.size() == metricsValues.size()) {
            for (int i = 0; i < queryMetrics.size(); i++) {
                metricsMap.put(queryMetrics.get(i), metricsValues.get(i).doubleValue());
            }
        }
        return metricsMap;
    }

    private boolean isDeviceTypeQuery(ExternalApiResponse.Query query) {
        return query.getDimensions().contains("visit:device");
    }

    private String extractTimestamp(List<String> dimensions) {
        return dimensions.stream()
                .filter(value -> value.matches(TIMESTAMP_REGEX))
                .findFirst()
                .orElse("");
    }
}
