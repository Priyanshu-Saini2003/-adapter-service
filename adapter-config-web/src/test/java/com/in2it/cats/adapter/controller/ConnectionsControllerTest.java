package com.in2it.cats.adapter.controller;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.jms.JMSException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import com.in2it.cats.adapter.dto.MappingOfIndexDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.SnmpConfigDTO;
import com.in2it.cats.adapter.dto.SourceConnectionResponseDTO;
import com.in2it.cats.adapter.dto.WarehouseIndexDTO;
import com.in2it.cats.adapter.service.ConnectionService;
import com.in2it.cats.adapter.service.IndexCreationService;
import com.in2it.cats.adapter.service.SnmpConnectionService;

@ExtendWith(MockitoExtension.class)
public class ConnectionsControllerTest {

	@InjectMocks
	private ConnectionsController connectionController;
	@Mock
	private ConnectionService connectionService;
	@Mock
	private IndexCreationService indexCreationService;
	@Mock
	private SnmpConnectionService snmpConnectionService;
	
	@Test
	public void testGetTopicList()
	{
		ResponseDTO reponseDto =  new ResponseDTO(true, null, null);
		when(connectionService.getTopicList(anyString())).thenReturn(reponseDto);
		ResponseEntity<ResponseDTO> responseObj = connectionController.getTopicList(anyString());
		assertEquals(true, responseObj.getBody().isSuccess());
		assertEquals(HttpStatus.OK, responseObj.getStatusCode());
	}
//	@Test
//	public void testGetSubDomainsWithAdapter()
//	{
//		ResponseDTO reponseDto =  new ResponseDTO(true, null, null);
//		when(connectionService.getSubDomainsWithAdapter(anyString())).thenReturn(reponseDto);
//		ResponseEntity<ResponseDTO> responseObj = connectionController.getSubDomainsWithAdapter(anyString());
//		assertEquals(true, responseObj.getBody().isSuccess());
//		assertEquals(HttpStatus.OK, responseObj.getStatusCode());
//	}
	@Test
	public void testSaveMappingOfIndexWithAssociatedTopics()
	{
		ResponseDTO reponseDto =  new ResponseDTO(true, null, null);
		when(connectionService.saveMappingOfIndexWithAssociatedTopics(any())).thenReturn(reponseDto);
		ResponseEntity<ResponseDTO> responseObj = connectionController.saveMappingOfIndexWithAssociatedTopics(any());
		assertEquals(true, responseObj.getBody().isSuccess());
		assertEquals(HttpStatus.OK, responseObj.getStatusCode());
	}
	@Test
	public void testGetProtocolsByAdapterId()
	{
		ResponseDTO reponseDto =  new ResponseDTO(true, null, null);
		when(connectionService.getProtocolsByAdapterId(anyString())).thenReturn(reponseDto);
		ResponseEntity<ResponseDTO> responseObj = connectionController.getProtocolsByAdapterId(anyString());
		assertEquals(true, responseObj.getBody().isSuccess());
		assertEquals(HttpStatus.OK, responseObj.getStatusCode());
	}

	@Test
	void createWarehouseIndexTest() {
		WarehouseIndexDTO dto= mock(WarehouseIndexDTO.class);
		dto.setConnectionId("connectionId");
		dto.setPipelineId("pipelineId");
		dto.setPreviousNodeId("previousNodeId");
		dto.setWarehouseId("warehouseId");
		Map<String, Object> index = Map.of("id", "indexid");
		when(indexCreationService.warehouseCreateIndex(any(WarehouseIndexDTO.class))).thenReturn(index);
		ResponseEntity<ResponseDTO> warehouseIndex = connectionController.createWarehouseIndex(dto);
		assertEquals(true, warehouseIndex.getBody().isSuccess());
		assertEquals(HttpStatus.OK, warehouseIndex.getStatusCode());
	}

	//@Test
	void getAllDataByIndexNameTest() {
		String indexName = "indexName";
		int page = 0;
		int size = 10;
		HashMap<String, Object> data = new HashMap<>();
		data.put("object", new Object());
		when(indexCreationService.getAllDataByIndexName(indexName, page, size)).thenReturn(data);
		ResponseEntity<ResponseDTO> allDataByIndexName = connectionController.getAllDataByIndexName(indexName, page,
				size);
		assertEquals(true, allDataByIndexName.getBody().isSuccess());
		assertEquals(HttpStatus.OK, allDataByIndexName.getStatusCode());

	}

	@Test
	void testActiveMQTest() throws IOException, JMSException {
		String sourceDetails = "sourceDetails";
		ResponseDTO responseDTO = new ResponseDTO(true, "Connection Sucessfully Tested", null);
		when(snmpConnectionService.testActiveMQConnection(sourceDetails)).thenReturn(responseDTO);
		ResponseEntity<?> testActiveMQ = connectionController.testActiveMQ(sourceDetails);
		assertEquals(HttpStatus.OK, testActiveMQ.getStatusCode());
		assertEquals(responseDTO, testActiveMQ.getBody());

	}
	
