package com.in2it.cats.adapter.controller;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.in2it.cats.adapter.dto.AdapterDTO;
import com.in2it.cats.adapter.dto.AdapterIconDTO;
import com.in2it.cats.adapter.dto.ConnectionFilterDTO;
import com.in2it.cats.adapter.dto.ConnectionStatus;
import com.in2it.cats.adapter.dto.FilterDTO;
import com.in2it.cats.adapter.dto.HeaderDTO;
import com.in2it.cats.adapter.dto.LogStreamRequestDTO;
import com.in2it.cats.adapter.dto.ProcessingTypeDTO;
import com.in2it.cats.adapter.dto.ProtocolDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.TagDTO;
import com.in2it.cats.adapter.master.entity.AlarmTypeMaster;
import com.in2it.cats.adapter.master.entity.RuleSeverityMaster;
import com.in2it.cats.adapter.service.AdapterConnectionService;
import com.in2it.cats.adapter.service.AdapterManagementService;
import com.in2it.cats.adapter.service.AdapterStreamService;
import com.in2it.cats.adapter.service.AdpaterService;
import com.in2it.cats.adapter.service.ConnectorService;
import com.in2it.cats.adapter.service.DataLakeService;
import com.in2it.cats.adapter.service.HeaderService;
import com.in2it.cats.adapter.service.ProcessingTypeService;
import com.in2it.cats.adapter.service.ProtocolService;
import com.in2it.cats.adapter.service.TagService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;


@RestController
@RequestMapping("/adapter")
@SecurityRequirement(name = "Cats Adapter-Service")
@CrossOrigin("*")
@Validated
@RequiredArgsConstructor
public class AdapterController {

    private final AdpaterService adpaterService;


    private final TagService tagService;

    private final ProtocolService protocolService;

    private final ProcessingTypeService processingTypeService;

    private final HeaderService headerService;

    private final DataLakeService dataLakeService;

    private final ConnectorService connectorService;

    private final AdapterStreamService streamService;

    private final AdapterManagementService adapterManagementService;

    private final AdapterConnectionService adapterConnectionService;

