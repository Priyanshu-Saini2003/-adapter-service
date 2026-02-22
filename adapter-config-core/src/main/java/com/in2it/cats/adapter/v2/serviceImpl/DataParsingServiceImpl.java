package com.in2it.cats.adapter.v2.serviceImpl;

import static com.in2it.cats.adapter.enums.ParserEnum.SYSTEM;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import com.in2it.cats.adapter.util.CryptoUtil;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.lucene.search.TotalHits;
import org.elasticsearch.action.admin.indices.alias.get.GetAliasesRequest;
import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.search.ClearScrollRequest;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.action.search.SearchScrollRequest;
import org.elasticsearch.action.support.WriteRequest;
import org.elasticsearch.client.GetAliasesResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.indices.GetMappingsRequest;
import org.elasticsearch.client.indices.GetMappingsResponse;
import org.elasticsearch.cluster.metadata.AliasMetadata;
import org.elasticsearch.cluster.metadata.MappingMetadata;
import org.elasticsearch.core.TimeValue;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.index.query.RangeQueryBuilder;
import org.elasticsearch.script.Script;
import org.elasticsearch.search.Scroll;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.bucket.filter.ParsedFilter;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.aggregations.metrics.ScriptedMetric;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.elasticsearch.xcontent.XContentType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.in2it.cats.adapter.config.UUIDUtils;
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
import com.in2it.cats.adapter.enums.SampleIndexSuffixEnum;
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
import com.in2it.cats.adapter.v2.dto.ParsingDTO;
import com.in2it.cats.adapter.v2.dto.RemoveLogicDTO;
import com.in2it.cats.adapter.v2.dto.SecondLayerParseDTO;
import com.in2it.cats.adapter.v2.entity.ParsingEntity;
import com.in2it.cats.adapter.v2.service.DataParsingService;

import io.krakens.grok.api.Grok;
import io.krakens.grok.api.GrokCompiler;
import io.krakens.grok.api.Match;


@Service
@RequiredArgsConstructor
public class DataParsingServiceImpl implements DataParsingService {
    public static final Logger logger = LogManager.getLogger(DataParsingServiceImpl.class);

    private final DataParsingLogicRepository dataParsingLogicRepository;

    private final GrokRepository grokRepository;

    private final NodeConfigurationRepository nodeConfigurationRepository;

    private final ParsingRepository parsingRepository;


    private final RestHighLevelClient restHighLevelClient;

    private final DataParserMasterRepository dataParserMasterRepository;

    private final CryptoUtil cryptoUtil;



    private ParsingEntity.LogicInfo getLogicInfo(LogicDTO logicDTO) {
        ParsingEntity.LogicInfo logicInfo = new ParsingEntity.LogicInfo();
        logicInfo.setParsingLogic(logicDTO.getParsingLogic());
        logicInfo.setLogicName(logicDTO.getLogicName());

        GrokEntity newGrok = new GrokEntity();
        newGrok.setName(logicDTO.getLogicName());
        newGrok.setPattern(logicDTO.getParsingLogic());
        grokRepository.save(newGrok);

        ParsingEntity.LogicInfo.LogicType logicType = new ParsingEntity.LogicInfo.LogicType();
        logicType.setId(logicDTO.getLogicType().getId());
        logicType.setName(logicDTO.getLogicType().getName());

        ParsingEntity.LogicInfo.Header header = new ParsingEntity.LogicInfo.Header();
        header.setId(logicDTO.getHeader().getId());
        header.setHeaderName(logicDTO.getHeader().getHeaderName());

        List<ParsingEntity.LogicInfo.LogicBucket> logicBucketList = new ArrayList<>();
        for (LogicDTO.LogicBucketDTO bucketDTO : logicDTO.getBuckets()) {
            ParsingEntity.LogicInfo.LogicBucket logicBucket = new ParsingEntity.LogicInfo.LogicBucket();
            logicBucket.setBucketName(bucketDTO.getBucketName());
            logicBucket.setModuleName(bucketDTO.getModuleName());
            logicBucketList.add(logicBucket);
        }
        logicInfo.setLogicType(logicType);
        logicInfo.setHeader(header);
        logicInfo.setBuckets(logicBucketList);
        return logicInfo;
    }

    /**
     * These method is mainly use to save the new query and if exist update that query
     *
     * @param dto
     * @return
     */
    @Override
    public ResponseDTO saveOrUpdateParsingQuery(SaveQueryDTO dto) {
        SaveQueryEntity entity;

        // Update case: ID is present
        if (dto.getId() != null && !dto.getId().isEmpty()) {
            Optional<SaveQueryEntity> optional = dataParsingLogicRepository.findById(dto.getId());
            if (optional.isEmpty()) {
                throw new CatsCustomException(new IllegalArgumentException("Parsing Query corresponding to Id doesn't exist"), HttpStatus.NOT_FOUND.toString(), "parsing.logic.notfound");
            }
            entity = optional.get();
            entity.setQueryName(dto.getQueryName());
            entity.setAppliedQuery(dto.getAppliedQuery());
            dataParsingLogicRepository.save(entity);
            return new ResponseDTO(true, "Parsing Query updated successfully", null);
        }

        // Save case: Check uniqueness
        if (!isQueryNameUnique(dto.getQueryName())) {
            throw new CatsCustomException(new IllegalArgumentException(Constants.QUERY_NAME_ALREADY_EXIST), HttpStatus.BAD_REQUEST.toString(), "query.name.already.exists");
        }

        entity = new SaveQueryEntity();
        entity.setQueryName(dto.getQueryName());
        entity.setAppliedQuery(dto.getAppliedQuery());
        dataParsingLogicRepository.save(entity);

        return new ResponseDTO(true, "Parsing Query saved successfully", null);
    }

    /**
     * these method is use to validate the query name for unique
     *
     * @param queryName
     * @return
     */
    @Override
    public boolean isQueryNameUnique(String queryName) {
        return dataParsingLogicRepository.findByQueryName(queryName).isEmpty();
    }

    /**
     * These method is mainly use to get all parsing logic
     *
     * @return
     */
    @Override
    public ResponseDTO getAllParsingQuery() {
        List<SaveQueryEntity> parsingLogicEntityList = dataParsingLogicRepository.findAll();
        return new ResponseDTO(true, parsingLogicEntityList, null);
    }

    /**
     * these method is use for giving suggestion while use entry any applied query
     *
     * @param queryPattern
     * @return
     */
    @Override
    public ResponseDTO getAppliedQuerySuggestions(String queryPattern) {
        List<SaveQueryEntity> logics = dataParsingLogicRepository.findAllAppliedQuery();
        List<String> suggestions = logics.stream().map(SaveQueryEntity::getAppliedQuery).filter(Objects::nonNull).filter(logic -> logic.toLowerCase().contains(queryPattern.toLowerCase())).distinct().toList();
        return new ResponseDTO(true, suggestions, null);
    }

    /**
     * these method is use to validate the grok name for unique
     *
     * @param grokName
     * @return
     */
    @Override
    public boolean isGrokNameUnique(String grokName) {
        return grokRepository.findByName(grokName).isEmpty();
    }

    /**
     * these method is use for giving suggestion while use entry any applied grok name
     *
     * @param grokPattern
     * @return
     */

