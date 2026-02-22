package com.in2it.cats.adapter.serviceImpl;

import static org.junit.Assert.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.lucene.search.TotalHits;
import org.elasticsearch.action.admin.indices.create.CreateIndexResponse;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.IndicesClient;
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
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.http.HttpStatus;

import com.in2it.cats.adapter.config.SequenceGeneratorConfig;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.IndicesDTO;
import com.in2it.cats.adapter.dto.RetentionPolicyDTO;
import com.in2it.cats.adapter.dto.WarehouseIndexDTO;
import com.in2it.cats.adapter.entity.Indices;
import com.in2it.cats.adapter.entity.MappingOfIndexEntity;
import com.in2it.cats.adapter.entity.MappingOfIndexEntity.ConnectionInfo;
import com.in2it.cats.adapter.entity.MappingOfIndexEntity.MappingIndexWithConnectionInfo;
import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;
import com.in2it.cats.adapter.entity.WarehouseIndexSetEntity;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.repo.MappingOfIndexRepository;
import com.in2it.cats.adapter.repo.NodeConfigurationRepository;
import com.in2it.cats.adapter.repo.WarehouseIndexSetRepository;
import com.in2it.cats.adapter.service.StreamCreationService;
import com.in2it.cats.adapter.util.ElasticIndexUtil;

import lombok.RequiredArgsConstructor;

@ExtendWith(MockitoExtension.class)
public class IndexCreationServiceImplTest {

	@Mock
	private RestHighLevelClient clientHighLevelClient;


	@Mock
	private CreateIndexResponse createIndexResponse;

	@Mock
	private StreamCreationService streamCreationService;

	@Mock
	WarehouseIndexSetRepository warehouseIndexSetRepository;

	@Mock
	NodeConfigurationRepository nodeConfigurationRepository;

	@Mock
	SequenceGeneratorConfig sequenceGeneratorConfig;

	@Mock
	 MongoTemplate mongoTemplate;
	
	@Mock
	MappingOfIndexRepository mappingOfIndexRepository;
	
	DataLakeServiceImpl dataLakeServiceImpl;

	@InjectMocks
	IndexCreationServiceImpl indexCreationServiceImpl;
	@Mock
    private IndicesClient indicesClient;
   
    @Mock
    private ElasticIndexUtil elasticIndexUtil;
    
    private WarehouseIndexDTO warehouseIndexDTO;
    private WarehouseIndexSetEntity warehouseIndexSetEntity;
    private NodeConfigurationDataEntity nodeConfigurationDataEntity;
    private MappingOfIndexEntity mappingOfIndexEntity;
    String friendlyName = "NewFriendly";
    String expectedIndexName = "i-invoice";

    @BeforeEach
    void setUp() {
//        MockitoAnnotations.openMocks(this);
        warehouseIndexDTO = new WarehouseIndexDTO();
        warehouseIndexDTO.setFriendlyName("testIndex");
        warehouseIndexDTO.setConnectionId("conn123");
        warehouseIndexDTO.setNodeId("node1");
        warehouseIndexDTO.setPreviousNodeId("node2");
        warehouseIndexDTO.setPipelineId("pipeline123");
        warehouseIndexDTO.setWarehouseId("wh123");
        warehouseIndexDTO.setIndices(null);

        warehouseIndexSetEntity = new WarehouseIndexSetEntity();
        warehouseIndexSetEntity.setId("index123");
        warehouseIndexSetEntity.setPipelineId("pipeline123");
        warehouseIndexSetEntity.setIndicesList(new ArrayList<>());

        nodeConfigurationDataEntity = new NodeConfigurationDataEntity();
        nodeConfigurationDataEntity.setNodeId("node1");
        nodeConfigurationDataEntity.setPreviousNodeId("node2");
        nodeConfigurationDataEntity.setPipelineId("pipeline123");

        mappingOfIndexEntity = new MappingOfIndexEntity();
        mappingOfIndexEntity.setConnectionId("conn123");
        List<MappingOfIndexEntity.MappingIndexWithConnectionInfo> mappingList = new ArrayList<>();
        MappingOfIndexEntity.MappingIndexWithConnectionInfo mappingItem = new MappingOfIndexEntity.MappingIndexWithConnectionInfo();
        mappingItem.setFriendlyName("testIndex");
        mappingList.add(mappingItem);
        mappingOfIndexEntity.setMappingIndexWithConnectionInfo(mappingList);
    }
	 
