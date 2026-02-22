package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class SelectedDownloadRequestDTO {

    @JsonProperty("unique_ids")
    private Set<String> uniqueIds;
}
