package com.in2it.cats.adapter.controller;


import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.in2it.cats.adapter.dto.AvailableSchemasDTO;
import com.in2it.cats.adapter.dto.CustomSchemaDTO;
import com.in2it.cats.adapter.dto.DataMapperDTO;
import com.in2it.cats.adapter.dto.DataPreviewDTO;
import com.in2it.cats.adapter.dto.ListOfSchemaDTO;
import com.in2it.cats.adapter.dto.MergeMapperTransformationDTO;
import com.in2it.cats.adapter.dto.PreviewDataRequestDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.SchemaListRequestDTO;
import com.in2it.cats.adapter.dto.SelectHeadersDTO;
import com.in2it.cats.adapter.dto.SelectedMapperInfoRequestDTO;
import com.in2it.cats.adapter.dto.SplitMapperTransformationDTO;
import com.in2it.cats.adapter.dto.WareHouseIndexRequestDTO;
import com.in2it.cats.adapter.dto.WarehousePreviewData;
import com.in2it.cats.adapter.service.DataMapperService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/data-mapper")
@SecurityRequirement(name = "Cats Adapter-Service")
@CrossOrigin("*")
@Validated
@RequiredArgsConstructor
public class DataMapperController {

    @Autowired
	private final DataMapperService dataMapperService;
    
    
    @Operation(summary = "${schema.list}")
    @PostMapping("/schema-list")
    public ResponseEntity<ResponseDTO> getMasterSchemaList(@RequestBody @Valid SchemaListRequestDTO sourceHeaders) {
    	ResponseDTO masterSchemaList = dataMapperService.getMasterSchemaList(sourceHeaders.getSourceHeaders());
    	return ResponseEntity.ok(masterSchemaList);
    }

    @Operation(summary = "${save.custom.schema}")
    @PostMapping("/save-custom-schema")
    public ResponseEntity<ResponseDTO> saveCustomSchema(@Valid  @RequestBody CustomSchemaDTO customSchemaDTO){
        ResponseDTO responseDTO=dataMapperService.saveCustomSchema(customSchemaDTO);
        return ResponseEntity.ok(responseDTO);
    }
    
    @Operation(summary = "${schema.details}")
    @GetMapping("/schema-details")
    public ResponseEntity<ResponseDTO> getSchemaDetails(@RequestParam("schema_name") String schemaName, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
    	ResponseDTO schemaDetails = dataMapperService.getSchemaDetails(schemaName, page, size);
    	return ResponseEntity.ok(schemaDetails);
    }

	@Operation(summary = "${unpaginated.schema.details}")
	@GetMapping("/schema-header-details")
	public ResponseEntity<ResponseDTO> getSchemaHeaderDetails(@RequestParam("schema_name") String schemaName) {
		ResponseDTO schemaDetails = dataMapperService.getSchemaHeaderDetails(schemaName);
		return ResponseEntity.ok(schemaDetails);
	}

    @Operation(summary = "${mapper.list}")
    @PostMapping("/get-mapper-list")
    public ResponseEntity<ResponseDTO> getMapperList(@RequestBody List<String> schemaName){
        ResponseDTO responseDTO=dataMapperService.getMapperList(schemaName);
        return ResponseEntity.ok(responseDTO);
    }
    /**
     * This Controller is made to get default headers for custom schema.
     *
     * @return ResponseEntity
     */
	@Operation(summary = "${data.mapper.default.headers}")
	@GetMapping("default-headers")
	public ResponseEntity getDefaultHeaders(@RequestParam(defaultValue = "0") int page,@RequestParam(defaultValue = "10") int size ) {
		return ResponseEntity.ok(dataMapperService.getDefaultHeaders(page, size));
	}
	/**
	 * This Controller is made to check the schema_name exists or not on elastic.
	 *@param schemaName
	 *
	 * @return ResponseEntity
	 */
	@Operation(summary = "${is.schema.name.exists}")
	@GetMapping("is-schema-name-exists/{schema_name}")
	public ResponseEntity isSchemaNameExists(@PathVariable("schema_name") String schemaName) {
		
		return ResponseEntity.ok(dataMapperService.isSchemaNameExists(schemaName));
	}
	
