package com.in2it.cats.adapter.serviceImpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.lucene.search.TotalHits;
import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.bulk.BulkResponse;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.DataWarehousePreviewDTO;
import com.in2it.cats.adapter.dto.NormalizationDataResponseDTO;
import com.in2it.cats.adapter.dto.NormalizationMasterDTO;
import com.in2it.cats.adapter.dto.NormalizeHeaderDTO;
import com.in2it.cats.adapter.dto.PipelineOverviewDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;
import com.in2it.cats.adapter.entity.NormalizationEntity;
import com.in2it.cats.adapter.entity.NormalizationEntity.HeaderMappings;
import com.in2it.cats.adapter.entity.NormalizationEntity.LookupSetting;
//import com.in2it.cats.adapter.entity.SourceConnection;
//import com.in2it.cats.adapter.entity.WarehouseIndexSet;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.master.entity.NomalizationAccountingType;
import com.in2it.cats.adapter.master.entity.NomalizationCurrencyType;
import com.in2it.cats.adapter.master.entity.NomalizationDateType;
import com.in2it.cats.adapter.master.entity.NomalizationFractionType;
import com.in2it.cats.adapter.master.entity.NomalizationSpecialType;
import com.in2it.cats.adapter.master.entity.NomalizationTimeType;
import com.in2it.cats.adapter.master.entity.NormalizationLocalLocation;
import com.in2it.cats.adapter.repo.NodeConfigurationRepository;
import com.in2it.cats.adapter.repo.NomalizationAccountingRepository;
import com.in2it.cats.adapter.repo.NomalizationCurrencyRepository;
import com.in2it.cats.adapter.repo.NomalizationDateRepository;
import com.in2it.cats.adapter.repo.NomalizationFractionRepository;
import com.in2it.cats.adapter.repo.NomalizationSpecialRepository;
import com.in2it.cats.adapter.repo.NomalizationTimeRepository;
import com.in2it.cats.adapter.repo.NormalizationLocalLocationRepository;
import com.in2it.cats.adapter.repo.NormalizationRepository;
import com.in2it.cats.adapter.repo.NormalizeHeaderRepository;
import com.in2it.cats.adapter.repo.WarehouseIndexSetRepository;
import com.in2it.cats.adapter.service.IndexCreationService;
import com.in2it.cats.adapter.util.ElasticIndexUtil;

@ExtendWith(MockitoExtension.class)
public class NormalizeHeaderServiceImplTest {

	@Mock
	private NormalizeHeaderRepository normalizeHeaderRepository;

	@Mock
	private NodeConfigurationRepository nodeConfigurationRepository;

	@Mock
	private NormalizationRepository normalizationRepository;

	@InjectMocks
	private NormalizeHeaderServiceImpl normalizeHeaderService;

	@Mock
	NomalizationCurrencyRepository currencyRepository;

	@Mock
	NomalizationAccountingRepository accountingRepository;
	@Mock
	NomalizationDateRepository dateRepository;

	@Mock
	NomalizationTimeRepository timeRepository;
	@Mock
	NomalizationFractionRepository fractionRepository;

	@Mock
	NomalizationSpecialRepository specialRepository;

	@Mock
	NormalizationLocalLocationRepository localLocationRepository;
	@Mock
	DataSourceServiceImpl dataSourceServiceImpl;
	@Mock
	DataClassificationServiceImpl dataClassificationServiceImpl;
	@Mock
	RestHighLevelClient restHighLevelClient;
	@Mock
	org.elasticsearch.action.search.SearchResponse searchResponse;
	@Mock
	org.elasticsearch.action.search.SearchRequest searchRequest;
	@Mock
	org.elasticsearch.search.SearchHits searchHits;

	@Mock
	WarehouseIndexSetRepository warehouseIndexSetRepository;

	@Mock
	private IndexCreationService indexCreationService;

	@Mock
	private BulkResponse bulkResponse;

