package com.in2it.cats.adapter.v2.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class IntegrationRequestDTO {
        private String id;
        private String name;
        private String domain;
        private String toolName;
        private String selectedIntegration;
        private APIInfoDTO apiInfo;
        private List<SchemaHeaderMappingDTO> schemaHeaderMappings;
        @JsonProperty("isRunbook")
        private boolean isRunbook;



        @Data
        public static class APIInfoDTO{
            private String methodType;
            private String endPoint;
            private String description;
            private String solutionArea;
            private String subSolutionArea;
            private String service;
            private String workflow;
            private List<ParametersDTO> parametersList;
        }

        @Data
        public static class ParametersDTO{
            private String parameterName;
            private String dataType;
            private String value;
            private String mandatory;
        }

        @Data
        public static class SchemaHeaderMappingDTO{
            private String schemaName;
            private List<String> selectedHeaders;
            private List<HeaderIntegrationDTO> headerIntegrations;
        }

        @Data
        public static class HeaderIntegrationDTO{
            private String selectedHeader;
            private String integratedHeader;
            private List<LookupValueDTO> lookupValues;

        }

        @Data
        public static class LookupValueDTO{
            private String defaultValue;
            private String lookupValue;
        }


    }
