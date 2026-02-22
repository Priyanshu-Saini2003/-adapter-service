package com.in2it.cats.adapter.service;

import java.util.Map;

import com.in2it.cats.adapter.dto.ResponseDTO;

public interface DataLakeService {
    Map<String,Object> getAllDataLakes(String title, int pageNumber, int pageSize);

    Map<String, Object> getAvailableSpace();

    ResponseDTO calculateMetrics(String indexId);
    
    ResponseDTO getdisplayMetrics();
    
    ResponseDTO getIndexesDetails(int pageNumber, int pageSize,  String searchKeyword);
    
    ResponseDTO getParticulerIndexInfo(String aliasName);
    
    ResponseDTO getConfigProtocol(String connectionId);
    
    ResponseDTO getDataLakeOverview(String dataLakeType);
    
    ResponseDTO getRetentionPolicyByDataLakeId(String datalakeId);
}