    @Operation(summary = "${unique.alias.name}")
    @GetMapping("/check-unique-schema-name")
    public ResponseEntity<ResponseDTO> isUniqueSchemaName(@RequestParam("schema_name") String schemaName) {
    	ResponseDTO response = dataMapperService.isUniqueAliasName(schemaName);
    	return ResponseEntity.ok(response);
    }

    @Operation(summary = "${split.operation}")
    @PostMapping("/split-operation")
    public ResponseEntity<?> splitOperation(@RequestBody SplitMapperTransformationDTO mapperTransformationDTO) {
        return ResponseEntity.ok( dataMapperService.splitOperation(mapperTransformationDTO));
    }


    @Operation(summary = "${merge.operation}")
    @PostMapping("/merge-operation")
    public ResponseEntity<?> mergeOperation(@RequestBody MergeMapperTransformationDTO mapperTransformationDTO) {
        return ResponseEntity.ok( dataMapperService.mergeOperation(mapperTransformationDTO));
    }

	@Operation(summary = "${source.header}")
	@GetMapping("/source-header")
	public ResponseEntity<ResponseDTO> getSourceHeader(@RequestParam String pipelineId,@RequestParam String nodeId){
		ResponseDTO responseDTO=dataMapperService.getSourceHeader(pipelineId,nodeId);
		return ResponseEntity.ok(responseDTO);
	}

	@Operation(summary = "${save.dataMapper}")
	@PostMapping("/save/data-mapper")
	public ResponseEntity<ResponseDTO> saveDataMapper(@RequestBody DataMapperDTO dataMapperDTO){
		ResponseDTO responseDTO=dataMapperService.saveDataMapper(dataMapperDTO);
		return ResponseEntity.ok(responseDTO);
	}
	/**
	 * This controller is made to show selected Mapper Informations.
	 *@param selectedMapperInfoRequestDTO
	 *
	 * @return ResponseEntity
	 */
	@Operation(summary = "${selected.mapper.info}")
	@PostMapping("selected-mapper-info")
	public ResponseEntity selectedMapperInfo(@RequestBody SelectedMapperInfoRequestDTO selectedMapperInfoRequestDTO) {
		
		return ResponseEntity.ok(dataMapperService.selectedMapperInfo(selectedMapperInfoRequestDTO));
	}

