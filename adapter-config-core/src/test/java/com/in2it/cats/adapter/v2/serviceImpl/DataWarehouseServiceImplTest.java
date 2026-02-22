package com.in2it.cats.adapter.v2.serviceImpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.bson.Document;
import org.elasticsearch.action.admin.indices.alias.get.GetAliasesRequest;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.GetAliasesResponse;
import org.elasticsearch.client.IndicesClient;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.core.CountRequest;
import org.elasticsearch.client.core.CountResponse;
import org.elasticsearch.cluster.metadata.AliasMetadata;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;

import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.ConnectedPipelineRequestDTO;
import com.in2it.cats.adapter.dto.ElasticMetricsDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.WarehouseSchemaRequestDTO;
import com.in2it.cats.adapter.entity.PipelineEntity;
import com.in2it.cats.adapter.entity.WarehouseIndexSetEntity;
import com.in2it.cats.adapter.master.entity.ConnectionMasterStatus;
import com.in2it.cats.adapter.repo.ConnectorMasterStatusRepo;
import com.in2it.cats.adapter.repo.DataWarehouseMasterRepository;
import com.in2it.cats.adapter.repo.PipelineRepository;
import com.in2it.cats.adapter.repo.WarehouseIndexSetRepository;
import com.in2it.cats.adapter.service.DataLakeService;
import com.in2it.cats.adapter.serviceImpl.DataSourceServiceImpl;
import com.in2it.cats.adapter.util.ElasticIndexUtil;

@ExtendWith(MockitoExtension.class)
class DataWarehouseServiceImplTest {

    @InjectMocks
    private DataWarehouseServiceImpl service;

    @Mock
    private DataWarehouseMasterRepository dataWarehouseMasterRepository;

    @Mock
    private MongoTemplate mongoTemplate;

    @Mock
    private DataLakeService dataLakeService;

    @Mock
    private WarehouseIndexSetRepository warehouseIndexSetRepository;
    
    @Mock
    private PipelineRepository pipelineRepository;
    
    @Mock
    private ConnectorMasterStatusRepo connectorMasterStatusRepo;
    
    @Mock
    private DataSourceServiceImpl dataSourceServiceImpl;
    
    @Mock
    private RestHighLevelClient restHighLevelClient;

    private Object invokePrivate(String name, Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = DataWarehouseServiceImpl.class.getDeclaredMethod(name, paramTypes);
        m.setAccessible(true);
        return m.invoke(service, args);
    }

    @Test
    void testGetTotalWarehouseCount_private() throws Exception {
        when(dataWarehouseMasterRepository.count()).thenReturn(15L);

        long result = (long) invokePrivate("getTotalWarehouseCount", new Class<?>[]{});
        assertEquals(15L, result);
    }

    @Test
    void testGetTotalWarehouseSchemaCount_private() throws Exception {
        Document doc = new Document("uniqueAliasCount", 4);
        @SuppressWarnings("unchecked")
        AggregationResults<Document> aggResults = mock(AggregationResults.class);
        when(aggResults.getUniqueMappedResult()).thenReturn(doc);

        when(mongoTemplate.aggregate(any(Aggregation.class), eq("warehouse_index_set"), eq(Document.class)))
            .thenReturn(aggResults);

        long result = (long) invokePrivate("getTotalWarehouseSchemaCount", new Class<?>[]{});
        assertEquals(4L, result);
    }

    @Test
    void testGetUniqueAliases_private() throws Exception {
        Document d1 = new Document("_id", "aliasA");
        Document d2 = new Document("_id", "aliasB");
        @SuppressWarnings("unchecked")
        AggregationResults<Document> aggResults = mock(AggregationResults.class);
        when(aggResults.getMappedResults()).thenReturn(List.of(d1, d2));

        when(mongoTemplate.aggregate(any(Aggregation.class), eq("warehouse_index_set"), eq(Document.class)))
            .thenReturn(aggResults);

        @SuppressWarnings("unchecked")
        Set<String> result = (Set<String>) invokePrivate("getUniqueAliases", new Class<?>[]{});
        assertEquals(Set.of("aliasA", "aliasB"), result);
    }

