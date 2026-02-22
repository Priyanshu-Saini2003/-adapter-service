package com.in2it.cats.adapter.service;

import java.util.HashMap;
import java.util.Map;

import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.RetentionPolicyDTO;
import com.in2it.cats.adapter.dto.WarehouseIndexDTO;

public interface IndexCreationService {

	Map<String, Object> createIndex(String indexId,String connectionId,String chunkType, String friendlyName, RetentionPolicyDTO retentionPolicyDTO);

	public HashMap<String,Object> getAllDataByIndexName(String indexId, int page, int size) ;

	public Map<String, Object> warehouseCreateIndex(WarehouseIndexDTO warehouseIndexDTO);

	ResponseDTO isFriendlyNameExistsInWarehouse(String friendlyName, String connectionId);

	public ResponseDTO isFriendlyNameExistsInMappingOfIndex(String friendlyName, String connectionId);

}
