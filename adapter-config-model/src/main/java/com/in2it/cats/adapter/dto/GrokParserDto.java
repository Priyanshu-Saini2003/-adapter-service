package com.in2it.cats.adapter.dto;

import java.util.List;
import java.util.Map;

import lombok.Data;

@Data
public class GrokParserDto {

    private List<SystemParserDto> systemParserDtoList;

    private Map<String, HeaderGrokDetails> stringParserDtoMap;

}
