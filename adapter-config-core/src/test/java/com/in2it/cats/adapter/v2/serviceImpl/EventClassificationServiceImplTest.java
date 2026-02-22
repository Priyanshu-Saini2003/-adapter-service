package com.in2it.cats.adapter.v2.serviceImpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.apache.lucene.search.TotalHits;
import org.bson.Document;
import org.elasticsearch.action.admin.indices.alias.get.GetAliasesRequest;
import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.bulk.BulkResponse;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.GetAliasesResponse;
import org.elasticsearch.client.IndicesClient;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.core.CountRequest;
import org.elasticsearch.client.core.CountResponse;
import org.elasticsearch.client.indices.GetMappingsRequest;
import org.elasticsearch.client.indices.GetMappingsResponse;
import org.elasticsearch.cluster.metadata.MappingMetadata;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.aggregations.Aggregations;
import org.elasticsearch.search.aggregations.bucket.composite.CompositeAggregation;
import org.elasticsearch.search.aggregations.bucket.composite.ParsedComposite;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.CollectionCallback;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.convert.MongoConverter;
import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MultipartFile;

import com.in2it.cats.adapter.config.SequenceGeneratorConfig;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.EventClassificationListResponseDTO;
import com.in2it.cats.adapter.dto.GlobalSchemaNameDTO;
import com.in2it.cats.adapter.dto.PipelineResponseDTO;
import com.in2it.cats.adapter.dto.QueryPreviewRequestDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.RetentionPolicyDTO;
import com.in2it.cats.adapter.dto.SchemaResponseDTO;
import com.in2it.cats.adapter.entity.Indices;
import com.in2it.cats.adapter.entity.PipelineEntity;
import com.in2it.cats.adapter.entity.WarehouseIndexSetEntity;
import com.in2it.cats.adapter.enums.ConnectionStatusEnum;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.exception.ElasticCustomException;
import com.in2it.cats.adapter.master.entity.ConnectionMasterStatus;
import com.in2it.cats.adapter.master.entity.FrameworkMappingEntity;
import com.in2it.cats.adapter.repo.ConnectorMasterStatusRepo;
import com.in2it.cats.adapter.repo.FrameworkMappingRepository;
import com.in2it.cats.adapter.repo.PipelineRepository;
import com.in2it.cats.adapter.repo.WarehouseIndexSetRepository;
import com.in2it.cats.adapter.repo.v2.EventClassificationRepository;
import com.in2it.cats.adapter.repo.v2.EventClassificationTaggingRepository;
import com.in2it.cats.adapter.util.ElasticIndexUtil;
import com.in2it.cats.adapter.v2.dto.DataSuggestionDTO;
import com.in2it.cats.adapter.v2.dto.EventClassificationDTO;
import com.in2it.cats.adapter.v2.dto.FrameworkDropdownDTO;
import com.in2it.cats.adapter.v2.dto.FrameworkMappingDTO;
import com.in2it.cats.adapter.v2.entity.EventClassificationEntity;
import com.in2it.cats.workstation.elastic.module.service.ParserService;
import com.mongodb.client.AggregateIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;

import jakarta.servlet.http.HttpServletResponse;
@ExtendWith(MockitoExtension.class)
public class EventClassificationServiceImplTest {
	@InjectMocks
	private EventClassificationServiceImpl service;

	@Mock
	private WarehouseIndexSetRepository warehouseIndexSetRepository;

	@Mock
	private SequenceGeneratorConfig sequenceGenerator;

	@Mock
	private EventClassificationRepository eventClassificationRepository;

	@Mock
	private RestHighLevelClient restHighLevelClient;

	@Mock
	private MongoTemplate mongoTemplate;

	@Mock
	private ModelMapper modelMapper;

	@Mock
	private FrameworkMappingRepository frameworkMappingRepository;

	@Mock
	private EventClassificationTaggingRepository eventClassificationTaggingRepository;

	@Mock
	private PipelineRepository pipelineRepository;

	@Mock
	private ParserService parserService;

	@Mock
	private ConnectorMasterStatusRepo connectorMasterStatusRepo;
	
	@Mock
	private CountResponse countResponse;
	
	@Mock
	private SearchResponse searchResponse;
	
	@Mock
    private MongoConverter mongoConverter;

    @Mock
    private MongoCollection<Document> mongoCollection;

    @Mock
    private AggregateIterable<Document> aggregateIterable;

    @Mock
    private MongoCursor<Document> mongoCursor;

	@Test
	void testGetGlobalLevelSchemaName_withIndices() throws Exception {
		Indices index1 = new Indices();
		index1.setAlias("alias1");
		index1.setIndexName("index1");
		index1.setCustom(true);
		index1.setProcessDataInsert(true);

		Indices index2 = new Indices();
		index2.setAlias("alias2");
		index2.setIndexName("index2");
		index2.setCustom(true);
		index2.setProcessDataInsert(true);

		when(warehouseIndexSetRepository.findByPipelineIdNotNull()).thenReturn(List.of(
				new WarehouseIndexSetEntity(null, "pipeline1", null, List.of(index1), 1, 1, 1, 1, null, null, null),
				new WarehouseIndexSetEntity(null, "pipeline2", null, List.of(index2), 1, 1, 1, 1, null, null, null)));

		EventClassificationServiceImpl spyService = spy(service);
		doReturn(Map.of("alias1", "100", "alias2", "200")).when(spyService)
				.getDocCountForAliases(anySet());

		ResponseDTO response = spyService.getGlobalLevelSchemaName();

		assertEquals(true, response.isSuccess());
		Set<?> data = (Set<?>) response.getData();
		assertEquals(2, data.size());

		data.forEach(obj -> {
			GlobalSchemaNameDTO dto = (GlobalSchemaNameDTO) obj;
			assert (dto.getSchemaName().equals("alias1") || dto.getSchemaName().equals("alias2"));
			assert (dto.getIndexName().equals("index1") || dto.getIndexName().equals("index2"));
		});

	}

	@Test
	void testGetGlobalLevelSchemaName_withEmptyIndices() {
		when(warehouseIndexSetRepository.findByPipelineIdNotNull()).thenReturn(Collections.emptyList());
		ResponseDTO response = service.getGlobalLevelSchemaName();
		assertTrue(response.isSuccess());
		assertEquals(0, ((Set<GlobalSchemaNameDTO>) response.getData()).size());
	}

	@Test
	void testGetSignatureList_returnsNull() {
		var result = service.getSignatureList();
		assertNull(result, "Expected getSignatureList() to return null");
	}

	@Test
	void testDownloadCsvTemplate_writesCorrectCsv() throws Exception {
		HttpServletResponse response = mock(HttpServletResponse.class);
		StringWriter stringWriter = new StringWriter();
		PrintWriter printWriter = new PrintWriter(stringWriter);
		when(response.getWriter()).thenReturn(printWriter);

		service.downloadCsvTemplate(response);

		printWriter.flush();
		String output = stringWriter.toString();
		assertTrue(output.contains("fields,data_type,description"), "CSV header is incorrect");
	}

	@Test
	void testDownloadCsvTemplate_throwsCatsCustomException_onError() throws Exception {
		HttpServletResponse response = mock(HttpServletResponse.class);
		when(response.getWriter()).thenThrow(new RuntimeException("IO Error"));

		CatsCustomException exception = assertThrows(CatsCustomException.class,
				() -> service.downloadCsvTemplate(response));

		assertTrue(exception.getMessage().contains("Error writing CSV file"));
	}

	@Test
	void testUploadCsvFile_success() throws Exception {
	    String csvData = "field1,field2\nvalue1,value2\nvalue3,value4";
	    MultipartFile multipartFile = mock(MultipartFile.class);
	    when(multipartFile.getInputStream())
	            .thenReturn(new ByteArrayInputStream(csvData.getBytes(StandardCharsets.UTF_8)));

	    try (MockedStatic<ElasticIndexUtil> utilities = mockStatic(ElasticIndexUtil.class)) {

	        utilities.when(() -> ElasticIndexUtil.checkAndCreateIndex(
	                anyString(), anyString(), any(RetentionPolicyDTO.class)
	        )).thenReturn(true);

	        BulkResponse bulkResponse = mock(BulkResponse.class);
	        when(bulkResponse.hasFailures()).thenReturn(false);
	        when(restHighLevelClient.bulk(any(BulkRequest.class), eq(RequestOptions.DEFAULT)))
	                .thenReturn(bulkResponse);

	        ResponseDTO responseDTO = service.uploadCsvFile(multipartFile, "TestSchema");

	        assertTrue(responseDTO.isSuccess());
	        Map<String, Object> responseMap = (Map<String, Object>) responseDTO.getData();
	        assertEquals(2, responseMap.get(Constants.TOTAL_COUNT));
	        assertNotNull(responseMap.get("records"));
	    }
	}

