package com.in2it.cats.adapter.service;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import com.in2it.cats.adapter.dto.GrokDTO;
import com.in2it.cats.adapter.dto.IndexDataRequestDTO;
import com.in2it.cats.adapter.dto.IndexHeaderDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.master.entity.DataNormalisationDatatypeMaster;

import jakarta.servlet.http.HttpServletResponse;

public interface DataSourceService {
    ResponseDTO getDestinationOperators(String operatorName, int page, int size);

    ResponseDTO getIndexDataWithTimestamp(IndexDataRequestDTO requestDTO);

    ResponseDTO getSourceDropDown(String searchConnectionName);

    ResponseDTO getAllSourceOperator(int pagenumber, int pageSize, String sourceName, String sourceCategoryId);

    ResponseDTO getAllSourceCategory(int pagenumber, int pageSize);

    Map<String, Object> getAllProcessorOperators(int pageNumber, int pageSize, String name);


    ResponseDTO getIndices(String connectionId, int page, int size);

    ResponseDTO getGroks(String parseId);

    IndexHeaderDTO getAllIndexHeaders(String indexName) throws IOException;

    List<DataNormalisationDatatypeMaster> getAllDataNormalisationDataType();

    ResponseDTO getMessagesOfNewHeaders(String pipelineId, String nodeId, String previousNodeId, int pageNumber, int pageSize) throws IOException;

    Map<String, Object> getWarehouseData(int pageNumber, int pageSize, String searchKey);
  
    void downloadSampleFile(HttpServletResponse response);

    ResponseDTO getKeywordSuggestion(String previousNodeId, String headerName, String searchName);

    ResponseDTO save(GrokDTO grokDTO);

    boolean isLogicNameUnique(String queryName);

	ResponseDTO getLogsOfIndex(String indexName, int page, int size);

	ResponseDTO getIndexDataWithTimestampUsingConectionName(String connectionName, int page, int size);

}

