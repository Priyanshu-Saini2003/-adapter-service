package com.in2it.cats.adapter.controller;

import java.text.ParseException;
import java.util.List;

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

import com.in2it.cats.adapter.dto.ParsingLogicTypeDTO;
import com.in2it.cats.adapter.dto.PipelineDTO;
import com.in2it.cats.adapter.dto.PipelineFilterDTO;
import com.in2it.cats.adapter.dto.PipelineOverviewDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.RestorePielineRequestDTO;
import com.in2it.cats.adapter.enums.ExceptionMessageEnum;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.service.PipelineService;
//import com.in2it.cats.adapter.service.ScdfKafkaConsumerService;
import com.in2it.cats.adapter.v2.service.PipelineserviceV2;

import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RequestMapping("/pipelines")
@RestController
@SecurityRequirement(name = "Cats Adapter-Service")
@CrossOrigin("*")
@Validated
public class PipelineController {

    @Autowired
    private PipelineService pipelineService;

    @Autowired
    PipelineserviceV2 pipelineserviceV2;

//    @Autowired
//    private ScdfKafkaConsumerService scdfKafkaConsumerService;

    /**
     * This controller method take pipeline name as argument in path variable and
     * return response true if the name is unique.
     *
     * @param pipelineName
     * @return return true if name is unique other wise return false.
     */

    @Operation(summary = "${check.unique.pipeline-name}")
    @GetMapping("/check-unique-pipeline-name/{pipelineName}")
    public ResponseEntity<ResponseDTO> checkUniquePipelineName(@PathVariable String pipelineName) {
        boolean uniquePipelineName = pipelineService.isUniquePipelineName(pipelineName);
        return ResponseEntity.ok(new ResponseDTO(true, uniquePipelineName, null));
    }

    /**
     * This controller method return all Parsing Logic Types.
     *
     * @return List of parsing logic type.
     */
    @Operation(summary = "${all.parsing.logic.type}")
    @GetMapping("/all-parsing-logic-types")
    public ResponseEntity<ResponseDTO> getAllParsingLogicType() {
        List<ParsingLogicTypeDTO> allParsingLogicTypes = pipelineService.getAllParsingLogicType();
        return ResponseEntity.ok(new ResponseDTO(true, allParsingLogicTypes, null));
    }

    /**
     * This Controller method take pipeline id, node id, bucket id and details for pagination and return all logs present in the bucket.
     *
     * @param pipeLineId
     * @param nodeId
     * @param bucketId
     * @param page
     * @param size
     * @return list of logs present in bucket.
     */
    @Operation(summary = "${all.parsing.logic.type}")
    @GetMapping("/log-preview-messages")
    public ResponseDTO getLogPreviewMessages(@RequestParam String pipeLineId, @RequestParam String nodeId, @RequestParam String bucketId, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return new ResponseDTO(true,"This api has been updated",null);
    }

    /**
     * These controller is use to stop the pipeline
     *
     * @param pipelineId
     * @return
     */
    @Operation(summary = "${stop.pipeline}")
    @PostMapping("/pause-pipeline")
    public ResponseEntity<ResponseDTO> pausePipeline(@RequestParam String pipelineId) {
        ResponseDTO responseDTO = pipelineService.stopPipeline(pipelineId);
        return ResponseEntity.status(HttpStatus.OK).body(responseDTO);

    }

