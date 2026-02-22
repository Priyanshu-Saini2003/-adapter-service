package com.in2it.cats.adapter.dto;

import java.util.HashMap;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AdapterDTO {


    @JsonProperty("adapter_name")
    @NotBlank(message = "adapter name must not be blank ")
    @NotNull(message = "adapter name must not be null ")
    private String adapterName;

    private DomainDTO domain;

    private CategoryDTO category;

    @JsonProperty("product_name")
    @NotBlank(message = "Product name must not be blank")
    @NotNull(message = "Product name must not be null")
    private String productName;

    @JsonProperty("sub_domain")
    private List<SubDomainDTO> subDomains;

    private List<TagDTO> tags;

    private String type;

    @JsonProperty("processing_types")
    private List<ProcessingTypeDTO> processingTypes;

    private List<ProtocolDTO> protocols;

    @JsonProperty("protocols_info")
   private HashMap<String,Object> protocolsInfo;

    private String icon;

    @JsonProperty("oem")
    private String oem;

    private String id;
    private String tenantId;
    private boolean status;

    @JsonProperty("is_custom")
    private boolean isCustom;
}
