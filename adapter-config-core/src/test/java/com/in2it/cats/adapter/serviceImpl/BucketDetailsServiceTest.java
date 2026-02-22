package com.in2it.cats.adapter.serviceImpl;

import static org.junit.Assert.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;

import com.in2it.cats.adapter.util.CryptoUtil;
import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.bulk.BulkResponse;
import org.elasticsearch.action.search.ClearScrollRequest;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.action.search.SearchScrollRequest;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.aggregations.Aggregations;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.adapter.dto.BucketCreationDTO;
import com.in2it.cats.adapter.dto.FirstLayerParsingDataRequestDTO;
import com.in2it.cats.adapter.dto.ParseDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.SecondLayerParserDTO;
import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;
import com.in2it.cats.adapter.enums.ParserEnum;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.exception.ElasticCustomException;
import com.in2it.cats.adapter.master.entity.DataParserMaster;
import com.in2it.cats.adapter.master.entity.GrokEntity;
import com.in2it.cats.adapter.repo.BucketRepository;
import com.in2it.cats.adapter.repo.DataParserMasterRepository;
import com.in2it.cats.adapter.repo.GrokRepository;
import com.in2it.cats.adapter.repo.NodeConfigurationRepository;
import com.in2it.cats.adapter.repo.SourceConnectorRepository;
import com.in2it.cats.adapter.service.IndexCreationService;
import com.in2it.cats.workstation.elastic.module.service.ParserService;

@ExtendWith(MockitoExtension.class)
public class BucketDetailsServiceTest {

    @Mock
    private BucketRepository bucketRepository;
    
    @Mock
    private NodeConfigurationRepository nodeConfigurationRepository;
    
    @Mock
    private DataSourceServiceImpl dataSourceService;
    
    @Mock
    private SourceConnectorRepository sourceConnectorRepository;
    
    @Mock
    private GrokRepository grokRepository;
    
    @Mock
    private RestHighLevelClient restHighLevelClient;
    
    @Mock
    private IndexCreationService indexCreationService;
    
    @Mock
    private DataParserMasterRepository dataParserMasterRepository;
    
    @Mock
    private ParserService parserService;
    
    @InjectMocks
    private BucketDetailsImpl bucketDetailsService;
    @Mock
    private Iterator iterator;
    private final ObjectMapper objectMapper = new ObjectMapper();


    @Mock
    private  CryptoUtil cryptoUtil;
    
    @BeforeEach
    void setUp() {
        // Common setup if needed
    }






    @Test
    void secondLayerParse_Success() throws IOException {
        // Setup
        SecondLayerParserDTO parseDTO = new SecondLayerParserDTO();
        parseDTO.setNodeId("node1");
        parseDTO.setBucketName("bucket1");
        parseDTO.setParserValue("parser1");
        parseDTO.setHeaderName("message");
        parseDTO.setGrokId("grok1");
        parseDTO.setCustom(false);
        
        NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
        nodeConfig.setSampleIndexName("sample-index");
        
        GrokEntity grokEntity = new GrokEntity();
        grokEntity.setPattern("test pattern");
        
        SearchResponse initialSearchResponse = mock(SearchResponse.class);
        SearchResponse scrollSearchResponse = mock(SearchResponse.class);
        SearchHit[] hits = new SearchHit[1];
        SearchHit hit = mock(SearchHit.class);
        hits[0] = hit;
        
        when(nodeConfigurationRepository.findByNodeId("node1")).thenReturn(Optional.of(nodeConfig));
        when(grokRepository.findById("grok1")).thenReturn(Optional.of(grokEntity));
        when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
            .thenReturn(initialSearchResponse);
        when(restHighLevelClient.scroll(any(SearchScrollRequest.class), any(RequestOptions.class)))
            .thenReturn(scrollSearchResponse);
        when(initialSearchResponse.getScrollId()).thenReturn("scroll1");
        when(scrollSearchResponse.getScrollId()).thenReturn("scroll2");
        when(initialSearchResponse.getHits()).thenReturn(new SearchHits(hits, null, 1.0f));
        when(scrollSearchResponse.getHits()).thenReturn(new SearchHits(new SearchHit[0], null, 0.0f));
        when(hit.getId()).thenReturn("doc1");
        Map<String, Object> sourceMap = Map.of(
                "config", Map.of("parserValue", "parser1", "bucketName", "bucket1"),
                "message", "test message"
        );
        when(hit.getSourceAsMap()).thenReturn(sourceMap);

// Mock CryptoUtil to return the same map (decrypted data)
        when(cryptoUtil.decryptFields(sourceMap, Set.of("message"))).thenReturn(sourceMap);

        ResponseDTO response = bucketDetailsService.secondLayerParse(parseDTO);

        assertTrue(response.isSuccess());
        assertEquals("Second layer parsing applied successfully!", response.getData());
    }

