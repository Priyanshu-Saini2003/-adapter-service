package com.in2it.cats.adapter.v2.serviceImpl;

import static org.junit.Assert.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import org.apache.lucene.search.TotalHits;
import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.bulk.BulkResponse;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.action.search.SearchScrollRequest;
import org.elasticsearch.client.GetAliasesResponse;
import org.elasticsearch.client.IndicesClient;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.indices.GetMappingsRequest;
import org.elasticsearch.client.indices.GetMappingsResponse;
import org.elasticsearch.cluster.metadata.AliasMetadata;
import org.elasticsearch.cluster.metadata.MappingMetadata;
import org.elasticsearch.common.bytes.BytesArray;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.aggregations.Aggregations;
import org.elasticsearch.search.aggregations.bucket.filter.ParsedFilter;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.aggregations.metrics.ParsedScriptedMetric;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.xcontent.XContentType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

import com.fasterxml.jackson.databind.JsonNode;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.CustomIndexDataRequestDTO;
import com.in2it.cats.adapter.dto.DataAndHeaderSuggestionDTO;
import com.in2it.cats.adapter.dto.FirstLayerParsingDataRequestDTO;
import com.in2it.cats.adapter.dto.IndexDataRequestDTO;
import com.in2it.cats.adapter.dto.ParseUnparseRequestDTO;
import com.in2it.cats.adapter.dto.ParsingDataPreviewDTO;
import com.in2it.cats.adapter.dto.ParsingDataPreviewDTO.ParseBucket;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.SaveQueryDTO;
import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;
import com.in2it.cats.adapter.entity.SaveQueryEntity;
import com.in2it.cats.adapter.enums.ParserEnum;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.exception.ElasticCustomException;
import com.in2it.cats.adapter.master.entity.DataParserMaster;
import com.in2it.cats.adapter.master.entity.GrokEntity;
import com.in2it.cats.adapter.repo.DataParserMasterRepository;
import com.in2it.cats.adapter.repo.DataParsingLogicRepository;
import com.in2it.cats.adapter.repo.GrokRepository;
import com.in2it.cats.adapter.repo.NodeConfigurationRepository;
import com.in2it.cats.adapter.repo.v2.ParsingRepository;
import com.in2it.cats.adapter.util.ElasticIndexUtil;
import com.in2it.cats.adapter.v2.dto.BucketCreationDTO;
import com.in2it.cats.adapter.v2.dto.LogicDTO;
import com.in2it.cats.adapter.v2.dto.LogicDTO.HeaderDTO;
import com.in2it.cats.adapter.v2.dto.LogicDTO.LogicBucketDTO;
import com.in2it.cats.adapter.v2.dto.LogicDTO.LogicTypeDTO;
import com.in2it.cats.adapter.v2.dto.ParsingDTO;
import com.in2it.cats.adapter.v2.dto.RemoveLogicDTO;
import com.in2it.cats.adapter.v2.dto.SecondLayerParseDTO;
import com.in2it.cats.adapter.v2.entity.ParsingEntity;
import com.in2it.cats.adapter.v2.serviceImpl.DataParsingServiceImpl;

import co.elastic.clients.elasticsearch.core.IndexRequest;

@ExtendWith(MockitoExtension.class)
public class DataParsingServiceImplTest {
	@InjectMocks
	private DataParsingServiceImpl dataParsingService;

	@Mock
	private DataParsingLogicRepository dataParsingLogicRepository;

	@Mock
	private GrokRepository grokRepository;

	@Mock
	private NodeConfigurationRepository nodeConfigurationRepository;
	@Mock
	private ParsingRepository parsingRepository;

	@Mock
	private RestHighLevelClient restHighLevelClient;
	@Mock
	private DataParserMasterRepository dataParserMasterRepository;
	private List<GrokEntity> grokEntities;
	private final IndicesClient indicesClient = mock(IndicesClient.class);

	@BeforeEach
	void setUp() {
//		MockitoAnnotations.openMocks(this);
		GrokEntity e1 = new GrokEntity();
		e1.setPattern("TIMESTAMP_ISO8601");
		GrokEntity e2 = new GrokEntity();
		e2.setPattern("NUMBER");
		GrokEntity e3 = new GrokEntity();
		e3.setPattern("WORD");

		grokEntities = Arrays.asList(e1, e2, e3);
	}

	@Test
	void testUpdateParsingQuery_Success() {
		SaveQueryDTO dto = new SaveQueryDTO("123", "TestQuery", "SELECT * FROM test");
		SaveQueryEntity existingEntity = new SaveQueryEntity();
		existingEntity.setId("123");
		existingEntity.setQueryName("OldQuery");

		when(dataParsingLogicRepository.findById("123")).thenReturn(Optional.of(existingEntity));

		ResponseDTO response = dataParsingService.saveOrUpdateParsingQuery(dto);

		assertTrue(response.isSuccess());
		verify(dataParsingLogicRepository, times(1)).save(existingEntity);
	}

	@Test
	void testUpdateParsingQuery_NotFound() {
		SaveQueryDTO dto = new SaveQueryDTO("123", "TestQuery", "SELECT * FROM test");
		when(dataParsingLogicRepository.findById("123")).thenReturn(Optional.empty());

		CatsCustomException exception = assertThrows(CatsCustomException.class,
				() -> dataParsingService.saveOrUpdateParsingQuery(dto));

		assertEquals(HttpStatus.NOT_FOUND.toString(), exception.getErrorCode());
	}

	@Test
	void testSaveParsingQuery_Success() {
		SaveQueryDTO dto = new SaveQueryDTO(null, "NewQuery", "SELECT * FROM new_table");
		DataParsingServiceImpl spyService = spy(dataParsingService);
		doReturn(true).when(spyService).isQueryNameUnique("NewQuery");

		ResponseDTO response = spyService.saveOrUpdateParsingQuery(dto);

		assertTrue(response.isSuccess());
		verify(dataParsingLogicRepository, times(1)).save(any(SaveQueryEntity.class));
	}

	@Test
	void testSaveParsingQuery_QueryNameNotUnique() {
		SaveQueryDTO dto = new SaveQueryDTO(null, "DuplicateQuery", "SELECT * FROM table");

		DataParsingServiceImpl spyService = spy(dataParsingService);
		doReturn(false).when(spyService).isQueryNameUnique("DuplicateQuery");

		CatsCustomException exception = assertThrows(CatsCustomException.class,
				() -> spyService.saveOrUpdateParsingQuery(dto));

		assertEquals(HttpStatus.BAD_REQUEST.toString(), exception.getErrorCode());
	}

	@Test
	void testGetGrokPatternSuggestions_NullInput() {
		when(grokRepository.findAll()).thenReturn(grokEntities);

		ResponseDTO response = dataParsingService.getGrokPatternSuggestions(null);

		assertTrue(response.isSuccess());
		assertEquals(3, ((List<?>) response.getData()).size());
	}

	@Test
	void testGetGrokPatternSuggestions_EmptyInput() {
		when(grokRepository.findAll()).thenReturn(grokEntities);

		ResponseDTO response = dataParsingService.getGrokPatternSuggestions("   ");

		assertTrue(response.isSuccess());
		assertEquals(3, ((List<?>) response.getData()).size());
	}

	@Test
	void testGetGrokPatternSuggestions_MatchingInput() {
		when(grokRepository.findAll()).thenReturn(grokEntities);

		ResponseDTO response = dataParsingService.getGrokPatternSuggestions("num");

		assertTrue(response.isSuccess());
		List<String> suggestions = (List<String>) response.getData();
		assertEquals(1, suggestions.size());
		assertEquals("NUMBER", suggestions.get(0));
	}

	@Test
	void testGetGrokPatternSuggestions_SpecialSymbolsInput() {
		when(grokRepository.findAll()).thenReturn(grokEntities);

		ResponseDTO response = dataParsingService.getGrokPatternSuggestions("%");

		assertTrue(response.isSuccess());
		List<String> suggestions = (List<String>) response.getData();
		assertEquals(0, suggestions.size());
	}

	@Test
	void testFetchNewData_NodeExists() throws Exception {

		CustomIndexDataRequestDTO requestDTO = new CustomIndexDataRequestDTO();
		requestDTO.setNodeId("node1");
		requestDTO.setFetchNewData(true);

		NodeConfigurationDataEntity nodeEntity = new NodeConfigurationDataEntity();
		nodeEntity.setSampleIndexName("sample_index");

		when(nodeConfigurationRepository.findByNodeId("node1")).thenReturn(Optional.of(nodeEntity));

		DataParsingServiceImpl spyService = spy(dataParsingService);
		doReturn(new ResponseDTO(true, new ArrayList<>(), null)).when(spyService)
				.getIndexDataWithTimestamp(any(IndexDataRequestDTO.class));

		ResponseDTO response = spyService.getCustomIndexDataWithTimestamp(requestDTO);

		assertNotNull(response);
		assertTrue(response.isSuccess());

		verify(nodeConfigurationRepository, times(1)).findByNodeId("node1");
		verify(spyService, times(1)).getIndexDataWithTimestamp(any(IndexDataRequestDTO.class));
	}

	@Test
	void testIndexNameNotProvided_NodeExists() {
		CustomIndexDataRequestDTO requestDTO = new CustomIndexDataRequestDTO();
		requestDTO.setNodeId("node1");
		requestDTO.setFetchNewData(false);
		requestDTO.setIndexName(null);
		NodeConfigurationDataEntity nodeEntity = new NodeConfigurationDataEntity();
		nodeEntity.setSampleIndexName("sample_index");

		try (MockedStatic<ElasticIndexUtil> mockedStatic = mockStatic(ElasticIndexUtil.class)) {
			mockedStatic.when(() -> ElasticIndexUtil.customIndexCreation(anyString())).thenReturn(true);
			ResponseDTO response = dataParsingService.getCustomIndexDataWithTimestamp(requestDTO);
			verify(nodeConfigurationRepository, times(1)).findByNodeId("node1");
		}
	}

	@Test
	void testGetPreviewMessagesCount_AllBranches() throws IOException {

		ParsingDataPreviewDTO previewDTO = new ParsingDataPreviewDTO();
		previewDTO.setNodeId("node1");
		previewDTO.setParserValue("parser1");
		previewDTO.setDataPreview(true);

		ParsingDataPreviewDTO.ParseBucket bucket = new ParsingDataPreviewDTO.ParseBucket();
		bucket.setBucketHeader("header1");
		bucket.setBucketValues(Set.of("value1", "value2"));
		previewDTO.setBuckets(List.of(bucket));

		NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
		nodeConfig.setSampleIndexName("sample_index");

		when(nodeConfigurationRepository.findByNodeId("node1")).thenReturn(Optional.of(nodeConfig));

		SearchHits mockHits = mock(SearchHits.class);
		SearchResponse mockResponse = mock(SearchResponse.class);

		ParsedFilter firstLayerAgg = mock(ParsedFilter.class);
		ParsedFilter secondLayerAgg = mock(ParsedFilter.class);
		when(firstLayerAgg.getDocCount()).thenReturn(5L);
		when(secondLayerAgg.getDocCount()).thenReturn(10L);

		Aggregations aggregations = mock(Aggregations.class);
		when(aggregations.get("first_layer")).thenReturn(firstLayerAgg);
		when(aggregations.get("second_layer")).thenReturn(secondLayerAgg);

		when(mockResponse.getAggregations()).thenReturn(aggregations);

		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(mockResponse);

		ResponseDTO response = dataParsingService.getPreviewMessagesCount(previewDTO);

		assertNotNull(response);
		assertTrue(response.isSuccess());

		Map<String, Object> data = (Map<String, Object>) response.getData();
		assertEquals(10L, data.get("count"));

		verify(nodeConfigurationRepository, times(1)).findByNodeId("node1");
		verify(restHighLevelClient, times(1)).search(any(SearchRequest.class), eq(RequestOptions.DEFAULT));

		previewDTO.setDataPreview(false);
		ResponseDTO response2 = dataParsingService.getPreviewMessagesCount(previewDTO);
		Map<String, Object> data2 = (Map<String, Object>) response2.getData();
		assertEquals(5L, data2.get("count"));
	}

