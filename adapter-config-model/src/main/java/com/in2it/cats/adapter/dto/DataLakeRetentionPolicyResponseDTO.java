package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DataLakeRetentionPolicyResponseDTO {
	
	@JsonProperty("retention_days")
	private int retentionDays;
	
	@JsonProperty("retention_size")
    private double retentionSize;
	
	@JsonProperty("available_size")
    private double availableSize;
	
	@JsonProperty("is_archival_enable")
    private boolean isEnableArchival;

}
