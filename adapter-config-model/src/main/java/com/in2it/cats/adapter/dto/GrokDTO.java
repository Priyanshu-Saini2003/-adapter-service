package com.in2it.cats.adapter.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GrokDTO {

    private String id;

    @NotBlank(message = "Grok Name Id must not be blank ")
    @NotNull(message = "Grok Name Id must not be null")
    private String grokName;
    @NotBlank(message = "Grok Pattern Id must not be blank ")
    @NotNull(message = "Grok Pattern Id must not be null")
    private String grokPattern;
}
