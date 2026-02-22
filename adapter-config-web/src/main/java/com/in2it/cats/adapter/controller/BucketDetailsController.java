package com.in2it.cats.adapter.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.in2it.cats.adapter.dto.BucketCreationDTO;
import com.in2it.cats.adapter.dto.FirstLayerParsingDataRequestDTO;
import com.in2it.cats.adapter.dto.ParseDTO;
import com.in2it.cats.adapter.dto.SecondLayerParserDTO;
import com.in2it.cats.adapter.service.BucketDetailsService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RequestMapping("/bucket-data")
@SecurityRequirement(name = "Cats Adapter-Service")
@CrossOrigin("*")
@RestController
@Validated
@RequiredArgsConstructor
public class BucketDetailsController {

	private final BucketDetailsService bucketDetailsService;

	@PostMapping("/parse-log")
	@Operation(summary = "${bucket.parse.log}")
	ResponseEntity<?> parseLog(@RequestBody ParseDTO parseDTO) {
		return ResponseEntity.ok(bucketDetailsService.parseLog(parseDTO));
	}

	@GetMapping("/header-info")
	@Operation(summary = "${bucket.header.info}")
	ResponseEntity<?> headerInfo(@RequestParam String headerName, @RequestParam String nodeId) {
		return ResponseEntity.ok(bucketDetailsService.getHeaderInfo(headerName, nodeId));
	}

	@PostMapping("/second-layer-parse-log")
	@Operation(summary = "${bucket.second.parse.log}")
	ResponseEntity<?> secondLayerParsing(@Valid @RequestBody SecondLayerParserDTO parseDTO) {
		return ResponseEntity.ok(bucketDetailsService.secondLayerParse(parseDTO));
	}

	@PostMapping("/create-bucket")
	@Operation(summary = "${bucket.creation}")
	ResponseEntity<?> createBucket(@Valid @RequestBody BucketCreationDTO bucketCreationDTO) {
		return ResponseEntity.ok(bucketDetailsService.createBucket(bucketCreationDTO));
	}
	/**
	 * This controller made to get for first layer parsing.
	 * @param firstLayerParsingDataRequestDTO
	 * @return ResponseEntity
	 */
	@Operation(summary = "${first.layer.parsing.data}")
	@PostMapping("/first-layer-parsing-data")
	public  ResponseEntity<?> getFirstLevelParsingData(@Valid @RequestBody FirstLayerParsingDataRequestDTO firstLayerParsingDataRequestDTO) {
		return   ResponseEntity.ok(bucketDetailsService.getFirstLayerParsingData(firstLayerParsingDataRequestDTO));	
	}


}
