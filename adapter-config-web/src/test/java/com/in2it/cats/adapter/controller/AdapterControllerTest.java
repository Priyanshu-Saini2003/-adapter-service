package com.in2it.cats.adapter.controller;

import static org.junit.Assert.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.constantData.AdapterServiceConstants;
import com.in2it.cats.adapter.dto.AdapterDTO;
import com.in2it.cats.adapter.dto.AdapterIconDTO;
import com.in2it.cats.adapter.dto.ConnectionStatus;
import com.in2it.cats.adapter.dto.DomainDTO;
import com.in2it.cats.adapter.dto.FilterDTO;
import com.in2it.cats.adapter.dto.HeaderDTO;
import com.in2it.cats.adapter.dto.HeaderInfoDTO;
import com.in2it.cats.adapter.dto.LogStreamRequestDTO;
import com.in2it.cats.adapter.dto.ProcessingTypeDTO;
import com.in2it.cats.adapter.dto.ProtocolDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.TagDTO;
import com.in2it.cats.adapter.master.entity.AlarmTypeMaster;
import com.in2it.cats.adapter.master.entity.ConnectorEntity;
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
import com.in2it.cats.adapter.v2.dto.AdapterViewDTO;

import jakarta.servlet.http.HttpServletRequest;

@ExtendWith(MockitoExtension.class)
public class AdapterControllerTest {
	@Mock
	private TagService tagService;

	@Mock
	private ProtocolService protocolService;

	@Mock
	private ProcessingTypeService processingTypeService;

	@Mock
	private HeaderService headerService;

	@Mock
	private AdpaterService adpaterService;
	
	@Mock
	private AdapterManagementService managementService ;
	
	@Mock
	private AdapterStreamService adapterStreamService;
	
	@Mock
	private ConnectorService connectorService;

	@Mock
	private HttpServletRequest request;

	@Mock
	private DataLakeService dataLakeService;

	@InjectMocks
	private AdapterController adapterController;

	@Mock
	private AdapterConnectionService adapterConnectionService;
	
	private TagDTO tagDTO;
	private ProtocolDTO protocolDTO;
	private ProcessingTypeDTO processingTypeDTO;
	private HeaderDTO headerDTO;

	
	
	@BeforeEach
	public void setUp() {
		tagDTO = new TagDTO("id1", "tagName");
		protocolDTO = new ProtocolDTO("id1", "protocolName", "protocolId");
		processingTypeDTO = new ProcessingTypeDTO();
		processingTypeDTO.setId("typeId");
		processingTypeDTO.setImage("image");
		processingTypeDTO.setProcessingName("processingName");
		HeaderInfoDTO headerInfo = new HeaderInfoDTO();
		headerInfo.setActive(true);
		headerInfo.setFieldName("fieldName");
		headerInfo.setHeaderName("headerName");
		headerDTO = new HeaderDTO("headerid", "tableName", "moduleName", List.of(headerInfo));
		ResponseDTO responseDTO = new ResponseDTO(true, null, null);
		
		
	}

	@Test
	void getDomainsTest() {
		ResponseDTO mockResponse = new ResponseDTO(true, new ArrayList<>(), null);
		when(managementService.getDomains()).thenReturn(mockResponse);
		ResponseEntity<ResponseDTO> response = adapterController.getDomains();
		
		assertNotNull(response);
		assertNull(response.getBody().getErrorInfo());
		verify(managementService).getDomains();
		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals(true,response.getBody().isSuccess());
	}
		
