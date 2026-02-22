package com.in2it.cats.adapter.service;

import org.springframework.stereotype.Service;

import com.in2it.cats.adapter.dto.FTPRequestDTO;
import com.in2it.cats.adapter.dto.MappingOfIndexDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;

@Service
public interface ConnectionService {
	public ResponseDTO getTopicList(String connectionId);
	public ResponseDTO getSubDomainsWithAdapter(String domainId, boolean isCustom, String searchKey);
	public ResponseDTO saveMappingOfIndexWithAssociatedTopics(MappingOfIndexDTO mappingOfIndex);
	public ResponseDTO getProtocolsByAdapterId(String adapterId);
	public ResponseDTO getExistingConnectionInfo(String connectionId);
	public ResponseDTO getExistingMappingOfIndexInfo(String connectionId);
	ResponseDTO getAllLogCategory();
    ResponseDTO getScheduleList();
    ResponseDTO getContentTypeList();
    ResponseDTO getAuthTypeList();
    ResponseDTO getApiMethodList();
    ResponseDTO getSSLProtocolList();
    ResponseDTO getAllFtpFiles(FTPRequestDTO ftpRequestDTO);
}
