package com.in2it.cats.adapter.v2.serviceImpl;

import java.io.IOException;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.elasticsearch.action.admin.indices.alias.get.GetAliasesRequest;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.GetAliasesResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.core.CountRequest;
import org.elasticsearch.client.core.CountResponse;
import org.elasticsearch.cluster.metadata.AliasMetadata;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.FieldSortBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.ConnectedPipelineRequestDTO;
import com.in2it.cats.adapter.dto.ConnectedPipelineResponseDTO;
import com.in2it.cats.adapter.dto.ConnectionListDTO;
import com.in2it.cats.adapter.dto.ElasticMetricsDTO;
import com.in2it.cats.adapter.dto.PipelineStatusDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.SchemaDetailsResponseDTO;
import com.in2it.cats.adapter.dto.WarehoseSchemasResponseDTO;
import com.in2it.cats.adapter.dto.WarehouseSchemaRequestDTO;
import com.in2it.cats.adapter.entity.PipelineEntity;
import com.in2it.cats.adapter.entity.WarehouseIndexSetEntity;
import com.in2it.cats.adapter.enums.ConnectionStatusEnum;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.master.entity.ConnectionMasterStatus;
import com.in2it.cats.adapter.repo.ConnectorMasterStatusRepo;
import com.in2it.cats.adapter.repo.DataWarehouseMasterRepository;
import com.in2it.cats.adapter.repo.PipelineRepository;
import com.in2it.cats.adapter.repo.WarehouseIndexSetRepository;
import com.in2it.cats.adapter.service.DataLakeService;
import com.in2it.cats.adapter.serviceImpl.DataSourceServiceImpl;
import com.in2it.cats.adapter.util.ElasticIndexUtil;
import com.in2it.cats.adapter.v2.service.DataWarehouseService;

import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
@RequiredArgsConstructor
public class DataWarehouseServiceImpl implements DataWarehouseService {

    private final DataWarehouseMasterRepository dataWarehouseMasterRepository;

    private final MongoTemplate mongoTemplate;

    private final DataLakeService dataLakeService;

    private final RestHighLevelClient restHighLevelClient;

    private final WarehouseIndexSetRepository warehouseIndexSetRepository;

    private final PipelineRepository pipelineRepository;

    private final ConnectorMasterStatusRepo connectorMasterStatusRepo;

    private final DataSourceServiceImpl dataSourceServiceImpl ;

	@Override
	public ResponseDTO getDataWarehouseMetrics() {
		Map<String, Object> metrics = new HashMap<>();

		long totalWarehouseCount = getTotalWarehouseCount();
		long totalWarehouseSchemaCount = getTotalWarehouseSchemaCount();
		String utilizedStorage = getUtilizedStorage();

		Set<String> uniqueAliases = getUniqueAliases();
		String avgIngestionLatency = calculateAvgIngestionLatency(uniqueAliases);

		metrics.put("total_warehouses", totalWarehouseCount);
		metrics.put("total_schemas", totalWarehouseSchemaCount);
		metrics.put("storage_utilized", utilizedStorage);
		metrics.put("avg_ingestion_latency", avgIngestionLatency);

		return new ResponseDTO(true, metrics, null);

	}

	

    private long getTotalWarehouseCount() {
        return dataWarehouseMasterRepository.count();
    }

    private long getTotalWarehouseSchemaCount() {
        return getUniqueAliasCount();
    }