	@Test
    void testCreateIndex_whenNewIndexCreatedSuccessfully() throws Exception {
        String indexId = "Invoice";
        String connectionID = "conn-01";
        String chunkType = "full";
        String friendlyName = "CustomerData";
        RetentionPolicyDTO retentionPolicyDTO = new RetentionPolicyDTO();
        retentionPolicyDTO.setRetentionDays(5);
        retentionPolicyDTO.setRetentionPolicyName("sampleRetentionPolicyName");
        retentionPolicyDTO.setRetentionSize(4);
        retentionPolicyDTO.setWarehouseIndex(true);
        String indexName = "i-invoice";
        String expectedMessage = "Index(s) Created Successfully!";
        String expectedDescription = "Your data is now organized and ready for action. The index has been created successfully,";
        Indices index = new Indices(indexName, friendlyName, true, false);
        
        try (MockedStatic<ElasticIndexUtil> utilMock = mockStatic(ElasticIndexUtil.class)) {
            utilMock.when(() -> ElasticIndexUtil.checkAndCreateIndex(indexName, friendlyName.toLowerCase(), retentionPolicyDTO))
                    .thenReturn(true);

            doNothing().when(streamCreationService).createStreams(connectionID, friendlyName, chunkType);

            WarehouseIndexSetEntity mockEntity = new WarehouseIndexSetEntity();
            mockEntity.setId("IDX-123");
            mockEntity.setPipelineId("SamplePipelineId");
            mockEntity.setConnection_id(connectionID);
            mockEntity.setIndicesList(Arrays.asList(index));
            mockEntity.setShards(3);
            mockEntity.setReplicas(2);
            mockEntity.setMaxSegments(5);
            mockEntity.setRefresh_interval(60);
            mockEntity.setWarehouseId("SampleWarehouseId");
            mockEntity.setNodeId("SampleNodeId");
            mockEntity.setCreatedAt(LocalDateTime.now());
            
            
            when(warehouseIndexSetRepository.save(any(WarehouseIndexSetEntity.class))).thenReturn(mockEntity);

            Map<String, Object> result = indexCreationServiceImpl.createIndex(indexId, connectionID, chunkType, friendlyName, retentionPolicyDTO);

            assertNotNull(result);
            assertEquals("IDX-123", result.get(Constants.INDEX_ID_FOR_INDEX));
            assertEquals(indexName.toUpperCase(), result.get(Constants.DATALAKE_INDEX_ID_FOR_INDEX));
            assertEquals(expectedMessage, result.get(Constants.MESSAGE_FOR_INDEX));
            assertEquals(expectedDescription, result.get(Constants.DESCRIPTION_FOR_INDEX));

            verify(streamCreationService).createStreams(connectionID, friendlyName, chunkType);

            verify(warehouseIndexSetRepository).save(any(WarehouseIndexSetEntity.class));
        }
    }
	
