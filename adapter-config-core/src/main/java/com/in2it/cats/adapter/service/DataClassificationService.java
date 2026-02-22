package com.in2it.cats.adapter.service;

import java.util.Map;

import com.in2it.cats.adapter.dto.LogDataPreviewDTO;
import com.in2it.cats.adapter.dto.ParseUnparseRequestDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;

public interface DataClassificationService {

	ResponseDTO getAllClassificationCondition();

	Map<String, Object> getClassificationBucketData(String nodeId, String previousNodeId, int page, int size);

	ResponseDTO metricCategoryAndTypeDropDown();

	ResponseDTO  groupByDropDown();
	
	ResponseDTO getPreviewMessages(LogDataPreviewDTO previewDTO);
	
	ResponseDTO getPasedAndUnparsedLog(ParseUnparseRequestDTO requestDTO);
}
