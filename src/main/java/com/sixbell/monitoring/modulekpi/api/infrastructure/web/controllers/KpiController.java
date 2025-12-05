package com.sixbell.monitoring.modulekpi.api.infrastructure.web.controllers;

import com.sixbell.monitoring.modulekpi.api.application.commons.ResponseBase;
import com.sixbell.monitoring.modulekpi.api.application.service.KpiService;
import com.sixbell.monitoring.modulekpi.api.domain.model.kpi.KpiDTO;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/kpis")
@Tag(name = "Kpi")
@RequiredArgsConstructor
public class KpiController {

    private final KpiService kpiService;

    @GetMapping
    public ResponseEntity<ResponseBase<List<KpiDTO>>> getKpis(@RequestParam int page, @RequestParam int size) {
        Pageable pageable = PageRequest.of(page - 1, size); // Adjust page number to be base 1
        ResponseBase<List<KpiDTO>> response = kpiService.getKpis(pageable);
        return ResponseEntity.ok(response);
    }
}