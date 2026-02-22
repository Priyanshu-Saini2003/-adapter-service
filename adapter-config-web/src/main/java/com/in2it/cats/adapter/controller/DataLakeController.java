package com.in2it.cats.adapter.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.RetentionPolicyRequestDTO;
import com.in2it.cats.adapter.service.DataLakeService;
import com.in2it.cats.adapter.service.RetentionPolicyService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/data-lake")
@SecurityRequirement(name = "Cats Adapter-Service")
@CrossOrigin("*")
@Validated
@RequiredArgsConstructor
public class DataLakeController {


	private final DataLakeService lakeService;

	private final RetentionPolicyService retentionPolicyService;
	
	@GetMapping("/display-metrics")
	@Operation(summary = "${display.metrics}")
	public ResponseEntity<?> getdisplayMetrics(){
		
		return  ResponseEntity.ok(lakeService.getdisplayMetrics());
	}
	
	
	@GetMapping("/indexes-details")
	@Operation(summary = "${indexes.details}")
	public ResponseEntity<?> getIndexesDetails(@RequestParam(value = "page", defaultValue = "0") int page,
			   @RequestParam(value = "size", defaultValue = "10") int size, @RequestParam(required = false)  String searchKeyword) throws Exception{	
		return  ResponseEntity.ok(lakeService.getIndexesDetails( page,  size, searchKeyword));
	}
	
	@GetMapping("/particuler-index-info")
	@Operation(summary = "${particuler.index.info}")
	public ResponseEntity<?>getParticulerIndexInfo(@RequestParam String friendlyName){
		
		return  ResponseEntity.ok(lakeService.getParticulerIndexInfo(friendlyName));
	}
	
	@GetMapping("/connection-protocol")
	@Operation(summary = "${connection.protocol}")
	public ResponseEntity<?>getConfigProtocol(@RequestParam String connectionId){
		
		return  ResponseEntity.ok(lakeService.getConfigProtocol(connectionId));
	}
	
	@GetMapping("/datalake-overview")
	@Operation(summary = "${datalake.overview}")
	public ResponseEntity<?>getDataLakeOverview(@RequestParam String dataLakeType){
		
		return  ResponseEntity.ok(lakeService.getDataLakeOverview(dataLakeType));
	}


	@Operation(summary = "${update.retention}")
	@PostMapping("/update-retention")
	public ResponseEntity<ResponseDTO> createAndUpdateRetentionPolicy(@RequestBody RetentionPolicyRequestDTO retentionPolicyRequestDTO) {
		retentionPolicyRequestDTO.setUpdate(true);
		retentionPolicyService.createAndUpdateRetentionPolicy(retentionPolicyRequestDTO);
		return ResponseEntity.ok(new ResponseDTO(true,"Retention Policy updated sucessfully", null));
	}

	@Operation(summary = "${retention.policy}")
	@GetMapping("/retention-policy")
	public ResponseEntity<ResponseDTO> getRetentionPolicyByDataLakeId(@RequestParam String datalakeId) {
		return ResponseEntity.ok(lakeService.getRetentionPolicyByDataLakeId(datalakeId));
	}

}
