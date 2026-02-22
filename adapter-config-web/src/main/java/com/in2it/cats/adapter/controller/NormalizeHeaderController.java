package com.in2it.cats.adapter.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.in2it.cats.adapter.dto.DataWarehousePreviewDTO;
import com.in2it.cats.adapter.dto.NormalizeHeaderDTO;
import com.in2it.cats.adapter.dto.PipelineOverviewDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.service.NormalizeHeaderService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RequestMapping("/normalization")
@SecurityRequirement(name = "Cats Adapter-Service")
@CrossOrigin("*")
@RestController
@Validated
@RequiredArgsConstructor
public class NormalizeHeaderController {

    private final NormalizeHeaderService normalizeHeaderService;
	
	
    /**
     * These controller is use to save normalize-header
     *
     * @Requestbody dto,
     * @return
     */
    @Operation(summary = "${normalize.header.save}")
    @PostMapping("/save-normalization")
    public ResponseEntity<ResponseDTO> saveNormalizeHeader(@Valid @RequestBody NormalizeHeaderDTO normalizeHeader) {
        return ResponseEntity.status(HttpStatus.OK).body(new ResponseDTO(true,"This api has been updated",null));
    }
 
    
    /**
     * These controller is use to get data type value
     *
     * @Requestbody dto,
     * @return
     */
    @Operation(summary = "${normalize.data-type}")
    @GetMapping("/normalization-data-type-dropdown")
    public ResponseEntity<ResponseDTO> getNormalizeDataTypeDropdown(@RequestParam String type) {
        return ResponseEntity.status(HttpStatus.OK).body(normalizeHeaderService.getNormalizeDataTypeDropdown(type));
    }
 
    /**
     * These controller is use to get local-location
     *
     * @Requestbody dto,
     * @return
     */
    @Operation(summary = "${normalize.local.location}")
    @GetMapping("/normalization-local-location-dropdown")
    public ResponseEntity<ResponseDTO> getNormalizeLocalLocation() {
        return ResponseEntity.status(HttpStatus.OK).body(normalizeHeaderService.getNormalizeLocalLocationDropdown());
    }
    
    /**
     * This controller made to get details of the normalized data.
     *
     * @Requestbody dto,
     * @return
     */
    @Operation(summary = "${normalized.data}")
    @PostMapping("/get-normalized-data")
    public ResponseEntity<ResponseDTO> getNormalizedData(@Valid @RequestBody PipelineOverviewDTO pipelineOverviewDTO) {
    	return ResponseEntity.status(HttpStatus.OK).body(normalizeHeaderService.getNormalizedData(pipelineOverviewDTO));
    }
    

	/**
	 * This controller made to get all the warehouse data from elastic search.
	 *
	 * @Requestbody dto,
	 * @return
	 */
    @Operation(summary = "${warehouse.data.preview}")
    @PostMapping("/warehouse-data-preview")
    public ResponseEntity<ResponseDTO> getDataWarehousePreview(@Valid @RequestBody DataWarehousePreviewDTO dataWarehousePreviewDTO) {
    	return ResponseEntity.status(HttpStatus.OK).body(normalizeHeaderService.getDataWarehousePreview(dataWarehousePreviewDTO));
    }
 
    
}
