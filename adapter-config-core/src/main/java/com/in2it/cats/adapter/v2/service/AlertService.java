package com.in2it.cats.adapter.v2.service;

import com.in2it.cats.adapter.dto.AlertFilterDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.v2.dto.AlertDefinitionDTO;
import com.in2it.cats.adapter.v2.dto.EventClassificationIdsDTO;



public interface AlertService {

    ResponseDTO filterComponentByKey(String key, String searchValue);

    ResponseDTO getAvailableFilterKeysWithCounts();
    
    ResponseDTO getEventClassificationQuery(EventClassificationIdsDTO eventClassificationIdsDTO);
    
    ResponseDTO getAllActionAlert();
    
    ResponseDTO getAllActionAlertTool(String alertAction);

    ResponseDTO getEventClassificationList(AlertFilterDTO alertFilterDTO);

    ResponseDTO checkUniqueAlertName(String alertName);

    ResponseDTO getAlertClearLogic(EventClassificationIdsDTO eventIds);

    ResponseDTO getAlertDefinition(int page, int size, String searchValue);

    ResponseDTO saveAlertDefinition(AlertDefinitionDTO alertDefinitionDTO);
    
    ResponseDTO timeUnitDropdown();
    
    ResponseDTO integrationDropdown(String workflowType, String tool);
    
    ResponseDTO workflowTypeDropdown(String tool);
    
    ResponseDTO integrationDropdownData(String integrationName,  String schemaName);

    ResponseDTO getAlertById(String id);

    ResponseDTO getAllRunbookListBySchemaName(String schemaName);
}
