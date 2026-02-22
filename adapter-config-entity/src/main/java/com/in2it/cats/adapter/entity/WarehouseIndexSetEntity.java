package com.in2it.cats.adapter.entity;

import java.time.LocalDateTime;
import java.util.List;

import lombok.EqualsAndHashCode;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import com.in2it.cats.adapter.v2.entity.Node;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@EqualsAndHashCode(callSuper = false)
@Document(collection = "warehouse_index_set")
public class WarehouseIndexSetEntity extends Node {

    private String id;

    @Field("pipeline_id")
    private String pipelineId;

    private String connection_id;

    @Field("index_name")
    private List<Indices> indicesList;

    private int shards;

    private int replicas;

    private int maxSegments;

    private int refresh_interval;

    @Field(name = "warehouse_id")
    private String warehouseId;

    @Field(name = "node_id")
    private String nodeId;

    @CreatedDate
    private LocalDateTime createdAt;


}
