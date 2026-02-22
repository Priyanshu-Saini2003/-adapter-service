package com.in2it.cats.adapter.v2.serviceImpl;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

import lombok.RequiredArgsConstructor;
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
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.aggregations.bucket.terms.TermsAggregationBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.elasticsearch.xcontent.XContentType;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.in2it.cats.adapter.config.SequenceGeneratorConfig;
import com.in2it.cats.adapter.config.UUIDUtils;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.RetentionPolicyDTO;
import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;
import com.in2it.cats.adapter.enums.CatExceptionMessageEnum;
import com.in2it.cats.adapter.enums.IndicesEnum;
import com.in2it.cats.adapter.enums.SampleIndexSuffixEnum;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.exception.ElasticCustomException;
import com.in2it.cats.adapter.master.entity.MasterSchemaEntity;
import com.in2it.cats.adapter.repo.MasterSchemaRepository;
import com.in2it.cats.adapter.repo.NodeConfigurationRepository;
import com.in2it.cats.adapter.repo.v2.ClassificationV2Repository;
import com.in2it.cats.adapter.repo.v2.EventClassificationRepository;
import com.in2it.cats.adapter.util.ElasticIndexUtil;
import com.in2it.cats.adapter.v2.dto.ClassificationDataPreviewRequestDTO;
import com.in2it.cats.adapter.v2.dto.ClassificationResultDTO;
import com.in2it.cats.adapter.v2.dto.ClassificationV2DTO;
import com.in2it.cats.adapter.v2.dto.ClassifyDTO;
import com.in2it.cats.adapter.v2.entity.ClassificationV2Entity;
import com.in2it.cats.adapter.v2.entity.ClassificationV2Entity.Schema;
import com.in2it.cats.adapter.v2.entity.EventClassificationEntity;
import com.in2it.cats.adapter.v2.service.ClassifictionService;
import com.in2it.cats.workstation.elastic.module.service.ParserService;

@Service
@RequiredArgsConstructor
public class ClassificationServiceImpl implements ClassifictionService {

    private final EventClassificationRepository eventClassificationRepository;

    private final ParserService parserService;

    private final RestHighLevelClient restHighLevelClient;

    private final NodeConfigurationRepository nodeConfigurationRepository;

    private final ClassificationV2Repository classificationV2Repository;

    private final ModelMapper mapper;

    private final MasterSchemaRepository masterSchemaRepository;

    private final SequenceGeneratorConfig sequenceGeneratorConfig;
    

    @Override
    public ResponseDTO getSchemaDataPreview(ClassificationDataPreviewRequestDTO requestDto) {

        NodeConfigurationDataEntity nodeConfig = nodeConfigurationRepository.findByNodeIdAndPipelineId(requestDto.getPreviousNodeId(), requestDto.getPipelineId())
                .orElseThrow(() -> new CatsCustomException(
                        new IllegalArgumentException(CatExceptionMessageEnum.NODE_NOT_FOUND.getMessage()),
                        CatExceptionMessageEnum.NODE_NOT_FOUND.getErrorCode(),
                        "data.not.present"
                ));
        Map<String, Object> response = new HashMap<>();
        List<Map<String, Object>> previewMessages = new ArrayList<>();
        String sampleIndexName = nodeConfig.getSampleIndexName();

        SearchRequest searchRequest = new SearchRequest(sampleIndexName);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        if (requestDto.getSearchAfterKey() != null && !requestDto.getSearchAfterKey().isEmpty()) {
            sourceBuilder.searchAfter(new Object[]{requestDto.getSearchAfterKey()});
        }
        sourceBuilder.query(QueryBuilders.termQuery("schemaName", requestDto.getSchemaName()));

        sourceBuilder.sort("timestamp", SortOrder.DESC);
        sourceBuilder.size(10);
        searchRequest.source(sourceBuilder);

        try {
            SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            SearchHit[] hits = searchResponse.getHits().getHits();

            Stream.of(hits).forEach(hit -> previewMessages.add(hit.getSourceAsMap()));

            if (hits.length > 0) {
                SearchHit lastHit = hits[hits.length - 1];
                Object[] sortValues = lastHit.getSortValues();
                if (sortValues.length > 0) response.put(Constants.SEARCH_AFTER_KEY, sortValues[0].toString());
            } else response.put(Constants.SEARCH_AFTER_KEY, null);

        } catch (Exception e) {
            throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "retrieve.error.mssg");
        }


