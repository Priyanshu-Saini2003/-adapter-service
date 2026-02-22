package com.in2it.cats.adapter.service;

import com.in2it.cats.adapter.dto.BucketCreationDTO;
import com.in2it.cats.adapter.dto.FirstLayerParsingDataRequestDTO;
import com.in2it.cats.adapter.dto.ParseDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.SecondLayerParserDTO;


public interface BucketDetailsService {
    ResponseDTO parseLog(ParseDTO parseDTO);
    ResponseDTO getHeaderInfo(String headerName,String nodeId);
    ResponseDTO createBucket(BucketCreationDTO bucketCreationDTO);
    ResponseDTO secondLayerParse(SecondLayerParserDTO parseDTO);
    ResponseDTO getFirstLayerParsingData(FirstLayerParsingDataRequestDTO firstLayerParsingDataRequestDTO);

}
