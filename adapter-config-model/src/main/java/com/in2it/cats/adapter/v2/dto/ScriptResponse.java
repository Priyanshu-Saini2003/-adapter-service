package com.in2it.cats.adapter.v2.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ScriptResponse {
    private boolean success;
    private Object output;
    private String error;
    private Long executionTimeMs;
}

