package com.in2it.cats.adapter.dto;

import java.util.List;

import com.in2it.cats.adapter.enums.LogicalEnum;

import lombok.Data;

@Data
public class ElasticSearchFilterGroupDTO {
    private List<ElasticSearchFilterGroupDTO> groups;
    private List<ElasticSearchFilterDTO> filters;
    private LogicalEnum logical;
}
