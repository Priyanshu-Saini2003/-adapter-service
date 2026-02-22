package com.in2it.cats.adapter.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class IntegrationInfoDTO {

    private String id;
    private String name;
    private String domain;
    private String toolName;
    private String selectedIntegration;
    private APIInfo apiInfo;
    private List<SchemaHeaderMapping> schemaHeaderMappings;

    @Data
    public static class APIInfo{
        private String methodType;
        private String endPoint;
        private String description;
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