    @Override
    public ResponseDTO getGrokPatternSuggestions(String grokPattern) {
       // String decodedInput = (grokPattern != null) ? URLDecoder.decode(grokPattern, StandardCharsets.UTF_8) :
          String decodedInput = grokPattern;
        List<GrokEntity> logics = grokRepository.findAll();
        List<String> allPatterns = logics.stream().map(GrokEntity::getPattern).filter(Objects::nonNull).distinct().toList();
        if (decodedInput == null || decodedInput.trim().isEmpty()) {
            return new ResponseDTO(true, allPatterns, null);
        }
        String input = decodedInput.trim().toLowerCase();
        List<String> suggestions;
        boolean containsSpecialSymbols = input.matches(".*[%{}():?].*");
        if (containsSpecialSymbols || !input.isEmpty()) {
            suggestions = allPatterns.stream().filter(pattern -> pattern != null && pattern.toLowerCase().contains(input)).toList();
        } else {
            Set<Character> inputSymbols = input.chars().mapToObj(c -> (char) c).collect(Collectors.toSet());
            suggestions = allPatterns.stream().filter(pattern -> {String lowerPattern = pattern.toLowerCase();
                        for (char c : inputSymbols) {
                            if (lowerPattern.indexOf(c) >= 0) return true;
                        }
                        return false;
                    })
                    .toList();
        }
        return new ResponseDTO(true, suggestions, null);
    }

    @Override
    public ResponseDTO getCustomIndexDataWithTimestamp(CustomIndexDataRequestDTO requestDTO) {
        //is trigger is set by deafult false
        if (requestDTO.isFetchNewData()) {
            // Return data directly using nodeId without creating index
            Optional<NodeConfigurationDataEntity> nodeConfigurationData = nodeConfigurationRepository.findByNodeId(requestDTO.getNodeId());
            if (nodeConfigurationData.isPresent()) {
                IndexDataRequestDTO dto = new IndexDataRequestDTO();
                dto.setIndexName(nodeConfigurationData.get().getSampleIndexName());
                dto.setPage(requestDTO.getPage());
                dto.setSize(requestDTO.getSize());
                dto.setParseType(requestDTO.isParseType());
                return getIndexDataWithTimestamp(dto);
            } else {
                return new ResponseDTO(true, new ArrayList<>(), null);
            }
        }
        String indexName = requestDTO.getNodeId() + "_" + UUIDUtils.generateId() + SampleIndexSuffixEnum.PARSING.getValue();
        Optional<NodeConfigurationDataEntity> nodeConfig = nodeConfigurationRepository.findByNodeId(requestDTO.getNodeId());
        boolean isUpdated = true;
        if (requestDTO.getIndexName() != null && !requestDTO.getIndexName().isEmpty()) {
            if (nodeConfig.isPresent()) {
                isUpdated = false;
                NodeConfigurationDataEntity entityData = nodeConfig.get();
                entityData.setSampleIndexName(indexName);

                Optional<ParsingEntity> buckets = parsingRepository.findById(entityData.getParsingEntity().getId());
                if (!buckets.get().getSourceIndexName().equals(requestDTO.getIndexName())) {
                    //deleteCustomIndex(indexName);
                    if (buckets.isPresent()) {
                        buckets.get().setSourceIndexName(requestDTO.getIndexName());
                        parsingRepository.save(buckets.get());
                    }
                }
                nodeConfigurationRepository.save(entityData);
            }
        }
        //when api hit first time
        if (nodeConfig.isEmpty()) {
            isUpdated = false;
            NodeConfigurationDataEntity nodeEntity = new NodeConfigurationDataEntity();
            nodeEntity.setPipelineId(requestDTO.getPipelineId());
            nodeEntity.setNodeId(requestDTO.getNodeId());
            nodeEntity.setPreviousNodeId(requestDTO.getPreviousNodeId());
            nodeEntity.setAction("parsed");
            nodeEntity.setSampleIndexName(indexName);
  
            ParsingEntity buckets = new ParsingEntity();
            buckets.setSourceIndexName(requestDTO.getIndexName());
            buckets = parsingRepository.save(buckets);
            nodeEntity.setParsingEntity(buckets);
            nodeConfigurationRepository.save(nodeEntity);
        }
        //for second node of parse
        if (isUpdated) {
            NodeConfigurationDataEntity entityData = nodeConfig.get();
            entityData.setSampleIndexName(indexName);
            nodeConfigurationRepository.save(entityData);
        }
        boolean index = ElasticIndexUtil.customIndexCreation(indexName);
        ResponseDTO indexDataWithTimestamp = null;
        IndexDataRequestDTO reIndexDataRequestDTO = new IndexDataRequestDTO();
        reIndexDataRequestDTO.setIndexName(indexName);
        reIndexDataRequestDTO.setPage(requestDTO.getPage());
        reIndexDataRequestDTO.setSize(requestDTO.getSize());
        reIndexDataRequestDTO.setParseType(requestDTO.isParseType());
        if (requestDTO.getSearchAfterKey() != null)
            reIndexDataRequestDTO.setSearchAfterKey(requestDTO.getSearchAfterKey());
        if (index) {
            logger.info("Index '{}' index_creation successfully.", indexName);
            boolean status = false;
            if (requestDTO.getIndexName() == null || requestDTO.getIndexName().isEmpty()) {
                status = true;
                Optional<NodeConfigurationDataEntity> nodeConfigurationData = nodeConfigurationRepository.findByNodeId(requestDTO.getPreviousNodeId());
                if (nodeConfigurationData.isPresent()) {
                    requestDTO.setIndexName(nodeConfigurationData.get().getSampleIndexName());
                }
            }
            boolean transferData = ElasticIndexUtil.transferData(requestDTO.getIndexName(), indexName, requestDTO.getStartTime(), requestDTO.getEndTime());
            if (transferData) {
                indexDataWithTimestamp = getIndexDataWithTimestamp(reIndexDataRequestDTO);
            }
        } else {

            logger.info("Index '{}' already exits.", indexName);
            indexDataWithTimestamp = getIndexDataWithTimestamp(reIndexDataRequestDTO);
        }
        return indexDataWithTimestamp;
    }

