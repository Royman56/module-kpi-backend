package com.sixbell.monitoring.modulekpi.api.infrastructure.web.controllers;

import com.sixbell.monitoring.modulekpi.api.application.commons.ResponseBase;
import com.sixbell.monitoring.modulekpi.api.application.service.ConfigurationService;
import com.sixbell.monitoring.modulekpi.api.domain.model.DataRequestDTO;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/configurations")
@Tag(name = "Configurations")
@RequiredArgsConstructor
public class ConfigurationController {

    private final ConfigurationService configurationService;

    @GetMapping("/{id}")
    public ResponseEntity<ResponseBase<DataRequestDTO>> getConfiguration(@PathVariable Long id) {
        return ResponseEntity.ok(configurationService.getConfiguration(id));
    }

    @PostMapping
    public ResponseEntity<ResponseBase<String>> saveConfiguration(@RequestBody DataRequestDTO dataRequest) {
        configurationService.saveConfiguration(dataRequest);
        return ResponseEntity.ok(ResponseBase.of("Datos guardados correctamente"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseBase<String>>  modifyConfiguration(@PathVariable Long id, @RequestBody DataRequestDTO dataRequest) {
        configurationService.modifyConfiguration(id, dataRequest);
        return ResponseEntity.ok(ResponseBase.of("Datos modificados correctamente"));
    }
}