	@Test
	public void testGetSubDomains()
	{
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setSuccess(true);
		when(managementService.getSubDomains(anyString())).thenReturn(responseDTO);
		
		ResponseEntity<ResponseDTO> response = adapterController.getSubDomains(anyString());
		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals(true,response.getBody().isSuccess());
		
	}
	@Test
	public void testGetDomains()
	{
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setSuccess(true);
		when(managementService.getDomains(false)).thenReturn(responseDTO);
		
		ResponseEntity<ResponseDTO> response = adapterController.getDomains(false);
		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals(true,response.getBody().isSuccess());
		
	}
	@Test
	public void testGetCategories()
	{
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setSuccess(true);
		when(managementService.getCategories()).thenReturn(responseDTO);
		
		ResponseEntity<ResponseDTO> response = adapterController.getCategories();
		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals(true,response.getBody().isSuccess());
		
	}
	@Test
    public void testIsAdapterExist()
    {
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setSuccess(true);
        when(adpaterService.isAdapterExist(anyString())).thenReturn(responseDTO);

        ResponseEntity<ResponseDTO> response = adapterController.isAdapterExist(anyString());
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(true,response.getBody().isSuccess());
    
    }
	@Test
	public void testUpdateAdapterStatus()
	{
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setSuccess(true);
		when(adpaterService.updateAdapterStatus(anyString(), anyBoolean())).thenReturn(responseDTO);
		
		ResponseEntity<ResponseDTO> response = adapterController.updateAdapterStatus(anyString(), anyBoolean());
		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals(true,response.getBody().isSuccess());
		
	}
	@Test
	public void testAllFilterItems()
	{
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setSuccess(true);
		when(managementService.allFilterItems()).thenReturn(responseDTO);
		
		ResponseEntity<ResponseDTO> response = adapterController.allFilterItems();
		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals(true,response.getBody().isSuccess());
		
	}
	
	@Test
	void getAllTagsTest() {

		when(tagService.getAllTags()).thenReturn(List.of(tagDTO));
		ResponseEntity<ResponseDTO> response = adapterController.getAllTags();

		assertNotNull(response);
		assertTrue(response.getBody().isSuccess());
		assertNotNull(response.getBody().getData());
		assertEquals(1, ((List<TagDTO>) response.getBody().getData()).size());
		TagDTO returnedTag = (TagDTO) ((List<?>) response.getBody().getData()).get(0);
		assertEquals("id1", returnedTag.getId());
		assertEquals("tagName", returnedTag.getTagName());
	}

	@Test
	void getProtocolsByTypeTest() {

		when(protocolService.getProtocolsByProcessingTypeId(anyList())).thenReturn(List.of(protocolDTO));

		ResponseEntity<ResponseDTO> response = adapterController.getProtocolsByType(List.of("type1", "type2"));

		assertNotNull(response);
		assertTrue(response.getBody().isSuccess());
		assertNotNull(response.getBody().getData());
		assertEquals(1, ((List<ProtocolDTO>) response.getBody().getData()).size());
	}

	@Test
	void getAllProcessingTypesTest() {
		when(processingTypeService.getAllProcessingTypes()).thenReturn(List.of(processingTypeDTO));

		ResponseEntity<ResponseDTO> response = adapterController.getAllProcessingTypes();

		assertNotNull(response);
		assertTrue(response.getBody().isSuccess());
		assertNotNull(response.getBody().getData());
		assertEquals(1, ((List<ProcessingTypeDTO>) response.getBody().getData()).size());
	}


	@Test
	void saveAdapterTest() throws IOException {

		AdapterDTO adapterDTO = new AdapterDTO();
		adapterDTO.setAdapterName("adapterName");
		adapterDTO.setProductName("productName");
		adapterDTO.setDomain(new DomainDTO("domainName"));
//		adapterDTO.setCategory(new CategoryEntity("categoryName"));
		adapterDTO.setProcessingTypes(Collections.emptyList());
		adapterDTO.setProtocols(Collections.emptyList());
//		adapterDTO.setProtocolModules(Collections.emptyList());
		adapterDTO.setSubDomains(Collections.emptyList());
		adapterDTO.setTags(Collections.emptyList());
		adapterDTO.setType("type");
		adapterDTO.setIcon("Base64IconString");
		ResponseDTO response = new ResponseDTO(true, adapterDTO, null);
		when(adpaterService.saveAdapter(adapterDTO)).thenReturn(response);
		ResponseEntity<ResponseDTO> saveAdapter = adapterController.saveAdapter(adapterDTO);
		assertNotNull(saveAdapter);
		assertNotNull(saveAdapter.getBody());
		verify(adpaterService).saveAdapter(adapterDTO);
	}