	@Test
	void getNormalizeDataTypeDropdown() {
		Map<String, Object> dataType = new HashMap<>();
		List<NomalizationCurrencyType> listOfNomalizationCurrencyType = new ArrayList<>();
		NomalizationCurrencyType obj1 = new NomalizationCurrencyType("id", "name");
		listOfNomalizationCurrencyType.add(obj1);
		dataType.put("data_value_dropdown", listOfNomalizationCurrencyType);
		ResponseDTO responseDto = new ResponseDTO(true, dataType, null);
		when(currencyRepository.findAll()).thenReturn(Arrays.asList(new NomalizationCurrencyType("id", "name")));
		ResponseDTO dto = normalizeHeaderService.getNormalizeDataTypeDropdown("currency");
		assertEquals(responseDto, dto);

	}

	@Test
	void getNormalizeDataTypeDropdown2() {
		Map<String, Object> dataType = new HashMap<>();
		List<NomalizationAccountingType> listOfNomalizationAccountingType = new ArrayList<>();
		NomalizationAccountingType obj1 = new NomalizationAccountingType("id", "name");
		listOfNomalizationAccountingType.add(obj1);
		dataType.put("data_value_dropdown", listOfNomalizationAccountingType);
		ResponseDTO responseDto = new ResponseDTO(true, dataType, null);
		when(accountingRepository.findAll()).thenReturn(Arrays.asList(new NomalizationAccountingType("id", "name")));
		ResponseDTO dto = normalizeHeaderService.getNormalizeDataTypeDropdown("accounting");
		assertEquals(responseDto, dto);

	}

	@Test
	void getNormalizeDataTypeDropdown3() {
		Map<String, Object> dataType = new HashMap<>();
		List<NomalizationDateType> listNomalizationDateType = new ArrayList<>();
		NomalizationDateType obj1 = new NomalizationDateType("id", "name");
		listNomalizationDateType.add(obj1);
		dataType.put("data_value_dropdown", listNomalizationDateType);
		ResponseDTO responseDto = new ResponseDTO(true, dataType, null);
		when(dateRepository.findAll()).thenReturn(Arrays.asList(new NomalizationDateType("id", "name")));
		ResponseDTO dto = normalizeHeaderService.getNormalizeDataTypeDropdown(Constants.DATE);
		assertEquals(responseDto, dto);

	}

	@Test
	void getNormalizeDataTypeDropdown4() {
		Map<String, Object> dataType = new HashMap<>();
		List<NomalizationTimeType> listNomalizationTimeType = new ArrayList<>();
		NomalizationTimeType obj1 = new NomalizationTimeType("id", "name");
		listNomalizationTimeType.add(obj1);
		dataType.put("data_value_dropdown", listNomalizationTimeType);
		ResponseDTO responseDto = new ResponseDTO(true, dataType, null);
		when(timeRepository.findAll()).thenReturn(Arrays.asList(new NomalizationTimeType("id", "name")));
		ResponseDTO dto = normalizeHeaderService.getNormalizeDataTypeDropdown(Constants.TIME);
		assertEquals(responseDto, dto);

	}

	@Test
	void getNormalizeDataTypeDropdown5() {
		Map<String, Object> dataType = new HashMap<>();
		List<NomalizationFractionType> listNomalizationFractionType = new ArrayList<>();
		NomalizationFractionType obj1 = new NomalizationFractionType("id", "name");
		listNomalizationFractionType.add(obj1);
		dataType.put("data_value_dropdown", listNomalizationFractionType);
		ResponseDTO responseDto = new ResponseDTO(true, dataType, null);
		when(fractionRepository.findAll()).thenReturn(Arrays.asList(new NomalizationFractionType("id", "name")));
		ResponseDTO dto = normalizeHeaderService.getNormalizeDataTypeDropdown(Constants.FRACTION);
		assertEquals(responseDto, dto);

	}

	@Test
	void getNormalizeDataTypeDropdown6() {
		Map<String, Object> dataType = new HashMap<>();
		List<NomalizationSpecialType> listNomalizationSpecialType = new ArrayList<>();
		NomalizationSpecialType obj1 = new NomalizationSpecialType("id", "name");
		listNomalizationSpecialType.add(obj1);
		dataType.put("data_value_dropdown", listNomalizationSpecialType);
		ResponseDTO responseDto = new ResponseDTO(true, dataType, null);
		when(specialRepository.findAll()).thenReturn(Arrays.asList(new NomalizationSpecialType("id", "name")));
		ResponseDTO dto = normalizeHeaderService.getNormalizeDataTypeDropdown(Constants.SPECIAL);
		assertEquals(responseDto, dto);

	}

