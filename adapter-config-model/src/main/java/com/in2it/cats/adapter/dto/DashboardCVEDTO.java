package com.in2it.cats.adapter.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class DashboardCVEDTO {
    private String vendor;
    private String model;
    private String version;
    private String ip;
    private String host;
    private String status;
    private String errorMessage;
}