	@Test
	void getConnectorDetailTest() {
		List<String> protocolIds = Arrays.asList("protocol1");
		ConnectorEntity connectorEntity = new ConnectorEntity();
		connectorEntity.setConnectorName("connectorName");
		connectorEntity.setId("id");
		connectorEntity.setProtocolId("protocol1");
		ResponseDTO response = new ResponseDTO(true, List.of(connectorEntity), null);

		when(connectorService.getConnector(protocolIds)).thenReturn(response);
		ResponseEntity<?> result = adapterController.getConnectorDetail(protocolIds);

		assertNotNull(result);
		assertNotNull(result.getBody());
		verify(connectorService).getConnector(protocolIds);

	}
	
	@Test
	void getAllDataLakeTest() {
		Map<String, Object> mockDataLakes = new HashMap<>();
		mockDataLakes.put("data", List.of("dataLake1", "dataLake2"));
		mockDataLakes.put("total", 2);
		when(dataLakeService.getAllDataLakes(null,0, 10)).thenReturn(mockDataLakes);
		ResponseEntity<ResponseDTO> response = adapterController.getAllDataLake(null,0, 10);
		assertNotNull(response);
		assertTrue(response.getBody().isSuccess());
		assertNotNull(response.getBody().getData());
		assertTrue(((Map<String, Object>) response.getBody().getData()).containsKey("data"));
		assertTrue(((Map<String, Object>) response.getBody().getData()).containsKey("total"));
		assertEquals(2, ((List<?>) ((Map<String, Object>) response.getBody().getData()).get("data")).size());
	}

	@Test
	void getAvailableSpaceTest() {
		Map<String, Object> mockAvailableSpace = new HashMap<>();
		mockAvailableSpace.put("totalSpace", 1000);
		mockAvailableSpace.put("usedSpace", 500);
		when(dataLakeService.getAvailableSpace()).thenReturn(mockAvailableSpace);
		ResponseEntity<ResponseDTO> response = adapterController.getAvailableSpace();
		assertNotNull(response);
		assertTrue(response.getBody().isSuccess());
		assertNotNull(response.getBody().getData());
		assertTrue(((Map<String, Object>) response.getBody().getData()).containsKey("totalSpace"));
		assertTrue(((Map<String, Object>) response.getBody().getData()).containsKey("usedSpace"));
		assertEquals(1000, ((Map<String, Object>) response.getBody().getData()).get("totalSpace"));
		assertEquals(500, ((Map<String, Object>) response.getBody().getData()).get("usedSpace"));
	}
	
	@Test
	void deleteAdapterTest() 
	{
		ResponseDTO responseDto = new ResponseDTO(true, null, null);
		when(adpaterService.deleteAdapter(anyString())).thenReturn(responseDto);
		ResponseEntity<ResponseDTO> responseObj = adapterController.deleteAdapter(anyString());
		assertEquals(true, responseObj.getBody().isSuccess());
	}
	@Test
	void getAllConnectionDetailsTest() 
	{
		ResponseDTO responseDto = new ResponseDTO(true, null, null);
		ConnectionStatus connectionStatusObj = mock(ConnectionStatus.class);
		when(adapterConnectionService.getAllConnectionDetails()).thenReturn(connectionStatusObj);
		ResponseEntity<?> allConnectionDetails = adapterController.getAllConnectionDetails();
		assertEquals(200, allConnectionDetails.getStatusCodeValue());
		assertEquals(HttpStatus.OK, allConnectionDetails.getStatusCode());
	}
	@Test
	void getAllConnectionTest() 
	{

		ResponseDTO responseDto = new ResponseDTO(true, null, null);
		when(adapterConnectionService.filterConnection(any() , anyInt(), anyInt(),anyString())).thenReturn(responseDto);
		
		ResponseEntity<?> adapterResponse = adapterController.getAllConnection(any() , anyInt(), anyInt(),anyString()) ;
		
		assertEquals(200, adapterResponse.getStatusCodeValue());
		assertEquals(HttpStatus.OK, adapterResponse.getStatusCode());
		assertEquals(true, ((ResponseDTO)adapterResponse.getBody()).isSuccess());
	}
	@Test
	void connectionFilterItemsTest() 
	{
		
		ResponseDTO responseDto = new ResponseDTO(true, null, null);
		when(adapterConnectionService.connectionFilterItems()).thenReturn(responseDto);
		
		ResponseEntity<ResponseDTO> response = adapterController.connectionFilterItems() ;
		
		assertEquals(200, response.getStatusCodeValue());
		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals(true, response.getBody().isSuccess());
	}
	@Test
	void getSavedProtocolConfigurationTest() 
	{
		
		Object object = new Object();
		when(protocolService.getSavedProtocolConfiguration(anyString(), anyString())).thenReturn(object);
		
		ResponseEntity<ResponseDTO> response = adapterController.getSavedProtocolConfiguration(anyString(), anyString()) ;
		
		assertEquals(200, response.getStatusCodeValue());
		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals(true, response.getBody().isSuccess());
	}
	
	
	@Test
	void getHeaderByModuleNameAndTableNameTest() {

		when(headerService.getHeaderByModuleNameAndTableName(anyString(), anyString())).thenReturn(headerDTO);

		ResponseEntity<ResponseDTO> response = adapterController.getHeaderByModuleNameAndTableName(anyString(), anyString());

		assertNotNull(response);
		assertTrue(response.getBody().isSuccess());
		assertNotNull(response.getBody().getData());
		assertEquals(true, response.getBody().isSuccess());

	}
	
