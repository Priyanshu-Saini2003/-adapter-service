package com.in2it.cats.adapter.v2.serviceImpl;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;

import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.util.Arrays;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;


import org.elasticsearch.action.search.ClearScrollRequest;

import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.aggregations.Aggregations;

import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.builder.SearchSourceBuilder;

import org.elasticsearch.search.aggregations.bucket.terms.ParsedLongTerms;
import org.junit.jupiter.api.BeforeEach;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;

import com.in2it.cats.adapter.config.SequenceGeneratorConfig;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.SelectedEventClassificationDTO;
import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.exception.ElasticCustomException;
import com.in2it.cats.adapter.repo.MasterSchemaRepository;
import com.in2it.cats.adapter.repo.NodeConfigurationRepository;
import com.in2it.cats.adapter.repo.v2.ClassificationV2Repository;
import com.in2it.cats.adapter.repo.v2.EventClassificationRepository;
import com.in2it.cats.adapter.util.ElasticIndexUtil;
import com.in2it.cats.adapter.v2.dto.ClassificationDataPreviewRequestDTO;
import com.in2it.cats.adapter.v2.dto.ClassificationResultDTO;

import com.in2it.cats.adapter.v2.dto.ClassificationV2DTO;

import com.in2it.cats.adapter.v2.dto.ClassifyDTO;
import com.in2it.cats.adapter.v2.entity.EventClassificationEntity;
import com.in2it.cats.adapter.v2.entity.EventClassificationEntity.BuilderMode;
import com.in2it.cats.adapter.v2.entity.EventClassificationEntity.EventClassificationTagging;
import com.in2it.cats.adapter.v2.entity.EventClassificationEntity.EventClearCondition;
import com.in2it.cats.workstation.elastic.module.service.ParserService;

@ExtendWith(MockitoExtension.class)
public class ClassificationServiceImplTest {
	@InjectMocks
	private ClassificationServiceImpl classificationServiceImpl;

	@Mock
	private EventClassificationRepository eventClassificationRepository;

	@Mock
	private RestHighLevelClient restHighLevelClient;
	@Mock
	private NodeConfigurationRepository nodeConfigurationRepository;

	@Mock
	private ClassificationV2Repository classificationV2Repository;

	@Mock
	private ModelMapper mapper;
	@Mock
	private ParserService parserService;

	@Mock
	private MasterSchemaRepository masterSchemaRepository;


	@Test
	void getSchemaDataPreview_shouldApplySearchAfter_WhenKeyPresent() throws Exception {

	    ClassificationDataPreviewRequestDTO dto = new ClassificationDataPreviewRequestDTO();
	    dto.setPreviousNodeId("node-1");
	    dto.setPipelineId("pipe-1");
	    dto.setSchemaName("log_schema");
	    dto.setSearchAfterKey("12345");

	    NodeConfigurationDataEntity node = new NodeConfigurationDataEntity();
	    node.setSampleIndexName("sample-index");

	    Mockito.when(nodeConfigurationRepository.findByNodeIdAndPipelineId(
	            dto.getPreviousNodeId(), dto.getPipelineId()))
	            .thenReturn(Optional.of(node));

	    SearchHit hit = Mockito.mock(SearchHit.class);
	    Mockito.when(hit.getSourceAsMap()).thenReturn(Map.of("key", "value"));
	    Mockito.when(hit.getSortValues()).thenReturn(new Object[]{"999"});

	    SearchResponse searchResponse = Mockito.mock(SearchResponse.class);
	    SearchHits searchHits = Mockito.mock(SearchHits.class);

	    Mockito.when(searchHits.getHits()).thenReturn(new SearchHit[]{hit});
	    Mockito.when(searchResponse.getHits()).thenReturn(searchHits);

	    Mockito.when(restHighLevelClient.search(any(), Mockito.eq(RequestOptions.DEFAULT)))
	            .thenReturn(searchResponse);

	    ArgumentCaptor<SearchRequest> captor = ArgumentCaptor.forClass(SearchRequest.class);

	    ResponseDTO response = classificationServiceImpl.getSchemaDataPreview(dto);

	    Mockito.verify(restHighLevelClient)
	            .search(captor.capture(), Mockito.eq(RequestOptions.DEFAULT));

	    SearchRequest sentRequest = captor.getValue();
	    SearchSourceBuilder builder = sentRequest.source();

//	    assertNotNull(builder);

	    Object[] searchAfter = builder.searchAfter();
//	    assertNotNull(searchAfter);
	    assertEquals("12345", searchAfter[0]);

	    Map<String, Object> data = (Map<String, Object>) response.getData();
	    assertEquals("999", data.get(Constants.SEARCH_AFTER_KEY));
	}
	
