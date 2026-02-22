package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class AlarmIncidentMappingDTO {

    @JsonProperty("incident_id")
    private String incidentId;

    @JsonProperty("alarm_id")
    private String alarmId;
}
