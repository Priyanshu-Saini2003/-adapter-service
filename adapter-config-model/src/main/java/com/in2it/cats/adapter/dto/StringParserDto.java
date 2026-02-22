package com.in2it.cats.adapter.dto;

import java.util.Map;

import lombok.Data;

@Data
public class StringParserDto {

    Map<String, HeaderGrokDetails> headerGrokDetailsList;
}