    @Override
    public ResponseDTO getIndexDataWithTimestamp(IndexDataRequestDTO requestDTO) {
        String indexName = requestDTO.getIndexName();
        String searchName = requestDTO.getSearchName();
        long startTime = requestDTO.getStartTime();
        long endTime = requestDTO.getEndTime();
        int size = requestDTO.getSize() > 0 ? requestDTO.getSize() : 10;

        List<JsonNode> jsonNodeList = new ArrayList<>();
        ObjectMapper mapper = new ObjectMapper();
        SearchRequest searchRequest = new SearchRequest(indexName);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        sourceBuilder.size(size);
        sourceBuilder.sort("timestamp", SortOrder.DESC);

        // Apply search_after for infinite scroll
        if (requestDTO.getSearchAfterKey() != null && !requestDTO.getSearchAfterKey().isEmpty()) {
            try {
                long searchAfterTimestamp = Long.parseLong(requestDTO.getSearchAfterKey());
                sourceBuilder.searchAfter(new Object[]{searchAfterTimestamp});
            } catch (NumberFormatException e) {
                logger.warn("Invalid searchAfterKey: {}", requestDTO.getSearchAfterKey());
            }
        }

        BoolQueryBuilder queryBuilder = QueryBuilders.boolQuery();

        queryBuilder.must(QueryBuilders.matchQuery("config." + Constants.IS_PARSE, requestDTO.isParseType()));


        sourceBuilder.query(queryBuilder);
        if (!requestDTO.isParseType()) {
        	sourceBuilder.fetchSource(null, "config");
        }

        searchRequest.source(sourceBuilder);

        SearchResponse searchResponse;
        try {
            searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (Exception e) {
            logger.error("Elasticsearch search failed", e);
            HashMap<String, Object> result = new HashMap<>();
            result.put(Constants.TOTAL_COUNT, 0);
            result.put(Constants.ROWS, new ArrayList<>());
            result.put(Constants.SEARCH_AFTER_KEY, null);
            return new ResponseDTO(true, result, null);
        }

        SearchHits hits = searchResponse.getHits();
        SearchHit[] hitArray = hits.getHits();

        for (SearchHit hit : hitArray) {
            try {
                String source = hit.getSourceAsString();

                Map<String, Object> docMap = mapper.readValue(source, Map.class);
                Set<String> decryptKeys = Set.of("message"); // encrypted fields
                Map<String, Object> docMapdecryped = cryptoUtil.decryptFields(docMap, decryptKeys);              // <-- decrypt logic

                String decryptedJson = mapper.writeValueAsString(docMapdecryped);

                JsonNode document = mapper.readTree(decryptedJson);

                jsonNodeList.add(document);
            } catch (IOException e) {
                logger.warn("Error parsing document", e);
            }
        }

        long totalHits=0;
        if(searchResponse.getHits()!=null){
            TotalHits hit=searchResponse.getHits().getTotalHits();
            if(hit!=null)
                totalHits=hit.value;
        }

        HashMap<String, Object> result = new HashMap<>();
        result.put(Constants.TOTAL_COUNT,totalHits);
        result.put(Constants.ROWS, jsonNodeList);

        if (hitArray.length > 0) {
            Object[] sortValues = hitArray[hitArray.length - 1].getSortValues();
            if (sortValues.length > 0) {
                result.put(Constants.SEARCH_AFTER_KEY, sortValues[0].toString());
            } else {
                result.put(Constants.SEARCH_AFTER_KEY, null);
            }
        } else {
            result.put(Constants.SEARCH_AFTER_KEY, null);
        }

        return new ResponseDTO(true, result, null);
    }

    @Override
    public ResponseDTO getFirstLayerParsingData(FirstLayerParsingDataRequestDTO firstLayerParsingDataRequestDTO) {

        if (firstLayerParsingDataRequestDTO.getSize() <= 0) {
            firstLayerParsingDataRequestDTO.setSize(10);
        }

        Optional<NodeConfigurationDataEntity> nodeConfig = nodeConfigurationRepository.findByNodeId(firstLayerParsingDataRequestDTO.getNodeId());
        String sampleIndexName = nodeConfig.map(NodeConfigurationDataEntity::getSampleIndexName).orElse(null);

        List<JsonNode> jsonNodeList = new ArrayList<>();
        ObjectMapper mapper = new ObjectMapper();

        SearchRequest searchRequest = new SearchRequest();
        searchRequest.indices(sampleIndexName);

        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        sourceBuilder.size(firstLayerParsingDataRequestDTO.getSize());

        sourceBuilder.sort(Constants.TIME_STAMP, SortOrder.DESC);

        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery()
                .must(QueryBuilders.matchQuery(Constants.ISPARSE, true))
                .must(QueryBuilders.matchQuery(Constants.PARSER_VALUE_WITHOUT_KEYWORD, firstLayerParsingDataRequestDTO.getParserValue()));


        if (firstLayerParsingDataRequestDTO.getStartTime() > 0 && firstLayerParsingDataRequestDTO.getEndTime() > 0) {
            RangeQueryBuilder rangeQuery = QueryBuilders.rangeQuery(Constants.TIME_STAMP)
                    .gte(firstLayerParsingDataRequestDTO.getStartTime())
                    .lte(firstLayerParsingDataRequestDTO.getEndTime());
            boolQuery.must(rangeQuery);
        }

        sourceBuilder.query(boolQuery);

        if (firstLayerParsingDataRequestDTO.getSearchAfterKey() != null && !firstLayerParsingDataRequestDTO.getSearchAfterKey().isEmpty()) {
            try {
                long searchAfterValue = Long.parseLong(firstLayerParsingDataRequestDTO.getSearchAfterKey());
                sourceBuilder.searchAfter(new Object[]{searchAfterValue});
            } catch (NumberFormatException e) {
                logger.warn("Invalid searchAfterKey: {}", firstLayerParsingDataRequestDTO.getSearchAfterKey());
                e.printStackTrace();
            }
        }

        searchRequest.source(sourceBuilder);

        SearchResponse searchResponse;
        try {
            searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (Exception e) {
            HashMap<String, Object> result = new HashMap<>();
            result.put(Constants.TOTAL_COUNT, 0);
            result.put(Constants.ROWS, new ArrayList<>());
            result.put(Constants.SEARCH_AFTER_KEY, null);
            return new ResponseDTO(true, result, null);
        }

        SearchHits hits = searchResponse.getHits();
        String newSearchAfterKey = null;

        for (SearchHit hit : hits.getHits()) {
            try {
                JsonNode document = mapper.readTree(hit.getSourceAsString());

                if (document.has(Constants.CONFIG)) {
                    ((ObjectNode) document).remove(Constants.CONFIG);
                }
                if (document.has(Constants.SECOND_LAYER)) {
                    ((ObjectNode) document).remove(Constants.SECOND_LAYER);
                }
                if (document.has(Constants.FIRST_LAYER)) {
                    JsonNode firstLayerJsonNode = document.get(Constants.FIRST_LAYER);
                    ((ObjectNode) document).remove(Constants.FIRST_LAYER);
                    if (!firstLayerJsonNode.isEmpty()) {
                        ((ObjectNode) document).putAll((ObjectNode) firstLayerJsonNode);
                    }
                }

                jsonNodeList.add(document);

            } catch (IOException e) {
                e.printStackTrace();
            }
        }


        if (hits.getHits().length > 0) {
            Object[] sortValues = hits.getHits()[hits.getHits().length - 1].getSortValues();
            if (sortValues.length > 0) {
                newSearchAfterKey = sortValues[0].toString();
            }
        }

        long totalHits=0;
        if(searchResponse.getHits()!=null){
            TotalHits hit=searchResponse.getHits().getTotalHits();
            if(hit!=null)
                totalHits=hit.value;
        }

        HashMap<String, Object> result = new HashMap<>();
        result.put(Constants.TOTAL_COUNT, totalHits);
        result.put(Constants.ROWS, jsonNodeList);
        result.put(Constants.SEARCH_AFTER_KEY, newSearchAfterKey);

        return new ResponseDTO(true, result, null);


    }

    @Override
    public ResponseDTO getHeaderInfo(String nodeId) {
        Map<String, List<Map<String, Object>>> responseMap = new HashMap<>();
        Optional<NodeConfigurationDataEntity> nodeConfig = nodeConfigurationRepository.findByNodeId(nodeId);
        String sampleIndexName = null;

        if (nodeConfig.isPresent()) {
            sampleIndexName = nodeConfig.get().getSampleIndexName();
        }

        if (sampleIndexName == null) {
            throw new CatsCustomException(null, HttpStatus.NOT_FOUND.toString(), "index.not.found");
        }

        try {

            SearchRequest sampleRequest = new SearchRequest(sampleIndexName);
            SearchSourceBuilder sampleBuilder = new SearchSourceBuilder();
            sampleBuilder.size(1); // Fetch one document
            sampleBuilder.query(QueryBuilders.matchAllQuery());
            sampleRequest.source(sampleBuilder);

            SearchResponse sampleResponse = restHighLevelClient.search(sampleRequest, RequestOptions.DEFAULT);
            if (sampleResponse.getHits().getHits().length == 0) {
                return new ResponseDTO(true, Collections.emptyMap(), null); // No data in index
            }

            Map<String, Object> sampleSource = sampleResponse.getHits().getAt(0).getSourceAsMap();

            Set<String> allHeaders = new HashSet<>(sampleSource.keySet());

            if (sampleSource.containsKey(Constants.FIRST_LAYER) && sampleSource.get(Constants.FIRST_LAYER) instanceof Map) {
                Map<String, Object> firstLayer = (Map<String, Object>) sampleSource.get(Constants.FIRST_LAYER);
                for (String nestedKey : firstLayer.keySet()) {
                    allHeaders.add("firstLayer." + nestedKey);
                }
            }


            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
            sourceBuilder.query(QueryBuilders.matchAllQuery());
            sourceBuilder.size(0);

            for (String header : allHeaders) {
                sourceBuilder.aggregation(
                        AggregationBuilders.terms(header + Constants.AGGREGATION_SUFFIX)
                                .field(header)
                                .size(1500)
                );
            }

            SearchRequest searchRequest = new SearchRequest(sampleIndexName);
            searchRequest.source(sourceBuilder);

            SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

            for (String header : allHeaders) {
                Terms terms = searchResponse.getAggregations().get(header + Constants.AGGREGATION_SUFFIX);
                if (terms != null && !terms.getBuckets().isEmpty()) {
                    List<Map<String, Object>> valuesList = new ArrayList<>();
                    for (Terms.Bucket bucket : terms.getBuckets()) {
                        Map<String, Object> headerInfo = new HashMap<>();
                        headerInfo.put(Constants.HEADER_VALUE, bucket.getKeyAsString());
                        headerInfo.put(Constants.TOTAL_COUNT, bucket.getDocCount());
                        valuesList.add(headerInfo);
                    }
                    responseMap.put(header.contains(".") ? header.substring(header.indexOf(".") + 1) : header, valuesList);
                }
            }

        } catch (IOException e) {
            throw new ElasticCustomException(e, HttpStatus.BAD_REQUEST.toString(), "connection.error");
        } catch (Exception e) {
            throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "fail.to.search.headers");
        }

        return new ResponseDTO(true, responseMap, null);
    }

    @Override
    public ResponseDTO getPreviewMessages(ParsingDataPreviewDTO previewDTO) {
        Map<String, Object> response = new HashMap<>();
        List<Map<String, Object>> finalPreviewMessages = new ArrayList<>();

        Optional<NodeConfigurationDataEntity> nodeConfig = nodeConfigurationRepository.findByNodeId(previewDTO.getNodeId());
        String sampleIndexName = nodeConfig.map(NodeConfigurationDataEntity::getSampleIndexName).orElse(null);
        if (sampleIndexName == null) {
            throw new ElasticCustomException(null, HttpStatus.BAD_REQUEST.toString(), "index.not.found");
        }

        SearchRequest searchRequest = new SearchRequest(sampleIndexName);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        sourceBuilder.sort(Constants.TIME_STAMP, SortOrder.DESC);

        if (previewDTO.getSearchAfterKey() != null && !previewDTO.getSearchAfterKey().isEmpty()) {
            sourceBuilder.searchAfter(new Object[]{previewDTO.getSearchAfterKey()});
        }

        BoolQueryBuilder bucketBoolQuery = QueryBuilders.boolQuery();
        for (ParsingDataPreviewDTO.ParseBucket bucket : previewDTO.getBuckets()) {
            for (String value : bucket.getBucketValues()) {
                bucketBoolQuery.should(QueryBuilders.termQuery(bucket.getBucketHeader(), value));
            }
        }

        BoolQueryBuilder finalQuery = QueryBuilders.boolQuery()
                .must(QueryBuilders.termQuery(Constants.PARSER_VALUE, previewDTO.getParserValue()))
                .must(QueryBuilders.termQuery(Constants.ISPARSE, true))
                .must(bucketBoolQuery);

        if (!previewDTO.isDataPreview()) {
            finalQuery.mustNot(QueryBuilders.existsQuery(Constants.SECOND_LAYER));
        }

        sourceBuilder.query(finalQuery);
        sourceBuilder.size(10);

        searchRequest.source(sourceBuilder);

        try {
            SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            SearchHit[] hits = searchResponse.getHits().getHits();

            for (SearchHit hit : hits) {
                Map<String, Object> message = hit.getSourceAsMap();
                message.remove(Constants.CONFIG);

                Map<String, Object> firstLayer = (Map<String, Object>) message.get(Constants.FIRST_LAYER);
                if (firstLayer != null && !firstLayer.isEmpty()) {
                    message.putAll(firstLayer);
                }
                message.remove(Constants.FIRST_LAYER);
                if (previewDTO.isDataPreview()) {
					if (message.containsKey(Constants.SECOND_LAYER)) {

						Object secondLayerObj = message.get(Constants.SECOND_LAYER);

                        List<Map<String, Object>> secondLayer = (List<Map<String, Object>>) message.get(Constants.SECOND_LAYER);

                        List<String> bucketsName = getbucketsName(previewDTO.getBuckets());

                        for (Map<String, Object> bucket : secondLayer) {
                            for (String bucketName : bucketsName) {
                                if (bucket.containsKey(bucketName)) {
                                    Map<String, Object> bucketData = (Map<String, Object>) bucket.get(bucketName);
                                    if (bucketData != null) {
                                    	bucketData.putAll(message);
                                    	if(bucketData.containsKey(Constants.SECOND_LAYER)) bucketData.remove(Constants.SECOND_LAYER);
                                    	finalPreviewMessages.add(bucketData);
                                    	break;
                                    }
                                }
                            }
                        }

                    }
				} else {
					message.remove(Constants.SECOND_LAYER);
					finalPreviewMessages.add(message);
				}
            }

            if (hits.length > 0 && hits.length==10) {
                SearchHit lastHit = hits[hits.length - 1];
                Object[] sortValues = lastHit.getSortValues();
                if (sortValues.length > 0) response.put(Constants.SEARCH_AFTER_KEY, finalPreviewMessages.size()>0?sortValues[0].toString():null);
            }
            else response.put(Constants.SEARCH_AFTER_KEY, null);

            response.put(Constants.MESSAGES, finalPreviewMessages);

        } catch (IOException e) {
            throw new ElasticCustomException(e, HttpStatus.BAD_REQUEST.toString(), "connection.error");
        }

        return new ResponseDTO(true, response, null);
    }
    
    @Override
    public ResponseDTO getPreviewMessagesCount(ParsingDataPreviewDTO previewDTO) {
    	Map<String, Object> response = new HashMap<>();
    	
    	Optional<NodeConfigurationDataEntity> nodeConfig = nodeConfigurationRepository.findByNodeId(previewDTO.getNodeId());
    	String sampleIndexName = nodeConfig.map(NodeConfigurationDataEntity::getSampleIndexName).orElse(null);
    	if (sampleIndexName == null) {
    		throw new ElasticCustomException(null, HttpStatus.BAD_REQUEST.toString(), "index.not.found");
    	}
    	
    	SearchRequest searchRequest = new SearchRequest(sampleIndexName);
    	SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

    	BoolQueryBuilder mainQuery = QueryBuilders.boolQuery()
    		    .must(QueryBuilders.termQuery(Constants.PARSER_VALUE, previewDTO.getParserValue()))
    		    .must(QueryBuilders.termQuery(Constants.ISPARSE, true));

    	BoolQueryBuilder bucketQuery = QueryBuilders.boolQuery();
    		for (ParsingDataPreviewDTO.ParseBucket bucket : previewDTO.getBuckets()) {
    		    for (String value : bucket.getBucketValues()) {
    		        bucketQuery.should(QueryBuilders.termQuery(bucket.getBucketHeader(), value));
    		    }
    		}
    		mainQuery.must(bucketQuery);
    		sourceBuilder.query(mainQuery);

    		sourceBuilder.aggregation(
    		    AggregationBuilders.filter("first_layer",
    		        QueryBuilders.boolQuery().mustNot(QueryBuilders.existsQuery(Constants.SECOND_LAYER))
    		    )
    		);

    		
    		sourceBuilder.aggregation(
    				AggregationBuilders.filter("second_layer",
    						QueryBuilders.existsQuery(Constants.SECOND_LAYER)
    						)
    				);

    		searchRequest.source(sourceBuilder);
    		SearchResponse searchResponse;
			try {
				searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
				ParsedFilter firstLayerAgg = searchResponse.getAggregations().get("first_layer");
				ParsedFilter secondLayerAgg = searchResponse.getAggregations().get("second_layer");
				long firstLayerCount = firstLayerAgg.getDocCount();
				long secondLayerCount = secondLayerAgg.getDocCount();
				
				if (previewDTO.isDataPreview()) {
					response.put("count", secondLayerCount);
				} else {
					response.put("count", firstLayerCount);
				}
				
			} catch (IOException e) {
				
				 throw new ElasticCustomException(e, HttpStatus.BAD_REQUEST.toString(), "connection.error");
			}

    		

    	return new ResponseDTO(true, response, null);
    }


	private List<String> getbucketsName(List<ParseBucket> buckets) {
		return buckets.stream().flatMap(bucket -> bucket.getBucketValues().stream()).toList();
	}

    public ResponseDTO createBucket(com.in2it.cats.adapter.v2.dto.BucketCreationDTO bucketCreationDTO) {
        Optional<NodeConfigurationDataEntity> nodeConfig = nodeConfigurationRepository.findByNodeId(bucketCreationDTO.getNodeId());
        String sampleIndexName = null;
        if (nodeConfig.isPresent()) {
            sampleIndexName = nodeConfig.get().getSampleIndexName();
        }
        
        try {
            BucketCreationDTO.BucketInfo bucketInfo = bucketCreationDTO.getBucketInfo();
            Scroll scroll = new Scroll(TimeValue.timeValueMinutes(1));
            SearchRequest searchRequest = new SearchRequest(sampleIndexName);
            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

            BoolQueryBuilder boolQuery = QueryBuilders.boolQuery()
                    .must(QueryBuilders.termQuery("config.isParse", true))
                    .must(QueryBuilders.termQuery("config.parserValue", bucketCreationDTO.getBucketInfo().getParserValue()));

            List<String> headerList = new ArrayList<>();
            for (BucketCreationDTO.Header header : bucketInfo.getHeaderInfoList()) {
                boolQuery.should(QueryBuilders.termsQuery("firstLayer." + header.getHeaderName(), header.getBucketNames()));
                boolQuery.should(QueryBuilders.termsQuery(header.getHeaderName(), header.getBucketNames()));

                headerList.add(header.getHeaderName());
            }
            boolQuery.minimumShouldMatch(1);

            sourceBuilder.query(boolQuery);
            sourceBuilder.size(1000);
            searchRequest.source(sourceBuilder);
            searchRequest.scroll(scroll);

            SearchResponse searchResponse = null;
            try {
                searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            } catch (IOException e) {
                throw new ElasticCustomException(e, HttpStatus.BAD_REQUEST.toString(), "connection.error");
            }
            String scrollId = searchResponse.getScrollId();

            while (searchResponse.getHits().getHits().length > 0) {
                SearchHit[] hits = searchResponse.getHits().getHits();
                processBucketHits(sampleIndexName, hits, headerList, bucketCreationDTO.getNodeId(), SYSTEM, null);
                SearchScrollRequest scrollRequest = new SearchScrollRequest(scrollId);
                scrollRequest.scroll(scroll);
                try {
                    searchResponse = restHighLevelClient.scroll(scrollRequest, RequestOptions.DEFAULT);
                } catch (IOException e) {
                    throw new ElasticCustomException(e, HttpStatus.BAD_REQUEST.toString(), "connection.error");
                }
                scrollId = searchResponse.getScrollId();
            }
            clearScroll(scrollId);
        } catch (Exception e) {
            throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "fail.to.search.logs");
        }
        return new ResponseDTO(true, "Bucket created successfully.", null);
    }

