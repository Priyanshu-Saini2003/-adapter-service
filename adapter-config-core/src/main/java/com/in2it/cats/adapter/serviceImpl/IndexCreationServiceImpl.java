package com.in2it.cats.adapter.serviceImpl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.in2it.cats.adapter.util.CryptoUtil;
import lombok.RequiredArgsConstructor;
import net.minidev.json.JSONObject;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.lucene.search.TotalHits;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.in2it.cats.adapter.config.LocatDateAndTimeUtils;
import com.in2it.cats.adapter.config.SequenceGeneratorConfig;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.IndexDocumentsResponse;
import com.in2it.cats.adapter.dto.IndicesDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.RetentionPolicyDTO;
import com.in2it.cats.adapter.dto.WarehouseIndexDTO;
import com.in2it.cats.adapter.entity.Indices;
import com.in2it.cats.adapter.entity.MappingOfIndexEntity;
import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;
import com.in2it.cats.adapter.entity.WarehouseIndexSetEntity;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.repo.MappingOfIndexRepository;
//import com.in2it.cats.adapter.repo.IndexMetaDataRepository;
import com.in2it.cats.adapter.repo.NodeConfigurationRepository;
import com.in2it.cats.adapter.repo.WarehouseIndexSetRepository;
import com.in2it.cats.adapter.service.IndexCreationService;
import com.in2it.cats.adapter.service.StreamCreationService;
import com.in2it.cats.adapter.service.ThrowingConsumer;
import com.in2it.cats.adapter.util.ElasticIndexUtil;

@Service
@RequiredArgsConstructor
public class IndexCreationServiceImpl implements IndexCreationService {

    public static final Logger logger = LogManager.getLogger(DataSourceServiceImpl.class);


    private final RestHighLevelClient clientHighLevelClient;

    private final WarehouseIndexSetRepository warehouseIndexSetRepository;

    private final SequenceGeneratorConfig sequenceGeneratorConfig;

    private final StreamCreationService streamCreationService;

    private final NodeConfigurationRepository nodeConfiguragtioConfigurationRepository;

    private final MongoTemplate mongoTemplate;

    private final MappingOfIndexRepository mappingOfIndexRepository;

    private final CryptoUtil cryptoUtil;


    /*
     * This method will take index name and list of topic as parameter and create
     * new index, return message and indexMetaDataInfo
     */
    @Override
    public Map<String, Object> createIndex(String indexId, String connectionID, String chunkType, String friendlyName, RetentionPolicyDTO retentionPolicyDTO) {
        String index = indexId.toLowerCase();
        String prefix = "I-";
        String indexName = prefix.toLowerCase() + index;
        streamCreationService.createStreams(connectionID, friendlyName, chunkType);
        Map<String, Object> responseMap = new HashMap<>();
        boolean indexResponse = ElasticIndexUtil.checkAndCreateIndex(indexName, friendlyName.toLowerCase(), retentionPolicyDTO);

        if (indexResponse) {
                WarehouseIndexSetEntity warehouseIndexSet = populateWarehouseIndexSet(indexName.toUpperCase(), friendlyName);
                warehouseIndexSet.setConnection_id(connectionID);
                WarehouseIndexSetEntity warehouseIndexSavedInfo = warehouseIndexSetRepository.save(warehouseIndexSet);
                populateResponseMap(responseMap, warehouseIndexSavedInfo.getId(), indexName.toUpperCase(),
                        "Index(s) Created Successfully!",
                        "Your data is now organized and ready for action. The index has been created successfully,");
        } else {
            Optional<MappingOfIndexEntity> mappingEntity = mappingOfIndexRepository.findByConnectionId(connectionID);
            if (mappingEntity.isPresent() ) {
                WarehouseIndexSetEntity warehouseIndexSet = warehouseIndexSetRepository.findByAliasInIndicesList(friendlyName);
                populateResponseMap(responseMap, warehouseIndexSet.getId(), indexName.toUpperCase(),
                        "Existing index(s) updated or recreated successfully.",
                        "Existing index metadata has been updated for connection ID: " + connectionID);

            } else {
                populateResponseMap(responseMap, null, null, "No mapping found to update.", "Index creation failed, and no mapping was available to attempt update.");
            }
        }
        return responseMap;
    }