    @Test
    void testCreateIndex_WhenIndexAlreadyExists_AndMappingIsFound() {
        String indexId = "ExistingIndex";
        String connectionID = "conn-456";
        String chunkType = "partial";
        String friendlyName = "MyOldIndex";

        String indexName = "i-existingindex";
        String expectedIndexName = "i-invoice";

        try (MockedStatic<ElasticIndexUtil> utilMock = mockStatic(ElasticIndexUtil.class)) {
        	RetentionPolicyDTO retentionPolicyDTO = new RetentionPolicyDTO();
		    retentionPolicyDTO.setWarehouseIndex(true);
            utilMock.when(() -> ElasticIndexUtil.checkAndCreateIndex(expectedIndexName, friendlyName.toLowerCase(),retentionPolicyDTO))
                    .thenReturn(false);

        MappingOfIndexEntity mockMapping = new MappingOfIndexEntity();
        when(mappingOfIndexRepository.findByConnectionId(connectionID))
            .thenReturn(Optional.of(mockMapping));

        WarehouseIndexSetEntity existingWarehouseEntity = new WarehouseIndexSetEntity();
        existingWarehouseEntity.setId("existing-id");

        when(warehouseIndexSetRepository.findByAliasInIndicesList(friendlyName))
            .thenReturn(existingWarehouseEntity);

        Map<String, Object> result = indexCreationServiceImpl.createIndex(indexId, connectionID, chunkType, friendlyName, null);

        assertEquals("existing-id", result.get("indexId"));
    
        }
    }
	   
    @Test
    void testCreateIndex_WhenIndexCreationFails_AndNoMappingFound() {
        String indexId = "NewIndex";
        String connectionID = "conn-789";
        String chunkType = "raw";
        String friendlyName = "NewFriendly";
        String expectedIndexName = "i-invoice";
        String indexName = "i-newindex";

        RetentionPolicyDTO retentionPolicyDTO = new RetentionPolicyDTO();
	    retentionPolicyDTO.setWarehouseIndex(true);
    
        try (MockedStatic<ElasticIndexUtil> utilMock = mockStatic(ElasticIndexUtil.class)) {
            utilMock.when(() -> ElasticIndexUtil.checkAndCreateIndex(expectedIndexName, friendlyName.toLowerCase(), retentionPolicyDTO))
                    .thenReturn(false);

        Map<String, Object> result = indexCreationServiceImpl.createIndex(indexId, connectionID, chunkType, friendlyName, null);

        assertNull(result.get("indexId"));
      
      }
    }
    
