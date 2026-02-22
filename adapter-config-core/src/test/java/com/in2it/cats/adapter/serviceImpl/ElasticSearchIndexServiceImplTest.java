package com.in2it.cats.adapter.serviceImpl;

import static org.junit.Assert.assertFalse;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.http.HttpEntity;
import org.apache.lucene.search.TotalHits;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.Request;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.Response;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.ExistsQueryBuilder;
import org.elasticsearch.index.query.MatchQueryBuilder;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.index.query.TermQueryBuilder;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;

import com.in2it.cats.adapter.dto.ElasticDTO;
import com.in2it.cats.adapter.dto.ElasticSearchFilterDTO;
import com.in2it.cats.adapter.dto.ElasticSearchFilterGroupDTO;
import com.in2it.cats.adapter.entity.Indices;
import com.in2it.cats.adapter.entity.MappingOfIndexEntity;
import com.in2it.cats.adapter.entity.PipelineEntity;
import com.in2it.cats.adapter.entity.SourceConnector;
import com.in2it.cats.adapter.entity.TenantAdapterEntity;
import com.in2it.cats.adapter.entity.WarehouseIndexSetEntity;
import com.in2it.cats.adapter.enums.LogicalEnum;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.exception.ElasticCustomException;
import com.in2it.cats.adapter.master.entity.DataLakeCategoryMaster;
import com.in2it.cats.adapter.master.entity.DataWarehouseMaster;
import com.in2it.cats.adapter.master.entity.ProtocolEntity;
import com.in2it.cats.adapter.master.entity.SubDomainEntity;
import com.in2it.cats.adapter.repo.AdapterRepository;
import com.in2it.cats.adapter.repo.DataLakeCategoryMasterRepository;
import com.in2it.cats.adapter.repo.DataWarehouseMasterRepository;
import com.in2it.cats.adapter.repo.PipelineRepository;
import com.in2it.cats.adapter.repo.ProtocolRepository;
import com.in2it.cats.adapter.repo.SourceConnectorRepo;
import com.in2it.cats.adapter.repo.SubDomainRepository;
import com.in2it.cats.adapter.repo.WarehouseIndexSetRepository;
import com.in2it.cats.workstation.elastic.module.service.ParserService;

@ExtendWith(MockitoExtension.class)
public class ElasticSearchIndexServiceImplTest {

	@Mock
	RestHighLevelClient highLevelRestClient;
	@Mock
	DataLakeCategoryMasterRepository dataLakeCategoryMasterRepository;
	@Mock
	DataWarehouseMasterRepository dataWarehouseMasterRepository;
	@Mock
	WarehouseIndexSetRepository warehouseIndexSetRepository;
	@Mock
	MongoTemplate mongoTemplate;
	@Mock
	AdapterRepository adapterRepository;
	@Mock
	SourceConnectorRepo sourceConnectorRepository;
	@Mock
	ProtocolRepository protocolRepository;
	@Mock
	SubDomainRepository subDomainRepository;
	@Mock
	PipelineRepository pipelineRepository;
	@Mock
	DataWarehouseMaster dataWarehouseMaster;
	@Mock
	DataLakeCategoryMaster dataLakeCategoryMaster;
	@InjectMocks
	ElasticSearchIndexServiceImpl elasticSearchIndexService;

	@Mock
	private RestClient lowLevelRestClient;
	
	 @Mock
	 private ParserService parserService;

