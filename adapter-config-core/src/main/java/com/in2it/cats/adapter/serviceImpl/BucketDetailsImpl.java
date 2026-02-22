package com.in2it.cats.adapter.serviceImpl;

import static com.in2it.cats.adapter.enums.ParserEnum.SEARCH_BASED;
import static com.in2it.cats.adapter.enums.ParserEnum.SYSTEM;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

import com.in2it.cats.adapter.util.CryptoUtil;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.lucene.search.TotalHits;
import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.search.ClearScrollRequest;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.action.search.SearchScrollRequest;
import org.elasticsearch.action.support.WriteRequest;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.core.TimeValue;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.Scroll;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.elasticsearch.xcontent.XContentType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.in2it.cats.adapter.constant.Constants;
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
import com.in2it.cats.adapter.service.BucketDetailsService;
import com.in2it.cats.adapter.service.IndexCreationService;
import com.in2it.cats.workstation.elastic.module.service.ParserService;

import io.krakens.grok.api.Grok;
import io.krakens.grok.api.GrokCompiler;
import io.krakens.grok.api.Match;

@Service
@RequiredArgsConstructor
public class BucketDetailsImpl implements BucketDetailsService {

    public static final Logger logger = LogManager.getLogger(BucketDetailsImpl.class);

    private final NodeConfigurationRepository nodeConfigurationRepository;

    private final GrokRepository grokRepository;

    private final RestHighLevelClient restHighLevelClient;

    private final DataParserMasterRepository dataParserMasterRepository;

    private final ParserService parserService;

    private final CryptoUtil cryptoUtil;