        response.put("preview_messages", previewMessages);
        return new ResponseDTO(true, response, null);
    }

    @Override
    public ResponseDTO viewEventClassification(String eventClassificationId, String schemaName) {
        Optional<EventClassificationEntity> eventClassification = eventClassificationRepository.findByEventClassificationId(eventClassificationId);
        Map<String, Object> eventInfoMap = new HashMap<>();
        if (eventClassification.isPresent()) {
            EventClassificationEntity event = eventClassification.get();
            eventInfoMap.put("schemaName", schemaName);
            eventInfoMap.put("framework", event.getFrameworkMapping());
            eventInfoMap.put("eventTagging", event.getEventClassificationTagging());
            eventInfoMap.put("conditions", event.getBuilderMode().getQuery());
            eventInfoMap.put("eventClearanceConditions", event.getEventClearCondition() != null ? event.getEventClearCondition().getQuery() : "");
            return new ResponseDTO(true, eventInfoMap, null);
        }
        return new ResponseDTO(true, eventInfoMap, null);
    }

    @Override
    public ResponseDTO dataClassification(ClassifyDTO classifyDTO) {
        Optional<NodeConfigurationDataEntity> nodeConfigurationDataEntity = nodeConfigurationRepository.findByNodeIdAndPipelineId(classifyDTO.getNodeId(), classifyDTO.getPipelineId());
        boolean isExists = false;
        if (nodeConfigurationDataEntity.isPresent()) {
            ElasticIndexUtil.deleteCustomIndex(nodeConfigurationDataEntity.get().getSampleIndexName());
            isExists = true;
        }
        String sampleIndexName = classifyDTO.getNodeId() + "_" + UUIDUtils.generateId() + SampleIndexSuffixEnum.CLASSIFICATION;
        boolean created = ElasticIndexUtil.customIndexCreation(sampleIndexName);

        if (created) {
            Optional<NodeConfigurationDataEntity> previousNodeData = nodeConfigurationRepository.findByNodeIdAndPipelineId(classifyDTO.getPreviousNodeId(), classifyDTO.getPipelineId());
            String sourceIndexName = previousNodeData.get().getSampleIndexName();

            ElasticIndexUtil.transferData(sourceIndexName, sampleIndexName, 0, 0);
            for (ClassifyDTO.SchemaEventClassificationDTO schemaEventClassificationDTO : classifyDTO.getSchemaEventClassificationDTOList()) {
                List<EventClassificationEntity> eventClassificationEntityList = eventClassificationRepository.findAllByEventClassificationId(schemaEventClassificationDTO.getEventClassificationIds());
                for (EventClassificationEntity eventClassification : eventClassificationEntityList) {
                    Scroll scroll = new Scroll(TimeValue.timeValueMinutes(1));
                    SearchRequest searchRequest = new SearchRequest(sampleIndexName);
                    SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
                    QueryBuilder parserServiceQuery = parserService.queryStringParser(eventClassification.getBuilderMode().getQuery());

                    QueryBuilder schemaQuery = QueryBuilders.termQuery("schemaName", schemaEventClassificationDTO.getSchemaName());

                    BoolQueryBuilder combinedQuery = QueryBuilders.boolQuery()
                            .must(parserServiceQuery)
                            .must(schemaQuery);

                    sourceBuilder.query(combinedQuery);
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
                    boolean isExecuted = false;
                    while (searchResponse.getHits().getHits().length > 0) {
                        isExecuted = true;
                        SearchHit[] hits = searchResponse.getHits().getHits();
                        processHits(sampleIndexName, hits, eventClassification);
                        SearchScrollRequest scrollRequest = new SearchScrollRequest(scrollId);
                        scrollRequest.scroll(scroll);
                        try {
                            searchResponse = restHighLevelClient.scroll(scrollRequest, RequestOptions.DEFAULT);
                        } catch (IOException e) {
                            throw new ElasticCustomException(e, HttpStatus.BAD_REQUEST.toString(), "connection.error");
                        }
                        scrollId = searchResponse.getScrollId();
                    }
                    try {
                        clearScroll(scrollId);
                    } catch (Exception e) {
                        throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "fail.to.search.logs");
                    }
                    if (isExecuted)
                        break;
                }
            }

            if (isExists) {
                NodeConfigurationDataEntity nodeConfigurationData = nodeConfigurationDataEntity.get();
                nodeConfigurationData.setSampleIndexName(sampleIndexName);
                nodeConfigurationRepository.save(nodeConfigurationData);
            } else {
                NodeConfigurationDataEntity nodeConfigurationData = new NodeConfigurationDataEntity();
                nodeConfigurationData.setNodeId(classifyDTO.getNodeId());
                nodeConfigurationData.setPreviousNodeId(classifyDTO.getPreviousNodeId());
                nodeConfigurationData.setSampleIndexName(sampleIndexName);
                nodeConfigurationData.setAction("classified");
                nodeConfigurationData.setPipelineId(classifyDTO.getPipelineId());
                nodeConfigurationRepository.save(nodeConfigurationData);
            }

            return new ResponseDTO(true, "Data classified successfully", null);
        } else {
            return new ResponseDTO(true, "Unable to classified data", null);
        }
    }

    private void processHits(String sampleIndexName, SearchHit[] hits, EventClassificationEntity eventClassification) {
        BulkRequest bulkRequest = new BulkRequest();
        for (SearchHit hit : hits) {
            String docId = hit.getId();
            Map<String, Object> data = hit.getSourceAsMap();
            data.put("category", eventClassification.getEventClassificationTagging().getCategory());
            data.put("associatedSubCategory", eventClassification.getEventClassificationTagging().getAssociatedSubCategory());
            data.put("lowLevelCategory", eventClassification.getEventClassificationTagging().getLowlevelCategory());
            data.put("eventType", eventClassification.getEventClassificationTagging().getEventType());
            data.put("framework", eventClassification.getFrameworkMapping());
            data.put("isClassified", true);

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
    public ResponseDTO getClassificationResult(ClassificationResultDTO resultDTO) {

        NodeConfigurationDataEntity nodeConfig = nodeConfigurationRepository.findByNodeIdAndPipelineId(resultDTO.getNodeId(), resultDTO.getPipelineId())
                .orElseThrow(() -> new CatsCustomException(
                        new IllegalArgumentException(CatExceptionMessageEnum.NODE_NOT_FOUND.getMessage()),
                        CatExceptionMessageEnum.NODE_NOT_FOUND.getErrorCode(),
                        "data.not.present"
                ));
        Map<String, Object> response = new HashMap<>();
        List<Map<String, Object>> previewMessages = new ArrayList<>();
        String sampleIndexName = nodeConfig.getSampleIndexName();

        SearchRequest searchRequest = new SearchRequest(sampleIndexName);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        if (resultDTO.getSearchAfterKey() != null && !resultDTO.getSearchAfterKey().isEmpty()) {
            sourceBuilder.searchAfter(new Object[]{resultDTO.getSearchAfterKey()});
        }

        QueryBuilder schemaQuery = QueryBuilders.termQuery("schemaName", resultDTO.getSchemaName());
        BoolQueryBuilder combinedQuery = QueryBuilders.boolQuery();
        combinedQuery.must(schemaQuery);
        if (!"all".equals(resultDTO.getClassificationLevel())) {
            QueryBuilder classifiedQuery = QueryBuilders.termQuery("isClassified", resultDTO.isClassified());
            combinedQuery.must(classifiedQuery);
        }
        sourceBuilder.query(combinedQuery);

        sourceBuilder.sort("timestamp", SortOrder.DESC);
        sourceBuilder.size(10);
        searchRequest.source(sourceBuilder);

        try {
            SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            SearchHit[] hits = searchResponse.getHits().getHits();

            Stream.of(hits).forEach(hit -> {
                Map<String, Object> updatedMap = hit.getSourceAsMap();
                updatedMap.remove("isClassified");
                previewMessages.add(updatedMap);
            });
            if (hits.length > 0) {
                SearchHit lastHit = hits[hits.length - 1];
                Object[] sortValues = lastHit.getSortValues();
                if (sortValues.length > 0) response.put(Constants.SEARCH_AFTER_KEY, sortValues[0].toString());
            } else response.put(Constants.SEARCH_AFTER_KEY, null);
            response.put("percentage", calculatePercentage(sampleIndexName));
        } catch (Exception e) {
            throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "retrieve.error.mssg");
        }
        response.put("classification_result", previewMessages);
        return new ResponseDTO(true, response, null);
    }

    private Map<String, Object> calculatePercentage(String sampleIndexName) throws IOException {
        SearchRequest searchRequest = new SearchRequest(sampleIndexName);

        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.size(0);

        TermsAggregationBuilder aggregation = AggregationBuilders
                .terms("classified_counts")
                .field("isClassified");

        searchSourceBuilder.aggregation(aggregation);
        searchRequest.source(searchSourceBuilder);

        SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        Terms classifiedCounts = searchResponse.getAggregations().get("classified_counts");

        long totalCount = 0;
        long trueCount = 0;
        long falseCount = 0;

        for (Terms.Bucket bucket : classifiedCounts.getBuckets()) {
            totalCount += bucket.getDocCount();

            if ("true".equals(bucket.getKeyAsString())) {
                trueCount = bucket.getDocCount();
            } else if ("false".equals(bucket.getKeyAsString())) {
                falseCount = bucket.getDocCount();
            }
        }
        int truePercentage = totalCount > 0 ? (int)((trueCount * 100) / totalCount): 0;
        int falsePercentage = totalCount > 0 ? (int)((falseCount * 100) / totalCount) : 0;
        Map<String, Object> response = new HashMap<>();
        response.put("classified", truePercentage);
        response.put("unclassified", falsePercentage);
        return response;
    }

	@Override
	public ResponseDTO saveClassification(ClassificationV2DTO classificationV2DTO) {
		ClassificationV2Entity classificationV2Entity = new ClassificationV2Entity();
		NodeConfigurationDataEntity nodeConfigData = nodeConfigurationRepository.findByNodeIdAndPipelineId(classificationV2DTO.getNodeId(), classificationV2DTO.getPipeleineId()).orElseThrow(() -> new CatsCustomException(
                new IllegalArgumentException(CatExceptionMessageEnum.NODE_NOT_FOUND.getMessage()),
                CatExceptionMessageEnum.NODE_NOT_FOUND.getErrorCode(),
                "data.not.present"
        ));
		Optional<ClassificationV2Entity> existingClassification = classificationV2Repository.findByNodeIdAndPipeleineId(classificationV2DTO.getNodeId(),classificationV2DTO.getPipeleineId());
		if(existingClassification.isPresent()) classificationV2Entity = existingClassification.get();
		
		classificationV2Entity.setNodeId(classificationV2DTO.getNodeId());
		classificationV2Entity.setPipeleineId(classificationV2DTO.getPipeleineId());
		classificationV2Entity.setPreviousNodeId(classificationV2DTO.getPreviousNodeId());
		classificationV2Entity.setSelectedSchemas(classificationV2DTO.getSelectedSchemas().stream().map(schema -> mapper.map(schema, Schema.class)).toList());
		classificationV2Entity = classificationV2Repository.save(classificationV2Entity);
		nodeConfigData.setClassificationV2Entity(classificationV2Entity);
		
		nodeConfigurationRepository.save(nodeConfigData);
        createElastiIndices(List.of(IndicesEnum.ALERTS.getValue(), IndicesEnum.EVENTS.getValue(), IndicesEnum.EVENT_GRP.getValue()));
		return new ResponseDTO(true, "classification has been saved successfully.", null);
	}

    public boolean createElastiIndices(List<String> indices){
        if (masterSchemaRepository.findByFriendlyNameIn(indices).isEmpty()) {
            indices.forEach(schemaName ->{
            String indexName = Constants.MASTER_SCHEMA_PREFIX.toLowerCase() + schemaName.toLowerCase() + Constants.DASH;
            indexName = sequenceGeneratorConfig.generateId(Constants.ELASTIC_SEQUENCE, Constants.MASTER_SCHEMA_SEQ,
                    indexName, true) + Constants.MASTER_SCHEMA_SUFFIX;
                RetentionPolicyDTO retentionPolicyDTO = new RetentionPolicyDTO();
                retentionPolicyDTO.setWarehouseIndex(true);
            boolean isCreated = ElasticIndexUtil.checkAndCreateIndex(indexName.toLowerCase(), schemaName.toLowerCase(),retentionPolicyDTO);
            if (isCreated) {
                MasterSchemaEntity masterSchemaEntity = new MasterSchemaEntity();
                masterSchemaEntity.setIndexName(indexName.toUpperCase());
                masterSchemaEntity.setIndexPrefix(Constants.MASTER_SCHEMA_PREFIX);
                masterSchemaEntity.setShards(Constants.SHARDS);
                masterSchemaEntity.setReplicas(Constants.REPLICAS);
                masterSchemaEntity.setRefreshInterval(Constants.REFRESH_INTERVAL);
                masterSchemaEntity.setMaxSegments(Constants.MAXSEGMENTS);
                masterSchemaEntity.setFriendlyName(schemaName);

                masterSchemaRepository.save(masterSchemaEntity);
            }
        });
            return true;
        }


        return false;
    }
}
