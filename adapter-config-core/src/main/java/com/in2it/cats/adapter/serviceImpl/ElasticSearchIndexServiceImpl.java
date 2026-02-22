package com.in2it.cats.adapter.serviceImpl;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.lucene.search.TotalHits;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.Request;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.Response;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.adapter.config.LocatDateAndTimeUtils;
import com.in2it.cats.adapter.constant.Constants;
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
import com.in2it.cats.adapter.service.ElasticSearchIndexService;
import com.in2it.cats.workstation.elastic.module.service.ParserService;

@Service
@RequiredArgsConstructor
public class ElasticSearchIndexServiceImpl implements ElasticSearchIndexService {

    public static final Logger logger = LogManager.getLogger(ElasticSearchIndexServiceImpl.class);

    private final RestHighLevelClient highLevelRestClient;

    private final DataLakeCategoryMasterRepository dataLakeCategoryMasterRepository;

    private final DataWarehouseMasterRepository dataWarehouseMasterRepository;

    private final WarehouseIndexSetRepository warehouseIndexSetRepository;

    private final MongoTemplate mongoTemplate;

    private final AdapterRepository adapterRepository;

    private final SourceConnectorRepo sourceConnectorRepository;

    private final ProtocolRepository protocolRepository;

    private final SubDomainRepository subDomainRepository;

    private final PipelineRepository pipelineRepository;

    private final ParserService parserService;


    @Override
    public Map<String, List<Map<String, Object>>> getLogIdInfo(String logId) {
        Map<String, Object> indexMaster = new HashMap<>();//to store indexMaster like dataLake and dataWarehouse
        List<DataLakeCategoryMaster> dataLakeList = dataLakeCategoryMasterRepository.findAll();
        DataLakeCategoryMaster dataLakeCategoryMaster = null;
        if (dataLakeList != null && !dataLakeList.isEmpty()) {
            dataLakeCategoryMaster = dataLakeList.get(0);
            indexMaster.put("dataLake", dataLakeCategoryMaster);
        }
        List<DataWarehouseMaster> dataWarehouseMasterList = dataWarehouseMasterRepository.findAll();
        DataWarehouseMaster dataWarehouseMaster = null;
        if (dataWarehouseMasterList != null && !dataWarehouseMasterList.isEmpty()) {
            dataWarehouseMaster = dataWarehouseMasterList.get(0);
            indexMaster.put("dataWarehouse", dataWarehouseMaster);
        }
        return getLogIdIndexName(logId, dataWarehouseMaster, dataLakeCategoryMaster);

    }

