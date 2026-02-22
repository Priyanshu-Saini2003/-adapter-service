package com.in2it.cats.adapter.serviceImpl;

import static org.junit.Assert.assertFalse;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.lucene.search.TotalHits;
import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.bulk.BulkResponse;
import org.elasticsearch.action.search.ClearScrollRequest;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.action.search.SearchScrollRequest;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.common.bytes.BytesArray;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.xcontent.XContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import com.fasterxml.jackson.databind.JsonNode;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.DataClassificationDTO;
import com.in2it.cats.adapter.dto.DataClassificationDetailsDTO;
import com.in2it.cats.adapter.dto.DataClassificationHeaderDataDTO;
import com.in2it.cats.adapter.dto.DataClassificationQueryDataDTO;
import com.in2it.cats.adapter.dto.LogDataPreviewDTO;
import com.in2it.cats.adapter.dto.MetricTypeDTO;
import com.in2it.cats.adapter.dto.MetricesCategoryDTO;
import com.in2it.cats.adapter.dto.ParseUnparseRequestDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
//import com.in2it.cats.adapter.entity.BucketsEntity;
import com.in2it.cats.adapter.entity.ClassificationEntity;
import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.exception.ElasticCustomException;
import com.in2it.cats.adapter.master.entity.ClassificationCondition;
import com.in2it.cats.adapter.master.entity.GroupByMaster;
import com.in2it.cats.adapter.master.entity.MetricCategory;
import com.in2it.cats.adapter.repo.BucketRepository;
import com.in2it.cats.adapter.repo.ClassificationConditionRepository;
import com.in2it.cats.adapter.repo.ClassificationRepository;
import com.in2it.cats.adapter.repo.DataClassificationRepository;
import com.in2it.cats.adapter.repo.GroupByRepository;
import com.in2it.cats.adapter.repo.MetricCategoryRepository;
import com.in2it.cats.adapter.repo.NodeConfigurationRepository;
import com.in2it.cats.adapter.service.DataSourceService;
import com.in2it.cats.adapter.service.IndexCreationService;
import com.in2it.cats.adapter.util.ElasticIndexUtil;
import com.in2it.cats.adapter.v2.serviceImpl.ClassificationServiceImpl;

@ExtendWith(MockitoExtension.class)
class DataClassificationServiceImplTest {

    @InjectMocks
    private DataClassificationServiceImpl dataClassificationService;

    @Mock
    private ClassificationConditionRepository classificationConditionRepository;

    @Mock
    private BucketRepository bucketRepository;

    @Mock
    private DataClassificationRepository dataClassificationRepository;

    @Mock
    private IndexCreationService indexCreationService;

    @Mock
    private MetricCategoryRepository metricCategoryRepository;

    @Mock
    private RestHighLevelClient restHighLevelClient;

    @Mock
    private NodeConfigurationRepository nodeConfigurationRepository;

    @Mock
    private GroupByRepository groupByRepository;

    @Mock
    private ClassificationRepository classificationRepository;

    @Mock
    private DataSourceService dataSourceService;

    @Mock
    private DataSourceServiceImpl dataSourceServiceImpl;

    @Mock
    private ElasticIndexUtil elasticIndexUtil;

    private DataClassificationDTO dataClassificationDTO;
    private NodeConfigurationDataEntity nodeConfigurationData;
    private ClassificationEntity classification;

    @BeforeEach
    void setUp() {

        dataClassificationDTO = new DataClassificationDTO();
        dataClassificationDTO.setNodeId("node1");
        dataClassificationDTO.setPreviousNodeId("node0");
        dataClassificationDTO.setPipelineId("pipeline1");

        DataClassificationDetailsDTO detail = new DataClassificationDetailsDTO();
        List<DataClassificationHeaderDataDTO> headers = new ArrayList<>();
        DataClassificationHeaderDataDTO dataClassificationHeaderDataDTO = new DataClassificationHeaderDataDTO();
        dataClassificationHeaderDataDTO.setActive(true);
        dataClassificationHeaderDataDTO.setIsSelected(true);
        dataClassificationHeaderDataDTO.setFieldName("field1");
        dataClassificationHeaderDataDTO.setHeaderName("header1");
        dataClassificationHeaderDataDTO.setHeaderDataType("text");
        headers.add(dataClassificationHeaderDataDTO);
        detail.setHeaders(headers);

        List<DataClassificationQueryDataDTO> queryData = new ArrayList<>();
        DataClassificationQueryDataDTO dataClassificationQueryDataDTO = new DataClassificationQueryDataDTO();
        dataClassificationQueryDataDTO.setHeader("header1");
        dataClassificationQueryDataDTO.setCondition("CONTAINS");
        dataClassificationQueryDataDTO.setKeywords(new String[] {"value1"});
        dataClassificationQueryDataDTO.setLogic("AND");

        queryData.add(dataClassificationQueryDataDTO);
        detail.setQueryData(queryData);
        detail.setClassificationGroupBy("group1");

        List<MetricesCategoryDTO> metricCategories = new ArrayList<>();
        MetricesCategoryDTO metricCategory = new MetricesCategoryDTO();
        metricCategory.setCustom(false);
        metricCategory.setMetricCategoryName("category1");

        metricCategory.setMetricTypes(Arrays.asList(new MetricTypeDTO("type1", false)));
        metricCategories.add(metricCategory);
        detail.setMetricesCategory(metricCategories);

        dataClassificationDTO.setDetails(Arrays.asList(detail));

        nodeConfigurationData = new NodeConfigurationDataEntity();
        nodeConfigurationData.setNodeId("node0");
        nodeConfigurationData.setSampleIndexName("sample_index");

        classification = new ClassificationEntity();
        ClassificationEntity.ClassifiedData classifiedData = new ClassificationEntity.ClassifiedData();
        classifiedData.setClassifiedHeaders(new ArrayList<>());
        classification.setClassifiedData(classifiedData);
    }

