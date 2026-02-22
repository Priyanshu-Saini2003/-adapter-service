package com.in2it.cats.adapter.v2.service;

import java.text.ParseException;

import com.in2it.cats.adapter.dto.PipelineDTO;
import com.in2it.cats.adapter.dto.PipelineFilterDTO;
import com.in2it.cats.adapter.dto.PipelineOverviewDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;

public interface PipelineserviceV2 {

	ResponseDTO savePipeline(PipelineDTO pipelineDTO,Boolean isClone);
    ResponseDTO getDataClassificationOverview(PipelineOverviewDTO overviewDTO);
    ResponseDTO getPipelines(PipelineFilterDTO pipelineFilterDTO, int pageNumber, int pageSize, String pipelineName);
    ResponseDTO getCurrentPipelineList(int page, int size,String pipelineName);
    ResponseDTO getPipelineWithConnectionId(String connectionId, int page, int size);
    ResponseDTO isLivePipelineExistWithConnectionId(String connectionId);
    ResponseDTO getPipelineWithConnectionIdList(String connectionId);
    ResponseDTO getPipelineById(String pipelineID);
    ResponseDTO restorePipeline(String sourcePipelineId, String targetPipelineId);
    ResponseDTO getDataPipeline(String indexName, int page, int size)throws ParseException;
    ResponseDTO getPipelineInfo(String pipelineId);

}
