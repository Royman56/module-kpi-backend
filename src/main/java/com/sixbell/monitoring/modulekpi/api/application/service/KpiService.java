package com.sixbell.monitoring.modulekpi.api.application.service;

import com.sixbell.monitoring.modulekpi.api.application.commons.ResponseBase;
import com.sixbell.monitoring.modulekpi.api.domain.model.kpi.KpiDTO;
import com.sixbell.monitoring.modulekpi.api.domain.model.kpi.KpiMapper;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.KpiRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class KpiService {

    private final KpiRepository kpiRepository;
    private final KpiMapper kpiMapper;

    public ResponseBase<List<KpiDTO>> getKpis(Pageable pageable) {
        var kpis = kpiRepository.findAll(pageable);
        var kpiDtos = kpis.map(kpiMapper::toDto);
        return ResponseBase.of(kpiDtos);
    }
}
