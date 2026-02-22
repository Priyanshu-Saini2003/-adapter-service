package com.in2it.cats.adapter.service;

import java.util.List;

import com.in2it.cats.adapter.dto.ParsingLogicTypeDTO;
import com.in2it.cats.adapter.dto.PipelineDTO;
import com.in2it.cats.adapter.dto.PipelineOverviewDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;

public interface PipelineService {

    boolean isUniquePipelineName(String pipelineName);

    List<ParsingLogicTypeDTO> getAllParsingLogicType();

    ResponseDTO stopPipeline(String pipelineId);

    ResponseDTO savePipeline(PipelineDTO pipelineDTO, Boolean isClone);

    ResponseDTO publishPipeline(String pipelineId);
    
    ResponseDTO deleteNode(String pipelineId, String nodeId);

    ResponseDTO  deployPipeline(String pipelineId);

    ResponseDTO getDataSourceConfigOverview(String pipelineId);
    
    ResponseDTO getDataParsingOverview(PipelineOverviewDTO overviewDTO);

    ResponseDTO getWarehouseOverview(String pipelineId);

    ResponseDTO getStages();
    
    ResponseDTO getStandards();

    ResponseDTO getVersionDropDown(String groupId);

	ResponseDTO deletePipelineNode(String pipelineId, String nodeId);

	ResponseDTO stopCustomPipeline(String pipelineId);

	ResponseDTO markIsAffectedFalse(String pipelineId);

}