	@Test
	void getLogIdInfoTest() throws Exception {
		String logId = "test-log-id";

		DataLakeCategoryMaster dataLakeCategoryMasterMock = mock(DataLakeCategoryMaster.class);

		DataWarehouseMaster dataWarehouseMasterMock = mock(DataWarehouseMaster.class);
		when(dataWarehouseMasterMock.getTitle()).thenReturn("DataWarehouseTitle");
		when(dataWarehouseMasterMock.getType()).thenReturn("Type2");
		when(dataWarehouseMasterMock.getCategory()).thenReturn("Category2");
		when(dataWarehouseMasterMock.getIcon()).thenReturn("Icon2");

		List<DataLakeCategoryMaster> dataLakeList = Collections.singletonList(dataLakeCategoryMasterMock);
		List<DataWarehouseMaster> dataWarehouseList = Collections.singletonList(dataWarehouseMasterMock);

		when(dataLakeCategoryMasterRepository.findAll()).thenReturn(dataLakeList);
		when(dataWarehouseMasterRepository.findAll()).thenReturn(dataWarehouseList);

		SearchResponse searchResponseMock = mock(SearchResponse.class);
		SearchHits searchHitsMock = mock(SearchHits.class);
		SearchHit[] searchHitsArrayMock = new SearchHit[1];

		SearchHit searchHitMock = mock(SearchHit.class);
		when(searchHitMock.getIndex()).thenReturn("DW_testIndex");

		Map<String, Object> data = new HashMap<>();
		data.put("timestamp", "2025-01-28T08:17:22.886");
		data.put("logid", logId);
		data.put("message", "This is a test message");
		when(searchHitMock.getSourceAsMap()).thenReturn(data);

		searchHitsArrayMock[0] = searchHitMock;

		when(searchHitsMock.getHits()).thenReturn(searchHitsArrayMock);

		when(searchResponseMock.getHits()).thenReturn(searchHitsMock);
		when(highLevelRestClient.search(any(), eq(RequestOptions.DEFAULT))).thenReturn(searchResponseMock);

		when(highLevelRestClient.getLowLevelClient()).thenReturn(lowLevelRestClient);

		RestClient lowLevelRestClientMock = mock(RestClient.class);
		when(highLevelRestClient.getLowLevelClient()).thenReturn(lowLevelRestClientMock);

		Response responseMock = mock(Response.class);
		when(lowLevelRestClientMock.performRequest(any(Request.class))).thenReturn(responseMock);

		HttpEntity entityMock = mock(HttpEntity.class);
		when(responseMock.getEntity()).thenReturn(entityMock);

		when(entityMock.getContent()).thenReturn(new ByteArrayInputStream("{ \"indices\": {}}".getBytes()));

		Map<String, List<Map<String, Object>>> result = elasticSearchIndexService.getLogIdInfo(logId);

		assertNotNull(result);

		assertTrue(result.containsKey("dataWarehouse"));

		List<Map<String, Object>> dataLakeListResult = result.get("dataLake");

		List<Map<String, Object>> dataWarehouseListResult = result.get("dataWarehouse");
		assertEquals(1, dataWarehouseListResult.size());
		Map<String, Object> dataWarehouseMap = dataWarehouseListResult.get(0);
		assertEquals("DW_testIndex", dataWarehouseMap.get("index"));
		assertEquals("DataWarehouseTitle", dataWarehouseMap.get("title"));
		assertEquals("Type2", dataWarehouseMap.get("datLakeType"));
		assertEquals("Category2", dataWarehouseMap.get("category"));
		assertEquals("Icon2", dataWarehouseMap.get("icon"));
		assertTrue(dataWarehouseMap.containsKey("viewAsTable"));
		assertNotNull(dataWarehouseMap.get("viewAsTable"));

		when(highLevelRestClient.search(any(), eq(RequestOptions.DEFAULT)))
				.thenThrow(new RuntimeException("Elasticsearch error"));

		assertThrows(CatsCustomException.class, () -> elasticSearchIndexService.getLogIdInfo(logId));

		searchHitMock = mock(SearchHit.class);
		when(searchHitMock.getIndex()).thenReturn("testIndex");

		data = new HashMap<>();
		data.put("timestamp", "2025-01-28T08:17:22.886");
		data.put("logid", logId);
		data.put("message", "This is a test message");
		when(searchHitMock.getSourceAsMap()).thenReturn(data);

		searchHitsArrayMock[0] = searchHitMock;

		when(searchHitsMock.getHits()).thenReturn(searchHitsArrayMock);

		when(searchResponseMock.getHits()).thenReturn(searchHitsMock);
		when(highLevelRestClient.search(any(), eq(RequestOptions.DEFAULT))).thenReturn(searchResponseMock);

		result = elasticSearchIndexService.getLogIdInfo(logId);

		assertNotNull(result);

		dataLakeListResult = result.get("dataLake");

		when(highLevelRestClient.search(any(), eq(RequestOptions.DEFAULT)))
				.thenThrow(new RuntimeException("Elasticsearch error"));

		assertThrows(CatsCustomException.class, () -> elasticSearchIndexService.getLogIdInfo(logId));

	}

