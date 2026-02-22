package com.in2it.cats.adapter.v2.entity;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Data
@Document(collection = "integration_config")
public class IntegrationInfoEntity {
    @Id
    private String id;
    private String name;
    private String domain;
    private String toolName;
    private boolean isActive;
    private String selectedIntegration;
    private APIInfo apiInfo;
    private LocalDateTime createdOn;
    private LocalDateTime updatedOn;
    private List<SchemaHeaderMapping> schemaHeaderMappings;
    private boolean isRunbook;

    @Data
    public static class APIInfo{
        private String methodType;
        private String endPoint;
        private String description;
        private String solutionArea;
        private String subSolutionArea;
        private String service;
        private String workflow;
        private List<Parameters> parametersList;
    }

    @Data
    public static class Parameters{
        private String parameterName;
        private String dataType;
        private String value;
        private String mandatory;
    }

    @Data
    public static class SchemaHeaderMapping{
        private String schemaName;
        private List<String> selectedHeaders;
        private List<HeaderIntegration> headerIntegrations;
    }

    @Data
    public static class HeaderIntegration{
        private String selectedHeader;
        private String integratedHeader;
        private List<LookupValue> lookupValues;

    }

    @Data
    public static class LookupValue{
        private String defaultValue;
        private String lookupValue;
    }

}