    private Map<String, List<Map<String, Object>>> getLogIdIndexName(String logId, DataWarehouseMaster dataWarehouseMaster, DataLakeCategoryMaster dataLakeCategoryMaster) {
        try {
            Map<String, List<Map<String, Object>>> overviewMap = new HashMap<>();
            SearchRequest searchRequest = new SearchRequest("*");
            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
            sourceBuilder.query(QueryBuilders.matchQuery(Constants.LOGID, logId));
            sourceBuilder.sort("timestamp", SortOrder.DESC);
            searchRequest.source(sourceBuilder);

            SearchResponse searchResponse = null;
            try {
                searchResponse = highLevelRestClient.search(searchRequest, RequestOptions.DEFAULT);
            } catch (IOException e) {
                throw new ElasticCustomException(e,HttpStatus.BAD_REQUEST.toString(), "connection.error");
            }

            SearchHit[] hits = searchResponse.getHits().getHits();
            Set<String> dataLakeIndexList = new HashSet<>();
            Set<String> dataWarehouseIndexList = new HashSet<>();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm:ss a");
            for (SearchHit hit : hits) {
                String indexName = hit.getIndex();

                Map<String, Object> data = hit.getSourceAsMap();

                if (indexName.startsWith("DW_")) {
                    dataWarehouseIndexList.add(hit.getIndex());
                    HashMap<String, Object> wareHouseMap = new HashMap<>();
                    wareHouseMap.put("title", dataWarehouseMaster.getTitle());
                    wareHouseMap.put("datLakeType", dataWarehouseMaster.getType());
                    wareHouseMap.put("category", dataWarehouseMaster.getCategory());
                    wareHouseMap.put("index", indexName);
                    wareHouseMap.put("icon", dataWarehouseMaster.getIcon());

                    //for view as table
                    String timestamp = data.get("timestamp").toString();
                    if (!timestamp.endsWith("Z")) {
                        timestamp = timestamp + "Z";
                    }
                    Instant instant = Instant.parse(timestamp);
                    LocalDateTime dateTime = LocalDateTime.ofInstant(instant, ZoneId.of("UTC"));
                    data.put("Date & Time", dateTime.format(formatter));
                    data.remove("timestamp");
                    wareHouseMap.put("viewAsTable", data);

                    if (overviewMap.get("dataWarehouse") != null) {
                        List<Map<String, Object>> dataWarehouseList = overviewMap.get("dataWarehouse");
                        dataWarehouseList.add(wareHouseMap);
                        overviewMap.put("dataWarehouse", dataWarehouseList);
                    } else {
                        List<Map<String, Object>> dataWarehouseList = new ArrayList<>();
                        dataWarehouseList.add(wareHouseMap);
                        overviewMap.put("dataWarehouse", dataWarehouseList);
                    }
                } else {
                    dataLakeIndexList.add(indexName);
                    HashMap<String, Object> dataLakeMap = new HashMap<>();
                    dataLakeMap.put("title", dataLakeCategoryMaster.getTitle());
                    dataLakeMap.put("datLakeType", dataLakeCategoryMaster.getType());
                    dataLakeMap.put("category", dataLakeCategoryMaster.getCategory());
                    dataLakeMap.put("index", indexName);
                    dataLakeMap.put("icon", dataLakeCategoryMaster.getIcon());
                    dataLakeMap.put("rawMessage", data.get("message").toString());

                    //for view as table
                    HashMap<String, Object> viewAsTable = new HashMap<>();
                    viewAsTable.put("Log Id", data.get("logid"));
                    viewAsTable.put("Message", data.get("message"));


                    String timestamp = data.get("timestamp").toString();
                    if (!timestamp.endsWith("Z")) {
                        timestamp = timestamp + "Z";
                    }
                    Instant instant = Instant.parse(timestamp);
                    LocalDateTime dateTime = LocalDateTime.ofInstant(instant, ZoneId.of("UTC"));
                    data.put("Date & Time", dateTime.format(formatter));
                    data.remove("timestamp");
                    dataLakeMap.put("viewAsTable", viewAsTable);


                    if (overviewMap.get("dataLake") != null) {
                        List<Map<String, Object>> dataLakeList = overviewMap.get("dataLake");
                        dataLakeList.add(dataLakeMap);
                        overviewMap.put("dataLake", dataLakeList);
                    } else {
                        List<Map<String, Object>> dataLakeList = new ArrayList<>();
                        dataLakeList.add(dataLakeMap);
                        overviewMap.put("dataLake", dataLakeList);
                    }
                }
            }
            dataLakeIndexList.addAll(dataWarehouseIndexList);
            Map<String, Object> indexSpace = getIndexSpace(dataLakeIndexList);//get index space of all indices

            return mapUtilisedSpace(indexSpace, overviewMap);
        } catch (Exception e) {
            throw new CatsCustomException(new IllegalArgumentException(Constants.CONNECTION_FAILED_TO_CONNECT_ELASTIC),
                    HttpStatus.BAD_REQUEST.toString(), "missing.request.file.msg");
        }
    }