    @Test
    void testGetAllClassificationCondition() {
        List<ClassificationCondition> conditions = Arrays.asList(new ClassificationCondition());
        when(classificationConditionRepository.findAll()).thenReturn(conditions);

        ResponseDTO response = dataClassificationService.getAllClassificationCondition();

        assertTrue(response.isSuccess());
        assertEquals(conditions, response.getData());
        verify(classificationConditionRepository).findAll();
    }

    @Test
    void testGetClassificationBucketData_NodeNotFound() {
        when(nodeConfigurationRepository.findByNodeId("node1"))
            .thenReturn(Optional.empty());

        CatsCustomException exception = assertThrows(CatsCustomException.class,
            () -> dataClassificationService.getClassificationBucketData("node1", "node0", 0, 10));

        assertEquals(HttpStatus.NOT_FOUND.toString(), exception.getErrorCode());
    }

    @Test
    void testGetClassificationBucketData_IndexNotFound() {
        NodeConfigurationDataEntity config = new NodeConfigurationDataEntity();
        config.setSampleIndexName(null);

        when(nodeConfigurationRepository.findByNodeId("node1"))
            .thenReturn(Optional.of(config));

        assertThrows(NullPointerException.class, () -> dataClassificationService.getClassificationBucketData("node1", "node0", 0, 10));

    }
    
    @Test
    void getClassificationBucketData_shouldReturnResultSuccessfully() throws Exception {

        NodeConfigurationDataEntity entity = new NodeConfigurationDataEntity();
        entity.setSampleIndexName("sample_index");

        when(nodeConfigurationRepository.findByNodeId("node1"))
                .thenReturn(Optional.of(entity));

        SearchHit hit = new SearchHit(1);
        hit.sourceRef(new BytesArray("{\"message\":\"hello\",\"level\":\"info\"}"));

        SearchHits searchHits = new SearchHits(
                new SearchHit[]{hit},
                new TotalHits(1, TotalHits.Relation.EQUAL_TO),
                1.0f
        );

        SearchResponse searchResponse = mock(SearchResponse.class);
        when(searchResponse.getHits()).thenReturn(searchHits);

        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                .thenReturn(searchResponse);

        Map<String, Object> result = dataClassificationService.getClassificationBucketData("node1", null, 0, 10);

        List<?> rows = (List<?>) result.get("rows");

        assertEquals(1, rows.size());

        JsonNode node = (JsonNode) rows.get(0);
        assertEquals("hello", node.get("message").asText());
        assertEquals("info", node.get("level").asText());
    }