    private void processBucketHits(String sampleIndexName, SearchHit[] hits, List<String> headerList, String nodeId, ParserEnum parser, Map<String, String> bucketNames) {
        BulkRequest bulkRequest = new BulkRequest();
        for (SearchHit hit : hits) {
            String docId = hit.getId();
            Map<String, Object> data = hit.getSourceAsMap();
            Map<String, Object> configMap = (Map<String, Object>) data.get("config");
            Map<String, Object> firstLayerInfo = (Map<String, Object>) data.get("firstLayer");
            for (String header : headerList) {
                if (firstLayerInfo.containsKey(header)) {
                    List<String> buckets = (List<String>) configMap.get("bucketName");
                    if (buckets != null && !buckets.isEmpty()) {
                        if (!buckets.contains(firstLayerInfo.get(header).toString()))
                            buckets.add(firstLayerInfo.get(header).toString());
                        configMap.put("bucketName", buckets);
                    } else {
                        List<String> bucket = new ArrayList<>();
                        bucket.add(firstLayerInfo.get(header).toString());
                        configMap.put("bucketName", bucket);
                    }
                } else {
                    List<String> buckets = (List<String>) configMap.get("bucketName");
                    if (buckets != null && !buckets.isEmpty()) {
                        if (!buckets.contains(data.get(header).toString()))
                            buckets.add(data.get(header).toString());
                        configMap.put("bucketName", buckets);
                    } else {
                        List<String> bucket = new ArrayList<>();
                        bucket.add(data.get(header).toString());
                        configMap.put("bucketName", bucket);
                    }
                }
            }
            data.put("config", configMap);
            IndexRequest indexRequest = new IndexRequest(sampleIndexName).id(docId).source(data, XContentType.JSON);
            bulkRequest.add(indexRequest);
        }

        try {
            bulkRequest.setRefreshPolicy(WriteRequest.RefreshPolicy.WAIT_UNTIL);
            if (bulkRequest.requests() != null && !bulkRequest.requests().isEmpty()) {
                restHighLevelClient.bulk(bulkRequest, RequestOptions.DEFAULT);
            }
        } catch (IOException e) {
            throw new ElasticCustomException(e, HttpStatus.BAD_REQUEST.toString(), "connection.error");
        }
    }

