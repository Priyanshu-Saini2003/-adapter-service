package com.in2it.cats.adapter.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ElasticSearchResponseDTO {
    public List<OuterCondition> outerConditions;
    @Data
    public  static class OuterCondition
    {
        private List<InnerCondition> innerCondition;
        private String outerLogicalOperator;
        @Data
        public  static class InnerCondition {
            private String conditionName;
            private String conditionType;
            String conditionValues;
            private String innerLogicalOperator;
        }
        }
    }