	@Test
	void searchTest() throws Exception {
		ElasticDTO elasticDTO = new ElasticDTO();
		elasticDTO.setDataLake(Collections.singleton("test_data_lake"));
		elasticDTO.setDataWarehouse(Collections.singleton("test_data_warehouse"));
		elasticDTO.setDateLakeIndexNames(Collections.singleton("test_data_lake_index"));
		elasticDTO.setDateWarehouseIndexNames(Collections.singleton("test_data_warehouse_index"));
		elasticDTO.setStartTime(1737369900000L);
		elasticDTO.setEndTime(1738050881379L);
		elasticDTO.setPage(0);
		elasticDTO.setSize(10);
		elasticDTO.setSearchText("test message");

		ElasticSearchFilterGroupDTO filterGroupDTO=new ElasticSearchFilterGroupDTO();
		ElasticSearchFilterGroupDTO filterGroupDTO2=new ElasticSearchFilterGroupDTO();
		filterGroupDTO2.setLogical(LogicalEnum.AND);
		ElasticSearchFilterDTO elasticSearchFilterDTO=new ElasticSearchFilterDTO();
		elasticSearchFilterDTO.setField("feild");
		elasticSearchFilterDTO.setValue("value");
		filterGroupDTO.setFilters(List.of(elasticSearchFilterDTO));
		filterGroupDTO.setLogical(LogicalEnum.AND);
		filterGroupDTO.setGroups(List.of(filterGroupDTO2));
		elasticDTO.setFilters(List.of(filterGroupDTO));

		MappingOfIndexEntity mappingOfIndexEntity = new MappingOfIndexEntity();
		mappingOfIndexEntity.setAdapterId("adapterId");
		mappingOfIndexEntity.setConnectionId("connectionId");
		mappingOfIndexEntity.setDataLakeCategory("dataLakeCategori");
		mappingOfIndexEntity.setDataLakeTitle("dataLakeTitle");
		mappingOfIndexEntity.setDataLakeType("dataLakeType");
		Map<String,String> mappedIndex = new HashMap<>();
		mappedIndex.put("setIndex", "savedIndex");
		//mappingOfIndexEntity.setIndexAndSavedIndexMapping(mappedIndex);

		List<SourceConnector> sourceConnectorList = new ArrayList<>();
		SourceConnector sourceConnector = new SourceConnector();
		sourceConnector.setAdapterId("adapterId");
		sourceConnector.setConnectionID("connectionId");
		sourceConnector.setConnectionName("connectionName");
		sourceConnector.setDomainId("domainId");
		sourceConnector.setProtocolId("protocolId");
		sourceConnector.setStatus("status");
		sourceConnector.setSubDomainId("subdomainId");
		sourceConnectorList.add(sourceConnector);

		PipelineEntity pipelineEntity = new PipelineEntity();
		pipelineEntity.setConnectionId("connectionId");
		pipelineEntity.setIndexName("indexName");
		pipelineEntity.setPipelineId("pipelineId");
		pipelineEntity.setPipelineName("pipelineName");
		pipelineEntity.setId("id");

	//	WarehouseIndexSet warehouseIndexSet = new WarehouseIndexSet("id", "pipelineId", "indexName", "indexPrefix", 1, 1, 10, 5, "warehouseId", "nodeId", "friendly_name", null);

		SearchResponse searchResponseMock = mock(SearchResponse.class);

		SearchHits searchHitsMock = mock(SearchHits.class);
		TotalHits totalHitsMock = mock(TotalHits.class);

		when(searchResponseMock.getHits()).thenReturn(searchHitsMock);
		when(searchHitsMock.getTotalHits()).thenReturn(totalHitsMock);

		SearchHit[] searchHitsArrayMock = new SearchHit[1];
		SearchHit searchHitMock = mock(SearchHit.class);
		when(searchHitMock.getIndex()).thenReturn("DW_testIndex");
		Map<String, Object> data = new HashMap<>();
		data.put("timestamp", "2025-01-28T08:17:22.886");
		data.put("logid", "test-log-id");
		data.put("message", "This is a test message");
		when(searchHitMock.getSourceAsMap()).thenReturn(data);
		searchHitsArrayMock[0] = searchHitMock;
		when(searchHitsMock.getHits()).thenReturn(searchHitsArrayMock);

		when(highLevelRestClient.search(any(), eq(RequestOptions.DEFAULT))).thenReturn(searchResponseMock);

		when(mongoTemplate.find(any(Query.class), eq(MappingOfIndexEntity.class)))
	    .thenReturn(List.of(mappingOfIndexEntity));


		//when(warehouseIndexSetRepository.findByWarehouseIdAndIndexNameIn(anyString(), anyList())).thenReturn(List.of(warehouseIndexSet));
		Map<String, Object> result = elasticSearchIndexService.search(elasticDTO);

		assertNotNull(result);
		assertTrue(result.containsKey("total_count"));
		assertTrue(result.containsKey("rows"));

		elasticDTO.setSearchText(null);
		when(searchHitMock.getIndex()).thenReturn("testIndex");
		Map<String, Object> result2 = elasticSearchIndexService.search(elasticDTO);

		elasticDTO.setFilters(null);
//		when(pipelineRepository.findAllByPipelineIdIn(anySet())).thenReturn(List.of(pipelineEntity));
		Map<String, Object> result3 = elasticSearchIndexService.search(elasticDTO);

		when(highLevelRestClient.search(any(), eq(RequestOptions.DEFAULT)))
		.thenThrow(new RuntimeException("Elasticsearch error"));
        assertThrows(CatsCustomException.class, () -> elasticSearchIndexService.search(elasticDTO));

	}
	