	@Test
	void testUploadCsvFile_emptyFile_throwsException() throws Exception {
	    MultipartFile multipartFile = mock(MultipartFile.class);
	    when(multipartFile.getInputStream()).thenReturn(new ByteArrayInputStream("".getBytes()));

	    CatsCustomException exception =
	            assertThrows(CatsCustomException.class,
	                    () -> service.uploadCsvFile(multipartFile, "TestSchema"));

	    assertEquals(HttpStatus.BAD_REQUEST.toString(), exception.getErrorCode());
	}

	@Test
	void testUploadCsvFile_blankHeaders_throwsException() throws Exception {
	    String csvData = ",,,\nvalue1,value2";
	    MultipartFile multipartFile = mock(MultipartFile.class);
	    when(multipartFile.getInputStream())
	            .thenReturn(new ByteArrayInputStream(csvData.getBytes()));

	    CatsCustomException ex =
	            assertThrows(CatsCustomException.class,
	                    () -> service.uploadCsvFile(multipartFile, "TestSchema"));

	    assertEquals("file.uploading.error.blank.headers", ex.getErrorMsg());
	}

	@Test
	void testUploadCsvFile_noRecords_throwsException() throws Exception {
	    String csvData = "field1,field2\n";
	    MultipartFile multipartFile = mock(MultipartFile.class);
	    when(multipartFile.getInputStream())
	            .thenReturn(new ByteArrayInputStream(csvData.getBytes()));

	    CatsCustomException ex =
	            assertThrows(CatsCustomException.class,
	                    () -> service.uploadCsvFile(multipartFile, "TestSchema"));

	    assertEquals("file.uploading.error.no.data", ex.getErrorMsg());
	}

	@Test
	void testUploadCsvFile_indexCreationFails_throwsException() throws Exception {
	    String csvData = "field1,field2\nval1,val2";
	    MultipartFile multipartFile = mock(MultipartFile.class);
	    when(multipartFile.getInputStream())
	            .thenReturn(new ByteArrayInputStream(csvData.getBytes()));

	    try (MockedStatic<ElasticIndexUtil> utilities = mockStatic(ElasticIndexUtil.class)) {

	        utilities.when(() -> ElasticIndexUtil.checkAndCreateIndex(
	                anyString(), anyString(), any(RetentionPolicyDTO.class)
	        )).thenReturn(false);

	        CatsCustomException ex =
	                assertThrows(CatsCustomException.class,
	                        () -> service.uploadCsvFile(multipartFile, "TestSchema"));

	        assertEquals("fail.to.create.index", ex.getErrorMsg());
	    }
	}

	@Test
	void testUploadCsvFile_bulkFailure_throwsException() throws Exception {
	    String csvData = "field1,field2\nval1,val2";
	    MultipartFile multipartFile = mock(MultipartFile.class);
	    when(multipartFile.getInputStream())
	            .thenReturn(new ByteArrayInputStream(csvData.getBytes()));

	    try (MockedStatic<ElasticIndexUtil> utilities = mockStatic(ElasticIndexUtil.class)) {

	        utilities.when(() -> ElasticIndexUtil.checkAndCreateIndex(
	                anyString(), anyString(), any(RetentionPolicyDTO.class)
	        )).thenReturn(true);

	        BulkResponse bulkResponse = mock(BulkResponse.class);
	        when(bulkResponse.hasFailures()).thenReturn(true);
	        when(bulkResponse.buildFailureMessage()).thenReturn("failed");

	        when(restHighLevelClient.bulk(any(BulkRequest.class), eq(RequestOptions.DEFAULT)))
	                .thenReturn(bulkResponse);

	        CatsCustomException ex =
	                assertThrows(CatsCustomException.class,
	                        () -> service.uploadCsvFile(multipartFile, "TestSchema"));

	        assertEquals("elasticsearch.bulk.failure", ex.getErrorMsg());
	    }
	}

