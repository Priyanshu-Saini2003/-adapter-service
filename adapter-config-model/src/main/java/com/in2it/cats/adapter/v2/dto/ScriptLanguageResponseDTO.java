package com.in2it.cats.adapter.v2.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ScriptLanguageResponseDTO {

    private String language;

    private String script;
}