	@Test
    void testStringToQueryConvertor_ValidQuery() {
        String queryStr = "name=John";
        QueryBuilder mockQueryBuilder = new MatchQueryBuilder("name", "John");

        when(parserService.queryStringParser(queryStr)).thenReturn(mockQueryBuilder);

        SearchSourceBuilder result = elasticSearchIndexService.stringToQueryConvertor(queryStr);

        assertNotNull(result);
        assertEquals(mockQueryBuilder, result.query());
        verify(parserService).queryStringParser(queryStr);
    }

	
	@Test
    void testGetDataByConnectionId_WithValidConnectors_DataLakePath() throws Exception {

        String connId = "conn1";
        String adapterId = "adapter1";
        String protocolId = "proto1";
        String subDomainId = "sub1";

        SourceConnector source = new SourceConnector();
        source.setConnectionID(connId);
        source.setAdapterId(adapterId);
        source.setProtocolId(protocolId);
        source.setSubDomainId(subDomainId);
        source.setConnectionName("MyConnection");

        List<SourceConnector> connectorList = List.of(source);
        when(sourceConnectorRepository.findAllByConnectionIDIn(Set.of(connId))).thenReturn(connectorList);

        SubDomainEntity subDomain = new SubDomainEntity();
        subDomain.setId(subDomainId);
        subDomain.setSubDomainName("Finance");
        when(subDomainRepository.findAllByIdIn(Set.of(subDomainId))).thenReturn(List.of(subDomain));

        ProtocolEntity protocol = new ProtocolEntity();
        protocol.setId(protocolId);
        protocol.setProtocolName("HTTP");
        when(protocolRepository.findAllByIdIn(Set.of(protocolId))).thenReturn(List.of(protocol));

        TenantAdapterEntity adapter = new TenantAdapterEntity();
        adapter.setId(adapterId);
        adapter.setAdapterName("ElasticAdapter");
        adapter.setIcon("icon.png");
        when(adapterRepository.findAllByIdIn(Set.of(adapterId))).thenReturn(List.of(adapter));

        Map<String, Object> rawDoc = new HashMap<>();
        rawDoc.put("indexName", "index1");

        Map<String, List<Map<String, Object>>> extractedResponse = new HashMap<>();
        extractedResponse.put("dataLake", List.of(rawDoc));
        extractedResponse.put("dataWarehouse", new ArrayList<>(List.of(rawDoc)));

        Map<String, String> connIndexMap = Map.of("index1", connId);

        ElasticSearchIndexServiceImpl spyService = spy(elasticSearchIndexService);

        List<Map<String, Object>> fakeUpdatedList = List.of(Map.of("connId", connId, "adapter_name", "ElasticAdapter"));


        Method method = ElasticSearchIndexServiceImpl.class.getDeclaredMethod(
                "getDataByConnectionId",
                Map.class, Map.class, Set.class, String.class
        );
        method.setAccessible(true);

        List<Map<String, Object>> result = (List<Map<String, Object>>) method.invoke(
                spyService,
                extractedResponse,
                connIndexMap,
                Set.of(connId),
                "dataLake"
        );

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("ElasticAdapter", result.get(0).get("adapter_name"));
        
        Method method2 = ElasticSearchIndexServiceImpl.class.getDeclaredMethod(
                "getDataByConnectionId",
                Map.class, Map.class, Set.class, String.class
        );
        method2.setAccessible(true);
        List<Map<String, Object>> result2 = (List<Map<String, Object>>) method2.invoke(
                spyService,
                extractedResponse,
                connIndexMap,
                Set.of(connId),
                "dataWarehouse"
        );
        assertNotNull(result2);
        assertEquals(1, result2.size());
        assertEquals("ElasticAdapter", result2.get(0).get("adapter_name"));
    }
	

	@Test
    void testGetIndexConnInfo_WithWarehouseData() throws Exception {

        ElasticDTO elasticDTO = new ElasticDTO();
        elasticDTO.setDateWarehouseIndexNames(Set.of("index1"));
        elasticDTO.setDataWarehouse((Set.of("dw1")));

        Map<String, List<Map<String, Object>>> extractedResponse = new HashMap<>();
        List<Map<String, Object>> warehouseRaw = new ArrayList<>();
        Map<String, Object> mockDoc = new HashMap<>();
        mockDoc.put("indexName", "index1");
        warehouseRaw.add(mockDoc);
        extractedResponse.put("dataWarehouse", warehouseRaw);

        Indices index = new Indices();
        index.setIndexName("index1");

        WarehouseIndexSetEntity warehouseEntity = new WarehouseIndexSetEntity();
        warehouseEntity.setPipelineId("pipe123");
        warehouseEntity.setIndicesList(List.of(index));
        List<WarehouseIndexSetEntity> warehouseEntityList = List.of(warehouseEntity);

        PipelineEntity pipeline = new PipelineEntity();
        pipeline.setPipelineId("pipe123");
        pipeline.setConnectionId("conn999");

        ElasticSearchIndexServiceImpl spyService = spy(elasticSearchIndexService);

        List<Map<String, Object>> mockedData = List.of(Map.of("indexName", "index1", "connId", "conn999"));

        Method method = ElasticSearchIndexServiceImpl.class.getDeclaredMethod(
                "getIndexConnInfo",
                Map.class,
                ElasticDTO.class
        );
        method.setAccessible(true);

        List<Map<String, Object>> result = (List<Map<String, Object>>) method.invoke(spyService, extractedResponse, elasticDTO);

        assertNotNull(result);
        assertEquals(0, result.size());


    }
	
