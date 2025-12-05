package com.sixbell.monitoring.modulekpi.api.infrastructure.web.controllers;

import com.sixbell.monitoring.modulekpi.api.application.commons.ResponseBase;
import com.sixbell.monitoring.modulekpi.api.application.service.DataOutputService;
import com.sixbell.monitoring.modulekpi.api.domain.model.dataoutput.DataOutput;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/dataoutputs")
@Tag(name = "Dataoutputs")
@RequiredArgsConstructor
public class DataOutputController {

    private final DataOutputService dataOutputService;

    @GetMapping
    public ResponseEntity<ResponseBase<List<DataOutput>>> getAllDataOutputs() {
        return ResponseEntity.ok(dataOutputService.getAllDataOutputs());
    }

    @PostMapping
    public ResponseEntity<ResponseBase<DataOutput>> saveDataOutput(@RequestBody DataOutput dataOutput) {
        return ResponseEntity.ok(dataOutputService.saveDataOutput(dataOutput));
    }
}