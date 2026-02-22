package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SaveQueryDTO {

    private String id;

    @NotBlank(message = "Query Name must not be blank")
    @NotNull(message = "Query Name must not be null")
    @JsonProperty("query_name")
    private String queryName;

    @NotBlank(message = "Applied query must not be blank")
    @NotNull(message = "Applied query must not be null")
    @JsonProperty("applied_query")
    private String appliedQuery;
}
