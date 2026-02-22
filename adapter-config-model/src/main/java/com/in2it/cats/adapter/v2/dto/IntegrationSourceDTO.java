package com.in2it.cats.adapter.v2.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class IntegrationSourceDTO {

    private String id;

    private String name;

    private String toolName;

    private List<String> schemaName;

    private String selectedIntegration;

    private String api;

    private String updatedOn;
}