    @Test
    void classifyLogData_shouldProcessAndIndexSuccessfully() throws Exception {

        ClassificationEntity.QueryData qd = new ClassificationEntity.QueryData();
        qd.setCondition("contains");
        qd.setHeader("message");
        qd.setKeywords(new String[]{"value1", "value2"});
        qd.setLogic("AND");

        ClassificationEntity.MetricType type = new ClassificationEntity.MetricType();
        type.setMetricTypeName("error");

        ClassificationEntity.MetricCategory category = new ClassificationEntity.MetricCategory();
        category.setMetricCategoryName("logs");
        category.setMetricType(Collections.singletonList(type));

        ClassificationEntity.ConfigurationDetails detail = new ClassificationEntity.ConfigurationDetails();
        detail.setQueryData(Collections.singletonList(qd));
        detail.setMetricesCategory(Collections.singletonList(category));
        detail.setGroupBy("level");

        List<ClassificationEntity.ConfigurationDetails> details = Collections.singletonList(detail);

        SearchResponse firstResponse = mock(SearchResponse.class);
        SearchHits hits = mock(SearchHits.class);

        SearchHit hit = mock(SearchHit.class);
        when(hit.getId()).thenReturn("doc1");

        Map<String, Object> sourceMap = new HashMap<>();
        sourceMap.put("message", "hello");
        when(hit.getSourceAsMap()).thenReturn(sourceMap);

        when(hits.getHits()).thenReturn(new SearchHit[]{hit});
        when(firstResponse.getHits()).thenReturn(hits);
        when(firstResponse.getScrollId()).thenReturn("scroll-123");

        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                .thenReturn(firstResponse);

        SearchResponse scrollResponse = mock(SearchResponse.class);
        SearchHits emptyHits = mock(SearchHits.class);
        when(emptyHits.getHits()).thenReturn(new SearchHit[]{});
        when(scrollResponse.getHits()).thenReturn(emptyHits);
        when(scrollResponse.getScrollId()).thenReturn("scroll-123");

        when(restHighLevelClient.scroll(any(SearchScrollRequest.class), eq(RequestOptions.DEFAULT)))
                .thenReturn(scrollResponse);

        BulkResponse bulkResponse = mock(BulkResponse.class);
        when(restHighLevelClient.bulk(any(BulkRequest.class), eq(RequestOptions.DEFAULT)))
                .thenReturn(bulkResponse);

        dataClassificationService.classifyLogData(details, "test-index");

        verify(restHighLevelClient, times(1))
                .search(any(SearchRequest.class), eq(RequestOptions.DEFAULT));

        verify(restHighLevelClient, times(1))
                .scroll(any(SearchScrollRequest.class), eq(RequestOptions.DEFAULT));

        verify(restHighLevelClient, times(1))
                .bulk(any(BulkRequest.class), eq(RequestOptions.DEFAULT));
    }


    @Test
    void classifyLogData_shouldThrowException_whenSearchFails() throws Exception {

        ClassificationEntity.ConfigurationDetails detail = new ClassificationEntity.ConfigurationDetails();
        detail.setQueryData(Collections.emptyList());
        List<ClassificationEntity.ConfigurationDetails> details = Collections.singletonList(detail);

        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                .thenThrow(new IOException("ES down"));

        assertThrows(CatsCustomException.class, () ->
                dataClassificationService.classifyLogData(details, "test-index"));
    }
    
    @Test
    void classifyLogData_shouldUseElseBranchForBoolQuery() throws Exception {
        ClassificationEntity.QueryData queryData = new ClassificationEntity.QueryData();
        queryData.setHeader("message");
        queryData.setCondition(Constants.MATCHES);
        queryData.setKeywords(new String[] { "hello" });

        ClassificationEntity.ConfigurationDetails detail = new ClassificationEntity.ConfigurationDetails();
        detail.setQueryData(List.of(queryData));

        List<ClassificationEntity.ConfigurationDetails> details = List.of(detail);

        SearchHit[] hits = new SearchHit[0];

        org.elasticsearch.search.SearchHits searchHits = mock(org.elasticsearch.search.SearchHits.class);
        when(searchHits.getHits()).thenReturn(hits);

        org.elasticsearch.action.search.SearchResponse searchResponse = mock(org.elasticsearch.action.search.SearchResponse.class);
        when(searchResponse.getHits()).thenReturn(searchHits);
        when(searchResponse.getScrollId()).thenReturn("dummyScrollId");

        when(restHighLevelClient.search(any(org.elasticsearch.action.search.SearchRequest.class), Mockito.eq(RequestOptions.DEFAULT))).thenReturn(searchResponse);

        assertDoesNotThrow(() -> dataClassificationService.classifyLogData(details, "test_index"));
    }

