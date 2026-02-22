package com.in2it.cats.adapter.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateAndAssignIncidentDTO {

    @JsonProperty("incident_title")
    @NotNull(message = "incident_title is required")
    @NotBlank(message = "incident_title cannot be blank")
    private String incidentTitle;

    @NotNull(message = "description is required")
    @NotBlank(message = "description cannot be blank")
    @JsonProperty("description")
   private String description;

    @NotNull(message = "severity is required")
    @NotBlank(message = "severity cannot be blank")
    @JsonProperty("severity")
   private  String severity;

    @JsonProperty("assigned_group")
   private  String assignedGroup;

    @JsonProperty("assignee_id")
   private String assigneeId;

    @JsonProperty("assignee_name")
    private String assigneeName;

    @NotNull(message = "status is required")
    @NotBlank(message = "status cannot be blank")
    @JsonProperty("status")
   private String status;

    @NotNull(message = "alarm_list is required")
    @JsonProperty("alarm_list")
    List<String> alarmList;
}