    private long getUniqueAliasCount() {
        try {
            Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.unwind("index_name"),
                Aggregation.group("index_name.alias"),
                Aggregation.group().count().as("uniqueAliasCount")
            );

            AggregationResults<Document> results = mongoTemplate.aggregate(
                aggregation, "warehouse_index_set", Document.class
            );

            Document result = results.getUniqueMappedResult();
            return result != null ? result.getInteger("uniqueAliasCount", 0) : 0;
        } catch (Exception e) {
        	log.debug("Error calculating ingestion rate: " + e.getMessage());
            return 0;
        }
    }

    private Set<String> getUniqueAliases() {
        try {
            Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.unwind("index_name"),
                Aggregation.group("index_name.alias")
            );

            AggregationResults<Document> results = mongoTemplate.aggregate(
                aggregation, "warehouse_index_set", Document.class
            );

            return results.getMappedResults().stream()
                .map(doc -> doc.getString("_id"))
                .collect(Collectors.toSet());
        } catch (Exception e) {
            return Collections.emptySet();
        }
    }

    private String getUtilizedStorage() {
        try {
            Map<String, Object> spaceMap = dataLakeService.getAvailableSpace();
            String usedSpaceStr = (String) spaceMap.get(Constants.DATA_LAKE_TOTAL_USED_SPACE);
            String availableSpaceStr = (String) spaceMap.get(Constants.DATA_LAKE_TOTAL_AVAILABLE_SPACE);

            double usedSpace = Double.parseDouble(usedSpaceStr.replace("GB", "").trim());
            double availableSpace = Double.parseDouble(availableSpaceStr.replace("GB", "").trim());
            double totalStorageCapacity = usedSpace + availableSpace;
            double storageUtilizedPercentage = (usedSpace / totalStorageCapacity) * 100;

            return String.format("%.2f %s", storageUtilizedPercentage, "GB");
        } catch (NumberFormatException | NullPointerException e) {
        	log.debug("Error parsing storage values: " + e.getMessage());
            return "0.00 GB";
        }
    }

    private long getTotalLogCountOfOneSecond(Set<String> indexAliases) {
        try {
            String[] indices = indexAliases.toArray(new String[0]);
            CountRequest countRequest = new CountRequest(indices);
            ZonedDateTime startTime = Instant.now().minusSeconds(1).atZone(ZoneOffset.UTC);
            ZonedDateTime endTime = Instant.now().atZone(ZoneOffset.UTC);

            countRequest.query(QueryBuilders.rangeQuery("timestamp")
                .gte(startTime.toInstant().toString())
                .lte(endTime.toInstant().toString())
            );

            CountResponse countResponse = restHighLevelClient.count(countRequest, RequestOptions.DEFAULT);
            return countResponse.getCount();
        } catch (IOException e) {
        	log.debug("Error retrieving total count: " + e.getMessage());
            return 0;
        }
    }

    private String calculateAvgIngestionLatency(Set<String> indexAliases){
        double totalWarehouseCount=getTotalWarehouseCount();
        return String.format("%.1f%s",(double) (getTotalLogCountOfOneSecond(indexAliases)/totalWarehouseCount), "s");
    }



	@Override
	public ResponseDTO getConnectedPipelines(ConnectedPipelineRequestDTO connectedPipelineRequestDTO, int page, int size) {
		HashMap<String, Object> response = new HashMap<>();
		Set<String> pipelineIds = getPipelineIds(connectedPipelineRequestDTO.getWarehouseId(),connectedPipelineRequestDTO.getPipelineId());
		Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, Constants.UPDATED_DATE));
		Page<PipelineEntity> pipelinesPage = pipelineRepository.findAllByPipelineIdIn(pipelineIds, pageable);
		
		List<ConnectedPipelineResponseDTO> responseDtos = prepareConnectedPipelineResponse(pipelinesPage.getContent());
		response.put("pipelines", responseDtos);
		response.put(Constants.TOTAL_COUNT, pipelinesPage.getTotalElements());
		return new ResponseDTO(true, response, null);
	}
	
	
	
	
	private List<ConnectedPipelineResponseDTO> prepareConnectedPipelineResponse(List<PipelineEntity> pipelines) {
	    Map<String, String> statusIconMap = connectorMasterStatusRepo.findAll().stream()
	        .collect(Collectors.toMap(
	        		ConnectionMasterStatus::getName, 
	        		ConnectionMasterStatus::getIcon
	        ));
	    
	    return pipelines.stream()
	        .map(pipeline -> {
	            ConnectedPipelineResponseDTO responseDTO = new ConnectedPipelineResponseDTO();
	            responseDTO.setPipelineId(pipeline.getPipelineId());
	            responseDTO.setPipelineName(pipeline.getPipelineName());
	            
	            PipelineStatusDTO statusDTO = new PipelineStatusDTO();
	            statusDTO.setName(pipeline.getPipelineStatus());
	            statusDTO.setIcon(statusIconMap.get(pipeline.getPipelineStatus()));
	            responseDTO.setStatus(statusDTO);
	            
	            responseDTO.setVersionAndStage(pipeline.getVersionAndStage());
	            return responseDTO;
	        })
	        .toList();
	}



	public Set<String> getPipelineIds(String warehouseId, String pipelineId) {
	    Set<String> allPipelineIds = warehouseIndexSetRepository.findAllByWarehouseId(List.of(warehouseId))
	        .stream()
	        .map(WarehouseIndexSetEntity::getPipelineId)
	        .collect(Collectors.toSet());
	    
	    if (!StringUtils.hasText(pipelineId)) {
	        return allPipelineIds;
	    }
	    
	    return allPipelineIds.stream()
	        .filter(id -> id.toLowerCase().contains(pipelineId.toLowerCase()))
	        .collect(Collectors.toSet());
	}


	@Override
	public ResponseDTO getSchemasOfWarehouse(WarehouseSchemaRequestDTO requestDto, int page, int size) {
		HashMap<String, Object> response = new HashMap<>();

		String schemaName = requestDto.getSearchKey();
		Set<String> uniqueAliasesOfWareHouse = dataSourceServiceImpl.getUniqueAliasesOfWareHouse(requestDto.getWarehouseId());

		if (StringUtils.hasText(schemaName)) {
			uniqueAliasesOfWareHouse = uniqueAliasesOfWareHouse.stream()
					.filter(id -> id.toLowerCase().contains(schemaName.toLowerCase()))
					.collect(Collectors.toSet());
		}

		List<String> schemasList = new ArrayList<>(uniqueAliasesOfWareHouse);

		String[] schemasArray = schemasList.toArray(new String[0]);
		Map<String, String> indexSizes = ElasticIndexUtil.getIndexSizes(schemasArray);

		schemasList.sort((s1, s2) -> {
			long size1 = parseSizeInBytes(indexSizes.get(s1));
			long size2 = parseSizeInBytes(indexSizes.get(s2));
			return Long.compare(size2, size1); // Descending order
		});

		int totalSchemas = schemasList.size();
		int startIndex = page * size;
		int endIndex = Math.min(startIndex + size, totalSchemas);

		response.put("schemas", Collections.emptyList());
		response.put(Constants.TOTAL_COUNT, totalSchemas);

		if (startIndex >= totalSchemas) {
			return new ResponseDTO(true, response, null);
		}

		List<String> pagedSchemas = schemasList.subList(startIndex, endIndex);
		Map<String, String> aliasLatestTimestamps = getAliasLatestTimestamps(pagedSchemas);

		List<WarehoseSchemasResponseDTO> schemasResponse = pagedSchemas.stream().map(schema -> {
			WarehoseSchemasResponseDTO dto = new WarehoseSchemasResponseDTO();
			dto.setSchemaName(schema);
			dto.setStorage(indexSizes.get(schema));
			dto.setLastUpdated(aliasLatestTimestamps.get(schema));
			dto.setIndexes(totalSchemas);
			return dto;
		}).toList();

		response.put("schemas", schemasResponse);
		return new ResponseDTO(true, response, null);
	}

	private long parseSizeInBytes(String sizeStr) {
		if (sizeStr == null || sizeStr.isEmpty()) return 0;

		sizeStr = sizeStr.trim().toUpperCase(Locale.ROOT);
		try {
			if (sizeStr.endsWith("KB")) {
				return (long) (Double.parseDouble(sizeStr.replace("KB", "").trim()) * 1024);
			} else if (sizeStr.endsWith("MB")) {
				return (long) (Double.parseDouble(sizeStr.replace("MB", "").trim()) * 1024 * 1024);
			} else if (sizeStr.endsWith("GB")) {
				return (long) (Double.parseDouble(sizeStr.replace("GB", "").trim()) * 1024 * 1024 * 1024);
			} else if (sizeStr.endsWith("B")) {
				return (long) (Double.parseDouble(sizeStr.replace("B", "").trim()));
			}
		} catch (NumberFormatException e) {
			return 0;
		}

		return 0;
	}



	public Map<String, String> getAliasLatestTimestamps(List<String> aliasNames) {
	    if (aliasNames == null || aliasNames.isEmpty()) {
	        return Map.of();
	    }

	    try {
	        GetAliasesRequest aliasRequest = new GetAliasesRequest();
	        GetAliasesResponse aliasResponse = restHighLevelClient.indices().getAlias(aliasRequest, RequestOptions.DEFAULT);
	        Map<String, Set<AliasMetadata>> allAliases = aliasResponse.getAliases();

	        Map<String, String> aliasToIndexMap = allAliases.entrySet().stream()
	            .flatMap(entry -> entry.getValue().stream()
	                .filter(meta -> aliasNames.contains(meta.alias()) && 
	                               Boolean.TRUE.equals(meta.writeIndex()))
	                .map(meta -> Map.entry(meta.alias(), entry.getKey())))
	            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

	        if (aliasToIndexMap.isEmpty()) {
	            return Map.of();
	        }

	        String[] indices = aliasToIndexMap.values().toArray(new String[0]);
	        SearchRequest searchRequest = new SearchRequest(indices);
	        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

	        sourceBuilder.size(aliasToIndexMap.size());
	        sourceBuilder.sort(new FieldSortBuilder("timestamp").order(SortOrder.DESC));
	        sourceBuilder.query(QueryBuilders.existsQuery("timestamp"));
	        searchRequest.source(sourceBuilder);

	        SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

	        Map<String, String> result = new HashMap<>();
	        
	        for (SearchHit hit : response.getHits().getHits()) {
	            String indexName = hit.getIndex();
	            Object timestamp = hit.getSourceAsMap().get("timestamp");

	            aliasToIndexMap.entrySet().stream()
	                .filter(entry -> entry.getValue().equals(indexName))
	                .findFirst()
	                .ifPresent(entry -> {
	                    result.put(entry.getKey(), timestamp != null ? timestamp.toString() : null);
	                });
	        }

	        aliasToIndexMap.keySet().forEach(alias -> result.putIfAbsent(alias, null));

	        return result;

	    } catch (IOException e) {
	        throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "elasticsearch.error");
	    }
	}



	@Override
	public ResponseDTO getSchemaDetails(String warehouseId, String schemaName) {
		Set<String> uniqueAliasesOfWareHouse = dataSourceServiceImpl.getUniqueAliasesOfWareHouse(warehouseId);
		if (uniqueAliasesOfWareHouse.isEmpty() || !uniqueAliasesOfWareHouse.contains(schemaName))  throw new CatsCustomException(new IllegalArgumentException("Invalid schema name or warehouseID"), HttpStatus.BAD_REQUEST.toString(), "data.does.not.exist");
		SchemaDetailsResponseDTO response = new SchemaDetailsResponseDTO();
		ConnectionMasterStatus status = null;
		if (ElasticIndexUtil.checkElasticStatus())status = connectorMasterStatusRepo.findByName(ConnectionStatusEnum.ACTIVE.getValue());
		else connectorMasterStatusRepo.findByName(ConnectionStatusEnum.ERROR.getValue());
		ConnectionListDTO.Status schemaStatus = new ConnectionListDTO.Status();
		schemaStatus.setStatusIcon(status!=null?status.getIcon():"");
		schemaStatus.setStatusName(status!=null?status.getName():"");
		response.setTitle(schemaName);
		response.setStatus(schemaStatus);
		ElasticMetricsDTO schemaMetrics =(ElasticMetricsDTO) dataLakeService.calculateMetrics(schemaName).getData();
		
		response.setAvgLatency(schemaMetrics.getAverageLatency());
		response.setVelocity(schemaMetrics.getDataInFlowVelocity());

		 Map<String, String> indexSizes = ElasticIndexUtil.getIndexSizes(schemaName);
		 response.setUsedStorage(indexSizes.get(schemaName));
		return new ResponseDTO(true, response, null);
	}
	

}