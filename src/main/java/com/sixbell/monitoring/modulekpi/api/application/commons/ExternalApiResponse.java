package com.sixbell.monitoring.modulekpi.api.application.commons;

import lombok.Data;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

@Data
public class ExternalApiResponse {

    private List<Result> results;
    private Map<String, Object> meta;
    private Query query;

    @Data
    public static class Result {
        private List<Integer> metrics;
        private List<String> dimensions;
    }

    @Data
    public static class Query {
        @JsonProperty("site_id")
        private String siteId;
        private List<String> metrics;
        @JsonProperty("date_range")
        private List<String> dateRange;
        private List<Map<String, String>> filters;
        private List<String> dimensions;
        @JsonProperty("order_by")
        private List<List<String>> orderBy;
        private Map<String, Object> include;
        private Pagination pagination;
    }

    @Data
    public static class Pagination {
        private int offset;
        private int limit;
    }
}