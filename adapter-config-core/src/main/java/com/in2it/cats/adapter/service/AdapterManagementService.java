package com.in2it.cats.adapter.service;

import java.util.List;

import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.master.entity.AlarmTypeMaster;
import com.in2it.cats.adapter.master.entity.RuleSeverityMaster;

import jakarta.servlet.http.HttpServletRequest;

public interface AdapterManagementService {

	    ResponseDTO onBoardTenant(HttpServletRequest request, Integer productId);
	    public ResponseDTO getDomains(boolean isStanderd);
	    public ResponseDTO getDomains();
		public ResponseDTO getSubDomains(String domainId);
		public ResponseDTO getCategories();
		ResponseDTO getChunkTypes();
		public ResponseDTO allFilterItems();
		List<RuleSeverityMaster> getAllRuleSeverity();
		List<AlarmTypeMaster> getAllAlarmType();
		ResponseDTO getParserNodeDetails(String nodeId, String pipelineId);
}
