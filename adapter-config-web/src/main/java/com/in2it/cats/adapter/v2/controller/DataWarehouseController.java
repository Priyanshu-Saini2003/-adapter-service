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

import com.in2it.cats.adapter.dto.ConnectedPipelineRequestDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.WarehouseSchemaRequestDTO;
import com.in2it.cats.adapter.v2.service.DataWarehouseService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/v2/data-warehouse")
@SecurityRequirement(name = "Cats Adapter-Service")
@CrossOrigin("*")
@RequiredArgsConstructor
public class DataWarehouseController {

	private final DataWarehouseService dataWarehouseService;
	
	@Operation(summary = "${warehouse.metrics}")
	@GetMapping("/metrics")
	public ResponseEntity<ResponseDTO> getDataWarehouseMetrics() {
		return ResponseEntity.ok(dataWarehouseService.getDataWarehouseMetrics());
	}
	
	
	@Operation(summary = "${connected.pipelines}")
	@PostMapping("/connected-pipelines")
	public ResponseEntity<ResponseDTO> getConnectedPipelines(@RequestBody ConnectedPipelineRequestDTO connectedPipelineRequestDTO, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
		return ResponseEntity.ok(dataWarehouseService.getConnectedPipelines(connectedPipelineRequestDTO, page, size));
	}
	
	@Operation(summary = "${warehouse.schemas}")
	@PostMapping("/schemas")
	public ResponseEntity<ResponseDTO> getSchemasOfWarehouse(@RequestBody WarehouseSchemaRequestDTO requestDto, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
		return ResponseEntity.ok(dataWarehouseService.getSchemasOfWarehouse(requestDto, page, size));
	}
	
	@Operation(summary = "${schema.details}")
	@GetMapping("/schema-details")
	public ResponseEntity<ResponseDTO> getSchemaDetails(@RequestParam("warehouse_id") String warehouseId, @RequestParam("schema_name") String schemaName) {
		return ResponseEntity.ok(dataWarehouseService.getSchemaDetails(warehouseId, schemaName));
	}
	
	
}
