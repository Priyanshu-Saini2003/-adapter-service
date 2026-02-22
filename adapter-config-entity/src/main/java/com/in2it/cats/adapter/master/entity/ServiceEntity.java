package com.in2it.cats.adapter.master.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@Document(collection = "MASTER_DATA_SERVICE")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ServiceEntity {
    @Id
    private String id;

    @Field("solution_area")
    private String solutionAreaName;

    @Field("sub_solution_area")
    private String subSolutionAreaName;

    @Field("service_name")
    private String serviceName;
}

