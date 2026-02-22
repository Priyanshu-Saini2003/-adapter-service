package com.in2it.cats.adapter.entity;

import java.util.List;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@Document(collection = "workstation_search_query")
public class WorkStationSearchQueryEntity {

    @Id
    private String id;

    private String message;

    private ElasticSearchFilterGroup filters;
    @CreatedDate
    @Field("created_date")
    @JsonProperty("created_date")
    private String createdDate;
    @LastModifiedDate
    @JsonProperty("modified_date")
    @Field("modified_date")
    private String updatedDate;

    @Data
    public static class ElasticSearchFilterGroup {
        private List<ElasticSearchFilterGroup> groups;

        private List<ElasticSearchFilter> filters;

        private LogicalEnum logical;

        public enum LogicalEnum {
            AND, OR
        }
    }

    @Data
    public static class ElasticSearchFilter {
        private String field;
        private String value;
    }
}
