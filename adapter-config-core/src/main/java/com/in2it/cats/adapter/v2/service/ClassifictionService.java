package com.in2it.cats.adapter.v2.service;

import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.v2.dto.ClassificationDataPreviewRequestDTO;
import com.in2it.cats.adapter.v2.dto.ClassificationResultDTO;
import com.in2it.cats.adapter.v2.dto.ClassificationV2DTO;
import com.in2it.cats.adapter.v2.dto.ClassifyDTO;

public interface ClassifictionService {

	ResponseDTO getSchemaDataPreview(ClassificationDataPreviewRequestDTO classificationDataPreviewRequestDTO);

	ResponseDTO viewEventClassification(String eventClassificationId, String schemaName);

	ResponseDTO dataClassification(ClassifyDTO classifyDTO);

	ResponseDTO getClassificationResult(ClassificationResultDTO resultDTO);
	
	ResponseDTO saveClassification(ClassificationV2DTO classificationV2DTO);
}
