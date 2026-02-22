package com.in2it.cats.adapter.v2.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdapterViewDTO {

    @JsonProperty("adapter_name")
    private String adapterName;

    private String category;

    private String domain;

    @JsonProperty("sub_domain")
    private List<String> subDomain;

    private String oem;

    private List<String> tags;

    @JsonProperty("processing_types")
    private List<String> processingType;

    private List<String> protocols;

    @JsonProperty("protocols_info")
    private HashMap<String, Object> protocolsInfo;
}
