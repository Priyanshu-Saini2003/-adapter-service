package com.in2it.cats.adapter.master.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@Document(collection = "MASTER_DATA_SOLUTION_AREA")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SolutionAreaEntity {
    @Id
    private String id;

    @Field("tool_name")
    private String toolName;

    @Field("solution_area")
    private String solutionAreaName;

}