    private Map<String, Object> getIndexSpace(Set<String> indexNameList) {
        try {
            String indexNames = getAllIndexNames(indexNameList);
            Request statsRequest = new Request(Constants.DATA_LAKE_ELASTIC_URL_TYPE_GET, "/" + indexNames + Constants.INDEX_STATS_URL);
            Response response = null;
            try {
                response = highLevelRestClient.getLowLevelClient().performRequest(statsRequest);
            } catch (IOException e) {
                throw new ElasticCustomException(e,HttpStatus.BAD_REQUEST.toString(), "connection.error");
            }
            String responseBody = new String(response.getEntity().getContent().readAllBytes());
            long totalDisk = 0;
            long usedDisk = 0;
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode rootNode = objectMapper.readTree(responseBody);

            Map<String, Object> indexSpaceMap = new HashMap<>();
            for (String indices : indexNameList) {
                JsonNode indexNode = rootNode.path("indices").path(indices);
                if (indexNode.isMissingNode()) {
                    indexSpaceMap.put(indices, 0);
                    continue;
                }

                totalDisk = indexNode.path("total").path("store").path("size_in_bytes").asLong();
                usedDisk = indexNode.path("primaries").path("store").path("size_in_bytes").asLong();

                if (totalDisk == 0) {
                    indexSpaceMap.put(indices, 0);
                } else {
                    double usedPercentage = ((double) usedDisk / totalDisk) * 100;
                    indexSpaceMap.put(indices, Math.round(usedPercentage));
                }
            }
            return indexSpaceMap;
        } catch (Exception e) {
            throw new CatsCustomException(new IllegalArgumentException(Constants.CONNECTION_FAILED_TO_CONNECT_ELASTIC),
                    HttpStatus.BAD_REQUEST.toString(), "missing.request.file.msg");
        }
    }

    private Map<String, List<Map<String, Object>>> mapUtilisedSpace(Map<String, Object> indexSpace, Map<String, List<Map<String, Object>>> overviewMap) {

        for (Map.Entry<String, List<Map<String, Object>>> entry : overviewMap.entrySet()) {
            for (Map<String, Object> indexInfo : entry.getValue()) {
                String indexName = (String) indexInfo.get("index");
                indexInfo.put("utilisedSpace", indexSpace.containsValue(indexSpace.get(indexName)) ? indexSpace.get(indexName) : 0);
            }
        }
        return overviewMap;
    }

    private String getAllIndexNames(Set<String> indexList) {
        StringBuffer indices = new StringBuffer();
        for (String index : indexList) {
            indices.append(index.toLowerCase() + ",");
        }
        if (indices.length() > 0) {
            indices.deleteCharAt(indices.length() - 1);
        }
        return indices.toString();
    }


    @Override
    public Map<String, Object> search(ElasticDTO elasticDTO) {
        Set<String> indexSet = new HashSet<>();
        indexSet.addAll(elasticDTO.getDateLakeIndexNames());
        indexSet.addAll(elasticDTO.getDateWarehouseIndexNames());
        String indices = getAllIndexNames(indexSet);
        String starTime = LocatDateAndTimeUtils.localDateAndTime_9(elasticDTO.getStartTime());
        String endTime = LocatDateAndTimeUtils.localDateAndTime_9(elasticDTO.getEndTime());

        Map<String, Object> response = new HashMap<>();
        response.put("total_count", 0);
        response.put("rows", List.of());

        if (!indices.isEmpty()) {
            SearchRequest searchRequest = new SearchRequest(indices);
            SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
            int offset = elasticDTO.getPage() * elasticDTO.getSize();
            searchSourceBuilder.from(offset);
            searchSourceBuilder.size(elasticDTO.getSize());
            searchSourceBuilder.sort("timestamp", SortOrder.DESC);
            if (elasticDTO.getSearchText() != null && !elasticDTO.getSearchText().isEmpty()) {
                BoolQueryBuilder boolQuery = QueryBuilders.boolQuery()
                        .must(QueryBuilders.wildcardQuery("message", "*" + (elasticDTO.getSearchText()) + "*"));
                boolQuery.must(QueryBuilders.rangeQuery("timestamp").from(starTime).to(endTime));
                searchSourceBuilder.query(boolQuery);
            } else if (elasticDTO.getFilters() != null && !elasticDTO.getFilters().isEmpty()) {
                QueryBuilder queryBuilder = buildQuery(elasticDTO, starTime, endTime);
                searchSourceBuilder.query(queryBuilder);
            } else {
                BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
                boolQuery.must(QueryBuilders.rangeQuery("timestamp").from(starTime).to(endTime));
                searchSourceBuilder.query(boolQuery);
            }
            searchRequest.source(searchSourceBuilder);
            SearchResponse searchResponse = null;
            logger.info("Search text : {}", searchRequest.toString());
            try {
                searchResponse = highLevelRestClient.search(searchRequest, RequestOptions.DEFAULT);
            } catch (Exception e) {
                throw new CatsCustomException(e, org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR.toString(), "validate.inputs");
            }
            long totalHits=0;
            if(searchResponse.getHits()!=null){
                TotalHits hit=searchResponse.getHits().getTotalHits();
                if(hit!=null)
                    totalHits=hit.value;
            }
            response.put("total_count", totalHits);
            Map<String, List<Map<String, Object>>> extractedResponse = extractDataFromSearchResponse(searchResponse);
            if (!extractedResponse.isEmpty()) {
                List<Map<String, Object>> docList = getIndexConnInfo(extractedResponse, elasticDTO);
                response.put("rows", docList);
            }
        }
        return response;
    }

