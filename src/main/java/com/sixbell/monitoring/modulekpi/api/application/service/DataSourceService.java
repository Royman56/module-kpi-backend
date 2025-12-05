package com.sixbell.monitoring.modulekpi.api.application.service;

import com.sixbell.monitoring.modulekpi.api.application.commons.ResponseBase;
import com.sixbell.monitoring.modulekpi.api.domain.model.DataRequestDTO;
import com.sixbell.monitoring.modulekpi.api.domain.model.dataoutput.DataOutput;
import com.sixbell.monitoring.modulekpi.api.domain.model.datasource.DataSource;
import com.sixbell.monitoring.modulekpi.api.domain.model.ftpserver.FTPServer;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.DataOutputRepository;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.DataSourceRepository;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.FTPServerRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DataSourceService {

    private final DataSourceRepository dataSourceRepository;
    private final FTPServerRepository ftpServerRepository;
    private final DataOutputRepository dataOutputRepository;

    public ResponseBase<List<DataSource>> getAllDataSources() {
        return ResponseBase.of(dataSourceRepository.findAll());
    }

    @Transactional
    public void saveData(DataRequestDTO requestDTO) {
        var dataSource = new DataSource();
        dataSource.setIdWeb(requestDTO.getIdWeb());
        dataSource.setApiUrl(requestDTO.getApiUrl());
        dataSource.setApiToken(requestDTO.getApiToken());
        dataSource = dataSourceRepository.save(dataSource);

        var ftpServer = new FTPServer();
        ftpServer.setDataSource(dataSource);
        ftpServer.setUrl(requestDTO.getFtpUrl());
        ftpServer.setPort(requestDTO.getFtpPort());
        ftpServer.setUsername(requestDTO.getFtpUser());
        ftpServer.setPassword(requestDTO.getFtpPassword());
        ftpServerRepository.save(ftpServer);

        var dataOutput = new DataOutput();
        dataOutput.setDataSource(dataSource);
        dataOutput.setExtension(requestDTO.getOutputExtension());
        dataOutputRepository.save(dataOutput);
    }
}