    @Test
    void testGetUtilizedStorage_private_success() throws Exception {
        Map<String, Object> space = new HashMap<>();
        space.put(Constants.DATA_LAKE_TOTAL_USED_SPACE, "40GB");
        space.put(Constants.DATA_LAKE_TOTAL_AVAILABLE_SPACE, "60GB");
        when(dataLakeService.getAvailableSpace()).thenReturn(space);

        String result = (String) invokePrivate("getUtilizedStorage", new Class<?>[]{});
        assertEquals("40.00 GB", result);
    }

    @Test
    void testGetUtilizedStorage_private_failure() throws Exception {
        when(dataLakeService.getAvailableSpace()).thenReturn(null);

        String result = (String) invokePrivate("getUtilizedStorage", new Class<?>[]{});
        assertEquals("0.00 GB", result);
    }

    @Test
    void testGetTotalLogCountOfOneSecond_private() throws Exception {
        CountResponse countResponse = mock(CountResponse.class);
        when(countResponse.getCount()).thenReturn(123L);

        when(restHighLevelClient.count(any(CountRequest.class), eq(RequestOptions.DEFAULT)))
            .thenReturn(countResponse);

        long result = (long) invokePrivate("getTotalLogCountOfOneSecond", new Class<?>[]{Set.class}, Set.of("index-1"));
        assertEquals(123L, result);
    }

    @Test
    void testCalculateAvgIngestionLatency_private() throws Exception {
        CountResponse countResponse = mock(CountResponse.class);
        when(countResponse.getCount()).thenReturn(30L);
        when(restHighLevelClient.count(any(CountRequest.class), eq(RequestOptions.DEFAULT)))
            .thenReturn(countResponse);

        when(dataWarehouseMasterRepository.count()).thenReturn(5L);

        String result = (String) invokePrivate("calculateAvgIngestionLatency", new Class<?>[]{Set.class}, Set.of("i1"));
        assertEquals("6.0s", result);
    }

    @Test
    void testGetDataWarehouseMetrics_public() throws Exception {
        when(dataWarehouseMasterRepository.count()).thenReturn(2L);
        Document d = new Document("uniqueAliasCount", 7);
        @SuppressWarnings("unchecked")
        AggregationResults<Document> aggResults = mock(AggregationResults.class);
        when(aggResults.getUniqueMappedResult()).thenReturn(d);
        when(mongoTemplate.aggregate(any(Aggregation.class), eq("warehouse_index_set"), eq(Document.class)))
            .thenReturn(aggResults);

        Map<String, Object> space = new HashMap<>();
        space.put(Constants.DATA_LAKE_TOTAL_USED_SPACE, "10GB");
        space.put(Constants.DATA_LAKE_TOTAL_AVAILABLE_SPACE, "90GB");
        when(dataLakeService.getAvailableSpace()).thenReturn(space);

        CountResponse countResponse = mock(CountResponse.class);
        when(countResponse.getCount()).thenReturn(20L);
        when(restHighLevelClient.count(any(CountRequest.class), eq(RequestOptions.DEFAULT)))
            .thenReturn(countResponse);

        ResponseDTO response = service.getDataWarehouseMetrics();
        assertTrue(response.isSuccess());
        @SuppressWarnings("unchecked")
        Map<String, Object> metrics = (Map<String, Object>) response.getData();

        assertEquals(2L, metrics.get("total_warehouses"));
        assertEquals(7L, metrics.get("total_schemas"));
        assertEquals("10.00 GB", metrics.get("storage_utilized"));
        assertEquals("10.0s", metrics.get("avg_ingestion_latency"));
    }
    