	@Test
	void filterAdapterTest() {
		     FilterDTO filterDTO = new FilterDTO();
	        filterDTO.setDomain(List.of("domain1"));
	        filterDTO.setSubDomain(List.of("subdomain1"));
	        filterDTO.setCategory(List.of("category1"));
	        filterDTO.setProcessingType(List.of("processingType1"));
	        filterDTO.setProtocol(List.of("protocol1"));
	        filterDTO.setStatus(List.of(true));
	        filterDTO.setType("adapterType");
	        
		ResponseDTO responseDto = new ResponseDTO(true, null, null);
		when(adpaterService.filterAdapter(filterDTO, 0, 0, null)).thenReturn(responseDto);
		
		ResponseEntity<?> response = adapterController.getAllAdaptper(filterDTO, 0, 0, null) ;
		
		assertEquals(200, response.getStatusCodeValue());
		assertEquals(HttpStatus.OK, response.getStatusCode());
	}
	
	@Test
	void onBoardTenantTest() {
	    HttpServletRequest request = mock(HttpServletRequest.class);
	    when(request.getHeader("product_id")).thenReturn("123");
	    
	    ResponseDTO responseDTO = new ResponseDTO(true, null, null);
	    when(managementService.onBoardTenant(request, 123)).thenReturn(responseDTO);
	    
	    ResponseEntity<ResponseDTO> response = adapterController.onBoardTenant(request);
	    
	    assertNotNull(response);
	    assertEquals(HttpStatus.OK, response.getStatusCode());
	    assertEquals(true, response.getBody().isSuccess());
	}
	
	@Test
	void saveSourceDetailsTest() throws IOException {
	    MultipartFile keystoreFile = mock(MultipartFile.class);
	    MultipartFile truststoreFile = mock(MultipartFile.class);
	    MultipartFile tlsCertFile = mock(MultipartFile.class);
	    MultipartFile certificateFile = mock(MultipartFile.class);
	    String sourceDetails = "sourceDetails";
	    String protocolName = "protocolName";
	    ResponseDTO responseDTO = new ResponseDTO(true, null, null);
	    when(connectorService.saveSourceConnector(keystoreFile, truststoreFile, tlsCertFile, certificateFile, sourceDetails, protocolName, null,null))
	        .thenReturn(responseDTO);
	    
	    ResponseEntity<?> response = adapterController.saveSourceDetails(keystoreFile, truststoreFile, tlsCertFile, certificateFile, sourceDetails, protocolName, null, null);
	    
	    assertNotNull(response);
	    assertEquals(HttpStatus.OK, response.getStatusCode());
	    assertEquals(responseDTO, response.getBody());
	}
	
