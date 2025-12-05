package com.sixbell.monitoring.modulekpi.api.application.service;

import com.sixbell.monitoring.modulekpi.api.application.commons.ExternalApiRequest;
import com.sixbell.monitoring.modulekpi.api.application.commons.ExternalApiResponse;
import com.sixbell.monitoring.modulekpi.api.application.commons.ResponseBase;
import com.sixbell.monitoring.modulekpi.api.domain.port.ExternalApiPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
@RequiredArgsConstructor
public class ExternalApiService {

    private final ExternalApiPort externalApiPort;

    public ResponseBase<ExternalApiResponse> getExternalData(String siteId, String dateRange, String metrics, String dimensions) {
        var request = new ExternalApiRequest(siteId, Collections.singletonList(metrics), dateRange, Collections.singletonList(dimensions));
        return ResponseBase.of(externalApiPort.fetchExternalData(request));
    }
}
