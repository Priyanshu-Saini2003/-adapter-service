package com.in2it.cats.adapter.v2.service;

import org.springframework.stereotype.Component;

import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.v2.dto.IntegrationRequestDTO;

@Component
public interface ThirdPartyIntegrationService {

	ResponseDTO getAllIntegrationDomain();
	ResponseDTO getAllIntegrationTool(String integrationDoaminName);
	ResponseDTO getAllIntegrationBytoolName(String integrationToolName);
	ResponseDTO getAllIntegrationBytoolNameApi(String integrationName);
    ResponseDTO saveIntegration(IntegrationRequestDTO integrationRequest);
    ResponseDTO isIntegrationNameUnique(String integrationName);
	ResponseDTO getIntegrationList(int page, int size, String searchValue);
	ResponseDTO deleteIntegration(String id);
	ResponseDTO getIntegrationById(String id);
	ResponseDTO getAllIserveSeverity();
    ResponseDTO getSolutionAreaByToolName(String toolName);
    ResponseDTO getSubSolutionAreaBySolutionAreaName(String solutionAreaName);
    ResponseDTO getServiceBySubSolutionAreaAndSolutionAreaName(String solutionAreaName, String subSolutionAreaName);
}