    private WarehouseIndexSetEntity populateWarehouseIndexSet(String indexName, String friendlyName) {
        WarehouseIndexSetEntity warehouseIndexSet = new WarehouseIndexSetEntity();
        Indices indices = new Indices();
        indices.setIndexName(indexName);
        indices.setAlias(friendlyName);
        warehouseIndexSet.setIndicesList(Arrays.asList(indices));
        populateWarehouseIndexSetFields(warehouseIndexSet);
        return warehouseIndexSet;
    }


    private void populateWarehouseIndexSetFields(WarehouseIndexSetEntity warehouseIndexSet) {
        warehouseIndexSet.setShards(Constants.SHARDS);
        warehouseIndexSet.setReplicas(Constants.REPLICAS);
        warehouseIndexSet.setRefresh_interval(Constants.REFRESH_INTERVAL);
        warehouseIndexSet.setMaxSegments(Constants.MAXSEGMENTS);
        warehouseIndexSet.setCreatedAt(LocalDateTime.now());
    }

    private void populateResponseMap(Map<String, Object> responseMap, String indexId, String indexName, String message, String description) {
            responseMap.put(Constants.INDEX_ID_FOR_INDEX, indexId);
            responseMap.put(Constants.DATALAKE_INDEX_ID_FOR_INDEX, indexName);
            responseMap.put(Constants.MESSAGE_FOR_INDEX, message);
            responseMap.put(Constants.DESCRIPTION_FOR_INDEX, description);
    }


