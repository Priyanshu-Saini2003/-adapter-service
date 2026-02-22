package com.in2it.cats.adapter.v2.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoveLogicDTO {

    private String logicName;
    private List<String> buckets;
    private String nodeId;
    private String pipelineId;
}