    /**
     * These controller is use to get the source dropdown
     *
     * @return
     */
    @Operation(summary = "${save.source.pipeline}")
    @PostMapping("/save-pipeline")
    public ResponseEntity<ResponseDTO> savePipeline(@Valid @RequestBody PipelineDTO pipelineDTO, @RequestParam(value =  "is_clone",required = false, defaultValue = "false") Boolean isClone) {
        ResponseDTO response = pipelineService.savePipeline(pipelineDTO, isClone);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    /**
     * these controller is use to get all pipelines list
     *
     * @param pipelineFilterDTO
     * @param pageNumber
     * @param pageSize
     * @param pipelineName
     * @return
     */
    @Operation(summary = "${get.all.pipelines}")
    @PostMapping("/pipeline-list")
    public ResponseEntity<ResponseDTO> getAllPipelineList(@RequestBody(required = false) PipelineFilterDTO pipelineFilterDTO, @RequestParam(defaultValue = "0") int pageNumber, @RequestParam(defaultValue = "10") int pageSize, @RequestParam(required = false) String pipelineName) {
        ResponseDTO response = pipelineserviceV2.getPipelines(pipelineFilterDTO, pageNumber, pageSize, pipelineName);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

	
	/**
	 * This Controller method take pipeline id, node id  type to parse and  unparse wirh paginated. 
	 * @param pipeLineId
	 * @param nodeId
	 * @param type
	 * @param page
	 * @param size
	 * @return list of parse and unparse logs.
	 */
	@Operation(summary = "${all.parse.unparse.logs}")
	@GetMapping("/parsed-unparsed-logs")
	public ResponseDTO getParseAndUnparseLogs(@RequestParam String pipeLineId, @RequestParam String nodeId, @RequestParam String type,@RequestParam(required = false) String previousNodeId, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
	    return new ResponseDTO(true,"This api has been updated",null);

    }

    /**
     * these controller is used to get all pipelines list
     *
     * @param pipelineID
     * @return
     */
    @Operation(summary = "${get.pipeline.by.ID}")
    @GetMapping("/{pipelineID}")
    public ResponseEntity<ResponseDTO> getPipelineById(@PathVariable String pipelineID) {
        ResponseDTO response = pipelineserviceV2.getPipelineById(pipelineID);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
    
    /**
     * 
     * 
     * publish pipeline with all nodes 
     * 
     * @param pipelineID
     * @return
     */
    
    @Operation(summary = "${get.publish.pipeline}")
    @GetMapping("/publish")
    public ResponseEntity<ResponseDTO> publishPipeline(@RequestParam String pipelineID) {
        ResponseDTO response = pipelineService.publishPipeline(pipelineID);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
    
    /**
     * This controller method take pipeline id, node id and node type and delete the node.
     * @param pipelineId
     * @param nodeId
     * @return return success full deletion message.
     */
    @Operation(summary = "${delete.node}")
    @DeleteMapping("/delete-node")
    public ResponseDTO deleteNode(@RequestParam String pipelineId,@RequestParam String nodeId) {
    	return pipelineService.deleteNode(pipelineId, nodeId);
    }
    
    /**
     * 
     * 
     * This controller is made to fetch all data of pipelines by using index_name 
     *
     * @param page
     * @param size
     * @return
     * @throws ParseException 
     */
    
    @Operation(summary = "${get.data.pipeline}")
    @GetMapping("/data-pipeline/{index_name}")
    public ResponseEntity<ResponseDTO> getDataPipeline(@PathVariable("index_name")String indexName,
    		@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size
    		) throws ParseException {
    	return ResponseEntity.status(HttpStatus.OK).body(pipelineserviceV2.getDataPipeline(indexName, page, size));
    }


    /**
     * start pipeline when pipeline will pause or start our pipeline
     * @param pipelineID
     * @return
     */
    @Operation(summary = "${start.pipeline}")
    @PostMapping("/start-pipeline")
    public ResponseEntity<ResponseDTO> startPipeline(@RequestParam String pipelineID) {
        ResponseDTO response = pipelineService.deployPipeline(pipelineID);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
    
    @Operation(summary = "${pipelin.info}")
    @GetMapping("pipeline-info/{pipeline_id}")
    public ResponseEntity<ResponseDTO> getPipelineInfo(@PathVariable(value = "pipeline_id" ) String pipelineId) {
    	return ResponseEntity.status(HttpStatus.OK).body(pipelineserviceV2.getPipelineInfo(pipelineId));
    }

	/**
	 * This Controller made to fetch all the standards drop-down
	 *
	 * @return ResponseDTO
	 */
	@Operation(summary = "${standards.dropdown}")
	@GetMapping("/standards-dropdown")
	public ResponseEntity<ResponseDTO> getStandards() {
		ResponseDTO response = pipelineService.getStandards();
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}
	
	/**
	 * This Controller made to fetch all the Stages drop-down
	 *
	 * @return ResponseDTO
	 */
	@Operation(summary = "${stages.dropdown}")
	@GetMapping("/stages-dropdown")
	public ResponseEntity<ResponseDTO> getStages() {
		ResponseDTO response = pipelineService.getStages();
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

    /**
     * these controller is mainly for version dropdown
     * @return
     */
    @Operation(summary = "${version.dropdown}")
    @GetMapping("/version-dropdown")
    public ResponseEntity<ResponseDTO> getVesrionDropdown(@RequestParam String groupId) {
        ResponseDTO response = pipelineService.getVersionDropDown(groupId);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Operation(summary = "${get.all.pipelines}")
    @GetMapping("/current-pipeline-list")
    public ResponseEntity<ResponseDTO> getAllPipelineList(@RequestParam(defaultValue = "0") int pageNumber, @RequestParam(defaultValue = "10") int pageSize, @RequestParam(required = false) String pipelineName) {
        ResponseDTO response = pipelineserviceV2.getCurrentPipelineList(pageNumber,pageSize,pipelineName);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    /**
     * 
     * @param pipelineId
     * @return
     */
    @Operation(summary = "${data.source.config.overview}")
    @GetMapping("/data-sourse-overview")
    public ResponseEntity<ResponseDTO> getDataSourceConfigOverview(@RequestParam String pipelineId){
    	return ResponseEntity.status(HttpStatus.OK).body(pipelineService.getDataSourceConfigOverview(pipelineId));
    	
    }
    
    /**
     *In this method we pass node Id and pipeline Id
     * @param overviewDTO
     * @return
     */
    @Operation(summary = "${data.parsing.overview}")
    @PostMapping("/parsing-overview")
    public ResponseEntity<ResponseDTO> getDataParsingOverview(@Valid @RequestBody PipelineOverviewDTO overviewDTO){
    	return ResponseEntity.status(HttpStatus.OK).body(pipelineService.getDataParsingOverview(overviewDTO));
    	
    }
    
    /**
     * In this method we pass node Id and pipeline Id
     * @param overviewDTO
     * @return
     */
    @Operation(summary = "${data.classification.overview}")
    @PostMapping("/classification-overview")
    public ResponseEntity<ResponseDTO> getDataClassificationOverview(@Valid @RequestBody PipelineOverviewDTO overviewDTO){
    	return ResponseEntity.status(HttpStatus.OK).body(pipelineserviceV2.getDataClassificationOverview(overviewDTO));
    	
    }
    
    /**
     * 
     * @param pipelineId
     * @return
     */
    @Operation(summary = "${data.Warehouse.overview}")
    @GetMapping("/warehouse-overview")
    public ResponseEntity<ResponseDTO> getWarehouseOverview(@RequestParam String pipelineId){
    	return ResponseEntity.status(HttpStatus.OK).body(pipelineService.getWarehouseOverview(pipelineId));
    	
    }

    /**
     * This controller made to delete node of pipeline.
     * @param pipelineId
     * @param nodeId
     * @return
     */
    @Hidden
    @Operation(summary = "${delete.pipeline.node}")
    @DeleteMapping("/delete-pipeline-node")
    public ResponseEntity<ResponseDTO> deletePipelineNode(@RequestParam(name = "pipeline_id") String pipelineId, @RequestParam(name = "node_id") String nodeId){
    	return ResponseEntity.status(HttpStatus.OK).body(pipelineService.deletePipelineNode(pipelineId, nodeId));
    	
    }

    /**
     * Restores the configuration (set as a current) of target pipeline from a specified source pipeline.
     * @return
     */
    @Operation(summary = "${restore.pipeline}")
    @PostMapping("/restore-pipeline")
    public ResponseEntity<ResponseDTO> restorePipeline(@Valid @RequestBody RestorePielineRequestDTO requestDTO){
    	if(requestDTO.getSourcePipelineId().equals(requestDTO.getTargetPipelineId())) throw new CatsCustomException(new IllegalArgumentException(ExceptionMessageEnum.SOURCE_TARGET_PIPELINEID_SAME.getValue()), HttpStatus.NOT_ACCEPTABLE.toString(), "restore.verification"); 
        return ResponseEntity.status(HttpStatus.OK).body(pipelineserviceV2.restorePipeline(requestDTO.getSourcePipelineId(), requestDTO.getTargetPipelineId()));

    }
    
    
    /**
     * These controller is use to stop the custom pipeline
     *
     * @param pipelineId
     * @return
     */
    @Operation(summary = "${stop.custom.pipeline}")
    @PostMapping("/pause-custom-pipeline")
    public ResponseEntity<ResponseDTO> pauseCustomPipeline(@RequestParam String pipelineId) {
        ResponseDTO responseDTO = pipelineService.stopCustomPipeline(pipelineId);
        return ResponseEntity.status(HttpStatus.OK).body(responseDTO);

    }
    
    @Operation(summary = "${pipeline.with.connection-id}")
    @GetMapping("/pipelines-by-connectionid")
	public ResponseEntity<ResponseDTO> getPipelineWithConnectionId(@RequestParam("connection_id") String connectionId,@RequestParam(defaultValue = "0") int page,@RequestParam(defaultValue = "10") int size) {
    	ResponseDTO pipelineWithConnectionId = pipelineserviceV2.getPipelineWithConnectionId(connectionId, page, size);
    	return ResponseEntity.status(HttpStatus.OK).body(pipelineWithConnectionId);
	}

    @Operation(summary = "${pipeline.with.connection-id}")
    @GetMapping("/pipelines-by-connectionid-list")
    public ResponseEntity<ResponseDTO> getPipelineWithConnectionIdList(@RequestParam("connection_id") String connectionId) {
        ResponseDTO pipelineWithConnectionId = pipelineserviceV2.getPipelineWithConnectionIdList(connectionId);
        return ResponseEntity.status(HttpStatus.OK).body(pipelineWithConnectionId);
    }
    
    @Operation(summary = "${mark.unaffected}")
    @GetMapping("/mark-pipeline-unaffected")
    public ResponseEntity<ResponseDTO> markIsAffectedFalse(@RequestParam("pipeline_id") String pipelineId) {
        ResponseDTO response = pipelineService.markIsAffectedFalse(pipelineId);
        return ResponseEntity.ok(response);
    }
    
    /**
     * This controller method takes connection id in parameter and check
     * whether for the given connection id live pipeline exist or not.
     * @param connectionId
     * @return true if exist otherwise false
     */
    @Operation(summary = "${exist.live.pipeline}")
    @GetMapping("/exist-live-pipeline/{connection_id}")
    public ResponseEntity<ResponseDTO> isLivePipelineExistWithConnectionId(@PathVariable("connection_id") String connectionId) {
    	return ResponseEntity.ok(pipelineserviceV2.isLivePipelineExistWithConnectionId(connectionId));
    }

}