    @Override
    public SearchSourceBuilder stringToQueryConvertor(String queryInString) {
    	String sqlinjectionpattern = "(?:--|;|/\\*|\\*/|\\bUNION\\b|\\bINSERT\\b|\\bUPDATE\\b|\\bDELETE\\b|\\bDROP\\b|\\s+1\\s*=\\s*1|[\\+\\-!(){}\\[\\]^\"~*?:\\\\/])";
    	Pattern pattern = Pattern.compile(
    			sqlinjectionpattern,
    		    Pattern.CASE_INSENSITIVE
    		);
     if(pattern.matcher(queryInString).find())
    	{
    		throw new CatsCustomException(
    	            new IllegalArgumentException("Sql Injection Detect"),
    	            HttpStatus.BAD_REQUEST.toString(),
    	            "sql.injection.detect");
    	}
    
        QueryBuilder queryBuilder = parserService.queryStringParser(queryInString);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        sourceBuilder.query(queryBuilder);
        return sourceBuilder;
    }


    private QueryBuilder buildQuery(ElasticDTO elasticDTO, String startTime, String endTime) {
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        boolQuery.must(QueryBuilders.rangeQuery("timestamp").from(startTime).to(endTime));

        if (elasticDTO.getFilters() != null) {
            for (ElasticSearchFilterGroupDTO group : elasticDTO.getFilters()) {
                QueryBuilder groupQuery = buildGroupQuery(group);
                applyLogicalOperator(boolQuery, group.getLogical(), groupQuery);
            }
        }
        return boolQuery;
    }

    private QueryBuilder buildGroupQuery(ElasticSearchFilterGroupDTO group) {
        BoolQueryBuilder groupQuery = QueryBuilders.boolQuery();

        if (group.getFilters() != null) {
            for (ElasticSearchFilterDTO filter : group.getFilters()) {
                QueryBuilder conditionQuery = buildConditionQuery(filter);
                applyLogicalOperator(groupQuery, group.getLogical(), conditionQuery);
            }
        }

        if (group.getGroups() != null) {
            for (ElasticSearchFilterGroupDTO subgroup : group.getGroups()) {
                QueryBuilder subgroupQuery = buildGroupQuery(subgroup);
                applyLogicalOperator(groupQuery, subgroup.getLogical(), subgroupQuery);
            }
        }
        return groupQuery;
    }

    private QueryBuilder buildConditionQuery(ElasticSearchFilterDTO filter) {
        String field = filter.getField();
        String value = filter.getValue();

        if (field.startsWith("contains:")) {
            return QueryBuilders.matchQuery(field.split(":")[1], value);
        } else if (field.startsWith("equals:")) {
            return QueryBuilders.termQuery(field.split(":")[1], value);
        } else if (field.startsWith("not_contains:")) {
            return QueryBuilders.matchQuery(field.split(":")[1], value);
        } else if (field.startsWith("not_equals:")) {
            return QueryBuilders.termQuery(field.split(":")[1], value);
        } else if (field.startsWith("exists:")) {
            return QueryBuilders.existsQuery(field.split(":")[1]);
        } else {
            return QueryBuilders.matchQuery(field, value);
        }
    }

    private void applyLogicalOperator(BoolQueryBuilder boolQuery, LogicalEnum logical, QueryBuilder query) {
        switch (logical) {
            case AND:
                boolQuery.must(query);
                break;
            case OR:
                boolQuery.should(query);
                break;
            case NOT:
                boolQuery.mustNot(query);
                break;
        }
    }

    public Map<String, List<Map<String, Object>>> extractDataFromSearchResponse(SearchResponse searchResponse) {
        Map<String, List<Map<String, Object>>> indexDocumentsResponse = extractUserResponse(searchResponse);
        return indexDocumentsResponse;
    }

