package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WarehousePreviewData extends PreviewDataRequestDTO {

    @NotBlank(message = "Previous Node Id must not be blank ")
    @NotNull(message = "Previous Node Id must not be null")
    @JsonProperty("previous_node_id")
    private String previousNodeId;


}


