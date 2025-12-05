package com.sixbell.monitoring.modulekpi.api.application.service;

import com.sixbell.monitoring.modulekpi.api.application.commons.ResponseBase;
import com.sixbell.monitoring.modulekpi.api.domain.model.dataoutput.DataOutput;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.DataOutputRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DataOutputService {

    private final DataOutputRepository dataOutputRepository;

    public ResponseBase<List<DataOutput>> getAllDataOutputs() {
        return ResponseBase.of(dataOutputRepository.findAll());
    }

    public ResponseBase<DataOutput> saveDataOutput(DataOutput dataOutput) {
        return ResponseBase.of(dataOutputRepository.save(dataOutput));
    }
}