    private void clearScroll(String scrollId) throws IOException {
        ClearScrollRequest clearScrollRequest = new ClearScrollRequest();
        clearScrollRequest.addScrollId(scrollId);
        try {
            restHighLevelClient.clearScroll(clearScrollRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ElasticCustomException(e, HttpStatus.BAD_REQUEST.toString(), "connection.error");
        }
    }

    @Override
    public ResponseDTO saveLogic(LogicDTO logicDTO) {
        Optional<ParsingEntity> logicEntityOptional = parsingRepository.findByNodeIdAndPipelineId(logicDTO.getNodeId(), logicDTO.getPipelineId());
        if (logicEntityOptional.isPresent()) {
            ParsingEntity logicEntity = logicEntityOptional.get();
            List<ParsingEntity.LogicInfo> logicInfoList = logicEntity.getLogicInfoList();
            ParsingEntity.LogicInfo logicInfo = getLogicInfo(logicDTO);
            if(logicInfoList==null){
                logicInfoList=new ArrayList<>();
            }
            logicInfoList.add(logicInfo);
            logicEntity.setLogicInfoList(logicInfoList);
            parsingRepository.save(logicEntity);
        } else {
            ParsingEntity logicEntity = new ParsingEntity();
            logicEntity.setNodeId(logicDTO.getNodeId());
            logicEntity.setPipelineId(logicDTO.getPipelineId());
            ParsingEntity.LogicInfo logicInfo = getLogicInfo(logicDTO);
            logicEntity.setLogicInfoList(Arrays.asList(logicInfo));
            parsingRepository.save(logicEntity);
        }
        return new ResponseDTO(true, "Logic save successfully", null);
    }

    @Override
    public ResponseDTO checkUniqueLogicName(String logicName, String nodeId, String pipelineId) {
        Optional<ParsingEntity> logicEntityOptional = parsingRepository.findByNodeIdAndPipelineId(nodeId, pipelineId);
        boolean uniqueName = true;
        if (logicEntityOptional.isPresent() && logicEntityOptional.get().getLogicInfoList()!=null) {
            for (ParsingEntity.LogicInfo logicInfo : logicEntityOptional.get().getLogicInfoList()) {
                if (logicInfo.getLogicName().equals(logicName)) {
                    uniqueName = false;
                    break;
                }
            }
        }
        Map<String, Boolean> response = new HashMap<>();
        response.put("isUnique", uniqueName);
        return new ResponseDTO(true, response, null);
    }

    @Override
    public ResponseDTO secondLayerParse(SecondLayerParseDTO parseDTO) {
        try {
            String grokPattern = parseDTO.getParsingLogic();
            Optional<NodeConfigurationDataEntity> nodeConfig = nodeConfigurationRepository.findByNodeIdAndPipelineId(parseDTO.getNodeId(), parseDTO.getPipelineId());
            String sampleIndexName = nodeConfig.get().getSampleIndexName();

            Scroll scroll = new Scroll(TimeValue.timeValueMinutes(1));
            SearchRequest searchRequest = new SearchRequest(sampleIndexName);
            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

            List<String> bucketList = new ArrayList<>();
            for (SecondLayerParseDTO.BucketHeaderInfo bucket : parseDTO.getBucketHeaderInfoList()) {
                bucketList.addAll(bucket.getBuckets());
            }


            BoolQueryBuilder boolQuery = QueryBuilders.boolQuery()
                    .must(QueryBuilders.termQuery("config.parserValue", parseDTO.getParserValue()))
                    .must(QueryBuilders.termsQuery("config.bucketName", bucketList));

            sourceBuilder.query(boolQuery);

            sourceBuilder.size(1000);
            searchRequest.scroll(scroll);
            searchRequest.source(sourceBuilder);

            SearchResponse searchResponse = null;
            try {
                searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            } catch (IOException e) {
                throw new ElasticCustomException(e, HttpStatus.BAD_REQUEST.toString(), "connection.error");
            }
            String scrollId = searchResponse.getScrollId();
            logger.info("Second Layer Parser: {} ", grokPattern);
            while (searchResponse.getHits().getHits().length > 0) {
                SearchHit[] hits = searchResponse.getHits().getHits();
                processSecondLayerHits(sampleIndexName, hits, grokPattern, parseDTO.getLogicHeader(), parseDTO.getBucketHeaderInfoList());
                SearchScrollRequest scrollRequest = new SearchScrollRequest(scrollId);
                scrollRequest.scroll(scroll);
                try {
                    searchResponse = restHighLevelClient.scroll(scrollRequest, RequestOptions.DEFAULT);
                } catch (IOException e) {
                    throw new ElasticCustomException(e, HttpStatus.BAD_REQUEST.toString(), "connection.error");
                }
                scrollId = searchResponse.getScrollId();
            }
            clearScroll(scrollId);
        } catch (Exception e) {
            throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "fail.to.search.logs");
        }
        return new ResponseDTO(true, "Second layer parsing applied successfully!", null);
    }