	@Test
	void deleteConnectionDetailsTest() {
	    String id = "123";
	    boolean isDeleted = true;
	    
	    ResponseDTO mockResponse = new ResponseDTO(true, new HashMap<String, String>(), null);
	    when(adapterConnectionService.deleteConnectionDetails(id)).thenReturn(mockResponse);
	    ResponseEntity<?> response = adapterController.deleteConnectionDetails(id);
	    
	    assertNotNull(response);
	    assertEquals(HttpStatus.OK, response.getStatusCode());
	    assertTrue(((ResponseDTO) response.getBody()).isSuccess());
	}
	
	@Test
	void startStreamingTest() {
	    String id = "123";
	    HashMap<String, String> streamingResponse = new HashMap<>();
	    streamingResponse.put("status", "started");
	    
	    when(adapterStreamService.startStreaming(id)).thenReturn(streamingResponse);
	    
	    ResponseEntity<?> response = adapterController.startStreaming(id);
	    
	    assertNotNull(response);
	    assertEquals(HttpStatus.OK, response.getStatusCode());
	    assertTrue(((ResponseDTO) response.getBody()).isSuccess());
	    assertEquals(streamingResponse, ((ResponseDTO) response.getBody()).getData());
	}
	
	@Test
	void calculateMetricsTest() throws IOException {
	    String indexId = "index123";
	    ResponseDTO metricsResponse = new ResponseDTO(true, null, null);
	    
	    when(dataLakeService.calculateMetrics(indexId)).thenReturn(metricsResponse);
	    
	    ResponseEntity<?> response = adapterController.calculateMetrics(indexId);
	    
	    assertNotNull(response);
	    assertEquals(HttpStatus.OK, response.getStatusCode());

	}
	
	@Test
	void getAllAdapterIconsTest() {
	    List<AdapterIconDTO> adapterIcons = List.of(new AdapterIconDTO(), new AdapterIconDTO());
	    
	    when(adpaterService.getAllAdapterIcons()).thenReturn(adapterIcons);
	    
	    ResponseEntity<ResponseDTO> response = adapterController.getAllAdapterIcons();
	    
	    assertNotNull(response);
	    assertEquals(HttpStatus.OK, response.getStatusCode());
	    assertTrue(response.getBody().isSuccess());
	    assertNotNull(response.getBody().getData());
	    assertEquals(2, ((List<?>) response.getBody().getData()).size());
	}
	
	@Test
	void getAllRuleSeverityTest() {
	    List<RuleSeverityMaster> mockSeverityList = Arrays.asList(new RuleSeverityMaster(), new RuleSeverityMaster());
	    when(managementService.getAllRuleSeverity()).thenReturn(mockSeverityList);

	    ResponseEntity<ResponseDTO> response = adapterController.getAllRuleSeverity();

	    assertEquals(HttpStatus.OK, response.getStatusCode());
	    assertTrue(response.getBody().isSuccess());
	    assertEquals(mockSeverityList, response.getBody().getData());
	}
	
	@Test
	void getAllAlarmTypeTest() {
	    List<AlarmTypeMaster> mockAlarmTypes = Arrays.asList(
	        new AlarmTypeMaster(), 
	        new AlarmTypeMaster(), 
	        new AlarmTypeMaster()
	    );
	    
	    when(managementService.getAllAlarmType()).thenReturn(mockAlarmTypes);

	    ResponseEntity<ResponseDTO> response = adapterController.getAllAlarmType();

	    assertNotNull(response);
	    assertEquals(HttpStatus.OK, response.getStatusCode());
	    assertTrue(response.getBody().isSuccess());
	    assertNotNull(response.getBody().getData());
	    assertTrue(response.getBody().getData() instanceof List);
	    
	    List<?> responseData = (List<?>) response.getBody().getData();
	    assertEquals(3, responseData.size());
	    assertTrue(responseData.stream().allMatch(item -> item instanceof AlarmTypeMaster));

	    verify(managementService).getAllAlarmType();
	}
	
