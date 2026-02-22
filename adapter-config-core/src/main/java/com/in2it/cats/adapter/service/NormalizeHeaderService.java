package com.in2it.cats.adapter.service;

import com.in2it.cats.adapter.dto.DataWarehousePreviewDTO;
import com.in2it.cats.adapter.dto.PipelineOverviewDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;

public interface NormalizeHeaderService {

	ResponseDTO getNormalizeDataTypeDropdown(String type);
	ResponseDTO getNormalizeLocalLocationDropdown();
	ResponseDTO getNormalizedData(PipelineOverviewDTO pipelineOverviewDTO);
	ResponseDTO getDataWarehousePreview(DataWarehousePreviewDTO dataWarehousePreviewDTO);
	
}