	@Test
	void getSchemaDataPreview_shouldThrowCatsCustomException_WhenSearchFails() throws Exception {

	    ClassificationDataPreviewRequestDTO dto = new ClassificationDataPreviewRequestDTO();
	    dto.setPreviousNodeId("node-1");
	    dto.setPipelineId("pipe-1");
	    dto.setSchemaName("log_schema");

	    NodeConfigurationDataEntity node = new NodeConfigurationDataEntity();
	    node.setSampleIndexName("sample-index");

	    Mockito.when(nodeConfigurationRepository.findByNodeIdAndPipelineId(
	            dto.getPreviousNodeId(), dto.getPipelineId()))
	            .thenReturn(Optional.of(node));

	    Mockito.when(restHighLevelClient.search(any(), Mockito.eq(RequestOptions.DEFAULT)))
	            .thenThrow(new RuntimeException("ES search error"));

	    CatsCustomException ex = assertThrows(
	            CatsCustomException.class,
	            () -> classificationServiceImpl.getSchemaDataPreview(dto)
	    );

	    assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.toString(), ex.getErrorCode());
	    assertEquals("retrieve.error.mssg", ex.getErrorMsg());
	}


	@Test
	void viewEventClassification_shouldReturnEventInfo() {
		String eventClassificationId = "EC123";
		String schemaName = "schema1";

		EventClearCondition clearCondition = new EventClearCondition();
		clearCondition.setQuery("clear-query");

		EventClassificationEntity.BuilderMode builderMode1 = new EventClassificationEntity.BuilderMode();
		builderMode1.setQuery("query1");

		EventClassificationEntity entity = new EventClassificationEntity();
		EventClassificationTagging eventClassificationTagging = new EventClassificationTagging();
		eventClassificationTagging.setGroupBy("yvyv");
		entity.setFrameworkMapping("framework-data");
		entity.setEventClassificationTagging(eventClassificationTagging);
		entity.setBuilderMode(builderMode1);
		entity.setEventClearCondition(clearCondition);

		Mockito.when(eventClassificationRepository.findByEventClassificationId(eventClassificationId))
				.thenReturn(Optional.of(entity));

		ResponseDTO response = classificationServiceImpl.viewEventClassification(eventClassificationId, schemaName);

		assertTrue(response.isSuccess());
		Map<String, Object> result = (Map<String, Object>) response.getData();

//		assertEquals(schemaName, result.get("schemaName"));
		assertEquals("framework-data", result.get("framework"));
		assertEquals("query1", result.get("conditions"));
		assertEquals("clear-query", result.get("eventClearanceConditions"));
	}

	@Test
	void viewEventClassification_shouldReturnEmptyMapWhenNotFound() {
		String eventClassificationId = "EC404";
		String schemaName = "schemaX";

		ResponseDTO response = classificationServiceImpl.viewEventClassification(eventClassificationId, schemaName);

		assertTrue(response.isSuccess());
		Map<String, Object> result = (Map<String, Object>) response.getData();
		assertTrue(result.isEmpty());
	}

	@Test
	void getSchemaDataPreview_success() throws Exception {
		ClassificationDataPreviewRequestDTO requestDto = new ClassificationDataPreviewRequestDTO("prevNode1",
				"pipeline1", "schemaA", null);

		NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
		nodeConfig.setSampleIndexName("sample-index");

		Mockito.when(nodeConfigurationRepository.findByNodeIdAndPipelineId("pipeline1", "prevNode1"))
				.thenReturn(Optional.of(nodeConfig));

		SearchHit hit1 = Mockito.mock(SearchHit.class);
		SearchHit hit2 = Mockito.mock(SearchHit.class);

		Map<String, Object> hitMap1 = Map.of("k1", "v1");
		Map<String, Object> hitMap2 = Map.of("k2", "v2");

		Mockito.when(hit1.getSourceAsMap()).thenReturn(hitMap1);
		Mockito.when(hit2.getSourceAsMap()).thenReturn(hitMap2);

		Object[] sortValue = new Object[] { "12345" };
		Mockito.when(hit2.getSortValues()).thenReturn(sortValue);

		SearchHit[] hits = new SearchHit[] { hit1, hit2 };

		SearchResponse searchResponse = Mockito.mock(SearchResponse.class);
		SearchHits searchHits = Mockito.mock(SearchHits.class);

		Mockito.when(searchHits.getHits()).thenReturn(hits);
		Mockito.when(searchResponse.getHits()).thenReturn(searchHits);

		Mockito.when(restHighLevelClient.search(Mockito.any(), Mockito.eq(RequestOptions.DEFAULT)))
				.thenReturn(searchResponse);

		ResponseDTO response = classificationServiceImpl.getSchemaDataPreview(requestDto);
		Map<String, Object> data = (Map<String, Object>) response.getData();

		assertTrue(response.isSuccess());
		assertEquals("12345", data.get(Constants.SEARCH_AFTER_KEY));

		List<Map<String, Object>> preview = (List<Map<String, Object>>) data.get("preview_messages");
		assertEquals(2, preview.size());
		assertEquals(hitMap1, preview.get(0));
		assertEquals(hitMap2, preview.get(1));
	}

	@Test
	void getSchemaDataPreview_nodeNotFound() {
		ClassificationDataPreviewRequestDTO requestDto = new ClassificationDataPreviewRequestDTO("prev123", "pipe456",
				"schemaA", null);

		NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
		nodeConfig.setSampleIndexName("sample-index");

		assertThrows(CatsCustomException.class, () -> classificationServiceImpl.getSchemaDataPreview(requestDto));
	}

	@Test
	void getSchemaDataPreview_elasticsearchError() throws Exception {
		ClassificationDataPreviewRequestDTO requestDto = new ClassificationDataPreviewRequestDTO("prevNode1",
				"pipeline1", "schemaA", null);

		NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
		nodeConfig.setSampleIndexName("sample-index");

		assertThrows(CatsCustomException.class, () -> classificationServiceImpl.getSchemaDataPreview(requestDto));
	}
	
	@Test
	void dataClassification_successWithExistingNode() throws Exception {
	    ClassifyDTO classifyDTO = new ClassifyDTO();
	    classifyDTO.setNodeId("node1");
	    classifyDTO.setPipelineId("pipeline1");
	    classifyDTO.setPreviousNodeId("prevNode1");
	    classifyDTO.setSchemaEventClassificationDTOList(List.of());

	    NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
	    nodeConfig.setSampleIndexName("existing-index");

	    when(nodeConfigurationRepository.findByNodeIdAndPipelineId("node1", "pipeline1"))
	            .thenReturn(Optional.of(nodeConfig));

	    NodeConfigurationDataEntity previousNodeConfig = new NodeConfigurationDataEntity();
	    previousNodeConfig.setSampleIndexName("prev-index");

	    when(nodeConfigurationRepository.findByNodeIdAndPipelineId("prevNode1", "pipeline1"))
	            .thenReturn(Optional.of(previousNodeConfig));

	    try (MockedStatic<ElasticIndexUtil> utilities = mockStatic(ElasticIndexUtil.class)) {
	        utilities.when(() -> ElasticIndexUtil.deleteCustomIndex(anyString())).thenReturn(new ResponseDTO(true, new AtomicBoolean(true), null));
	        utilities.when(() -> ElasticIndexUtil.customIndexCreation(anyString())).thenReturn(true);
	        utilities.when(() -> ElasticIndexUtil.transferData(anyString(), anyString(), anyLong(), anyLong())).thenReturn(true);

	        ResponseDTO response = classificationServiceImpl.dataClassification(classifyDTO);

	        assertTrue(response.isSuccess());
	        assertEquals("Data classified successfully", response.getData());
	    }
	}

	@Test
	void dataClassification_nodeNotFound_createsNewNode() throws Exception {
	    ClassifyDTO classifyDTO = new ClassifyDTO();
	    classifyDTO.setNodeId("node2");
	    classifyDTO.setPipelineId("pipeline1");
	    classifyDTO.setPreviousNodeId("prevNode1");
	    classifyDTO.setSchemaEventClassificationDTOList(List.of());

	    NodeConfigurationDataEntity previousNodeConfig = new NodeConfigurationDataEntity();
	    previousNodeConfig.setSampleIndexName("prev-index");

	    when(nodeConfigurationRepository.findByNodeIdAndPipelineId("node2", "pipeline1"))
	            .thenReturn(Optional.empty());

	    when(nodeConfigurationRepository.findByNodeIdAndPipelineId("prevNode1", "pipeline1"))
	            .thenReturn(Optional.of(previousNodeConfig));

	    try (MockedStatic<ElasticIndexUtil> utilities = mockStatic(ElasticIndexUtil.class)) {
	        utilities.when(() -> ElasticIndexUtil.customIndexCreation(anyString())).thenReturn(true);
	        utilities.when(() -> ElasticIndexUtil.transferData(anyString(), anyString(), anyLong(), anyLong())).thenReturn(true);

	        ResponseDTO response = classificationServiceImpl.dataClassification(classifyDTO);

	        assertTrue(response.isSuccess());
	        assertEquals("Data classified successfully", response.getData());
	    }
	}

	@Test
	void dataClassification_indexCreationFails() {
	    ClassifyDTO classifyDTO = new ClassifyDTO();
	    classifyDTO.setNodeId("node3");
	    classifyDTO.setPipelineId("pipeline1");

	    try (MockedStatic<ElasticIndexUtil> utilities = mockStatic(ElasticIndexUtil.class)) {
	        utilities.when(() -> ElasticIndexUtil.customIndexCreation(anyString())).thenReturn(false);

	        ResponseDTO response = classificationServiceImpl.dataClassification(classifyDTO);

	        assertTrue(response.isSuccess());
	        assertEquals("Unable to classified data", response.getData());
	    }
	}
	
	@Test
	void dataClassification_shouldExecuteSchemaEventLoopSuccessfully() throws Exception {

	    ClassifyDTO classifyDTO = new ClassifyDTO();
	    classifyDTO.setNodeId("node-1");
	    classifyDTO.setPreviousNodeId("prev-node");
	    classifyDTO.setPipelineId("pipe-1");

	    ClassifyDTO.SchemaEventClassificationDTO schemaDTO = new ClassifyDTO.SchemaEventClassificationDTO();
	    schemaDTO.setSchemaName("log_schema");
	    schemaDTO.setEventClassificationIds(List.of("EC1"));
	    classifyDTO.setSchemaEventClassificationDTOList(List.of(schemaDTO));

	    NodeConfigurationDataEntity existingNode = new NodeConfigurationDataEntity();
	    existingNode.setSampleIndexName("old-sample-idx");

	    Mockito.when(nodeConfigurationRepository.findByNodeIdAndPipelineId(
	            classifyDTO.getNodeId(), classifyDTO.getPipelineId()
	    )).thenReturn(Optional.of(existingNode));

	    NodeConfigurationDataEntity prevNode = new NodeConfigurationDataEntity();
	    prevNode.setSampleIndexName("source-index");

	    Mockito.when(nodeConfigurationRepository.findByNodeIdAndPipelineId(
	            classifyDTO.getPreviousNodeId(), classifyDTO.getPipelineId()
	    )).thenReturn(Optional.of(prevNode));

	    EventClassificationEntity entity = new EventClassificationEntity();
	    BuilderMode mode = new BuilderMode();
	    mode.setQuery("level: ERROR");
	    entity.setBuilderMode(mode);
	    EventClassificationEntity.EventClassificationTagging eventTagging = new EventClassificationEntity.EventClassificationTagging();
	    eventTagging.setAssociatedSubCategory(List.of("cat"));
	    eventTagging.setCategory(List.of("bat"));
	    eventTagging.setGroupBy("apple");
	    entity.setEventClassificationTagging(eventTagging);
	    Mockito.when(eventClassificationRepository.findAllByEventClassificationId(schemaDTO.getEventClassificationIds()))
	            .thenReturn(List.of(entity));

	    Mockito.when(parserService.queryStringParser("level: ERROR"))
	            .thenReturn(QueryBuilders.matchAllQuery());

	    SearchHit hit1 = Mockito.mock(SearchHit.class);
	    Mockito.when(hit1.getSourceAsMap()).thenReturn(new HashMap<>(Map.of("msg", "log1")));


	    SearchHits hits = Mockito.mock(SearchHits.class);
	    Mockito.when(hits.getHits()).thenReturn(new SearchHit[]{hit1});

	    SearchResponse searchResponse = Mockito.mock(SearchResponse.class);
	    Mockito.when(searchResponse.getHits()).thenReturn(hits);
	    Mockito.when(searchResponse.getScrollId()).thenReturn("scroll-123");

	    Mockito.when(restHighLevelClient.search(any(), Mockito.eq(RequestOptions.DEFAULT)))
	            .thenReturn(searchResponse);

	    SearchHits emptyHits = Mockito.mock(SearchHits.class);
	    Mockito.when(emptyHits.getHits()).thenReturn(new SearchHit[]{});

	    SearchResponse scrollResponse = Mockito.mock(SearchResponse.class);
	    Mockito.when(scrollResponse.getHits()).thenReturn(emptyHits);
	    Mockito.when(scrollResponse.getScrollId()).thenReturn("scroll-123");

	    Mockito.when(restHighLevelClient.scroll(any(), Mockito.eq(RequestOptions.DEFAULT)))
	            .thenReturn(scrollResponse);

	    try (MockedStatic<ElasticIndexUtil> staticMock = Mockito.mockStatic(ElasticIndexUtil.class)) {

	        staticMock.when(() -> ElasticIndexUtil.customIndexCreation(anyString()))
	                .thenReturn(true);

	        staticMock.when(() -> ElasticIndexUtil.transferData(
	                anyString(), anyString(), Mockito.eq(0L), Mockito.eq(0L)))
	                .thenReturn(true);

	        ResponseDTO response = classificationServiceImpl.dataClassification(classifyDTO);

	        assertTrue(response.isSuccess());
	    }
	}
	
	@Test
	void dataClassification_shouldThrowElasticCustomException_whenIOExceptionOccurs() throws Exception {

	    ClassifyDTO dto = new ClassifyDTO();
	    dto.setNodeId("n1");
	    dto.setPipelineId("p1");
	    dto.setPreviousNodeId("prev");

	    ClassifyDTO.SchemaEventClassificationDTO schemaDTO = new ClassifyDTO.SchemaEventClassificationDTO();
	    schemaDTO.setSchemaName("log_schema");
	    schemaDTO.setEventClassificationIds(List.of("EC1"));
	    dto.setSchemaEventClassificationDTOList(List.of(schemaDTO));

	    NodeConfigurationDataEntity node = new NodeConfigurationDataEntity();
	    node.setSampleIndexName("sample-index");
	    Mockito.when(nodeConfigurationRepository.findByNodeIdAndPipelineId("n1", "p1"))
	            .thenReturn(Optional.of(node));

	    NodeConfigurationDataEntity prevNode = new NodeConfigurationDataEntity();
	    prevNode.setSampleIndexName("prev-index");
	    Mockito.when(nodeConfigurationRepository.findByNodeIdAndPipelineId("prev", "p1"))
	            .thenReturn(Optional.of(prevNode));

	    EventClassificationEntity ec = new EventClassificationEntity();
	    ec.setBuilderMode(new BuilderMode());
	    Mockito.when(eventClassificationRepository.findAllByEventClassificationId(any()))
	            .thenReturn(List.of(ec));

	    Mockito.lenient().when(parserService.queryStringParser(any()))
	            .thenReturn(QueryBuilders.matchAllQuery());

	    Mockito.when(restHighLevelClient.search(any(), Mockito.eq(RequestOptions.DEFAULT)))
	            .thenThrow(new IOException("Simulated error"));

	    try (MockedStatic<ElasticIndexUtil> staticMock = Mockito.mockStatic(ElasticIndexUtil.class)) {

	        staticMock.when(() -> ElasticIndexUtil.customIndexCreation(anyString()))
	                .thenReturn(true);
	        staticMock.when(() -> ElasticIndexUtil.transferData(anyString(), anyString(), anyLong(), anyLong()))
	                .thenReturn(true);

	        ElasticCustomException ex = assertThrows(
	                ElasticCustomException.class,
	                () -> classificationServiceImpl.dataClassification(dto)
	        );

	        assertEquals("connection.error", ex.getErrorMsg());
	        assertEquals(HttpStatus.BAD_REQUEST.toString(), ex.getErrorCode());
	        assertTrue(ex.getCause() instanceof IOException);
	    }
	}

	@Test
	void dataClassification_shouldThrowElasticCustomException_whenSearchThrowsIOException() throws Exception {

	    ClassifyDTO classifyDTO = new ClassifyDTO();
	    classifyDTO.setNodeId("node-1");
	    classifyDTO.setPreviousNodeId("prev-1");
	    classifyDTO.setPipelineId("pipe-1");

	    ClassifyDTO.SchemaEventClassificationDTO schema = new ClassifyDTO.SchemaEventClassificationDTO();
	    schema.setSchemaName("log");
	    schema.setEventClassificationIds(List.of("EC1"));
	    classifyDTO.setSchemaEventClassificationDTOList(List.of(schema));

	    NodeConfigurationDataEntity prevNode = new NodeConfigurationDataEntity();
	    prevNode.setSampleIndexName("src-index");

	    NodeConfigurationDataEntity currNode = new NodeConfigurationDataEntity();
	    currNode.setSampleIndexName("old-index");

	    Mockito.when(nodeConfigurationRepository.findByNodeIdAndPipelineId("node-1", "pipe-1"))
	            .thenReturn(Optional.of(currNode));

	    Mockito.when(nodeConfigurationRepository.findByNodeIdAndPipelineId("prev-1", "pipe-1"))
	            .thenReturn(Optional.of(prevNode));

	    try (MockedStatic<ElasticIndexUtil> staticMock = Mockito.mockStatic(ElasticIndexUtil.class)) {

	        staticMock.when(() -> ElasticIndexUtil.customIndexCreation(anyString()))
	                .thenReturn(true);

	        staticMock.when(() -> ElasticIndexUtil.transferData(anyString(), anyString(), anyLong(), anyLong()))
	                .thenReturn(true);

	        EventClassificationEntity entity = new EventClassificationEntity();
	        BuilderMode mode = new BuilderMode();
	        mode.setQuery("level:ERROR");
	        entity.setBuilderMode(mode);

	        EventClassificationEntity.EventClassificationTagging tagging =
	                new EventClassificationEntity.EventClassificationTagging();
	        tagging.setCategory(List.of("cat"));
	        tagging.setAssociatedSubCategory(List.of("sub"));
	        tagging.setGroupBy("grp");
	        entity.setEventClassificationTagging(tagging);

	        Mockito.when(eventClassificationRepository.findAllByEventClassificationId(List.of("EC1")))
	                .thenReturn(List.of(entity));

	        Mockito.lenient()
	                .when(parserService.queryStringParser(any()))
	                .thenReturn(QueryBuilders.matchAllQuery());

	        Mockito.when(restHighLevelClient.search(any(), Mockito.eq(RequestOptions.DEFAULT)))
	                .thenThrow(new IOException("Search failed"));

	        assertThrows(ElasticCustomException.class,
	                () -> classificationServiceImpl.dataClassification(classifyDTO));
	    }
	}

	@Test
	void dataClassification_shouldThrowCatsCustomException_whenClearScrollFails() throws Exception {

	    ClassificationServiceImpl spyService = Mockito.spy(classificationServiceImpl);

	    ClassifyDTO classifyDTO = new ClassifyDTO();
	    classifyDTO.setNodeId("node-1");
	    classifyDTO.setPreviousNodeId("prev-node");
	    classifyDTO.setPipelineId("pipe-1");

	    ClassifyDTO.SchemaEventClassificationDTO schemaDTO = new ClassifyDTO.SchemaEventClassificationDTO();
	    schemaDTO.setSchemaName("log_schema");
	    schemaDTO.setEventClassificationIds(List.of("EC1"));
	    classifyDTO.setSchemaEventClassificationDTOList(List.of(schemaDTO));

	    NodeConfigurationDataEntity currNode = new NodeConfigurationDataEntity();
	    currNode.setSampleIndexName("old-index");
	    Mockito.when(nodeConfigurationRepository.findByNodeIdAndPipelineId("node-1", "pipe-1"))
	            .thenReturn(Optional.of(currNode));

	    NodeConfigurationDataEntity prevNode = new NodeConfigurationDataEntity();
	    prevNode.setSampleIndexName("source-index");
	    Mockito.when(nodeConfigurationRepository.findByNodeIdAndPipelineId("prev-node", "pipe-1"))
	            .thenReturn(Optional.of(prevNode));

	    EventClassificationEntity entity = new EventClassificationEntity();
	    BuilderMode mode = new BuilderMode();
	    mode.setQuery("level: ERROR");
	    entity.setBuilderMode(mode);

	    EventClassificationEntity.EventClassificationTagging tagging = new EventClassificationEntity.EventClassificationTagging();
	    tagging.setCategory(List.of("cat"));
	    tagging.setAssociatedSubCategory(List.of("subcat"));
	    tagging.setGroupBy("grp");
	    entity.setEventClassificationTagging(tagging);
	    Mockito.when(eventClassificationRepository.findAllByEventClassificationId(List.of("EC1")))
	            .thenReturn(List.of(entity));

	    Mockito.lenient().when(parserService.queryStringParser(any()))
	            .thenReturn(QueryBuilders.matchAllQuery());

	    SearchHit hit = Mockito.mock(SearchHit.class);
	    Mockito.when(hit.getSourceAsMap()).thenReturn(new HashMap<>(Map.of("msg", "log1")));

	    SearchHits hits = Mockito.mock(SearchHits.class);
	    Mockito.when(hits.getHits()).thenReturn(new SearchHit[]{hit});

	    SearchResponse firstResponse = Mockito.mock(SearchResponse.class);
	    Mockito.when(firstResponse.getHits()).thenReturn(hits);
	    Mockito.when(firstResponse.getScrollId()).thenReturn("scroll-123");

	    Mockito.when(restHighLevelClient.search(any(), any()))
	            .thenReturn(firstResponse);

	    SearchHits emptyHits = Mockito.mock(SearchHits.class);
	    Mockito.when(emptyHits.getHits()).thenReturn(new SearchHit[]{});

	    SearchResponse scrollResponse = Mockito.mock(SearchResponse.class);
	    Mockito.when(scrollResponse.getHits()).thenReturn(emptyHits);
	    Mockito.when(scrollResponse.getScrollId()).thenReturn("scroll-123");

	    Mockito.when(restHighLevelClient.scroll(any(), any()))
	            .thenReturn(scrollResponse);

	    try (MockedStatic<ElasticIndexUtil> staticMock = Mockito.mockStatic(ElasticIndexUtil.class)) {
	        staticMock.when(() -> ElasticIndexUtil.customIndexCreation(anyString())).thenReturn(true);
	        staticMock.when(() -> ElasticIndexUtil.transferData(anyString(), anyString(), anyLong(), anyLong())).thenReturn(true);

	        Mockito.when(restHighLevelClient.clearScroll(any(ClearScrollRequest.class), any()))
	                .thenThrow(new IOException("clear failed"));

	        CatsCustomException exception = assertThrows(CatsCustomException.class,
	                () -> spyService.dataClassification(classifyDTO));

	        assertEquals("fail.to.search.logs", exception.getErrorMsg());
	        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.toString(), exception.getErrorCode());
//	        assertNotNull(exception.getCause());
//	        assertFalse(exception.getCause() instanceof IOException);
	    }
	}
	

    @Test
    void getClassificationResult_shouldThrowCatsCustomException_whenNodeNotFound() {
        ClassificationResultDTO resultDTO = new ClassificationResultDTO();
        resultDTO.setNodeId("node1");
        resultDTO.setPipelineId("pipe1");

        when(nodeConfigurationRepository.findByNodeIdAndPipelineId("node1", "pipe1"))
                .thenReturn(Optional.empty());

        CatsCustomException exception = assertThrows(CatsCustomException.class,
                () -> classificationServiceImpl.getClassificationResult(resultDTO));
        assertEquals("data.not.present", exception.getErrorMsg());
    }

    @Test
    void saveClassification_shouldSaveSuccessfully() throws Exception {
        ClassificationV2DTO dto = new ClassificationV2DTO();
        dto.setNodeId("node1");
        dto.setPipeleineId("pipe1");
        dto.setPreviousNodeId("prev1");

        SelectedEventClassificationDTO.Status status = new SelectedEventClassificationDTO.Status("active", "icon");
        SelectedEventClassificationDTO eventDTO = new SelectedEventClassificationDTO(
                "1", "EC1", "Event 1", "origin1", status, "schema1", List.of("type1"),
                "user1", "2025-11-26", true, "row1", true
        );
        ClassificationV2DTO.Schema schema = new ClassificationV2DTO.Schema();
        schema.setSchemaName("schema1");
        schema.setSchemaId("schemaId1");
        schema.setSchemaInfo("info1");
        schema.setSelectedEventClassification(List.of(eventDTO));

        dto.setSelectedSchemas(List.of(schema));
        NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
        when(nodeConfigurationRepository.findByNodeIdAndPipelineId("node1", "pipe1"))
                .thenReturn(Optional.of(nodeConfig));

        when(classificationV2Repository.findByNodeIdAndPipeleineId("node1","pipe1"))
                .thenReturn(Optional.empty());

        SequenceGeneratorConfig mockSequenceGen = mock(SequenceGeneratorConfig.class);
        when(mockSequenceGen.generateId(anyString(), anyString(), anyString(), anyBoolean()))
                .thenReturn("12345");

        Field sequenceGenField = ClassificationServiceImpl.class.getDeclaredField("sequenceGeneratorConfig");
        sequenceGenField.setAccessible(true);
        sequenceGenField.set(classificationServiceImpl, mockSequenceGen);
        try (MockedStatic<ElasticIndexUtil> staticMock = Mockito.mockStatic(ElasticIndexUtil.class)) {
            staticMock.when(() -> ElasticIndexUtil.checkAndCreateIndex(anyString(), anyString(), any()))
                    .thenReturn(true);

            ResponseDTO response = classificationServiceImpl.saveClassification(dto);
            assertTrue(response.isSuccess());
            assertEquals("classification has been saved successfully.", response.getData());
        }
    }

    @Test
    void createElastiIndices_shouldCreateIndexSuccessfully() throws Exception {
        List<String> indices = List.of("ALERTS", "EVENTS");

        try (MockedStatic<ElasticIndexUtil> staticMock = Mockito.mockStatic(ElasticIndexUtil.class)) {
            staticMock.when(() -> ElasticIndexUtil.checkAndCreateIndex(anyString(), anyString(), any()))
                    .thenReturn(true);

            SequenceGeneratorConfig mockSeqConfig = mock(SequenceGeneratorConfig.class);
            when(mockSeqConfig.generateId(anyString(), anyString(), anyString(), anyBoolean()))
                    .thenReturn("generated-id-1");

            Field field = ClassificationServiceImpl.class.getDeclaredField("sequenceGeneratorConfig");
            field.setAccessible(true);
            field.set(classificationServiceImpl, mockSeqConfig);

            Method method = ClassificationServiceImpl.class.getDeclaredMethod("createElastiIndices", List.class);
            method.setAccessible(true);
            boolean result = (boolean) method.invoke(classificationServiceImpl, indices);

            assertTrue(result);
        }
    }


    @Test
    void calculatePercentage_shouldReturnCorrectValues() throws Exception {
        String sampleIndex = "sample_index";

        SearchResponse searchResponse = mock(SearchResponse.class);
        Terms terms = mock(Terms.class);
        Terms.Bucket bucketTrue = mock(Terms.Bucket.class);
        Terms.Bucket bucketFalse = mock(Terms.Bucket.class);

        @SuppressWarnings("unchecked")
        List<? extends Terms.Bucket> bucketList = List.of(bucketTrue, bucketFalse);


        Aggregations aggregations = mock(Aggregations.class);
        when(aggregations.get("classified_counts")).thenReturn(terms);
        when(searchResponse.getAggregations()).thenReturn(aggregations);

        Field clientField = ClassificationServiceImpl.class.getDeclaredField("restHighLevelClient");
        clientField.setAccessible(true);
        RestHighLevelClient mockClient = mock(RestHighLevelClient.class);
        when(mockClient.search(any(SearchRequest.class), any(RequestOptions.class))).thenReturn(searchResponse);
        clientField.set(classificationServiceImpl, mockClient);

        Method method = ClassificationServiceImpl.class.getDeclaredMethod("calculatePercentage", String.class);
        method.setAccessible(true);
        Map<String, Object> result = (Map<String, Object>) method.invoke(classificationServiceImpl, sampleIndex);

        assertEquals(0, result.get("classified"));
        assertEquals(0, result.get("unclassified"));
    }



	@Test
	void testDataClassification_ThrowsElasticCustomException_OnSearchIOException() throws Exception {

		ClassifyDTO classifyDTO = new ClassifyDTO();
		classifyDTO.setNodeId("node1");
		classifyDTO.setPreviousNodeId("prevNode1");
		classifyDTO.setPipelineId("pipeline1");

		ClassifyDTO.SchemaEventClassificationDTO schemaDto = new ClassifyDTO.SchemaEventClassificationDTO();
		schemaDto.setSchemaName("testSchema");
		schemaDto.setEventClassificationIds(List.of("HCCT577JVHV"));
		classifyDTO.setSchemaEventClassificationDTOList(Arrays.asList(schemaDto));

		NodeConfigurationDataEntity prevNode = new NodeConfigurationDataEntity();
		prevNode.setSampleIndexName("prev_index");

		when(nodeConfigurationRepository.findByNodeIdAndPipelineId("node1", "pipeline1")).thenReturn(Optional.empty());

		when(nodeConfigurationRepository.findByNodeIdAndPipelineId("prevNode1", "pipeline1"))
				.thenReturn(Optional.of(prevNode));

		EventClassificationEntity event = new EventClassificationEntity();
		BuilderMode builderMode = new BuilderMode();
		builderMode.setQuery("testQuery");
		event.setBuilderMode(builderMode);
		when(eventClassificationRepository.findAllByEventClassificationId(anyList())).thenReturn(Arrays.asList(event));

		when(parserService.queryStringParser(anyString())).thenReturn(QueryBuilders.matchAllQuery());

		try (MockedStatic<ElasticIndexUtil> util = Mockito.mockStatic(ElasticIndexUtil.class)) {

			util.when(() -> ElasticIndexUtil.deleteCustomIndex(anyString()))
					.thenReturn(new ResponseDTO(true, "deleted", null));

			util.when(() -> ElasticIndexUtil.customIndexCreation(anyString())).thenReturn(true);

			util.when(() -> ElasticIndexUtil.transferData(anyString(), anyString(), anyInt(), anyInt()))
					.thenReturn(true);

			when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
					.thenThrow(new IOException("test io error"));

			assertThrows(ElasticCustomException.class, () -> classificationServiceImpl.dataClassification(classifyDTO));
		}
	}

	@Test
	void testGetClassificationResult_Success() throws Exception {

		ClassificationResultDTO dto = new ClassificationResultDTO();
		dto.setNodeId("node1");
		dto.setPipelineId("pipeline1");
		dto.setSchemaName("schema1");
		dto.setClassificationLevel("all");

		NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
		nodeConfig.setSampleIndexName("sample-index");
		when(nodeConfigurationRepository.findByNodeIdAndPipelineId("node1", "pipeline1"))
				.thenReturn(Optional.of(nodeConfig));

		SearchHit hit = mock(SearchHit.class);
		Map<String, Object> sourceMap = new HashMap<>();
		sourceMap.put("field1", "value1");
		sourceMap.put("isClassified", true);
		when(hit.getSourceAsMap()).thenReturn(sourceMap);
		when(hit.getSortValues()).thenReturn(new Object[] { 123L });
		Aggregations aggregations = mock(Aggregations.class);
		ParsedLongTerms classifiedCountsAgg = mock(ParsedLongTerms.class);
		when(aggregations.get("classified_counts")).thenReturn(classifiedCountsAgg);

		SearchHits hits = mock(SearchHits.class);
		when(hits.getHits()).thenReturn(new SearchHit[] { hit });
		SearchResponse searchResponse = mock(SearchResponse.class);
		when(searchResponse.getAggregations()).thenReturn(aggregations);
		when(searchResponse.getHits()).thenReturn(hits);
		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(searchResponse);

		ClassificationServiceImpl spyService = Mockito.spy(classificationServiceImpl);
		ResponseDTO responseDTO = spyService.getClassificationResult(dto);

		assertTrue(responseDTO.isSuccess());
//		assertNotNull(responseDTO.getData());
		Map<String, Object> data = (Map<String, Object>) responseDTO.getData();
		assertEquals("123", data.get(Constants.SEARCH_AFTER_KEY));
		List<Map<String, Object>> classificationResult = (List<Map<String, Object>>) data.get("classification_result");
		assertEquals(1, classificationResult.size());
//		assertFalse(classificationResult.get(0).containsKey("isClassified"));
		assertEquals("value1", classificationResult.get(0).get("field1"));
	}

	@Test
	void testGetClassificationResult_NodeNotFound() {
		ClassificationResultDTO dto = new ClassificationResultDTO();
		dto.setNodeId("HCTC_566GC");
		dto.setPipelineId("Pid1");

		when(nodeConfigurationRepository.findByNodeIdAndPipelineId("HCTC_566GC", "Pid1")).thenReturn(Optional.empty());

		CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
			classificationServiceImpl.getClassificationResult(dto);
		});

		assertEquals("data.not.present", exception.getErrorMsg());
	}

}
