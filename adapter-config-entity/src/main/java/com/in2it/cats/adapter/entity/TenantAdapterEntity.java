package com.in2it.cats.adapter.entity;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.in2it.cats.adapter.master.entity.CategoryEntity;
import com.in2it.cats.adapter.master.entity.DomainEntity;
import com.in2it.cats.adapter.master.entity.ProcessingTypeEntity;
import com.in2it.cats.adapter.master.entity.ProtocolEntity;
import com.in2it.cats.adapter.master.entity.SubDomainEntity;
import com.in2it.cats.adapter.master.entity.TagEntity;

import lombok.Data;

@Data
@Document(collection = "tenant_adapter")
public class TenantAdapterEntity {

    @Id
    private String id;
    private String tenantId;
    @Field(name = "adapter_name")
    private String adapterName;
    @DBRef(lazy = true)
    @Field(name = "domain")
    private DomainEntity domain;
    @DBRef(lazy = true)
    private List<SubDomainEntity> subDomains;
    @DBRef(lazy = true)
    private List<TagEntity> tags;
    private String type;
    @DBRef(lazy = true)
    private List<ProcessingTypeEntity> processingTypes;
    @DBRef(lazy = true)
    private List<ProtocolEntity> protocols;
    private HashMap<String,Object> protocolInfo;
    @DBRef(lazy = true)
    private CategoryEntity category;
    private boolean status;
    private String icon;
    @CreatedDate
    @Field("created_date")
    private LocalDateTime createdDate;
    @Field("oem")
    private String oem;
    @Field("is_custom")
    @JsonProperty("is_custom")
    private boolean custom;

}
