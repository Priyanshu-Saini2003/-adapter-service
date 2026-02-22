package com.in2it.cats.adapter.service;

import java.util.List;

import com.in2it.cats.adapter.dto.ProtocolDTO;

public interface ProtocolService {

	List<ProtocolDTO> getProtocolsByProcessingTypeId(List<String> processingTypeIds);
	
	Object getSavedProtocolConfiguration(String adapterId, String protocolId);
}
