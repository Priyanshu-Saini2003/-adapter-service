package com.in2it.cats.adapter.v2.service;

import com.in2it.cats.adapter.dto.CustomIndexDataRequestDTO;
import com.in2it.cats.adapter.dto.DataScriptDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.v2.dto.ValidateScriptRequestDTO;

public interface DataScriptService {

	ResponseDTO getSourceDataWithTimestamp(CustomIndexDataRequestDTO requestDTO);
	ResponseDTO getAllScriptLanguages();
	ResponseDTO getScriptedData( String nodeId , int page, int size);
	ResponseDTO validateScript(ValidateScriptRequestDTO validateScriptRequestDTO);
	ResponseDTO testAndRunScript(ValidateScriptRequestDTO validateScriptRequestDTO);
	ResponseDTO saveScriptDetails(DataScriptDTO dataScriptDTO);
}