	@Test
	void testGetSubDomainsWithAdapter() {
		String domainId="SampleDomainId";
		boolean isCustom=true;
		String searchKey="SampleSearchKey";
		ResponseDTO mockResponse = new ResponseDTO(true, new LinkedHashMap<>(), null);
		when(connectionService.getSubDomainsWithAdapter(domainId,isCustom,searchKey)).thenReturn(mockResponse);
		
		ResponseEntity<ResponseDTO> response = connectionController.getSubDomainsWithAdapter(domainId,isCustom,searchKey);
		assertNotNull(response);
		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals(mockResponse, response.getBody());
		
	}

	@Test
	void testKafkaTest() throws Exception {
		MultipartFile keystore_file = null;
		MultipartFile truststore_file = null;
		MultipartFile tls_cert_file = null;
		MultipartFile certificate_file = null;
		String sourceDetails = "sourceDetails";
		String protocolName = "protocolName";
		ResponseDTO responseDTO = new ResponseDTO(true, "Connection Sucessfully Tested", null);
		when(snmpConnectionService.testAllConnection(keystore_file, truststore_file, tls_cert_file, certificate_file,
				sourceDetails, protocolName)).thenReturn(responseDTO);
		ResponseEntity<?> testKafka = connectionController.testKafka(keystore_file, truststore_file, tls_cert_file,
				certificate_file, sourceDetails, protocolName);
		assertEquals(HttpStatus.OK, testKafka.getStatusCode());
		assertEquals(responseDTO, testKafka.getBody());

	}

	@Test
	void testTcpConnectionTest() {
		String serverAddress = "serverAddress";
		int port = 9090;
		ResponseDTO responseDTO = new ResponseDTO(true, "Connection Sucessfully Tested", null);
		when(snmpConnectionService.tcpConnection(serverAddress, port)).thenReturn(responseDTO);
		ResponseEntity<ResponseDTO> testTcpConnection = connectionController.testTcpConnection(serverAddress, port);
		assertEquals(true, testTcpConnection.getBody().isSuccess());
		assertEquals(HttpStatus.OK, testTcpConnection.getStatusCode());
		assertEquals(responseDTO, testTcpConnection.getBody());
	}

	@Test
	void testUdpConnectionTest() {
		String sourceDetails = "soourceDetails";
		ResponseDTO responseDTO = new ResponseDTO(true, "Connection Sucessfully Tested", null);
		when(snmpConnectionService.udpConnection(sourceDetails)).thenReturn(responseDTO);
		ResponseEntity<ResponseDTO> testUdpConnection = connectionController.testUdpConnection(sourceDetails);
		assertEquals(true, testUdpConnection.getBody().isSuccess());
		assertEquals(HttpStatus.OK, testUdpConnection.getStatusCode());
		assertEquals(responseDTO, testUdpConnection.getBody());
	}

	@Test
	void testHttpsConnectionTest() throws UnsupportedEncodingException {
		MultipartFile file = null;
		String httpsInfo = "httpsInfo";
		ResponseDTO responseDTO = new ResponseDTO(true, "Connection Sucessfully Tested", null);
		when(snmpConnectionService.httpsConnection(file, httpsInfo)).thenReturn(responseDTO);
		ResponseEntity<ResponseDTO> testHttpsConnection = connectionController.testHttpsConnection(file, httpsInfo);
		assertEquals(true, testHttpsConnection.getBody().isSuccess());
		assertEquals(HttpStatus.OK, testHttpsConnection.getStatusCode());
		assertEquals(responseDTO, testHttpsConnection.getBody());

	}

	//@Test
//	void createIndexTest() {
//		String connectionID = "connectionId";
//		Map<String, String> index = Map.of("id", "indexid");
//		//when(indexCreationService.createIndex(connectionID, connectionID,"",connectionID)).thenReturn(index);
//		ResponseEntity<ResponseDTO> index2 = connectionController.createIndex(connectionID);
//		assertEquals(true, index2.getBody().isSuccess());
//		assertEquals(HttpStatus.OK, index2.getStatusCode());
//
//	}

	@Test
	void performOperationTest() throws Exception {
		SnmpConfigDTO snmpConfigDTO = new SnmpConfigDTO();
		String operation = "operation";
		ResponseDTO responseDTO = new ResponseDTO(true, "Opretion performed successfully", null);
		when(snmpConnectionService.performSnmpOperation(snmpConfigDTO, operation)).thenReturn(responseDTO);
		ResponseEntity<ResponseDTO> performOperation = connectionController.performOperation(snmpConfigDTO, operation);
		assertEquals(true, performOperation.getBody().isSuccess());
		assertEquals(HttpStatus.OK, performOperation.getStatusCode());
		assertEquals(responseDTO, performOperation.getBody());

		when(snmpConnectionService.performSnmpOperation(snmpConfigDTO, operation))
				.thenThrow(new IOException("Connection Test failed"));

		try {
			connectionController.performOperation(snmpConfigDTO, operation);
		} catch (IOException e) {
			assertEquals("Connection Test failed", e.getMessage());
		}

	}