    private Map<String, List<Map<String, Object>>> extractUserResponse(SearchResponse searchResponse) {
        Map<String, List<Map<String, Object>>> indexDocumentsResponse = new HashMap<>();
        SearchHit[] searchHitsArray = searchResponse.getHits().getHits();
        List<Map<String, Object>> dataLakeIndexList = new ArrayList<>();
        List<Map<String, Object>> dataWareHouseIndexList = new ArrayList<>();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm:ss a");

        for (SearchHit hit : searchHitsArray) {
            Map<String, Object> hitMap = hit.getSourceAsMap();
            HashMap<String, Object> docMap = new HashMap<>();
            docMap.put("logId", hitMap.get("logid"));
            String indexName = hit.getIndex().toUpperCase();
            docMap.put("indexName", indexName);
            String timestamp = hitMap.get("timestamp").toString();
            if (!timestamp.endsWith("Z")) {
                timestamp = timestamp + "Z";
            }
            Instant instant = Instant.parse(timestamp);
            LocalDateTime dateTime = LocalDateTime.ofInstant(instant, ZoneId.of("UTC"));

            docMap.put("timestamp", dateTime.format(formatter));
            docMap.put("message", hitMap.get("message"));

            if (indexName.startsWith("DW_")) {
                dataWareHouseIndexList.add(docMap);
            } else {
                dataLakeIndexList.add(docMap);
            }
        }
        if (!dataWareHouseIndexList.isEmpty()) {
            indexDocumentsResponse.put("dataWarehouse", dataWareHouseIndexList);
        }
        if (!dataLakeIndexList.isEmpty()) {
            indexDocumentsResponse.put("dataLake", dataLakeIndexList);
        }
        return indexDocumentsResponse;
    }



    private List<Map<String, Object>> getIndexConnInfo(Map<String, List<Map<String, Object>>> extractedResponse, ElasticDTO elasticDTO) {
        List<MappingOfIndexEntity> mappingOfIndexEntityList = null;
        List<WarehouseIndexSetEntity> warehouseEntitylist = null;
        List<Map<String, Object>> finalList = new ArrayList<>();
        Map<String, String> connIndexMap = new HashMap<>();
        if (elasticDTO.getDateLakeIndexNames() != null && !elasticDTO.getDateLakeIndexNames().isEmpty()) {
            mappingOfIndexEntityList = findByMappingIndexesAndDataLakeId(new ArrayList<>(elasticDTO.getDateLakeIndexNames()), elasticDTO.getDataLake().stream().findFirst().orElse(null));
            if (mappingOfIndexEntityList != null && !mappingOfIndexEntityList.isEmpty()) {
                Set<String> connectionIdSet = new HashSet<>();
                for (MappingOfIndexEntity entity : mappingOfIndexEntityList) {
                    List<MappingOfIndexEntity.MappingIndexWithConnectionInfo> mappingList = entity.getMappingIndexWithConnectionInfo();
                    if (mappingList != null && !mappingList.isEmpty()) {
                        for (MappingOfIndexEntity.MappingIndexWithConnectionInfo mapping : mappingList) {
                            String indexName = mapping.getIndexName();
                            //String indexSetId = mapping.getIndexSetId();
                            if (indexName != null) {
                                connIndexMap.put(indexName, entity.getConnectionId());
                            }
                        }
                    }
                    connectionIdSet.add(entity.getConnectionId());
                }
                List<Map<String, Object>> dataList = getDataByConnectionId(extractedResponse, connIndexMap, connectionIdSet, "dataLake");
                finalList.addAll(dataList);
            }
        }
        connIndexMap.clear();
        if (elasticDTO.getDateWarehouseIndexNames() != null && !elasticDTO.getDateWarehouseIndexNames().isEmpty()) {
            warehouseEntitylist = findByDataWarehouseIndexesAndDataLakeId(
                    new ArrayList<>(elasticDTO.getDateWarehouseIndexNames()),
                    elasticDTO.getDataWarehouse().stream().findFirst().orElse(null)
            );
            if (warehouseEntitylist != null && !warehouseEntitylist.isEmpty()) {
                Set<String> pipelineIdSet = warehouseEntitylist.stream()
                        .map(WarehouseIndexSetEntity::getPipelineId)
                        .collect(Collectors.toSet());
                Map<String, List<Indices>> pipIndexMap = new HashMap<>();
                for (WarehouseIndexSetEntity warehouseIndexSet : warehouseEntitylist) {
                    pipIndexMap.put(warehouseIndexSet.getPipelineId(), warehouseIndexSet.getIndicesList());
                }
                List<PipelineEntity> pipelineEntityList = pipelineRepository.findAllByPipelineIdIn(pipelineIdSet);
                Map<String, String> pipConnIdMap = new HashMap<>();
                for (PipelineEntity pipelineEntity : pipelineEntityList) {
                    pipConnIdMap.put(pipelineEntity.getPipelineId(), pipelineEntity.getConnectionId());
                }
                for (Map.Entry<String, String> entry : pipConnIdMap.entrySet()) {
                    List<Indices> indicesList = pipIndexMap.get(entry.getKey());
                    if (indicesList != null && !indicesList.isEmpty()) {
                        for (Indices indices : indicesList) {
                            connIndexMap.put(indices.getIndexName(), entry.getValue());
                        }
                    }
                }
                Set<String> connectionIdSet = pipelineEntityList.stream().map(PipelineEntity::getConnectionId).collect(Collectors.toSet());
                List<Map<String, Object>> dataList = getDataByConnectionId(extractedResponse, connIndexMap, connectionIdSet, "dataWarehouse");
                finalList.addAll(dataList);
            }
        }
        return finalList;
    }