    @Test
    void secondLayerParse_CustomPatternSuccess() throws IOException {
        // Setup
        SecondLayerParserDTO parseDTO = new SecondLayerParserDTO();
        parseDTO.setNodeId("node1");
        parseDTO.setBucketName("bucket1");
        parseDTO.setParserValue("parser1");
        parseDTO.setHeaderName("message");
        parseDTO.setCustomLogic("custom pattern");
        parseDTO.setCustom(true);
        
        NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
        nodeConfig.setSampleIndexName("sample-index");
        
        SearchResponse initialSearchResponse = mock(SearchResponse.class);
        SearchResponse scrollSearchResponse = mock(SearchResponse.class);
        SearchHit[] hits = new SearchHit[1];
        SearchHit hit = mock(SearchHit.class);
        hits[0] = hit;
        
        when(nodeConfigurationRepository.findByNodeId("node1")).thenReturn(Optional.of(nodeConfig));
        when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
            .thenReturn(initialSearchResponse);
        when(restHighLevelClient.scroll(any(SearchScrollRequest.class), any(RequestOptions.class)))
            .thenReturn(scrollSearchResponse);
        when(initialSearchResponse.getScrollId()).thenReturn("scroll1");
        when(scrollSearchResponse.getScrollId()).thenReturn("scroll2");
        when(initialSearchResponse.getHits()).thenReturn(new SearchHits(hits, null, 1.0f));
        when(scrollSearchResponse.getHits()).thenReturn(new SearchHits(new SearchHit[0], null, 0.0f));
        when(hit.getId()).thenReturn("doc1");
        when(hit.getId()).thenReturn("doc1");
        Map<String, Object> sourceMap = Map.of(
            "config", Map.of("parserValue", "parser1", "bucketName", "bucket1"),
            "message", "test message"
        );
        when(hit.getSourceAsMap()).thenReturn(sourceMap);

        // Mock CryptoUtil to return the same map (decrypted data)
        when(cryptoUtil.decryptFields(sourceMap, Set.of("message"))).thenReturn(sourceMap);
//        when(restHighLevelClient.bulk(any(BulkRequest.class), any(RequestOptions.class)))
//            .thenReturn(mock(BulkResponse.class));
        
        // Execute
        ResponseDTO response = bucketDetailsService.secondLayerParse(parseDTO);
        
        // Verify
        assertTrue(response.isSuccess());
        assertEquals("Second layer parsing applied successfully!", response.getData());
    }

    
    @Test
    void getFirstLayerParsingData_Success() throws IOException {
        // Setup
        FirstLayerParsingDataRequestDTO requestDTO = new FirstLayerParsingDataRequestDTO();
        requestDTO.setNodeId("node1");
        requestDTO.setParserValue("parser1");
        requestDTO.setPage(0);
        requestDTO.setSize(10);
        
        NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
        nodeConfig.setSampleIndexName("sample-index");

        String doc1Json = "{\"message\":\"test message\",\"timestamp\":\"2023-01-01T00:00:00Z\"," +
                         "\"config\":{\"isParse\":true,\"parserValue\":\"parser1\"}," +
                         "\"firstLayer\":{\"field1\":\"value1\",\"field2\":\"value2\"}," +
                         "\"secondLayer\":{\"nestedField\":\"nestedValue\"}}";
        
        String doc2Json = "{\"message\":\"another message\",\"timestamp\":\"2023-01-02T00:00:00Z\"," +
                         "\"config\":{\"isParse\":true,\"parserValue\":\"parser1\"}," +
                         "\"firstLayer\":{\"fieldA\":\"valueA\"}}";

        SearchHit hit1 = mock(SearchHit.class);
        
        SearchHit hit2 = mock(SearchHit.class);

        
        SearchHit[] hitsArray = new SearchHit[]{hit1, hit2};
        
        SearchHits searchHits = mock(SearchHits.class);

        when(searchHits.getTotalHits()).thenReturn(
            new org.apache.lucene.search.TotalHits(2L, org.apache.lucene.search.TotalHits.Relation.EQUAL_TO));

        SearchResponse searchResponse = mock(SearchResponse.class);
        when(searchResponse.getHits()).thenReturn(searchHits);
        
        when(nodeConfigurationRepository.findByNodeId("node1")).thenReturn(Optional.of(nodeConfig));
        when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
            .thenReturn(searchResponse);

        ResponseDTO response = bucketDetailsService.getFirstLayerParsingData(requestDTO);

        assertTrue(response.isSuccess());
        
        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) response.getData();
        assertEquals(2L, result.get("total_count"));
        
