package com.sixbell.monitoring.modulekpi.api.application.commons;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GrafanaQueryRequest {
    private List<Query> queries;
    private String from;
    private String to;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Query {
        private String refId;
        private Datasource datasource;
        private String expr;
        private String format;
        private int intervalMs;
        private int maxDataPoints;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Datasource {
        private String uid;
    }
}

