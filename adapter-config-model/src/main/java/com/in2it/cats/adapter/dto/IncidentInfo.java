package com.in2it.cats.adapter.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class IncidentInfo {

    @JsonProperty("incident_id")
    private String incidentId;

    @JsonProperty("incident_title")
    private String incidentTitle;

    @JsonProperty("severity")
    private String severity;

    @JsonProperty("assigned_group")
    private String assignedGroup;

    @JsonProperty("assignee_id")
    private String assigneeId;

    @JsonProperty("assignee_name")
    private String assigneeName;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
    @JsonProperty("created_date")
    private LocalDateTime createdDate;

    @JsonProperty("status")
    private String status;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
    @JsonProperty("assigned_on")
    private LocalDateTime assignedOn;

}
