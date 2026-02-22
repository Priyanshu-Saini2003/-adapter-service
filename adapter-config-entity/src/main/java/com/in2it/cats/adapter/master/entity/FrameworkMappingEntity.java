package com.in2it.cats.adapter.master.entity;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Document(collection = "MASTER_DATA_FRAMEWORK_MAPPING")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FrameworkMappingEntity {
    @Id
    private String id;

    @Field("frame_work_name")
    private String frameWorkName;

    @Field("tactics")
    private List<Tactic> tactics;

    @Data
    public static class Tactic {

        @Field("tactics_name")
        private String tacticsName;

        @Field("techniques")
        private List<Technique> techniques;
    }

    @Data
    public static class Technique {

        @Field("techniques_name")
        private String techniquesName;

        @Field("sub_techniques")
        private List<SubTechnique> subTechniques;
    }

    @Data
    public static class SubTechnique {
        @Field("sub_techniques_name")
        private String subTechniquesName;
    }
}

