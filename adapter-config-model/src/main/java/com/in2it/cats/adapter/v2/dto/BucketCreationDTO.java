package com.in2it.cats.adapter.v2.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BucketCreationDTO {

    @NotBlank(message = "Node Id must not be blank ")
    @NotNull(message = "Node Id must not be null")
    private String nodeId;

    private BucketInfo bucketInfo;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BucketInfo {
        private String parserValue;
        private List<Header> headerInfoList;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Header {
        private List<String> bucketNames;
        private String headerName;
    }
}


