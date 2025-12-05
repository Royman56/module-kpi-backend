package com.sixbell.monitoring.modulekpi.api.application.service;

import com.sixbell.crypto.AESCrypto;
import com.sixbell.monitoring.modulekpi.api.application.commons.ResponseBase;
import com.sixbell.monitoring.modulekpi.api.domain.model.DataRequestDTO;
import com.sixbell.monitoring.modulekpi.api.domain.model.dataoutput.DataOutput;
import com.sixbell.monitoring.modulekpi.api.domain.model.datasource.DataSource;
import com.sixbell.monitoring.modulekpi.api.domain.model.ftpserver.FTPServer;
import com.sixbell.monitoring.modulekpi.api.infrastructure.configuration.errors.BaseException;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.DataOutputRepository;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.DataSourceRepository;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.FTPServerRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import static com.sixbell.monitoring.modulekpi.api.domain.constants.MessageConstants.DATA_NOT_FOUND;
import static com.sixbell.monitoring.modulekpi.api.domain.constants.MessageConstants.SUCCESSFULLY_MODIFIED_DATA;

@Service
@RequiredArgsConstructor
public class ConfigurationService {

    @Value("${crypto.key}")
    private String cryptoKey;
    @Value("${crypto.iv}")
    private String cryptoIv;

    private final DataSourceRepository dataSourceRepository;
    private final FTPServerRepository ftpServerRepository;
    private final DataOutputRepository dataOutputRepository;

    public ResponseBase<DataRequestDTO> getConfiguration(Long id) {
        var dataSource = dataSourceRepository.findById(id).orElseThrow(() -> new BaseException(DATA_NOT_FOUND));

        // Buscar FTPServer y DataOutput relacionados
        var ftpServer = ftpServerRepository.findById(id)
                .orElse(new FTPServer()); // Si no existe, devuelve un objeto vacío

        var dataOutput = dataOutputRepository.findById(id)
                .orElse(new DataOutput()); // Si no existe, devuelve un objeto vacío

        // Construir DTO con los datos obtenidos
        var configurationDTO = new DataRequestDTO();
        configurationDTO.setIdWeb(dataSource.getIdWeb());
        configurationDTO.setApiUrl(dataSource.getApiUrl());
        configurationDTO.setApiToken("");

        configurationDTO.setFtpUrl(ftpServer.getUrl());
        configurationDTO.setFtpPort(ftpServer.getPort());
        configurationDTO.setFtpUser(ftpServer.getUsername());
        configurationDTO.setFtpPassword("");

        configurationDTO.setOutputExtension(dataOutput.getExtension());

        return ResponseBase.of(configurationDTO);
    }

    @Transactional
    public void saveConfiguration(DataRequestDTO requestDTO) {
        encryptSensitiveFields(requestDTO);

        var dataSource = new DataSource();
        updateDataSource(dataSource, requestDTO);
        dataSource = dataSourceRepository.save(dataSource);

        var ftpServer = new FTPServer();
        ftpServer.setDataSource(dataSource);
        updateFtpServer(ftpServer, requestDTO);
        ftpServerRepository.save(ftpServer);

        var dataOutput = new DataOutput();
        dataOutput.setDataSource(dataSource);
        updateDataOutput(dataOutput, requestDTO);
        dataOutputRepository.save(dataOutput);
    }

    @Transactional
    public ResponseEntity<String> modifyConfiguration(Long id, DataRequestDTO dataRequest) {
        encryptSensitiveFields(dataRequest);

        var dataSource = dataSourceRepository.findById(id).orElseThrow(() -> new BaseException(DATA_NOT_FOUND));
        var ftpServer = ftpServerRepository.findById(id).orElseThrow(() -> new BaseException(DATA_NOT_FOUND));
        var dataOutput = dataOutputRepository.findById(id).orElseThrow(() -> new BaseException(DATA_NOT_FOUND));

        updateDataSource(dataSource, dataRequest);
        updateFtpServer(ftpServer, dataRequest);
        updateDataOutput(dataOutput, dataRequest);

        dataSourceRepository.save(dataSource);
        ftpServerRepository.save(ftpServer);
        dataOutputRepository.save(dataOutput);

        return ResponseEntity.ok(SUCCESSFULLY_MODIFIED_DATA);
    }

    private void encryptSensitiveFields(DataRequestDTO dto) {
        var aesCrypto = new AESCrypto(cryptoKey, cryptoIv);
        dto.setApiToken(aesCrypto.encrypt(dto.getApiToken()));
        dto.setFtpPassword(aesCrypto.encrypt(dto.getFtpPassword()));
    }

    private void updateDataSource(DataSource ds, DataRequestDTO dto) {
        if (dto.getIdWeb() != null) ds.setIdWeb(dto.getIdWeb());
        if (dto.getApiUrl() != null) ds.setApiUrl(dto.getApiUrl());
        if (dto.getApiToken() != null) ds.setApiToken(dto.getApiToken());
    }

    private void updateFtpServer(FTPServer ftp, DataRequestDTO dto) {
        if (dto.getFtpUrl() != null) ftp.setUrl(dto.getFtpUrl());
        if (dto.getFtpPort() != null) ftp.setPort(dto.getFtpPort());
        if (dto.getFtpUser() != null) ftp.setUsername(dto.getFtpUser());
        if (dto.getFtpPassword() != null) ftp.setPassword(dto.getFtpPassword());
    }

    private void updateDataOutput(DataOutput out, DataRequestDTO dto) {
        if (dto.getOutputExtension() != null) out.setExtension(dto.getOutputExtension());
    }
}
