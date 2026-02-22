package com.in2it.cats.adapter.v2.service;


import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.in2it.cats.adapter.dto.QueryPreviewRequestDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.SchemaResponseDTO;
import com.in2it.cats.adapter.v2.dto.DataSuggestionDTO;
import com.in2it.cats.adapter.v2.dto.EventClassificationDTO;

import jakarta.servlet.http.HttpServletResponse;

public interface EventClassificationService {
    ResponseDTO getGlobalLevelSchemaName();

    ResponseDTO getSignatureList();

    void downloadCsvTemplate(HttpServletResponse response);

    ResponseDTO  uploadCsvFile(MultipartFile multipartFile,String schemaName);

    ResponseDTO getSchemaDocumentInfo(SchemaResponseDTO responseDTO);

    ResponseDTO createEventClassification(EventClassificationDTO eventClassificationDTO);

    boolean isEventClassificationNameExists(String signatureName);

    ResponseDTO frameworkMappingWithSerarch(String search, String frameWorkName);

    ResponseDTO testAndPreview(QueryPreviewRequestDTO queryPreviewRequestDTO, int page, int size);

    ResponseDTO cloneEventClassification(String eventClassificationId);
    
    ResponseDTO getEventClassificationList(String schemaName, int page, int size, String searchKey);

    ResponseDTO getEventCategoryDropdown();
    
    ResponseDTO getAssociatedSubcategoryDropdown(List<String> eventCategory);
    
    ResponseDTO getLowLevelCategoryDropdown( List<String> eventCategory, List<String> associatedSubcategory);
    
    ResponseDTO getEventTypeDropdown( List<String> eventCategory,  List<String> associatedSubcategory, List<String> lowLevelCategory);
    
    ResponseDTO  eventclassificationEnableDisable(String eventClassificationId,  boolean isEnable);
    
    ResponseDTO  eventclassificationDelete(String eventClassificationId);
    
    ResponseDTO frameworkMappingDropdown();
    
    ResponseDTO getPipelineByEventId(String eventId, int page, int size);
    
    ResponseDTO getTotalDocumentCountOfIndex(String IndexName);
    
    ResponseDTO  getEventClassification(String id);
    
    ResponseDTO newHeaderSuggestionAndDataSuggestion(DataSuggestionDTO dto);
}
