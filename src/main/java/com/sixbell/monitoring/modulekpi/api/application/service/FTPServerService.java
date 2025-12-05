package com.sixbell.monitoring.modulekpi.api.application.service;

import com.sixbell.monitoring.modulekpi.api.application.commons.ResponseBase;
import com.sixbell.monitoring.modulekpi.api.domain.model.ftpserver.FTPServer;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.FTPServerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FTPServerService {

    private final FTPServerRepository ftpServerRepository;

    public ResponseBase<List<FTPServer>> getAllFTPServers() {
        return ResponseBase.of(ftpServerRepository.findAll());
    }

    public ResponseBase<FTPServer> saveFTPServer(FTPServer ftpServer) {
        return ResponseBase.of(ftpServerRepository.save(ftpServer));
    }
}