    /**
     * This method take index name and return data present in that index.
     */
    @Override
    public HashMap<String, Object> getAllDataByIndexName(String indexName, int page, int size) {
        indexName = indexName.toLowerCase();
        List<JsonNode> jsonNodeList = new ArrayList<JsonNode>();
        ObjectMapper mapper = new ObjectMapper();
        SearchRequest searchRequest = new SearchRequest();
        searchRequest.indices(indexName);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        int offset = page * size;
        sourceBuilder.from(offset);
        sourceBuilder.size(size);
        sourceBuilder.sort("timestamp", SortOrder.DESC);
        searchRequest.source(sourceBuilder);
        SearchResponse searchResponse = null;
        try {
            searchResponse = clientHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (Exception e) {
            HashMap<String, Object> res = new HashMap<String, Object>();
            res.put("total_count", 0);
            res.put("rows", new ArrayList<>());
            return res;
        }
        IndexDocumentsResponse indexDocumentsResponse = extractUserResponse(searchResponse);
        indexDocumentsResponse.getDocuments().forEach(throwingConsumerWrapper(doc -> {
            JsonNode node = mapper.readTree(doc);

            String timestamp = node.get("timestamp").asText();
            String formattedTimestamp = LocatDateAndTimeUtils.localDateAndTime_5(timestamp);

            ((ObjectNode) node).put("timestamp", formattedTimestamp);
            jsonNodeList.add(node);
        }));

        HashMap<String, Object> res = new HashMap<String, Object>();
        res.put("total_count", indexDocumentsResponse.getTotalRecords());
        res.put("rows", jsonNodeList);

        return res;
    }

    private IndexDocumentsResponse extractUserResponse(SearchResponse searchResponse) {
        IndexDocumentsResponse response = new IndexDocumentsResponse();
        long totalHits=0;
        if(searchResponse.getHits()!=null){
            TotalHits hit=searchResponse.getHits().getTotalHits();
            if(hit!=null)
                totalHits=hit.value;
        }
        response.setTotalRecords(totalHits);
        SearchHit[] searchHitsArray = searchResponse.getHits().getHits();
        List<String> documents = new ArrayList<>();
        for (SearchHit hit : searchHitsArray) {
            String source = hit.getSourceAsString();
            try {
            ObjectMapper mapper = new ObjectMapper();
            Map<String, Object> docMap = mapper.readValue(source, Map.class);

            Set<String> decryptKeys = Set.of("message");
            Map<String, Object> docMapModified = cryptoUtil.decryptFields(docMap, decryptKeys);


                source = mapper.writeValueAsString(docMapModified);
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }

            documents.add(source);
        }
        response.setDocuments(documents);
        return response;
    }

    static <T> Consumer<T> throwingConsumerWrapper(ThrowingConsumer<T, Exception> throwingConsumer) {
        return i -> {
            try {
                throwingConsumer.accept(i);
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        };
    }

    /*
     * This method use to create index for warehouse .
     *
     * @Param take connection id to create warehouse index
     */

    @Override
    public Map<String, Object> warehouseCreateIndex(WarehouseIndexDTO warehouseIndexDTO) {
        ResponseDTO responseDTO = isFriendlyNameExistsInWarehouse(warehouseIndexDTO.getFriendlyName(),warehouseIndexDTO.getConnectionId());
        boolean isPresent = (boolean)responseDTO.getData();
        if(isPresent)
            throw new CatsCustomException(new IllegalArgumentException(Constants.FRIENDLY_NAME_ALREADY_EXISTS),
                    HttpStatus.BAD_REQUEST.toString(), "friendly.name.already.exists");

        if ( warehouseIndexDTO.getNodeId().equalsIgnoreCase(warehouseIndexDTO.getPreviousNodeId())) {
            throw new CatsCustomException(new IllegalArgumentException(Constants.NODEID_PREVIOUS_NODEID_DIFF),
                    HttpStatus.BAD_REQUEST.toString(), "data.does.not.exist");
        }

        WarehouseIndexSetEntity wareHouseIsPersent = warehouseIndexSetRepository.findByPipelineId(warehouseIndexDTO.getPipelineId());
        if(wareHouseIsPersent!=null) {
            Map<String, Object> responseMap = new HashMap<>();
            responseMap.put(Constants.INDEX_ID_FOR_INDEX, wareHouseIsPersent.getId());
            responseMap.put(Constants.DATALAKE_INDEX_ID_FOR_INDEX, wareHouseIsPersent.getIndicesList());
            responseMap.put(Constants.MESSAGE_FOR_INDEX, "Index(s) Created Successfully!");
            responseMap.put(Constants.DESCRIPTION_FOR_INDEX,
                    "Your data is now organized and ready for action. The index has been created successfully,");
            return responseMap;
        }
        String indexName = null;
        List<Indices> indexList=new ArrayList<>();
        String prefix = "DW-";
        if (warehouseIndexDTO.getIndices() == null||warehouseIndexDTO.getIndices().isEmpty()) {
            indexName = createIndexForWarehouse(warehouseIndexDTO.getConnectionId(), warehouseIndexDTO.getFriendlyName());
            Indices waIndices=new Indices();
            waIndices.setIndexName(indexName.toUpperCase());
            waIndices.setAlias(warehouseIndexDTO.getFriendlyName());
            waIndices.setCustom(warehouseIndexDTO.getFriendlyName().endsWith("_CS"));
            indexList.add(waIndices);
        } else {
            for(IndicesDTO dto:warehouseIndexDTO.getIndices()){
                Indices indices=new Indices();
                indices.setCustom(dto.isCustom());
                indices.setIndexName(dto.getIndexName());
                indices.setProcessDataInsert(dto.isProcessDataInsert());
                indices.setAlias(dto.getSchemaName());
                indexList.add(indices);
            }
        }

        WarehouseIndexSetEntity indexMetadata = new WarehouseIndexSetEntity();
        indexMetadata.setIndicesList(indexList);
        indexMetadata.setPipelineId(warehouseIndexDTO.getPipelineId());
        indexMetadata.setShards(Constants.SHARDS);
        indexMetadata.setReplicas(Constants.REPLICAS);
        indexMetadata.setRefresh_interval(Constants.REFRESH_INTERVAL);
        indexMetadata.setMaxSegments(Constants.MAXSEGMENTS);
        indexMetadata.setPipelineId(warehouseIndexDTO.getPipelineId());
        indexMetadata.setWarehouseId(warehouseIndexDTO.getWarehouseId());
        indexMetadata.setNodeId(warehouseIndexDTO.getNodeId());

        WarehouseIndexSetEntity saveIndex = warehouseIndexSetRepository.save(indexMetadata);
        Optional<NodeConfigurationDataEntity> existingNode = nodeConfiguragtioConfigurationRepository.findByNodeId(warehouseIndexDTO.getNodeId());
        NodeConfigurationDataEntity nodeConfigurationData = new NodeConfigurationDataEntity();
        if(existingNode.isPresent()){
            nodeConfigurationData = existingNode.get();
        }
        nodeConfigurationData.setWarehouseIndexSetEntity(saveIndex);
        nodeConfigurationData.setPipelineId(warehouseIndexDTO.getPipelineId());
        nodeConfigurationData.setNodeId(warehouseIndexDTO.getNodeId());
        nodeConfigurationData.setPreviousNodeId(warehouseIndexDTO.getPreviousNodeId());
        nodeConfigurationData.setAction(Constants.WAREHOUSE_ACTION);
        nodeConfiguragtioConfigurationRepository.save(nodeConfigurationData);


        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put(Constants.INDEX_ID_FOR_INDEX, saveIndex.getId());
        responseMap.put(Constants.DATALAKE_INDEX_ID_FOR_INDEX, indexName!=null?indexName.toUpperCase():indexList);
        responseMap.put(Constants.MESSAGE_FOR_INDEX, "Index(s) Created Successfully!");
        responseMap.put(Constants.DESCRIPTION_FOR_INDEX,
                "Your data is now organized and ready for action. The index has been created successfully,");
        responseMap.put(Constants.USER_FRIENDLY_INDEX_NAME, warehouseIndexDTO.getFriendlyName());
        return responseMap;
    }

    private String createIndexForWarehouse(String connectionId, String friendlyName) {

        String index = connectionId.toLowerCase();
        String prefix = "DW-";
        String indexName = prefix.toLowerCase() +index;
        indexName = sequenceGeneratorConfig.generateId(Constants.ELASTIC_SEQUENCE, connectionId, indexName, true);
        logger.info("index name : {}"+indexName);
        RetentionPolicyDTO retentionPolicyDTO = new RetentionPolicyDTO();
        retentionPolicyDTO.setWarehouseIndex(true);
        boolean indexResponse = ElasticIndexUtil.checkAndCreateIndex(indexName,friendlyName.toLowerCase(),retentionPolicyDTO);
        if (!indexResponse) {
            throw new CatsCustomException(new IllegalArgumentException(Constants.INDEX_NOT_CREATED),
                    HttpStatus.INTERNAL_SERVER_ERROR.toString(), "missing.request.file.msg");
        }

        return indexName;
    }

    /**
     * This service is mainly used to check that user-friendly-index-name is already exist or not for warehouse.
     *
     * @param alias
     * @return will return ResponseDTO and Data of ResponseDTO will contains boolean(true or false) value.
     */
    @Override
    public ResponseDTO isFriendlyNameExistsInWarehouse(String alias, String connectionId) {
        List<WarehouseIndexSetEntity> warehouseIndexSets = warehouseIndexSetRepository.findAll();

        // Check if alias exists in any WarehouseIndexSet's indicesList
        boolean aliasExists = warehouseIndexSets.stream()
                .map(WarehouseIndexSetEntity::getIndicesList)
                .filter(Objects::nonNull)
                .flatMap(List::stream)
                .anyMatch(indices -> alias.equals(indices.getAlias()));

        if (aliasExists) {
            return new ResponseDTO(true, true, null);
        }
        // Check in MappingOfIndex collection
        ResponseDTO response = isFriendlyNameExistsInMappingOfIndex(alias, connectionId);
        boolean isExistsInConnection = (boolean) response.getData();
        if (isExistsInConnection) {
            return new ResponseDTO(true, true, null);
        }

        return new ResponseDTO(true, false, null);
    }


    /**
     * This service is mainly used to check that user-friendly-index-name is already exist or not for mapping-of-index.
     *
     * @param friendlyName
     * @return will return ResponseDTO and Data of ResponseDTO will contains boolean(true or false) value.
     */
    @Override
    public ResponseDTO isFriendlyNameExistsInMappingOfIndex(String friendlyName, String connectionId) {
        if (friendlyName == null || friendlyName.trim().isEmpty()) {
            return new ResponseDTO(true, false, null);
        }

        // Query to match documents where any mappingDetails.friendlyName matches the given friendlyName
        Criteria criteria = Criteria.where("mapping_index_with_topics.friendlyName").is(friendlyName);

        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(criteria)
        );

        List<MappingOfIndexEntity> results = mongoTemplate.aggregate(aggregation, "mapping_of_index", MappingOfIndexEntity.class).getMappedResults();
        if (results.isEmpty()) {
            return new ResponseDTO(true, false, null);
        }
        for (MappingOfIndexEntity entity : results) {
            if (entity.getMappingIndexWithConnectionInfo() != null) {
                for (MappingOfIndexEntity.MappingIndexWithConnectionInfo item : entity.getMappingIndexWithConnectionInfo()) {
                    if (friendlyName.equals(item.getFriendlyName())) {
                        if (connectionId == null || connectionId.equals(entity.getConnectionId())) {

                            return new ResponseDTO(true, true, null);
                        } else {
                            return new ResponseDTO(true, false, null);
                        }
                    }
                }
            }
        }
        return new ResponseDTO(true, false, null);
    }

    public List<String> getAllFriendlyName(){
       return mappingOfIndexRepository.findAll().stream()
                .flatMap(mappingData -> mappingData.getMappingIndexWithConnectionInfo().stream()
                        .map(aliasName -> aliasName.getFriendlyName())
                        .filter(Objects::nonNull))
                .toList();
    }
    

    public List<String> findAllDataLakeCategory() {
    	return	 mappingOfIndexRepository.findAll().stream()
        .flatMap(mappingData -> mappingData.getMappingIndexWithConnectionInfo().stream())
        .flatMap(topicsInfo -> topicsInfo.getConnectionInfo().stream())
        .map(categorizationInfo -> categorizationInfo.getCategorization())
        .filter(Objects::nonNull)
        .toList();
    }
    
    public Map<String, Object> getChunkTypeAndDataChunk(String friendlyName){
    	
    	Optional<MappingOfIndexEntity> optionalMappingEntity = mappingOfIndexRepository.findByFriendlyNameInMappingIndexWithTopics(friendlyName);

    	Map<String, Object> result = optionalMappingEntity
    	    .map(mappingEntity -> {
    	        Set<String> uniqueChunkTypes = new HashSet<>();
    	        List<String> allTopics = new ArrayList<>();
    	        List<String> allCategorizations = new ArrayList<>();

    	        for (var mappingIndex : mappingEntity.getMappingIndexWithConnectionInfo()) {
    	            uniqueChunkTypes.add(mappingIndex.getChunkType());
    	            mappingIndex.getConnectionInfo().forEach(topicInfo -> {
    	            	
    	            	 String topic = topicInfo.getTopic();
    	                 if (topic != null && !topic.isEmpty()) {
    	                     allTopics.add(topic);
    	                 }
    	                allCategorizations.add(topicInfo.getCategorization());
    	            });
    	        }

    	        Map<String, Object> aggregatedResult = new HashMap<>();
    	        if (uniqueChunkTypes.size() == 1) {
    	            aggregatedResult.put("chunkType", uniqueChunkTypes.iterator().next());
    	        } else {
    	            aggregatedResult.put("chunkType", new ArrayList<>(uniqueChunkTypes));
    	        }
    	        aggregatedResult.put("dataChunk", allTopics);
    	        aggregatedResult.put("logCategory", allCategorizations);

    	        return aggregatedResult;
    	    })
    	    .orElse(Collections.emptyMap());
		return result;

    	
    }
}
