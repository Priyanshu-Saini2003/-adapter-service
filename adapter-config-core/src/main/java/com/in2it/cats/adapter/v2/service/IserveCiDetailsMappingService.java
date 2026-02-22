package com.in2it.cats.adapter.v2.service;

import com.in2it.cats.adapter.dto.ResponseDTO;

import java.util.Map;

public interface IserveCiDetailsMappingService {

    ResponseDTO getIserveCiDetailsByIndexName(String indexName);

    ResponseDTO updateCiMappingDetails(String indexName, Map<String, Map<String,String>> ciMappingDetails);
}
