package com.in2it.cats.adapter.dto;

import java.util.List;

import com.in2it.cats.adapter.enums.LogicalEnum;

import lombok.Data;

@Data
public class WorkStationSearchQueryDTO {

    private List<WorkStationSearchQueryDTO> groups;
    private List<Filter> filters;
    private LogicalEnum logical;
    private String message;

    @Data
    public static class Filter {
        private String field;
        private String value;
    }
    
}