	@Test
	void getAdapterOEMsTest() {
		ResponseDTO mockResponse = new ResponseDTO(true, new ArrayList<>(), null);
		when(adpaterService.getAdapterOEMs()).thenReturn(mockResponse);
		ResponseEntity<ResponseDTO> response = adapterController.getAdapterOEMs();
		
		assertNotNull(response);
		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		assertNull(response.getBody().getErrorInfo());
		verify(adpaterService).getAdapterOEMs();
	}
	
	@Test
	void getChunkTypesTest() {
		ResponseDTO mockResponse = new ResponseDTO(true, new ArrayList<>(), null);
		when(managementService.getChunkTypes()).thenReturn(mockResponse);
		ResponseEntity<ResponseDTO> response = adapterController.getChunkTypes();
		
		assertNotNull(response);
		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		assertNull(response.getBody().getErrorInfo());
		verify(managementService).getChunkTypes();
	}
	
	@Test
	void getParserRuleDetailsTest() {
		String nodeId = "SampleNodeId";
		String pipelineId = "SamplePipelineId";
		
		ResponseDTO mockResponse = new ResponseDTO(true, new HashMap<>(), null);
		when(managementService.getParserNodeDetails(nodeId,pipelineId)).thenReturn(mockResponse);
		ResponseEntity<ResponseDTO> response = adapterController.getParserRuleDetails(nodeId,pipelineId);
		
		assertNotNull(response);
		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		assertNull(response.getBody().getErrorInfo());
		verify(managementService).getParserNodeDetails(nodeId,pipelineId);
	}
	
	@Test
	void getSingleAdapterTest() {
		String adapterId = "SampleAdapterId";
		
		ResponseDTO mockResponse = new ResponseDTO(true, new AdapterDTO(), null);
		when(adpaterService.getAdapterById(adapterId)).thenReturn(mockResponse);
		ResponseEntity<ResponseDTO> response = adapterController.getSingleAdapter(adapterId);
		
		assertNotNull(response);
		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		assertNull(response.getBody().getErrorInfo());
		verify(adpaterService).getAdapterById(adapterId);
	}
	
	@Test
	void updateAdapterTest() {
		AdapterDTO adapterDto = new AdapterDTO();
		adapterDto.setAdapterName("SampleAdapterName");
		
		ResponseDTO mockResponse = new ResponseDTO(true, new HashMap<>(), null);
		when(adpaterService.updateAdapter(adapterDto)).thenReturn(mockResponse);
		ResponseEntity<ResponseDTO> response = adapterController.updateAdapter(adapterDto);
		
		assertNotNull(response);
		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		assertNull(response.getBody().getErrorInfo());
		verify(adpaterService).updateAdapter(adapterDto);
	}
	
	@Test
	void isDisableConnectionTest() {
		String connectionId = "SampleConnectionId";
		boolean isDisable = true;
		
		ResponseDTO mockResponse = new ResponseDTO(true, new HashMap<String, String>(), null);
		when(adapterConnectionService.isDisableConnection(connectionId, isDisable)).thenReturn(mockResponse);
		ResponseEntity<ResponseDTO> response = adapterController.isDisableConnection(connectionId, isDisable);
		
		assertNotNull(response);
		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		assertNull(response.getBody().getErrorInfo());
		verify(adapterConnectionService).isDisableConnection(connectionId, isDisable);
	}
	
	@Test
	void getSingleConnectionTest() {
		String id = "SampleId";
		ResponseDTO mockResponse = new ResponseDTO(true, new ArrayList<>(), null);
		when(adapterConnectionService.getInputConnectionById(id)).thenReturn(mockResponse);
		ResponseEntity<ResponseDTO> response = adapterController.getSingleConnection(id);
		
		assertNotNull(response);
		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		assertNull(response.getBody().getErrorInfo());
		verify(adapterConnectionService).getInputConnectionById(id);
	}
	