	@Test
	void testConnectionTest() throws Exception {
		SnmpConfigDTO snmpConfigDTO = new SnmpConfigDTO();
		ResponseDTO responseDTO = new ResponseDTO(true, "Opretion performed successfully", null);
		when(snmpConnectionService.performSnmpOperation(snmpConfigDTO, "trap")).thenReturn(responseDTO);
		ResponseEntity<ResponseDTO> testConnection = connectionController.testConnection(snmpConfigDTO);
		assertEquals(true, testConnection.getBody().isSuccess());
		assertEquals(HttpStatus.OK, testConnection.getStatusCode());

		when(snmpConnectionService.performSnmpOperation(snmpConfigDTO, "trap"))
				.thenThrow(new IOException("Connection Test failed"));

		try {
			connectionController.testConnection(snmpConfigDTO);
		} catch (Exception e) {
	        assertEquals("Connection Test failed", e.getMessage());
		}

	}
	
	@Test
	void testGetExistingConnectionInfo() {
		String connectionId = "SampleConnectionId";
		ResponseDTO mockResponse = new ResponseDTO(true, new SourceConnectionResponseDTO(), null);
		when(connectionService.getExistingConnectionInfo(connectionId)).thenReturn(mockResponse);
		
		ResponseEntity<ResponseDTO> response = connectionController.getExistingConnectionInfo(connectionId);
		assertNotNull(response);
		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals(mockResponse, response.getBody());
	}
	
	@Test
    void testGetExistingMappingOfIndexInfo() {
        String connectionId = "SampleConnectionId";
        ResponseDTO mockResponse = new ResponseDTO(true, new MappingOfIndexDTO(), null);
        when(connectionService.getExistingMappingOfIndexInfo(connectionId)).thenReturn(mockResponse);
        ResponseEntity<ResponseDTO> response = connectionController.getExistingMappingOfIndexInfo(connectionId);
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockResponse, response.getBody());
    }

    @Test
    void testIsFriendlyNameExistsInWarehouse() {
        String friendlyName = "SampleFriendlyName";
        String connectionId = "SampleConnectionId";
        ResponseDTO mockResponse = new ResponseDTO(true, false, null);
        when(indexCreationService.isFriendlyNameExistsInWarehouse(friendlyName, connectionId)).thenReturn(mockResponse);
        ResponseEntity<ResponseDTO> response = connectionController.isFriendlyNameExistsInWarehouse(friendlyName, connectionId);
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockResponse, response.getBody());
    }

    @Test
    void testIsFriendlyNameExistsInMappingOfIndex() {
    	String friendlyName = "SampleFriendlyName";
        String connectionId = "SampleConnectionId";
        ResponseDTO mockResponse = new ResponseDTO(true, true, null);
        when(indexCreationService.isFriendlyNameExistsInMappingOfIndex(friendlyName, connectionId)).thenReturn(mockResponse);
        ResponseEntity<ResponseDTO> response = connectionController.isFriendlyNameExistsInMappingOfIndex(friendlyName, connectionId);
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockResponse, response.getBody());
    }

    @Test
    void testGetAllLogCategory() {
        ResponseDTO mockResponse = new ResponseDTO(true, "categories", null);
        when(connectionService.getAllLogCategory()).thenReturn(mockResponse);
        ResponseEntity<ResponseDTO> response = connectionController.getAllLogCategory();
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockResponse, response.getBody());
    }

    @Test
    void testGetScheduleList() {
        ResponseDTO mockResponse = new ResponseDTO(true, "scheduleList", null);
        when(connectionService.getScheduleList()).thenReturn(mockResponse);
        ResponseEntity<ResponseDTO> response = connectionController.getScheduleList();
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockResponse, response.getBody());
    }

    @Test
    void tesGetContentTypeList() {
        ResponseDTO mockResponse = new ResponseDTO(true, "contentTypes", null);
        when(connectionService.getContentTypeList()).thenReturn(mockResponse);
        ResponseEntity<ResponseDTO> response = connectionController.getContentTypeList();
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockResponse, response.getBody());
    }

    @Test
    void testGetAuthTypeList() {
        ResponseDTO mockResponse = new ResponseDTO(true, "authTypes", null);
        when(connectionService.getAuthTypeList()).thenReturn(mockResponse);
        ResponseEntity<ResponseDTO> response = connectionController.getAuthTypeList();
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockResponse, response.getBody());
    }

    @Test
    void testGetApiMethodList() {
        ResponseDTO mockResponse = new ResponseDTO(true, "apiMethods", null);
        when(connectionService.getApiMethodList()).thenReturn(mockResponse);
        ResponseEntity<ResponseDTO> response = connectionController.getApiMethodList();
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockResponse, response.getBody());
    }

    @Test
    void testGetSSLProtocolList() {
        ResponseDTO mockResponse = new ResponseDTO(true, "sslProtocols", null);
        when(connectionService.getSSLProtocolList()).thenReturn(mockResponse);
        ResponseEntity<ResponseDTO> response = connectionController.getSSLProtocolList();
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockResponse, response.getBody());
    }
}
