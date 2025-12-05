package com.sixbell.monitoring.modulekpi.api.application.commons;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExternalApiRequest {
    @JsonProperty("site_id")
    private String siteId;
    private List<String> metrics;
    @JsonProperty("date_range")
    private String dateRange;
    private List<String> dimensions;
}