    @Test
    void test_getConnectedPipelines_and_prepareResponse() throws Exception {
        WarehouseIndexSetEntity w1 = mock(WarehouseIndexSetEntity.class);
        when(w1.getPipelineId()).thenReturn("p1");
        when(warehouseIndexSetRepository.findAllByWarehouseId(anyList())).thenReturn(List.of(w1));

        Page<PipelineEntity> page = mock(Page.class);
        PipelineEntity pe = mock(PipelineEntity.class);
        when(pe.getPipelineId()).thenReturn("p1");
        when(pe.getPipelineName()).thenReturn("Pipeline One");
        when(pe.getPipelineStatus()).thenReturn("ACTIVE");
        when(pe.getVersionAndStage()).thenReturn("v1");
        when(page.getContent()).thenReturn(List.of(pe));
        when(page.getTotalElements()).thenReturn(1L);

        when(pipelineRepository.findAllByPipelineIdIn(anySet(), any(Pageable.class))).thenReturn(page);

        ConnectionMasterStatus status = mock(ConnectionMasterStatus.class);
        when(status.getName()).thenReturn("ACTIVE");
        when(status.getIcon()).thenReturn("icon-active");
        when(connectorMasterStatusRepo.findAll()).thenReturn(List.of(status));

        ConnectedPipelineRequestDTO req = mock(ConnectedPipelineRequestDTO.class);
        when(req.getWarehouseId()).thenReturn("wh1");
        when(req.getPipelineId()).thenReturn(null);

        ResponseDTO response = service.getConnectedPipelines(req, 0, 10);
        assertTrue(response.isSuccess());
        @SuppressWarnings("unchecked")
        Map<String,Object> data = (Map<String,Object>) response.getData();
        assertEquals(1L, data.get(Constants.TOTAL_COUNT));
        @SuppressWarnings("unchecked")
        List<?> pipelines = (List<?>) data.get("pipelines");
        assertEquals(1, pipelines.size());

        List<PipelineEntity> inputList = List.of(pe);
        @SuppressWarnings("unchecked")
        List<?> respList = (List<?>) invokePrivate("prepareConnectedPipelineResponse", new Class[]{List.class}, inputList);
        assertEquals(1, respList.size());
    }

    @Test
    void test_getPipelineIds() {
        WarehouseIndexSetEntity e1 = mock(WarehouseIndexSetEntity.class);
        when(e1.getPipelineId()).thenReturn("pipe-123");
        when(warehouseIndexSetRepository.findAllByWarehouseId(anyList())).thenReturn(List.of(e1));

        Set<String> ids = service.getPipelineIds("wh", null);
        assertEquals(Set.of("pipe-123"), ids);

        Set<String> filtered = service.getPipelineIds("wh", "xyz");
        assertTrue(filtered.isEmpty());
    }

    @Test
    void test_getSchemasOfWarehouse_and_parseSize() throws Exception {
        WarehouseSchemaRequestDTO req = mock(WarehouseSchemaRequestDTO.class);
        when(req.getWarehouseId()).thenReturn("wh1");
        when(req.getSearchKey()).thenReturn(null);

        when(dataSourceServiceImpl.getUniqueAliasesOfWareHouse("wh1")).thenReturn(Set.of("s1","s2"));

        Map<String,String> sizes = new HashMap<>();
        sizes.put("s1", "1GB");
        sizes.put("s2", "2GB");
        try (MockedStatic<ElasticIndexUtil> utilities = mockStatic(ElasticIndexUtil.class)) {
            utilities.when(() -> ElasticIndexUtil.getIndexSizes(any(String[].class))).thenReturn(sizes);

            DataWarehouseServiceImpl spy = spy(service);
            doReturn(Map.of("s1","ts1","s2","ts2")).when(spy).getAliasLatestTimestamps(anyList());

            ResponseDTO resp = spy.getSchemasOfWarehouse(req, 0, 1);
            assertTrue(resp.isSuccess());
            @SuppressWarnings("unchecked")
            Map<String,Object> data = (Map<String,Object>) resp.getData();
            assertEquals(2, data.get(Constants.TOTAL_COUNT));
            @SuppressWarnings("unchecked")
            List<?> schemas = (List<?>) data.get("schemas");
            assertEquals(1, schemas.size());
        }
    }

    @Test
    void test_parseSizeInBytes_various() throws Exception {
        long kb = (long) invokePrivate("parseSizeInBytes", new Class[]{String.class}, "1KB");
        assertEquals(1024L, kb);

        long mb = (long) invokePrivate("parseSizeInBytes", new Class[]{String.class}, "1MB");
        assertEquals(1024L*1024L, mb);

        long gb = (long) invokePrivate("parseSizeInBytes", new Class[]{String.class}, "1GB");
        assertEquals(1024L*1024L*1024L, gb);

        long b = (long) invokePrivate("parseSizeInBytes", new Class[]{String.class}, "500B");
        assertEquals(500L, b);

        long invalid = (long) invokePrivate("parseSizeInBytes", new Class[]{String.class}, "abc");
        assertEquals(0L, invalid);
    }