    private void processSecondLayerHits(String sampleIndexName, SearchHit[] hits, String grokPattern, String logicalHeader, List<SecondLayerParseDTO.BucketHeaderInfo> bucketHeaderInfoList) {
        BulkRequest bulkRequest = new BulkRequest();
        for (SearchHit hit : hits) {
            String docId = hit.getId();
            Map<String, Object> data = hit.getSourceAsMap();
            Object grokData = data.get(logicalHeader);
            if (!data.containsKey(logicalHeader)) {
                Map<String, Object> firstLayerData = (Map<String, Object>) data.get("firstLayer");
                grokData = firstLayerData.get(logicalHeader);
            }
            GrokCompiler grokCompiler = GrokCompiler.newInstance();
            grokCompiler.registerDefaultPatterns();
            Grok grok = grokCompiler.compile(grokPattern);
            Match match = grok.match(grokData != null ? grokData.toString() : "");
            Map<String, Object> capture = match.capture();
            if (!capture.isEmpty()) {
                List<Map<String, Object>> bucketParserResponse = new ArrayList<>();
                for (SecondLayerParseDTO.BucketHeaderInfo bucketHeaderInfo : bucketHeaderInfoList) {
                    String bucketHeaderName = bucketHeaderInfo.getHeaderName();
                    Map<String, Object> bucketGrokMap = new HashMap<>();
                    if (data.containsKey(bucketHeaderName)) {
                        String value = (String) data.get(bucketHeaderName);
                        if (bucketHeaderInfo.getBuckets().contains(value)) {
                            bucketGrokMap.put(value, capture);
                            bucketParserResponse.add(bucketGrokMap);
                        }
                    } else {
                        Map<String, Object> firstLayerData = (Map<String, Object>) data.get("firstLayer");
                        if (firstLayerData.containsKey(bucketHeaderName)) {
                            String value = (String) firstLayerData.get(bucketHeaderName);
                            if (bucketHeaderInfo.getBuckets().contains(value)) {
                                bucketGrokMap.put(value, capture);
                                bucketParserResponse.add(bucketGrokMap);
                            }
                        }
                    }
                }
                data.put("secondLayer", bucketParserResponse);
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
            throw new ElasticCustomException(e, HttpStatus.BAD_REQUEST.toString(), "connection.error");
        }
    }

    @Override
    public ResponseDTO saveParsingNode(ParsingDTO parsingDTO) {
        ObjectMapper objectMapper = new ObjectMapper();
        ParsingEntity parsingEntity = objectMapper.convertValue(parsingDTO, ParsingEntity.class);
        Optional<ParsingEntity> parsingEntityOptional = parsingRepository.findByNodeIdAndPipelineId(parsingDTO.getNodeId(), parsingDTO.getPipelineId());
        if (parsingEntityOptional.isPresent()) {
            parsingEntity.setId(parsingEntityOptional.get().getId());
        }
        String grokId=parsingDTO.getParser().getId();
        Optional<DataParserMaster> dataParserMaster=dataParserMasterRepository.findById(grokId);
        parsingEntity.getParser().setGrokPattern(dataParserMaster.isPresent()?dataParserMaster.get().getPattern():"");
        parsingEntity = parsingRepository.save(parsingEntity);

        Optional<NodeConfigurationDataEntity> nodeConfigurationDataEntityOptional = nodeConfigurationRepository.findByNodeIdAndPipelineId(parsingDTO.getNodeId(), parsingDTO.getPipelineId());

        if (nodeConfigurationDataEntityOptional.isPresent()) {
            NodeConfigurationDataEntity nodeConfigurationDataEntity = nodeConfigurationDataEntityOptional.get();
            nodeConfigurationDataEntity.setParsingEntity(parsingEntity);
            nodeConfigurationRepository.save(nodeConfigurationDataEntity);
        }
        return new ResponseDTO(true, "Node save successfully!", null);
    }

    @Override
    public ResponseDTO removeLogic(RemoveLogicDTO removeLogicDTO) {
        if (removeLogicDTO.getLogicName() != null && !removeLogicDTO.getLogicName().isEmpty()) {
            Optional<ParsingEntity> parsingEntityOptional = parsingRepository.findByNodeIdAndPipelineId(removeLogicDTO.getNodeId(), removeLogicDTO.getPipelineId());
            if (parsingEntityOptional.isPresent()) {
                ParsingEntity parsingEntity = parsingEntityOptional.get();
                if(parsingEntity.getLogicInfoList()!=null&&!parsingEntity.getLogicInfoList().isEmpty()){
                    List<ParsingEntity.LogicInfo> logicInfoList = parsingEntity.getLogicInfoList().stream().filter(logicInfo -> {
                        if (logicInfo.getLogicName().equals(removeLogicDTO.getLogicName())) {
                            return false;
                        }
                        return true;
                    }).toList();
                    parsingEntity.setLogicInfoList(logicInfoList);
                }
                parsingRepository.save(parsingEntity);
            }
        }
        //removing buckets from sample index
        try {
            Optional<NodeConfigurationDataEntity> nodeConfig = nodeConfigurationRepository.findByNodeIdAndPipelineId(removeLogicDTO.getNodeId(), removeLogicDTO.getPipelineId());
            String sampleIndexName = nodeConfig.get().getSampleIndexName();

            Scroll scroll = new Scroll(TimeValue.timeValueMinutes(1));
            SearchRequest searchRequest = new SearchRequest(sampleIndexName);
            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();


            BoolQueryBuilder boolQuery = QueryBuilders.boolQuery()
                    .must(QueryBuilders.termsQuery("config.bucketName", removeLogicDTO.getBuckets()));

            sourceBuilder.query(boolQuery);

            sourceBuilder.size(1000);
            searchRequest.scroll(scroll);
            searchRequest.source(sourceBuilder);

            SearchResponse searchResponse = null;
            try {
                searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            } catch (IOException e) {
                throw new ElasticCustomException(e, HttpStatus.BAD_REQUEST.toString(), "connection.error");
            }
            String scrollId = searchResponse.getScrollId();
            while (searchResponse.getHits().getHits().length > 0) {
                SearchHit[] hits = searchResponse.getHits().getHits();
                removeBuckets(sampleIndexName, hits, removeLogicDTO.getBuckets());//this method will remove buckets and update sample data
                SearchScrollRequest scrollRequest = new SearchScrollRequest(scrollId);
                scrollRequest.scroll(scroll);
                try {
                    searchResponse = restHighLevelClient.scroll(scrollRequest, RequestOptions.DEFAULT);
                } catch (IOException e) {
                    throw new ElasticCustomException(e, HttpStatus.BAD_REQUEST.toString(), "connection.error");
                }
                scrollId = searchResponse.getScrollId();
            }
            clearScroll(scrollId);
        } catch (Exception e) {
            throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "fail.to.unparsed.logs");
        }
        return new ResponseDTO(true, "Parsing logic remove successfully!", null);
    }

