package com.sixbell.monitoring.modulekpi.api.application.service;

import com.sixbell.monitoring.modulekpi.api.domain.model.metricdata.MetricData;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.stereotype.Service;

import java.io.FileWriter;
import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static com.sixbell.monitoring.modulekpi.api.shared.utils.MetricValidator.buildHeaders;
import static com.sixbell.monitoring.modulekpi.api.shared.utils.MetricValidator.formatMetricValue;

@Service
@RequiredArgsConstructor
@Slf4j
public class CsvService {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.systemDefault());

    public String generateCsvFile(List<MetricData> metrics, String fileExtension, String fileNameBase) {
        String safeBaseName = fileNameBase.replaceAll("\\s+", "_").replaceAll("[^a-zA-Z0-9_\\-]", "");

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String filePath = safeBaseName + "_" + timestamp + fileExtension;

        Map<Instant, Map<String, String>> timeGroupedMetrics = new TreeMap<>();

        for (MetricData metric : metrics) {
            String kpiName = metric.getKpiName();
            String formattedValue = "Device_type".equals(kpiName)
                    ? metric.getTags().get("device")
                    : formatMetricValue(metric);

            timeGroupedMetrics
                    .computeIfAbsent(metric.getTimestamp(), k -> new HashMap<>())
                    .put(kpiName, formattedValue);
        }

        Set<String> allKpis = metrics.stream()
                .map(MetricData::getKpiName)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        try (FileWriter writer = new FileWriter(filePath);
             CSVPrinter csvPrinter = new CSVPrinter(writer,
                     CSVFormat.DEFAULT.builder()
                             .setHeader(buildHeaders(allKpis))
                             .get())) {

            for (Map.Entry<Instant, Map<String, String>> entry : timeGroupedMetrics.entrySet()) {
                Instant instant = entry.getKey();
                Map<String, String> kpiValues = entry.getValue();

                List<String> row = new ArrayList<>();
                row.add(FORMATTER.format(instant));
                for (String kpi : allKpis) {
                    row.add(kpiValues.getOrDefault(kpi, ""));
                }

                csvPrinter.printRecord(row);
            }

            csvPrinter.flush();
            return filePath;
        } catch (IOException e) {
            log.error("Error al generar archivo CSV", e);
            return null;
        }
    }
}

