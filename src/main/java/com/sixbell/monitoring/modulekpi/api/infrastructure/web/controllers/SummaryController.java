package com.sixbell.monitoring.modulekpi.api.infrastructure.web.controllers;

import com.sixbell.monitoring.modulekpi.api.application.commons.ResponseBase;
import com.sixbell.monitoring.modulekpi.api.application.service.SummaryService;
import com.sixbell.monitoring.modulekpi.api.domain.model.summary.SummaryDTO;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/summary")
@Tag(name = "Summary")
@RequiredArgsConstructor
public class SummaryController {

    private final SummaryService summaryService;

    @GetMapping("/{id}")
    public ResponseEntity<ResponseBase<SummaryDTO>> getSummary(@PathVariable Long id) {
        return ResponseEntity.ok(summaryService.getSummary(id));
    }

}