    @Test
    void classifyLogData_shouldThrowElasticCustomException_onSearchIOException() throws Exception {
        ClassificationEntity.QueryData queryData = new ClassificationEntity.QueryData();
        queryData.setHeader("message");
        queryData.setCondition(Constants.MATCHES);

        ClassificationEntity.ConfigurationDetails detail = new ClassificationEntity.ConfigurationDetails();
        detail.setQueryData(List.of(queryData));

        List<ClassificationEntity.ConfigurationDetails> details = List.of(detail);

        CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
            dataClassificationService.classifyLogData(details, "test_index");
        });

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.toString(), exception.getErrorCode());
    }

    @Test
    void classifyLogData_shouldWrapUnknownException() {
        assertThrows(CatsCustomException.class, () ->
        dataClassificationService.classifyLogData(null, "index"));
    }
    

    @Test
    void classifyLogData_shouldUseElseBranchAndCatchIOException() throws Exception {
        ClassificationEntity.ConfigurationDetails detail = new ClassificationEntity.ConfigurationDetails();
        ClassificationEntity.QueryData queryData = new ClassificationEntity.QueryData();
        queryData.setCondition("UNKNOWN");
        queryData.setHeader("header");
        queryData.setKeywords(new String[]{"value"});
        List<ClassificationEntity.QueryData> queryDataList = new ArrayList<>();
        queryDataList.add(queryData);
        detail.setQueryData(queryDataList);

        List<ClassificationEntity.ConfigurationDetails> details = new ArrayList<>();
        details.add(detail);

        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                .thenThrow(new IOException("Test Exception"));

        CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
            dataClassificationService.classifyLogData(details, "test_index");
        });

        assertFalse(exception.getMessage().contains(Constants.CONNECTION_ERROR));
    }

    @Test
    void getPreviewMessages_shouldReturnMessagesSuccessfully() throws IOException {
        LogDataPreviewDTO previewDTO = new LogDataPreviewDTO();
        previewDTO.setNodeId("node1");
        previewDTO.setParserValue("parser1");
        previewDTO.setBucketName("bucket1");
        previewDTO.setPage(0);
        previewDTO.setSize(10);
        previewDTO.setDataPreview(false);

        NodeConfigurationDataEntity nodeEntity = new NodeConfigurationDataEntity();
        nodeEntity.setSampleIndexName("sample_index");
        when(nodeConfigurationRepository.findByNodeId("node1"))
                .thenReturn(Optional.of(nodeEntity));

        SearchHit searchHit = mock(SearchHit.class);
        Map<String, Object> sourceMap = new HashMap<>();
        sourceMap.put("field1", "value1");
        sourceMap.put("firstLayer", Map.of("nested1", "valueNested1"));
        sourceMap.put("secondLayer", Map.of("nested2", "valueNested2"));
        sourceMap.put("config", "configValue");
        when(searchHit.getSourceAsMap()).thenReturn(sourceMap);

        SearchHits searchHits = mock(SearchHits.class);
        when(searchHits.getHits()).thenReturn(new SearchHit[]{searchHit});
        TotalHits totalHits = new TotalHits(1, TotalHits.Relation.EQUAL_TO);
        when(searchHits.getTotalHits()).thenReturn(totalHits);

        SearchResponse searchResponse = mock(SearchResponse.class);
        when(searchResponse.getHits()).thenReturn(searchHits);

        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                .thenReturn(searchResponse);

        ResponseDTO responseDTO = dataClassificationService.getPreviewMessages(previewDTO);

        assertTrue(responseDTO.isSuccess());
        Map<String, Object> responseMap = (Map<String, Object>) responseDTO.getData();
        assertEquals(1L, responseMap.get("count"));
        List<Map<String, Object>> messages = (List<Map<String, Object>>) responseMap.get("messages");
        assertEquals(1, messages.size());
        Map<String, Object> message = messages.get(0);
        assertFalse(message.containsKey("config"));
        assertFalse(message.containsKey("firstLayer"));
        assertFalse(message.containsKey("secondLayer"));
        assertEquals("valueNested1", message.get("nested1"));
    }

    @Test
    void getPreviewMessages_shouldThrowElasticCustomExceptionOnIOException() throws IOException {
        LogDataPreviewDTO previewDTO = new LogDataPreviewDTO();
        previewDTO.setNodeId("node1");
        previewDTO.setParserValue("parser1");
        previewDTO.setBucketName("bucket1");
        previewDTO.setPage(0);
        previewDTO.setSize(10);
        previewDTO.setDataPreview(false);

        NodeConfigurationDataEntity nodeEntity = new NodeConfigurationDataEntity();
        nodeEntity.setSampleIndexName("sample_index");
        when(nodeConfigurationRepository.findByNodeId("node1"))
                .thenReturn(Optional.of(nodeEntity));

        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                .thenThrow(new IOException("Connection error"));

        ElasticCustomException exception = assertThrows(ElasticCustomException.class,
                () -> dataClassificationService.getPreviewMessages(previewDTO));

        assertEquals("Connection error", exception.getCause().getMessage());
    }

    @Test
    void getPreviewMessages_shouldHandleEmptyNodeConfigGracefully() throws IOException {
        LogDataPreviewDTO previewDTO = new LogDataPreviewDTO();
        previewDTO.setNodeId("node1");
        previewDTO.setParserValue("parser1");
        previewDTO.setBucketName("bucket1");
        previewDTO.setPage(0);
        previewDTO.setSize(10);
        previewDTO.setDataPreview(false);

        NodeConfigurationDataEntity nodeConfigEntity = new NodeConfigurationDataEntity();
        nodeConfigEntity.setSampleIndexName("dummy_index");

        when(nodeConfigurationRepository.findByNodeId("node1"))
                .thenReturn(Optional.of(nodeConfigEntity));


        String dummyIndexName = "dummy_index";

        SearchHit searchHit = mock(SearchHit.class);
        when(searchHit.getSourceAsMap()).thenReturn(new HashMap<>());
        SearchHits searchHits = mock(SearchHits.class);
        when(searchHits.getHits()).thenReturn(new SearchHit[]{searchHit});
        TotalHits totalHits = new TotalHits(0, TotalHits.Relation.EQUAL_TO);
        when(searchHits.getTotalHits()).thenReturn(totalHits);
        SearchResponse searchResponse = mock(SearchResponse.class);
        when(searchResponse.getHits()).thenReturn(searchHits);
        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                .thenAnswer(invocation -> {
                    SearchRequest req = invocation.getArgument(0);
                    if (req.indices() == null || req.indices().length == 0) {
                        req.indices(dummyIndexName);
                    }
                    return searchResponse;
                });

        ResponseDTO responseDTO = dataClassificationService.getPreviewMessages(previewDTO);
        Map<String, Object> responseMap = (Map<String, Object>) responseDTO.getData();
        assertEquals(0L, responseMap.get("count"));
    }



    @Test
    void testMetricCategoryAndTypeDropDown() {
        List<MetricCategory> categories = Arrays.asList(new MetricCategory());
        when(metricCategoryRepository.findAll()).thenReturn(categories);

        ResponseDTO response = dataClassificationService.metricCategoryAndTypeDropDown();

        assertTrue(response.isSuccess());
        assertEquals(categories, response.getData());
        verify(metricCategoryRepository).findAll();
    }

    @Test
    void testGroupByDropDown() {
        GroupByMaster groupBy = new GroupByMaster();
        groupBy.setName("group1");
        when(groupByRepository.findAll()).thenReturn(Arrays.asList(groupBy));

        ResponseDTO response = dataClassificationService.groupByDropDown();

        assertTrue(response.isSuccess());
        assertEquals(Arrays.asList("group1"), response.getData());
        verify(groupByRepository).findAll();
    }


    //@Test
    void testGetPreviewMessages_Success() throws IOException {
        LogDataPreviewDTO previewDTO = new LogDataPreviewDTO();
        previewDTO.setNodeId("node1");
        previewDTO.setParserValue("parser1");
        previewDTO.setBucketName("bucket1");
        previewDTO.setPage(0);
        previewDTO.setSize(10);
        previewDTO.setDataPreview(true);

        NodeConfigurationDataEntity config = new NodeConfigurationDataEntity();
        config.setSampleIndexName("sample_index");

        when(nodeConfigurationRepository.findByNodeId("node1"))
            .thenReturn(Optional.of(config));

        SearchResponse searchResponse = mock(SearchResponse.class);
        SearchHits searchHits = mock(SearchHits.class);
        SearchHit searchHit = mock(SearchHit.class);

        when(searchResponse.getHits()).thenReturn(searchHits);
        when(searchHits.getHits()).thenReturn(new SearchHit[]{searchHit});


        Map<String, Object> sourceMap = new HashMap<>();
        sourceMap.put("first_layer", Map.of("field1", "value1"));
        sourceMap.put("second_layer", Map.of("field2", "value2"));
        sourceMap.put("config", "configValue");

        when(searchHit.getSourceAsMap()).thenReturn(sourceMap);
        when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
            .thenReturn(searchResponse);

        assertThrows(NullPointerException.class, () -> dataClassificationService.getPreviewMessages(previewDTO));

    }


    @Test
    public void testGetAllClassificationCondition1() {
      List<ClassificationCondition> allCondition = new ArrayList<>();
      ClassificationCondition condition1 = new ClassificationCondition();
      ClassificationCondition condition2 = new ClassificationCondition();
      allCondition.add(condition1);
      allCondition.add(condition2);
      when(classificationConditionRepository.findAll()).thenReturn(allCondition);
      ResponseDTO expectedResponse = new ResponseDTO(true, allCondition, null);
      ResponseDTO actualResponse = dataClassificationService.getAllClassificationCondition();
      assertNotNull(actualResponse, "Response should not be null");
      assertEquals(expectedResponse.isSuccess(), actualResponse.isSuccess(), "Success flag should match");
      assertEquals(expectedResponse.getData(), actualResponse.getData(), "Data should match");
      verify(classificationConditionRepository, times(1)).findAll();
  }