    private List<MappingOfIndexEntity> findByMappingIndexesAndDataLakeId(List<String> mappingIndexes, String mappedId) {
        Query query = new Query();
        query.addCriteria(Criteria.where("data_lake_id").is(mappedId));

        Criteria orCriteria = new Criteria().orOperator(
                mappingIndexes.stream()
                        .map(index -> Criteria.where("index_and_saved_index_mapping." + index).exists(true))
                        .toArray(Criteria[]::new)
        );
        query.addCriteria(orCriteria);

        List<MappingOfIndexEntity> mappingOfIndexEntityList = mongoTemplate.find(query, MappingOfIndexEntity.class);
        return mappingOfIndexEntityList;
    }

    private List<WarehouseIndexSetEntity> findByDataWarehouseIndexesAndDataLakeId(List<String> mappingIndexes, String mappedId) {
       List<WarehouseIndexSetEntity> dataWarehouselist = warehouseIndexSetRepository.findByWarehouseIdAndIndicesListIndexNameIn(mappedId, mappingIndexes);
        return dataWarehouselist;
    }

    //Method to get data on the basis of connectionId
    private List<Map<String, Object>> getDataByConnectionId(Map<String, List<Map<String, Object>>> extractedResponse, Map<String, String> connIndexMap, Set<String> connectionIds, String type) {
        List<SourceConnector> sourceConnectorList = null;
        List<TenantAdapterEntity> tenantAdapterEntityList = null;
        List<ProtocolEntity> protocolEntityList = null;
        List<SubDomainEntity> subDomainEntityList = null;
        sourceConnectorList = sourceConnectorRepository.findAllByConnectionIDIn(connectionIds);

        Map<String, String> connNameMap = new HashMap<>();
        Map<String, String> connProtocolMap = new HashMap<>();
        Map<String, String> connAdapterMap = new HashMap<>();
        Map<String, String> connSubDomainMap = new HashMap<>();

        Map<String, String> protocolInfoMap = new HashMap<>();
        Map<String, TenantAdapterEntity> adapterInfoMap = new HashMap<>();
        Map<String, String> subDomainInfoMap = new HashMap<>();

        Set<String> protocolIds = new HashSet<>();
        Set<String> subDomainIds = new HashSet<>();
        Set<String> adapterIds = new HashSet<>();

        List<Map<String, Object>> updatedMapList = new ArrayList<>();
        if (sourceConnectorList != null && !sourceConnectorList.isEmpty()) {
            for (SourceConnector source : sourceConnectorList) {
                String connectionId = source.getConnectionID();
                String protocolId = source.getProtocolId();
                String subDomainId = source.getSubDomainId();
                String adapterId = source.getAdapterId();

                connNameMap.put(connectionId, source.getConnectionName());
                connProtocolMap.put(connectionId, protocolId);
                connAdapterMap.put(connectionId, adapterId);
                connSubDomainMap.put(connectionId, subDomainId);

                protocolIds.add(protocolId);
                subDomainIds.add(subDomainId);
                adapterIds.add(adapterId);
            }
            subDomainEntityList = subDomainRepository.findAllByIdIn(subDomainIds);
            if (subDomainEntityList != null && !subDomainEntityList.isEmpty()) {
                subDomainEntityList.forEach(e -> {
                    subDomainInfoMap.put(e.getId(), e.getSubDomainName());
                });
            }
            protocolEntityList = protocolRepository.findAllByIdIn(protocolIds);
            if (protocolEntityList != null && !protocolEntityList.isEmpty()) {
                protocolEntityList.forEach(e -> {
                    protocolInfoMap.put(e.getId(), e.getProtocolName());
                });
            }
            tenantAdapterEntityList = adapterRepository.findAllByIdIn(adapterIds);
            if (tenantAdapterEntityList != null && !tenantAdapterEntityList.isEmpty()) {
                tenantAdapterEntityList.forEach(e -> {
                    adapterInfoMap.put(e.getId(), e);
                });
            }

            if (type.equals("dataLake")) {
                List<Map<String, Object>> data = extractedResponse.get("dataLake");
                List<Map<String, Object>> updatedList = updateExtractResponse(connIndexMap, connNameMap, connProtocolMap, connAdapterMap, connSubDomainMap, protocolInfoMap, adapterInfoMap, subDomainInfoMap, data);
                if (!updatedList.isEmpty()) {
                    updatedMapList.addAll(updatedList);
                }
            }

            if (type.equals("dataWarehouse")) {
                List<Map<String, Object>> data = extractedResponse.get("dataWarehouse");
                List<Map<String, Object>> updatedList = updateExtractResponse(connIndexMap, connNameMap, connProtocolMap, connAdapterMap, connSubDomainMap, protocolInfoMap, adapterInfoMap, subDomainInfoMap, data);
                if (!updatedList.isEmpty()) {
                    updatedMapList.addAll(updatedList);
                }
            }
        }
        return updatedMapList;
    }