	@Operation(summary = "${schema.headers}",description = "Fetch schema headers")
	@ApiResponses(value={
			@ApiResponse(responseCode = "200",description = "Schema headers fetch successfully"),
	        @ApiResponse(responseCode = "400",description = "Invalid input")
	})
	@PostMapping("schema-headers")
	public ResponseEntity schemaHeaders(  @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Request to get schema headers",
	required = true,content = @Content(schema = @Schema(implementation = SelectHeadersDTO.class),examples = @ExampleObject(name="Input Example",value = "{\n" +
			"  \"page_number\": 0,\n" +
			"  \"page_size\": 10,\n" +
			"  \"schema_name\": \"security_event\",\n" +
			"  \"request_field_type\": \"Mapped Field\",\n" +
			"  \"search_key\": \"Date\",\n" +
			"  \"pipeline_id\": \"PIP_001\",\n" +
			"  \"node_id\": \"e98a9b33-78a2-4c55-b2de-1898c2576fc3\"\n" +
			"}\n"))) @RequestBody @Valid SelectHeadersDTO selectHeadersDTO) {

		return ResponseEntity.ok(dataMapperService.dataForSelectHeadersOnBasisOfSchema(selectHeadersDTO));
	}
	/**
	 * This Controller is made to show data on data preview page.
	 *@param dataPreviewDTO
	 *
	 * @return ResponseEntity
	 */
	@Operation(summary = "${data.preview.for.schema}",description = "Schema preview")
	@ApiResponses(value={
			@ApiResponse(responseCode = "200",description = "Schema preview data get successfully"),
			@ApiResponse(responseCode = "400",description = "Invalid input")
	})
	@PostMapping("data-preview-for-schema")
	public ResponseEntity dataPreviewForSchema(@io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Request to get schema preview data",
			required = true,content = @Content(schema = @Schema(implementation = DataPreviewDTO.class),examples = @ExampleObject(name="Input Example",value = "{\n" +
			"  \"page_number\": 0,\n" +
			"  \"page_size\": 10,\n" +
			"  \"schema_name\": \"security_event\",\n" +
			"  \"pipeline_id\": \"PIP_001\",\n" +
			"  \"node_id\": \"e98a9b33-78a2-4c55-b2de-1898c2576fc3\"\n" +
			"}\n")))@RequestBody @Valid DataPreviewDTO dataPreviewDTO) {

		return ResponseEntity.ok(dataMapperService.dataPreviewForSchema(dataPreviewDTO));
	}

	/**
	 * This Controller is made to show all available Schemas with their index_name For Selection.
	 *@param availableSchemasDTO
	 *
	 * @return ResponseDTO
	 */
	@Operation(summary = "${available.schemas}")
	@PostMapping("available-schemas")
	public ResponseEntity availableSchemasForSelection(@RequestBody AvailableSchemasDTO availableSchemasDTO) {
		
		return ResponseEntity.ok(dataMapperService.availableSchemasForSelection(availableSchemasDTO));
	}
	@Operation(summary = "${create.warehouse.schema}")
	@PostMapping("/create-warehouse-schema")
	public ResponseEntity<ResponseDTO> createWarehouseSchema(@RequestBody @Valid WareHouseIndexRequestDTO wareHouseIndexRequestDTO){
		return ResponseEntity.ok(dataMapperService.createWarehouseSchema(wareHouseIndexRequestDTO));
	}
	
	@Operation(summary = "${preview.message}")
	@PostMapping("/preview-data")
	public ResponseEntity<ResponseDTO> getPreviewData(@RequestBody @Valid PreviewDataRequestDTO dataRequestDTO,@RequestParam(defaultValue = "0") int page,@RequestParam(defaultValue = "10") int size) {
		return ResponseEntity.ok(dataMapperService.getPreviewData(dataRequestDTO, page, size));
	}
	
	@Operation(summary = "${index.overview}")
	@GetMapping("/index-overview")
	public ResponseEntity<ResponseDTO> getWarehouseIndexOverview(@RequestParam String pipelineId,@RequestParam(defaultValue = "0") int page,@RequestParam(defaultValue = "10") int size) {
		return ResponseEntity.ok(dataMapperService.getWarehouseIndexOverview(pipelineId, page, size));
	}

	@Operation(summary = "${preview.message.warehouse}")
	@PostMapping("/warehouse-preview-data")
	public ResponseEntity<ResponseDTO> getPreviewDataForWarehouse(@RequestBody @Valid WarehousePreviewData warehousePreviewData,@RequestParam(defaultValue = "0") int page,@RequestParam(defaultValue = "10") int size) {
		return ResponseEntity.ok(dataMapperService.getPreviewDataForWareHouse(warehousePreviewData, page, size));
	}

	@Operation(summary = "${schema.header}")
	@GetMapping("/schema-header")
	public ResponseEntity<ResponseDTO> getSchemaHeder(@RequestParam String schemaName) {
		return ResponseEntity.ok(dataMapperService.getSchemaHeder(schemaName));
	}
	@Operation(summary = "${schema.list.header}")
	@PostMapping("/schema-list-header")
	public ResponseEntity<ResponseDTO> getListSchemaHeder(@RequestBody ListOfSchemaDTO schemaNames) {
		return ResponseEntity.ok(dataMapperService.getListSchemaHeder(schemaNames));
	}
}