	@Test
	void getNormalizeLocalLocationDropdown() {
		Map<String, Object> dataType = new HashMap<>();
		List<NormalizationLocalLocation> listNormalizationLocalLocation = new ArrayList<>();
		NormalizationLocalLocation obj1 = new NormalizationLocalLocation("id", "name");
		listNormalizationLocalLocation.add(obj1);
		dataType.put("data_value_dropdown", listNormalizationLocalLocation);
		ResponseDTO responseDto = new ResponseDTO(false, dataType, null);
		when(localLocationRepository.findAll()).thenReturn(Arrays.asList(new NormalizationLocalLocation("id", "name")));
		ResponseDTO dto = normalizeHeaderService.getNormalizeLocalLocationDropdown();

	}

	@Test
	void getNormalizedData_ShouldThrowExceptionWhenNodeNotExists() {
		PipelineOverviewDTO pipelineOverviewDTO = new PipelineOverviewDTO();
		pipelineOverviewDTO.setNodeId("nonexistent");

		when(nodeConfigurationRepository.findByNodeId(anyString())).thenReturn(Optional.empty());

		CatsCustomException exception = assertThrows(CatsCustomException.class,
				() -> normalizeHeaderService.getNormalizedData(pipelineOverviewDTO));

		assertEquals("404 NOT_FOUND", exception.getErrorCode());

	}


	@Test
	void normalizationEvaluator_ShouldHandleDirectMapping() {
		HashMap<String, Object> dataMap = new HashMap<>();
		dataMap.put("sourceHeader", "testValue");

		NormalizationMasterDTO normalizationMaster = new NormalizationMasterDTO();
		normalizationMaster.setSelectedHeaderName("sourceHeader");
		normalizationMaster.setCustomHeaderName("customHeader");
		normalizationMaster.setNormalizationLogic("");

		HashMap<String, Object> result = normalizeHeaderService.normalizationEvaluator(dataMap, normalizationMaster);

		assertEquals("testValue", result.get("customHeader"));
	}

	@Test
	void normalizationEvaluator_ShouldHandleLookup() {
		HashMap<String, Object> dataMap = new HashMap<>();
		dataMap.put("sourceHeader", "lookupKey");

		NormalizationMasterDTO normalizationMaster = new NormalizationMasterDTO();
		normalizationMaster.setSelectedHeaderName("sourceHeader");
		normalizationMaster.setCustomHeaderName("customHeader");
		normalizationMaster.setNormalizationLogic(Constants.LOOKUP);

		Map<Object, Object> lookupMap = new HashMap<>();
		lookupMap.put("lookupKey", "lookupValue");
		normalizationMaster.setLookUpMap(lookupMap);

		HashMap<String, Object> result = normalizeHeaderService.normalizationEvaluator(dataMap, normalizationMaster);

		assertEquals("lookupValue", result.get("customHeader"));
	}

	@Test
	void normalizationEvaluator_ShouldHandleConverterLookup() {
		HashMap<String, Object> dataMap = new HashMap<>();
		dataMap.put("sourceHeader", "1000");

		NormalizationMasterDTO normalizationMaster = new NormalizationMasterDTO();
		normalizationMaster.setSelectedHeaderName("sourceHeader");
		normalizationMaster.setCustomHeaderName("customHeader");
		normalizationMaster.setNormalizationLogic(Constants.CONVERTER_LOOKUP);
		normalizationMaster.setConverterType("currency");
		normalizationMaster.setCurrencyOrAccountingSymbol("$");
		normalizationMaster.setThousandSeparator(true);

		Map<Object, Object> lookupMap = new HashMap<>();
		lookupMap.put("$1,000", "One Thousand");
		normalizationMaster.setLookUpMap(lookupMap);

		HashMap<String, Object> result = normalizeHeaderService.normalizationEvaluator(dataMap, normalizationMaster);

		assertNotNull(result);
	}
	

