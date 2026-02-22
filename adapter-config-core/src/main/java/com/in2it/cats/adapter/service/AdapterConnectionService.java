package com.in2it.cats.adapter.service;

import com.in2it.cats.adapter.dto.ConnectionFilterDTO;
import com.in2it.cats.adapter.dto.ConnectionStatus;
import com.in2it.cats.adapter.dto.ResponseDTO;

public interface AdapterConnectionService {

	ResponseDTO connectionFilterItems();
	ResponseDTO filterConnection(ConnectionFilterDTO connectionFilterDTO, int pageNumber, int pageSize, String connectionName);
	public ConnectionStatus  getAllConnectionDetails();
	ResponseDTO deleteConnectionDetails(String id);
	ResponseDTO isDisableConnection(String connectionId, boolean isDisable);
	ResponseDTO getInputConnectionById(String id);
	ResponseDTO discardConnection(String connectionId);
}
