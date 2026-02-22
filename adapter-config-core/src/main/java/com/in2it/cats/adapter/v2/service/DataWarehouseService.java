package com.in2it.cats.adapter.v2.service;

import com.in2it.cats.adapter.dto.ConnectedPipelineRequestDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.WarehouseSchemaRequestDTO;

public interface DataWarehouseService {
	
	ResponseDTO getDataWarehouseMetrics();
	ResponseDTO getConnectedPipelines(ConnectedPipelineRequestDTO connectedPipelineRequestDTO , int page, int size);
	ResponseDTO getSchemasOfWarehouse(WarehouseSchemaRequestDTO requestDto, int page, int size);
	ResponseDTO getSchemaDetails(String warehouseId, String schemaName);

}