    @Override
    public ResponseDTO parseLog(ParseDTO parseDTO) {
        logger.info("Applying parsing logic");
        long count=0;
        Optional<NodeConfigurationDataEntity> nodeConfig=nodeConfigurationRepository.findByNodeId(parseDTO.getNodeId());
        String sampleIndexName=null;
        if(nodeConfig.isPresent()){
            sampleIndexName=nodeConfig.get().getSampleIndexName();
        }
        if (parseDTO.isSystemParser()) {
            Optional<DataParserMaster> dataParserMaster=dataParserMasterRepository.findById(parseDTO.getGrokId());
            if (dataParserMaster.isPresent()) {
                DataParserMaster grokEntity = dataParserMaster.get();
                logger.info("Parser: {} ", grokEntity.getPattern());
                try {
                    Scroll scroll = new Scroll(TimeValue.timeValueMinutes(1));

                    SearchRequest searchRequest = new SearchRequest(sampleIndexName);
                    SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
                    sourceBuilder.query(
                            QueryBuilders.termQuery("config.isParse", false)  // Searching for isParse: true
                    );

                    sourceBuilder.size(1000);
                    searchRequest.scroll(scroll);
                    searchRequest.source(sourceBuilder);

                    SearchResponse searchResponse = null;
                    try {
                        searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
                    } catch (IOException e) {
                        throw new ElasticCustomException(e,HttpStatus.BAD_REQUEST.toString(), "connection.error");
                    }
                    String scrollId = searchResponse.getScrollId();
                    if(searchResponse.getHits()!=null){
                        TotalHits hit=searchResponse.getHits().getTotalHits();
                        if(hit!=null)
                            count=hit.value;
                    }
                    while (searchResponse.getHits().getHits().length > 0) {
                        SearchHit[] hits = searchResponse.getHits().getHits();
                        processHits(sampleIndexName,hits, grokEntity.getPattern(), grokEntity.getId(), parseDTO.getNodeId(), SYSTEM, null);
                        SearchScrollRequest scrollRequest = new SearchScrollRequest(scrollId);
                        scrollRequest.scroll(scroll);
                        try {
                            searchResponse = restHighLevelClient.scroll(scrollRequest, RequestOptions.DEFAULT);
                        } catch (IOException e) {
                            throw new ElasticCustomException(e,HttpStatus.BAD_REQUEST.toString(), "connection.error");
                        }
                        scrollId = searchResponse.getScrollId();
                    }
                    clearScroll(scrollId);
                } catch (Exception e) {
                    throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "fail.to.search.logs");
                }
            } else {
                throw new CatsCustomException(new RuntimeException("Parser not found"), HttpStatus.NOT_FOUND.toString(), "parsing.error");
            }
        } else if (parseDTO.isSearchParser()) {
            try {
                Scroll scroll = new Scroll(TimeValue.timeValueMinutes(1));
                SearchRequest searchRequest = new SearchRequest(sampleIndexName);
                SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

                BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
                QueryBuilder searchQuery = null;
                try{
                    if (parseDTO.getQuery().isBlank()) throw new CatsCustomException(new IllegalArgumentException("search query is null or empty"), HttpStatus.NOT_FOUND.toString(), "parsing.error");
                    searchQuery = parserService.queryStringParser(parseDTO.getQuery());
                } catch (Exception e) {
                    throw new CatsCustomException(new IllegalArgumentException("search query is invalid"), HttpStatus.NOT_FOUND.toString(), "parsing.error");
                }


                boolQuery.should(searchQuery);
                boolQuery.minimumShouldMatch(1);
                boolQuery.filter(QueryBuilders.termQuery("config.isParse", false));
                boolQuery.filter(QueryBuilders.existsQuery("config.isParse"));
                sourceBuilder.query(boolQuery);

                sourceBuilder.size(1000);
                searchRequest.scroll(scroll);
                searchRequest.source(sourceBuilder);
                SearchResponse searchResponse = null;
                try {
                    searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
                } catch (IOException e) {
                    throw new ElasticCustomException(e,HttpStatus.BAD_REQUEST.toString(), "connection.error");
                }
                String scrollId = searchResponse.getScrollId();
                if(searchResponse.getHits()!=null){
                    TotalHits hit=searchResponse.getHits().getTotalHits();
                    if(hit!=null)
                        count=hit.value;
                }
                while (searchResponse.getHits().getHits().length > 0) {
                    SearchHit[] hits = searchResponse.getHits().getHits();
                    processHits(sampleIndexName,hits, null, null, parseDTO.getNodeId(), SEARCH_BASED, parseDTO.getQuery());
                    SearchScrollRequest scrollRequest = new SearchScrollRequest(scrollId);
                    scrollRequest.scroll(scroll);
                    try {
                        searchResponse = restHighLevelClient.scroll(scrollRequest, RequestOptions.DEFAULT);
                    } catch (IOException e) {
                        throw new ElasticCustomException(e,HttpStatus.BAD_REQUEST.toString(), "connection.error");
                    }
                    scrollId = searchResponse.getScrollId();
                }
                clearScroll(scrollId);
            } catch (Exception e) {
                throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "fail.to.search.logs");
            }
        }
        Map<String,Object> response=new HashMap<>();
        response.put("message","Parsing Applied Successfully!");
        response.put("count",count);
        return new ResponseDTO(true,response, null);
    }


    public   Map<String, Object> flatten(JsonNode node, String parentKey, Map<String, Object> flatMap) throws Exception{
        if (node.isObject()) {
            Iterator<Map.Entry<String, JsonNode>> fields = node.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> entry = fields.next();
                String key = parentKey.isEmpty() ? entry.getKey() : parentKey + "_" + entry.getKey();
                if(key.equalsIgnoreCase("config")){
                    continue;
                }
                flatten(entry.getValue(), key, flatMap);

            }
        }
        else if (node.isArray()) {
            flatMap.put(parentKey, node);
        }
        else {
            flatMap.put(parentKey, node.asText());
        }
        return flatMap;
    }


    private void processHits(String sampleIndexName,SearchHit[] hits, String grokPattern, String grokId, String nodeId, ParserEnum parser, String builder) {
        BulkRequest bulkRequest = new BulkRequest();
        for (SearchHit hit : hits) {
            String docId= hit.getId();
//            Map<String, Object> data = hit.getSourceAsMap();

            Set<String> decryptKeys = Set.of("message");
            Map<String, Object> data = cryptoUtil.decryptFields(hit.getSourceAsMap(), decryptKeys);

            switch (parser) {
                case SYSTEM -> {
                    Map<String, Object> capture=new HashMap<>();
                    if(grokPattern.equals("##JSON_PARSER##")){
                        try
                        {
                            ObjectMapper mapper = new ObjectMapper();
                            String message  = data.get("message").toString();
                            JsonNode rootNode = mapper.readTree(message);
                            Map<String,Object> flattenJson = flatten(rootNode, "", new HashMap<>());
                            capture.putAll(flattenJson);
                        }
                        catch(Exception e)
                        {
                            throw new CatsCustomException(e, HttpStatus.BAD_REQUEST.toString(), "insert.parse.data");
                        }


                    }else{
                        GrokCompiler grokCompiler = GrokCompiler.newInstance();
                        grokCompiler.registerDefaultPatterns();
                        Grok grok = grokCompiler.compile(grokPattern);
                        Match match = grok.match(data.get("message").toString());
                        capture = match.capture();
                    }
                    if (!capture.isEmpty()) {
                        Map<String, Object> configMap = (Map<String, Object>) data.get("config");
                        configMap.put("parserValue", grokId);
                        configMap.put("isParse", true);
                        data.put("config", configMap);
                        data.put("firstLayer", capture);


                        IndexRequest indexRequest = new IndexRequest(sampleIndexName).id(docId).source(data, XContentType.JSON);
                        bulkRequest.add(indexRequest);
                    }
                }
                case SEARCH_BASED -> {
                    Map<String, Object> configMap = (Map<String, Object>) data.get("config");
                    configMap.put("parserValue", builder);
                    configMap.put("isParse", true);
                    data.put("config", configMap);
                    IndexRequest indexRequest = new IndexRequest(sampleIndexName).id(docId).source(data, XContentType.JSON);
                    bulkRequest.add(indexRequest);
                }
            }
        }


        bulkRequest.setRefreshPolicy(WriteRequest.RefreshPolicy.WAIT_UNTIL);
        if (bulkRequest.requests() != null && !bulkRequest.requests().isEmpty()) {
            try {
                restHighLevelClient.bulk(bulkRequest, RequestOptions.DEFAULT);
            } catch (IOException e) {
                throw new ElasticCustomException(e,HttpStatus.BAD_REQUEST.toString(), "connection.error");
            }
        }
    }


    @Override
    public ResponseDTO getHeaderInfo(String headerName, String nodeId) {
        List<Map<String, Object>> responseList = new ArrayList<>();
        Optional<NodeConfigurationDataEntity> nodeConfig=nodeConfigurationRepository.findByNodeId(nodeId);
        String sampleIndexName=null;
        if(nodeConfig.isPresent()){
            sampleIndexName=nodeConfig.get().getSampleIndexName();
        }
        try {
            SearchRequest searchRequest = new SearchRequest(sampleIndexName);
            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
            sourceBuilder.query(QueryBuilders.matchAllQuery());
            sourceBuilder.aggregation(AggregationBuilders.terms("header_count").field(headerName).size(1500));
            sourceBuilder.aggregation(AggregationBuilders.terms("header_count1").field("firstLayer."+headerName).size(1500));
            searchRequest.source(sourceBuilder);
            SearchResponse searchResponse = null;
            try {
                searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            } catch (IOException e) {
                throw new ElasticCustomException(e,HttpStatus.BAD_REQUEST.toString(), "connection.error");
            }
            Terms termsAgg = searchResponse.getAggregations().get("header_count");
            if(termsAgg.getBuckets().isEmpty()){
                termsAgg = searchResponse.getAggregations().get("header_count1");
            }


            for (Terms.Bucket bucket : termsAgg.getBuckets()) {
                Map<String, Object> headerInfo = new HashMap<>();
                headerInfo.put("headerValue", bucket.getKeyAsString());
                headerInfo.put("count", bucket.getDocCount());
                responseList.add(headerInfo);
            }
        } catch (Exception e) {
            throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "fail.to.search.header");
        }
        return new ResponseDTO(true, responseList, null);
    }

    @Override
    public ResponseDTO createBucket(BucketCreationDTO bucketCreationDTO) {
        Optional<NodeConfigurationDataEntity> nodeConfig=nodeConfigurationRepository.findByNodeId(bucketCreationDTO.getNodeId());
        String sampleIndexName=null;
        if(nodeConfig.isPresent()){
            sampleIndexName=nodeConfig.get().getSampleIndexName();
        }
        switch (bucketCreationDTO.getParserEnum()){
            case SYSTEM -> {
                try {
                    BucketCreationDTO.SystemParser systemParser=bucketCreationDTO.getSystemParserInfo();
                    Scroll scroll = new Scroll(TimeValue.timeValueMinutes(1));
                    SearchRequest searchRequest = new SearchRequest(sampleIndexName);
                    SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

                    BoolQueryBuilder boolQuery = QueryBuilders.boolQuery()
                            .must(QueryBuilders.termQuery("config.isParse", true))
                            .must(QueryBuilders.termQuery("config.parserValue", systemParser.getParserValue()))
                            .should(QueryBuilders.termsQuery("firstLayer."+systemParser.getHeaderName(),systemParser.getBucketNames())) // Use terms query for a list of values
                            .should(QueryBuilders.termsQuery(systemParser.getHeaderName(),systemParser.getBucketNames())) // Use terms query for a list of values

                            .minimumShouldMatch(1);

                    sourceBuilder.query(boolQuery);
                    sourceBuilder.size(1000);
                    searchRequest.source(sourceBuilder);
                    searchRequest.scroll(scroll);

                    SearchResponse searchResponse = null;
                    try {
                        searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
                    } catch (IOException e) {
                        throw new ElasticCustomException(e,HttpStatus.BAD_REQUEST.toString(), "connection.error");
                    }
                    String scrollId = searchResponse.getScrollId();

                    while (searchResponse.getHits().getHits().length > 0) {
                        SearchHit[] hits = searchResponse.getHits().getHits();
                        processBucketHits(sampleIndexName,hits,systemParser.getHeaderName(), bucketCreationDTO.getNodeId(), SYSTEM,null);
                        SearchScrollRequest scrollRequest = new SearchScrollRequest(scrollId);
                        scrollRequest.scroll(scroll);
                        try {
                            searchResponse = restHighLevelClient.scroll(scrollRequest, RequestOptions.DEFAULT);
                        } catch (IOException e) {
                            throw new ElasticCustomException(e,HttpStatus.BAD_REQUEST.toString(), "connection.error");
                        }
                        scrollId = searchResponse.getScrollId();
                    }
                    clearScroll(scrollId);
                } catch (Exception e) {
                    throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "fail.to.search.logs");
                }
            }
            case SEARCH_BASED -> {
                try {
                    List<BucketCreationDTO.SearchParser> searchParser=bucketCreationDTO.getSearchParser();
                    Scroll scroll = new Scroll(TimeValue.timeValueMinutes(1));
                    SearchRequest searchRequest = new SearchRequest(sampleIndexName);
                    SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

                    List<String> parserValues=searchParser.stream().map(e->e.getParserValue()).toList();
                    Map<String,String> bucketNames=searchParser.stream().collect(Collectors.toMap(BucketCreationDTO.SearchParser::getParserValue,BucketCreationDTO.SearchParser::getBucketName));

                    BoolQueryBuilder boolQuery = QueryBuilders.boolQuery()
                            .must(QueryBuilders.termQuery("config.isParse", true))
                            .should(QueryBuilders.termsQuery("config.parserValue",parserValues)) // Use terms query for a list of values
                            .minimumShouldMatch(1);




                    sourceBuilder.query(boolQuery);
                    sourceBuilder.size(1000);
                    searchRequest.source(sourceBuilder);
                    searchRequest.scroll(scroll);

                    SearchResponse searchResponse = null;
                    try {
                        searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
                    } catch (IOException e) {
                        throw new ElasticCustomException(e,HttpStatus.BAD_REQUEST.toString(), "connection.error");
                    }
                    String scrollId = searchResponse.getScrollId();

                    while (searchResponse.getHits().getHits().length > 0) {
                        SearchHit[] hits = searchResponse.getHits().getHits();
                        processBucketHits(sampleIndexName,hits,null, bucketCreationDTO.getNodeId(), SEARCH_BASED,bucketNames);//processing query data and inserting

                        SearchScrollRequest scrollRequest = new SearchScrollRequest(scrollId);
                        scrollRequest.scroll(scroll);
                        try {
                            searchResponse = restHighLevelClient.scroll(scrollRequest, RequestOptions.DEFAULT);
                        } catch (IOException e) {
                            throw new ElasticCustomException(e,HttpStatus.BAD_REQUEST.toString(), "connection.error");
                        }
                        scrollId = searchResponse.getScrollId();
                    }
                    clearScroll(scrollId);
                } catch (Exception e) {
                    throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "fail.to.search.logs");
                }
            }
        }
        return new ResponseDTO(true,"Bucket created successfully.",null);
    }

    private void processBucketHits(String sampleIndexName,SearchHit[] hits,String headerName, String nodeId, ParserEnum parser,Map<String,String> bucketNames) {
        BulkRequest bulkRequest = new BulkRequest();
        for (SearchHit hit : hits) {
            String docId=hit.getId();
            Map<String, Object> data = hit.getSourceAsMap();
            switch (parser) {
                case SYSTEM -> {
                    Map<String, Object> configMap = (Map<String, Object>) data.get("config");
                    Map<String,Object> firstLayerInfo = (Map<String, Object>) data.get("firstLayer");
                    if(firstLayerInfo.containsKey(headerName)){
                        configMap.put("bucketName",firstLayerInfo.get(headerName));
                    }else{
                        configMap.put("bucketName",data.get(headerName));
                    }

                    data.put("config", configMap);
                    IndexRequest indexRequest = new IndexRequest(sampleIndexName).id(docId).source(data, XContentType.JSON);
                    bulkRequest.add(indexRequest);
                }
                case SEARCH_BASED -> {
                    Map<String, Object> configMap = (Map<String, Object>) data.get("config");
                    String parserValue= (String) configMap.get("parserValue");
                    configMap.put("bucketName",bucketNames.get(parserValue));
                    data.put("config", configMap);
                    IndexRequest indexRequest = new IndexRequest(sampleIndexName).id(docId).source(data, XContentType.JSON);
                    bulkRequest.add(indexRequest);
                }
            }
        }

        try {
            bulkRequest.setRefreshPolicy(WriteRequest.RefreshPolicy.WAIT_UNTIL);
            if (bulkRequest.requests() != null && !bulkRequest.requests().isEmpty()) {
                restHighLevelClient.bulk(bulkRequest, RequestOptions.DEFAULT);
            }
        } catch (IOException e) {
            throw new ElasticCustomException(e,HttpStatus.BAD_REQUEST.toString(), "connection.error");
        }
    }

    private void clearScroll(String scrollId) throws IOException {
        ClearScrollRequest clearScrollRequest = new ClearScrollRequest();
        clearScrollRequest.addScrollId(scrollId);
        try {
            restHighLevelClient.clearScroll(clearScrollRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ElasticCustomException(e,HttpStatus.BAD_REQUEST.toString(), "connection.error");
        }
    }

    @Override
    public ResponseDTO secondLayerParse(SecondLayerParserDTO parseDTO) {
        try{
            String grokPattern=null;
            if(parseDTO.isCustom()){
                grokPattern=parseDTO.getCustomLogic();
            }else{
                Optional<GrokEntity> grok = grokRepository.findById(parseDTO.getGrokId());
                if(grok.isPresent()){
                    grokPattern=grok.get().getPattern();
                }else{
                    throw new CatsCustomException(new RuntimeException("Parser not found"), HttpStatus.NOT_FOUND.toString(), "parsing.error");
                }
            }
            Optional<NodeConfigurationDataEntity> nodeConfig=nodeConfigurationRepository.findByNodeId(parseDTO.getNodeId());
            String sampleIndexName=null;
            if(nodeConfig.isPresent()){
                sampleIndexName=nodeConfig.get().getSampleIndexName();
            }
            Scroll scroll = new Scroll(TimeValue.timeValueMinutes(1));
            SearchRequest searchRequest = new SearchRequest(sampleIndexName);
            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

            BoolQueryBuilder boolQuery = QueryBuilders.boolQuery()
                    .must(QueryBuilders.termQuery("config.parserValue", parseDTO.getParserValue()))
                    .must(QueryBuilders.termQuery("config.bucketName",parseDTO.getBucketName()));

            sourceBuilder.query(boolQuery);

            sourceBuilder.size(1000);
            searchRequest.scroll(scroll);
            searchRequest.source(sourceBuilder);

            SearchResponse searchResponse = null;
            try {
                searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            } catch (IOException e) {
                throw new ElasticCustomException(e,HttpStatus.BAD_REQUEST.toString(), "connection.error");
            }
            String scrollId = searchResponse.getScrollId();
            logger.info("Second Layer Parser: {} ", grokPattern);
            while (searchResponse.getHits().getHits().length > 0) {
                SearchHit[] hits = searchResponse.getHits().getHits();
                processSecondLayerHits(sampleIndexName,hits, grokPattern, parseDTO.getNodeId(), parseDTO.getHeaderName().toLowerCase());
                SearchScrollRequest scrollRequest = new SearchScrollRequest(scrollId);
                scrollRequest.scroll(scroll);
                try {
                    searchResponse = restHighLevelClient.scroll(scrollRequest, RequestOptions.DEFAULT);
                } catch (IOException e) {
                    throw new ElasticCustomException(e,HttpStatus.BAD_REQUEST.toString(), "connection.error");
                }
                scrollId = searchResponse.getScrollId();
            }
            clearScroll(scrollId);
        } catch (Exception e) {
            throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "fail.to.search.logs");
        }
        return new ResponseDTO(true,"Second layer parsing applied successfully!",null);
    }

    private void processSecondLayerHits(String sampleIndexName,SearchHit[] hits,String grokPattern,String nodeId, String headerName) {
        if(headerName==null||headerName.isEmpty()){
            headerName="message";
        }
        BulkRequest bulkRequest = new BulkRequest();
        for (SearchHit hit : hits) {
            String docId= hit.getId();
//            Map<String, Object> data = hit.getSourceAsMap();

            Set<String> decryptKeys = Set.of("message");
            Map<String, Object> data = cryptoUtil.decryptFields(hit.getSourceAsMap(), decryptKeys);
            Object grokData=data.get(headerName);
            if(!data.containsKey(headerName)){
                Map<String,Object> firstLayerData= (Map<String, Object>) data.get("firstLayer");
                grokData=firstLayerData.get(headerName);

            }
            GrokCompiler grokCompiler = GrokCompiler.newInstance();
            grokCompiler.registerDefaultPatterns();
            Grok grok = grokCompiler.compile(grokPattern);
            Match match = grok.match(grokData.toString());
            Map<String, Object> capture = match.capture();
            if (!capture.isEmpty()) {
                data.put("secondLayer", capture);
                IndexRequest indexRequest = new IndexRequest(sampleIndexName).id(docId).source(data, XContentType.JSON);
                bulkRequest.add(indexRequest);
            }
        }
        try {
            bulkRequest.setRefreshPolicy(WriteRequest.RefreshPolicy.WAIT_UNTIL);
            if (bulkRequest.requests() != null && !bulkRequest.requests().isEmpty()) {
                restHighLevelClient.bulk(bulkRequest, RequestOptions.DEFAULT);
            }
        } catch (IOException e) {
            throw new ElasticCustomException(e,HttpStatus.BAD_REQUEST.toString(), "connection.error");
        }
    }

    /**
     * This service made to get for first layer parsing.
     * @param firstLayerParsingDataRequestDTO
     * @return ResponseDTO
     */
    @Override
    public ResponseDTO getFirstLayerParsingData(FirstLayerParsingDataRequestDTO firstLayerParsingDataRequestDTO) {

        if (firstLayerParsingDataRequestDTO.getSize() <= 0) {
            firstLayerParsingDataRequestDTO.setSize(10);
        }

        Optional<NodeConfigurationDataEntity> nodeConfig=nodeConfigurationRepository.findByNodeId(firstLayerParsingDataRequestDTO.getNodeId());
        String sampleIndexName=null;
        if(nodeConfig.isPresent()){
            sampleIndexName=nodeConfig.get().getSampleIndexName();
        }
        List<JsonNode> jsonNodeList = new ArrayList<>();
        ObjectMapper mapper = new ObjectMapper();

        SearchRequest searchRequest = new SearchRequest();
        searchRequest.indices(sampleIndexName);

        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        int offset = firstLayerParsingDataRequestDTO.getPage() * firstLayerParsingDataRequestDTO.getSize();
        sourceBuilder.from(offset);
        sourceBuilder.size(firstLayerParsingDataRequestDTO.getSize());

        sourceBuilder.sort("timestamp", SortOrder.DESC);

        sourceBuilder.query(
                QueryBuilders.boolQuery()
                        .must(QueryBuilders.matchQuery(Constants.ISPARSE, true))
                        .must(QueryBuilders.matchQuery(Constants.PARSER_VALUE_WITHOUT_KEYWORD, firstLayerParsingDataRequestDTO.getParserValue()))
        );
        searchRequest.source(sourceBuilder);

        SearchResponse searchResponse = null;
        try {
            searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (Exception e) {
            HashMap<String, Object> result = new HashMap<String, Object>();
            result.put("total_count", 0);
            result.put("rows", new ArrayList<>());
            return new ResponseDTO(true, result, null);
        }

        SearchHits hits = searchResponse.getHits();
        hits.forEach(hit -> {
            try {
                JsonNode document = mapper.readTree(hit.getSourceAsString());
                if (document.has(Constants.CONFIG)) {
                    ((ObjectNode) document).remove(Constants.CONFIG);
                }
                if (document.has(Constants.SECOND_LAYER)) {
                    ((ObjectNode) document).remove(Constants.SECOND_LAYER);
                }
                if (document.has(Constants.FIRST_LAYER)) {
                    JsonNode firstLayerJsonNode = ((ObjectNode) document).get(Constants.FIRST_LAYER);
                    ((ObjectNode) document).remove(Constants.FIRST_LAYER);
                    if(!firstLayerJsonNode.isEmpty())
                    {
                        ((ObjectNode) document).putAll(((ObjectNode) firstLayerJsonNode));
                    }

                }
                jsonNodeList.add(document);

            } catch (IOException e) {
                e.printStackTrace();
            }
        });

        long totalHits=0;
        if(searchResponse.getHits()!=null){
            TotalHits hit=searchResponse.getHits().getTotalHits();
            if(hit!=null)
                totalHits=hit.value;
        }

        HashMap<String, Object> result = new HashMap<>();
        result.put("total_count", totalHits);
        result.put("rows", jsonNodeList);

        return new ResponseDTO(true, result, null);

    }

}