	@Test
	void testGetLogIdIndexName_shouldThrowElasticCustomException_whenSearchThrowsIOException() throws Exception {

	    when(highLevelRestClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
	            .thenThrow(new IOException("ES down"));

	    Method method = ElasticSearchIndexServiceImpl.class.getDeclaredMethod(
	    		"getLogIdIndexName",
	    		String.class,
	    		DataWarehouseMaster.class,
	    		DataLakeCategoryMaster.class
	    );
	    method.setAccessible(true);

	    Exception exception = assertThrows(Exception.class, () ->
        	method.invoke(
                elasticSearchIndexService,
                "log123",
                dataWarehouseMaster,
                dataLakeCategoryMaster
        	)
	    );

	    Throwable root = exception.getCause();

	    assertNotNull(root);
	    assertTrue(root instanceof CatsCustomException);
	}
	
	@Test
	void testGetLogIdIndexName_shouldAddToExistingDataWarehouseList() throws Exception {

	    SearchHit hit1 = spy(new SearchHit(1));
	    doReturn("DW_INDEX_1").when(hit1).getIndex();
	    doReturn(new HashMap<>(Map.of(
	            "timestamp", "2025-01-28T08:17:22.886Z",
	            "message", "WarehouseMessage1",
	            "logid", "LOG123"
	    ))).when(hit1).getSourceAsMap();

	    SearchHit hit2 = spy(new SearchHit(2));
	    doReturn("DW_INDEX_2").when(hit2).getIndex();
	    doReturn(new HashMap<>(Map.of(
	            "timestamp", "2025-01-28T08:17:22.886Z",
	            "message", "WarehouseMessage2",
	            "logid", "LOG123"
	    ))).when(hit2).getSourceAsMap();

	    SearchHit hit3 = spy(new SearchHit(3));
	    doReturn("INDEX_1").when(hit3).getIndex();
	    doReturn(new HashMap<>(Map.of(
	            "timestamp", "2025-01-28T08:18:22.886Z",
	            "message", "DataLakeMessage1",
	            "logid", "LOG123"
	    ))).when(hit3).getSourceAsMap();

	    SearchHit hit4 = spy(new SearchHit(4));
	    doReturn("INDEX_2").when(hit4).getIndex();
	    doReturn(new HashMap<>(Map.of(
	            "timestamp", "2025-01-28T08:18:22.886Z",
	            "message", "DataLakeMessage2",
	            "logid", "LOG123"
	    ))).when(hit4).getSourceAsMap();

	    SearchHits searchHits = new SearchHits(
	            new SearchHit[]{hit1, hit2, hit3, hit4},
	            new TotalHits(4, TotalHits.Relation.EQUAL_TO),
	            1.0f
	    );

	    SearchResponse searchResponse = mock(SearchResponse.class);
	    when(searchResponse.getHits()).thenReturn(searchHits);

	    when(highLevelRestClient.search(any(), eq(RequestOptions.DEFAULT)))
	            .thenReturn(searchResponse);
	    
	    RestClient lowLevelClientMock = mock(RestClient.class);
	    when(highLevelRestClient.getLowLevelClient()).thenReturn(lowLevelClientMock);

	    Response responseMock = mock(Response.class);
	    when(lowLevelClientMock.performRequest(any(Request.class))).thenReturn(responseMock);

	    HttpEntity entityMock = mock(HttpEntity.class);
	    when(responseMock.getEntity()).thenReturn(entityMock);

	    String mockJson = "{ \"indices\": { " +
	            "\"DW_INDEX_1\": { \"total\": { \"store\": { \"size_in_bytes\": 1000 } }, \"primaries\": { \"store\": { \"size_in_bytes\": 500 } } }, " +
	            "\"DW_INDEX_2\": { \"total\": { \"store\": { \"size_in_bytes\": 2000 } }, \"primaries\": { \"store\": { \"size_in_bytes\": 1000 } } }, " +
	            "\"INDEX_1\": { \"total\": { \"store\": { \"size_in_bytes\": 500 } }, \"primaries\": { \"store\": { \"size_in_bytes\": 250 } } }, " +
	            "\"INDEX_2\": { \"total\": { \"store\": { \"size_in_bytes\": 400 } }, \"primaries\": { \"store\": { \"size_in_bytes\": 200 } } } " +
	            "} }";
	    when(entityMock.getContent()).thenReturn(new ByteArrayInputStream(mockJson.getBytes()));

	    Method method = ElasticSearchIndexServiceImpl.class
	            .getDeclaredMethod("getLogIdIndexName",
	                    String.class, DataWarehouseMaster.class, DataLakeCategoryMaster.class);
	    method.setAccessible(true);

	    Map<String, List<Map<String, Object>>> result =
	            (Map<String, List<Map<String, Object>>>) method.invoke(
	                    elasticSearchIndexService,
	                    "LOG123",
	                    dataWarehouseMaster,
	                    dataLakeCategoryMaster
	            );

	    assertNotNull(result);
	    assertEquals(2, result.get("dataWarehouse").size(), "Should contain 2 dataWarehouse hits");
	    assertEquals(2, result.get("dataLake").size(), "Should contain 2 dataLake hits");

	    assertEquals("DW_INDEX_1", result.get("dataWarehouse").get(0).get("index"));
	    assertEquals("INDEX_1", result.get("dataLake").get(0).get("index"));
	}

	@Test
	void testGetLogIdIndexName_shouldHandleIOExceptionWhileClosingClient() throws Exception {

	    SearchHit hit = spy(new SearchHit(1));
	    doReturn("DL_INDEX").when(hit).getIndex();
	    doReturn(new HashMap<>(Map.of(
	            "timestamp", "2025-01-28T08:17:22.886Z",
	            "message", "msg",
	            "logid", "LOG123"
	    ))).when(hit).getSourceAsMap();

	    SearchHits searchHits = new SearchHits(new SearchHit[]{hit},
	            new TotalHits(1, TotalHits.Relation.EQUAL_TO), 1.0f);

	    SearchResponse searchResponse = mock(SearchResponse.class);
	    when(searchResponse.getHits()).thenReturn(searchHits);

	    when(highLevelRestClient.search(any(), eq(RequestOptions.DEFAULT))).thenReturn(searchResponse);

	    RestClient lowLevelClientMock = mock(RestClient.class);
	    when(highLevelRestClient.getLowLevelClient()).thenReturn(lowLevelClientMock);

	    Response responseMock = mock(Response.class);
	    when(lowLevelClientMock.performRequest(any(Request.class))).thenReturn(responseMock);

	    HttpEntity entityMock = mock(HttpEntity.class);
	    when(responseMock.getEntity()).thenReturn(entityMock);
	    when(entityMock.getContent()).thenReturn(new ByteArrayInputStream("{\"indices\":{\"DL_INDEX\":{\"total\":{\"store\":{\"size_in_bytes\":1000}},\"primaries\":{\"store\":{\"size_in_bytes\":500}}}}}".getBytes()));

//	    doThrow(new IOException("close error")).when(highLevelRestClient).close();

	    Method method = ElasticSearchIndexServiceImpl.class
	            .getDeclaredMethod("getLogIdIndexName",
	                    String.class, DataWarehouseMaster.class, DataLakeCategoryMaster.class);
	    method.setAccessible(true);

	    assertDoesNotThrow(() -> method.invoke(
	            elasticSearchIndexService,
	            "LOG123",
	            dataWarehouseMaster,
	            dataLakeCategoryMaster
	    ));
	}
	
	@Test
	void testGetIndexSpace_shouldThrowElasticCustomException_whenPerformRequestThrowsIOException() throws Exception {

	    Set<String> indexNames = Set.of("DL_INDEX_1", "DL_INDEX_2");

	    RestClient lowLevelClientMock = mock(RestClient.class);
	    when(highLevelRestClient.getLowLevelClient()).thenReturn(lowLevelClientMock);
	    when(lowLevelClientMock.performRequest(any(Request.class)))
	            .thenThrow(new IOException("Connection failed"));

	    Method getIndexSpaceMethod = ElasticSearchIndexServiceImpl.class
	            .getDeclaredMethod("getIndexSpace", Set.class);
	    getIndexSpaceMethod.setAccessible(true);

	    InvocationTargetException thrown = assertThrows(InvocationTargetException.class, () ->
        getIndexSpaceMethod.invoke(elasticSearchIndexService, indexNames));

	    Throwable cause = thrown.getCause();
	    assertNotNull(cause);
	    assertTrue(cause instanceof CatsCustomException);
	    assertEquals(HttpStatus.BAD_REQUEST.toString(),((CatsCustomException) cause).getErrorCode());
	}
	
	@Test
	void testGetIndexSpace_shouldCoverTotalDiskZeroAndUsedPercentage() throws Exception {
	    Set<String> indexNames = Set.of("ZERO_DISK_INDEX", "NON_ZERO_DISK_INDEX");
	    RestClient lowLevelClientMock = mock(RestClient.class);
	    when(highLevelRestClient.getLowLevelClient()).thenReturn(lowLevelClientMock);
	    Response responseMock = mock(Response.class);
	    HttpEntity entityMock = mock(HttpEntity.class);

	    String mockResponseJson = """
	        {
	          "indices": {
	            "ZERO_DISK_INDEX": {
	              "total": { "store": { "size_in_bytes": 0 } },
	              "primaries": { "store": { "size_in_bytes": 5000 } }
	            },
	            "NON_ZERO_DISK_INDEX": {
	              "total": { "store": { "size_in_bytes": 10000 } },
	              "primaries": { "store": { "size_in_bytes": 2500 } }
	            }
	          }
	        }
	        """;

	    when(lowLevelClientMock.performRequest(any(Request.class))).thenReturn(responseMock);
	    when(responseMock.getEntity()).thenReturn(entityMock);
	    when(entityMock.getContent()).thenReturn(new ByteArrayInputStream(mockResponseJson.getBytes()));

	    Method getIndexSpaceMethod = ElasticSearchIndexServiceImpl.class
	            .getDeclaredMethod("getIndexSpace", Set.class);
	    getIndexSpaceMethod.setAccessible(true);

	    @SuppressWarnings("unchecked")
	    Map<String, Object> result = (Map<String, Object>) getIndexSpaceMethod
	            .invoke(elasticSearchIndexService, indexNames);
	    assertNotNull(result);
	    assertEquals(0, result.get("ZERO_DISK_INDEX"));
	    assertEquals(25L, result.get("NON_ZERO_DISK_INDEX"));
	}
	
	@Test
	void testStringToQueryConvertor_shouldThrowCatsCustomException_whenSqlInjectionDetected() {
	    String maliciousQuery = "name:test OR 1 = 1";

	    CatsCustomException exception = assertThrows(
	            CatsCustomException.class,
	            () -> elasticSearchIndexService.stringToQueryConvertor(maliciousQuery)
	    );

	    assertEquals(HttpStatus.BAD_REQUEST.toString(), exception.getErrorCode());
	    assertEquals("sql.injection.detect", exception.getErrorMsg());
	    assertTrue(
	            exception.getCause() instanceof IllegalArgumentException,
	            "Cause should be IllegalArgumentException"
	    );
	    assertEquals(
	            "Sql Injection Detect",
	            exception.getCause().getMessage()
	    );
	}
	
	@Test
	void testBuildConditionQuery_shouldReturnCorrectQueryBuilder_forAllFieldTypes() throws Exception {
	    Method method = ElasticSearchIndexServiceImpl.class
	            .getDeclaredMethod("buildConditionQuery", ElasticSearchFilterDTO.class);
	    method.setAccessible(true);

	    ElasticSearchFilterDTO containsFilter = new ElasticSearchFilterDTO();
	    containsFilter.setField("contains:name");
	    containsFilter.setValue("John");
	    QueryBuilder containsQuery = (QueryBuilder) method.invoke(elasticSearchIndexService, containsFilter);
	    assertTrue(containsQuery instanceof MatchQueryBuilder);
	    assertEquals("John", ((MatchQueryBuilder) containsQuery).value());

	    ElasticSearchFilterDTO equalsFilter = new ElasticSearchFilterDTO();
	    equalsFilter.setField("equals:age");
	    equalsFilter.setValue("30");
	    QueryBuilder equalsQuery = (QueryBuilder) method.invoke(elasticSearchIndexService, equalsFilter);
	    assertTrue(equalsQuery instanceof TermQueryBuilder);
	    assertEquals("30", ((TermQueryBuilder) equalsQuery).value());

	    ElasticSearchFilterDTO notContainsFilter = new ElasticSearchFilterDTO();
	    notContainsFilter.setField("not_contains:description");
	    notContainsFilter.setValue("admin");
	    QueryBuilder notContainsQuery = (QueryBuilder) method.invoke(elasticSearchIndexService, notContainsFilter);
	    assertTrue(notContainsQuery instanceof MatchQueryBuilder);
	    assertEquals("admin", ((MatchQueryBuilder) notContainsQuery).value());

	    ElasticSearchFilterDTO notEqualsFilter = new ElasticSearchFilterDTO();
	    notEqualsFilter.setField("not_equals:status");
	    notEqualsFilter.setValue("inactive");
	    QueryBuilder notEqualsQuery = (QueryBuilder) method.invoke(elasticSearchIndexService, notEqualsFilter);
	    assertTrue(notEqualsQuery instanceof TermQueryBuilder);
	    assertEquals("inactive", ((TermQueryBuilder) notEqualsQuery).value());

	    ElasticSearchFilterDTO existsFilter = new ElasticSearchFilterDTO();
	    existsFilter.setField("exists:lastLogin");
	    existsFilter.setValue("");
	    QueryBuilder existsQuery = (QueryBuilder) method.invoke(elasticSearchIndexService, existsFilter);
	    assertTrue(existsQuery instanceof ExistsQueryBuilder);

	    ElasticSearchFilterDTO defaultFilter = new ElasticSearchFilterDTO();
	    defaultFilter.setField("email");
	    defaultFilter.setValue("abc@test.com");
	    QueryBuilder defaultQuery = (QueryBuilder) method.invoke(elasticSearchIndexService, defaultFilter);
	    assertTrue(defaultQuery instanceof MatchQueryBuilder);
	    assertEquals("abc@test.com", ((MatchQueryBuilder) defaultQuery).value());
	}
	
	@Test
	void testApplyLogicalOperator_shouldApplyCorrectLogicalOperator() throws Exception {
	    Method method = ElasticSearchIndexServiceImpl.class
	            .getDeclaredMethod("applyLogicalOperator", BoolQueryBuilder.class, LogicalEnum.class, QueryBuilder.class);
	    method.setAccessible(true);

	    BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
	    QueryBuilder query = QueryBuilders.matchQuery("field", "value");

	    method.invoke(elasticSearchIndexService, boolQuery, LogicalEnum.AND, query);
	    assertEquals(1, boolQuery.must().size(), "AND should add to must list");
	    assertTrue(boolQuery.must().contains(query));

	    method.invoke(elasticSearchIndexService, boolQuery, LogicalEnum.OR, query);
	    assertEquals(1, boolQuery.should().size(), "OR should add to should list");
	    assertTrue(boolQuery.should().contains(query));

	    method.invoke(elasticSearchIndexService, boolQuery, LogicalEnum.NOT, query);
	    assertEquals(1, boolQuery.mustNot().size(), "NOT should add to mustNot list");
	    assertTrue(boolQuery.mustNot().contains(query));
	}

	@Test
	void testGetIndexConnInfo_shouldCoverMappingListAndWarehouseEntityList() throws Exception {
		Map<String, List<Map<String, Object>>> extractedResponse = new HashMap<>();
	    extractedResponse.put("dataLake", new ArrayList<>());
	    extractedResponse.put("dataWarehouse", new ArrayList<>());

	    ElasticDTO elasticDTO = new ElasticDTO();
	    elasticDTO.setDateLakeIndexNames(Set.of("DL_INDEX_1"));
	    elasticDTO.setDateWarehouseIndexNames(Set.of("DW_INDEX_1"));
	    elasticDTO.setDataLake(Set.of("DL_ID_1"));
	    elasticDTO.setDataWarehouse(Set.of("DW_ID_1"));

	    MappingOfIndexEntity.MappingIndexWithConnectionInfo mappingInfo =
	            new MappingOfIndexEntity.MappingIndexWithConnectionInfo();
	    mappingInfo.setIndexName("DL_INDEX_1");

	    MappingOfIndexEntity mappingEntity = new MappingOfIndexEntity();
	    mappingEntity.setConnectionId("DL_CONN_1");
	    mappingEntity.setMappingIndexWithConnectionInfo(List.of(mappingInfo));

	    doReturn(List.of(mappingEntity))
	            .when(mongoTemplate)
	            .find(any(Query.class), eq(MappingOfIndexEntity.class));

	    Indices indices = new Indices();
	    indices.setIndexName("DW_INDEX_1");

	    WarehouseIndexSetEntity warehouseEntity = new WarehouseIndexSetEntity();
	    warehouseEntity.setPipelineId("PIPE_1");
	    warehouseEntity.setIndicesList(List.of(indices));

	    doReturn(List.of(warehouseEntity))
	            .when(warehouseIndexSetRepository)
	            .findByWarehouseIdAndIndicesListIndexNameIn(
	                    eq("DW_ID_1"),
	                    anyList()
	            );

	    PipelineEntity pipelineEntity = new PipelineEntity();
	    pipelineEntity.setPipelineId("PIPE_1");
	    pipelineEntity.setConnectionId("DW_CONN_1");

	    doReturn(List.of(pipelineEntity))
	            .when(pipelineRepository)
	            .findAllByPipelineIdIn(anySet());

	    SourceConnector sourceConnector = new SourceConnector();
	    sourceConnector.setConnectionID("DW_CONN_1");
	    sourceConnector.setConnectionName("ConnName");
	    sourceConnector.setProtocolId("P1");
	    sourceConnector.setSubDomainId("SD1");
	    sourceConnector.setAdapterId("A1");

	    doReturn(List.of(sourceConnector))
	            .when(sourceConnectorRepository)
	            .findAllByConnectionIDIn(anySet());

	    ProtocolEntity protocol = new ProtocolEntity();
	    protocol.setId("P1");
	    protocol.setProtocolName("HTTP");

	    doReturn(List.of(protocol))
	            .when(protocolRepository)
	            .findAllByIdIn(anySet());

	    SubDomainEntity subDomain = new SubDomainEntity();
	    subDomain.setId("SD1");
	    subDomain.setSubDomainName("Finance");

	    doReturn(List.of(subDomain))
	            .when(subDomainRepository)
	            .findAllByIdIn(anySet());

	    TenantAdapterEntity adapter = new TenantAdapterEntity();
	    adapter.setId("A1");

	    doReturn(List.of(adapter))
	            .when(adapterRepository)
	            .findAllByIdIn(anySet());

	    Method method = ElasticSearchIndexServiceImpl.class
	            .getDeclaredMethod("getIndexConnInfo", Map.class, ElasticDTO.class);
	    method.setAccessible(true);

	    @SuppressWarnings("unchecked")
	    List<Map<String, Object>> result =
	            (List<Map<String, Object>>) method.invoke(
	                    elasticSearchIndexService,
	                    extractedResponse,
	                    elasticDTO
	            );

	    assertNotNull(result);
	}


}
