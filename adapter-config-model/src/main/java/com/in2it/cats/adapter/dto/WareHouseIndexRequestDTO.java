package com.in2it.cats.adapter.dto;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class WareHouseIndexRequestDTO {
    @NotEmpty(message = "schema name can not be empty")
    @NotNull(message = "schema name can not be null")
    private List<Indices> schemas;
    
    @NotBlank(message = "Connection Id must not be blank ")
    @NotNull(message = "Connection Id must not be null")
    @JsonProperty("connection_id")
    String connectionId;
    
    @NotBlank(message = "Previous node Id must not be blank ")
    @NotNull(message = "Previous node Id must not be null")
    @JsonProperty("previous_node_id")
    private String previousNodeId;
    
    @JsonProperty("warehouse_id")
    private String warehouseId;
    
    @JsonProperty("node_id")
    @NotBlank(message = "Node Id must not be blank ")
    @NotNull(message = "Node Id must not be null")
    private String nodeId;
    
    @JsonProperty("pipeline_id")
    @NotBlank(message = "Pipeline Id must not be blank ")
    @NotNull(message = "Pipeline Id must not be null")
    private String pipelineId;
    
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Indices{
    	
        @JsonProperty("schema_name")
        private String schemaName;
        
        @JsonProperty("is_custom")
        private boolean isCustom;
        
        @JsonProperty("is_process_data_insert")
        private boolean isProcessDataInsert;
    }
}

