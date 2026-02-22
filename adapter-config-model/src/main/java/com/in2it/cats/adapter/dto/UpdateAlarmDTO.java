package com.in2it.cats.adapter.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateAlarmDTO {
	
	@JsonProperty("alarm_id")
	private List<String> alarmId;
	@JsonProperty("resolved_by")
	private String resolvedBy;
	@NotBlank(message = "Status must not be blank ")
	@NotNull(message = "Status must not be null")
	private String status;
}