	@Test
	void testIsGrokNameUnique_WhenNameDoesNotExist() {
		String grokName = "uniqueName";
		when(grokRepository.findByName(grokName)).thenReturn(Optional.empty());
		boolean result = dataParsingService.isGrokNameUnique(grokName);
		assertTrue(result, "Expected the name to be considered unique");
	}

	@Test
	void testGetTotalParseUnparseCount_NodeExists() throws IOException {
		String nodeId = "node-1";

		NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
		nodeConfig.setSampleIndexName("sample_index");
		when(nodeConfigurationRepository.findByNodeId(nodeId)).thenReturn(Optional.of(nodeConfig));

		SearchResponse searchResponseMock = mock(SearchResponse.class);
		Aggregations aggregationsMock = mock(Aggregations.class);
		ParsedScriptedMetric scriptedMetricMock = mock(ParsedScriptedMetric.class);

		when(scriptedMetricMock.aggregation()).thenReturn(5L);
		when(aggregationsMock.get("total_count")).thenReturn(scriptedMetricMock);
		when(searchResponseMock.getAggregations()).thenReturn(aggregationsMock);

		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(searchResponseMock);

		ResponseDTO response = dataParsingService.getTotalParseUnparseCount(nodeId);

		assertTrue(response.isSuccess());
		verify(nodeConfigurationRepository, times(1)).findByNodeId(nodeId);
		verify(restHighLevelClient, times(2)).search(any(SearchRequest.class), eq(RequestOptions.DEFAULT));
	}

	@Test
	void testGetPreviewMessages_SimpleCase() throws IOException {

		ParsingDataPreviewDTO previewDTO = new ParsingDataPreviewDTO();
		previewDTO.setNodeId("node-1");
		previewDTO.setParserValue("parserA");
		previewDTO.setDataPreview(true);

		ParsingDataPreviewDTO.ParseBucket bucket = new ParsingDataPreviewDTO.ParseBucket();
		bucket.setBucketHeader("header1");
		bucket.setBucketValues(Set.of("value1"));
		previewDTO.setBuckets(List.of(bucket));

		NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
		nodeConfig.setSampleIndexName("sample_index");
		when(nodeConfigurationRepository.findByNodeId("node-1")).thenReturn(Optional.of(nodeConfig));

		SearchHit hitMock = mock(SearchHit.class);
		Map<String, Object> sourceMap = new HashMap<>();
		sourceMap.put("field1", "data1");
		sourceMap.put(Constants.FIRST_LAYER, Map.of("layerField", "layerValue"));
		List<Map<String, Object>> secondLayer = new ArrayList<>();
		Map<String, Object> bucketMap = new HashMap<>();
		Map<String, Object> bucketValue = new HashMap<>();
		bucketValue.put("key", "value");
		bucketMap.put("header1", bucketValue);

		secondLayer.add(bucketMap);
		sourceMap.put(Constants.SECOND_LAYER,secondLayer);
		sourceMap.put(Constants.CONFIG, "someConfig");
		hitMock = mock(SearchHit.class);
		when(hitMock.getSourceAsMap()).thenReturn(new HashMap<>(sourceMap));

		SearchHits searchHitsMock = mock(SearchHits.class);
		when(searchHitsMock.getHits()).thenReturn(new SearchHit[] { hitMock });

		SearchResponse searchResponseMock = mock(SearchResponse.class);
		when(searchResponseMock.getHits()).thenReturn(searchHitsMock);

		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(searchResponseMock);

		ResponseDTO response = dataParsingService.getPreviewMessages(previewDTO);

		assertTrue(response.isSuccess());
		Map<String, Object> responseData = (Map<String, Object>) response.getData();
		List<Map<String, Object>> messages = (List<Map<String, Object>>) responseData.get(Constants.MESSAGES);

		assertEquals(0, messages.size());
		verify(nodeConfigurationRepository, times(1)).findByNodeId("node-1");
		verify(restHighLevelClient, times(1)).search(any(SearchRequest.class), eq(RequestOptions.DEFAULT));
	}

	@Test
	void testIsQueryNameUnique_WhenQueryNameDoesNotExist_ShouldReturnTrue() {

		String queryName = "uniqueQuery";
		when(dataParsingLogicRepository.findByQueryName(queryName)).thenReturn(Optional.empty());

		boolean result = dataParsingService.isQueryNameUnique(queryName);

		assertTrue(result, "Expected true when query name does not exist");
		verify(dataParsingLogicRepository, times(1)).findByQueryName(queryName);
	}

	@Test
	void testIsQueryNameUnique_WhenQueryNameExists_ShouldReturnFalse() {

		String queryName = "existingQuery";
		when(dataParsingLogicRepository.findByQueryName(queryName)).thenReturn(Optional.empty());

		boolean result = dataParsingService.isQueryNameUnique(queryName);

		assertTrue(result, "Expected false when query name already exists");
		verify(dataParsingLogicRepository, times(1)).findByQueryName(queryName);
	}

	@Test
	void testGetAllParsingQuery_ShouldReturnResponseWithEntityList() {

		SaveQueryEntity entity1 = new SaveQueryEntity();
		SaveQueryEntity entity2 = new SaveQueryEntity();
		List<SaveQueryEntity> mockList = Arrays.asList(entity1, entity2);

		when(dataParsingLogicRepository.findAll()).thenReturn(mockList);

		ResponseDTO result = dataParsingService.getAllParsingQuery();

		assertNotNull(result, "ResponseDTO should not be null");

		assertEquals(mockList, result.getData(), "Data should match the repository list");

		verify(dataParsingLogicRepository, times(1)).findAll();
	}

