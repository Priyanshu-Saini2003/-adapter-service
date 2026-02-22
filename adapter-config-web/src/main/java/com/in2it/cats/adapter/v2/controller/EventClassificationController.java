package com.in2it.cats.adapter.v2.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.in2it.cats.adapter.dto.QueryPreviewRequestDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.SchemaResponseDTO;
import com.in2it.cats.adapter.v2.dto.DataSuggestionDTO;
import com.in2it.cats.adapter.v2.dto.EventClassificationDTO;
import com.in2it.cats.adapter.v2.dto.FrameworkMappingDropdownDTO;
import com.in2it.cats.adapter.v2.service.EventClassificationService;

import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/event-classification")
@SecurityRequirement(name = "Cats Adapter-Service")
@CrossOrigin("*")
@Validated
@RequiredArgsConstructor
public class EventClassificationController {

    private final EventClassificationService eventClassificationService;


    @Operation(summary = "${all.schema.with.pipelineId}")
    @GetMapping("/all-schemas-with-pipeline-id")
    public ResponseEntity<ResponseDTO> getGlobalLevelSchemaName() {
        return ResponseEntity.ok(eventClassificationService.getGlobalLevelSchemaName());
    }
    @Hidden
    @Operation(summary = "${signature.list}")
    @GetMapping("/event-classification-list")
    public ResponseEntity<ResponseDTO> getSignatureList(@RequestParam(value = "page", defaultValue = "0") int page,
                                                          @RequestParam(value = "size", defaultValue = "10") int size,@RequestParam(required = false)String search ) {
        return ResponseEntity.ok(eventClassificationService.getSignatureList());
    }

    @Operation(summary = "${download.template}")
    @GetMapping("download-csv-template")
    public void downloadCsvTemplate(HttpServletResponse response) {
        eventClassificationService.downloadCsvTemplate(response);
    }

    @Operation(summary = "${upload.csv.template}")
    @PostMapping("/upload-csv-template")
    public ResponseEntity<ResponseDTO> uploadCsv(@RequestParam("file") MultipartFile file,@RequestParam("schema_name") String schemaName) {
        return ResponseEntity.ok(eventClassificationService.uploadCsvFile(file,schemaName));
    }

    @Operation(summary = "${schema.doc.info}")
    @PostMapping ("/schema-doc-info")
    public ResponseEntity<ResponseDTO> getSchemaDocumentInfo(@RequestBody SchemaResponseDTO responseDTO) {
        return ResponseEntity.ok(eventClassificationService.getSchemaDocumentInfo(responseDTO));
    }

    @Operation(summary = "${create.signature}")
    @PostMapping("/create-event-classification")
    public ResponseEntity<ResponseDTO> createSignature(@Valid @RequestBody EventClassificationDTO eventClassificationDTO) {
        ResponseDTO response = eventClassificationService.createEventClassification(eventClassificationDTO);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "${is.signature.exist}")
    @GetMapping("/is-event-classification-name-exists")
    public ResponseEntity<Boolean> isSignatureExists(@RequestParam("name") String signatureName) {
        boolean exists = eventClassificationService.isEventClassificationNameExists(signatureName);
        return ResponseEntity.ok(exists);
    }
    
    
    /**
     * 
     * @param search
     * @return all framework mapping list of data with search based 
     */
    @Operation(summary = "${framework.mapping}")
    @GetMapping("/framework-mapping")
    public ResponseEntity<?> frameworkMappingWithSerarch(@RequestParam(required = false) String search, @RequestParam String frameWorkName) { 	
    	return ResponseEntity.ok(eventClassificationService.frameworkMappingWithSerarch(search, frameWorkName));
    }
    
    /**
     * 
     * @return all event dropdown
     */
    @Operation(summary = "${event.category.dropdown}")
    @GetMapping("/event-category-dropdown")
     public ResponseEntity<?> getEventCategoryDropdown() {

		return ResponseEntity.ok( eventClassificationService.getEventCategoryDropdown());
    	
    }
     
    /**
     * 
     * @param eventCategory
     * @return all associated subcategory  
     */
    @Operation(summary = "${associated.subcategory.dropdown}")
    @PostMapping("/associated-subcategory-dropdown")
    ResponseEntity<?>  getAssociatedSubcategoryDropdown(@RequestBody FrameworkMappingDropdownDTO mappingDropdownDTO) {
    
    	return ResponseEntity.ok(eventClassificationService.getAssociatedSubcategoryDropdown(mappingDropdownDTO.getEventCategory()));
    	
    }
    
    /**
     * 
     * @param eventCategory
     * @param associatedSubcategory
     * @return low level Dropdown
     */
    @Operation(summary = "${low.level.category.dropdown}")
    @PostMapping("/low-level-category-dropdown")
    ResponseEntity<?>  getLowLevelCategoryDropdown(@RequestBody FrameworkMappingDropdownDTO mappingDropdownDTO) {
    
    	return ResponseEntity.ok(eventClassificationService.getLowLevelCategoryDropdown(mappingDropdownDTO.getEventCategory(), mappingDropdownDTO.getAssociatedSubcategory()));
    	
    }
    
