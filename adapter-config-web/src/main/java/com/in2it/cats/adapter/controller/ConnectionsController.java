package com.in2it.cats.adapter.controller;


import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.HashMap;
import java.util.Map;

import javax.jms.JMSException;

import com.in2it.cats.adapter.exception.CatsCustomException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.FTPRequestDTO;
import com.in2it.cats.adapter.dto.MappingOfIndexDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.SnmpConfigDTO;
import com.in2it.cats.adapter.dto.WarehouseIndexDTO;
import com.in2it.cats.adapter.service.ConnectionService;
import com.in2it.cats.adapter.service.IndexCreationService;
import com.in2it.cats.adapter.service.SnmpConnectionService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/connections")
@CrossOrigin("*")
@SecurityRequirement(name = "Cats Adapter-Service")
@Validated
@RequiredArgsConstructor
public class ConnectionsController {

    private static final Logger logger = LoggerFactory.getLogger(ConnectionsController.class);

    private final SnmpConnectionService snmpConnectionService;

    private final ConnectionService connectionService;

    private final IndexCreationService indexCreationService;
    
	
    /**
     * These controller is mainly used to test the connection of snmp
     *
     * @param snmpConfigDTO
     * @return
     * @throws Exception
     */
    @Operation(summary ="${test.connection.snmp}")
    @PostMapping("/test-connection")
    public ResponseEntity<ResponseDTO> testConnection(@RequestBody SnmpConfigDTO snmpConfigDTO) throws IOException {
            ResponseDTO response = snmpConnectionService.performSnmpOperation(snmpConfigDTO, "trap");
            return ResponseEntity.ok(new ResponseDTO(true, Constants.SNMP_CONNECTION_SUCCESSFULL, null));
    }

    /**
     * These controller is mainly used to perform operation like get/getNext after connection
     *
     * @param snmpConfigDTO
     * @param operation
     * @return
     * @throws Exception
     */
    @Operation(summary ="${perform.operations.on.snmp}")
    @PostMapping("/perform-operation")
    public ResponseEntity<ResponseDTO> performOperation(@RequestBody SnmpConfigDTO snmpConfigDTO, @RequestParam String operation) throws IOException {
            ResponseDTO response = snmpConnectionService.performSnmpOperation(snmpConfigDTO, operation);
            return ResponseEntity.ok(new ResponseDTO(true, response.getData(), null));
    }
    
    @Operation(summary = "${get.topics}")
    @GetMapping("/all-topics")
    public ResponseEntity<ResponseDTO> getTopicList(@RequestParam String connectionId) {
    	return ResponseEntity.ok(connectionService.getTopicList(connectionId));
    }

    /**
     * This api is mainly used to check https connection
     *
     * @param file
     * @return ResponseEntity
     * @throws UnsupportedEncodingException 
     */
    @PostMapping("/https")
    public ResponseEntity<ResponseDTO> testHttpsConnection(@RequestParam(name = "file")MultipartFile file, @RequestBody String httpsInfo) throws UnsupportedEncodingException  {
        ResponseDTO response = snmpConnectionService.httpsConnection(file,httpsInfo);
        return ResponseEntity.ok(response);
    }