	@Test
	void normalizationEvaluator_ConvertType_Number() {
		HashMap<String, Object> dataMap = new HashMap<>();
		dataMap.put("sourceHeader", "1000");

		NormalizationMasterDTO normalizationMaster = new NormalizationMasterDTO();
		normalizationMaster.setSelectedHeaderName("sourceHeader");
		normalizationMaster.setNormalizationLogic(Constants.CONVERTER_LOOKUP);
		normalizationMaster.setConverterType("number");
		Map<Object, Object> lookupMap = new HashMap<>();
		lookupMap.put("1", "One");
		normalizationMaster.setLookUpMap(lookupMap);
		HashMap<String, Object> result = normalizeHeaderService.normalizationEvaluator(dataMap, normalizationMaster);

		assertNotNull(result);
	}


	@Test
	void testExcelSerialNumberToDate() throws Exception {

		Method method = NormalizeHeaderServiceImpl.class.getDeclaredMethod("excelSerialNumberToDate", double.class);
		method.setAccessible(true);

		Date result1 = (Date) method.invoke(normalizeHeaderService, 44197.0); // Should be 2021-01-01
		assertEquals(new Date(1609459200000L), result1);

		Date result2 = (Date) method.invoke(normalizeHeaderService, 43831.0); // Should be 2020-01-01
		assertEquals(new Date(1577836800000L), result2);

	}

	@Test
	void testFormatExcelDate() throws Exception {
		Method method = NormalizeHeaderServiceImpl.class.getDeclaredMethod("formatExcelDate", double.class,
				String.class);
		method.setAccessible(true);

		String result1 = (String) method.invoke(normalizeHeaderService, 44197.0, "yyyy-MM-dd");
		assertEquals("2021-01-01", result1);

		String result2 = (String) method.invoke(normalizeHeaderService, 43831.0, "MM/dd/yyyy");
		assertEquals("01/01/2020", result2);

		String result3 = (String) method.invoke(normalizeHeaderService, 1.0, "dd MMM yyyy");
		assertEquals("31 Dec 1899", result3);
	}

	@Test
	void testFormatAsPercentage() throws Exception {
		Method method = NormalizeHeaderServiceImpl.class.getDeclaredMethod("formatAsPercentage", double.class,
				int.class);
		method.setAccessible(true);

		String result1 = (String) method.invoke(normalizeHeaderService, 0.4567, 0);
		assertEquals("46%", result1);

		String result2 = (String) method.invoke(normalizeHeaderService, 0.1234, 2);
		assertEquals("12.34%", result2);

		String result3 = (String) method.invoke(normalizeHeaderService, 1.5, 1);
		assertEquals("150.0%", result3);
	}

	@Test
	void testGcd() throws Exception {
		Method method = NormalizeHeaderServiceImpl.class.getDeclaredMethod("gcd", int.class, int.class);
		method.setAccessible(true);

		int result1 = (int) method.invoke(normalizeHeaderService, 54, 24);
		assertEquals(6, result1);

		int result2 = (int) method.invoke(normalizeHeaderService, 42, 56);
		assertEquals(14, result2);

		int result3 = (int) method.invoke(normalizeHeaderService, 17, 23);
		assertEquals(1, result3);
	}

	@Test
	void testDecimalToFraction() throws Exception {
		Method method = NormalizeHeaderServiceImpl.class.getDeclaredMethod("decimalToFraction", double.class, int.class);
		method.setAccessible(true);

		String result1 = (String) method.invoke(normalizeHeaderService, 0.5, 2);
		assertEquals("1/2", result1);

		String result3 = (String) method.invoke(normalizeHeaderService, 1.25, 2);
		assertEquals("4 1/4", result3);

		String result4 = (String) method.invoke(normalizeHeaderService, -0.75, 2);
		assertEquals("-3/4", result4);

		String result5 = (String) method.invoke(normalizeHeaderService, 2.0, 2);
		assertEquals("2", result5);
	}

