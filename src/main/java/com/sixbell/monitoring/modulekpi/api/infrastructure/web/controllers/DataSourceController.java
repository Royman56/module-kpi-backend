package com.sixbell.monitoring.modulekpi.api.infrastructure.web.controllers;

import com.sixbell.monitoring.modulekpi.api.application.commons.ResponseBase;
import com.sixbell.monitoring.modulekpi.api.application.service.DataSourceService;
import com.sixbell.monitoring.modulekpi.api.domain.model.DataRequestDTO;
import com.sixbell.monitoring.modulekpi.api.domain.model.datasource.DataSource;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.sixbell.monitoring.modulekpi.api.domain.constants.MessageConstants.DATA_SAVED_SUCCESSFULLY;

@RestController
@RequestMapping("/datasources")
@Tag(name = "Datasources")
@RequiredArgsConstructor
public class DataSourceController {

    private final DataSourceService dataSourceService;

    @GetMapping
    public ResponseEntity<ResponseBase<List<DataSource>>> getAllDataSources() {
        return ResponseEntity.ok(dataSourceService.getAllDataSources());
    }

    @PostMapping
    public ResponseEntity<ResponseBase<String>> saveData(@RequestBody DataRequestDTO dataRequest) {
        dataSourceService.saveData(dataRequest);
        return ResponseEntity.ok(ResponseBase.of(DATA_SAVED_SUCCESSFULLY));
    }
}