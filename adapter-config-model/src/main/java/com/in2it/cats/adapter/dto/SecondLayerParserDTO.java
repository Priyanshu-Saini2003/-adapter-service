package com.in2it.cats.adapter.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SecondLayerParserDTO {
    @NotBlank(message = "Node Id must not be blank ")
    @NotNull(message = "Node Id must not be null")
    private String nodeId;
    private String bucketName;
    private String parserValue;
    private String headerName;
    private String grokId;
    private String customLogic;
    private boolean isCustom;
}