    //@Test
    void getAllDataByIndexNameTest() throws Exception {
        String indexName = "test-index";
        int page = 1;
        int size = 10;

        SearchResponse searchResponseSuccess = mock(SearchResponse.class);
        SearchHits searchHitsSuccess = mock(SearchHits.class);
        SearchHit[] searchHitsArraySuccess = new SearchHit[1];
        SearchHit searchHitSuccess = mock(SearchHit.class);
        when(searchHitSuccess.getSourceAsString())
                .thenReturn("{\"timestamp\": \"2025-01-20T10:32:20\", \"field\": \"value\"}");
        searchHitsArraySuccess[0] = searchHitSuccess;
        when(searchHitsSuccess.getHits()).thenReturn(searchHitsArraySuccess);
        when(searchHitsSuccess.getTotalHits()).thenReturn(new TotalHits(1, TotalHits.Relation.EQUAL_TO));
        when(searchResponseSuccess.getHits()).thenReturn(searchHitsSuccess);
        when(clientHighLevelClient.search(any(), eq(RequestOptions.DEFAULT))).thenReturn(searchResponseSuccess);

        HashMap<String, Object> resultSuccess = indexCreationServiceImpl.getAllDataByIndexName(indexName, page, size);
        assertEquals(1L, resultSuccess.get("total_count"));
        assertNotNull(resultSuccess.get("rows"));
        assertTrue(((List) resultSuccess.get("rows")).size() > 0);

        SearchResponse searchResponseEmpty = mock(SearchResponse.class);
        SearchHits searchHitsEmpty = mock(SearchHits.class);
        SearchHit[] searchHitsArrayEmpty = new SearchHit[0];
        when(searchHitsEmpty.getHits()).thenReturn(searchHitsArrayEmpty);
        when(searchHitsEmpty.getTotalHits()).thenReturn(new TotalHits(0, TotalHits.Relation.EQUAL_TO));
        when(searchResponseEmpty.getHits()).thenReturn(searchHitsEmpty);
        when(clientHighLevelClient.search(any(), eq(RequestOptions.DEFAULT))).thenReturn(searchResponseEmpty);

        HashMap<String, Object> resultEmpty = indexCreationServiceImpl.getAllDataByIndexName(indexName, page, size);
        assertEquals(0L, resultEmpty.get("total_count"));
        assertEquals(0, ((List) resultEmpty.get("rows")).size());

        when(clientHighLevelClient.search(any(), eq(RequestOptions.DEFAULT)))
                .thenThrow(new RuntimeException("Elasticsearch error"));

        HashMap<String, Object> resultException = indexCreationServiceImpl.getAllDataByIndexName(indexName, page, size);
        assertEquals(0, resultException.get("total_count"));
        assertEquals(0, ((List) resultException.get("rows")).size());

        SearchResponse searchResponseWithTimestamp = mock(SearchResponse.class);
        SearchHits searchHitsWithTimestamp = mock(SearchHits.class);
        SearchHit[] searchHitsArrayWithTimestamp = new SearchHit[1];
        SearchHit searchHitWithTimestamp = mock(SearchHit.class);
        when(searchHitWithTimestamp.getSourceAsString())
                .thenReturn("{\"timestamp\": \"2024-12-27T12:00:00\", \"field\": \"value\"}");
        searchHitsArrayWithTimestamp[0] = searchHitWithTimestamp;
        when(searchHitsWithTimestamp.getHits()).thenReturn(searchHitsArrayWithTimestamp);
        when(searchHitsWithTimestamp.getTotalHits()).thenReturn(new TotalHits(1, TotalHits.Relation.EQUAL_TO));
        when(searchResponseWithTimestamp.getHits()).thenReturn(searchHitsWithTimestamp);
        when(clientHighLevelClient.search(any(), eq(RequestOptions.DEFAULT))).thenReturn(searchResponseWithTimestamp);

        HashMap<String, Object> resultWithFormattedTimestamp = indexCreationServiceImpl.getAllDataByIndexName(indexName,
                page, size);
        List<Map<String, Object>> rows = (List<Map<String, Object>>) resultWithFormattedTimestamp.get("rows");
    }

