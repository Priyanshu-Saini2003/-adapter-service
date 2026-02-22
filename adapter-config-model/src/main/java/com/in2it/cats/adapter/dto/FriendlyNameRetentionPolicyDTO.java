package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FriendlyNameRetentionPolicyDTO {

    @JsonProperty("friendlyName")
    private String friendlyName;

    @JsonProperty("retention_policy_id")
    private String retentionPolicyId;
}