    private void removeBuckets(String sampleIndexName, SearchHit[] hits, List<String> buckets) {
        BulkRequest bulkRequest = new BulkRequest();
        for (SearchHit hit : hits) {
            String docId = hit.getId();
            Map<String, Object> data = hit.getSourceAsMap();

            if (data != null) {
                Map<String, Object> configData = (Map<String, Object>) data.get("config");
                List<String> configBuckets = (List<String>) configData.get("bucketName");
                //
                List<Map<String, Object>> bucketList = (List<Map<String, Object>>) data.get("secondLayer");
                List<Map<String, Object>> updatedBucketList = new ArrayList<>();
                if(bucketList!=null&&!bucketList.isEmpty()){
                    for (Map<String, Object> bucket : bucketList) {
                        bucket.entrySet().forEach(entry -> {
                            if (!buckets.contains(entry.getKey())) {
                                updatedBucketList.add(bucket);
                            }
                        });
                    }
                }

                //filtering buckets
                List<String> filterBuckets = configBuckets.stream().filter(configBucket -> {
                    if (buckets.contains(configBucket)) {
                        return false;
                    }
                    return true;
                }).toList();

                //updating buckets after remove
                data.put("secondLayer", updatedBucketList);
                configData.put("bucketName", filterBuckets);
                data.put("config", configData);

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
            throw new ElasticCustomException(e, HttpStatus.BAD_REQUEST.toString(), "connection.error");
        }
    }

	@Override
	public ResponseDTO HeaderSuggestionAndDataSuggestion(DataAndHeaderSuggestionDTO suggestionDTO) {
		
	        String index = suggestionDTO.getIndexName();
	        
	        GetAliasesRequest aliasRequest = new GetAliasesRequest(index);
	        try {
				GetAliasesResponse aliasResponse = restHighLevelClient.indices().getAlias(aliasRequest, RequestOptions.DEFAULT);
				Map<String, Set<AliasMetadata>> aliases = aliasResponse.getAliases();
			    if (aliases.isEmpty()) {
			        throw new CatsCustomException(new IllegalArgumentException("Index not found"), HttpStatus.BAD_REQUEST.toString(), "iterate.response.index");
			    }
			    List<String> indexNames = new ArrayList<>(aliases.keySet());
			    indexNames.sort(Comparator.reverseOrder());
			    index = indexNames.get(0);
			} catch (IOException e) {
			throw new CatsCustomException(new IllegalArgumentException("Unexpected error occurred while fetching field values."), HttpStatus.INTERNAL_SERVER_ERROR.toString(), "iterate.response.index");
			}
	        
	        List<String> matchingFields = new ArrayList<>();
	        if( suggestionDTO.getHeaderName()!=null && !suggestionDTO.getHeaderName().isEmpty()){
	            List<String> dataSuggestion = getDataSuggestion(index,
	                    suggestionDTO.getHeaderName(),
	                    suggestionDTO.getSearchKey(),
	                    suggestionDTO.getPage(),
	                    suggestionDTO.getSize()
	            );

	            Map<String, Object> finalResponse = new HashMap<>();
	            finalResponse.put("suggestions", dataSuggestion);
	            finalResponse.put(Constants.TOTAL_COUNT, dataSuggestion.size());
	            return new ResponseDTO(true, finalResponse, null);
	        }

	        GetMappingsRequest request = new GetMappingsRequest().indices(index);
	        GetMappingsResponse response;
			try {
				response = restHighLevelClient.indices().getMapping(request, RequestOptions.DEFAULT);
				 MappingMetadata mappingMetadata = response.mappings().get(index);
			        if (mappingMetadata == null) return new ResponseDTO(true, mappingMetadata, null);

			        Map<String, Object> mappingMap = mappingMetadata.sourceAsMap();
			        Map<String, Object> properties = (Map<String, Object>) mappingMap.get("properties");
			        collectFields("", properties, matchingFields);

			        List<String> collect = matchingFields.stream()
			                .filter(field -> field.toLowerCase().contains(suggestionDTO.getSearchKey()))
			                .toList();

			        int pageNumber = suggestionDTO.getPage();
			        int pageSize = suggestionDTO.getSize();
			        int fromIndex = Math.min(pageNumber * pageSize, collect.size());
			        int toIndex = Math.min(fromIndex + pageSize, collect.size());
			        List<String> paginatedFields = collect.subList(fromIndex, toIndex);
			        Map<String, Object> finalResponse = new HashMap<>();
			        finalResponse.put("suggestions", paginatedFields);
			        finalResponse.put(Constants.TOTAL_COUNT, paginatedFields.size());
			        return new ResponseDTO(true, finalResponse, null);
				
			} catch (IOException e) {
				
				throw new CatsCustomException(new IllegalArgumentException("Unexpected error occurred while fetching field values."), HttpStatus.INTERNAL_SERVER_ERROR.toString(), "iterate.response.index");
			}
	       
	}
    

	private static void collectFields(String prefix, Map<String, Object> props, List<String> collector) {
        for (Map.Entry<String, Object> entry : props.entrySet()) {
            String fullPath = prefix.isEmpty() ? entry.getKey() : prefix + "." + entry.getKey();
            collector.add(fullPath);

            Map<String, Object> fieldProps = (Map<String, Object>) entry.getValue();
            if (fieldProps.containsKey("properties")) {
                Map<String, Object> nested = (Map<String, Object>) fieldProps.get("properties");
                collectFields(fullPath, nested, collector);
            }
        }
    }
    
    public List<String> getDataSuggestion(String index,String feild,String valueSuggestion,int pageNumber, int pageSize) {

        String fieldName = feild;
        String value = valueSuggestion;
        int from =pageNumber * pageSize;
        int to = from + pageSize;

        SearchRequest searchRequest = new SearchRequest(index);
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();

        if (value != null && !value.isEmpty()) {
            String lowerCaseValue = value.toLowerCase();
            String wildcardPattern = "*" + lowerCaseValue + "*";
            searchSourceBuilder.query(QueryBuilders.wildcardQuery(fieldName.toLowerCase(), wildcardPattern));
        } else {
            searchSourceBuilder.query(QueryBuilders.existsQuery(fieldName));
        }
        searchSourceBuilder.from(from);
        searchSourceBuilder.size(to);
        searchRequest.source(searchSourceBuilder);

        try {
            SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

            Set<String> resultValues = new HashSet<>();
            for (SearchHit hit : searchResponse.getHits().getHits()) {
                Object fieldValue = hit.getSourceAsMap().get(fieldName);
                if (fieldValue != null) {
                    resultValues.add(fieldValue.toString());
                }
            }

            List<String> fieldValuesList = new ArrayList<>(resultValues);
            fieldValuesList.sort(String::compareTo);

            return  fieldValuesList;
        } catch (IOException e) {
            throw new CatsCustomException(new IllegalArgumentException("Unexpected error occurred while fetching field values."), HttpStatus.INTERNAL_SERVER_ERROR.toString(), "iterate.response.index");
        }
    }

  
    @Override
    public ResponseDTO getPasedAndUnparsedLog(ParseUnparseRequestDTO requestDTO) {

        Map<String, Object> response = new HashMap<>();
        Optional<NodeConfigurationDataEntity> nodeConfig=nodeConfigurationRepository.findByNodeId(requestDTO.getNodeId());
        String sampleIndexName=null;
        if(nodeConfig.isPresent()){
            sampleIndexName=nodeConfig.get().getSampleIndexName();
        }
        List<Map<String, Object>> finalpreviewMessage = new ArrayList<>();
        SearchRequest searchRequest = new SearchRequest(sampleIndexName);
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.sort(Constants.TIME_STAMP, SortOrder.DESC);
        searchRequest.source(searchSourceBuilder);

        searchSourceBuilder.size(100);
        searchRequest.source(searchSourceBuilder);
        
        if (requestDTO.getSearchAfterKey() != null && !requestDTO.getSearchAfterKey().isEmpty()) {
        	searchSourceBuilder.searchAfter(new Object[]{requestDTO.getSearchAfterKey()});
        }
        
        if(requestDTO.isParsed()) {
            BoolQueryBuilder boolQuery = QueryBuilders.boolQuery()
                    .must(QueryBuilders.termQuery(Constants.ISPARSE, true));
            searchSourceBuilder.query(boolQuery);
        }else {
            BoolQueryBuilder boolQuery = QueryBuilders.boolQuery()
                    .must(QueryBuilders.termQuery(Constants.ISPARSE, false));
            searchSourceBuilder.query(boolQuery);
        }


        try {
            SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            SearchHit[] hits = searchResponse.getHits().getHits();
            for (SearchHit searchHit : hits) {
                Map<String,Object> previewMessage = searchHit.getSourceAsMap();
                previewMessage.remove(Constants.CONFIG);
                if(requestDTO.isParsed()) {
                	
                	 Map<String, Object> script = (Map<String, Object>) previewMessage.get(Constants.SCRIPTED);
                     if(script!=null && !script.isEmpty()){
                         previewMessage.putAll(script);
                     }
                     previewMessage.remove(Constants.SCRIPTED);
                	
                	
                    Map<String, Object> firstlayerData = (Map<String, Object>) previewMessage.get(Constants.FIRST_LAYER);
                    if(firstlayerData!=null && !firstlayerData.isEmpty()){
                        previewMessage.putAll(firstlayerData);
                    }
                    previewMessage.remove(Constants.FIRST_LAYER);
                    
                  if (previewMessage.containsKey(Constants.SECOND_LAYER)) {
                        List<Map<String, Object>> secondLayerData = (List<Map<String, Object>>) previewMessage.get(Constants.SECOND_LAYER);

                        secondLayerData.stream()
                            .filter(Objects::nonNull)
                            .map(mapItem -> {
                                Map<String, Object> secondMap = new HashMap<>();

                                mapItem.entrySet().stream()
                                    .map(Entry::getValue)
                                    .filter(value -> value instanceof Map)
                                    .map(value -> (Map<String, Object>) value)
                                    .forEach(innerMap -> secondMap.putAll(innerMap));

                                Map<String, Object> copyOfPreview = new HashMap<>(previewMessage);
                                copyOfPreview.remove(Constants.SECOND_LAYER);  
                                secondMap.putAll(copyOfPreview);

                                return secondMap;
                            })
                            .forEach(finalpreviewMessage::add);
                    }else {
                      finalpreviewMessage.add(previewMessage);
                  }

                }else{
                    finalpreviewMessage.add(previewMessage);
                }
            }
            if (hits.length > 0) {
                SearchHit lastHit = hits[hits.length - 1];
                Object[] sortValues = lastHit.getSortValues();
                response.put(Constants.SEARCH_AFTER_KEY, sortValues.length > 0 ? sortValues[0].toString() : null);
            } else {
                response.put(Constants.SEARCH_AFTER_KEY, null);
            }
            
        } catch (IOException e) {
            throw new CatsCustomException(new IllegalArgumentException(Constants.ERROR_FETCHING_LOGS), HttpStatus.INTERNAL_SERVER_ERROR.toString(), "error.fetching.logs");
        }

        response.put(Constants.MESSAGES, finalpreviewMessage);

        return new ResponseDTO(true, response, null);
    }
    
    
    
    @Override
    public ResponseDTO getTotalParseUnparseCount(String nodeId) {
    	Optional<NodeConfigurationDataEntity> nodeConfig=nodeConfigurationRepository.findByNodeId(nodeId);
        String sampleIndexName=null;
        if(nodeConfig.isPresent()){
            sampleIndexName=nodeConfig.get().getSampleIndexName();
        }

        Map<String, Long> result = new HashMap<>();

        for (boolean isParsed : new boolean[]{true, false}) {
            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder()
                    .size(0) 
                    .query(QueryBuilders.termQuery(Constants.ISPARSE, isParsed))
                    .aggregation(AggregationBuilders.scriptedMetric("total_count")
                            .initScript(new Script("state.count = 0"))
                            .mapScript(new Script(
                                    "def sl = params._source.containsKey('secondLayer') ? params._source['secondLayer'] : null;" +
                                    "if (sl != null && sl instanceof List) {" +
                                    "  def size = sl.size();" +
                                    "  if (size > 0) { state.count += size; } else { state.count += 1; }" +
                                    "} else {" +
                                    "  state.count += 1;" +
                                    "}"
                                ))
                                .combineScript(new Script("return state.count"))
                                .reduceScript(new Script(
                                    "long total = 0;" +
                                    "for (a in states) { total += a; }" +
                                    "return total;"
                                ))
                            );
            SearchRequest request = new SearchRequest(sampleIndexName);
            request.source(sourceBuilder);

            try {
                SearchResponse response = restHighLevelClient.search(request, RequestOptions.DEFAULT);
                ScriptedMetric totalCountAgg = response.getAggregations().get("total_count");
                Object value = totalCountAgg.aggregation();

                long count = (value instanceof Number) ? ((Number) value).longValue() : 0L;
                result.put(isParsed ? "parsed" : "unparsed", count);

            } catch (IOException e) {
                throw new CatsCustomException(
                        new IllegalArgumentException(Constants.ERROR_FETCHING_LOGS),
                        HttpStatus.INTERNAL_SERVER_ERROR.toString(),
                        "error.fetching.logs"
                );
            }
        }

        return new ResponseDTO(true, result, null);
				
    }
}
