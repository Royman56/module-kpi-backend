package com.sixbell.monitoring.modulekpi.api.domain.port;

import com.sixbell.monitoring.modulekpi.api.application.commons.ExternalApiRequest;
import com.sixbell.monitoring.modulekpi.api.application.commons.ExternalApiResponse;
import com.sixbell.monitoring.modulekpi.api.application.commons.GrafanaResponse;

public interface ExternalApiPort {
    ExternalApiResponse fetchExternalData(ExternalApiRequest request);
    GrafanaResponse fetchMetrics(String metricName);
}