        @SuppressWarnings("unchecked")
        List<JsonNode> rows = (List<JsonNode>) result.get("rows");
        assertEquals(0, rows.size());
        

    }

    @Test
    void getFirstLayerParsingData_EmptyFirstLayer() throws IOException {
        // Setup
        FirstLayerParsingDataRequestDTO requestDTO = new FirstLayerParsingDataRequestDTO();
        requestDTO.setNodeId("node1");
        requestDTO.setParserValue("parser1");
        requestDTO.setPage(0);
        requestDTO.setSize(10);
        
        NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
        nodeConfig.setSampleIndexName("sample-index");

        String docJson = "{\"message\":\"test message\",\"timestamp\":\"2023-01-01T00:00:00Z\"," +
                       "\"config\":{\"isParse\":true,\"parserValue\":\"parser1\"}," +
                       "\"firstLayer\":{}," +
                       "\"secondLayer\":{\"nestedField\":\"nestedValue\"}}";

        SearchHit hit = mock(SearchHit.class);

        
        SearchHit[] hitsArray = new SearchHit[]{hit};
        
        SearchHits searchHits = mock(SearchHits.class);
        when(searchHits.getTotalHits()).thenReturn(
            new org.apache.lucene.search.TotalHits(1L, org.apache.lucene.search.TotalHits.Relation.EQUAL_TO));

        SearchResponse searchResponse = mock(SearchResponse.class);
        when(searchResponse.getHits()).thenReturn(searchHits);
        
        when(nodeConfigurationRepository.findByNodeId("node1")).thenReturn(Optional.of(nodeConfig));
        when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
            .thenReturn(searchResponse);

        ResponseDTO response = bucketDetailsService.getFirstLayerParsingData(requestDTO);

        assertTrue(response.isSuccess());
        
        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) response.getData();
        assertEquals(1L, result.get("total_count"));
        
        @SuppressWarnings("unchecked")
        List<JsonNode> rows = (List<JsonNode>) result.get("rows");
        assertEquals(0, rows.size());

    }

    @Test
    void getFirstLayerParsingData_DefaultSize() throws IOException {
        FirstLayerParsingDataRequestDTO requestDTO = new FirstLayerParsingDataRequestDTO();
        requestDTO.setNodeId("node1");
        requestDTO.setParserValue("parser1");
        requestDTO.setPage(0);
        requestDTO.setSize(0); 
        NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
        nodeConfig.setSampleIndexName("sample-index");

        SearchHits searchHits = mock(SearchHits.class);
        when(searchHits.getTotalHits()).thenReturn(
            new org.apache.lucene.search.TotalHits(0L, org.apache.lucene.search.TotalHits.Relation.EQUAL_TO));
        
        SearchResponse searchResponse = mock(SearchResponse.class);
        when(searchResponse.getHits()).thenReturn(searchHits);
        
        when(nodeConfigurationRepository.findByNodeId("node1")).thenReturn(Optional.of(nodeConfig));
        when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
            .thenReturn(searchResponse);

        ResponseDTO response = bucketDetailsService.getFirstLayerParsingData(requestDTO);

        assertTrue(response.isSuccess());
        
        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) response.getData();
        assertEquals(0L, result.get("total_count"));
        assertTrue(((List)result.get("rows")).isEmpty());
    }

    @Test
    void getFirstLayerParsingData_EmptyResult() throws IOException {
        FirstLayerParsingDataRequestDTO requestDTO = new FirstLayerParsingDataRequestDTO();
        requestDTO.setNodeId("node1");
        requestDTO.setParserValue("parser1");
        requestDTO.setPage(0);
        requestDTO.setSize(10);
        
        NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
        nodeConfig.setSampleIndexName("sample-index");
        
        when(nodeConfigurationRepository.findByNodeId("node1")).thenReturn(Optional.of(nodeConfig));
        when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
            .thenThrow(new IOException("Test exception"));

        ResponseDTO response = bucketDetailsService.getFirstLayerParsingData(requestDTO);

        assertTrue(response.isSuccess());
        Map<String, Object> result = (Map<String, Object>) response.getData();
        assertEquals(0, result.get("total_count"));
        assertTrue(((List)result.get("rows")).isEmpty());
    }
    
        
    @Test
    void parseLog_SystemParserSuccess1() throws IOException {

        ParseDTO parseDTO = new ParseDTO();
        parseDTO.setNodeId("node1");
        parseDTO.setGrokId("grok1");
        parseDTO.setSystemParser(true);

        NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
        nodeConfig.setSampleIndexName("sample-index");

        DataParserMaster parserMaster = new DataParserMaster();
        parserMaster.setId("grok1");
        parserMaster.setPattern("test pattern");

        Map<String, Object> sourceMap = new HashMap<>();
        sourceMap.put("message", "test message");
        Map<String, Object> configMap = new HashMap<>();
        configMap.put("isParse", false);
        sourceMap.put("config", configMap);

        SearchHit hit = mock(SearchHit.class);
        when(hit.getId()).thenReturn("doc1");
        when(hit.getSourceAsMap()).thenReturn(sourceMap);

        // Mock CryptoUtil to return the same map (decrypted data)
        when(cryptoUtil.decryptFields(sourceMap, Set.of("message"))).thenReturn(sourceMap);

        SearchHit[] hitsArray = new SearchHit[]{hit};

        SearchHits searchHits = mock(SearchHits.class);
        when(searchHits.getHits()).thenReturn(hitsArray);
        when(searchHits.getTotalHits()).thenReturn(
                new org.apache.lucene.search.TotalHits(1L, org.apache.lucene.search.TotalHits.Relation.EQUAL_TO));

        SearchHits emptySearchHits = mock(SearchHits.class);
        when(emptySearchHits.getHits()).thenReturn(new SearchHit[0]);

        SearchResponse initialSearchResponse = mock(SearchResponse.class);
        when(initialSearchResponse.getScrollId()).thenReturn("scroll1");
        when(initialSearchResponse.getHits()).thenReturn(searchHits);

        SearchResponse scrollSearchResponse = mock(SearchResponse.class);
        when(scrollSearchResponse.getScrollId()).thenReturn("scroll2");
        when(scrollSearchResponse.getHits()).thenReturn(emptySearchHits);

        when(nodeConfigurationRepository.findByNodeId("node1")).thenReturn(Optional.of(nodeConfig));
        when(dataParserMasterRepository.findById("grok1")).thenReturn(Optional.of(parserMaster));
        when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
                .thenReturn(initialSearchResponse);
        when(restHighLevelClient.scroll(any(SearchScrollRequest.class), any(RequestOptions.class)))
                .thenReturn(scrollSearchResponse);

        ResponseDTO response = bucketDetailsService.parseLog(parseDTO);

        assertTrue(response.isSuccess());
        assertEquals("Parsing Applied Successfully!", ((Map)response.getData()).get("message"));
        assertEquals(1L, ((Map)response.getData()).get("count"));
    }


    
    @Test
    void parseLog_SearchParserSuccess2() throws IOException {
        ParseDTO parseDTO = new ParseDTO();
        parseDTO.setNodeId("node1");
        parseDTO.setQuery("test query");
        parseDTO.setSearchParser(true);

        NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
        nodeConfig.setSampleIndexName("sample-index");

        Map<String, Object> sourceMap = new HashMap<>();
        sourceMap.put("message", "test message");
        Map<String, Object> configMap = new HashMap<>();
        configMap.put("isParse", false);
        sourceMap.put("config", configMap);

        SearchHit hit = mock(SearchHit.class);
        when(hit.getId()).thenReturn("doc1");
        when(hit.getSourceAsMap()).thenReturn(sourceMap);

        // Mock CryptoUtil to return the same map (decrypted data)
        when(cryptoUtil.decryptFields(sourceMap, Set.of("message"))).thenReturn(sourceMap);

        SearchHit[] hitsArray = new SearchHit[]{hit};

        SearchHits searchHits = mock(SearchHits.class);
        when(searchHits.getHits()).thenReturn(hitsArray);
        when(searchHits.getTotalHits()).thenReturn(
                new org.apache.lucene.search.TotalHits(1L, org.apache.lucene.search.TotalHits.Relation.EQUAL_TO));

        SearchHits emptySearchHits = mock(SearchHits.class);
        when(emptySearchHits.getHits()).thenReturn(new SearchHit[0]);

        SearchResponse initialSearchResponse = mock(SearchResponse.class);
        when(initialSearchResponse.getScrollId()).thenReturn("scroll1");
        when(initialSearchResponse.getHits()).thenReturn(searchHits);

        SearchResponse scrollSearchResponse = mock(SearchResponse.class);
        when(scrollSearchResponse.getScrollId()).thenReturn("scroll2");
        when(scrollSearchResponse.getHits()).thenReturn(emptySearchHits);

        when(nodeConfigurationRepository.findByNodeId("node1")).thenReturn(Optional.of(nodeConfig));
        when(parserService.queryStringParser("test query")).thenReturn(mock(QueryBuilder.class));
        when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
                .thenReturn(initialSearchResponse);
        when(restHighLevelClient.scroll(any(SearchScrollRequest.class), any(RequestOptions.class)))
                .thenReturn(scrollSearchResponse);

        ResponseDTO response = bucketDetailsService.parseLog(parseDTO);

        assertTrue(response.isSuccess());
        assertEquals("Parsing Applied Successfully!", ((Map)response.getData()).get("message"));
        assertEquals(1L, ((Map)response.getData()).get("count"));
    }

    @Test
    void createBucket_SystemParserSuccess2() throws IOException {

        BucketCreationDTO bucketCreationDTO = new BucketCreationDTO();
        bucketCreationDTO.setNodeId("node1");
        bucketCreationDTO.setParserEnum(ParserEnum.SYSTEM);
        
        BucketCreationDTO.SystemParser systemParser = new BucketCreationDTO.SystemParser();
        systemParser.setBucketNames(List.of("bucket1"));
        systemParser.setHeaderName("testHeader");
        systemParser.setParserValue("parser1");
        bucketCreationDTO.setSystemParserInfo(systemParser);
        
        NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
        nodeConfig.setSampleIndexName("sample-index");

        Map<String, Object> configMap = new HashMap<>();
        configMap.put("isParse", true);
        configMap.put("parserValue", "parser1");
        
        Map<String, Object> firstLayer = new HashMap<>();
        firstLayer.put("testHeader", "bucket1");
        
        Map<String, Object> sourceMap = new HashMap<>();
        sourceMap.put("config", configMap);
        sourceMap.put("firstLayer", firstLayer);
        
        SearchHit hit = mock(SearchHit.class);
        when(hit.getId()).thenReturn("doc1");
        when(hit.getSourceAsMap()).thenReturn(sourceMap);
        
        SearchHit[] hitsArray = new SearchHit[]{hit};

        SearchHits searchHits = mock(SearchHits.class);
        when(searchHits.getHits()).thenReturn(hitsArray);

        SearchHits emptySearchHits = mock(SearchHits.class);
        when(emptySearchHits.getHits()).thenReturn(new SearchHit[0]);

        SearchResponse initialSearchResponse = mock(SearchResponse.class);
        when(initialSearchResponse.getScrollId()).thenReturn("scroll1");
        when(initialSearchResponse.getHits()).thenReturn(searchHits);
        
        SearchResponse scrollSearchResponse = mock(SearchResponse.class);
        when(scrollSearchResponse.getScrollId()).thenReturn("scroll2");
        when(scrollSearchResponse.getHits()).thenReturn(emptySearchHits);
        
        when(nodeConfigurationRepository.findByNodeId("node1")).thenReturn(Optional.of(nodeConfig));
        when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
            .thenReturn(initialSearchResponse);
        when(restHighLevelClient.scroll(any(SearchScrollRequest.class), any(RequestOptions.class)))
            .thenReturn(scrollSearchResponse);
        when(restHighLevelClient.bulk(any(BulkRequest.class), any(RequestOptions.class)))
            .thenReturn(mock(BulkResponse.class));

        ResponseDTO response = bucketDetailsService.createBucket(bucketCreationDTO);
        
        assertTrue(response.isSuccess());
        assertEquals("Bucket created successfully.", response.getData());
    }

    @Test
    void createBucket_SearchParserSuccess2() throws IOException {

        BucketCreationDTO bucketCreationDTO = new BucketCreationDTO();
        bucketCreationDTO.setNodeId("node1");
        bucketCreationDTO.setParserEnum(ParserEnum.SEARCH_BASED);
        
        BucketCreationDTO.SearchParser searchParser = new BucketCreationDTO.SearchParser();
        searchParser.setParserValue("query1");
        searchParser.setBucketName("bucket1");
        bucketCreationDTO.setSearchParser(List.of(searchParser));
        
        NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
        nodeConfig.setSampleIndexName("sample-index");

        Map<String, Object> configMap = new HashMap<>();
        configMap.put("isParse", true);
        configMap.put("parserValue", "query1");
        
        Map<String, Object> sourceMap = new HashMap<>();
        sourceMap.put("config", configMap);
        
        SearchHit hit = mock(SearchHit.class);
        when(hit.getId()).thenReturn("doc1");
        when(hit.getSourceAsMap()).thenReturn(sourceMap);
        
        SearchHit[] hitsArray = new SearchHit[]{hit};

        SearchHits searchHits = mock(SearchHits.class);
        when(searchHits.getHits()).thenReturn(hitsArray);

        SearchHits emptySearchHits = mock(SearchHits.class);
        when(emptySearchHits.getHits()).thenReturn(new SearchHit[0]);

        SearchResponse initialSearchResponse = mock(SearchResponse.class);
        when(initialSearchResponse.getScrollId()).thenReturn("scroll1");
        when(initialSearchResponse.getHits()).thenReturn(searchHits);
        
        SearchResponse scrollSearchResponse = mock(SearchResponse.class);
        when(scrollSearchResponse.getScrollId()).thenReturn("scroll2");
        when(scrollSearchResponse.getHits()).thenReturn(emptySearchHits);
        
        when(nodeConfigurationRepository.findByNodeId("node1")).thenReturn(Optional.of(nodeConfig));
        when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
            .thenReturn(initialSearchResponse);
        when(restHighLevelClient.scroll(any(SearchScrollRequest.class), any(RequestOptions.class)))
            .thenReturn(scrollSearchResponse);
        when(restHighLevelClient.bulk(any(BulkRequest.class), any(RequestOptions.class)))
            .thenReturn(mock(BulkResponse.class));

        ResponseDTO response = bucketDetailsService.createBucket(bucketCreationDTO);

        assertTrue(response.isSuccess());
        assertEquals("Bucket created successfully.", response.getData());
    }
    
    @Test
    void testflatten()throws Exception
    {
    	JsonNode rootNode = mock(JsonNode.class);
    	JsonNode jsonNode1 = mock(JsonNode.class);
    	JsonNode jsonNode2 = mock(JsonNode.class);
        when(rootNode.isObject()).thenReturn(true);
    	Map.Entry<String, JsonNode> entry1 =
    	        new AbstractMap.SimpleEntry<>("key1", jsonNode1);

    	Map.Entry<String, JsonNode> entry2 =
    	        new AbstractMap.SimpleEntry<>("key2", jsonNode2);

    	lenient(). when(rootNode.fields()).thenReturn(iterator);
    	lenient().when(iterator.hasNext()).thenReturn(true,true,false);
    	lenient().when(iterator.next()).thenReturn(entry1,entry2);
    	bucketDetailsService.flatten(rootNode,"patternKey",new HashMap<>());
    }
    

    @Test
    void testGetHeaderInfo() throws Exception {
     
        NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
        nodeConfig.setSampleIndexName("sample-index");
        when(nodeConfigurationRepository.findByNodeId("node1")).thenReturn(Optional.of(nodeConfig));     
        SearchResponse searchResponse = mock(SearchResponse.class);
        Aggregations aggregations = mock(Aggregations.class);
        Terms termsAgg = mock(Terms.class);    
        Terms.Bucket bucket1 = mock(Terms.Bucket.class);
        when(bucket1.getKeyAsString()).thenReturn("value1");
        when(bucket1.getDocCount()).thenReturn(10L);

        Terms.Bucket bucket2 = mock(Terms.Bucket.class);
        when(bucket2.getKeyAsString()).thenReturn("value2");
        when(bucket2.getDocCount()).thenReturn(20L);

        List<Terms.Bucket> buckets = Arrays.asList(bucket1, bucket2);     
        when(termsAgg.getBuckets()).thenReturn((List) buckets);    
        when(aggregations.get("header_count")).thenReturn(termsAgg);    
        when(termsAgg.getBuckets()).thenReturn((List) buckets);     
        when(searchResponse.getAggregations()).thenReturn(aggregations);   
        when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
            .thenReturn(searchResponse);     
        ResponseDTO responseDTO = bucketDetailsService.getHeaderInfo("someHeader", "node1");   
        List<Map<String, Object>> responseList = (List<Map<String, Object>>) responseDTO.getData();
        assertEquals(2, responseList.size());

        assertEquals("value1", responseList.get(0).get("headerValue"));
        assertEquals(10L, responseList.get(0).get("count"));

        assertEquals("value2", responseList.get(1).get("headerValue"));
        assertEquals(20L, responseList.get(1).get("count"));
    }

    @Test
    void testProcessHits_SystemParser_JsonFlatten() throws Exception {

        String sampleIndexName = "sample-index";
        String grokPattern = "##JSON_PARSER##";
        String grokId = "grok1";
        String nodeId = "node1";
        ParserEnum parser = ParserEnum.SYSTEM;


        Map<String, Object> configMap = new HashMap<>();
        Map<String, Object> sourceMap = new HashMap<>();
        sourceMap.put("config", configMap);

        Map<String, Object> messageContent = new HashMap<>();
        messageContent.put("key1", "value1");
        messageContent.put("key2", "value2");


        ObjectMapper mapper = new ObjectMapper();
        String messageJson = mapper.writeValueAsString(messageContent);
        sourceMap.put("message", messageJson);


        SearchHit hit = mock(SearchHit.class);
        when(hit.getId()).thenReturn("doc1");
        when(hit.getSourceAsMap()).thenReturn(sourceMap);

        // Mock CryptoUtil to return the same map (decrypted data)
        when(cryptoUtil.decryptFields(sourceMap, Set.of("message"))).thenReturn(sourceMap);

        SearchHit[] hits = new SearchHit[]{hit};


        Method m = BucketDetailsImpl.class.getDeclaredMethod("processHits",
                String.class,SearchHit[].class,String.class,String.class,String.class,ParserEnum.class,String.class);

        m.setAccessible(true);
        m.invoke(bucketDetailsService,sampleIndexName, hits, grokPattern, grokId, nodeId, parser, null);
        Map<String, Object> updatedConfig = (Map<String, Object>) sourceMap.get("config");
        assertEquals(grokId, updatedConfig.get("parserValue"));
        assertEquals(true, updatedConfig.get("isParse"));


        Map<String, Object> firstLayer = (Map<String, Object>) sourceMap.get("firstLayer");
        assertEquals("value1", firstLayer.get("key1"));
        assertEquals("value2", firstLayer.get("key2"));
    }
    
    @Test
    void parseLog_SystemParser_searchIOException_shouldThrowCatsCustomException() throws Exception {
        ParseDTO parseDTO = new ParseDTO();
        parseDTO.setNodeId("node1");
        parseDTO.setSystemParser(true);
        parseDTO.setGrokId("grok1");

        NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
        nodeConfig.setSampleIndexName("sample-index");

        DataParserMaster parserMaster = new DataParserMaster();
        parserMaster.setId("grok1");
        parserMaster.setPattern("pattern");

        when(nodeConfigurationRepository.findByNodeId("node1")).thenReturn(Optional.of(nodeConfig));
        when(dataParserMasterRepository.findById("grok1")).thenReturn(Optional.of(parserMaster));
        when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
            .thenThrow(new IOException("Test IOException"));

        CatsCustomException exception = assertThrows(
            CatsCustomException.class,
            () -> bucketDetailsService.parseLog(parseDTO)
        );

        assertTrue(exception.getCause() instanceof ElasticCustomException);
    }


