package com.in2it.cats.adapter.v2.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.v2.dto.ClassificationDataPreviewRequestDTO;
import com.in2it.cats.adapter.v2.dto.ClassificationResultDTO;
import com.in2it.cats.adapter.v2.dto.ClassificationV2DTO;
import com.in2it.cats.adapter.v2.dto.ClassifyDTO;
import com.in2it.cats.adapter.v2.service.ClassifictionService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/v2/classification")
@SecurityRequirement(name = "Cats Adapter-Service")
@CrossOrigin("*")
@RequiredArgsConstructor
public class ClassificationController {

	private final ClassifictionService classificationService;
	
	@PostMapping("schema-data-preview")
	public ResponseEntity<ResponseDTO> getSchemaDataPreview(@RequestBody @Valid ClassificationDataPreviewRequestDTO requestDto) {
		return ResponseEntity.ok(classificationService.getSchemaDataPreview(requestDto));
	}

	@Operation(summary = "${view.event.classification}")
	@GetMapping("/view-event-classification")
	public ResponseEntity<ResponseDTO> viewEventClassification(@RequestParam(name = "evenet-classification-id") String eventClassificationId,@RequestParam(name="schemaName") String schemaName) {
		ResponseDTO response = classificationService.viewEventClassification(eventClassificationId,schemaName);
		return ResponseEntity.ok(response);

	}

	@Operation(summary = "${data.classification}")
	@PostMapping("/classified-data")
	public ResponseEntity<ResponseDTO> dataClassification(@RequestBody ClassifyDTO classifyDTO) {
		ResponseDTO response = classificationService.dataClassification(classifyDTO);
		return ResponseEntity.ok(response);

	}

	@PostMapping("/classification-result")
	public ResponseEntity<ResponseDTO> getClassificationResult(@RequestBody @Valid ClassificationResultDTO resultDTO) {
		return ResponseEntity.ok(classificationService.getClassificationResult(resultDTO));
	}
	
	@PostMapping("/save-classification")
	public ResponseEntity<ResponseDTO> saveClassification(@RequestBody @Valid ClassificationV2DTO classificationV2DTO) {
		return ResponseEntity.ok(classificationService.saveClassification(classificationV2DTO));
	}

}
