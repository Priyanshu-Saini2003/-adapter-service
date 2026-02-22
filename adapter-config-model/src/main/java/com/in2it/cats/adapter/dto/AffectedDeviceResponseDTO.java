package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AffectedDeviceResponseDTO {

    @JsonProperty("device_name")
    private String deviceName;
    private String version;
    private String ip;
    private String host;
}
