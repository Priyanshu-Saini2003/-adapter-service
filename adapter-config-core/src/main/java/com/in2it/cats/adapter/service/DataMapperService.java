package com.in2it.cats.adapter.service;

import java.util.List;

import com.in2it.cats.adapter.dto.AvailableSchemasDTO;
import com.in2it.cats.adapter.dto.CustomSchemaDTO;
import com.in2it.cats.adapter.dto.DataMapperDTO;
import com.in2it.cats.adapter.dto.DataPreviewDTO;
import com.in2it.cats.adapter.dto.ListOfSchemaDTO;
import com.in2it.cats.adapter.dto.MergeMapperTransformationDTO;
import com.in2it.cats.adapter.dto.PreviewDataRequestDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.SelectHeadersDTO;
import com.in2it.cats.adapter.dto.SelectedMapperInfoRequestDTO;
import com.in2it.cats.adapter.dto.SplitMapperTransformationDTO;
import com.in2it.cats.adapter.dto.WareHouseIndexRequestDTO;
import com.in2it.cats.adapter.dto.WarehousePreviewData;

public interface DataMapperService {

    ResponseDTO saveCustomSchema(CustomSchemaDTO customSchemaDTO);

    ResponseDTO getMapperList(List<String> schemaName);

    ResponseDTO getMasterSchemaList(List<String> sourceHeaders);

    ResponseDTO getSchemaDetails(String schemaName, int paze, int size);

    ResponseDTO splitOperation(SplitMapperTransformationDTO dto);

    ResponseDTO mergeOperation(MergeMapperTransformationDTO dto);

    ResponseDTO getDefaultHeaders(int page, int size);

    ResponseDTO isSchemaNameExists(String schemaName);

    ResponseDTO isUniqueAliasName(String aliasName);

    ResponseDTO getSourceHeader(String pipelineId, String nodeId);

    ResponseDTO saveDataMapper(DataMapperDTO dataMapperDTO);

    public ResponseDTO dataForSelectHeadersOnBasisOfSchema(SelectHeadersDTO selectHeadersDTO);

    public ResponseDTO dataPreviewForSchema(DataPreviewDTO dataPreviewDTO);

    public ResponseDTO selectedMapperInfo(SelectedMapperInfoRequestDTO selectedMapperInfoRequestDTO);

    public ResponseDTO availableSchemasForSelection(AvailableSchemasDTO availableSchemasDTO);

    ResponseDTO createWarehouseSchema(WareHouseIndexRequestDTO wareHouseIndexRequestDTO);
    
    ResponseDTO getPreviewData(PreviewDataRequestDTO dataRequestDTO, int page, int size);
    
    ResponseDTO  getWarehouseIndexOverview(String pipelineId, int page, int size);

    ResponseDTO getSchemaHeaderDetails(String schemaName);
    
    ResponseDTO getPreviewDataForWareHouse(WarehousePreviewData warehousePreviewData, int page, int size);

    ResponseDTO getSchemaHeder(String schemaName);

    ResponseDTO getListSchemaHeder(ListOfSchemaDTO schemaNames);
}
