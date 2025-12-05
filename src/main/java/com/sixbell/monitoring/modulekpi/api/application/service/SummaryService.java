package com.sixbell.monitoring.modulekpi.api.application.service;

import com.sixbell.monitoring.modulekpi.api.application.commons.ResponseBase;
import com.sixbell.monitoring.modulekpi.api.domain.model.category.Category;
import com.sixbell.monitoring.modulekpi.api.domain.model.kpi.Kpi;
import com.sixbell.monitoring.modulekpi.api.domain.model.summary.SummaryDTO;
import com.sixbell.monitoring.modulekpi.api.infrastructure.configuration.errors.BaseException;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SummaryService {

    private final KpiRepository kpiRepository;
    private final FTPServerRepository ftpServerRepository;
    private final DataOutputRepository dataOutputRepository;
    private final CategoryRepository categoryRepository;
    private final DataSourceRepository dataSourceRepository;

    public ResponseBase<SummaryDTO> getSummary(Long id) {
        var dataSource = dataSourceRepository.findById(id)
                .orElseThrow(() -> new BaseException("DataSource not found for id: " + id));

        var configurationFTP = ftpServerRepository.findById(id).isPresent();

        var kpiCounts = kpiRepository.findAll().stream()
                .collect(Collectors.partitioningBy(Kpi::getStatus, Collectors.counting()));
        var enabledKpis = kpiCounts.getOrDefault(true, 0L);
        var disabledKpis = kpiCounts.getOrDefault(false, 0L);
        var categoryCounts = categoryRepository.findAll().stream()
                .collect(Collectors.partitioningBy(Category::getStatus, Collectors.counting()));
        var enabledCategories = categoryCounts.getOrDefault(true, 0L);
        var disabledCategories = categoryCounts.getOrDefault(false, 0L);

        var dataOutput = dataOutputRepository.findById(id)
                .orElseThrow(() -> new BaseException("DataOutput not found for id: " + id));

        var summaryDTO = SummaryDTO.builder()
                .idWeb(dataSource.getIdWeb())
                .apiUrl(dataSource.getApiUrl())
                .apiToken(dataSource.getApiToken())
                .configurationFTP(configurationFTP)
                .extension(dataOutput.getExtension())
                .enabledKpis(enabledKpis)
                .disabledKpis(disabledKpis)
                .enabledCategories(enabledCategories)
                .disabledCategories(disabledCategories)
                .build();

        return ResponseBase.of(summaryDTO);
    }

}