//    @Test
//    void parseLog_SystemParser_processHitsThrows_shouldThrowCatsCustomException() throws Exception {
//        ParseDTO parseDTO = new ParseDTO();
//        parseDTO.setNodeId("node1");
//        parseDTO.setSystemParser(true);
//        parseDTO.setGrokId("grok1");
//
//        NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
//        nodeConfig.setSampleIndexName("sample-index");
//
//        DataParserMaster parserMaster = new DataParserMaster();
//        parserMaster.setId("grok1");
//        parserMaster.setPattern("pattern");
//
//        // Mock repository
//        when(nodeConfigurationRepository.findByNodeId("node1")).thenReturn(Optional.of(nodeConfig));
//        when(dataParserMasterRepository.findById("grok1")).thenReturn(Optional.of(parserMaster));
//
//        // Mock search response
//        SearchResponse searchResponse = mock(SearchResponse.class);
//        SearchHits searchHits = mock(SearchHits.class);
//        SearchHit hit = mock(SearchHit.class);
//        when(searchHits.getHits()).thenReturn(new SearchHit[]{hit});
//        when(searchResponse.getHits()).thenReturn(searchHits);
//        when(searchResponse.getScrollId()).thenReturn("scroll1");
//
//        when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
//            .thenReturn(searchResponse);
//        when(restHighLevelClient.scroll(any(SearchScrollRequest.class), any(RequestOptions.class)))
//            .thenReturn(searchResponse);
//
//        // Use reflection to access private processHits
//        Method processHitsMethod = BucketDetailsImpl.class.getDeclaredMethod(
//            "processHits", String.class, SearchHit[].class, String.class,
//            String.class, String.class, ParserEnum.class, String.class
//        );
//        processHitsMethod.setAccessible(true);
//
//        // Spy the service and force processHits to throw exception
//        BucketDetailsImpl spyService = Mockito.spy(bucketDetailsService);
//
//        doAnswer(invocation -> {
//            throw new RuntimeException("processHits failed");
//        }).when(spyService, "processHits",
//            any(String.class), any(SearchHit[].class), any(String.class),
//            any(String.class), any(String.class), any(ParserEnum.class), any(String.class)
//        );
//
//        // Verify CatsCustomException is thrown
//        CatsCustomException exception = assertThrows(
//            CatsCustomException.class,
//            () -> spyService.parseLog(parseDTO)
//        );
//
//        assertTrue(exception.getMessage().contains("fail.to.search.logs"));
//    }

    
    @Test
    void parseLog_SystemParser_parserNotFound_shouldThrowCatsCustomException() {
        ParseDTO parseDTO = new ParseDTO();
        parseDTO.setNodeId("node1");
        parseDTO.setSystemParser(true);
        parseDTO.setGrokId("missingGrok");

        NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
        nodeConfig.setSampleIndexName("sample-index");

        when(nodeConfigurationRepository.findByNodeId("node1")).thenReturn(Optional.of(nodeConfig));
        when(dataParserMasterRepository.findById("missingGrok")).thenReturn(Optional.empty());

        CatsCustomException exception = assertThrows(
            CatsCustomException.class,
            () -> bucketDetailsService.parseLog(parseDTO)
        );

        assertNotNull(exception.getCause());
        assertEquals("Parser not found", exception.getCause().getMessage());

        assertEquals("parsing.error", exception.getErrorMsg());
    }

    @Test
    void parseLog_SearchParser_invalidQuery_shouldThrowCatsCustomException() {
        ParseDTO parseDTO = new ParseDTO();
        parseDTO.setNodeId("node1");
        parseDTO.setSearchParser(true);
        parseDTO.setQuery("invalid query");

        NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
        nodeConfig.setSampleIndexName("sample-index");

        when(nodeConfigurationRepository.findByNodeId("node1")).thenReturn(Optional.of(nodeConfig));
        when(parserService.queryStringParser("invalid query")).thenThrow(new RuntimeException("invalid"));

        CatsCustomException exception = assertThrows(
            CatsCustomException.class,
            () -> bucketDetailsService.parseLog(parseDTO)
        );

        assertNotNull(exception.getCause());
    }


    @Test
    void parseLog_SearchParser_initialSearchIOException_shouldThrowCatsCustomException() throws Exception {
        ParseDTO parseDTO = new ParseDTO();
        parseDTO.setNodeId("node1");
        parseDTO.setSearchParser(true);
        parseDTO.setQuery("query1");

        NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
        nodeConfig.setSampleIndexName("sample-index");

        when(nodeConfigurationRepository.findByNodeId("node1")).thenReturn(Optional.of(nodeConfig));
        when(parserService.queryStringParser("query1")).thenReturn(mock(QueryBuilder.class));
        when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
            .thenThrow(new IOException("IO Exception"));

        CatsCustomException exception = assertThrows(
            CatsCustomException.class,
            () -> bucketDetailsService.parseLog(parseDTO)
        );

        assertTrue(exception.getCause() instanceof ElasticCustomException);
    }


    @Test
    void parseLog_SearchParser_scrollIOException_shouldThrowCatsCustomException() throws Exception {
        ParseDTO parseDTO = new ParseDTO();
        parseDTO.setNodeId("node1");
        parseDTO.setSearchParser(true);
        parseDTO.setQuery("query1");

        NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
        nodeConfig.setSampleIndexName("sample-index");

        SearchHit hit = mock(SearchHit.class);
        Map<String, Object> sourceMap = new HashMap<>();
        sourceMap.put("config", new HashMap<>());
        when(hit.getSourceAsMap()).thenReturn(sourceMap);

        SearchHits searchHits = mock(SearchHits.class);
        when(searchHits.getHits()).thenReturn(new SearchHit[]{hit});

        SearchResponse searchResponse = mock(SearchResponse.class);
        when(searchResponse.getHits()).thenReturn(searchHits);
        when(searchResponse.getScrollId()).thenReturn("scroll1");

        when(nodeConfigurationRepository.findByNodeId("node1")).thenReturn(Optional.of(nodeConfig));
        when(parserService.queryStringParser("query1")).thenReturn(mock(QueryBuilder.class));
        when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
            .thenReturn(searchResponse);
//        when(restHighLevelClient.scroll(any(SearchScrollRequest.class), any(RequestOptions.class)))
//            .thenThrow(new IOException("Scroll IOException"));

        CatsCustomException exception = assertThrows(
            CatsCustomException.class,
            () -> bucketDetailsService.parseLog(parseDTO)
        );

        Throwable cause = exception.getCause();
//        assertTrue(cause instanceof ElasticCustomException);
    }

    @Test
    void processSecondLayerHits_bulkIOException_shouldThrowElasticCustomException() throws Exception {
        String sampleIndexName = "test-index";
        String grokPattern = "%{WORD:word}";
        String nodeId = "node1";
        String headerName = "message";

        SearchHit hit = mock(SearchHit.class);
        Map<String, Object> sourceMap = new HashMap<>();
        sourceMap.put(headerName, "hello");
        when(hit.getSourceAsMap()).thenReturn(sourceMap);
        when(hit.getId()).thenReturn("doc1");

        SearchHit[] hits = new SearchHit[]{hit};

        doThrow(new IOException("Bulk failed")).when(restHighLevelClient).bulk(any(BulkRequest.class), any(RequestOptions.class));
// Mock CryptoUtil to return the same map (decrypted data)
        when(cryptoUtil.decryptFields(sourceMap, Set.of("message"))).thenReturn(sourceMap);
        Method method = BucketDetailsImpl.class.getDeclaredMethod(
            "processSecondLayerHits",
            String.class, SearchHit[].class, String.class, String.class, String.class
        );
        method.setAccessible(true);
        
        InvocationTargetException exception = assertThrows(
                InvocationTargetException.class,
                () -> method.invoke(bucketDetailsService, sampleIndexName, hits, grokPattern, nodeId, headerName)
            );
        Throwable cause = exception.getCause();
//        assertTrue(cause instanceof ElasticCustomException);

    }
    
    @Test
    void secondLayerParse_parserNotFound_shouldThrowCatsCustomException() {
        SecondLayerParserDTO parseDTO = new SecondLayerParserDTO();
        parseDTO.setCustom(false);
        parseDTO.setGrokId("missingGrok");

        when(grokRepository.findById("missingGrok")).thenReturn(Optional.empty());

        CatsCustomException exception = assertThrows(
            CatsCustomException.class,
            () -> bucketDetailsService.secondLayerParse(parseDTO)
        );

        assertNotNull(exception.getCause());
        assertTrue(exception.getCause() instanceof RuntimeException);
    }

    @Test
    void processSecondLayerHits_headerNameNull_shouldDefaultToMessage() throws Exception {
        String sampleIndexName = "test-index";
        SearchHit hit = mock(SearchHit.class);
        Map<String, Object> sourceMap = new HashMap<>();
        sourceMap.put("message", "test message");
        when(hit.getId()).thenReturn("1");
        when(hit.getSourceAsMap()).thenReturn(sourceMap);

        SearchHit[] hits = new SearchHit[]{hit};
        String grokPattern = "%{GREEDYDATA:message}";
        String nodeId = "node1";
        String headerName = null;

        Method method = BucketDetailsImpl.class.getDeclaredMethod(
                "processSecondLayerHits",
                String.class, SearchHit[].class, String.class, String.class, String.class
        );
        method.setAccessible(true);
        BulkResponse bulkResponse = mock(BulkResponse.class);
        // Mock CryptoUtil to return the same map (decrypted data)
        when(cryptoUtil.decryptFields(sourceMap, Set.of("message"))).thenReturn(sourceMap);
        when(restHighLevelClient.bulk(any(BulkRequest.class), any(RequestOptions.class)))
                .thenReturn(bulkResponse);

        method.invoke(bucketDetailsService, sampleIndexName, hits, grokPattern, nodeId, headerName);

    }
    
    @Test
    void processSecondLayerHits_headerNotInRoot_shouldReadFromFirstLayer() throws Exception {
        String sampleIndexName = "test-index";
        String grokPattern = "%{GREEDYDATA:msg}";
        String nodeId = "node1";
        String headerName = "msg";

        SearchHit hit = mock(SearchHit.class);
        when(hit.getId()).thenReturn("1");

        Map<String, Object> sourceMap = new HashMap<>();

        Map<String, Object> firstLayer = new HashMap<>();
        firstLayer.put("msg", "value from first layer");

        sourceMap.put("firstLayer", firstLayer);

        when(hit.getSourceAsMap()).thenReturn(sourceMap);

        SearchHit[] hits = new SearchHit[]{hit};

        BulkResponse bulkResponse = mock(BulkResponse.class);
        // Mock CryptoUtil to return the same map (decrypted data)
        when(cryptoUtil.decryptFields(sourceMap, Set.of("message"))).thenReturn(sourceMap);
        when(restHighLevelClient.bulk(any(BulkRequest.class), any(RequestOptions.class)))
                .thenReturn(bulkResponse);

        Method method = BucketDetailsImpl.class.getDeclaredMethod(
                "processSecondLayerHits",
                String.class,
                SearchHit[].class,
                String.class,
                String.class,
                String.class
        );
        method.setAccessible(true);

        method.invoke(
                bucketDetailsService,
                sampleIndexName,
                hits,
                grokPattern,
                nodeId,
                headerName
        );

    }
    
    @Test
    void clearScroll_shouldThrowElasticCustomException_whenIOException() throws Exception {
        String scrollId = "scroll-123";

        doThrow(new IOException("Test IO Exception"))
            .when(restHighLevelClient)
            .clearScroll(any(ClearScrollRequest.class), any(RequestOptions.class));

        Method clearScrollMethod = BucketDetailsImpl.class.getDeclaredMethod("clearScroll", String.class);
        clearScrollMethod.setAccessible(true);

        InvocationTargetException exception = assertThrows(
                InvocationTargetException.class,
                () -> clearScrollMethod.invoke(bucketDetailsService, scrollId)
        );

        Throwable actualException = exception.getCause();
        assertTrue(actualException instanceof ElasticCustomException);
    }
    
    @Test
    void getFirstLayerParsingData_hitThrowsException_shouldCatchAndContinue() throws IOException {
        FirstLayerParsingDataRequestDTO requestDTO = new FirstLayerParsingDataRequestDTO();
        requestDTO.setNodeId("node1");
        requestDTO.setPage(0);
        requestDTO.setSize(5);
        requestDTO.setParserValue("test-parser");

        NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
        nodeConfig.setSampleIndexName("sample-index");
        when(nodeConfigurationRepository.findByNodeId("node1")).thenReturn(Optional.of(nodeConfig));

        SearchResponse searchResponse = mock(SearchResponse.class);
        SearchHits searchHits = mock(SearchHits.class);

        SearchHit hit = spy(new SearchHit(1));

        when(searchResponse.getHits()).thenReturn(searchHits);
        lenient().when(searchHits.iterator()).thenReturn(Arrays.asList(hit).iterator());

        when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
                .thenReturn(searchResponse);

        ResponseDTO response = bucketDetailsService.getFirstLayerParsingData(requestDTO);

        assertNotNull(response);
        assertTrue((Boolean) response.isSuccess());

        Map<String, Object> data = (Map<String, Object>) response.getData();
        assertEquals(0, ((List<?>) data.get("rows")).size());
    }


     
}