    //Method to add extra information of index
    private List<Map<String, Object>> updateExtractResponse(Map<String, String> connIndexMap, Map<String, String> connNameMap, Map<String, String> connProtocolMap, Map<String, String> connAdapterMap, Map<String, String> connSubDomainMap, Map<String, String> protocolInfoMap, Map<String, TenantAdapterEntity> adapterInfoMap, Map<String, String> subDomainInfoMap, List<Map<String, Object>> data) {
        List<Map<String, Object>> updatedMapList = new ArrayList<>();
        for (Map<String, Object> docMap : data) {
            String indexName = docMap.get("indexName").toString();
            String connId = connIndexMap.get(indexName);//getting connId on the basis of index name
            if (connId != null && !connId.isEmpty()) {
                String protocolId = connProtocolMap.get(connId);//getting protocolId on the basis of connId
                String protocolName = protocolInfoMap.get(protocolId);//getting protocolName on the basis of protocolId
                docMap.put("protocol", protocolName);
                docMap.put("connId",connId);
                String adapterId = connAdapterMap.get(connId);//getting adapterId on the basis of connId
                TenantAdapterEntity tenantAdapterEntity = adapterInfoMap.get(adapterId);//getting adapterEntity on the basis of adapterId
                docMap.put("adapter_name", tenantAdapterEntity.getAdapterName());
                docMap.put("icon", tenantAdapterEntity.getIcon());

                String subDomainId = connSubDomainMap.get(connId);//getting subDomainId on the basis of connId
                String subDomainName = subDomainInfoMap.get(subDomainId);//getting subDomainName on the basis of connId
                docMap.put("subDomainName", subDomainName);

                String connectionName = connNameMap.get(connId);//getting connectionName on the basis of connId
                docMap.put("connection_name", connectionName);
                updatedMapList.add(docMap);
            }
        }
        return updatedMapList;
    }
}