    @Test
    void testWarehouseCreateIndex_FriendlyNameExistsSameConnectionId_ThrowsException() {
        AggregationResults<MappingOfIndexEntity> aggregationResults = mock(AggregationResults.class);
        when(aggregationResults.getMappedResults())
        .thenReturn(Collections.singletonList(mappingOfIndexEntity));

        when(mongoTemplate.aggregate(any(Aggregation.class), eq("mapping_of_index"), eq(MappingOfIndexEntity.class)))
                .thenReturn(aggregationResults);

        CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
            indexCreationServiceImpl.warehouseCreateIndex(warehouseIndexDTO);
        });
        assertEquals(HttpStatus.BAD_REQUEST.toString(), exception.getErrorCode());
        assertEquals("friendly.name.already.exists", exception.getErrorMsg());
        verify(mongoTemplate, times(1)).aggregate(any(Aggregation.class), eq("mapping_of_index"), eq(MappingOfIndexEntity.class));
    }

    @Test
    void testWarehouseCreateIndex_SameNodeIdAndPreviousNodeId_ThrowsException() {
        warehouseIndexDTO.setPreviousNodeId("node1");
        AggregationResults<MappingOfIndexEntity> aggregationResults = mock(AggregationResults.class);
        when(aggregationResults.getMappedResults()).thenReturn(new ArrayList<>());
        when(mongoTemplate.aggregate(any(Aggregation.class), eq("mapping_of_index"), eq(MappingOfIndexEntity.class)))
                .thenReturn(aggregationResults);

        CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
            indexCreationServiceImpl.warehouseCreateIndex(warehouseIndexDTO);
        });
        assertEquals(HttpStatus.BAD_REQUEST.toString(), exception.getErrorCode());
        assertEquals("data.does.not.exist", exception.getErrorMsg());
    }

    @Test
    void testWarehouseCreateIndex_ExistingPipelineId_ReturnsExistingIndex() {
        AggregationResults<MappingOfIndexEntity> aggregationResults = mock(AggregationResults.class);
        when(aggregationResults.getMappedResults()).thenReturn(new ArrayList<>());
        when(mongoTemplate.aggregate(any(Aggregation.class), eq("mapping_of_index"), eq(MappingOfIndexEntity.class)))
                .thenReturn(aggregationResults);
        when(warehouseIndexSetRepository.findByPipelineId(anyString())).thenReturn(warehouseIndexSetEntity);

        Map<String, Object> result = indexCreationServiceImpl.warehouseCreateIndex(warehouseIndexDTO);

        assertNotNull(result);
        assertEquals("index123", result.get(Constants.INDEX_ID_FOR_INDEX));
        assertEquals("Index(s) Created Successfully!", result.get(Constants.MESSAGE_FOR_INDEX));
        verify(warehouseIndexSetRepository, times(1)).findByPipelineId(anyString());
        verify(warehouseIndexSetRepository, never()).save(any());
    }

    @Test
    void testWarehouseCreateIndex_NewIndexWithNonEmptyIndices_Success() {
        List<IndicesDTO> indicesDTOList = new ArrayList<>();
        IndicesDTO indicesDTO = new IndicesDTO();
        indicesDTO.setIndexName("index1");
        indicesDTO.setSchemaName("schema1");
        indicesDTO.setCustom(false);
        indicesDTO.setProcessDataInsert(true);
        indicesDTOList.add(indicesDTO);
        warehouseIndexDTO.setIndices(indicesDTOList);

        AggregationResults<MappingOfIndexEntity> aggregationResults = mock(AggregationResults.class);
        when(aggregationResults.getMappedResults()).thenReturn(new ArrayList<>());
        when(mongoTemplate.aggregate(any(Aggregation.class), eq("mapping_of_index"), eq(MappingOfIndexEntity.class)))
                .thenReturn(aggregationResults);
        when(warehouseIndexSetRepository.findByPipelineId(anyString())).thenReturn(null);
        when(warehouseIndexSetRepository.save(any(WarehouseIndexSetEntity.class))).thenReturn(warehouseIndexSetEntity);
        when(nodeConfigurationRepository.findByNodeId(anyString())).thenReturn(Optional.of(nodeConfigurationDataEntity));
        when(nodeConfigurationRepository.save(any(NodeConfigurationDataEntity.class))).thenReturn(nodeConfigurationDataEntity);

        Map<String, Object> result = indexCreationServiceImpl.warehouseCreateIndex(warehouseIndexDTO);

        assertNotNull(result);
        assertEquals("index123", result.get(Constants.INDEX_ID_FOR_INDEX));
        assertTrue(result.get(Constants.DATALAKE_INDEX_ID_FOR_INDEX) instanceof List);
        verify(warehouseIndexSetRepository, times(1)).save(any(WarehouseIndexSetEntity.class));
    }

    @Test
    void testWarehouseCreateIndex_CreateIndexFails_ThrowsException() {
        AggregationResults<MappingOfIndexEntity> aggregationResults = mock(AggregationResults.class);
        when(aggregationResults.getMappedResults()).thenReturn(new ArrayList<>());
        when(mongoTemplate.aggregate(any(Aggregation.class), eq("mapping_of_index"), eq(MappingOfIndexEntity.class)))
                .thenReturn(aggregationResults);
        when(warehouseIndexSetRepository.findByPipelineId(anyString())).thenReturn(null);
        when(sequenceGeneratorConfig.generateId(anyString(), anyString(), anyString(), anyBoolean())).thenReturn("dw-conn123");
        
        RetentionPolicyDTO retentionPolicyDTO = new RetentionPolicyDTO();
	    retentionPolicyDTO.setWarehouseIndex(true);
        try (MockedStatic<ElasticIndexUtil> utilMock = mockStatic(ElasticIndexUtil.class)) {
            utilMock.when(() -> ElasticIndexUtil.checkAndCreateIndex(expectedIndexName, friendlyName.toLowerCase(), retentionPolicyDTO))
                    .thenReturn(true);

            CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
                indexCreationServiceImpl.warehouseCreateIndex(warehouseIndexDTO);
            });
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.toString(), exception.getErrorCode());
            assertEquals("missing.request.file.msg", exception.getErrorMsg());
            verify(warehouseIndexSetRepository, never()).save(any());
        }
    }
    
    @Test
    void testGetAllFriendlyName() {

        MappingOfIndexEntity entity = mock(MappingOfIndexEntity.class);
        MappingIndexWithConnectionInfo indexInfo = mock(MappingIndexWithConnectionInfo.class);

        when(indexInfo.getFriendlyName()).thenReturn("fname1");

        when(entity.getMappingIndexWithConnectionInfo())
                .thenReturn(List.of(indexInfo));

        when(mappingOfIndexRepository.findAll())
                .thenReturn(List.of(entity));

        List<String> result = indexCreationServiceImpl.getAllFriendlyName();

        assertEquals(1, result.size());
        assertEquals("fname1", result.get(0));
    }
    
    @Test
    void testFindAllDataLakeCategory() {

        MappingOfIndexEntity entity = mock(MappingOfIndexEntity.class);
        MappingIndexWithConnectionInfo indexInfo = mock(MappingIndexWithConnectionInfo.class);
        ConnectionInfo conn1 = mock(ConnectionInfo.class);
        ConnectionInfo conn2 = mock(ConnectionInfo.class);

        when(conn1.getCategorization()).thenReturn("cat-A");
        when(conn2.getCategorization()).thenReturn("cat-B");

        when(indexInfo.getConnectionInfo())
                .thenReturn(List.of(conn1, conn2));

        when(entity.getMappingIndexWithConnectionInfo())
                .thenReturn(List.of(indexInfo));

        when(mappingOfIndexRepository.findAll())
                .thenReturn(List.of(entity));

        List<String> list = indexCreationServiceImpl.findAllDataLakeCategory();

        assertEquals(List.of("cat-A", "cat-B"), list);
    }
    
    @Test
    void testGetChunkTypeAndDataChunk_Success() {

        String friendlyName = "testFN";

        MappingOfIndexEntity entity = mock(MappingOfIndexEntity.class);
        MappingIndexWithConnectionInfo index1 = mock(MappingIndexWithConnectionInfo.class);

        ConnectionInfo conn1 = mock(ConnectionInfo.class);
        ConnectionInfo conn2 = mock(ConnectionInfo.class);

        when(index1.getChunkType()).thenReturn("typeA");

        when(conn1.getTopic()).thenReturn("topic1");
        when(conn2.getTopic()).thenReturn("topic2");

        when(conn1.getCategorization()).thenReturn("cat1");
        when(conn2.getCategorization()).thenReturn("cat2");

        when(index1.getConnectionInfo()).thenReturn(List.of(conn1, conn2));

        when(entity.getMappingIndexWithConnectionInfo())
                .thenReturn(List.of(index1));

        when(mappingOfIndexRepository.findByFriendlyNameInMappingIndexWithTopics(friendlyName))
                .thenReturn(Optional.of(entity));

        Map<String, Object> result =indexCreationServiceImpl.getChunkTypeAndDataChunk(friendlyName);

        assertEquals("typeA", result.get("chunkType"));
        assertEquals(List.of("topic1", "topic2"), result.get("dataChunk"));
        assertEquals(List.of("cat1", "cat2"), result.get("logCategory"));
    }
    
    @Test
    void testGetChunkTypeAndDataChunk_NotFound() {

        when(mappingOfIndexRepository.findByFriendlyNameInMappingIndexWithTopics("unknown"))
                .thenReturn(Optional.empty());

        Map<String, Object> result = indexCreationServiceImpl.getChunkTypeAndDataChunk("unknown");

        assertTrue(result.isEmpty());
    }

}