    /**
     * 
     * @param eventCategory
     * @param associatedSubcategory
     * @param lowLevelCategory
     * @return list of event dropdown
     */
    @Operation(summary = "${event.type.dropdown}")
    @PostMapping("/event-type-dropdown")
    ResponseEntity<?>  getEventTypeDropdown(@RequestBody FrameworkMappingDropdownDTO mappingDropdownDTO) {
    	return ResponseEntity.ok(eventClassificationService.getEventTypeDropdown(mappingDropdownDTO.getEventCategory(), mappingDropdownDTO.getAssociatedSubcategory(), mappingDropdownDTO.getLowLevelCategory()));
    	
    }

    /**
     * 
     * @param eventClassificationId
     * @param isEnable (true ) and disable (false) 
     * @return msg or exception 
     */
    @Operation(summary = "${event.classification.enable.disable}")
    @GetMapping("/event-classification-enable-disable")
    ResponseEntity<?>  eventclassificationEnableDisable(@RequestParam String eventClassificationId, @RequestParam boolean isEnable) {
    	return ResponseEntity.ok(eventClassificationService.eventclassificationEnableDisable(eventClassificationId, isEnable));
    	
    }
    
    /**
     * 
     * @param eventClassificationId
     * @return msg to delete successfully or throw  exception when event classification not disable
     */
    @Operation(summary = "${event.classification.delete}")
    @DeleteMapping("/event-classification-delete")
    ResponseEntity<?>  eventclassificationDelete(@RequestParam String eventClassificationId) {
    	return ResponseEntity.ok(eventClassificationService.eventclassificationDelete(eventClassificationId));
    	
    }
    

    @Operation(summary = "${test.query.preview}")
    @PostMapping("/test-query")
    public ResponseEntity<ResponseDTO> testAndPreview(@RequestBody @Validated QueryPreviewRequestDTO queryPreviewRequestDTO, @RequestParam(defaultValue = "0") int page, @RequestParam (defaultValue = "10") int size){
    	ResponseDTO response = eventClassificationService.testAndPreview(queryPreviewRequestDTO, page, size);
    	return ResponseEntity.ok(response);
    }

    
    @Operation(summary = "${event.classification.list}")
    @GetMapping("/all-event-classification-list")
    public ResponseEntity<ResponseDTO> getEventClassificationList(@RequestParam(name = "schema_name", required = false) String schemaName,@RequestParam(name = "search_key", required = false) String searchKey, @RequestParam(defaultValue = "0") int page,@RequestParam(defaultValue = "10") int size) {
    	ResponseDTO response =  eventClassificationService.getEventClassificationList(schemaName, page, size ,searchKey);
    	return ResponseEntity.ok(response);
    }
    
    @Operation(summary = "${clone.classification}")
    @GetMapping("/clone-event-classification")
    public ResponseEntity<ResponseDTO> cloneEventClassification(@RequestParam(name = "evenet-classification-id") String eventClassificationId) {
    	ResponseDTO response = eventClassificationService.cloneEventClassification(eventClassificationId);
    	return ResponseEntity.ok(response);
    	
    }
    
    @Operation(summary = "${framework.mapping.dropdown}")
    @GetMapping("/framework-mapping-dropdown")
    public ResponseEntity<ResponseDTO> frameworkmappingDropdown() {
    	ResponseDTO response = eventClassificationService.frameworkMappingDropdown();
    	return ResponseEntity.ok(response);
    	
    }
    
    @Operation(summary = "${pipeline.by.event}")
    @GetMapping("/pipeline-by-event-id")
    public ResponseEntity<ResponseDTO> getPipelineByEventId(@RequestParam(name = "event_id") String eventId,@RequestParam(defaultValue = "0") int page,@RequestParam(defaultValue = "10") int size) {
    	ResponseDTO response = eventClassificationService.getPipelineByEventId(eventId, page, size);
    	return ResponseEntity.ok(response);
    }
    
    
    @Operation(summary = "${total.document.count}")
    @GetMapping("/total-document-count")
    public ResponseEntity<ResponseDTO> getTotalDocumentCountOfIndex(String indexName) {
    	return ResponseEntity.ok(eventClassificationService.getTotalDocumentCountOfIndex(indexName));
    }
    
    @Operation(summary = "${event.classification.data.id}")
    @GetMapping("/event-classification-data-by-id")
    public ResponseEntity<ResponseDTO> getEventClassification(@RequestParam String id) {
    	return ResponseEntity.ok(eventClassificationService.getEventClassification(id));
    }

    @PostMapping("/new-data-suggestion")
    @Operation(summary = "${new.data.suggestion}")
    public  ResponseEntity<?> newHeaderSuggestionAndDataSuggestion(@RequestBody DataSuggestionDTO dto) {
    	return ResponseEntity.ok(eventClassificationService.newHeaderSuggestionAndDataSuggestion(dto));
    }
}
