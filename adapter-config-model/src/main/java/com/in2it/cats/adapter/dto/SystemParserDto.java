package com.in2it.cats.adapter.dto;

import java.util.Map;

import lombok.Data;

@Data
public class SystemParserDto {

    String primaryGrokPattern;

    String primaryParsedHeaderName;

    Map<String, HeaderGrokDetails> headerGrokDetailsList;


}