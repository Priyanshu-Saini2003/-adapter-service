package com.in2it.cats.adapter.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LogDataDTO {
    private String message;
    private String logId;
    private String connectionName;
    private String failureReason;
    private String timestamp;
}