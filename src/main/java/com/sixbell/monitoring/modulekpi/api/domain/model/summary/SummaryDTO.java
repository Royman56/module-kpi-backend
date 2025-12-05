package com.sixbell.monitoring.modulekpi.api.domain.model.summary;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SummaryDTO {
    private String idWeb;
    private String apiUrl;
    private String apiToken;
    private Boolean configurationFTP;
    private String extension;
    private Long enabledKpis;
    private Long disabledKpis;
    private Long enabledCategories;
    private Long disabledCategories;
}
