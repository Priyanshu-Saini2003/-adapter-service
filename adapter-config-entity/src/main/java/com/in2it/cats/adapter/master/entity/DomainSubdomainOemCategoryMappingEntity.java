package com.in2it.cats.adapter.master.entity;

import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@Document(collection = "MASTER_DOMAIN_SUBDOMAIN_OEM_CATEGORY_MAPPING")
public class DomainSubdomainOemCategoryMappingEntity {

    private String id;

    @Field(name = "domain")
    @JsonProperty("domain")
    private String domain;

    @Field(name = "sub_domain")
    @JsonProperty("sub_domain")
    private String subDomain;

    @Field(name = "oem")
    @JsonProperty("oem")
    private String oem;

    @Field(name = "log_category")
    @JsonProperty("log_category")
    private String logCategory;
}
