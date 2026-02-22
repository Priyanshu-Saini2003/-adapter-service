package com.in2it.cats.adapter.service;

import java.util.List;
import java.util.Map;

import com.in2it.cats.adapter.dto.*;

public interface AdpaterService {

    ResponseDTO saveAdapter(AdapterDTO adapterDTO);
    
    public ResponseDTO isAdapterExist(String adapterName);
	
	public ResponseDTO updateAdapterStatus(String adapterId, boolean currStatus);
	
	ResponseDTO filterAdapter(FilterDTO filterDTO,int pageNo,int pageSize,String adapterName);

	public ResponseDTO deleteAdapter(String adapterId);
	
	List<AdapterIconDTO> getAllAdapterIcons();

	ResponseDTO getAdapterOEMs();

	ResponseDTO getAdapterById(String adapterId);

	ResponseDTO updateAdapter(AdapterDTO adapterDTO);
	
	ResponseDTO getAdapterViewById(String adapterId);
	ResponseDTO getAwsRegions();
	ResponseDTO getLogStreams(String connectionId,String logGroup);
	ResponseDTO getLogGroups(String connectionId);
	ResponseDTO getViewConnectionLogsMetrics(String connectionName);
	ResponseDTO getEncryptionTypeDropDown();
	ResponseDTO getSeparatorTypeDropDown();
	
	
}
