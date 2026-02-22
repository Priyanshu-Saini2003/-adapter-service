package com.in2it.cats.adapter.controller;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import io.swagger.v3.oas.annotations.Hidden;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.in2it.cats.adapter.dto.CustomIndexDataRequestDTO;
import com.in2it.cats.adapter.dto.GrokDTO;
import com.in2it.cats.adapter.dto.IndexDataRequestDTO;
import com.in2it.cats.adapter.dto.IndexHeaderDTO;
import com.in2it.cats.adapter.dto.ParseDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.master.entity.DataNormalisationDatatypeMaster;
import com.in2it.cats.adapter.service.BucketDetailsService;
import com.in2it.cats.adapter.service.DataSourceService;
import com.in2it.cats.adapter.util.ElasticIndexUtil;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/source-data")
@SecurityRequirement(name = "Cats Adapter-Service")
@CrossOrigin("*")
@Validated
@RequiredArgsConstructor
public class DataSourceController {

    private final DataSourceService dataSourceService;

    private final BucketDetailsService bucketDetailsService;

    /**
     * These controller is use to get the Destination Operators with pagination and
     * also with searching.
     *
     * @param operatorName,
     * @param page,
     * @param size,
     * @return
     */
    @Operation(summary = "${master.data.destination}")
    @GetMapping("/destination_operators")
    public ResponseEntity<ResponseDTO> getDestinationOperators(@RequestParam(value = "operator_name", defaultValue = "") String operatorName, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "10") int size) {
        return ResponseEntity.status(HttpStatus.OK).body(dataSourceService.getDestinationOperators(operatorName, page, size));
    }


    /**
     * These controller is use to get the source dropdown
     *
     * @return
     */
    @Operation(summary = "${data.source.dropdown}")
    @GetMapping("/source-dropdown")
    public ResponseEntity<ResponseDTO> sourceDropdown(@RequestParam(value = "connection_name", required = false) String searchConnectionName) {
        return ResponseEntity.status(HttpStatus.OK).body(dataSourceService.getSourceDropDown(searchConnectionName));
    }

    @Operation(summary = "${data.source.operator.name.category.id}")
    @GetMapping("/source-oprator")
    public ResponseEntity<ResponseDTO> sourceOperaor(@RequestParam(defaultValue = "0") int pageNumber, @RequestParam(defaultValue = "10") int pageSize, @RequestParam(required = false) String sourceName, @RequestParam(required = false) String sourceCategoryId) {
        return ResponseEntity.status(HttpStatus.OK).body(dataSourceService.getAllSourceOperator(pageNumber, pageSize, sourceName, sourceCategoryId));
    }


    /**
     * These controller is use to get the source category
     *
     * @return
     */
    @Operation(summary = "${data.source.category}")
    @GetMapping("/source-category")
    public ResponseEntity<ResponseDTO> sourceOperaorCategory(@RequestParam(defaultValue = "0") int pageNumber, @RequestParam(defaultValue = "10") int pageSize) {
        return ResponseEntity.status(HttpStatus.OK).body(dataSourceService.getAllSourceCategory(pageNumber, pageSize));
    }


    /**
     * This method return all the processor operators .
     *
     * @return all processor operators
     */
    @Operation(summary = "${get.all.processor.operators}")
    @GetMapping("/processor-operators")
    public ResponseEntity<ResponseDTO> getAllProcessorOperators(@RequestParam(defaultValue = "0") int pageNumber, @RequestParam(defaultValue = "10") int pageSize, @RequestParam(required = false) String name) {
        Map<String, Object> allProcessorOperator = dataSourceService.getAllProcessorOperators(pageNumber, pageSize, name);
        return ResponseEntity.ok(new ResponseDTO(true, allProcessorOperator, null));
    }

    @GetMapping("/indices")
    @Operation(summary = "${get.connection.indices}")
    ResponseEntity<?> getIndices(@RequestParam String connectionId,@RequestParam(defaultValue = "0") int pageNumber, @RequestParam(defaultValue = "10") int pageSize) {
        return ResponseEntity.ok(dataSourceService.getIndices(connectionId,pageNumber,pageSize));
    }

    @GetMapping("/grok-list")
    @Operation(summary = "${get.connection.indices}")
    ResponseEntity<?> getGroks(@RequestParam String parseId) {
        return ResponseEntity.ok(dataSourceService.getGroks(parseId));
    }

    @PostMapping("/save-grok")
    @Operation(summary = "${save.grok.pattern}")
    ResponseEntity<?> saveGrok( @RequestBody @Valid GrokDTO grokDTO) {
        return ResponseEntity.ok(dataSourceService.save(grokDTO));
    }

    @PostMapping("/bucket/parse-log")
    @Operation(summary = "${bucket.parse.log}")
    ResponseEntity<?> parseLog(@RequestBody ParseDTO parseDTO) {
        return ResponseEntity.ok(bucketDetailsService.parseLog(parseDTO));
    }

    /**
     * This method return all the index headers.
     *
     * @return all index headers
     */
    @Operation(summary = "${get.all.index.headers}")
    @GetMapping("/index-headers")
    public ResponseEntity<ResponseDTO> getAllIndexHeaders(@RequestParam String indexName) throws IOException {
        IndexHeaderDTO allIndexHeaders = dataSourceService.getAllIndexHeaders(indexName);
        return ResponseEntity.ok(new ResponseDTO(true, allIndexHeaders, null));
    }

    /*
     * get bucket headers
     *
     *@return headers
     */
    @Operation(summary = "${get.bucket.headers}")
    @PostMapping("/bucket-headers")
    public ResponseEntity<?>  getBucketHeaders(@RequestParam(name = "node_id") String nodeId,@RequestParam(name = "previous_node_id") String previousNodeId,@RequestParam(name = "bucket_id") String bucketId) {
        return ResponseEntity.ok("This api has been updated");
    }


    /*
     * get bucket headers
     *
     *@return headers
     */

    @Operation(summary = "${get.bucket.headers}")
    @PostMapping("/parsed-unparsed-headers")
    public ResponseEntity<?>  getParsedUnparsedHeaders(@RequestParam(name = "node_id") String nodeId,@RequestParam(name = "previous_node_id") String previousNodeId,@RequestParam(name = "type") String parse) {
        return ResponseEntity.ok("This api has been updated");
    }

    /**
     * This method return all the data normalisation dataType.
     *
     * @return all  data normalisation dataType
     */
    @Operation(summary = "${get.all.data.normalisation.dataType}")
    @GetMapping("/data-normalisation-datatype")
    public ResponseEntity<ResponseDTO> getAllDataNormalisationDataType() {
        List<DataNormalisationDatatypeMaster> allDataTypes = dataSourceService.getAllDataNormalisationDataType();
        return ResponseEntity.ok(new ResponseDTO(true, allDataTypes, null));
    }

    @Operation(summary = "${index.data.with.timestamp}")
    @PostMapping("/index_data_with_timestamp")
    @Deprecated
    public ResponseEntity<ResponseDTO> getIndexDataWithTimestamp(@RequestBody IndexDataRequestDTO requestDTO) {
        return ResponseEntity.status(HttpStatus.OK).body(dataSourceService.getIndexDataWithTimestamp(requestDTO));
    }


    /**
     * These controller is use to get normalized headers
     * @param pipelineId
     * @param nodeId
     * @param pageNumber
     * @param pageSize
     * @return
     * @throws IOException
     */
    @Operation(summary = "${get.normalized.headers}")
    @GetMapping("/normalisation-List")
    public ResponseEntity<ResponseDTO> getMessagesOfNewHeaders(@RequestParam("pipeline_id") String pipelineId, @RequestParam("node_id") String nodeId,@RequestParam(value = "previous_node_id",required = false) String previousNodeId, @RequestParam(defaultValue = "0") int pageNumber,@RequestParam (defaultValue = "10")int pageSize) throws IOException {
        ResponseDTO response=dataSourceService.getMessagesOfNewHeaders(pipelineId,nodeId,previousNodeId,pageNumber,pageSize);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    /**
     * These controller is use to get keyword suggestion on selecting headers
     * @param previoueNodeId
     * @param headerName
     * @return
     */
    @Operation(summary = "${get.keyword.suggestion}")
    @GetMapping("/get-keyword-suggestion")
    public ResponseEntity<ResponseDTO> getKeywordSuggestion(@RequestParam("previous_node_id") String previoueNodeId,@RequestParam("header_name") String headerName,@RequestParam(value = "search",required = false) String searchName) {
        ResponseDTO response=dataSourceService.getKeywordSuggestion(previoueNodeId,headerName,searchName);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    /**
     * these controller is use to get the warehouse details
     * @return
     */
    @Operation(summary = "${get.warehouse.data}")
    @GetMapping("/warehouse-data")
    public ResponseEntity<ResponseDTO> getWarehouseData(
            @RequestParam(defaultValue = "0") int pageNumber,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String searchKey
    ) {
        Map<String,Object> warehouseData = dataSourceService.getWarehouseData(pageNumber,pageSize, searchKey);
        return ResponseEntity.ok(new ResponseDTO(true, warehouseData, null));
    }
    
    /**
     * This controller is made to get List Of Headers with data_types
     * 
     * @param previousNodeId,
     * @param pageNumber,
     * @param pageSize
     * 
     * @return
     */
    @Operation(summary = "${headers.with.data.types}")
    @GetMapping("/header-list/{previous_node_id}")
    public ResponseEntity<ResponseDTO> getListOfHeaders(@PathVariable("previous_node_id") String previousNodeId,
            @RequestParam(defaultValue = "0") int pageNumber,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        return ResponseEntity.status(HttpStatus.OK).body(new ResponseDTO(true,"This api has been updated",null));
    }


    @Operation(summary = "${data.preview.messages}")
    @GetMapping("/data-preview-list/{current_node_id}/{previous_node_id}/{bucket_id}")
    public ResponseEntity<ResponseDTO> getDataPreviewMessages(@PathVariable("current_node_id") String currentNodeId, 
    		@PathVariable("previous_node_id") String previousNodeId,
    		@PathVariable("bucket_id") String bucketId,
    		@RequestParam(defaultValue = "0") int pageNumber,
    		@RequestParam(defaultValue = "10") int pageSize
    		) {

        return ResponseEntity.status(HttpStatus.OK).body(new ResponseDTO(true,"This api has been updated",null));
    }
    
	/**
	 * This controller is made to download sample file in zip formate
	 * 
	 * @return
	 */
	@Operation(summary = "${download.sample.file}")
	@GetMapping("/download-sample-file")
	public void downloadSampleFile(HttpServletResponse response) 
	{	
		 dataSourceService.downloadSampleFile(response);
	}

	// for BE support
	@Operation(summary = "${delete.custom.index}")
	@DeleteMapping("/custom-index")
    @Hidden
    public ResponseEntity<?> deleteCustomIndex(@RequestParam String customIndexName){
		
		return ResponseEntity.status(HttpStatus.OK).body(ElasticIndexUtil.deleteCustomIndex(customIndexName));
    	
    }

	/**
	 * * This Controller is use for get IndexData With Timestamp as well paginated and
     * with searching on all the columns except the timestamp .
     * if check parser if true then return parse data and if false then return all unparsed data
     * indexName,
     * startTime,
     * endTime,
     * page,
     * size,
	 * @param requestDTO 
	 * @return
	 * @throws IOException
	 */
	 @Operation(summary = "${custom_index.data.with.timestamp}")
	    @PostMapping("/custom_index_data_with_timestamp")
	    public ResponseEntity<ResponseDTO> getCustomIndexDataWithTimestamp(@Valid @RequestBody CustomIndexDataRequestDTO requestDTO) throws IOException {
         return ResponseEntity.status(HttpStatus.OK).body(new ResponseDTO(true,"This api has been updated",null));

     }
	 
	 @Operation(summary = "${logs.index.data}")
	    @PostMapping("/log-index-data")
	    public ResponseEntity<ResponseDTO> getLogsOfIndex(@RequestParam("index_name") String indexName,
				   @RequestParam(value = "page", defaultValue = "0") int page,
				   @RequestParam(value = "size", defaultValue = "10") int size) {
	        return ResponseEntity.status(HttpStatus.OK).body(dataSourceService.getLogsOfIndex(indexName, page, size));
	    }
	 
	 @Operation(summary = "${data.based.on.connectionName}")
	 @PostMapping("/dlq-error-info")
	 public ResponseEntity<ResponseDTO> getDataBasedOnConnectionNameWithTimestamp(
			 @RequestParam("connection_name") String connectionName,
			 @RequestParam(value = "page", defaultValue = "0") int page,
			 @RequestParam(value = "size", defaultValue = "10") int size) {
	        return ResponseEntity.status(HttpStatus.OK).body(dataSourceService.getIndexDataWithTimestampUsingConectionName(connectionName, page, size));
	    }
}