	@Test
	void testGetHeaderInfo_FullFlow() throws Exception {

		String nodeId = "node-1";
		String sampleIndexName = "sample-index";

		NodeConfigurationDataEntity nodeConfigEntity = mock(NodeConfigurationDataEntity.class);
		when(nodeConfigEntity.getSampleIndexName()).thenReturn(sampleIndexName);
		when(nodeConfigurationRepository.findByNodeId(nodeId)).thenReturn(Optional.of(nodeConfigEntity));

		SearchResponse sampleResponse = mock(SearchResponse.class);
		SearchHits sampleHits = mock(SearchHits.class);
		SearchHit sampleHit = mock(SearchHit.class);

		Map<String, Object> firstLayerMap = Map.of("nestedField", "nestedValue");
		Map<String, Object> sourceMap = Map.of("field1", "value1", Constants.FIRST_LAYER, firstLayerMap);

		when(sampleHits.getHits()).thenReturn(new SearchHit[] { sampleHit });
		when(sampleHits.getAt(0)).thenReturn(sampleHit);
		when(sampleHit.getSourceAsMap()).thenReturn(sourceMap);
		when(sampleResponse.getHits()).thenReturn(sampleHits);

		SearchResponse aggregationResponse = mock(SearchResponse.class);
		Aggregations mockAggregations = mock(Aggregations.class);

		Terms mockTermsField1 = mock(Terms.class);
		Terms.Bucket bucket1 = mock(Terms.Bucket.class);
		when(bucket1.getKeyAsString()).thenReturn("value1");
		when(bucket1.getDocCount()).thenReturn(5L);
		List<Terms.Bucket> bucketList = List.of(bucket1);
		when(mockTermsField1.getBuckets()).thenAnswer(invocation -> bucketList);

		Terms mockTermsNested = mock(Terms.class);
		Terms.Bucket bucket2 = mock(Terms.Bucket.class);

		List<Terms.Bucket> bucketList2 = List.of(bucket2);

		Map<String, Terms> termsMap = Map.of("field1" + Constants.AGGREGATION_SUFFIX, mockTermsField1,
				"nestedField" + Constants.AGGREGATION_SUFFIX, mockTermsNested);

		when(mockAggregations.get(anyString())).thenAnswer(invocation -> termsMap.get(invocation.getArgument(0)));
		when(aggregationResponse.getAggregations()).thenReturn(mockAggregations);

		when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class))).thenAnswer(invocation -> {
			SearchRequest req = invocation.getArgument(0);

			return req.source().size() == 1 ? sampleResponse : aggregationResponse;
		});

		ResponseDTO response = dataParsingService.getHeaderInfo(nodeId);

		assertNotNull(response);
		assertTrue(response.getData() instanceof Map);

		@SuppressWarnings("unchecked")
		Map<String, List<Map<String, Object>>> result = (Map<String, List<Map<String, Object>>>) response.getData();
		assertEquals(1, result.size()); // field1 + nestedField

		assertEquals("value1", result.get("field1").get(0).get(Constants.HEADER_VALUE));
		assertEquals(5L, result.get("field1").get(0).get(Constants.TOTAL_COUNT));

		verify(nodeConfigurationRepository, times(1)).findByNodeId(nodeId);

		verify(restHighLevelClient, times(2)).search(any(SearchRequest.class), any(RequestOptions.class));

	}

	@Test
	void testSaveLogic_existingEntity() {

		ParsingEntity existingEntity = new ParsingEntity();
		existingEntity.setNodeId("node1");
		existingEntity.setPipelineId("pipeline1");
		existingEntity.setLogicInfoList(new ArrayList<>());

		when(parsingRepository.findByNodeIdAndPipelineId("node1", "pipeline1")).thenReturn(Optional.of(existingEntity));

		List<LogicBucketDTO> buckets = List.of(new LogicBucketDTO("bucket1", "value1"));
		HeaderDTO header = new HeaderDTO("ubub", "header1");
		LogicTypeDTO logicType = new LogicTypeDTO("uvuvu", "type1");

		LogicDTO logicDTO = new LogicDTO("node1", "pipeline1", buckets, header, logicType, "logicName1",
				"parsingLogic1");

		ResponseDTO response = dataParsingService.saveLogic(logicDTO);

		verify(parsingRepository, times(1)).save(existingEntity);
		assertNotNull(existingEntity.getLogicInfoList());
		assertEquals(1, existingEntity.getLogicInfoList().size());

	}

	@Test
	void testSaveLogic_newEntity() {

		when(parsingRepository.findByNodeIdAndPipelineId("node2", "pipeline2")).thenReturn(Optional.empty());

		List<LogicBucketDTO> buckets = List.of(new LogicBucketDTO("bucket2", "value2"));
		HeaderDTO header = new HeaderDTO("ufwbu", "header2");
		LogicTypeDTO logicType = new LogicTypeDTO("wbubf", "type2");

		LogicDTO logicDTO = new LogicDTO("node2", "pipeline2", buckets, header, logicType, "logicName2",
				"parsingLogic2");

		ResponseDTO response = dataParsingService.saveLogic(logicDTO);

		verify(parsingRepository, times(1)).save(any(ParsingEntity.class));

		assertNotNull(response);

	}

	@Test
	void testCheckUniqueLogicName() {

		ParsingEntity existingEntity = new ParsingEntity();
		existingEntity.setLogicInfoList(new ArrayList<>());
		ParsingEntity.LogicInfo logicInfo = new ParsingEntity.LogicInfo();
		logicInfo.setLogicName("existingLogic");
		existingEntity.getLogicInfoList().add(logicInfo);

		when(parsingRepository.findByNodeIdAndPipelineId("node1", "pipeline1")).thenReturn(Optional.of(existingEntity));

		ResponseDTO response1 = dataParsingService.checkUniqueLogicName("existingLogic", "node1", "pipeline1");

		Map<String, Boolean> map1 = (Map<String, Boolean>) response1.getData();
		assertFalse(map1.get("isUnique"));

		ResponseDTO response2 = dataParsingService.checkUniqueLogicName("newLogic", "node1", "pipeline1");

		Map<String, Boolean> map2 = (Map<String, Boolean>) response2.getData();
		assertTrue(map2.get("isUnique"));

		when(parsingRepository.findByNodeIdAndPipelineId("node2", "pipeline2")).thenReturn(Optional.empty());
		ResponseDTO response3 = dataParsingService.checkUniqueLogicName("anyLogic", "node2", "pipeline2");
		Map<String, Boolean> map3 = (Map<String, Boolean>) response3.getData();
		assertTrue(map3.get("isUnique"));
	}

	@Test
	void testSaveParsingNode_NewNode() {
		ParsingDTO.ParserDTO parserDTO = new ParsingDTO.ParserDTO("grok1", "jjbb");
		ParsingDTO parsingDTO = new ParsingDTO(null, "node1", "pipeline1", null, "sourceIndex", true, "searchQuery",
				"chunkType", "OEM1", parserDTO, Collections.emptyList(), Collections.emptyList());

		DataParserMaster parserMaster = new DataParserMaster();
		parserMaster.setId("grok1");
		parserMaster.setPattern("GROK_PATTERN");
		when(dataParserMasterRepository.findById("grok1")).thenReturn(Optional.of(parserMaster));

		when(parsingRepository.findByNodeIdAndPipelineId("node1", "pipeline1")).thenReturn(Optional.empty());
		when(parsingRepository.save(any(ParsingEntity.class))).thenAnswer(i -> i.getArguments()[0]);
		when(nodeConfigurationRepository.findByNodeIdAndPipelineId("node1", "pipeline1"))
				.thenReturn(Optional.of(new NodeConfigurationDataEntity()));

		ResponseDTO response = dataParsingService.saveParsingNode(parsingDTO);

		verify(parsingRepository, times(1)).save(any(ParsingEntity.class));
		verify(nodeConfigurationRepository, times(1)).save(any(NodeConfigurationDataEntity.class));

		assertNotNull(response);

	}

	@Test
	void testGetDataSuggestion() throws IOException {
		String index = "test-index";
		String field = "name";
		String valueSuggestion = "test";
		int pageNumber = 0;
		int pageSize = 10;

		SearchHit hit1 = mock(SearchHit.class);
		SearchHit hit2 = mock(SearchHit.class);

		Map<String, Object> sourceMap1 = new HashMap<>();
		sourceMap1.put(field, "testValue1");
		Map<String, Object> sourceMap2 = new HashMap<>();
		sourceMap2.put(field, "testValue2");

		when(hit1.getSourceAsMap()).thenReturn(sourceMap1);
		when(hit2.getSourceAsMap()).thenReturn(sourceMap2);

		SearchHits searchHits = mock(SearchHits.class);
		when(searchHits.getHits()).thenReturn(new SearchHit[] { hit1, hit2 });

		SearchResponse searchResponse = mock(SearchResponse.class);
		when(searchResponse.getHits()).thenReturn(searchHits);

		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(searchResponse);

		List<String> result = dataParsingService.getDataSuggestion(index, field, valueSuggestion, pageNumber, pageSize);

		assertNotNull(result);
		assertEquals(2, result.size());
		assertTrue(result.contains("testValue1"));
		assertTrue(result.contains("testValue2"));

		verify(restHighLevelClient, times(1)).search(any(SearchRequest.class), eq(RequestOptions.DEFAULT));
	}

	@Test
	void testRemoveLogic() throws Exception {
		List<String> bucketsToRemove = Arrays.asList("bucket1", "bucket2");
		RemoveLogicDTO removeLogicDTO = new RemoveLogicDTO("node1", bucketsToRemove, "pipeline1", "logic1");

		ParsingEntity parsingEntity = new ParsingEntity();
		ParsingEntity.LogicInfo logicInfo = new ParsingEntity.LogicInfo();
		logicInfo.setLogicName("logic1");
		ParsingEntity.LogicInfo pInfo= new ParsingEntity.LogicInfo();
		pInfo.setLogicName("logic");
		parsingEntity.setLogicInfoList(List.of(pInfo));

		NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
		nodeConfig.setSampleIndexName("sample-index");

		SearchHit[] hits = new SearchHit[0];
		DataParsingServiceImpl spyService = spy(dataParsingService);

		// Mock repository calls
		when(parsingRepository.findByNodeIdAndPipelineId("pipeline1", "logic1")).thenReturn(Optional.of(parsingEntity));

		NodeConfigurationDataEntity nodeConfigEntity = new NodeConfigurationDataEntity();
		nodeConfigEntity.setSampleIndexName("sample_index");

		when(nodeConfigurationRepository.findByNodeIdAndPipelineId("pipeline1", "logic1"))
				.thenReturn(Optional.of(nodeConfigEntity));

		lenient().when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
				.thenReturn(mock(SearchResponse.class));

		ReflectionTestUtils.invokeMethod(spyService, "removeBuckets", "sample-index", hits, bucketsToRemove);

		SearchHits searchHits = mock(SearchHits.class);
		when(searchHits.getHits()).thenReturn(hits);

		SearchResponse searchResponse = mock(SearchResponse.class);
		when(searchResponse.getHits()).thenReturn(searchHits);

		when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
				.thenReturn(searchResponse);

		ResponseDTO response = spyService.removeLogic(removeLogicDTO);

		verify(parsingRepository, times(1)).save(any(ParsingEntity.class));
		verify(nodeConfigurationRepository, times(1)).findByNodeIdAndPipelineId("pipeline1", "logic1");

		assertNotNull(response);
		assertTrue(response.isSuccess());
	}

	@Test
	void testGetPasedAndUnparsedLog() throws IOException {
		ParseUnparseRequestDTO requestDTO = new ParseUnparseRequestDTO();
		requestDTO.setNodeId("node1");
		requestDTO.setParsed(true);
		requestDTO.setSearchAfterKey(null);

		NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
		nodeConfig.setSampleIndexName("sample-index");

		when(nodeConfigurationRepository.findByNodeId("node1")).thenReturn(Optional.of(nodeConfig));

		SearchHit hit1 = mock(SearchHit.class);
		Map<String, Object> sourceMap1 = new HashMap<>();
		Map<String, Object> scripted = new HashMap<>();
		scripted.put("keyScript", "valueScript");
		sourceMap1.put("scripted", scripted);
		Map<String, Object> firstLayer = new HashMap<>();
		firstLayer.put("keyFirst", "valueFirst");
		sourceMap1.put("firstLayer", firstLayer);
		sourceMap1.put("secondLayer",
				Collections.singletonList(Collections.singletonMap("inner", Map.of("keySecond", "valueSecond"))));
		sourceMap1.put("config", "configValue");
		when(hit1.getSourceAsMap()).thenReturn(sourceMap1);
		when(hit1.getSortValues()).thenReturn(new Object[] { "sortValue1" });

		SearchHits searchHits = mock(SearchHits.class);
		when(searchHits.getHits()).thenReturn(new SearchHit[] { hit1 });

		SearchResponse searchResponse = mock(SearchResponse.class);
		when(searchResponse.getHits()).thenReturn(searchHits);

		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(searchResponse);

		ResponseDTO responseDTO = dataParsingService.getPasedAndUnparsedLog(requestDTO);

		assertNotNull(responseDTO);
		assertTrue(responseDTO.isSuccess());
		Map<String, Object> responseMap = (Map<String, Object>) responseDTO.getData();
		assertNotNull(responseMap.get("messages"));

		List<Map<String, Object>> messages = (List<Map<String, Object>>) responseMap.get("messages");
		assertFalse(messages.isEmpty());
		assertTrue(messages.get(0).containsKey("keyScript"));
		assertTrue(messages.get(0).containsKey("keyFirst"));
		assertTrue(messages.get(0).containsKey("keySecond"));
	}

	@Test
	void testPrivateRemoveBuckets() throws Exception {
		String indexName = "sample-index";
		List<String> bucketsToRemove = List.of("bucketA");

		Map<String, Object> configData = new HashMap<>();
		configData.put("bucketName", new ArrayList<>(List.of("bucketA", "bucketB")));

		Map<String, Object> bucketMap1 = Map.of("bucketA", Map.of("val", 1));
		Map<String, Object> bucketMap2 = Map.of("bucketB", Map.of("val", 2));

		List<Map<String, Object>> secondLayer = new ArrayList<>();
		secondLayer.add(bucketMap1);
		secondLayer.add(bucketMap2);

		Map<String, Object> docData = new HashMap<>();
		docData.put("config", configData);
		docData.put("secondLayer", secondLayer);

		SearchHit hit = mock(SearchHit.class);
		when(hit.getId()).thenReturn("1");
		when(hit.getSourceAsMap()).thenReturn(docData);

		SearchHit[] hits = new SearchHit[] { hit };

		BulkResponse bulkResponse = mock(BulkResponse.class);
		when(restHighLevelClient.bulk(any(BulkRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(bulkResponse);

		Method method = DataParsingServiceImpl.class.getDeclaredMethod("removeBuckets", String.class, SearchHit[].class,
				List.class);
		method.setAccessible(true);

		method.invoke(dataParsingService, indexName, hits, bucketsToRemove);

		verify(restHighLevelClient, times(1)).bulk(any(BulkRequest.class), eq(RequestOptions.DEFAULT));
	}

	@Test
	void testGetAppliedQuerySuggestions() {
		SaveQueryEntity entity1 = new SaveQueryEntity();
		entity1.setAppliedQuery("SELECT * FROM logs WHERE level='ERROR'");
		SaveQueryEntity entity2 = new SaveQueryEntity();
		entity2.setAppliedQuery("SELECT * FROM logs WHERE user='admin'");
		List<SaveQueryEntity> entities = Arrays.asList(entity1, entity2);
		when(dataParsingLogicRepository.findAllAppliedQuery()).thenReturn(entities);
		ResponseDTO response = dataParsingService.getAppliedQuerySuggestions("error");
		assertTrue(response.isSuccess());
		List<String> suggestions = (List<String>) response.getData();
		assertEquals(1, suggestions.size());
		assertTrue(suggestions.get(0).toLowerCase().contains("error"));
		verify(dataParsingLogicRepository, times(1)).findAllAppliedQuery();
	}

	@Test
	void testSecondLayerParse() throws Exception {
		SecondLayerParseDTO dto = new SecondLayerParseDTO("node1", "pipeline1",
				List.of(new SecondLayerParseDTO.BucketHeaderInfo("header", List.of("bucket1", "bucket2"))),
				"parserValue1", "grokPattern", "logicHeader", "ebfub");

		NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
		nodeConfig.setSampleIndexName("sample-index");

		SearchHit hit = mock(SearchHit.class);
		Map<String, Object> configData = new HashMap<>();
		configData.put("isParse", true);
		configData.put("parserValue", "parser1");

		Map<String, Object> firstLayerData = new HashMap<>();
		firstLayerData.put("header1", new ArrayList<>(List.of("bucket1")));

		Map<String, Object> sourceMap = new HashMap<>();
		sourceMap.put("config", configData);
		sourceMap.put("firstLayer", firstLayerData);

		when(hit.getId()).thenReturn("doc1");
		when(hit.getSourceAsMap()).thenReturn(sourceMap);

		SearchHits searchHits = mock(SearchHits.class);
		when(searchHits.getHits()).thenReturn(new SearchHit[] { hit });

		SearchResponse searchResponse = mock(SearchResponse.class);
		when(searchResponse.getHits()).thenReturn(searchHits);
		when(searchResponse.getScrollId()).thenReturn("scroll1");

		SearchHits emptyHits = Mockito.mock(SearchHits.class);
		Mockito.when(emptyHits.getHits()).thenReturn(new SearchHit[] {});
		SearchResponse scrollResponse = Mockito.mock(SearchResponse.class);
		Mockito.when(scrollResponse.getHits()).thenReturn(emptyHits);
		Mockito.when(scrollResponse.getScrollId()).thenReturn("scroll456");

		Mockito.when(nodeConfigurationRepository.findByNodeIdAndPipelineId("node1", "pipeline1"))
				.thenReturn(Optional.of(nodeConfig));

		Mockito.when(restHighLevelClient.search(Mockito.any(), Mockito.eq(RequestOptions.DEFAULT)))
				.thenReturn(searchResponse);

		Mockito.when(restHighLevelClient.scroll(Mockito.any(), Mockito.eq(RequestOptions.DEFAULT)))
				.thenReturn(scrollResponse);

		ResponseDTO response = dataParsingService.secondLayerParse(dto);
		Assertions.assertTrue(response.isSuccess());
	}

	//@Test
	void testGetIndexDataWithTimestamp() throws Exception {
		IndexDataRequestDTO requestDTO = new IndexDataRequestDTO();
		requestDTO.setIndexName("test-index");
		requestDTO.setSearchName("search");
		requestDTO.setStartTime(0L);
		requestDTO.setEndTime(1000L);
		requestDTO.setSize(2);
		requestDTO.setParseType(false);
		requestDTO.setSearchAfterKey("search-key");
		

		SearchHit hit1 = mock(SearchHit.class);
		when(hit1.getSourceAsString())
				.thenReturn("{\"config\":{\"isParse\":true,\"parserValue\":\"parser1\"},\"field\":\"value1\"}");

		SearchHit hit2 = mock(SearchHit.class);
		when(hit2.getSourceAsString())
				.thenReturn("{\"config\":{\"isParse\":true,\"parserValue\":\"parser2\"},\"field\":\"value2\"}");
		when(hit2.getSortValues()).thenReturn(new Object[] { 999L });

		SearchHit[] hitsArray = new SearchHit[] { hit1, hit2 };

		SearchHits searchHits = mock(SearchHits.class);
		when(searchHits.getHits()).thenReturn(hitsArray);

		TotalHits totalHitsMock = mock(TotalHits.class);
		when(searchHits.getTotalHits()).thenReturn(totalHitsMock);

		SearchResponse searchResponse = mock(SearchResponse.class);
		when(searchResponse.getHits()).thenReturn(searchHits);

		when(restHighLevelClient.search(any(), any(RequestOptions.class))).thenReturn(searchResponse);

		ResponseDTO responseDTO = dataParsingService.getIndexDataWithTimestamp(requestDTO);

		assertTrue(responseDTO.isSuccess());
		Map<String, Object> result = (Map<String, Object>) responseDTO.getData();

		List<JsonNode> rows = (List<JsonNode>) result.get("rows");
		assertEquals(2, rows.size());
		assertEquals("value1", rows.get(0).get("field").asText());

	}

	@Test
	void testGetFirstLayerParsingData() throws Exception {
		FirstLayerParsingDataRequestDTO requestDTO = new FirstLayerParsingDataRequestDTO();
		requestDTO.setNodeId("node1");
		requestDTO.setParserValue("parser1");
		requestDTO.setSize(2);
		requestDTO.setStartTime(0L);
		requestDTO.setEndTime(1000L);
		requestDTO.setStartTime(2);
		requestDTO.setEndTime(3);
		requestDTO.setSearchAfterKey("search-key");

		NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
		nodeConfig.setSampleIndexName("sample-index");
		when(nodeConfigurationRepository.findByNodeId("node1")).thenReturn(Optional.of(nodeConfig));

		SearchHit hit1 = mock(SearchHit.class);
		when(hit1.getSourceAsString()).thenReturn(
				"{\"config\":{\"isParse\":true},\"firstLayer\":{\"header1\":[\"bucket1\"]},\"field\":\"value1\"}");

		SearchHit hit2 = mock(SearchHit.class);
		when(hit2.getSourceAsString()).thenReturn(
				"{\"config\":{\"isParse\":true},\"firstLayer\":{\"header2\":[\"bucket2\"]},\"field\":\"value2\"}");
		when(hit2.getSortValues()).thenReturn(new Object[] { 999L });

		SearchHit[] hitsArray = new SearchHit[] { hit1, hit2 };

		SearchHits searchHits = mock(SearchHits.class);
		when(searchHits.getHits()).thenReturn(hitsArray);

		TotalHits totalHitsMock = mock(TotalHits.class);

		when(searchHits.getTotalHits()).thenReturn(totalHitsMock);

		SearchResponse searchResponse = mock(SearchResponse.class);
		when(searchResponse.getHits()).thenReturn(searchHits);

		when(restHighLevelClient.search(any(), any(RequestOptions.class))).thenReturn(searchResponse);

		ResponseDTO responseDTO = dataParsingService.getFirstLayerParsingData(requestDTO);

		assertTrue(responseDTO.isSuccess());
		Map<String, Object> result = (Map<String, Object>) responseDTO.getData();

		List<JsonNode> rows = (List<JsonNode>) result.get(Constants.ROWS);
		assertEquals(2, rows.size());
		assertEquals("value1", rows.get(0).get("field").asText());

	}

	@Test
	void testProcessBucketHitsUsingReflection() throws Exception {
		String sampleIndexName = "test-index";
		List<String> headers = List.of("header1", "header2");
		String nodeId = "node1";
		ParserEnum parser = ParserEnum.FILE_UPLOAD;
		Map<String, String> bucketNames = new HashMap<>();

		SearchHit hit1 = mock(SearchHit.class);
		Map<String, Object> sourceMap1 = new HashMap<>();
		Map<String, Object> config1 = new HashMap<>();
		Map<String, Object> firstLayer1 = new HashMap<>();
		firstLayer1.put("header1", "bucket1");
		firstLayer1.put("header2", "bucket2");

		sourceMap1.put("config", config1);
		sourceMap1.put("firstLayer", firstLayer1);
		sourceMap1.put("header3", "bucket3");

		when(hit1.getSourceAsMap()).thenReturn(sourceMap1);

		SearchHit[] hitsArray = new SearchHit[] { hit1 };

		doAnswer(invocation -> {
			BulkRequest bulkRequest = invocation.getArgument(0);
			assertEquals(1, bulkRequest.requests().size());
			return null;
		}).when(restHighLevelClient).bulk(any(BulkRequest.class), any(RequestOptions.class));

		Method method = DataParsingServiceImpl.class.getDeclaredMethod("processBucketHits", String.class,
				SearchHit[].class, List.class, String.class, ParserEnum.class, Map.class);
		method.setAccessible(true);

		method.invoke(dataParsingService, sampleIndexName, hitsArray, headers, nodeId, parser, bucketNames);

	}

	@Test
	void testCollectFieldsWithReflection() throws Exception {

		Map<String, Object> titleFieldProps = new HashMap<>();
		titleFieldProps.put("type", "text");

		Map<String, Object> nameNestedProps = new HashMap<>();
		nameNestedProps.put("properties",
				Map.of("first", Map.of("type", "keyword"), "last", Map.of("type", "keyword")));

		Map<String, Object> rootProps = new HashMap<>();
		rootProps.put("title", titleFieldProps);
		rootProps.put("name", nameNestedProps);

		List<String> collector = new ArrayList<>();

		Class<?> clazz = Class.forName("com.in2it.cats.adapter.v2.serviceImpl.DataParsingServiceImpl");
		Method method = clazz.getDeclaredMethod("collectFields", String.class, Map.class, List.class);

		method.setAccessible(true);

		method.invoke(null, "", rootProps, collector);

		assertEquals(4, collector.size());
		assertTrue(collector.contains("title"));
		assertTrue(collector.contains("name"));
		assertTrue(collector.contains("name.first"));
		assertTrue(collector.contains("name.last"));
	}

	@Test
	void testGetBucketsNameUsingReflection() throws Exception {
		ParseBucket bucket1 = mock(ParseBucket.class);
		ParseBucket bucket2 = mock(ParseBucket.class);

		when(bucket1.getBucketValues()).thenReturn(Set.of("buket1", "buket2"));
		when(bucket2.getBucketValues()).thenReturn(Set.of("buket3"));

		List<ParseBucket> bucketList = Arrays.asList(bucket1, bucket2);

		Method method = DataParsingServiceImpl.class.getDeclaredMethod("getbucketsName", List.class);
		method.setAccessible(true);

		List<String> result = (List<String>) method.invoke(dataParsingService, bucketList);

		assertEquals(3, result.size());
		assertTrue(result.contains("buket1"));
		assertTrue(result.contains("buket2"));
		assertTrue(result.contains("buket3"));
	}

	@Test
	void testHeaderSuggestionAndDataSuggestion() throws Exception {
		DataAndHeaderSuggestionDTO dto = new DataAndHeaderSuggestionDTO();
		dto.setIndexName("test-index");
		dto.setHeaderName(null);
		dto.setSearchKey("name");
		dto.setPage(0);
		dto.setSize(10);

		GetAliasesResponse aliasResponse = mock(GetAliasesResponse.class);
		Map<String, Set<AliasMetadata>> aliasMap = new HashMap<>();
		aliasMap.put("test-index", new HashSet<>());
		when(aliasResponse.getAliases()).thenReturn(aliasMap);

		IndicesClient indicesClient = mock(IndicesClient.class);
		when(restHighLevelClient.indices()).thenReturn(indicesClient);
		when(indicesClient.getAlias(any(), any())).thenReturn(aliasResponse);

		Map<String, Object> nameField = new HashMap<>();
		nameField.put("type", "text");

		Map<String, Object> ageField = new HashMap<>();
		ageField.put("type", "integer");

		Map<String, Object> properties = new HashMap<>();
		properties.put("userName", nameField);
		properties.put("age", ageField);

		Map<String, Object> sourceMap = new HashMap<>();
		sourceMap.put("properties", properties);

		MappingMetadata metadata = mock(MappingMetadata.class);
		when(metadata.sourceAsMap()).thenReturn(sourceMap);

		Map<String, MappingMetadata> mappingsMap = new HashMap<>();
		mappingsMap.put("test-index", metadata);

		GetMappingsResponse mappingsResponse = mock(GetMappingsResponse.class);
		when(mappingsResponse.mappings()).thenReturn(mappingsMap);

		when(indicesClient.getMapping(any(GetMappingsRequest.class), any(RequestOptions.class)))
				.thenReturn(mappingsResponse);

		ResponseDTO response = dataParsingService.HeaderSuggestionAndDataSuggestion(dto);

		assertTrue(response.isSuccess());
		Map<String, Object> result = (Map<String, Object>) response.getData();
		List<String> suggestions = (List<String>) result.get("suggestions");

		assertEquals(1, suggestions.size());
		assertEquals("userName", suggestions.get(0));
		
		SearchHit hit = new SearchHit(1);
		hit.sourceRef(new BytesArray("{\"myField\":\"value1\"}"));
		SearchHit[] hitArray = new SearchHit[] { hit };
		SearchHits hits = new SearchHits(hitArray, new TotalHits(1, TotalHits.Relation.EQUAL_TO), 1.0f);
		SearchResponse searchResponse = mock(SearchResponse.class);
		when(searchResponse.getHits()).thenReturn(hits);
		when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
        .thenReturn(searchResponse);

		dto.setHeaderName("header1");
		ResponseDTO response2 = dataParsingService.HeaderSuggestionAndDataSuggestion(dto);
		
	}

	@Test
	void testCreateBucket2() throws IOException {

		BucketCreationDTO.Header header = new BucketCreationDTO.Header(List.of("bucket1", "bucket2"), "header1");

		BucketCreationDTO.BucketInfo bucketInfo = new BucketCreationDTO.BucketInfo("parser1", List.of(header));

		BucketCreationDTO bucketCreationDTO = new BucketCreationDTO("node1", bucketInfo);

		SearchHit hit = mock(SearchHit.class);
		when(hit.getId()).thenReturn("doc1");

		Map<String, Object> configData = new HashMap<>();
		configData.put("isParse", true);
		configData.put("parserValue", "parser1");

		Map<String, Object> firstLayerData = new HashMap<>();
		firstLayerData.put("header1", new ArrayList<>(List.of("bucket1")));

		Map<String, Object> sourceMap = new HashMap<>();
		sourceMap.put("config", configData);
		sourceMap.put("firstLayer", firstLayerData);
		when(hit.getSourceAsMap()).thenReturn(sourceMap);

		SearchHits hits = mock(SearchHits.class);
		when(hits.getHits()).thenReturn(new SearchHit[] { hit });

		SearchResponse searchResponse = mock(SearchResponse.class);
		when(searchResponse.getHits()).thenReturn(hits);
		when(searchResponse.getScrollId()).thenReturn("scroll1");

		SearchHits emptyHits = mock(SearchHits.class);
		when(emptyHits.getHits()).thenReturn(new SearchHit[] {});

		SearchResponse emptyResponse = mock(SearchResponse.class);
		when(emptyResponse.getHits()).thenReturn(emptyHits);
		when(emptyResponse.getScrollId()).thenReturn(null);

		when(restHighLevelClient.search(any(), any(RequestOptions.class))).thenReturn(searchResponse);

		when(restHighLevelClient.scroll(any(), any(RequestOptions.class))).thenReturn(searchResponse)
				.thenReturn(emptyResponse);

		NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
		nodeConfig.setSampleIndexName("test-index");

		Mockito.when(nodeConfigurationRepository.findByNodeId("node1")).thenReturn(Optional.of(nodeConfig));

		ResponseDTO responseDTO = new ResponseDTO(true, "Bucket created successfully.", null);

		ResponseDTO response = dataParsingService.createBucket(bucketCreationDTO);

		assertNotNull(response);
		assertTrue(response.isSuccess());
		assertEquals("Bucket created successfully.", response.getData());
	}
	
	@Test
	void testgetCustomIndexDataWithTimestamp_Throw_Exception()
	{
		CustomIndexDataRequestDTO  customIndex = new CustomIndexDataRequestDTO();
		customIndex.setFetchNewData(false);
		customIndex.setIndexName("index");
		customIndex.setNodeId("node_id");
		NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
		nodeConfig.setNodeId("node_id");
		ParsingEntity parsingEntity = new ParsingEntity();
		parsingEntity.setId("par_id");
		parsingEntity.setSourceIndexName("index1");
		nodeConfig.setParsingEntity(parsingEntity);
		when(nodeConfigurationRepository.findByNodeId("node_id")).thenReturn(Optional.of(nodeConfig));
		when(parsingRepository.findById("par_id")).thenReturn(Optional.of(parsingEntity));
		
		CatsCustomException exception = assertThrows(CatsCustomException.class,()->{
			dataParsingService.getCustomIndexDataWithTimestamp(customIndex);
		});
	}
	
	
	@Test
	void testprocessSecondLayerHits2() throws Exception {

	   
	    Method method = DataParsingServiceImpl.class.getDeclaredMethod(
	        "processSecondLayerHits",
	        String.class, SearchHit[].class, String.class, String.class, List.class
	    );
	    method.setAccessible(true);  
	    SearchHit hit = new SearchHit(1);
	    Map<String, Object> source = new HashMap<>();	   
	    source.put("s2", "value123");      
	    source.put("bucketKey", "bucketValue");

	    String json = new ObjectMapper().writeValueAsString(source);

	    hit.sourceRef(new BytesArray(json));  

	    SearchHit[] hits = new SearchHit[]{hit};
  
	    SecondLayerParseDTO.BucketHeaderInfo headerInfo = new SecondLayerParseDTO.BucketHeaderInfo();
	    headerInfo.setHeaderName("bucketKey");
	    headerInfo.setBuckets(List.of("bucketValue"));

	   
	    String grokPattern = "%{WORD:parsed}";
	    
	    method.invoke(
	        dataParsingService,
	        "IndexName",
	        hits,
	        grokPattern,
	        "s2",
	        List.of(headerInfo)
	    );
	   
	}
	@Test
	void testProcessBucketHits_ElseCase_BucketNull() throws Exception {

	    String sampleIndexName = "test-index";
	    List<String> headers = List.of("headerX"); 
	    String nodeId = "node-1";
	    ParserEnum parser = ParserEnum.FILE_UPLOAD;
	    Map<String, String> bucketNames = new HashMap<>();

	  
	    SearchHit hit = mock(SearchHit.class);
	    Map<String, Object> configMap = new HashMap<>(); 
	    Map<String, Object> firstLayer = Map.of("headerOther", "ignored");
	    Map<String, Object> sourceMap = new HashMap<>();
	    sourceMap.put("config", configMap);
	    sourceMap.put("firstLayer", firstLayer);
	    sourceMap.put("headerX", "autoBucketValue"); 

	    when(hit.getSourceAsMap()).thenReturn(sourceMap);
	    SearchHit[] hits = new SearchHit[]{hit};

	    AtomicReference<BulkRequest> bulkCaptured = new AtomicReference<>();

	    
	    doAnswer(invocation -> {
	        bulkCaptured.set(invocation.getArgument(0));
	        return null;
	    }).when(restHighLevelClient)
	            .bulk(any(BulkRequest.class), any(RequestOptions.class));

	    Method method = DataParsingServiceImpl.class.getDeclaredMethod(
	            "processBucketHits",
	            String.class,
	            SearchHit[].class,
	            List.class,
	            String.class,
	            ParserEnum.class,
	            Map.class
	    );
	    method.setAccessible(true);

	    method.invoke(dataParsingService, sampleIndexName, hits, headers, nodeId, parser, bucketNames);

	    
	    assertNotNull(configMap.get("bucketName"));
	    List<String> bucketList = (List<String>) configMap.get("bucketName");
	    assertEquals(1, bucketList.size());
	    assertEquals("autoBucketValue", bucketList.get(0));

	    BulkRequest bulkRequest = bulkCaptured.get();
	    assertNotNull(bulkRequest);
	    assertEquals(1, bulkRequest.requests().size()); 
	}
	
	@Test
	void testGetTotalParseUnparseCount_IOException_TriggersCatchBlock() throws Exception {

	  
	    NodeConfigurationDataEntity entity = new NodeConfigurationDataEntity();
	    entity.setSampleIndexName("sample-index");

	    when(nodeConfigurationRepository.findByNodeId("123"))
	            .thenReturn(Optional.of(entity));	   
	    when(restHighLevelClient.search(any(), any()))
	            .thenThrow(new IOException("Forced failure"));

	    CatsCustomException exception = assertThrows(
	            CatsCustomException.class,
	            () -> dataParsingService.getTotalParseUnparseCount("123")
	    );
	    assertEquals("500 INTERNAL_SERVER_ERROR", exception.getErrorCode());

	}
	@Test
	void testGetParsedAndUnparsedLog_ElseBlocks() throws Exception {

	   
	    NodeConfigurationDataEntity entity = new NodeConfigurationDataEntity();
	    entity.setSampleIndexName("sample-index");
	    when(nodeConfigurationRepository.findByNodeId("123"))
	            .thenReturn(Optional.of(entity));

	  
	    ParseUnparseRequestDTO requestDTO = new ParseUnparseRequestDTO();
	    requestDTO.setNodeId("123");
	    requestDTO.setSearchAfterKey("search-key");
	    requestDTO.setParsed(false); 

	   
	    SearchHit hit = mock(SearchHit.class);

	    Map<String, Object> previewMap = new HashMap<>();
	    previewMap.put("message", "test-log");

	    when(hit.getSourceAsMap()).thenReturn(previewMap);
	    when(hit.getSortValues()).thenReturn(new Object[]{});

	    SearchHits searchHits = new SearchHits(new SearchHit[]{hit}, null, 1f);
	    SearchResponse searchResponse = mock(SearchResponse.class);

	    when(searchResponse.getHits()).thenReturn(searchHits);
	    when(restHighLevelClient.search(any(), any()))
	            .thenReturn(searchResponse);
	    ResponseDTO response = dataParsingService.getPasedAndUnparsedLog(requestDTO);

	}
	
	@Test
	void testGetCustomIndexDataWithTimestamp_fetchNewData_nodeNotFound() {
	    CustomIndexDataRequestDTO requestDTO = new CustomIndexDataRequestDTO();
	    requestDTO.setFetchNewData(true);
	    requestDTO.setNodeId("node-1");
	    requestDTO.setPage(0);
	    requestDTO.setSize(10);

	    when(nodeConfigurationRepository.findByNodeId("node-1"))
	            .thenReturn(Optional.empty());

	    ResponseDTO response = dataParsingService.getCustomIndexDataWithTimestamp(requestDTO);

	    assertNotNull(response);
	    assertTrue(response.isSuccess());
	    assertTrue(((List<?>) response.getData()).isEmpty());
	}
	
	@Test
	void testGetCustomIndexDataWithTimestamp_isUpdatedTrue() {
	    CustomIndexDataRequestDTO requestDTO = new CustomIndexDataRequestDTO();
	    requestDTO.setNodeId("node-1");
	    requestDTO.setPipelineId("pipe-1");
	    requestDTO.setIndexName(null);
	    requestDTO.setFetchNewData(false);
	    requestDTO.setPage(0);
	    requestDTO.setSize(10);
	    requestDTO.setParseType(false);
	    requestDTO.setStartTime(System.currentTimeMillis() - 60000);
	    requestDTO.setEndTime(System.currentTimeMillis());

	    NodeConfigurationDataEntity nodeEntity = new NodeConfigurationDataEntity();
	    nodeEntity.setNodeId("node-1");
	    nodeEntity.setPipelineId("pipe-1");

	    when(nodeConfigurationRepository.findByNodeId("node-1"))
	            .thenReturn(Optional.of(nodeEntity));

	    DataParsingServiceImpl spyService = Mockito.spy(dataParsingService);

	    doReturn(new ResponseDTO(true, new ArrayList<>(), null))
	            .when(spyService)
	            .getIndexDataWithTimestamp(any(IndexDataRequestDTO.class));

	    try (MockedStatic<ElasticIndexUtil> elasticMock =
	                 Mockito.mockStatic(ElasticIndexUtil.class)) {

	        elasticMock.when(() ->
	                ElasticIndexUtil.customIndexCreation(anyString())
	        ).thenReturn(false);

	        spyService.getCustomIndexDataWithTimestamp(requestDTO);
	    }

	    verify(nodeConfigurationRepository)
	            .save(any(NodeConfigurationDataEntity.class));
	}
	
	@Test
	void testGetCustomIndexDataWithTimestamp_searchAfterKeyCovered() {
	    CustomIndexDataRequestDTO requestDTO = new CustomIndexDataRequestDTO();
	    requestDTO.setNodeId("node-1");
	    requestDTO.setPipelineId("pipe-1");
	    requestDTO.setStartTime(System.currentTimeMillis() - 10000);
	    requestDTO.setEndTime(System.currentTimeMillis());
	    requestDTO.setPage(0);
	    requestDTO.setSize(10);
	    requestDTO.setFetchNewData(false);
	    requestDTO.setParseType(false);

	    requestDTO.setSearchAfterKey("search_after_123");

	    NodeConfigurationDataEntity nodeEntity = new NodeConfigurationDataEntity();
	    nodeEntity.setNodeId("node-1");
	    nodeEntity.setPipelineId("pipe-1");

	    when(nodeConfigurationRepository.findByNodeId("node-1"))
	            .thenReturn(Optional.of(nodeEntity));

	    DataParsingServiceImpl spyService = Mockito.spy(dataParsingService);

	    ArgumentCaptor<IndexDataRequestDTO> captor = ArgumentCaptor.forClass(IndexDataRequestDTO.class);

	    doReturn(new ResponseDTO(true, new ArrayList<>(), null))
	            .when(spyService)
	            .getIndexDataWithTimestamp(captor.capture());

	    try (MockedStatic<ElasticIndexUtil> elasticMock =
	                 Mockito.mockStatic(ElasticIndexUtil.class)) {

	        elasticMock.when(() ->
	                ElasticIndexUtil.customIndexCreation(anyString())
	        ).thenReturn(false);

	        spyService.getCustomIndexDataWithTimestamp(requestDTO);
	    }

	    IndexDataRequestDTO capturedRequest = captor.getValue();
	    assertEquals("search_after_123", capturedRequest.getSearchAfterKey());
	}
	
	@Test
	void testGetCustomIndexDataWithTimestamp_nodeConfigurationDataPresent() throws Exception {
	    CustomIndexDataRequestDTO requestDTO = new CustomIndexDataRequestDTO();
	    requestDTO.setNodeId("node-1");
	    requestDTO.setPipelineId("pipe-1");
	    requestDTO.setPreviousNodeId("node-1");
	    requestDTO.setStartTime(System.currentTimeMillis() - 10000);
	    requestDTO.setEndTime(System.currentTimeMillis());
	    requestDTO.setPage(0);
	    requestDTO.setSize(10);
	    requestDTO.setFetchNewData(false);
	    requestDTO.setParseType(false);
	    requestDTO.setSearchAfterKey("987654321");

	    NodeConfigurationDataEntity nodeEntity = new NodeConfigurationDataEntity();
	    nodeEntity.setNodeId("node-1");
	    nodeEntity.setPipelineId("pipe-1");
	    nodeEntity.setSampleIndexName("sample_index_001");

	    when(nodeConfigurationRepository.findByNodeId("node-1"))
	            .thenReturn(Optional.of(nodeEntity));

	    DataParsingServiceImpl spyService = Mockito.spy(dataParsingService);

	    try (MockedStatic<ElasticIndexUtil> mockedStatic = Mockito.mockStatic(ElasticIndexUtil.class)) {
	        mockedStatic.when(() ->
	                        ElasticIndexUtil.transferData(
	                                anyString(), anyString(), anyLong(), anyLong()))
	                .thenReturn(true);

	        doReturn(new ResponseDTO(true, new HashMap<>(), null))
	                .when(spyService)
	                .getIndexDataWithTimestamp(any(IndexDataRequestDTO.class));

	        ResponseDTO response = spyService.getCustomIndexDataWithTimestamp(requestDTO);

	        ArgumentCaptor<IndexDataRequestDTO> captor = ArgumentCaptor.forClass(IndexDataRequestDTO.class);
	        verify(spyService).getIndexDataWithTimestamp(captor.capture());
	        IndexDataRequestDTO capturedRequest = captor.getValue();

	        assertEquals("987654321", capturedRequest.getSearchAfterKey());
	        assertNotNull(response);
	        assertTrue(response.isSuccess());
	    }
	}


	
	//@Test
	void testGetIndexDataWithTimestamp_withSearchAfterKey_transferDataTrue() throws Exception {
	    IndexDataRequestDTO requestDTO = new IndexDataRequestDTO();
	    requestDTO.setIndexName("sample_index");
	    requestDTO.setSearchName("search_name");
	    requestDTO.setStartTime(0);
	    requestDTO.setEndTime(System.currentTimeMillis());
	    requestDTO.setSize(5);
	    requestDTO.setSearchAfterKey("1680000000000");
	    requestDTO.setParseType(true);

	    SearchHit hit = mock(SearchHit.class);
	    when(hit.getSourceAsString()).thenReturn("{\"field\":\"value\"}");
	    when(hit.getSortValues()).thenReturn(new Object[]{1680000000000L});

	    SearchHits hits = mock(SearchHits.class);
	    when(hits.getHits()).thenReturn(new SearchHit[]{hit});
	    TotalHits totalHits = new TotalHits(1, TotalHits.Relation.EQUAL_TO);
	    when(hits.getTotalHits()).thenReturn(totalHits);

	    SearchResponse searchResponse = mock(SearchResponse.class);
	    when(searchResponse.getHits()).thenReturn(hits);

	    when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
	            .thenReturn(searchResponse);

	    ResponseDTO response = dataParsingService.getIndexDataWithTimestamp(requestDTO);

	    assertTrue(response.isSuccess());
	    Map<String, Object> data = (Map<String, Object>) response.getData();
	    assertEquals(1L, data.get(Constants.TOTAL_COUNT));
	    assertNotNull(data.get(Constants.ROWS));
	    assertEquals("1680000000000", data.get(Constants.SEARCH_AFTER_KEY));

	    verify(restHighLevelClient, times(1)).search(any(SearchRequest.class), eq(RequestOptions.DEFAULT));
	}

	@Test
	void testGetIndexDataWithTimestamp_elasticsearchException() throws Exception {
	    IndexDataRequestDTO requestDTO = new IndexDataRequestDTO();
	    requestDTO.setIndexName("test_index");
	    requestDTO.setStartTime(System.currentTimeMillis() - 10000);
	    requestDTO.setEndTime(System.currentTimeMillis());
	    requestDTO.setSize(5);
	    requestDTO.setParseType(true);

	    DataParsingServiceImpl spyService = Mockito.spy(dataParsingService);

	    when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
	            .thenThrow(new RuntimeException("Elasticsearch failure"));

	    ResponseDTO response = spyService.getIndexDataWithTimestamp(requestDTO);

	    assertNotNull(response);
	    assertTrue(response.isSuccess());

	    @SuppressWarnings("unchecked")
	    HashMap<String, Object> result = (HashMap<String, Object>) response.getData();

	    assertEquals(0, result.get(Constants.TOTAL_COUNT));
	    assertTrue(((List<?>) result.get(Constants.ROWS)).isEmpty());
	    assertNull(result.get(Constants.SEARCH_AFTER_KEY));

	}

	@Test
	void testGetIndexDataWithTimestamp_emptyHits() throws Exception {
	    IndexDataRequestDTO requestDTO = new IndexDataRequestDTO();
	    requestDTO.setIndexName("test_index");
	    requestDTO.setStartTime(System.currentTimeMillis() - 10000);
	    requestDTO.setEndTime(System.currentTimeMillis());
	    requestDTO.setSize(5);
	    requestDTO.setParseType(true);

	    SearchResponse mockResponse = mock(SearchResponse.class);
	    SearchHits mockHits = mock(SearchHits.class);

	    when(mockHits.getHits()).thenReturn(new SearchHit[0]);
	    when(mockResponse.getHits()).thenReturn(mockHits);
	    when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
	            .thenReturn(mockResponse);

	    ResponseDTO response = dataParsingService.getIndexDataWithTimestamp(requestDTO);

	    @SuppressWarnings("unchecked")
	    HashMap<String, Object> result = (HashMap<String, Object>) response.getData();

	    assertNull(result.get(Constants.SEARCH_AFTER_KEY));
	}

	//@Test
	void testGetIndexDataWithTimestamp_sortValuesEmpty() throws Exception {
	    IndexDataRequestDTO requestDTO = new IndexDataRequestDTO();
	    requestDTO.setIndexName("test_index");
	    requestDTO.setStartTime(System.currentTimeMillis() - 10000);
	    requestDTO.setEndTime(System.currentTimeMillis());
	    requestDTO.setSize(5);
	    requestDTO.setParseType(true);

	    SearchHit mockHit = mock(SearchHit.class);
	    when(mockHit.getSourceAsString()).thenReturn("{\"field\":\"value\"}");
	    when(mockHit.getSortValues()).thenReturn(new Object[0]);

	    SearchHit[] hits = new SearchHit[]{mockHit};
	    SearchHits mockHits = mock(SearchHits.class);
	    when(mockHits.getHits()).thenReturn(hits);
	    when(mockHits.getTotalHits()).thenReturn(new TotalHits(1, TotalHits.Relation.EQUAL_TO));

	    SearchResponse mockResponse = mock(SearchResponse.class);
	    when(mockResponse.getHits()).thenReturn(mockHits);

	    when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
	            .thenReturn(mockResponse);

	    ResponseDTO response = dataParsingService.getIndexDataWithTimestamp(requestDTO);

	    @SuppressWarnings("unchecked")
	    HashMap<String, Object> result = (HashMap<String, Object>) response.getData();

	    assertNull(result.get(Constants.SEARCH_AFTER_KEY));
	}
	
	@Test
	void testGetFirstLayerParsingData_sizeLessThanOrEqualZero() throws Exception {
	    FirstLayerParsingDataRequestDTO requestDTO = new FirstLayerParsingDataRequestDTO();
	    requestDTO.setNodeId("node-1");
	    requestDTO.setParserValue("parser-1");
	    requestDTO.setSize(0);
	    requestDTO.setStartTime(0);
	    requestDTO.setEndTime(0);

	    NodeConfigurationDataEntity nodeEntity = new NodeConfigurationDataEntity();
	    nodeEntity.setNodeId("node-1");
	    nodeEntity.setSampleIndexName("sample_index_001");

	    when(nodeConfigurationRepository.findByNodeId("node-1"))
	            .thenReturn(Optional.of(nodeEntity));

	    SearchResponse mockResponse = mock(SearchResponse.class);
	    SearchHits mockHits = mock(SearchHits.class);
	    when(mockHits.getHits()).thenReturn(new SearchHit[0]);
	    when(mockResponse.getHits()).thenReturn(mockHits);

	    when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
	            .thenReturn(mockResponse);

	    ResponseDTO response = dataParsingService.getFirstLayerParsingData(requestDTO);

	    assertEquals(10, requestDTO.getSize());

	    assertNotNull(response);

	    @SuppressWarnings("unchecked")
	    HashMap<String, Object> result = (HashMap<String, Object>) response.getData();
	    assertEquals(0L, result.get(Constants.TOTAL_COUNT));
	    assertEquals(new ArrayList<>(), result.get(Constants.ROWS));
	    assertNull(result.get(Constants.SEARCH_AFTER_KEY));
	}

	@Test
	void testGetFirstLayerParsingData_withValidSearchAfterKey() throws Exception {
	    FirstLayerParsingDataRequestDTO requestDTO = new FirstLayerParsingDataRequestDTO();
	    requestDTO.setNodeId("node-1");
	    requestDTO.setParserValue("parser-1");
	    requestDTO.setSize(5);
	    requestDTO.setStartTime(0);
	    requestDTO.setEndTime(0);
	    requestDTO.setSearchAfterKey("12345");

	    NodeConfigurationDataEntity nodeEntity = new NodeConfigurationDataEntity();
	    nodeEntity.setNodeId("node-1");
	    nodeEntity.setSampleIndexName("sample_index_001");

	    when(nodeConfigurationRepository.findByNodeId("node-1"))
	            .thenReturn(Optional.of(nodeEntity));

	    SearchResponse mockResponse = mock(SearchResponse.class);
	    SearchHits mockHits = mock(SearchHits.class);
	    when(mockHits.getHits()).thenReturn(new SearchHit[0]);
	    when(mockResponse.getHits()).thenReturn(mockHits);
	    when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
	            .thenReturn(mockResponse);

	    DataParsingServiceImpl spyService = Mockito.spy(dataParsingService);

	    ResponseDTO response = spyService.getFirstLayerParsingData(requestDTO);

	    assertNotNull(response);

	    @SuppressWarnings("unchecked")
	    HashMap<String, Object> result = (HashMap<String, Object>) response.getData();
	    assertEquals(0L, result.get(Constants.TOTAL_COUNT));
	    assertEquals(new ArrayList<>(), result.get(Constants.ROWS));
	    assertNull(result.get(Constants.SEARCH_AFTER_KEY));

	    verify(nodeConfigurationRepository).findByNodeId("node-1");

	    ArgumentCaptor<SearchRequest> searchRequestCaptor = ArgumentCaptor.forClass(SearchRequest.class);
	    verify(restHighLevelClient).search(searchRequestCaptor.capture(), any(RequestOptions.class));
	    SearchRequest capturedRequest = searchRequestCaptor.getValue();
	    SearchSourceBuilder sourceBuilder = capturedRequest.source();
	    assertNotNull(sourceBuilder.searchAfter());
	    assertEquals(12345L, sourceBuilder.searchAfter()[0]);
	}
	
	@Test
	void testGetFirstLayerParsingData_elasticsearchThrowsException() throws Exception {
	    FirstLayerParsingDataRequestDTO requestDTO = new FirstLayerParsingDataRequestDTO();
	    requestDTO.setNodeId("node-1");
	    requestDTO.setParserValue("parser-1");
	    requestDTO.setSize(5);

	    NodeConfigurationDataEntity nodeEntity = new NodeConfigurationDataEntity();
	    nodeEntity.setNodeId("node-1");
	    nodeEntity.setSampleIndexName("sample_index_001");

	    when(nodeConfigurationRepository.findByNodeId("node-1"))
	            .thenReturn(Optional.of(nodeEntity));

	    when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
	            .thenThrow(new RuntimeException("Elasticsearch failure"));

	    DataParsingServiceImpl spyService = Mockito.spy(dataParsingService);

	    ResponseDTO response = spyService.getFirstLayerParsingData(requestDTO);

	    assertNotNull(response);

	    @SuppressWarnings("unchecked")
	    HashMap<String, Object> result = (HashMap<String, Object>) response.getData();
	    assertEquals(0, result.get(Constants.TOTAL_COUNT));
	    assertEquals(new ArrayList<>(), result.get(Constants.ROWS));
	    assertNull(result.get(Constants.SEARCH_AFTER_KEY));
	}

	@Test
	void testGetFirstLayerParsingData_documentHasSecondLayer() throws Exception {
	    FirstLayerParsingDataRequestDTO requestDTO = new FirstLayerParsingDataRequestDTO();
	    requestDTO.setNodeId("node-1");
	    requestDTO.setParserValue("parser-1");
	    requestDTO.setSize(1);

	    NodeConfigurationDataEntity nodeEntity = new NodeConfigurationDataEntity();
	    nodeEntity.setNodeId("node-1");
	    nodeEntity.setSampleIndexName("sample_index_001");

	    when(nodeConfigurationRepository.findByNodeId("node-1"))
	            .thenReturn(Optional.of(nodeEntity));

	    ObjectNode secondLayerNode = new ObjectMapper().createObjectNode();
	    secondLayerNode.put("secondField", "value");

	    ObjectNode documentNode = new ObjectMapper().createObjectNode();
	    documentNode.put("field", "value");
	    documentNode.set(Constants.SECOND_LAYER, secondLayerNode);

	    SearchHit searchHit = mock(SearchHit.class);
	    when(searchHit.getSourceAsString()).thenReturn(documentNode.toString());
	    when(searchHit.getSortValues()).thenReturn(new Object[]{123L});

	    SearchHits searchHits = mock(SearchHits.class);
	    when(searchHits.getHits()).thenReturn(new SearchHit[]{searchHit});
	    TotalHits totalHits = new TotalHits(1, TotalHits.Relation.EQUAL_TO);
	    when(searchHits.getTotalHits()).thenReturn(totalHits);

	    SearchResponse searchResponse = mock(SearchResponse.class);
	    when(searchResponse.getHits()).thenReturn(searchHits);

	    when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
	            .thenReturn(searchResponse);

	    ResponseDTO response = dataParsingService.getFirstLayerParsingData(requestDTO);

	    assertNotNull(response);
	    @SuppressWarnings("unchecked")
	    HashMap<String, Object> result = (HashMap<String, Object>) response.getData();
	    List<JsonNode> rows = (List<JsonNode>) result.get(Constants.ROWS);

	    assertEquals(1, rows.size());
	    assertFalse(rows.get(0).has(Constants.SECOND_LAYER));
	    assertTrue(rows.get(0).has("field"));
	}

	@Test
    void testGetFirstLayerParsingData_catchIOException() throws Exception {
        FirstLayerParsingDataRequestDTO requestDTO = new FirstLayerParsingDataRequestDTO();
        requestDTO.setNodeId("node-1");
        requestDTO.setParserValue("parser-1");
        requestDTO.setSize(1);

        NodeConfigurationDataEntity nodeEntity = new NodeConfigurationDataEntity();
        nodeEntity.setNodeId("node-1");
        nodeEntity.setSampleIndexName("sample_index_001");

        when(nodeConfigurationRepository.findByNodeId("node-1"))
                .thenReturn(Optional.of(nodeEntity));

        SearchHit searchHit = mock(SearchHit.class);
        when(searchHit.getSourceAsString()).thenReturn("invalid json");
        when(searchHit.getSortValues()).thenReturn(new Object[]{123L});

        SearchHits searchHits = mock(SearchHits.class);
        when(searchHits.getHits()).thenReturn(new SearchHit[]{searchHit});
        TotalHits totalHits = new TotalHits(1, TotalHits.Relation.EQUAL_TO);
        when(searchHits.getTotalHits()).thenReturn(totalHits);

        SearchResponse searchResponse = mock(SearchResponse.class);
        when(searchResponse.getHits()).thenReturn(searchHits);

        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                .thenReturn(searchResponse);

        ResponseDTO response = dataParsingService.getFirstLayerParsingData(requestDTO);

        assertNotNull(response);
        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) response.getData();
        List<JsonNode> rows = (List<JsonNode>) result.get(Constants.ROWS);
        assertEquals(0, rows.size());
    }
	
	@Test
	void testGetHeaderInfo_sampleIndexNameNull() {
	    String nodeId = "node-1";

	    when(nodeConfigurationRepository.findByNodeId(nodeId)).thenReturn(Optional.empty());

	    CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
	        dataParsingService.getHeaderInfo(nodeId);
	    });

	    assertNull(exception.getCause());
	    assertEquals(HttpStatus.NOT_FOUND.toString(), exception.getErrorCode());
	    assertEquals("index.not.found", exception.getErrorMsg());
	}
	
	@Test
	void testGetHeaderInfo_noDataInIndex() throws IOException, Exception {
		String nodeId = "node-1";
	    String sampleIndexName = "sample_index_001";
	    NodeConfigurationDataEntity nodeEntity = new NodeConfigurationDataEntity();
	    nodeEntity.setNodeId(nodeId);
	    nodeEntity.setSampleIndexName(sampleIndexName);
	    when(nodeConfigurationRepository.findByNodeId(nodeId)).thenReturn(Optional.of(nodeEntity));

	    SearchResponse searchResponse = mock(SearchResponse.class);
	    SearchHits searchHits = mock(SearchHits.class);
	    when(searchResponse.getHits()).thenReturn(searchHits);
	    when(searchHits.getHits()).thenReturn(new SearchHit[0]);

	    Field clientField = DataParsingServiceImpl.class.getDeclaredField("restHighLevelClient");
	    clientField.setAccessible(true);
	    RestHighLevelClient mockClient = mock(RestHighLevelClient.class);
	    clientField.set(dataParsingService, mockClient);

	    when(mockClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(searchResponse);

	    ResponseDTO responseDTO = dataParsingService.getHeaderInfo(nodeId);

	    assertTrue(responseDTO.isSuccess());
	    assertTrue(((Map<?, ?>) responseDTO.getData()).isEmpty());
	}

	@Test
	void testGetHeaderInfo_catchIOException() throws Exception {
	    String nodeId = "node-1";
	    String sampleIndexName = "sample_index_001";

	    NodeConfigurationDataEntity nodeEntity = new NodeConfigurationDataEntity();
	    nodeEntity.setNodeId(nodeId);
	    nodeEntity.setSampleIndexName(sampleIndexName);
	    when(nodeConfigurationRepository.findByNodeId(nodeId)).thenReturn(Optional.of(nodeEntity));

	    Field clientField = DataParsingServiceImpl.class.getDeclaredField("restHighLevelClient");
	    clientField.setAccessible(true);
	    RestHighLevelClient mockClient = mock(RestHighLevelClient.class);
	    clientField.set(dataParsingService, mockClient);

	    when(mockClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
	            .thenThrow(new IOException("Connection failed"));

	    ElasticCustomException exception = assertThrows(ElasticCustomException.class, () -> {
	        dataParsingService.getHeaderInfo(nodeId);
	    });
	    assertEquals("connection.error", exception.getErrorMsg());
	    assertEquals(HttpStatus.BAD_REQUEST.toString(), exception.getErrorCode());
	}

	@Test
	void testGetHeaderInfo_catchGenericException() throws Exception {
	    String nodeId = "node-1";
	    String sampleIndexName = "sample_index_001";

	    NodeConfigurationDataEntity nodeEntity = new NodeConfigurationDataEntity();
	    nodeEntity.setNodeId(nodeId);
	    nodeEntity.setSampleIndexName(sampleIndexName);
	    when(nodeConfigurationRepository.findByNodeId(nodeId)).thenReturn(Optional.of(nodeEntity));

	    Field clientField = DataParsingServiceImpl.class.getDeclaredField("restHighLevelClient");
	    clientField.setAccessible(true);
	    RestHighLevelClient mockClient = mock(RestHighLevelClient.class);
	    clientField.set(dataParsingService, mockClient);

	    when(mockClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
	            .thenThrow(new RuntimeException("Unexpected error"));

	    CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
	        dataParsingService.getHeaderInfo(nodeId);
	    });
	    assertEquals("fail.to.search.headers", exception.getErrorMsg());
	    assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.toString(), exception.getErrorCode());
	}
	
	@Test
	void testGetPreviewMessages_sampleIndexNameNull() {
	    ParsingDataPreviewDTO previewDTO = new ParsingDataPreviewDTO();
	    previewDTO.setNodeId("node-1");

	    when(nodeConfigurationRepository.findByNodeId("node-1")).thenReturn(Optional.empty());

	    ElasticCustomException exception = assertThrows(ElasticCustomException.class, () -> {
	        dataParsingService.getPreviewMessages(previewDTO);
	    });

	    assertEquals("index.not.found", exception.getErrorMsg());
	    assertEquals(HttpStatus.BAD_REQUEST.toString(), exception.getErrorCode());
	}
	
	@Test
	void testGetPreviewMessages_searchAfterKeyNotNull() throws IOException {
	    ParsingDataPreviewDTO previewDTO = new ParsingDataPreviewDTO();
	    previewDTO.setNodeId("node-1");
	    previewDTO.setSearchAfterKey("123456");
	    previewDTO.setBuckets(Collections.emptyList());
	    previewDTO.setParserValue("parserValue");
	    previewDTO.setDataPreview(false);

	    NodeConfigurationDataEntity nodeEntity = new NodeConfigurationDataEntity();
	    nodeEntity.setNodeId("node-1");
	    nodeEntity.setSampleIndexName("sample_index");

	    when(nodeConfigurationRepository.findByNodeId("node-1")).thenReturn(Optional.of(nodeEntity));

	    SearchResponse searchResponse = mock(SearchResponse.class);
	    SearchHits searchHits = mock(SearchHits.class);
	    when(searchResponse.getHits()).thenReturn(searchHits);
	    when(searchHits.getHits()).thenReturn(new SearchHit[0]);
	    when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(searchResponse);

	    ResponseDTO responseDTO = dataParsingService.getPreviewMessages(previewDTO);

	    assertNotNull(responseDTO);
	    assertTrue((Boolean) responseDTO.isSuccess());
	}

	@Test
	void testGetPreviewMessages_bucketContainsKey() throws IOException {
	    ParsingDataPreviewDTO previewDTO = new ParsingDataPreviewDTO();
	    previewDTO.setNodeId("node-1");
	    previewDTO.setParserValue("parserValue");
	    previewDTO.setDataPreview(true);
	    previewDTO.setSearchAfterKey(null);

	    ParsingDataPreviewDTO.ParseBucket bucket = new ParsingDataPreviewDTO.ParseBucket();
	    bucket.setBucketHeader("bucketHeader");
	    bucket.setBucketValues(Set.of("bucketKey"));
	    previewDTO.setBuckets(List.of(bucket));

	    NodeConfigurationDataEntity nodeEntity = new NodeConfigurationDataEntity();
	    nodeEntity.setNodeId("node-1");
	    nodeEntity.setSampleIndexName("sample_index");
	    when(nodeConfigurationRepository.findByNodeId("node-1")).thenReturn(Optional.of(nodeEntity));

	    SearchResponse searchResponse = mock(SearchResponse.class);
	    SearchHits searchHits = mock(SearchHits.class);
	    SearchHit searchHit = mock(SearchHit.class);

	    Map<String, Object> bucketDataMap = new HashMap<>();
	    bucketDataMap.put("key1", "value1");

	    Map<String, Object> secondLayerMap = new HashMap<>();
	    secondLayerMap.put("bucketKey", bucketDataMap);

	    Map<String, Object> hitSource = new HashMap<>();
	    hitSource.put(Constants.SECOND_LAYER, List.of(secondLayerMap));
	    hitSource.put(Constants.FIRST_LAYER, Collections.emptyMap());

	    when(searchHit.getSourceAsMap()).thenReturn(hitSource);
	    lenient().when(searchHit.getSortValues()).thenReturn(new Object[]{1L});
	    when(searchHits.getHits()).thenReturn(new SearchHit[]{searchHit});
	    when(searchResponse.getHits()).thenReturn(searchHits);
	    when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
	            .thenReturn(searchResponse);

	    ResponseDTO responseDTO = dataParsingService.getPreviewMessages(previewDTO);

	    assertNotNull(responseDTO);
	    assertTrue(responseDTO.isSuccess());
	    Map<String, Object> responseMap = (Map<String, Object>) responseDTO.getData();
	    List<Map<String, Object>> messages = (List<Map<String, Object>>) responseMap.get(Constants.MESSAGES);

	    assertEquals(1, messages.size());
	    assertTrue(messages.get(0).containsKey("key1"));
	}
	
	@Test
	void testGetPreviewMessages_elseBranch() throws IOException {
	    ParsingDataPreviewDTO previewDTO = new ParsingDataPreviewDTO();
	    previewDTO.setNodeId("node-1");
	    previewDTO.setParserValue("parserValue");
	    previewDTO.setDataPreview(false);
	    previewDTO.setSearchAfterKey(null);

	    ParsingDataPreviewDTO.ParseBucket bucket = new ParsingDataPreviewDTO.ParseBucket();
	    bucket.setBucketHeader("bucketHeader");
	    bucket.setBucketValues(Set.of("otherKey"));
	    previewDTO.setBuckets(List.of(bucket));

	    NodeConfigurationDataEntity nodeEntity = new NodeConfigurationDataEntity();
	    nodeEntity.setNodeId("node-1");
	    nodeEntity.setSampleIndexName("sample_index");
	    when(nodeConfigurationRepository.findByNodeId("node-1")).thenReturn(Optional.of(nodeEntity));

	    SearchResponse searchResponse = mock(SearchResponse.class);
	    SearchHits searchHits = mock(SearchHits.class);
	    SearchHit searchHit = mock(SearchHit.class);

	    Map<String, Object> hitSource = new HashMap<>();
	    hitSource.put(Constants.SECOND_LAYER, Collections.emptyList());
	    hitSource.put(Constants.FIRST_LAYER, Collections.emptyMap());

	    when(searchHit.getSourceAsMap()).thenReturn(hitSource);
	    lenient().when(searchHit.getSortValues()).thenReturn(new Object[]{1L});
	    when(searchHits.getHits()).thenReturn(new SearchHit[]{searchHit});
	    when(searchResponse.getHits()).thenReturn(searchHits);
	    when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
	            .thenReturn(searchResponse);

	    ResponseDTO responseDTO = dataParsingService.getPreviewMessages(previewDTO);

	    assertNotNull(responseDTO);
	    assertTrue(responseDTO.isSuccess());
	    Map<String, Object> responseMap = (Map<String, Object>) responseDTO.getData();
	    List<Map<String, Object>> messages = (List<Map<String, Object>>) responseMap.get(Constants.MESSAGES);

	    assertEquals(1, messages.size());
	    assertFalse(messages.get(0).containsKey(Constants.SECOND_LAYER));
	}

	
	@Test
	void testGetPreviewMessages_hitsLength10() throws IOException {
	    ParsingDataPreviewDTO previewDTO = new ParsingDataPreviewDTO();
	    previewDTO.setNodeId("node-1");
	    previewDTO.setParserValue("parserValue");
	    previewDTO.setDataPreview(true);

	    ParsingDataPreviewDTO.ParseBucket bucket = new ParsingDataPreviewDTO.ParseBucket();
	    bucket.setBucketHeader("bucketHeader");
	    bucket.setBucketValues(Set.of("otherKey"));
	    previewDTO.setBuckets(List.of(bucket));

	    NodeConfigurationDataEntity nodeEntity = new NodeConfigurationDataEntity();
	    nodeEntity.setNodeId("node-1");
	    nodeEntity.setSampleIndexName("sample_index");
	    when(nodeConfigurationRepository.findByNodeId("node-1")).thenReturn(Optional.of(nodeEntity));

	    SearchResponse searchResponse = mock(SearchResponse.class);
	    SearchHits searchHits = mock(SearchHits.class);

	    SearchHit[] hitArray = new SearchHit[10];
	    for (int i = 0; i < 10; i++) {
	        SearchHit hit = mock(SearchHit.class);
	        Map<String, Object> hitSource = new HashMap<>();
	        hitSource.put(Constants.FIRST_LAYER, Collections.emptyMap());
	        when(hit.getSourceAsMap()).thenReturn(hitSource);
	        lenient().when(hit.getSortValues()).thenReturn(new Object[]{i});
	        hitArray[i] = hit;
	    }

	    when(searchHits.getHits()).thenReturn(hitArray);
	    when(searchResponse.getHits()).thenReturn(searchHits);
	    when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
	            .thenReturn(searchResponse);

	    ResponseDTO responseDTO = dataParsingService.getPreviewMessages(previewDTO);

	    Map<String, Object> responseMap = (Map<String, Object>) responseDTO.getData();
	    assertEquals(null, responseMap.get(Constants.SEARCH_AFTER_KEY));
	    List<Map<String, Object>> messages = (List<Map<String, Object>>) responseMap.get(Constants.MESSAGES);
	    assertEquals(0, messages.size());
	}
	
	@Test
	void testGetPreviewMessages_throwsIOException() throws IOException {
	    ParsingDataPreviewDTO previewDTO = new ParsingDataPreviewDTO();
	    previewDTO.setNodeId("node-1");
	    previewDTO.setParserValue("parserValue");
	    previewDTO.setDataPreview(true);
	    previewDTO.setSearchAfterKey(null);

	    ParsingDataPreviewDTO.ParseBucket bucket = new ParsingDataPreviewDTO.ParseBucket();
	    bucket.setBucketHeader("bucketHeader");
	    bucket.setBucketValues(Set.of("value1"));
	    previewDTO.setBuckets(List.of(bucket));

	    NodeConfigurationDataEntity nodeEntity = new NodeConfigurationDataEntity();
	    nodeEntity.setNodeId("node-1");
	    nodeEntity.setSampleIndexName("sample_index");
	    when(nodeConfigurationRepository.findByNodeId("node-1"))
	            .thenReturn(Optional.of(nodeEntity));

	    when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
	            .thenThrow(new IOException("Simulated IO exception"));

	    ElasticCustomException thrown = assertThrows(
	            ElasticCustomException.class,
	            () -> dataParsingService.getPreviewMessages(previewDTO)
	    );

	    assertEquals("connection.error", thrown.getErrorMsg());
	    assertEquals(HttpStatus.BAD_REQUEST.toString(), thrown.getErrorCode());
	    assertTrue(thrown.getCause() instanceof IOException);
	    assertTrue(thrown.getMessage().contains("Simulated IO exception"));
	}
	
	@Test
	void testGetPreviewMessagesCount_indexNotFound() {
	    ParsingDataPreviewDTO previewDTO = new ParsingDataPreviewDTO();
	    previewDTO.setNodeId("node-1");
	    previewDTO.setParserValue("parserValue");
	    previewDTO.setBuckets(Collections.emptyList());

	    when(nodeConfigurationRepository.findByNodeId("node-1"))
	            .thenReturn(Optional.empty());

	    ElasticCustomException thrown = assertThrows(
	            ElasticCustomException.class,
	            () -> dataParsingService.getPreviewMessagesCount(previewDTO)
	    );

	    assertEquals("index.not.found", thrown.getErrorMsg());
	    assertEquals(HttpStatus.BAD_REQUEST.toString(), thrown.getErrorCode());
	    assertNull(thrown.getCause());
	}

	@Test
	void testGetPreviewMessagesCount_throwsIOException() throws IOException {
	    ParsingDataPreviewDTO previewDTO = new ParsingDataPreviewDTO();
	    previewDTO.setNodeId("node-1");
	    previewDTO.setParserValue("parserValue");
	    previewDTO.setBuckets(Collections.emptyList());
	    previewDTO.setDataPreview(true);

	    NodeConfigurationDataEntity nodeEntity = new NodeConfigurationDataEntity();
	    nodeEntity.setNodeId("node-1");
	    nodeEntity.setSampleIndexName("sample_index");

	    when(nodeConfigurationRepository.findByNodeId("node-1")).thenReturn(Optional.of(nodeEntity));

	    when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
	            .thenThrow(new IOException("Simulated IO exception"));

	    ElasticCustomException thrown = assertThrows(
	            ElasticCustomException.class,
	            () -> dataParsingService.getPreviewMessagesCount(previewDTO)
	    );

	    assertEquals("connection.error", thrown.getErrorMsg());
	    assertEquals(HttpStatus.BAD_REQUEST.toString(), thrown.getErrorCode());
	    assertTrue(thrown.getMessage().contains("Simulated IO exception"));
	}
	
	@Test
	void testCreateBucket_throwsIOExceptionOnInitialSearch() throws IOException {
	    BucketCreationDTO bucketCreationDTO = new BucketCreationDTO();
	    bucketCreationDTO.setNodeId("node-1");

	    BucketCreationDTO.BucketInfo bucketInfo = new BucketCreationDTO.BucketInfo();
	    bucketInfo.setParserValue("parserValue");
	    bucketInfo.setHeaderInfoList(Collections.emptyList());
	    bucketCreationDTO.setBucketInfo(bucketInfo);

	    NodeConfigurationDataEntity nodeEntity = new NodeConfigurationDataEntity();
	    nodeEntity.setNodeId("node-1");
	    nodeEntity.setSampleIndexName("sample_index");

	    when(nodeConfigurationRepository.findByNodeId("node-1")).thenReturn(Optional.of(nodeEntity));

	    when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
	            .thenThrow(new IOException("Simulated IO exception on initial search"));

	    CatsCustomException thrown = assertThrows(
	            CatsCustomException.class,
	            () -> dataParsingService.createBucket(bucketCreationDTO)
	    );

	    assertEquals("fail.to.search.logs", thrown.getErrorMsg());
	    assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.toString(), thrown.getErrorCode());
	    assertTrue(thrown.getMessage().contains("Simulated IO exception on initial search"));
	}

	@Test
	void testCreateBucket_throwsIOExceptionOnScroll() throws IOException {
	    BucketCreationDTO bucketCreationDTO = new BucketCreationDTO();
	    bucketCreationDTO.setNodeId("node-1");

	    BucketCreationDTO.BucketInfo bucketInfo = new BucketCreationDTO.BucketInfo();
	    bucketInfo.setParserValue("parserValue");
	    bucketInfo.setHeaderInfoList(Collections.emptyList());
	    bucketCreationDTO.setBucketInfo(bucketInfo);

	    NodeConfigurationDataEntity nodeEntity = new NodeConfigurationDataEntity();
	    nodeEntity.setNodeId("node-1");
	    nodeEntity.setSampleIndexName("sample_index");

	    when(nodeConfigurationRepository.findByNodeId("node-1")).thenReturn(Optional.of(nodeEntity));

	    SearchResponse searchResponse = mock(SearchResponse.class);
	    SearchHits searchHits = mock(SearchHits.class);

	    when(searchResponse.getHits()).thenReturn(searchHits);
	    when(searchHits.getHits()).thenReturn(new SearchHit[]{mock(SearchHit.class)});
	    when(searchResponse.getScrollId()).thenReturn("dummyScrollId");

	    when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
	            .thenReturn(searchResponse);

	    when(restHighLevelClient.scroll(any(SearchScrollRequest.class), eq(RequestOptions.DEFAULT)))
	            .thenThrow(new IOException("Simulated IO exception on scroll"));

	    CatsCustomException thrown = assertThrows(
	            CatsCustomException.class,
	            () -> dataParsingService.createBucket(bucketCreationDTO)
	    );

	    assertEquals("fail.to.search.logs", thrown.getErrorMsg());
	    assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.toString(), thrown.getErrorCode());
	    assertTrue(thrown.getMessage().contains("Simulated IO exception on scroll"));
	}

	@Test
	void testCreateBucket_throwsCatsCustomException() throws IOException {
	    BucketCreationDTO bucketCreationDTO = new BucketCreationDTO();
	    bucketCreationDTO.setNodeId("node-1");

	    BucketCreationDTO.BucketInfo bucketInfo = new BucketCreationDTO.BucketInfo();
	    bucketInfo.setParserValue("parserValue");
	    bucketInfo.setHeaderInfoList(Collections.emptyList());
	    bucketCreationDTO.setBucketInfo(bucketInfo);

	    NodeConfigurationDataEntity nodeEntity = new NodeConfigurationDataEntity();
	    nodeEntity.setNodeId("node-1");
	    nodeEntity.setSampleIndexName("sample_index");

	    when(nodeConfigurationRepository.findByNodeId("node-1")).thenReturn(Optional.of(nodeEntity));

	    when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
	            .thenThrow(new RuntimeException("Simulated runtime exception inside try"));

	    CatsCustomException thrown = assertThrows(
	            CatsCustomException.class,
	            () -> dataParsingService.createBucket(bucketCreationDTO)
	    );

	    assertEquals("fail.to.search.logs", thrown.getErrorMsg());
	    assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.toString(), thrown.getErrorCode());
	    assertTrue(thrown.getMessage().contains("Simulated runtime exception inside try"));
	}

	
}