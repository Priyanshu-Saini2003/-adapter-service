package com.in2it.cats.adapter.v2.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.in2it.cats.adapter.dto.PipelineDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.v2.service.PipelineserviceV2;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/pipline")
@SecurityRequirement(name = "Cats Adapter-Service")
@CrossOrigin("*")
@Validated
@RequiredArgsConstructor
public class PiplineSeviceControllerV2 {

	private final PipelineserviceV2  piplineService;

	@PostMapping("/save-pipeline")
	public ResponseEntity<ResponseDTO> savePipeline(@Valid @RequestBody PipelineDTO pipelineDTO, @RequestParam(value =  "is_clone",required = false, defaultValue = "false") Boolean isClone) {
	    	return ResponseEntity.ok(piplineService.savePipeline(pipelineDTO,isClone));
	    }

}
