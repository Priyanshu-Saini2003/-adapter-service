package com.in2it.cats.adapter.dto;

import java.util.List;

import com.in2it.cats.adapter.enums.ParserEnum;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BucketCreationDTO {
    @NotBlank(message = "Node Id must not be blank ")
    @NotNull(message = "Node Id must not be null")
    private String nodeId;
    private SystemParser systemParserInfo;
    private List<SearchParser> searchParser;
    private ParserEnum parserEnum;


    @Data
    public static class SystemParser{
        private List<String> bucketNames;
        private String headerName;
        private String parserValue;
    }

    @Data
    public static class SearchParser{
        private String parserValue;
        private String bucketName;
    }
}