    @Test
    void test_getAliasLatestTimestamps_emptyInput() {
        Map<String,String> res = service.getAliasLatestTimestamps(Collections.emptyList());
        assertTrue(res.isEmpty());
    }

    @Test
    void test_getAliasLatestTimestamps_nonEmpty() throws Exception {
        AliasMetadata am = mock(AliasMetadata.class);
        when(am.alias()).thenReturn("s1");
        when(am.writeIndex()).thenReturn(Boolean.TRUE);

        Map<String, Set<AliasMetadata>> aliasesMap = new HashMap<>();
        aliasesMap.put("index-1", Set.of(am));

        GetAliasesResponse aliasResp = mock(GetAliasesResponse.class);
        when(aliasResp.getAliases()).thenReturn(aliasesMap);

        IndicesClient indicesClient = mock(IndicesClient.class);
        when(indicesClient.getAlias(any(GetAliasesRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(aliasResp);
        when(restHighLevelClient.indices()).thenReturn(indicesClient);

        SearchResponse searchResp = mock(SearchResponse.class);
        SearchHit hit = mock(SearchHit.class);
        when(hit.getIndex()).thenReturn("index-1");
        when(hit.getSourceAsMap()).thenReturn(Map.of("timestamp", "2025-01-01T00:00:00Z"));
        SearchHits hits = mock(SearchHits.class);
        when(hits.getHits()).thenReturn(new SearchHit[]{hit});
        when(searchResp.getHits()).thenReturn(hits);
        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(searchResp);

        Map<String,String> result = service.getAliasLatestTimestamps(List.of("s1"));
        assertEquals(1, result.size());
        assertTrue(result.containsKey("s1"));
    }

    @Test
    void test_getSchemaDetails_success() {
        when(dataSourceServiceImpl.getUniqueAliasesOfWareHouse("wh")).thenReturn(Set.of("schema1"));

        try (MockedStatic<ElasticIndexUtil> utilities = mockStatic(ElasticIndexUtil.class)) {
            utilities.when(ElasticIndexUtil::checkElasticStatus).thenReturn(true);
            ConnectionMasterStatus cms = mock(ConnectionMasterStatus.class);
            when(cms.getIcon()).thenReturn("iconX");
            when(cms.getName()).thenReturn("ACTIVE");
            when(connectorMasterStatusRepo.findByName(anyString())).thenReturn(cms);

            ElasticMetricsDTO metrics = new ElasticMetricsDTO();
            metrics.setAverageLatency("1.2s");
            metrics.setDataInFlowVelocity("100/min");
            ResponseDTO metricsResp = new ResponseDTO(true, metrics, null);
            when(dataLakeService.calculateMetrics("schema1")).thenReturn(metricsResp);

            utilities.when(() -> ElasticIndexUtil.getIndexSizes("schema1")).thenReturn(Map.of("schema1","5GB"));

            ResponseDTO resp = service.getSchemaDetails("wh", "schema1");
            assertTrue(resp.isSuccess());
            com.in2it.cats.adapter.dto.SchemaDetailsResponseDTO dto = (com.in2it.cats.adapter.dto.SchemaDetailsResponseDTO) resp.getData();
            assertEquals("schema1", dto.getTitle());
            assertEquals("1.2s", dto.getAvgLatency());
            assertEquals("100/min", dto.getVelocity());
            assertEquals("5GB", dto.getUsedStorage());
        }
    }

    @Test
    void test_getSchemaDetails_invalidSchema_throws() {
        when(dataSourceServiceImpl.getUniqueAliasesOfWareHouse("wh")).thenReturn(Collections.emptySet());
        Exception ex = assertThrows(RuntimeException.class, () -> service.getSchemaDetails("wh", "schemaX"));
        assertTrue(ex.getMessage().contains("Invalid schema name"));
    }
    
}
