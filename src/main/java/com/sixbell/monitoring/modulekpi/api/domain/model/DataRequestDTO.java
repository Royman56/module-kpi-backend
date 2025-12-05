package com.sixbell.monitoring.modulekpi.api.domain.model;


import lombok.Data;

@Data
public class DataRequestDTO {
    private String idWeb;
    private String apiUrl;
    private String apiToken;

    private String ftpUrl;
    private Integer ftpPort;
    private String ftpUser;
    private String ftpPassword;

    private String outputExtension;
}
