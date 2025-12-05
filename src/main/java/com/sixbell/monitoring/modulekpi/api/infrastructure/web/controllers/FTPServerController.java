package com.sixbell.monitoring.modulekpi.api.infrastructure.web.controllers;

import com.sixbell.monitoring.modulekpi.api.application.commons.ResponseBase;
import com.sixbell.monitoring.modulekpi.api.application.service.FTPServerService;
import com.sixbell.monitoring.modulekpi.api.domain.model.ftpserver.FTPServer;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/ftpservers")
@Tag(name = "FTPServers")
@RequiredArgsConstructor
public class FTPServerController {

    private final FTPServerService ftpServerService;

    @GetMapping
    public ResponseEntity<ResponseBase<List<FTPServer>>> getAllFTPServers() {
        return ResponseEntity.ok(ftpServerService.getAllFTPServers());
    }

    @PostMapping
    public ResponseEntity<ResponseBase<FTPServer>> saveFTPServer(@RequestBody FTPServer ftpServer) {
        return ResponseEntity.ok(ftpServerService.saveFTPServer(ftpServer));
    }
}