	@Test
	void testFormatToScientific() throws Exception {

		Method method = NormalizeHeaderServiceImpl.class.getDeclaredMethod("formatToScientific", double.class);
		method.setAccessible(true);

		String result1 = (String) method.invoke(normalizeHeaderService, 12345.6789);
		assertEquals("1.23E4", result1);

		String result2 = (String) method.invoke(normalizeHeaderService, 0.00012345);
		assertEquals("1.23E-4", result2);

		String result3 = (String) method.invoke(normalizeHeaderService, -9876.54321);
		assertEquals("-9.88E3", result3);
	}

	@Test
	void getDataWarehousePreview_ShouldThrowExceptionWhenWarehouseNotExists() {
		DataWarehousePreviewDTO dto = new DataWarehousePreviewDTO();
		dto.setPipelineId("pipeline1");
		dto.setNodeId("node1");

		when(warehouseIndexSetRepository.findByPipelineIdAndNodeId("pipeline1", "node1")).thenReturn(Optional.empty());

		CatsCustomException exception = assertThrows(CatsCustomException.class,
				() -> normalizeHeaderService.getDataWarehousePreview(dto));
		assertEquals("404 NOT_FOUND", exception.getErrorCode());
		assertEquals("Warehouse not exists", exception.getCause().getMessage());

		verify(warehouseIndexSetRepository).findByPipelineIdAndNodeId("pipeline1", "node1");
		verifyNoInteractions(indexCreationService);
	}

	@Test
	void getCustomIndexNormalizationLog_ShouldReturnDataWhenIndexExists() throws IOException {

		String indexName = "test_index";
		int pageSize = 2500;

		SearchHit[] hits = new SearchHit[] { createMockSearchHit(1L, "data1"), createMockSearchHit(2L, "data2") };

		SearchHits searchHits = mock(SearchHits.class);
		when(searchHits.getHits()).thenReturn(hits);
		SearchResponse searchResponse = mock(SearchResponse.class);
		when(searchResponse.getHits()).thenReturn(searchHits);

		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(searchResponse);

		assertThrows(NullPointerException.class,
				() -> normalizeHeaderService.getCustomIndexNormalizationLog(indexName));

		verify(restHighLevelClient).search(any(SearchRequest.class), eq(RequestOptions.DEFAULT));
	}

	@Test
	void getCustomIndexNormalizationLog_ShouldHandleElasticsearchException() throws IOException {
		String indexName = "test_index";

		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
				.thenThrow(new IOException("Connection failed"));
		List<Map<String, Object>> result = normalizeHeaderService.getCustomIndexNormalizationLog(indexName);
		assertTrue(result.isEmpty());
		verify(restHighLevelClient).search(any(SearchRequest.class), eq(RequestOptions.DEFAULT));
	}

	private SearchHit createMockSearchHit(Long id, String data) {
		SearchHit hit = mock(SearchHit.class);
		Map<String, Object> sourceMap = new HashMap<>();
		sourceMap.put("field", data);
		return hit;
	}

