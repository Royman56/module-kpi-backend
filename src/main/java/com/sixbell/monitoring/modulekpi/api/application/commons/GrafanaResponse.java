package com.sixbell.monitoring.modulekpi.api.application.commons;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
public class GrafanaResponse {
    private Map<String, Result> results;

    @lombok.Data
    @NoArgsConstructor
    public static class Result {
        private int status;
        private List<Frame> frames;
    }

    @lombok.Data
    @NoArgsConstructor
    public static class Frame {
        private Schema schema;
        private Data data;
    }

    @lombok.Data
    @NoArgsConstructor
    public static class Schema {
        private String refId;
        private Meta meta;
        private List<Field> fields;
    }

    @lombok.Data
    @NoArgsConstructor
    public static class Meta {
        private String type;
        private List<Integer> typeVersion;
        private Custom custom;
    }

    @lombok.Data
    @NoArgsConstructor
    public static class Custom {
        private String resultType;
    }

    @lombok.Data
    @NoArgsConstructor
    public static class Field {
        private String name;
        private String type;
        private TypeInfo typeInfo;
        private Config config;
        private Map<String, String> labels;
    }

    @lombok.Data
    @NoArgsConstructor
    public static class TypeInfo {
        private String frame;
    }

    @lombok.Data
    @NoArgsConstructor
    public static class Config {
        private String displayNameFromDS;
    }

    @lombok.Data
    @NoArgsConstructor
    public static class Data {
        private List<List<Object>> values;
    }
}