    /**
     * These controller is use to save the adaptor
     *
     * @param adapterDTO
     * @return
     */
    @PostMapping(value = "/save-adapter")
    @Operation(summary = "${save.adapter}")
    public ResponseEntity<ResponseDTO> saveAdapter(@Valid @RequestBody AdapterDTO adapterDTO) {
        ResponseDTO response = adpaterService.saveAdapter(adapterDTO);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    /**
     * These controller is use to onBoard the tenant
     *
     * @param request
     * @return
     */
    @PostMapping("/onboard-tenant")
    @Operation(summary = "${onboard.tenant}")
    @PreAuthorize("hasAuthority('read')")
    public ResponseEntity<ResponseDTO> onBoardTenant(HttpServletRequest request) {
        ResponseDTO response = adapterManagementService.onBoardTenant(request, Integer.valueOf(request.getHeader("product_id")));
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    /**
     * These controller is to get connector used in adapater
     *
     * @param protocolId
     * @return
     */
    @Operation(summary = "${data.getConnectorDetail}")
    @GetMapping("/connector_detail")
    ResponseEntity<?> getConnectorDetail(@RequestParam(name = "protocolId", required = false) List<String> protocolId) {
        return ResponseEntity.ok(connectorService.getConnector(protocolId));
    }


    /**
     * This end-point is used to check Adaptor is present with the Entered
     * adaptorName or not.
     *
     * @param adapterName
     * @return
     */
    @Operation(summary = "${is.exist.adaptor}")
    @GetMapping("/is-adapter-exist/{adapterName}")
    public ResponseEntity<ResponseDTO> isAdapterExist(@PathVariable("adapterName") String adapterName) {
        return ResponseEntity.status(HttpStatus.OK).body(adpaterService.isAdapterExist(adapterName));
    }

    /**
     * This end-point is used to fetch Domain List.
     *
     * @return
     */
    @Operation(summary = "${get.domains}")
    @GetMapping("/domains")
    public ResponseEntity<ResponseDTO> getDomains(@RequestParam("is_standerd") boolean isStanderd) {
        return ResponseEntity.status(HttpStatus.OK).body(adapterManagementService.getDomains(isStanderd));
    }
    
    @Operation(summary = "${get.domains}")
    @GetMapping("/domain")
    public ResponseEntity<ResponseDTO> getDomains() {
    	return ResponseEntity.status(HttpStatus.OK).body(adapterManagementService.getDomains());
    }

    /**
     * This end-point is used to fetch SubDomain List.
     *
     * @return
     */
    @Operation(summary = "${get.subdomains}")
    @GetMapping("/subdomains/{domainId}")
    public ResponseEntity<ResponseDTO> getSubDomains(@PathVariable("domainId") String domainId) {
        return ResponseEntity.status(HttpStatus.OK).body(adapterManagementService.getSubDomains(domainId));
    }

    /**
     * This end-point is used to fetch Category List.
     *
     * @return
     */
    @Operation(summary = "${get.categories}")
    @GetMapping("/categories")
    public ResponseEntity<ResponseDTO> getCategories() {
        return ResponseEntity.status(HttpStatus.OK).body(adapterManagementService.getCategories());
    }


    /**
     * This end-point is used to update saved Adapter Status.
     *
     * @return
     */
    @Operation(summary = "${update.adapter.status}")
    @GetMapping("/update-status/{adapterId}/{currStatus}")
    public ResponseEntity<ResponseDTO> updateAdapterStatus(@PathVariable("adapterId") String adapterId, @PathVariable("currStatus") boolean currStatus) {
        return ResponseEntity.status(HttpStatus.OK).body(adpaterService.updateAdapterStatus(adapterId, currStatus));
    }


    /**
     * This end-point is used to get all filter items.
     *
     * @return
     */
    @Operation(summary = "${get.all.filter.items}")
    @GetMapping("/all-filter-items")
    public ResponseEntity<ResponseDTO> allFilterItems() {
        return ResponseEntity.status(HttpStatus.OK).body(adapterManagementService.allFilterItems());
    }


    /**
     * This method return all the tags.
     *
     * @return List of tags
     */
    @Operation(summary = "${get.all.tags}")
    @GetMapping("/tags")
    public ResponseEntity<ResponseDTO> getAllTags() {
        List<TagDTO> allTags = tagService.getAllTags();
        return ResponseEntity.ok(new ResponseDTO(true, allTags, null));
    }

    /**
     * This method takes lost of processing type and return list of related
     * protocols.
     *
     * @param processingTypeIds List of processing type id
     * @return List of protocols
     */
    @Operation(summary = "${get.protocols}")
    @GetMapping("/protocols")
    public ResponseEntity<ResponseDTO> getProtocolsByType(@RequestParam List<String> processingTypeIds) {
        List<ProtocolDTO> protocolsByTypeId = protocolService.getProtocolsByProcessingTypeId(processingTypeIds);
        return ResponseEntity.ok(new ResponseDTO(true, protocolsByTypeId, null));
    }

    /**
     * This method returns list of processing type.
     *
     * @return List of processing type
     */
    @Operation(summary = "${get.all.processingtype}")
    @GetMapping("/processing_types")
    public ResponseEntity<ResponseDTO> getAllProcessingTypes() {
        List<ProcessingTypeDTO> allProtoTypes = processingTypeService.getAllProcessingTypes();
        return ResponseEntity.ok(new ResponseDTO(true, allProtoTypes, null));
    }

    /**
     * This method returns header list on the basis of module and table name.
     *
     * @param moduleName Module name
     * @param tableName  Table name
     * @return List of headers
     */
    @Operation(summary = "${get.headers.by.module.and.table.name}")
    @GetMapping("/headers")
    public ResponseEntity<ResponseDTO> getHeaderByModuleNameAndTableName(@RequestParam(required = true) String moduleName, @RequestParam(required = true) String tableName) {
        HeaderDTO header = headerService.getHeaderByModuleNameAndTableName(moduleName, tableName);
        return ResponseEntity.ok(new ResponseDTO(true, header, null));
    }

    /**
     * Functionality of this service is filter,searching,pagination and sorting on
     * the adapter.
     *
     * @param filterDTO
     * @return
     */

    @Operation(summary = "${data.getAllAdapter}")
    @PostMapping("/adapter-list")
    ResponseEntity<?> getAllAdaptper(@RequestBody FilterDTO filterDTO, @RequestParam(defaultValue = "0") int pageNumber, @RequestParam(defaultValue = "10") int pageSize, @RequestParam(required = false) String adpaterName) {
        return ResponseEntity.ok(adpaterService.filterAdapter(filterDTO, pageNumber, pageSize, adpaterName));
    }


    /**
     * This method returns list of saved protocol configuration.
     *
     * @param adapterId
     * @param protocolId
     * @return protocol configuration
     */
    @Operation(summary = "${get.saved.protocol.configuration}")
    @GetMapping("/properties-configuration-by-adapterid-and-protocolid")
    public ResponseEntity<ResponseDTO> getSavedProtocolConfiguration(@RequestParam String adapterId, @RequestParam(required = false) String protocolId) {
        return ResponseEntity.ok(new ResponseDTO(true, protocolService.getSavedProtocolConfiguration(adapterId, protocolId), null));
    }

    /**
     * This method return all the data lakes .
     *
     * @return List of data lakes
     */
    @Operation(summary = "${get.all.dataLakes}")
    @GetMapping("/data-lake")
    public ResponseEntity<ResponseDTO> getAllDataLake(@RequestParam(required = false) String title , @RequestParam(defaultValue = "0") int pageNumber, @RequestParam(defaultValue = "10") int pageSize) {
        Map<String, Object> allDataLakes = dataLakeService.getAllDataLakes(title,pageNumber, pageSize);
        return ResponseEntity.ok(new ResponseDTO(true, allDataLakes, null));
    }

    /**
     * This method return all the data lakes .
     *
     * @return Total used space and available space
     */
    @Operation(summary = "${get.total.available.space}")
    @GetMapping("/available-space")
    public ResponseEntity<ResponseDTO> getAvailableSpace() {
        Map<String, Object> availableSpaceData = dataLakeService.getAvailableSpace();
        return ResponseEntity.ok(new ResponseDTO(true, availableSpaceData, null));
    }

    /**
     * This method save source details.
     *
     * @return
     */

    @Operation(summary = "${data.saveSource}")
    @PostMapping(value = "/save-source", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseEntity<?> saveSourceDetails(@RequestPart(required = false) MultipartFile keystore_file, @RequestPart(required = false) MultipartFile truststore_file, @RequestPart(required = false) MultipartFile tls_cert_file,
                                        @RequestPart(required = false) MultipartFile certificate_file, @RequestParam String sourceDetails, @RequestParam String protocolName, @RequestParam(required = false) String connectionId, @RequestParam(required = false) String id) throws IOException {
        return ResponseEntity.ok(connectorService.saveSourceConnector(keystore_file, truststore_file, tls_cert_file, certificate_file, sourceDetails, protocolName, connectionId, id));
    }

    /**
     * This method used to delete adapter .
     *
     * @param adapterId
     * @return
     */
    @Operation(summary = "${delete.adapter}")
    @DeleteMapping("/delete-adapter/{adapterId}")
    public ResponseEntity<ResponseDTO> deleteAdapter(@PathVariable("adapterId") String adapterId) {
        return ResponseEntity.status(HttpStatus.OK).body(adpaterService.deleteAdapter(adapterId));
    }


    /**
     * This controller method returns all the filter items for connection.
     *
     * @return
     */
    @Operation(summary = "${get.all.connection.filter.items}")
    @GetMapping("/connection-filter-items")
    public ResponseEntity<ResponseDTO> connectionFilterItems() {
        return ResponseEntity.ok(adapterConnectionService.connectionFilterItems());
    }


    @Operation(summary = "${data.getAllConnection}")
    @PostMapping("/connection-list")
    ResponseEntity<?> getAllConnection(@RequestBody ConnectionFilterDTO connectionFilterDTO, @RequestParam(defaultValue = "0") int pageNumber, @RequestParam(defaultValue = "10") int pageSize, @RequestParam(required = false) String connectionName) {
        return ResponseEntity.ok(adapterConnectionService.filterConnection(connectionFilterDTO, pageNumber, pageSize, connectionName));
    }


    /*
     * get all connection count and status count
     *
     *@return  connection count and status count
     */

    @Operation(summary = "${get.all.status.count}")
    @GetMapping("/getAllConnectionStatus")
    public ResponseEntity<?> getAllConnectionDetails() {

        ConnectionStatus allConnectionDetails = adapterConnectionService.getAllConnectionDetails();
        return ResponseEntity.ok(new ResponseDTO(true, allConnectionDetails, null));
    }


    /*
     * delete connection
     *
     *@return  connection count and status count
     */

    @Operation(summary = "${delete.connection}")
    @DeleteMapping("/deleteConnection/{connection-id}")
    public ResponseEntity<?> deleteConnectionDetails(@PathVariable("connection-id") String connectionId) {

        return ResponseEntity.ok(adapterConnectionService.deleteConnectionDetails(connectionId));
    }


    /*
     * start streeming
     *
     *@return  connection count and status count
     */

    @Operation(summary = "${start.streeming}")
    @PostMapping("/start-stream/{id}")
    public ResponseEntity<?> startStreaming(@PathVariable String id) {

        HashMap<String, String> response = streamService.startStreaming(id);
        return ResponseEntity.ok(new ResponseDTO(true, response, null));
    }


    /**
     * These controller is use to get average latency and velocity
     * @param indexId
     * @return
     * @throws IOException
     */
    @Operation(summary = "${get.average.latency.velocity}")
    @GetMapping("/get-average-latency-and-velocity")
    public ResponseEntity<?> calculateMetrics(@RequestParam String indexId) {
        ResponseDTO metrics = dataLakeService.calculateMetrics(indexId);
        return ResponseEntity.status(HttpStatus.OK).body(metrics);
    }
    
    /**
     * This controller method is use to get all adapter icon
     * @return List of adapter icons
     */
    @Operation(summary = "${adapter.icons}")
    @GetMapping("/adapter-icons")
    public ResponseEntity<ResponseDTO> getAllAdapterIcons(){
    	List<AdapterIconDTO> allAdapterIcons = adpaterService.getAllAdapterIcons();
    	return ResponseEntity.ok(new ResponseDTO(true, allAdapterIcons, null));
    }

    /**
     * This controller method is used to get the severity of rules
     * @return List of severity
     */
    @Operation(summary = "${rule.severity}")
    @GetMapping("/rule-severity")
    public ResponseEntity<ResponseDTO> getAllRuleSeverity(){
        List<RuleSeverityMaster> allRuleSeverity = adapterManagementService.getAllRuleSeverity();
        return ResponseEntity.ok(new ResponseDTO(true, allRuleSeverity, null));
    }

    /**
     * This controller method is used to get the severity of rules
     * @return List of severity
     */
    @Operation(summary = "${alarm.type}")
    @GetMapping("/alarm-type")
    public ResponseEntity<ResponseDTO> getAllAlarmType(){
        List<AlarmTypeMaster> allAlarmType = adapterManagementService.getAllAlarmType();
        return ResponseEntity.ok(new ResponseDTO(true, allAlarmType, null));
    }
    
    /**
     * This controller is used to get all the data of adapter oem master data.
     * @return ResponseEntity
     */
    @Operation(summary = "${adapter.oem.master}")
    @GetMapping("/oem-master")
    public ResponseEntity<ResponseDTO> getAdapterOEMs(){
    	return ResponseEntity.ok(adpaterService.getAdapterOEMs());
    }
    
    /**
     * This controller is used to get all the data of adapter ChunkTypes master data.
     * @return ResponseEntity
     */
    @Operation(summary = "${adapter.chunk.type.master}")
    @GetMapping("/chunk-type")
    public ResponseEntity<ResponseDTO> getChunkTypes(){
    	return ResponseEntity.ok(adapterManagementService.getChunkTypes());
    }

    /**
     * This controller is used to get parser rule detail based on ids
     * @return ResponseEntity
     */
    @Operation(summary = "${get-parser-rule-details}")
    @GetMapping("/get-pipeline-node-info")
    public ResponseEntity<ResponseDTO> getParserRuleDetails(@RequestParam(required = false) String nodeId,@RequestParam(required = false) String pipelineId){
        return ResponseEntity.ok(adapterManagementService.getParserNodeDetails(nodeId,pipelineId));
    }


    /**
     * This controller is used to get single adapter on passing adapterId
     * @return ResponseEntity
     */
    @Operation(summary = "${get-single-adapter}")
    @GetMapping("/get-single-adapter")
    public ResponseEntity<ResponseDTO> getSingleAdapter(@RequestParam String adapterId){
        return ResponseEntity.ok(adpaterService.getAdapterById(adapterId));
    }

    /**
     * These controller is use to update the adaptor
     *
     * @param adapterDTO
     * @return
     */
    @PutMapping(value = "/update-adapter")
    @Operation(summary = "${update.adapter}")
    public ResponseEntity<ResponseDTO> updateAdapter(@Valid @RequestBody AdapterDTO adapterDTO) {
        ResponseDTO response = adpaterService.updateAdapter(adapterDTO);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
    
    /**
     * pause all pipeline and connection stream when any one can disable connectin
     * @param ConnectionId
     * @param isDisable
     * @return
     */
    @PostMapping(value = "/disable-connection")
    @Operation(summary = "${disable.connection}")
    public ResponseEntity<ResponseDTO> isDisableConnection(@RequestParam("connection-id") String connectionId , @RequestParam  boolean isDisable) {
    	ResponseDTO response = adapterConnectionService.isDisableConnection(connectionId, isDisable);
    	return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    /**
     * This controller is used to get single connection on passing id
     * @return ResponseEntity
     */
    @Operation(summary = "${get-single-connection}")
    @GetMapping("/get-single-connection")
    public ResponseEntity<ResponseDTO> getSingleConnection(@RequestParam String id){
        return ResponseEntity.ok(adapterConnectionService.getInputConnectionById(id));
    }

    /**
     * This controller is used to discard connection on passing id
     * @return ResponseEntity
     */
    @Operation(summary = "${discard.connection}")
    @DeleteMapping("/discard-connection")
    public ResponseEntity<ResponseDTO> discardConnection(@RequestParam String connectionId){
        return ResponseEntity.ok(adapterConnectionService.discardConnection(connectionId));
    }


    /**
     * This controller is used to view adapter on passing adapterId
     * @return ResponseEntity
     */
    @Operation(summary = "${get-adapter-view}")
    @GetMapping("/view-adapter")
    public ResponseEntity<ResponseDTO> getAdapterView(@RequestParam String adapterId){
        return ResponseEntity.ok(adpaterService.getAdapterViewById(adapterId));
    }
    
    @Operation(summary ="${aws.region.dropdwon}")
    @GetMapping("/get-aws-regions")
    public ResponseEntity getAWSRegions()
    {
    	return ResponseEntity.ok(adpaterService.getAwsRegions());
    }
    

    @Operation(summary ="${available.log.stream}")
    @PostMapping("/get-log-streams")
    public ResponseEntity getLogStreams(@RequestBody LogStreamRequestDTO logStreamRequest) {
        return ResponseEntity.ok(adpaterService.getLogStreams(logStreamRequest.getConnectionId(), logStreamRequest.getLogGroup()));
    }
    
    @Operation(summary = "${get.log.groups}")
    @PostMapping("/get-logGroups")
    public ResponseEntity<ResponseDTO> getLogGroups(@RequestParam String connectionId) {
    	return ResponseEntity.ok(adpaterService.getLogGroups(connectionId));
    }

    @Operation(summary = "${view.connection.logs.metrics}")
    @PostMapping("/view-connection-logs-metrics")
    public ResponseEntity<ResponseDTO> getViewConnectionLogsMetrics(@RequestParam String connectionName) {
    	return ResponseEntity.ok(adpaterService.getViewConnectionLogsMetrics(connectionName));
    }
    
    @Operation(summary ="${encryption.dropdown}")
    @GetMapping("/encryption-dropdown")
    public ResponseDTO getEncryptionDropDown()
    {
    	return adpaterService.getEncryptionTypeDropDown();
    }
    
    @Operation(summary ="${separator.dropdown}")
    @GetMapping("/separator-dropdown")
    public ResponseDTO getSeparatorDropDown()
    {
    	return adpaterService.getSeparatorTypeDropDown();
    }
}