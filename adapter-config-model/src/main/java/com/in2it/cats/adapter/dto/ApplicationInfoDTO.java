package com.in2it.cats.adapter.dto;

import lombok.Data;

@Data
public class ApplicationInfoDTO {

    private String name;
    private String status;
    private String description;

    public ApplicationInfoDTO(String name, String status, String description) {
        this.name = name;
        this.status = status;
        this.description = description;
    }
}