    @PostMapping(value="/udp",consumes =MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResponseDTO> testUdpConnection(@RequestParam String sourceDetails)  {
        ResponseDTO response = snmpConnectionService.udpConnection(sourceDetails);
        return ResponseEntity.ok(response);
    }

    /**
     * This api is mainly used to check tcp connection
     * @param serverAddress port
     * @return ResponseEntity
     */
    @GetMapping("/tcp")
    public ResponseEntity<ResponseDTO> testTcpConnection(@RequestParam(name="serverAddress") String serverAddress, @RequestParam(name="port")int port)  {
        ResponseDTO response = snmpConnectionService.tcpConnection(serverAddress,port);
        return ResponseEntity.ok(response);
    }
    
    
    /**
     * 
     * API to kafka connection.
     * 
     * @param keystore_file
     * @param truststore_file
     * @param sourceDetails
     * @return
     * @throws IOException
     */
    
 
	@Operation(summary = "${test.kafka}")
	@PostMapping(value="/all-connection-test",consumes =MediaType.MULTIPART_FORM_DATA_VALUE)
	ResponseEntity<?> testKafka(@RequestPart(required = false) MultipartFile keystore_file,@RequestPart(required = false) MultipartFile truststore_file,@RequestPart(required = false) MultipartFile tls_cert_file,
			@RequestPart(required = false) MultipartFile certificate_file,@RequestPart String sourceDetails,@RequestPart String protocolName) throws Exception {
		return ResponseEntity.ok(snmpConnectionService.testAllConnection(keystore_file, truststore_file, tls_cert_file, certificate_file, sourceDetails, protocolName));
}
	
	
	@Operation(summary = "${test.activeMQ}")
	@PostMapping(value="/activeMq-connection-test",consumes =MediaType.MULTIPART_FORM_DATA_VALUE)
	ResponseEntity<?> testActiveMQ(@RequestParam String sourceDetails) throws IOException, JMSException {	
		return ResponseEntity.ok(snmpConnectionService.testActiveMQConnection(sourceDetails));
}

    /**
     * This api is made to fetch SubDomains With Adapter
     * @param domainId
     * @return ResponseEntity
     */
    @GetMapping("/sub-domains-with-adapters/{domainId}")
    public ResponseEntity<ResponseDTO> getSubDomainsWithAdapter(@PathVariable("domainId") String domainId, @RequestParam(name = "is_custom", defaultValue = "true") boolean isCustom, @RequestParam(required = false, name = "search_key") String searchKey)  {
    	return ResponseEntity.ok(connectionService.getSubDomainsWithAdapter(domainId,isCustom,searchKey));
    }
    
    /**
     * This api is made to save Mapping Of Index With Associated Topics
     * @param mappingOfIndex
     * @return ResponseEntity
     */
    @PostMapping("/save-mapping-of-index")
    public ResponseEntity<ResponseDTO> saveMappingOfIndexWithAssociatedTopics(@Valid @RequestBody MappingOfIndexDTO mappingOfIndex)  {
    	return ResponseEntity.ok(connectionService.saveMappingOfIndexWithAssociatedTopics(mappingOfIndex));
    }
    /**
     * This api is made to fetch protocols list
     * @param adapterId
     * @return ResponseEntity
     */
    @GetMapping("/protocols/{adapterId}")
    public ResponseEntity<ResponseDTO> getProtocolsByAdapterId(@PathVariable("adapterId") String adapterId)  {
    	return ResponseEntity.ok(connectionService.getProtocolsByAdapterId(adapterId));
    }

    /**
     * This API take index name as parameter and return all the data present in it.
     * @param indexName
     * @param page
     * @param size
     * @return All data present in index.
     */
	@GetMapping("/index-all-data/{index_name}")
	public ResponseEntity<ResponseDTO> getAllDataByIndexName(@PathVariable("index_name") String indexName,
													   @RequestParam(value = "page", defaultValue = "0") int page,
													   @RequestParam(value = "size", defaultValue = "10") int size) {
			HashMap<String,Object> response = indexCreationService.getAllDataByIndexName(indexName, page, size);
			return ResponseEntity.status(HttpStatus.OK).body(new ResponseDTO(true, response,null));
		}

    @Operation(summary = "${warehouse.index.creation}")
    @PostMapping("/warehouse-create-index")
	public ResponseEntity<ResponseDTO> createWarehouseIndex(@Valid @RequestBody WarehouseIndexDTO warehouseIndexDTO) {
    	Map<String ,Object > index = indexCreationService.warehouseCreateIndex(warehouseIndexDTO);

    	return ResponseEntity.ok(new ResponseDTO(true, index, null));
	}

    @Operation(summary = "${existing.connection.info}")
    @GetMapping("/existing-connection-info/{connection_id}")
    public ResponseEntity<ResponseDTO> getExistingConnectionInfo(@PathVariable("connection_id") String connectionId) {

    	return ResponseEntity.ok(connectionService.getExistingConnectionInfo(connectionId));
    }

    @Operation(summary = "${existing.mapping.of.index.info}")
    @GetMapping("/existing-mapping-of-index-info/{connection_id}")
    public ResponseEntity<ResponseDTO> getExistingMappingOfIndexInfo(@PathVariable("connection_id") String connectionId) {

    	return ResponseEntity.ok(connectionService.getExistingMappingOfIndexInfo(connectionId));
    }

    @Operation(summary = "${friendly.name.exists.warehouse}")
    @GetMapping("/friendly-name-exists-warehouse")
    public ResponseEntity<ResponseDTO> isFriendlyNameExistsInWarehouse(@RequestParam(value = "friendly_name") String friendlyName,@RequestParam(value = "connection_id",required = false) String connectionId) {

    	return ResponseEntity.ok(indexCreationService.isFriendlyNameExistsInWarehouse(friendlyName,connectionId));
    }

    /**
     * This controller is mainly used to check that user-friendly-index-name is already exist or not for mapping-of-index.
     *
     * @param friendlyName
     * @return will return ResponseEntity<ResponseDTO> and Data of ResponseDTO will contains boolean(true or false) value.
     */

    @Operation(summary = "${friendly.name.exists.mapping.of.index}")
    @GetMapping("/friendly-name-exists")
    public ResponseEntity<ResponseDTO> isFriendlyNameExistsInMappingOfIndex(@RequestParam(value = "friendly_name") String friendlyName,@RequestParam(value = "connection_id",required = false) String connectionId) {

    	return ResponseEntity.ok(indexCreationService.isFriendlyNameExistsInMappingOfIndex(friendlyName,connectionId));
    }
    
    /**
     *  This method return all categories of log. 
     * @return list of categories
     */
    @Operation(summary = "${log.category}")
    @GetMapping("/log-category")
    public ResponseEntity<ResponseDTO> getAllLogCategory() {
    	return ResponseEntity.ok(connectionService.getAllLogCategory());
    }

    @GetMapping("/schedule-list")
    public ResponseEntity<ResponseDTO> getScheduleList()  {
        return ResponseEntity.ok(connectionService.getScheduleList());
    }

    @GetMapping("/contentType-list")
    public ResponseEntity<ResponseDTO> getContentTypeList()  {
        return ResponseEntity.ok(connectionService.getContentTypeList());
    }

    @GetMapping("/authType-list")
    public ResponseEntity<ResponseDTO> getAuthTypeList()  {
        return ResponseEntity.ok(connectionService.getAuthTypeList());
    }

    @GetMapping("/apiMethod-list")
    public ResponseEntity<ResponseDTO> getApiMethodList()  {
        return ResponseEntity.ok(connectionService.getApiMethodList());
    }

    @GetMapping("/sslProtocol-list")
    public ResponseEntity<ResponseDTO> getSSLProtocolList()  {
        return ResponseEntity.ok(connectionService.getSSLProtocolList());
    }
    
    @Operation(summary ="${available.ftp.file}")
    @PostMapping("/all-ftp-files")
    public ResponseEntity getAllFtpFiles(@RequestBody FTPRequestDTO ftpRequestDTO) {
        return ResponseEntity.ok(connectionService.getAllFtpFiles(ftpRequestDTO));
    }
}