	@Test
	void testUploadCsvFile_ioException_throwsException() throws Exception {
	    MultipartFile multipartFile = mock(MultipartFile.class);
	    when(multipartFile.getInputStream()).thenThrow(new IOException("test"));

	    CatsCustomException ex =
	            assertThrows(CatsCustomException.class,
	                    () -> service.uploadCsvFile(multipartFile, "TestSchema"));

	    assertEquals("file.uploading.error", ex.getErrorMsg());
	}



//@Test
    void testFetchDocumentsByAlias_Reflection_Success() throws Exception {

        GetAliasesResponse aliasResponse = mock(GetAliasesResponse.class);
        Map<String, Set<Object>> aliasMap = Map.of("index-1", Set.of());
        when(aliasResponse.getAliases()).thenReturn((Map) aliasMap);
        
        IndicesClient indicesClient = mock(IndicesClient.class);
        when(restHighLevelClient.indices()).thenReturn(indicesClient);
        when(indicesClient.getAlias(any(GetAliasesRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(aliasResponse);
        
        // Mock mappings response
        GetMappingsResponse mappingsResponse = mock(GetMappingsResponse.class);
        MappingMetadata mappingMetadata = mock(MappingMetadata.class);
        when(mappingMetadata.getSourceAsMap()).thenReturn(Map.of("properties", Map.of("a", Map.of("type", "text"))));
        when(mappingsResponse.mappings()).thenReturn(Map.of("index-1", mappingMetadata));
        when(indicesClient.getMapping(any(GetMappingsRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(mappingsResponse);
        
        CountResponse countResponse = mock(CountResponse.class);
        when(countResponse.getCount()).thenReturn(2L);
        when(restHighLevelClient.count(any(CountRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(countResponse);

        SearchHit hit = mock(SearchHit.class);
        when(hit.getSourceAsMap()).thenReturn(Map.of("a", "1"));
        when(hit.getSortValues()).thenReturn(new Object[]{"nextKey"});

        SearchHits hits = mock(SearchHits.class);
        when(hits.getHits()).thenReturn(new SearchHit[]{hit});
        when(searchResponse.getHits()).thenReturn(hits);

        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(searchResponse);

        Method method = EventClassificationServiceImpl.class.getDeclaredMethod("fetchDocumentsByAlias", String.class, int.class, String.class);
        method.setAccessible(true);

        @SuppressWarnings("unchecked")
       Map<String, Object> result =(Map<String, Object>) method.invoke(service, "indexAlias", 10, null);

    }
	
	
	
	//@Test
    void testGetSchemaDocumentInfo_UsesPrivateMethod() throws Exception {

        SchemaResponseDTO dto = new SchemaResponseDTO("alias1", 10, null);

        GetAliasesResponse aliasResponse = mock(GetAliasesResponse.class);
        when(aliasResponse.getAliases()).thenReturn(Map.of("alias1", Set.of()));

        IndicesClient indicesClient = mock(IndicesClient.class);
        when(restHighLevelClient.indices()).thenReturn(indicesClient);
        when(indicesClient.getAlias(any(GetAliasesRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(aliasResponse);

        // Mock mappings response
        GetMappingsResponse mappingsResponse = mock(GetMappingsResponse.class);
        MappingMetadata mappingMetadata = mock(MappingMetadata.class);
        when(mappingMetadata.getSourceAsMap()).thenReturn(Map.of("properties", Map.of("x", Map.of("type", "text"))));
        when(mappingsResponse.mappings()).thenReturn(Map.of("alias1", mappingMetadata));
        when(indicesClient.getMapping(any(GetMappingsRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(mappingsResponse);

        when(countResponse.getCount()).thenReturn(5L);
        when(restHighLevelClient.count(any(CountRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(countResponse);

        SearchHit hit = mock(SearchHit.class);
        when(hit.getSourceAsMap()).thenReturn(Map.of("x", "y"));
        when(hit.getSortValues()).thenReturn(new Object[]{"SA"});

        SearchHits hits = mock(SearchHits.class);
        when(hits.getHits()).thenReturn(new SearchHit[]{hit});
        when(searchResponse.getHits()).thenReturn(hits);

        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(searchResponse);

        ResponseDTO response = service.getSchemaDocumentInfo(dto);

        assertTrue(response.isSuccess());
        Map<String, Object> data = (Map<String, Object>) response.getData();


    }
	
	//@Test
	void testGetSchemaDocumentInfo_FallbackAliasUsed() throws Exception {

	    SchemaResponseDTO dto = new SchemaResponseDTO("alias1", 10, null);

	    GetAliasesResponse firstAliasResponse = mock(GetAliasesResponse.class);
	    when(firstAliasResponse.getAliases()).thenReturn(Map.of("index-1", Set.of()));


	    IndicesClient indicesClient = mock(IndicesClient.class);
	    when(restHighLevelClient.indices()).thenReturn(indicesClient);

	    when(indicesClient.getAlias(any(GetAliasesRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(firstAliasResponse);
	    
	    // Mock mappings response for primary alias
	    GetMappingsResponse mappingsResponse = mock(GetMappingsResponse.class);
	    MappingMetadata mappingMetadata = mock(MappingMetadata.class);
	    when(mappingMetadata.getSourceAsMap()).thenReturn(Map.of("properties", Map.of("key", Map.of("type", "text"))));
	    when(mappingsResponse.mappings()).thenReturn(Map.of("index-1", mappingMetadata));
	    when(indicesClient.getMapping(any(GetMappingsRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(mappingsResponse);
	    
	    when(countResponse.getCount()).thenReturn(0L).thenReturn(3L);
	    when(restHighLevelClient.count(any(CountRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(countResponse);

	    SearchHit hit = mock(SearchHit.class);
	    when(hit.getSourceAsMap()).thenReturn(Map.of("key", "val"));
	    when(hit.getSortValues()).thenReturn(new Object[]{"SA"});

	    SearchHits hits = mock(SearchHits.class);
	    when(hits.getHits()).thenReturn(new SearchHit[]{hit});
	    when(searchResponse.getHits()).thenReturn(hits);

	    when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(searchResponse);

	    ResponseDTO res = service.getSchemaDocumentInfo(dto);

	    Map<String, Object> result = (Map<String, Object>) res.getData();

	}
	
	@Test
	void testFetchDocumentsByAlias_EmptyIndices_ThrowsException() throws Exception {

	    GetAliasesResponse aliasResponse = mock(GetAliasesResponse.class);
	    when(aliasResponse.getAliases()).thenReturn(Collections.emptyMap());

	    IndicesClient indicesClient = mock(IndicesClient.class);
	    when(restHighLevelClient.indices()).thenReturn(indicesClient);
	    when(indicesClient.getAlias(any(GetAliasesRequest.class), eq(RequestOptions.DEFAULT)))
	            .thenReturn(aliasResponse);

	    Method method = EventClassificationServiceImpl.class.getDeclaredMethod(
	            "fetchDocumentsByAlias", String.class, int.class, String.class);
	    method.setAccessible(true);

	    InvocationTargetException ex = assertThrows(InvocationTargetException.class,() -> method.invoke(service, "alias", 10, null));

	    Throwable cause = ex.getCause();

	    assertTrue(cause instanceof CatsCustomException);
	    assertTrue(cause.getMessage().contains("Indices not present for alias"));
	}

	
//@Test
	void testFetchDocumentsByAlias_WithSearchAfter() throws Exception {

	    GetAliasesResponse aliasResponse = mock(GetAliasesResponse.class);
	    when(aliasResponse.getAliases()).thenReturn(Map.of("index-1", Set.of()));

	    IndicesClient indicesClient = mock(IndicesClient.class);
	    when(restHighLevelClient.indices()).thenReturn(indicesClient);
	    when(indicesClient.getAlias(any(GetAliasesRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(aliasResponse);

	    // Mock mappings response
	    GetMappingsResponse mappingsResponse = mock(GetMappingsResponse.class);
	    MappingMetadata mappingMetadata = mock(MappingMetadata.class);
	    when(mappingMetadata.getSourceAsMap()).thenReturn(Map.of("properties", Map.of("field1", Map.of("type", "text"))));
	    when(mappingsResponse.mappings()).thenReturn(Map.of("index-1", mappingMetadata));
	    when(indicesClient.getMapping(any(GetMappingsRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(mappingsResponse);

	    CountResponse countResponse = mock(CountResponse.class);
	    when(countResponse.getCount()).thenReturn(10L);
	    when(restHighLevelClient.count(any(CountRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(countResponse);

	    SearchHit hit = mock(SearchHit.class);
	    when(hit.getSourceAsMap()).thenReturn(Map.of("a", "b"));
	    when(hit.getSortValues()).thenReturn(new Object[]{"afterValue"});

	    SearchHits hits = mock(SearchHits.class);
	    when(hits.getHits()).thenReturn(new SearchHit[]{hit});
	    when(searchResponse.getHits()).thenReturn(hits);

	    when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(searchResponse);

	    Method method = EventClassificationServiceImpl.class.getDeclaredMethod("fetchDocumentsByAlias", String.class, int.class, String.class);
	    method.setAccessible(true);

	    Map<String, Object> result =(Map<String, Object>) method.invoke(service, "alias", 10, "prevValue");

	    assertEquals("afterValue", result.get("search_after"));

	}

	@Test
	void testGetSchemaDocumentInfo_ThrowsCatsCustomException() {

	    SchemaResponseDTO dto = new SchemaResponseDTO("alias", 10, null);

	    when(restHighLevelClient.indices()).thenThrow(new RuntimeException("boom"));

	    CatsCustomException ex = assertThrows(CatsCustomException.class,() -> service.getSchemaDocumentInfo(dto));

	    assertTrue(ex.getMessage().contains("Indices not present for alias"));
	}

	@Test
	void testCreateEventClassification_createNew_success() {
		when(sequenceGenerator.generateId(anyString(), anyString(), anyString(), eq(true))).thenReturn("EVXX001");

		List<EventClassificationDTO.SchemaName> schemaList = List
				.of(new EventClassificationDTO.SchemaName(true, "schema1", "index1"));

		EventClassificationDTO.BuilderMode builderMode = new EventClassificationDTO.BuilderMode("mode",
				List.of("header1", "header2"), "queryString", null);

		EventClassificationDTO.EventClassificationTagging tagging = new EventClassificationDTO.EventClassificationTagging(
				List.of("cat1"), List.of("sub1"), List.of("low1"), List.of("type1"), "group1");

		EventClassificationDTO dto = new EventClassificationDTO(null, "TestEvent", schemaList, builderMode, null,
				tagging, "frameworkX", List.of(), true);

		when(eventClassificationRepository.save(any(EventClassificationEntity.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));

		ResponseDTO response = service.createEventClassification(dto);

		assertTrue(response.isSuccess());
		assertEquals("Event Classification Created Successfully!",
				((java.util.Map<?, ?>) response.getData()).get("msg"));

	}

	@Test
	void testCreateEventClassification_updateExisting_success() {
		EventClassificationEntity existingEntity = new EventClassificationEntity();
		existingEntity.setId("existing-id");
		existingEntity.setEventClassificationName("OldName");

		when(eventClassificationRepository.findById("existing-id")).thenReturn(Optional.of(existingEntity));

		EventClassificationDTO.BuilderMode builderMode = new EventClassificationDTO.BuilderMode("mode",
				List.of("header1", "header2"), "queryString", null);

		EventClassificationDTO.EventClassificationTagging tagging = new EventClassificationDTO.EventClassificationTagging(
				List.of("cat1"), List.of("sub1"), List.of("low1"), List.of("type1"), "group1");

		List<EventClassificationDTO.SchemaName> schemaList = List
				.of(new EventClassificationDTO.SchemaName(true, "schema1", "index1"));

		EventClassificationDTO dto = new EventClassificationDTO("existing-id", "UpdatedEvent", schemaList, builderMode,
				null, tagging, "frameworkY", List.of("tech1"), false);

		when(eventClassificationRepository.save(any(EventClassificationEntity.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));

		ResponseDTO response = service.createEventClassification(dto);

		assertTrue(response.isSuccess());
		assertEquals("Event Classification Updated Successfully!", ((Map<?, ?>) response.getData()).get("msg"));
		assertEquals("Your event classification rule has been updated and is now active",
				((Map<?, ?>) response.getData()).get("description"));

	}

	@Test
	void testCreateEventClassification_invalidName_throwsException() {
		List<EventClassificationDTO.SchemaName> schemaList = List
				.of(new EventClassificationDTO.SchemaName(true, "schema1", "index1"));

		EventClassificationDTO.BuilderMode builderMode = new EventClassificationDTO.BuilderMode("mode",
				List.of("header1"), "query", null);

		EventClassificationDTO.EventClassificationTagging tagging = new EventClassificationDTO.EventClassificationTagging(
				List.of("cat1"), List.of("sub1"), List.of("low1"), List.of("type1"), "group1");

		EventClassificationDTO dto = new EventClassificationDTO(null, "Invalid@Name!", schemaList, builderMode, null,
				tagging, "frameworkX", List.of("tech1"), true);

		CatsCustomException exception = assertThrows(CatsCustomException.class,
				() -> service.createEventClassification(dto));

		assertEquals(HttpStatus.BAD_REQUEST.toString(), exception.getErrorCode());
		assertTrue(exception.getMessage().contains("special characters"));
	}

	@Test
	void testIsEventClassificationNameExists_returnsTrue() {
		String name = "TestEvent";
		when(eventClassificationRepository.existsByEventClassificationName(name)).thenReturn(true);

		boolean result = service.isEventClassificationNameExists(name);

		assertTrue(result);
	}

	@Test
	void testIsEventClassificationNameExists_returnsFalse() {
		String name = "NonExistingEvent";
		when(eventClassificationRepository.existsByEventClassificationName(name)).thenReturn(false);

		boolean result = service.isEventClassificationNameExists(name);

		assertFalse(result);
	}
	
	@Test
	void testCreateEventClassification_updateNonExisting_throwsCatsCustomException() {
	    EventClassificationDTO dto = new EventClassificationDTO("non-existing-id","SomeEvent",List.of(new EventClassificationDTO.SchemaName(true, "schema1", "index1")),new EventClassificationDTO.BuilderMode("mode", List.of("header1"), "query", null),null,new EventClassificationDTO.EventClassificationTagging(List.of("cat1"), List.of("sub1"), List.of("low1"), List.of("type1"), "group1"),"frameworkX",List.of(),false);

	    when(eventClassificationRepository.findById("non-existing-id")).thenReturn(Optional.empty());

	    CatsCustomException exception = assertThrows(CatsCustomException.class,() -> service.createEventClassification(dto));

	    assertEquals("data.does.not.exist", exception.getErrorMsg());
	}

	@Test
	void testCreateEventClassification_withClearCondition_success() {
	    EventClassificationDTO.EventClearCondition clearConditionDTO = new EventClassificationDTO.EventClearCondition("mode",List.of("header1"),"query",10,"SECONDS",true,"AND",true,1,true,"builderData");

	    EventClassificationDTO dto = new EventClassificationDTO(null,"TestEvent",List.of(new EventClassificationDTO.SchemaName(true, "schema1", "index1")),new EventClassificationDTO.BuilderMode("mode", List.of("header1"), "query", null),clearConditionDTO,new EventClassificationDTO.EventClassificationTagging(List.of("cat1"), List.of("sub1"), List.of("low1"), List.of("type1"), "group1"),"frameworkX",List.of(),true);

	    when(sequenceGenerator.generateId(anyString(), anyString(), anyString(), eq(true))).thenReturn("EVXX001");
	    when(eventClassificationRepository.save(any(EventClassificationEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

	    ResponseDTO response = service.createEventClassification(dto);

	    assertTrue(response.isSuccess());
	    assertEquals("Event Classification Created Successfully!", ((Map<?, ?>) response.getData()).get("msg"));
	}

	@Test
	void testExtractCodeFromName_multipleUppercase() throws Exception {
	    Method method = EventClassificationServiceImpl.class.getDeclaredMethod("extractCodeFromName", String.class);
	    method.setAccessible(true);

	    String result = (String) method.invoke(service, "TestEvent");
	    assertEquals("TE", result);
	}

	@Test
	void testExtractCodeFromName_singleUppercase() throws Exception {
	    Method method = EventClassificationServiceImpl.class.getDeclaredMethod("extractCodeFromName", String.class);
	    method.setAccessible(true);

	    String result = (String) method.invoke(service, "tEvent");
	    assertEquals("ET", result);
	}

	@Test
	void testExtractCodeFromName_noUppercase() throws Exception {
	    Method method = EventClassificationServiceImpl.class.getDeclaredMethod("extractCodeFromName", String.class);
	    method.setAccessible(true);

	    String result = (String) method.invoke(service, "event");
	    assertEquals("EV", result);
	}


	@Test
	void testFrameworkMappingWithSerarch_searchEmpty() {
		String search = "";
		String frameworkName = "TestFramework";

		FrameworkMappingEntity entity = new FrameworkMappingEntity();
		entity.setFrameWorkName(frameworkName);

		FrameworkMappingDTO dto = new FrameworkMappingDTO();
		dto.setFrameWorkName(frameworkName);

		when(frameworkMappingRepository.findAllByFrameWorkName(frameworkName)).thenReturn(List.of(entity));
		when(modelMapper.map(entity, FrameworkMappingDTO.class)).thenReturn(dto);

		ResponseDTO response = service.frameworkMappingWithSerarch(search, frameworkName);

		assertTrue(response.isSuccess());
		List<?> dataList = (List<?>) response.getData();
		assertEquals(1, dataList.size());
		FrameworkMappingDTO resultDto = (FrameworkMappingDTO) dataList.get(0);
		assertEquals(frameworkName, resultDto.getFrameWorkName());
	}
	
	@Test
	void testFrameworkMappingWithSearch_WhenSearchProvided() throws Exception {

	    FrameworkMappingEntity entity = new FrameworkMappingEntity();
	    entity.setFrameWorkName("MITRE");

	    EventClassificationServiceImpl spyService = spy(service);

	    MongoConverter mockConverter = mock(MongoConverter.class);

	    when(mongoTemplate.execute(eq("MASTER_DATA_FRAMEWORK_MAPPING"), any(CollectionCallback.class)))
	            .thenAnswer(invocation -> {
	                CollectionCallback<?> callback = invocation.getArgument(1);
	                return List.of(entity);   // return our expected data
	            });

	    when(modelMapper.map(any(FrameworkMappingEntity.class), eq(FrameworkMappingDTO.class)))
	            .thenReturn(new FrameworkMappingDTO());

	    Method privateMethod = EventClassificationServiceImpl.class.getDeclaredMethod(
	            "searchFrameworkMatchingOnly", String.class);
	    privateMethod.setAccessible(true);

	    @SuppressWarnings("unchecked")
	    List<FrameworkMappingEntity> result =
	            (List<FrameworkMappingEntity>) privateMethod.invoke(spyService, "abc");

	    assertNotNull(result);
	    assertEquals(1, result.size());
	    assertEquals("MITRE", result.get(0).getFrameWorkName());

	    ResponseDTO response = spyService.frameworkMappingWithSerarch("abc", "MITRE");

	    assertNotNull(response);
	    assertTrue(response.isSuccess());
	    assertEquals(1, ((List<?>) response.getData()).size());
	}



	@Test
	void testGetEventCategoryDropdown_success() {
		List<String> mockCategories = List.of("Category1", "Category2", "Category3");

		when(eventClassificationTaggingRepository.findDistinctEventCategories()).thenReturn(mockCategories);

		ResponseDTO response = service.getEventCategoryDropdown();

		assertTrue(response.isSuccess());
		List<String> data = (List<String>) response.getData();
		assertEquals(3, data.size());
		assertEquals("Category1", data.get(0));
		assertEquals("Category2", data.get(1));
		assertEquals("Category3", data.get(2));

	}

	@Test
	void testGetAssociatedSubcategoryDropdown_success() {
		List<String> categories = List.of("Category1");
		List<String> mockSubcategories = List.of("Sub1", "Sub2");

		when(eventClassificationTaggingRepository.findAllAssociatedSubcategory(categories))
				.thenReturn(mockSubcategories);

		ResponseDTO response = service.getAssociatedSubcategoryDropdown(categories);

		assertTrue(response.isSuccess());
		List<String> data = (List<String>) response.getData();
		assertEquals(2, data.size());
		assertEquals("Sub1", data.get(0));
		assertEquals("Sub2", data.get(1));

	}

	@Test
	void testGetLowLevelCategoryDropdown_success() {
		List<String> categories = List.of("Category1");
		List<String> subcategories = List.of("Sub1");
		List<String> mockLowLevelCategories = List.of("Low1", "Low2");

		when(eventClassificationTaggingRepository.findAllLowLevelCategory(categories, subcategories))
				.thenReturn(mockLowLevelCategories);

		ResponseDTO response = service.getLowLevelCategoryDropdown(categories, subcategories);

		assertTrue(response.isSuccess());
		List<String> data = (List<String>) response.getData();
		assertEquals(2, data.size());
		assertEquals("Low1", data.get(0));
		assertEquals("Low2", data.get(1));

	}

	@Test
	void testGetEventTypeDropdown_success() {
		List<String> categories = List.of("Category1");
		List<String> subcategories = List.of("Sub1");
		List<String> lowLevelCategories = List.of("Low1");
		List<String> mockEventTypes = List.of("Type1", "Type2");

		when(eventClassificationTaggingRepository.findAllEventType(categories, subcategories, lowLevelCategories))
				.thenReturn(mockEventTypes);

		ResponseDTO response = service.getEventTypeDropdown(categories, subcategories, lowLevelCategories);

		assertTrue(response.isSuccess());
		List<String> data = (List<String>) response.getData();
		assertEquals(2, data.size());
		assertEquals("Type1", data.get(0));
		assertEquals("Type2", data.get(1));

	}

	@Test
	void testEventclassificationEnableDisable_enable_success() {
		String eventId = "EV123";
		EventClassificationEntity entity = new EventClassificationEntity();
		entity.setEventClassificationId(eventId);
		entity.setDeleted(false);

		when(eventClassificationRepository.findByEventClassificationIdAndIsDeleted(eventId, false)).thenReturn(entity);
		when(eventClassificationRepository.save(any(EventClassificationEntity.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));

		ResponseDTO response = service.eventclassificationEnableDisable(eventId, true);

		assertTrue(response.isSuccess());
		Map<String, String> data = (Map<String, String>) response.getData();
		assertEquals("Enable", data.get("title"));
		assertEquals("The classification has been successfully enable. ", data.get("discription"));
		assertEquals(ConnectionStatusEnum.ENABLE.getValue(), entity.getStatus());
		assertTrue(entity.isTrigger());

	}

	@Test
	void testEventclassificationEnableDisable_disable_success() {
		String eventId = "EV123";
		EventClassificationEntity entity = new EventClassificationEntity();
		entity.setEventClassificationId(eventId);
		entity.setDeleted(false);

		Set<String> pipelineIds = Set.of("PIPE1", "PIPE2");

		EventClassificationServiceImpl spyService = spy(service);
		doReturn(pipelineIds).when(spyService).getPipelineIdsByEventId(eventId);

		when(eventClassificationRepository.findByEventClassificationIdAndIsDeleted(eventId, false)).thenReturn(entity);
		when(pipelineRepository.existsByPipelineIdInAndPipelineStatus(pipelineIds,
				ConnectionStatusEnum.LIVE.getValue())).thenReturn(false);
		when(eventClassificationRepository.save(any(EventClassificationEntity.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));

		ResponseDTO response = spyService.eventclassificationEnableDisable(eventId, false);

		assertTrue(response.isSuccess());
		Map<String, String> data = (Map<String, String>) response.getData();
		assertEquals("Disable", data.get("title"));
		assertEquals("The event classification has been successfully disable.", data.get("discription"));
		assertEquals(ConnectionStatusEnum.DISABLE.getValue(), entity.getStatus());
		assertFalse(entity.isTrigger());

	}

	@Test
	void testEventclassificationEnableDisable_entityNotFound_throwsException() {
		String eventId = "EV999";

		when(eventClassificationRepository.findByEventClassificationIdAndIsDeleted(eventId, false)).thenReturn(null);

		CatsCustomException exception = assertThrows(CatsCustomException.class,
				() -> service.eventclassificationEnableDisable(eventId, true));

		assertEquals("404 NOT_FOUND", exception.getErrorCode());
		assertTrue(exception.getMessage().contains("event ID not found"));
	}

	@Test
	void testEventclassificationEnableDisable_disablePipelineLive_throwsException() {
		String eventId = "EV123";
		EventClassificationEntity entity = new EventClassificationEntity();
		entity.setEventClassificationId(eventId);
		entity.setDeleted(false);

		Set<String> pipelineIds = Set.of("PIPE1", "PIPE2");

		EventClassificationServiceImpl spyService = spy(service);
		doReturn(pipelineIds).when(spyService).getPipelineIdsByEventId(eventId);

		when(eventClassificationRepository.findByEventClassificationIdAndIsDeleted(eventId, false)).thenReturn(entity);
		when(pipelineRepository.existsByPipelineIdInAndPipelineStatus(pipelineIds,
				ConnectionStatusEnum.LIVE.getValue())).thenReturn(true);

		CatsCustomException exception = assertThrows(CatsCustomException.class,
				() -> spyService.eventclassificationEnableDisable(eventId, false));

		assertEquals("400 BAD_REQUEST", exception.getErrorCode());
		assertTrue(exception.getMessage().contains("Before delete disable event classification and pause pipeline"));
	}


	@Test
	void testAndPreview_invalidQuery_throwsCatsCustomException() throws Exception {
		QueryPreviewRequestDTO dto = new QueryPreviewRequestDTO();
		dto.setSchemaName("test_schema");
		dto.setQuery("invalid_query");

		when(parserService.queryStringParser("invalid_query")).thenThrow(new RuntimeException("parse error"));

		CatsCustomException exception = assertThrows(CatsCustomException.class,
				() -> service.testAndPreview(dto, 0, 10));
		assertTrue(exception.getMessage().contains("search query is invalid"));
	}

	@Test
	void testAndPreview_ioException_throwsElasticCustomException() throws Exception {
		QueryPreviewRequestDTO dto = new QueryPreviewRequestDTO();
		dto.setSchemaName("test_schema");
		dto.setQuery("field:value");

		QueryBuilder mockQueryBuilder = mock(QueryBuilder.class);
		when(parserService.queryStringParser("field:value")).thenReturn(mockQueryBuilder);

		when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
				.thenThrow(new IOException("connection error"));

		ElasticCustomException exception = assertThrows(ElasticCustomException.class,
				() -> service.testAndPreview(dto, 0, 10));
		assertTrue(exception.getMessage().contains("connection error"));
	}
	
	//@Test
	void testAndPreview_successfulQuery_returnsResponseDTO() throws Exception {
	    QueryPreviewRequestDTO dto = new QueryPreviewRequestDTO();
	    dto.setSchemaName("test_schema");
	    dto.setQuery("field:value");

	    QueryBuilder mockQueryBuilder = mock(QueryBuilder.class);
	    when(parserService.queryStringParser("field:value")).thenReturn(mockQueryBuilder);

	    SearchHit mockHit = mock(SearchHit.class);
	    Map<String, Object> sourceMap = new HashMap<>();
	    sourceMap.put("field", "value");
	    when(mockHit.getSourceAsMap()).thenReturn(sourceMap);

	    TotalHits totalHits = new TotalHits(1L, TotalHits.Relation.EQUAL_TO);

	    SearchHits searchHits = new SearchHits(new SearchHit[]{mockHit}, totalHits, 1.0f);

	    SearchResponse mockSearchResponse = mock(SearchResponse.class);
	    when(mockSearchResponse.getHits()).thenReturn(searchHits);

	    when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
	            .thenReturn(mockSearchResponse);

	    ResponseDTO response = service.testAndPreview(dto, 0, 10);

	    assertNotNull(response);
	    assertTrue(response.isSuccess());
	    assertNotNull(response.getData());

	    @SuppressWarnings("unchecked")
	    Map<String, Object> responseData = (Map<String, Object>) response.getData();
	    assertEquals(1L, responseData.get(Constants.TOTAL_COUNT));
	    List<Map<String, Object>> documents = (List<Map<String, Object>>) responseData.get(Constants.DOCUMENT);
	    assertEquals(1, documents.size());
	    assertEquals("value", documents.get(0).get("field"));
	}

	@Test
	void testEventclassificationDelete_Success() {
		String eventId = "event123";
		EventClassificationEntity entity = new EventClassificationEntity();
		entity.setEventClassificationId(eventId);
		entity.setStatus(ConnectionStatusEnum.DISABLE.getValue());
		entity.setDeleted(false);

		when(eventClassificationRepository.findByEventClassificationIdAndIsDeleted(eventId, false)).thenReturn(entity);
		when(eventClassificationRepository.save(entity)).thenReturn(entity);

		ResponseDTO responseDTO = service.eventclassificationDelete(eventId);

		assertTrue(responseDTO.isSuccess());
		HashMap<String, String> data = (HashMap<String, String>) responseDTO.getData();
		assertEquals("Delete classifiaction", data.get("title"));
		assertEquals("Classification has been successfully deleted.", data.get("discription"));
		assertTrue(entity.isDeleted());

	}

	@Test
	void testEventclassificationDelete_NotFound() {
		String eventId = "event123";
		when(eventClassificationRepository.findByEventClassificationIdAndIsDeleted(eventId, false)).thenReturn(null);

		CatsCustomException exception = assertThrows(CatsCustomException.class,
				() -> service.eventclassificationDelete(eventId));

		assertTrue(exception.getMessage().contains("event ID not found"));
	}

	@Test
	void testEventclassificationDelete_InvalidStatus() {
		String eventId = "event123";
		EventClassificationEntity entity = new EventClassificationEntity();
		entity.setEventClassificationId(eventId);
		entity.setStatus(ConnectionStatusEnum.ENABLE.getValue());
		entity.setDeleted(false);

		when(eventClassificationRepository.findByEventClassificationIdAndIsDeleted(eventId, false)).thenReturn(entity);

		CatsCustomException exception = assertThrows(CatsCustomException.class,
				() -> service.eventclassificationDelete(eventId));

		assertTrue(exception.getMessage().contains("Before delete disable event classification"));
	}

	@Test
	void testCloneEventClassification_Success() {
		String originalId = "event123";
		EventClassificationEntity existingEntity = new EventClassificationEntity();
		existingEntity.setEventClassificationId(originalId);
		existingEntity.setEventClassificationName("TestEvent");

		String generatedId = "EventInstance_001";
		when(eventClassificationRepository.findById(originalId)).thenReturn(Optional.of(existingEntity));
		when(sequenceGenerator.generateId(anyString(), anyString(), anyString(), eq(true))).thenReturn(generatedId);
		when(eventClassificationRepository.save(any(EventClassificationEntity.class))).thenReturn(existingEntity);

		ResponseDTO responseDTO = service.cloneEventClassification(originalId);

		assertTrue(responseDTO.isSuccess());
		assertEquals("The event classification has been cloned successfully.", responseDTO.getData());
		assertEquals(generatedId, existingEntity.getEventClassificationId());
		assertEquals("TestEvent_CL", existingEntity.getEventClassificationName());
		assertEquals("User", existingEntity.getOrigin());
		assertNull(existingEntity.getId());

	}

	@Test
	void testCloneEventClassification_NotFound() {
		String originalId = "event123";
		when(eventClassificationRepository.findById(originalId)).thenReturn(Optional.empty());

		CatsCustomException exception = assertThrows(CatsCustomException.class,
				() -> service.cloneEventClassification(originalId));

		assertTrue(exception.getMessage().contains("Event classification dose not found"));
	}

	@Test
    void testGetEventClassificationList_withoutSchemaName_returnsAll() throws Exception {
		String schemaName = "";
	    int page = 0;
	    int size = 10;
	    String searchKey = null;

	    Pageable pageable = PageRequest.of(page, size, Sort.by("updated_on").descending());
	    
        EventClassificationEntity entity = new EventClassificationEntity();
        entity.setId("1");
        entity.setStatus("ACTIVE");
        entity.setEventClassificationId("EC101");
        entity.setEventClassificationName("Network Alert");
        entity.setOrigin("System");

        EventClassificationEntity.SchemaName schema = new EventClassificationEntity.SchemaName();
        schema.setFlag(true);
        schema.setSchema("TEST_SCHEMA");
        schema.setIndexName("test-index");
        entity.setSchemaName(List.of(schema));

        EventClassificationEntity.EventClassificationTagging tagging = new EventClassificationEntity.EventClassificationTagging();
        tagging.setCategory(List.of("Security"));
        tagging.setAssociatedSubCategory(List.of("Network"));
        tagging.setLowlevelCategory(List.of("LowLevel"));
        tagging.setEventType(List.of("TYPE1"));
        tagging.setGroupBy("GROUP1");
        entity.setEventClassificationTagging(tagging);
        
        entity.setCreatedBy("admin");
        entity.setCreatedOn(LocalDateTime.now());
        entity.setUpdatedOn(LocalDateTime.now());
        entity.setDeleted(false);

        ConnectionMasterStatus status = new ConnectionMasterStatus();
        status.setName("ACTIVE");
        status.setIcon("icon.png");
        when(connectorMasterStatusRepo.findByName("ACTIVE")).thenReturn(status);
        
        List<EventClassificationEntity> entityList = List.of(entity);

        Page<EventClassificationEntity> pageResult = new PageImpl<>(entityList, pageable, entityList.size());
        
        when(eventClassificationRepository.findByIsDeleted(false, pageable)).thenReturn(pageResult);

        ResponseDTO result = service.getEventClassificationList(schemaName, page, size, searchKey);

        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertNotNull(result.getData());

        Map<String, Object> responseMap = (Map<String, Object>) result.getData();
        assertEquals(1L, responseMap.get(Constants.TOTAL_COUNT));
        
        @SuppressWarnings("unchecked")
        List<EventClassificationListResponseDTO> list = (List<EventClassificationListResponseDTO>) responseMap.get("eventsClassifications");

        assertEquals(1, list.size());

        EventClassificationListResponseDTO dto = list.get(0);
        assertEquals("Network Alert", dto.getEventClassificationName());
        assertEquals("EC101", dto.getEventClassificationId());
        assertEquals("TEST_SCHEMA", dto.getSchema());
        assertEquals("ACTIVE", dto.getStatus().getName());
        assertEquals("icon.png", dto.getStatus().getIcon());
        assertEquals("admin", dto.getCreatedBy());
        assertEquals(false, dto.isTrigger());
        assertEquals(List.of("TYPE1"), dto.getEventType());
    }
	
	@Test
    void testGetEventClassificationList_withSchemaName_returnsAll() throws Exception {
		String schemaName = "SampleSchemaName";
	    int page = 0;
	    int size = 10;
	    String searchKey = null;

	    Pageable pageable = PageRequest.of(page, size, Sort.by("updated_on").descending());
	    
        EventClassificationEntity entity = new EventClassificationEntity();
        entity.setId("1");
        entity.setStatus("ACTIVE");
        entity.setEventClassificationId("EC101");
        entity.setEventClassificationName("Network Alert");
        entity.setOrigin("System");

        EventClassificationEntity.SchemaName schema = new EventClassificationEntity.SchemaName();
        schema.setFlag(true);
        schema.setSchema("TEST_SCHEMA");
        schema.setIndexName("test-index");
        entity.setSchemaName(List.of(schema));

        EventClassificationEntity.EventClassificationTagging tagging = new EventClassificationEntity.EventClassificationTagging();
        tagging.setCategory(List.of("Security"));
        tagging.setAssociatedSubCategory(List.of("Network"));
        tagging.setLowlevelCategory(List.of("LowLevel"));
        tagging.setEventType(List.of("TYPE1"));
        tagging.setGroupBy("GROUP1");
        entity.setEventClassificationTagging(tagging);
        
        entity.setCreatedBy("admin");
        entity.setCreatedOn(LocalDateTime.now());
        entity.setUpdatedOn(LocalDateTime.now());
        entity.setDeleted(false);

        ConnectionMasterStatus status = new ConnectionMasterStatus();
        status.setName("ACTIVE");
        status.setIcon("icon.png");
        when(connectorMasterStatusRepo.findByName("ACTIVE")).thenReturn(status);
        
        List<EventClassificationEntity> entityList = List.of(entity);

        Page<EventClassificationEntity> pageResult = new PageImpl<>(entityList, pageable, entityList.size());
        
        Document countDoc = new Document("total", 1);
        AggregationResults<Document> countResult = mock(AggregationResults.class);
        when(countResult.getMappedResults()).thenReturn(List.of(countDoc));

        when(mongoTemplate.aggregate(any(Aggregation.class),eq("event-classification"),eq(Document.class))).thenReturn(countResult);

        AggregationResults<EventClassificationEntity> resultAgg = mock(AggregationResults.class);

        when(resultAgg.getMappedResults()).thenReturn(entityList);

        when(mongoTemplate.aggregate(any(Aggregation.class),eq("event-classification"),eq(EventClassificationEntity.class))).thenReturn(resultAgg);

        ResponseDTO result = service.getEventClassificationList(schemaName, page, size, searchKey);

        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertNotNull(result.getData());

        Map<String, Object> responseMap = (Map<String, Object>) result.getData();
        assertEquals(1L, responseMap.get(Constants.TOTAL_COUNT));
        
        @SuppressWarnings("unchecked")
        List<EventClassificationListResponseDTO> list = (List<EventClassificationListResponseDTO>) responseMap.get("eventsClassifications");

        assertEquals(1, list.size());

        EventClassificationListResponseDTO dto = list.get(0);
        assertEquals("Network Alert", dto.getEventClassificationName());
        assertEquals("EC101", dto.getEventClassificationId());
        assertEquals("TEST_SCHEMA", dto.getSchema());
        assertEquals("ACTIVE", dto.getStatus().getName());
        assertEquals("icon.png", dto.getStatus().getIcon());
        assertEquals("admin", dto.getCreatedBy());
        assertEquals(false, dto.isTrigger());
        assertEquals(List.of("TYPE1"), dto.getEventType());
    }
	
	@Test
    void testGetEventClassificationList_withoutSchemaName_withSearchKey() throws Exception {
		String schemaName = "";
	    int page = 0;
	    int size = 10;
	    String searchKey = "SampleSearchKey";

	    Pageable pageable = PageRequest.of(page, size, Sort.by("updated_on").descending());
	    
        EventClassificationEntity entity = new EventClassificationEntity();
        entity.setId("1");
        entity.setStatus("ACTIVE");
        entity.setEventClassificationId("EC101");
        entity.setEventClassificationName("Network Alert");
        entity.setOrigin("System");

        EventClassificationEntity.SchemaName schema = new EventClassificationEntity.SchemaName();
        schema.setFlag(true);
        schema.setSchema("TEST_SCHEMA");
        schema.setIndexName("test-index");
        entity.setSchemaName(List.of(schema));

        EventClassificationEntity.EventClassificationTagging tagging = new EventClassificationEntity.EventClassificationTagging();
        tagging.setCategory(List.of("Security"));
        tagging.setAssociatedSubCategory(List.of("Network"));
        tagging.setLowlevelCategory(List.of("LowLevel"));
        tagging.setEventType(List.of("TYPE1"));
        tagging.setGroupBy("GROUP1");
        entity.setEventClassificationTagging(tagging);
        
        entity.setCreatedBy("admin");
        entity.setCreatedOn(LocalDateTime.now());
        entity.setUpdatedOn(LocalDateTime.now());
        entity.setDeleted(false);

        ConnectionMasterStatus status = new ConnectionMasterStatus();
        status.setName("ACTIVE");
        status.setIcon("icon.png");
        when(connectorMasterStatusRepo.findByName("ACTIVE")).thenReturn(status);
        
        List<EventClassificationEntity> entityList = List.of(entity);

        Page<EventClassificationEntity> pageResult = new PageImpl<>(entityList, pageable, entityList.size());
        
        when(eventClassificationRepository.findByEventClassificationNameContainingIgnoreCaseAndIsDeleted(searchKey, false, pageable)).thenReturn(pageResult);

        ResponseDTO result = service.getEventClassificationList(schemaName, page, size, searchKey);

        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertNotNull(result.getData());

        Map<String, Object> responseMap = (Map<String, Object>) result.getData();
        assertEquals(1L, responseMap.get(Constants.TOTAL_COUNT));
        
        @SuppressWarnings("unchecked")
        List<EventClassificationListResponseDTO> list = (List<EventClassificationListResponseDTO>) responseMap.get("eventsClassifications");

        assertEquals(1, list.size());

        EventClassificationListResponseDTO dto = list.get(0);
        assertEquals("Network Alert", dto.getEventClassificationName());
        assertEquals("EC101", dto.getEventClassificationId());
        assertEquals("TEST_SCHEMA", dto.getSchema());
        assertEquals("ACTIVE", dto.getStatus().getName());
        assertEquals("icon.png", dto.getStatus().getIcon());
        assertEquals("admin", dto.getCreatedBy());
        assertEquals(false, dto.isTrigger());
        assertEquals(List.of("TYPE1"), dto.getEventType());
    }

    @Test
    void testPrepareEventClassificationListResponse_privateMethod() throws Exception {
        Method method = EventClassificationServiceImpl.class.getDeclaredMethod("prepareEventClassificationListResponse", List.class);
        method.setAccessible(true);

        EventClassificationEntity entity = new EventClassificationEntity();
        entity.setId("2");
        entity.setEventClassificationName("Event 2");
        entity.setStatus("ENABLE");
        entity.setOrigin("User");
        entity.setCreatedOn(LocalDateTime.now());

        EventClassificationEntity.SchemaName schemaName = new EventClassificationEntity.SchemaName(true, "Schema2", "Index2");
        entity.setSchemaName(List.of(schemaName));

        EventClassificationEntity.EventClassificationTagging tagging = new EventClassificationEntity.EventClassificationTagging();
        tagging.setEventType(List.of("type2"));
        entity.setEventClassificationTagging(tagging);

        ConnectionMasterStatus status = new ConnectionMasterStatus();
        status.setName("ENABLE");
        status.setIcon("icon2");
        when(connectorMasterStatusRepo.findByName("ENABLE")).thenReturn(status);

        @SuppressWarnings("unchecked")
        List<EventClassificationListResponseDTO> result = (List<EventClassificationListResponseDTO>)method.invoke(service, List.of(entity));

        assertEquals(1, result.size());
        assertEquals("2", result.get(0).getId());
        assertEquals("Schema2", result.get(0).getSchema());
        assertTrue(result.get(0).isTrigger());
    }
    
    @Test
    void testGetPipelineByEventId_success() {
        String eventId = "EVT123";
        int page = 0;
        int size = 10;

        EventClassificationServiceImpl spyService = spy(service);
        Set<String> pipelineIds = Set.of("P1");
        doReturn(pipelineIds).when(spyService).getPipelineIdsByEventId(eventId);
        
        PipelineEntity entity = new PipelineEntity();
        entity.setId("1");
        entity.setPipelineId("P1");
        entity.setPipelineName("Test Pipeline");
        entity.setConnectionId("CON1");
        entity.setGroupId("GRP1");
        entity.setPipelineStatus(ConnectionStatusEnum.LIVE.getValue());
        entity.setVersionAndStage("v1-stage");

        Page<PipelineEntity> pageResult = new PageImpl<>(List.of(entity));

        when(pipelineRepository.findAllByPipelineIdInAndPipelineStatus(
                anySet(),
                eq(ConnectionStatusEnum.LIVE.getValue()),
                any(Pageable.class)
        )).thenReturn(pageResult);

        ConnectionMasterStatus masterStatus = new ConnectionMasterStatus();
        masterStatus.setName("LIVE");
        masterStatus.setIcon("live-icon");

        when(connectorMasterStatusRepo.findByName(entity.getPipelineStatus()))
                .thenReturn(masterStatus);

        ResponseDTO responseDTO = spyService.getPipelineByEventId(eventId, page, size);

        assertTrue(responseDTO.isSuccess());
        assertNotNull(responseDTO.getData());

        Map<String, Object> data = (Map<String, Object>) responseDTO.getData();

        List<PipelineResponseDTO> pipelines =(List<PipelineResponseDTO>) data.get("pipelines");

        assertEquals(1, pipelines.size());

        PipelineResponseDTO dto = pipelines.get(0);

        assertEquals("P1", dto.getPipelineId());
        assertEquals("Test Pipeline", dto.getPipelineName());
        assertEquals("CON1", dto.getConnectionId());
        assertEquals("GRP1", dto.getGroupId());
        assertEquals("v1-stage", dto.getVersionAndStage());
        assertNotNull(dto.getStatus());
        assertEquals("LIVE", dto.getStatus().getName());
        assertEquals("live-icon", dto.getStatus().getIcon());

        assertEquals(1L, data.get(Constants.TOTAL_COUNT));

    }


	@Test
	void testFrameworkMappingDropdown() {
		ResponseDTO responseDTO = service.frameworkMappingDropdown();

		assertTrue(responseDTO.isSuccess());

		Object data = responseDTO.getData();
		assertNotNull(data);
		assertTrue(data instanceof List);

		List<?> list = (List<?>) data;
		assertEquals(1, list.size());

		assertTrue(list.get(0) instanceof FrameworkDropdownDTO);
		FrameworkDropdownDTO dto = (FrameworkDropdownDTO) list.get(0);
		assertEquals("Mitre Mapping", dto.getFrameworkName());
		assertNotNull(dto.getId());
	}

	@Test
	void testGetTotalDocumentCountOfIndex_Success() throws IOException {
		String indexName = "test_index";

		CountResponse countResponse = mock(CountResponse.class);
		when(countResponse.getCount()).thenReturn(42L);

		when(restHighLevelClient.count(any(CountRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(countResponse);

		ResponseDTO responseDTO = service.getTotalDocumentCountOfIndex(indexName);

		assertTrue(responseDTO.isSuccess());
		assertEquals(42L, responseDTO.getData());
	}

	@Test
	void testGetTotalDocumentCountOfIndex_IOException() throws IOException {
		String indexName = "test_index";

		when(restHighLevelClient.count(any(CountRequest.class), eq(RequestOptions.DEFAULT)))
				.thenThrow(new IOException("Connection error"));

		ElasticCustomException exception = assertThrows(ElasticCustomException.class,
				() -> service.getTotalDocumentCountOfIndex(indexName));

		assertEquals("connection.error", exception.getErrorMsg());
		assertEquals("400 BAD_REQUEST", exception.getErrorCode());
		assertNotNull(exception.getCause());
		assertTrue(exception.getCause() instanceof IOException);
	}

	
	@Test
	void testGetEventClassification_success() {
	    String id = "EC001";

	    EventClassificationEntity entity = new EventClassificationEntity();
	    entity.setId(id);
	    entity.setEventClassificationName("Test Event");
	    entity.setUpdatedOn(LocalDateTime.now());
	    entity.setCreatedOn(LocalDateTime.now());

	    when(eventClassificationRepository.findById(id)).thenReturn(Optional.of(entity));

	    ResponseDTO response = service.getEventClassification(id);

	    assertTrue(response.isSuccess());
	    Map<String, Object> result = (Map<String, Object>) response.getData();
	    EventClassificationEntity returned = (EventClassificationEntity) result.get("event-classification");

	    assertEquals("Test Event", returned.getEventClassificationName());
	    
	    assertNull(returned.getUpdatedOn());
	    assertNull(returned.getCreatedOn());

	}
	
	@Test
	void testGetEventClassification_notFound_throwsException() {
	    String id = "INVALID";

	    when(eventClassificationRepository.findById(id)).thenReturn(Optional.empty());

	    CatsCustomException exception = assertThrows(CatsCustomException.class, () -> service.getEventClassification(id));

	    assertEquals("data.does.not.exist", exception.getErrorMsg());
	    assertEquals(HttpStatus.NOT_FOUND.toString(), exception.getErrorCode());

	}


	@Test
	void testGetPipelineIdsByEventId_Success() {
		String eventId = "event123";

		List<Document> mockDocuments = Arrays.asList(new Document("_id", "pipeline1"),
				new Document("_id", "pipeline2"));
		AggregationResults<Document> mockResults = new AggregationResults<>(mockDocuments, new Document());

		when(mongoTemplate.aggregate(any(Aggregation.class), eq("classification_v2"), eq(Document.class)))
				.thenReturn(mockResults);

		Set<String> pipelineIds = service.getPipelineIdsByEventId(eventId);

		assertNotNull(pipelineIds);
		assertEquals(2, pipelineIds.size());
		assertTrue(pipelineIds.contains("pipeline1"));
		assertTrue(pipelineIds.contains("pipeline2"));

	}

	@Test
	void testGetPipelineIdsByEventId_EmptyResult() {
		String eventId = "event456";

		AggregationResults<Document> mockResults = new AggregationResults<>(Collections.emptyList(), new Document());

		when(mongoTemplate.aggregate(any(Aggregation.class), eq("classification_v2"), eq(Document.class)))
				.thenReturn(mockResults);

		Set<String> pipelineIds = service.getPipelineIdsByEventId(eventId);

		assertNotNull(pipelineIds);
		assertTrue(pipelineIds.isEmpty());

	}

	@Test
	void testNewHeaderSuggestionAndDataSuggestion_HeaderNull() {
		DataSuggestionDTO dto = new DataSuggestionDTO();
		dto.setSchemaName("my_alias");
		dto.setHeaderName(null);

		CatsCustomException exception = assertThrows(CatsCustomException.class,
				() -> service.newHeaderSuggestionAndDataSuggestion(dto));

		assertEquals("400 BAD_REQUEST", exception.getErrorCode());
	}
	
	@Test
    void fetchFieldValuesFromESOptimized_success() throws Exception {
        String[] indices = {"index1"};
        String fieldName = "status";
        ParsedComposite.ParsedBucket bucket1 = mock(ParsedComposite.ParsedBucket.class);
        when(bucket1.getKey()).thenReturn(Map.of(fieldName, "ACTIVE"));


        ParsedComposite agg1 = mock(ParsedComposite.class);
        when(agg1.getBuckets()).thenReturn(List.of(bucket1));
        when(agg1.afterKey()).thenReturn(Map.of("after", "key1"));
        
        Aggregations aggr1 = mock(Aggregations.class);
        when(aggr1.get("composite_agg")).thenReturn(agg1);

        SearchResponse response1 = mock(SearchResponse.class);
        when(response1.getAggregations()).thenReturn(aggr1);
        
        ParsedComposite agg2 = mock(ParsedComposite.class);
        when(agg2.getBuckets()).thenReturn(Collections.emptyList());

        Aggregations aggs2 = mock(Aggregations.class);
        when(aggs2.get("composite_agg")).thenReturn(agg2);

        SearchResponse response2 = mock(SearchResponse.class);
        when(response2.getAggregations()).thenReturn(aggs2);

        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(response1).thenReturn(response2);

        Method method = EventClassificationServiceImpl.class.getDeclaredMethod("fetchFieldValuesFromESOptimized", String[].class, String.class);
        method.setAccessible(true);

        List<String> result = (List<String>) method.invoke(service, (Object) indices, fieldName);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("ACTIVE", result.get(0));
    }
	
	@Test
    void findByIndexNameWithTrueFlagPaginated_withSearchKey_returnsPage() {

        String schemaName = "TestSchema";
        String searchKey = "event";
        Pageable pageable = PageRequest.of(0, 2);

        Document countDoc = new Document("total", 5);
        AggregationResults<Document> countResult = mock(AggregationResults.class);
        when(countResult.getMappedResults()).thenReturn(List.of(countDoc));
        when(mongoTemplate.aggregate(any(Aggregation.class),eq("event-classification"),eq(Document.class))).thenReturn(countResult);

        EventClassificationEntity e1 = new EventClassificationEntity();
        e1.setEventClassificationName("Event One");

        EventClassificationEntity e2 = new EventClassificationEntity();
        e2.setEventClassificationName("Event Two");

        AggregationResults<EventClassificationEntity> pageResult = mock(AggregationResults.class);

        when(pageResult.getMappedResults()).thenReturn(List.of(e1, e2));

        when(mongoTemplate.aggregate(any(Aggregation.class),eq("event-classification"),eq(EventClassificationEntity.class))).thenReturn(pageResult);

        Page<EventClassificationEntity> result = service.findByIndexNameWithTrueFlagPaginated(schemaName, searchKey, pageable);

        assertNotNull(result);
        assertEquals(5, result.getTotalElements());
        assertEquals(2, result.getContent().size());
        assertEquals("Event One", result.getContent().get(0).getEventClassificationName());
        assertEquals(0, result.getNumber());
        assertEquals(2, result.getSize());

    }
	
}
