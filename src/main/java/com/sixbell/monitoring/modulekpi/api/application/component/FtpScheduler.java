package com.sixbell.monitoring.modulekpi.api.application.component;

import com.sixbell.monitoring.modulekpi.api.application.commons.GrafanaResponse;
import com.sixbell.monitoring.modulekpi.api.application.service.CsvService;
import com.sixbell.monitoring.modulekpi.api.application.service.FtpService;
import com.sixbell.monitoring.modulekpi.api.domain.model.dataoutput.DataOutput;
import com.sixbell.monitoring.modulekpi.api.domain.model.ftpserver.FTPServer;
import com.sixbell.monitoring.modulekpi.api.domain.model.kpi.Kpi;
import com.sixbell.monitoring.modulekpi.api.domain.model.metricdata.MetricData;
import com.sixbell.monitoring.modulekpi.api.domain.port.ExternalApiPort;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.DataOutputRepository;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.FTPServerRepository;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.KpiRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class FtpScheduler {

    private final ThreadPoolTaskScheduler taskScheduler;
    private final KpiRepository kpiRepository;
    private final DataOutputRepository dataOutputRepository;
    private final FTPServerRepository ftpServerRepository;
    private final GrafanaMapper grafanaMapper;
    private final FtpService ftpService;
    private final CsvService csvService;
    private final ExternalApiPort externalApiPort;

    @Scheduled(cron = "${scheduler.ftpCron}")
    public void fetchAndSendMetrics() {
        log.info("Iniciando tarea programada para generar archivos por categoría y subirlos al FTP.");
        taskScheduler.execute(this::exportMetricsToFTP);
    }

    @Retryable(
            retryFor = {RuntimeException.class},
            maxAttemptsExpression = "${scheduler.maxAttempts}",
            backoff = @Backoff(delayExpression = "${scheduler.retryDelay}")
    )
    public void exportMetricsToFTP() {
        log.info("Iniciando exportación de métricas a FTP");

        String fileExtension = dataOutputRepository.findFirstByOrderByIdAsc()
                .map(DataOutput::getExtension)
                .orElse(".csv");

        FTPServer ftpServer = ftpServerRepository.findFirstByOrderByIdAsc()
                .orElse(null);
        if (ftpServer == null) {
            log.warn("No se encontró configuración de FTP");
            return;
        }

        // Obtener KPIs habilitados
        List<Kpi> enabledKpis = kpiRepository.findByStatusTrue();
        if (enabledKpis.isEmpty()) {
            log.warn("No hay KPIs habilitados");
            return;
        }

        Map<String, List<Kpi>> kpisByCategory = enabledKpis.stream()
                .filter(kpi -> kpi.getCategory() != null)
                .collect(Collectors.groupingBy(kpi -> kpi.getCategory().getName()));

        // Procesar cada categoría
        for (Map.Entry<String, List<Kpi>> entry : kpisByCategory.entrySet()) {
            String categoryName = entry.getKey();
            List<Kpi> categoryKpis = entry.getValue();

            List<MetricData> categoryMetrics = new ArrayList<>();
            for (Kpi kpi : categoryKpis) {
                String metricName = convertKpiNameToGrafanaFormat(kpi.getName());
                GrafanaResponse response = externalApiPort.fetchMetrics(metricName);
                if (response != null) {
                    categoryMetrics.addAll(grafanaMapper.mapToMetricData(response, metricName));
                }
            }

            if (categoryMetrics.isEmpty()) {
                log.warn("No se encontraron métricas para la categoría: {}", categoryName);
                continue;
            }

            // Generar archivo por categoría
            String safeCategoryName = categoryName.replaceAll("\\s+", "_").toLowerCase();
            String filePath = csvService.generateCsvFile(categoryMetrics, fileExtension, safeCategoryName);

            // Subir archivo al FTP
            boolean success = ftpService.uploadFile(filePath, ftpServer);
            if (success) {
                log.info("Archivo de categoría '{}' subido correctamente: {}", categoryName, filePath);
            } else {
                log.error("Error al subir archivo de categoría '{}'", categoryName);
            }
        }
    }

    private String convertKpiNameToGrafanaFormat(String kpiName) {
        return kpiName.replace(" ", "_");
    }

    @Recover
    public void recover(Exception e) {
        log.error("Error final tras agotar reintentos: {}", e.getMessage(), e);
    }
}