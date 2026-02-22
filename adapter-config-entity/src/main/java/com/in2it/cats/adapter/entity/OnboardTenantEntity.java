package com.in2it.cats.adapter.entity;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import lombok.Data;

@Data
@Document(collection = "ONBOARD_TENANT")
public class OnboardTenantEntity {

    @Id
    private String id;
    @Field("acl_tenant_id")
    private Long aclTenantId;
    @Field(name = "product_name")
    private String productName;
    @Field("product_id")
    private Integer productId;
    @Field("current_time")
    private LocalDateTime currentTimeStamp;

}
