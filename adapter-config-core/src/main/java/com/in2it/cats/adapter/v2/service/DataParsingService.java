package com.in2it.cats.adapter.v2.service;


import com.in2it.cats.adapter.dto.CustomIndexDataRequestDTO;
import com.in2it.cats.adapter.dto.DataAndHeaderSuggestionDTO;
import com.in2it.cats.adapter.dto.FirstLayerParsingDataRequestDTO;
import com.in2it.cats.adapter.dto.IndexDataRequestDTO;
import com.in2it.cats.adapter.dto.ParseUnparseRequestDTO;
import com.in2it.cats.adapter.dto.ParsingDataPreviewDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.SaveQueryDTO;
import com.in2it.cats.adapter.v2.dto.BucketCreationDTO;
import com.in2it.cats.adapter.v2.dto.LogicDTO;
import com.in2it.cats.adapter.v2.dto.ParsingDTO;
import com.in2it.cats.adapter.v2.dto.RemoveLogicDTO;
import com.in2it.cats.adapter.v2.dto.SecondLayerParseDTO;

import jakarta.validation.Valid;


public interface DataParsingService {

    ResponseDTO saveOrUpdateParsingQuery(SaveQueryDTO dto);

    boolean isQueryNameUnique(String queryName);

    ResponseDTO getAllParsingQuery();

    ResponseDTO getAppliedQuerySuggestions(String queryPattern);

    boolean isGrokNameUnique(String grokName);

    ResponseDTO createBucket(BucketCreationDTO bucketCreationDTO);

    ResponseDTO saveLogic(LogicDTO logicDTO);

    ResponseDTO checkUniqueLogicName(String logicName,String nodeId,String pipelineId);

    ResponseDTO getGrokPatternSuggestions(String grokPattern);

    ResponseDTO getIndexDataWithTimestamp(IndexDataRequestDTO requestDTO);

    ResponseDTO getCustomIndexDataWithTimestamp(CustomIndexDataRequestDTO requestDTO);

    ResponseDTO getFirstLayerParsingData(FirstLayerParsingDataRequestDTO firstLayerParsingDataRequestDTO);

    ResponseDTO getHeaderInfo(String nodeId);

    ResponseDTO getPreviewMessages(ParsingDataPreviewDTO previewDTO);

    ResponseDTO secondLayerParse(@Valid SecondLayerParseDTO parseDTO);

    ResponseDTO saveParsingNode(@Valid ParsingDTO parsingDTO);

    ResponseDTO removeLogic(RemoveLogicDTO logicDTO);
    
    ResponseDTO HeaderSuggestionAndDataSuggestion(DataAndHeaderSuggestionDTO dataAndHeaderSuggestion);

    ResponseDTO getPasedAndUnparsedLog(ParseUnparseRequestDTO requestDTO);
    
    ResponseDTO getTotalParseUnparseCount(String nodeId);
    
    ResponseDTO getPreviewMessagesCount(ParsingDataPreviewDTO previewDTO);
}