	@Test
	void discardConnectionTest() {
		String connectionId = "SampleConnectionId";
		ResponseDTO mockResponse = new ResponseDTO(true, AdapterServiceConstants.CONNECTION_DISCARDED_SUCCESS, null);
		when(adapterConnectionService.discardConnection(connectionId)).thenReturn(mockResponse);
		ResponseEntity<ResponseDTO> response = adapterController.discardConnection(connectionId);
		
		assertNotNull(response);
		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertTrue(response.getBody().isSuccess());
		assertEquals(AdapterServiceConstants.CONNECTION_DISCARDED_SUCCESS, response.getBody().getData());
	    assertNull(response.getBody().getErrorInfo());

	    verify(adapterConnectionService).discardConnection(connectionId);
		
	}
	
	@Test
	void getAdapterViewTest() {
	    String adapterId = "A123";
	    ResponseDTO mockResponse = new ResponseDTO(true, new AdapterViewDTO(), null);
	    when(adpaterService.getAdapterViewById(adapterId)).thenReturn(mockResponse);

	    ResponseEntity<ResponseDTO> response = adapterController.getAdapterView(adapterId);
	    assertNotNull(response);
	    assertEquals(HttpStatus.OK, response.getStatusCode());
	    assertTrue(response.getBody().isSuccess());
	    assertEquals(new AdapterViewDTO(), response.getBody().getData());
	    assertNull(response.getBody().getErrorInfo());

	    verify(adpaterService).getAdapterViewById(adapterId);
	}
	
	@Test
	void getAWSRegionsTest() {
		when(adpaterService.getAwsRegions()).thenReturn(null);
		ResponseEntity<ResponseDTO> mockResponse = adapterController.getAWSRegions();
		assertNotNull(mockResponse);
		assertEquals(HttpStatus.OK, mockResponse.getStatusCode());
	}
	
	@Test
	void getLogStreamsTest() {
		LogStreamRequestDTO logStreamRequestDTO = new LogStreamRequestDTO();
		logStreamRequestDTO.setConnectionId("SamppleConnectionId");
		logStreamRequestDTO.setLogGroup("SampleLogGroup");
		ResponseDTO mockResponse = new ResponseDTO(true, Arrays.asList("streamA", "streamB"), null);
		when(adpaterService.getLogStreams(logStreamRequestDTO.getConnectionId(), logStreamRequestDTO.getLogGroup())).thenReturn(mockResponse);
		ResponseEntity response = adapterController.getLogStreams(logStreamRequestDTO);
		
		assertEquals(true, mockResponse.isSuccess());
		assertEquals(null, mockResponse.getErrorInfo());
		verify(adpaterService).getLogStreams(logStreamRequestDTO.getConnectionId(), logStreamRequestDTO.getLogGroup());
		
	}
	
	@Test
	void getLogGroupsTest() {
		String connectionId = "SampleConnectionId";
		ResponseDTO mockResponse = new ResponseDTO(true,Arrays.asList("groupA", "groupB"),null);
		when(adpaterService.getLogGroups(connectionId)).thenReturn(mockResponse);
		ResponseEntity<ResponseDTO> response = adapterController.getLogGroups(connectionId);
		assertEquals(Arrays.asList("groupA", "groupB"), mockResponse.getData());
		assertEquals(null, mockResponse.getErrorInfo());
		assertEquals(true, mockResponse.isSuccess());
		verify(adpaterService).getLogGroups(connectionId);
	}
	
	@Test
	void getViewConnectionLogsMetricsTest() {
		String connectionName = "SampleConnectionName";
		Map<String, Long> metrics = Map.of(
				Constants.TOTAL_LOGS_COUNT, 10L,
				Constants.LOGS_INGESTED_COUNT, 5L,
				Constants.INGESTION_ISSUES_COUNT, 1L
		);
		ResponseDTO mockResponse = new ResponseDTO(true,metrics,null);
		when(adpaterService.getViewConnectionLogsMetrics(connectionName)).thenReturn(mockResponse);
		ResponseEntity<ResponseDTO> response = adapterController.getViewConnectionLogsMetrics(connectionName);
		assertEquals(metrics, mockResponse.getData());
		assertEquals(null, mockResponse.getErrorInfo());
		assertEquals(true, mockResponse.isSuccess());
	}
	
}