//  @Test
//  public void testGetClassificationBucketHeadersForClassification() {
//      String nodeId = "123";
//      NodeConfigurationDataEntity nodeData = new NodeConfigurationDataEntity();
//      ClassificationEntity classification = new ClassificationEntity();
//      List<BucketsEntity.Header> classifiedHeaders = new ArrayList<>();
//      ClassificationEntity.ClassifiedData classifiedData = new ClassificationEntity.ClassifiedData();
//      classifiedData.setClassifiedHeaders(classifiedHeaders);
//      classification.setClassifiedData(classifiedData);
//      nodeData.setClassificationEntity(classification);
//      when(nodeConfigurationRepository.findByNodeId(nodeId)).thenReturn(Optional.of(nodeData));
//      List<BucketsEntity.Header> result = dataClassificationService.getClassificationBucketHeaders(nodeId, null);
//      assertNotNull(result, "Result should not be null");
//      assertEquals(classifiedHeaders, result, "Classified headers should match the expected headers");
//      verify(nodeConfigurationRepository, times(1)).findByNodeId(nodeId);
//  }

//  @Test
//  public void testGetClassificationBucketHeadersForNormalization() {
//      String nodeId = "node1";
//      NodeConfigurationDataEntity nodeData = new NodeConfigurationDataEntity();
//      NormalizationEntity normalization = new NormalizationEntity();
//      List<BucketsEntity.Header> normalizedHeaders = new ArrayList<>();
//      NormalizationEntity.NormalizedData normalizedData = new NormalizationEntity.NormalizedData();
//      normalizedData.setNormalizedHeaders(normalizedHeaders);
//      normalization.setNormalizedData(normalizedData);
//      nodeData.setNormalizationEntity(normalization);
//      when(nodeConfigurationRepository.findByNodeId(nodeId)).thenReturn(Optional.of(nodeData));
//      List<BucketsEntity.Header> result = dataClassificationService.getClassificationBucketHeaders(nodeId, null);
//      assertEquals(normalizedHeaders, result);
//      verify(nodeConfigurationRepository, times(1)).findByNodeId(nodeId);
//  }


  @Test
  void testApplyLogicalOperator_PrivateMethod() throws Exception {
      BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
      QueryBuilder query = QueryBuilders.termQuery("field1", "value1");
      String[] operators = {"AND", "OR", "NOT"};

      for (String operator : operators) {

          Method method = DataClassificationServiceImpl.class.getDeclaredMethod(
              "applyLogicalOperator", BoolQueryBuilder.class, String.class, QueryBuilder.class);
          method.setAccessible(true);
          method.invoke(dataClassificationService, boolQuery, operator, query);
      }
      assertNotNull(boolQuery);
  }

  @Test
  void getPreviewMessages_shouldIncludeSecondLayer_whenDataPreviewIsTrue() throws IOException {
      LogDataPreviewDTO previewDTO = new LogDataPreviewDTO();
      previewDTO.setNodeId("node1");
      previewDTO.setParserValue("parser1");
      previewDTO.setBucketName("bucket1");
      previewDTO.setDataPreview(true);
      previewDTO.setPage(0);
      previewDTO.setSize(10);

      NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
      nodeConfig.setSampleIndexName("sample_index");
      when(nodeConfigurationRepository.findByNodeId(previewDTO.getNodeId()))
              .thenReturn(Optional.of(nodeConfig));

      SearchHit searchHit = mock(SearchHit.class);
      Map<String, Object> secondLayerData = new HashMap<>();
      secondLayerData.put("key2", "value2");

      Map<String, Object> firstLayerData = new HashMap<>();
      firstLayerData.put("key1", "value1");

      Map<String, Object> sourceMap = new HashMap<>();
      sourceMap.put(Constants.FIRST_LAYER, firstLayerData);
      sourceMap.put(Constants.SECOND_LAYER, secondLayerData);
      sourceMap.put(Constants.CONFIG, "configValue");

      when(searchHit.getSourceAsMap()).thenReturn(sourceMap);

      SearchHits searchHits = mock(SearchHits.class);
      when(searchHits.getHits()).thenReturn(new SearchHit[]{searchHit});
      TotalHits totalHits = new TotalHits(1, TotalHits.Relation.EQUAL_TO);
      when(searchHits.getTotalHits()).thenReturn(totalHits);

      SearchResponse searchResponse = mock(SearchResponse.class);
      when(searchResponse.getHits()).thenReturn(searchHits);

      when(restHighLevelClient.search(any(), eq(RequestOptions.DEFAULT))).thenReturn(searchResponse);

      ResponseDTO responseDTO = dataClassificationService.getPreviewMessages(previewDTO);

      assertTrue(responseDTO.isSuccess());
      Map<String, Object> responseMap = (Map<String, Object>) responseDTO.getData();
      assertEquals(1L, responseMap.get(Constants.COUNT));

      List<Map<String, Object>> messages = (List<Map<String, Object>>) responseMap.get(Constants.MESSAGES);
      assertEquals(1, messages.size());

      Map<String, Object> message = messages.get(0);
      assertEquals("value1", message.get("key1"));
      assertEquals("value2", message.get("key2"));
      assertFalse(message.containsKey(Constants.FIRST_LAYER));
      assertFalse(message.containsKey(Constants.SECOND_LAYER));
      assertFalse(message.containsKey(Constants.CONFIG));
  }


  @Test
  void testGetClassificationBucketData_ElasticsearchException() throws IOException {
      NodeConfigurationDataEntity config = new NodeConfigurationDataEntity();
      config.setSampleIndexName("sample_index");

      when(nodeConfigurationRepository.findByNodeId("node1"))
          .thenReturn(Optional.of(config));

      when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
          .thenThrow(new IOException("Elasticsearch error"));

      Map<String, Object> result = dataClassificationService.getClassificationBucketData("node1", "node0", 0, 10);

      assertEquals(0, result.get("total_count"));
      assertTrue(((List<?>) result.get("rows")).isEmpty());
  }

  @Test
  void testGetPreviewMessages_NodeNotFound() {
      LogDataPreviewDTO previewDTO = new LogDataPreviewDTO();
      previewDTO.setNodeId("nonexistent");

      when(nodeConfigurationRepository.findByNodeId("nonexistent"))
          .thenReturn(Optional.empty());

      NullPointerException exception = assertThrows(NullPointerException.class,
          () -> dataClassificationService.getPreviewMessages(previewDTO));


  }

  @Test
  void testGetPasedAndUnparsedLog_ElasticsearchError() throws IOException {
      ParseUnparseRequestDTO requestDTO = new ParseUnparseRequestDTO();
      requestDTO.setNodeId("node1");
      requestDTO.setParsed(true);

      NodeConfigurationDataEntity config = new NodeConfigurationDataEntity();
      config.setSampleIndexName("sample_index");

      when(nodeConfigurationRepository.findByNodeId("node1"))
          .thenReturn(Optional.of(config));

      when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
          .thenThrow(new IOException("Elasticsearch error"));

      CatsCustomException exception = assertThrows(CatsCustomException.class,
          () -> dataClassificationService.getPasedAndUnparsedLog(requestDTO));

      assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.toString(), exception.getErrorCode());
  }

  private DataClassificationDTO createTestDataClassificationDTO() {
      DataClassificationDTO dto = new DataClassificationDTO();
      dto.setNodeId("node1");
      dto.setPreviousNodeId("node0");
      dto.setPipelineId("pipeline1");

      DataClassificationDetailsDTO detail = new DataClassificationDetailsDTO();
      DataClassificationHeaderDataDTO dataClassificationHeaderDataDTO = new DataClassificationHeaderDataDTO();
      dataClassificationHeaderDataDTO.setActive(true);
      dataClassificationHeaderDataDTO.setIsSelected(true);
      dataClassificationHeaderDataDTO.setFieldName("field1");
      dataClassificationHeaderDataDTO.setHeaderName("header1");
      dataClassificationHeaderDataDTO.setHeaderDataType("text");
      detail.setHeaders(Arrays.asList(
    		  dataClassificationHeaderDataDTO
      ));
      DataClassificationQueryDataDTO dataClassificationQueryDataDTO = new DataClassificationQueryDataDTO();
      dataClassificationQueryDataDTO.setCondition("CONTAINS");
      dataClassificationQueryDataDTO.setHeader("field1");
      dataClassificationQueryDataDTO.setKeywords(new String[]{"value1"});
      dataClassificationQueryDataDTO.setLogic("AND");
      detail.setQueryData(Arrays.asList(
    		  dataClassificationQueryDataDTO
      ));
      detail.setClassificationGroupBy("group1");

      MetricesCategoryDTO metricCategory = new MetricesCategoryDTO();
      metricCategory.setMetricCategoryName("category1");
      metricCategory.setMetricTypes(Arrays.asList(
          new MetricTypeDTO("type1", false)
      ));
      detail.setMetricesCategory(Arrays.asList(metricCategory));

      dto.setDetails(Arrays.asList(detail));
      return dto;
  }
  
  @Test
  void getParsedAndUnparsedLog_shouldReturnParsedLogsSuccessfully() throws IOException {
      ParseUnparseRequestDTO requestDTO = new ParseUnparseRequestDTO();
      requestDTO.setNodeId("node1");
      requestDTO.setPage(0);
      requestDTO.setSize(10);
      requestDTO.setParsed(true);

      NodeConfigurationDataEntity nodeConfigEntity = new NodeConfigurationDataEntity();
      nodeConfigEntity.setSampleIndexName("dummy_index");
      when(nodeConfigurationRepository.findByNodeId("node1"))
              .thenReturn(Optional.of(nodeConfigEntity));

      SearchHit searchHit = mock(SearchHit.class);
      Map<String, Object> sourceMap = new HashMap<>();
      Map<String, Object> firstLayer = new HashMap<>();
      firstLayer.put("field1", "value1");
      sourceMap.put(Constants.FIRST_LAYER, firstLayer);
      sourceMap.put(Constants.SECOND_LAYER, Map.of("field2", "value2"));
      sourceMap.put(Constants.CONFIG, "config_value");

      when(searchHit.getSourceAsMap()).thenReturn(sourceMap);

      SearchHits searchHits = mock(SearchHits.class);
      when(searchHits.getHits()).thenReturn(new SearchHit[]{searchHit});
      TotalHits totalHits = new TotalHits(1, TotalHits.Relation.EQUAL_TO);
      when(searchHits.getTotalHits()).thenReturn(totalHits);

      SearchResponse searchResponse = mock(SearchResponse.class);
      when(searchResponse.getHits()).thenReturn(searchHits);

      when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
              .thenReturn(searchResponse);

      ResponseDTO responseDTO = dataClassificationService.getPasedAndUnparsedLog(requestDTO);

      Map<String, Object> responseMap = (Map<String, Object>) responseDTO.getData();
      assertEquals(1L, responseMap.get(Constants.COUNT));

      List<Map<String, Object>> messages = (List<Map<String, Object>>) responseMap.get(Constants.MESSAGES);
      assertEquals(1, messages.size());
      Map<String, Object> msg = messages.get(0);
      assertTrue(msg.containsKey("field1"));
      assertTrue(msg.containsKey("field2"));
      assertFalse(msg.containsKey(Constants.CONFIG));
  }

  @Test
  void getParsedAndUnparsedLog_shouldReturnUnparsedLogsSuccessfully() throws IOException {
      ParseUnparseRequestDTO requestDTO = new ParseUnparseRequestDTO();
      requestDTO.setNodeId("node1");
      requestDTO.setPage(0);
      requestDTO.setSize(10);
      requestDTO.setParsed(false);

      NodeConfigurationDataEntity nodeConfigEntity = new NodeConfigurationDataEntity();
      nodeConfigEntity.setSampleIndexName("dummy_index");
      when(nodeConfigurationRepository.findByNodeId("node1"))
              .thenReturn(Optional.of(nodeConfigEntity));

      SearchHit searchHit = mock(SearchHit.class);
      Map<String, Object> sourceMap = new HashMap<>();
      sourceMap.put("someField", "someValue");
      sourceMap.put(Constants.CONFIG, "config_value");
      when(searchHit.getSourceAsMap()).thenReturn(sourceMap);

      SearchHits searchHits = mock(SearchHits.class);
      when(searchHits.getHits()).thenReturn(new SearchHit[]{searchHit});
      TotalHits totalHits = new TotalHits(1, TotalHits.Relation.EQUAL_TO);
      when(searchHits.getTotalHits()).thenReturn(totalHits);

      SearchResponse searchResponse = mock(SearchResponse.class);
      when(searchResponse.getHits()).thenReturn(searchHits);

      when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
              .thenReturn(searchResponse);

      ResponseDTO responseDTO = dataClassificationService.getPasedAndUnparsedLog(requestDTO);

      Map<String, Object> responseMap = (Map<String, Object>) responseDTO.getData();
      assertEquals(1L, responseMap.get(Constants.COUNT));

      List<Map<String, Object>> messages = (List<Map<String, Object>>) responseMap.get(Constants.MESSAGES);
      assertEquals(1, messages.size());
      Map<String, Object> msg = messages.get(0);
      assertTrue(msg.containsKey("someField"));
      assertFalse(msg.containsKey(Constants.CONFIG));
  }

  @Test
  void getParsedAndUnparsedLog_shouldThrowCatsCustomExceptionOnIOException() throws IOException {
      ParseUnparseRequestDTO requestDTO = new ParseUnparseRequestDTO();
      requestDTO.setNodeId("node1");
      requestDTO.setPage(0);
      requestDTO.setSize(10);
      requestDTO.setParsed(true);

      NodeConfigurationDataEntity nodeConfigEntity = new NodeConfigurationDataEntity();
      nodeConfigEntity.setSampleIndexName("dummy_index");
      when(nodeConfigurationRepository.findByNodeId("node1"))
              .thenReturn(Optional.of(nodeConfigEntity));

      when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
              .thenThrow(new IOException("Connection failed"));

      CatsCustomException exception = assertThrows(CatsCustomException.class, () ->
              dataClassificationService.getPasedAndUnparsedLog(requestDTO)
      );

      assertEquals("error.fetching.logs", exception.getErrorMsg());
  }

  @Test
  void clearScroll_shouldThrowElasticCustomException_onIOException() throws Exception {
      String scrollId = "dummyScrollId";

      doThrow(new IOException("Connection failed"))
              .when(restHighLevelClient).clearScroll(any(ClearScrollRequest.class), eq(RequestOptions.DEFAULT));

      Method clearScrollMethod = DataClassificationServiceImpl.class.getDeclaredMethod("clearScroll", String.class);
      clearScrollMethod.setAccessible(true);

      InvocationTargetException thrown = assertThrows(InvocationTargetException.class,
              () -> clearScrollMethod.invoke(dataClassificationService, scrollId));

      Throwable targetException = thrown.getTargetException();
      assertTrue(targetException instanceof ElasticCustomException);

      ElasticCustomException exception = (ElasticCustomException) targetException;
      assertEquals(HttpStatus.BAD_REQUEST.toString(), exception.getErrorCode());
      assertEquals("connection.error", exception.getErrorMsg());
      assertTrue(exception.getCause() instanceof IOException);
  }

}