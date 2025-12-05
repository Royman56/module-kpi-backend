package com.sixbell.monitoring.modulekpi.api.infrastructure.web.controllers;

import com.sixbell.monitoring.modulekpi.api.application.commons.ExternalApiResponse;
import com.sixbell.monitoring.modulekpi.api.application.commons.ResponseBase;
import com.sixbell.monitoring.modulekpi.api.application.service.ExternalApiService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/dashboards")
@Tag(name = "Dashboards")
@RequiredArgsConstructor
public class DashboardController {

    private final ExternalApiService externalApiService;

    @GetMapping("/data")
    public ResponseEntity<ResponseBase<ExternalApiResponse>> fetchData(
            @RequestParam String siteId,
            @RequestParam(defaultValue = "7d") String dateRange,
            @RequestParam String metrics,
            @RequestParam String dimensions) {

        return ResponseEntity.ok(externalApiService.getExternalData(siteId, dateRange, metrics, dimensions));
    }
}
