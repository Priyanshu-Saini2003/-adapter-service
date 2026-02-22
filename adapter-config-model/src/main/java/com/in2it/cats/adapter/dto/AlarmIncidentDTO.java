package com.in2it.cats.adapter.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class AlarmIncidentDTO {
	
	@JsonProperty("alarm_ids")
	private List<String> alarmIds;
	@JsonProperty("incident_ids")
	private List<String> incidentIds;

}
