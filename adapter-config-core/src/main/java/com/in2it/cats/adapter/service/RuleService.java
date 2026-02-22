package com.in2it.cats.adapter.service;

import java.util.List;

import com.in2it.cats.adapter.dto.HeaderSuggestionDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.RuleConditionDTO;
import com.in2it.cats.adapter.dto.RuleQueryDTO;

public interface RuleService {

    ResponseDTO getAllDataLakeDropdown();

    ResponseDTO pipelineIdsWithDataLak(List<String> dataLakeId);

    ResponseDTO getAllBuilderMode();

    ResponseDTO getAllRuleTypes();

    ResponseDTO getResolutionModes();

    ResponseDTO getAllMetrices(List<String> pipelineids);

    ResponseDTO isUniqueRuleName(String ruleName);

    ResponseDTO getClassificationHeaders(List<String> pipelineId);

    ResponseDTO getRuleConditions(RuleConditionDTO ruleConditionDTO);

    ResponseDTO getAlarmRules(int pageNumber, int pageSize, String ruleName);

    ResponseDTO getAlarmTemplates(int pageNumber, int pageSize, String searchValue);

    ResponseDTO getHeaderSuggestion(HeaderSuggestionDTO headerSuggestionDTO, int size);

    ResponseDTO getAlarmThresholdCondition();

    ResponseDTO getRuleTemplateData(String templateID);

    ResponseDTO getQueryPreviewData(RuleQueryDTO queryDTO);
}