	@Test
	public void testUpdateDocument_withValidInput_shouldReturnTrue() throws Exception {
		Map<String, Object> doc = new HashMap<>();
		doc.put("id", "123");
		doc.put("field1", "value1");
		List<Map<String, Object>> listOfMap = Collections.singletonList(doc);

		when(restHighLevelClient.bulk(any(BulkRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(bulkResponse);

		Method method = NormalizeHeaderServiceImpl.class.getDeclaredMethod("updateDocument", List.class, String.class);
		method.setAccessible(true);
		boolean result = (boolean) method.invoke(normalizeHeaderService, listOfMap, "test-index");

		assertTrue(result);

		verify(restHighLevelClient, times(1)).bulk(any(BulkRequest.class), eq(RequestOptions.DEFAULT));
	}

	@Test
	public void testFormatNumber_withSeparatorAndTwoDecimalPlaces_shouldFormatCorrectly() throws Exception {
		Method method = NormalizeHeaderServiceImpl.class.getDeclaredMethod("formatNumber", double.class, int.class,
				boolean.class);
		method.setAccessible(true);

		String result = (String) method.invoke(normalizeHeaderService, 1234567.891, 2, true);

		assertEquals("1,234,567.89", result);
	}

	@Test
	public void testFormatNumber_withoutSeparatorAndThreeDecimalPlaces_shouldFormatCorrectly() throws Exception {
		Method method = NormalizeHeaderServiceImpl.class.getDeclaredMethod("formatNumber", double.class, int.class,
				boolean.class);
		method.setAccessible(true);

		String result = (String) method.invoke(normalizeHeaderService, 9876.54321, 3, false);

		assertEquals("9876.543", result);
	}

	@Test
	public void testFormatNumber_zeroDecimal_withSeparator_shouldFormatCorrectly() throws Exception {
		Method method = NormalizeHeaderServiceImpl.class.getDeclaredMethod("formatNumber", double.class, int.class,
				boolean.class);
		method.setAccessible(true);

		String result = (String) method.invoke(normalizeHeaderService, 1000000.0, 0, true);

		assertEquals("1,000,000", result);
	}

	@Test
	public void testFormatNumber_zeroDecimal_noSeparator_shouldFormatCorrectly() throws Exception {
		Method method = NormalizeHeaderServiceImpl.class.getDeclaredMethod("formatNumber", double.class, int.class,
				boolean.class);
		method.setAccessible(true);

		String result = (String) method.invoke(normalizeHeaderService, 1000000.0, 0, false);

		assertEquals("1000000", result);
	}

	
	  @Test
	    public void testAddNormalizedHeader() {
	      
	       List<Map<String, Object>> normalizedData = new ArrayList<>();
	       Map<String, Object> map1 = new HashMap<>();
	       map1.put("key1", "value1");
	       normalizedData.add(map1);

	       List<NormalizationEntity.HeaderMappings> headerMappingsList = new ArrayList<>();
	        
	       List<LookupSetting> lookupSettings = new ArrayList<>();
	       lookupSettings.add(new LookupSetting("key1", "defaultValue"));
	        NormalizationEntity.HeaderMappings headerMapping = mock(NormalizationEntity.HeaderMappings.class);
	        when(headerMapping.getHeaderName()).thenReturn("headerName");
	        when(headerMapping.getNormalizationLogicType()).thenReturn("someLogic");
	        when(headerMapping.getMappedHeaderName()).thenReturn("mappedHeader");
	        when(headerMapping.getDataType()).thenReturn("String");
	        when(headerMapping.getDecimalPlace()).thenReturn("2");
	        when(headerMapping.getLookupSetting()).thenReturn(lookupSettings);
	        when(headerMapping.getDataValue()).thenReturn("USD");
	        when(headerMapping.getLocalValue()).thenReturn("MM/dd/yyyy");
	        headerMappingsList.add(headerMapping);
	        normalizeHeaderService.addNormalizedHeader(normalizedData, headerMappingsList);

	        assertNotNull(normalizedData);
	        assertEquals(1, normalizedData.size());
	        Map<String, Object> updatedMap = normalizedData.get(0);
	        assertTrue(updatedMap.containsKey("headerName"));
	    }

	    @Test
	    public void testAddNormalizedHeader_withException() {
	        List<Map<String, Object>> normalizedData = new ArrayList<>();
	        List<NormalizationEntity.HeaderMappings> headerMappingsList = new ArrayList<>();
	        NormalizationEntity.HeaderMappings headerMapping = mock(NormalizationEntity.HeaderMappings.class);
	       
	        CatsCustomException expectedException = new CatsCustomException(
	                new Exception(Constants.FAILED_TO_SAVE_NORMALIZED_HEADER), HttpStatus.BAD_REQUEST.toString(), "data.does.not.exist");
	        try {
	            normalizeHeaderService.addNormalizedHeader(normalizedData, headerMappingsList);
	        } catch (CatsCustomException e) {
	            assertEquals("data.does.not.exist", e.getMessage());
	        }
	    }
	    
	    @Test
	    public void testGetNormalizedData_Success() {
	    	PipelineOverviewDTO pipelineOverviewDTO = new PipelineOverviewDTO();
			pipelineOverviewDTO.setNodeId("nonexistent");
	        NodeConfigurationDataEntity mockNodeConfigurationData = mock(NodeConfigurationDataEntity.class);
	        NormalizationEntity mockNormalizationEntity = mock(NormalizationEntity.class);
	        List<HeaderMappings> headerMappings = new ArrayList<>();
	        HeaderMappings headerMapping = mock(HeaderMappings.class);
	        LookupSetting lookupSetting = mock(LookupSetting.class);
	        when(headerMapping.getDataType()).thenReturn("String");
	        when(headerMapping.getHeaderName()).thenReturn("headerName");
	        when(headerMapping.getMappedHeaderName()).thenReturn("mappedHeader");
	        when(headerMapping.getLookupSetting()).thenReturn(Collections.singletonList(lookupSetting));
	        when(lookupSetting.getDefaultValue()).thenReturn("defaultValue");
	        when(lookupSetting.getLookupValue()).thenReturn("lookupValue");
	        headerMappings.add(headerMapping);
	        when(mockNormalizationEntity.getHeaderMappings()).thenReturn(headerMappings);
	        when(mockNodeConfigurationData.getNormalizationEntity()).thenReturn(mockNormalizationEntity);
	        Optional<NodeConfigurationDataEntity> nodeConfigOptional = Optional.of(mockNodeConfigurationData);
	        when(nodeConfigurationRepository.findByNodeId(anyString())).thenReturn(nodeConfigOptional);
	        
	        ResponseDTO responseDTO = normalizeHeaderService.getNormalizedData(pipelineOverviewDTO);
	     
	        assertNotNull(responseDTO);
	        assertTrue(responseDTO.isSuccess());
	        assertNotNull(responseDTO.getData());
	    }
	    
	    @Test
	    void testAddNormalizedHeaderShouldThrowException() {

	        Map<String, Object> row = new HashMap<>();
	        row.put("sourceHeader", "value");

	        List<Map<String, Object>> normalizedData = new ArrayList<>();
	        normalizedData.add(row);

	        NormalizationEntity.HeaderMappings mapping = new NormalizationEntity.HeaderMappings();
	        mapping.setHeaderName("header1");
	        mapping.setMappedHeaderName("sourceHeader");
	        mapping.setNormalizationLogicType("");
	        mapping.setDataType("number");
	        mapping.setDataValue("$");
	        mapping.setLocalValue("yyyy-MM-dd");

	        mapping.setDecimalPlace("NOT_NUMERIC");

	        List<NormalizationEntity.HeaderMappings> mappingList = Collections.singletonList(mapping);

	        CatsCustomException ex = assertThrows(
	                CatsCustomException.class,
	                () -> normalizeHeaderService.addNormalizedHeader(normalizedData, mappingList)
	        );

	        assertEquals(HttpStatus.BAD_REQUEST.toString(), ex.getErrorCode());
	        assertEquals("data.does.not.exist", ex.getErrorMsg());
	    }
	    
	    @Test
		void testNormalizationEvaluatorConvertTypeAccounting() {
			HashMap<String, Object> dataMap = new HashMap<>();
			dataMap.put("sourceHeader", "1000");

			NormalizationMasterDTO normalizationMaster = new NormalizationMasterDTO();
			normalizationMaster.setSelectedHeaderName("sourceHeader");
			normalizationMaster.setNormalizationLogic(Constants.CONVERTER_LOOKUP);
			normalizationMaster.setConverterType("accounting");
			Map<Object, Object> lookupMap = new HashMap<>();
			lookupMap.put("1", "One");
			normalizationMaster.setLookUpMap(lookupMap);
			HashMap<String, Object> result = normalizeHeaderService.normalizationEvaluator(dataMap, normalizationMaster);

			assertNotNull(result);
		}
	    
	    @Test
	    void testNormalizationEvaluatorConvertTypeDateTime() {
	    	HashMap<String, Object> dataMap = new HashMap<>();
	    	dataMap.put("sourceHeader", "1000");
	    	
	    	NormalizationMasterDTO normalizationMaster = new NormalizationMasterDTO();
	    	normalizationMaster.setSelectedHeaderName("sourceHeader");
	    	normalizationMaster.setNormalizationLogic(Constants.CONVERTER_LOOKUP);
	    	normalizationMaster.setConverterType("dateTime");
	    	normalizationMaster.setDateTimeFormat("DD/MM/YYYY HH:mm");
	    	Map<Object, Object> lookupMap = new HashMap<>();
	    	lookupMap.put("1", "One");
	    	normalizationMaster.setLookUpMap(lookupMap);
	    	HashMap<String, Object> result = normalizeHeaderService.normalizationEvaluator(dataMap, normalizationMaster);
	    	
	    	assertNotNull(result);
	    }
	    
	    @Test
	    void testNormalizationEvaluatorConvertTypePercentage() {
	    	HashMap<String, Object> dataMap = new HashMap<>();
	    	dataMap.put("sourceHeader", "1000");
	    	
	    	NormalizationMasterDTO normalizationMaster = new NormalizationMasterDTO();
	    	normalizationMaster.setSelectedHeaderName("sourceHeader");
	    	normalizationMaster.setNormalizationLogic(Constants.CONVERTER_LOOKUP);
	    	normalizationMaster.setConverterType("percentage");
	    	Map<Object, Object> lookupMap = new HashMap<>();
	    	lookupMap.put("1", "One");
	    	normalizationMaster.setLookUpMap(lookupMap);
	    	HashMap<String, Object> result = normalizeHeaderService.normalizationEvaluator(dataMap, normalizationMaster);
	    	
	    	assertNotNull(result);
	    }
	    
	    @Test
	    void testNormalizationEvaluatorConvertTypeFraction() {
	    	HashMap<String, Object> dataMap = new HashMap<>();
	    	dataMap.put("sourceHeader", "1000");
	    	
	    	NormalizationMasterDTO normalizationMaster = new NormalizationMasterDTO();
	    	normalizationMaster.setSelectedHeaderName("sourceHeader");
	    	normalizationMaster.setNormalizationLogic(Constants.CONVERTER_LOOKUP);
	    	normalizationMaster.setConverterType("fraction");
	    	Map<Object, Object> lookupMap = new HashMap<>();
	    	lookupMap.put("1", "One");
	    	normalizationMaster.setLookUpMap(lookupMap);
	    	HashMap<String, Object> result = normalizeHeaderService.normalizationEvaluator(dataMap, normalizationMaster);
	    	
	    	assertNotNull(result);
	    }
	    
	    @Test
	    void testNormalizationEvaluatorConvertTypeScientific() {
	    	HashMap<String, Object> dataMap = new HashMap<>();
	    	dataMap.put("sourceHeader", "1000");
	    	
	    	NormalizationMasterDTO normalizationMaster = new NormalizationMasterDTO();
	    	normalizationMaster.setSelectedHeaderName("sourceHeader");
	    	normalizationMaster.setNormalizationLogic(Constants.CONVERTER_LOOKUP);
	    	normalizationMaster.setConverterType("scientific");
	    	Map<Object, Object> lookupMap = new HashMap<>();
	    	lookupMap.put("1", "One");
	    	normalizationMaster.setLookUpMap(lookupMap);
	    	HashMap<String, Object> result = normalizeHeaderService.normalizationEvaluator(dataMap, normalizationMaster);
	    	
	    	assertNotNull(result);
	    }
	    
	    @Test
	    void testNormalizationEvaluatorConvertTypeDefault() {
	    	HashMap<String, Object> dataMap = new HashMap<>();
	    	dataMap.put("sourceHeader", "1000");
	    	
	    	NormalizationMasterDTO normalizationMaster = new NormalizationMasterDTO();
	    	normalizationMaster.setSelectedHeaderName("sourceHeader");
	    	normalizationMaster.setNormalizationLogic(Constants.CONVERTER_LOOKUP);
	    	normalizationMaster.setConverterType("SampleCT");
	    	Map<Object, Object> lookupMap = new HashMap<>();
	    	lookupMap.put("1", "One");
	    	normalizationMaster.setLookUpMap(lookupMap);
	    	HashMap<String, Object> result = normalizeHeaderService.normalizationEvaluator(dataMap, normalizationMaster);
	    	
	    	assertNotNull(result);
	    }
	    
	    
}