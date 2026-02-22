package com.in2it.cats.adapter.serviceImpl;


import java.io.IOException;
import java.text.DecimalFormat;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import com.in2it.cats.adapter.constantData.DataLakeServiceConstants;
import com.in2it.cats.adapter.dto.*;
import com.in2it.cats.adapter.entity.MappingOfIndexEntity;
import com.in2it.cats.adapter.enums.CatExceptionMessageEnum;
import com.in2it.cats.adapter.repo.*;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.elasticsearch.action.admin.indices.alias.get.GetAliasesRequest;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.GetAliasesResponse;
import org.elasticsearch.client.Request;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.Response;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.cluster.metadata.AliasMetadata;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.FieldSortBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.master.entity.DataLakeCategoryMaster;
import com.in2it.cats.adapter.master.entity.DataLakeRetentionPolicyEntity;
import com.in2it.cats.adapter.entity.SourceConnector;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.exception.ElasticCustomException;
import com.in2it.cats.adapter.dto.DataLakeCategoryDTO;
import com.in2it.cats.adapter.dto.DataLakeRetentionPolicyResponseDTO;
import com.in2it.cats.adapter.dto.DataLakeTypeDTO;
import com.in2it.cats.adapter.dto.ElasticMetricsDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.entity.SourceConnector;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.exception.ElasticCustomException;
import com.in2it.cats.adapter.master.entity.DataLakeCategoryMaster;
import com.in2it.cats.adapter.master.entity.DataLakeRetentionPolicyEntity;
import com.in2it.cats.adapter.repo.ConnectorMasterStatusRepo;
import com.in2it.cats.adapter.repo.DataLakeCategoryMasterRepository;
import com.in2it.cats.adapter.repo.DataLakeRetentionPolicyRepository;
import com.in2it.cats.adapter.repo.SourceConnectorRepo;
import com.in2it.cats.adapter.service.DataLakeService;
import com.in2it.cats.adapter.util.ElasticIndexUtil;


@Service
@RequiredArgsConstructor
public class DataLakeServiceImpl implements DataLakeService {

    private static final Logger LOGGER = LogManager.getLogger(DataLakeServiceImpl.class);
    private final RestHighLevelClient restHighLevelClient;

    private final DataLakeCategoryMasterRepository dataLakeRepository;

    private  final IndexCreationServiceImpl indexCreationServiceImpl;

    private final ObjectMapper mapper;

    private final ConnectorMasterStatusRepo connectorMasterStatusRepo;

    private final SourceConnectorRepo connectorRepo;

    private final DataLakeRetentionPolicyRepository dataLakeRetentionPolicyRepository;

    private final MappingOfIndexRepository mappingOfIndexRepository;


    @Override
    public Map<String, Object> getAllDataLakes(String title, int pageNumber, int pageSize) {
        Pageable pageable = PageRequest.of(pageNumber, pageSize);

        Page<com.in2it.cats.adapter.master.entity.DataLakeCategoryMaster> dataLakePage;
        
        if (title == null || title.trim().isEmpty()) {
            dataLakePage = dataLakeRepository.findAll(pageable);
        } else {
            dataLakePage = dataLakeRepository.findByTitleContainingIgnoreCase(title, pageable);
        }

        Page<DataLakeCategoryDTO> dtoPage = dataLakePage.map(this::convertToDTO);

        Map<String, Object> result = new HashMap<>();
        result.put(Constants.DATA_LAKE_GET_ALL_DATA, dtoPage.getContent());
        result.put(Constants.DATA_LAKE_PAGINATION_TOTAL_PAGES, dtoPage.getTotalPages());
        result.put(Constants.DATA_LAKE_PAGINATION_TOTAL_ELEMENTS, dtoPage.getTotalElements());

        return result;
    }

    @Override
    public Map<String, Object> getAvailableSpace() {
        try {
            Request request = new Request(Constants.DATA_LAKE_ELASTIC_URL_TYPE_GET, Constants.DATA_LAKE_ELASTIC_FETCH_ALLOCATION_URL);
            Response response = null;
            try {
                response = restHighLevelClient.getLowLevelClient().performRequest(request);
            } catch (IOException e) {
                throw new ElasticCustomException(e,HttpStatus.BAD_REQUEST.toString(), DataLakeServiceConstants.CONNECTION_ERROR);
            }
            String responseBody = new String(response.getEntity().getContent().readAllBytes());
            ObjectMapper objectMapper = new ObjectMapper();
            List<Map<String, Object>> allocationData = objectMapper.readValue(responseBody, List.class);
            if (allocationData == null || allocationData.isEmpty()) {
                throw new CatsCustomException(new IllegalArgumentException(Constants.ALLOCATE_SPACE), HttpStatus.BAD_REQUEST.toString(), "data.does.not.exist");
            }
            double totalAvailableSpace = 0;
            double totalUsedSpace = 0;
            double totalNodes = 0;
            for(Map<String, Object> node : allocationData) {
                if (node == null || node.get(DataLakeServiceConstants.DISK_TOTAL) == null || node.get(DataLakeServiceConstants.DISK_USED) == null) {
                    break;
                }
                totalNodes+=1;
                double nodeTotalSpace = parseDiskSize((String) node.get(DataLakeServiceConstants.DISK_TOTAL));
                totalAvailableSpace += nodeTotalSpace;
                double nodeUsedSpace = parseDiskSize((String) node.get(DataLakeServiceConstants.DISK_USED));
                totalUsedSpace += nodeUsedSpace;

            }
            Double totalAvailableSpaceDigits = totalNodes == 0 ? 0 : totalAvailableSpace/totalNodes;
            Double totalUsedSpaceDigits = totalNodes == 0 ? 0 : totalUsedSpace/totalNodes;
            Double totalUsedPercentage = totalAvailableSpaceDigits==0 ? 0 : totalUsedSpaceDigits / totalAvailableSpaceDigits * 100;
            DecimalFormat df = new DecimalFormat(Constants.DATA_LAKE_DECIMAL_FORMAT);
            Map<String, Object> result = new HashMap<>();
            result.put(Constants.DATA_LAKE_TOTAL_AVAILABLE_SPACE, Double.parseDouble(df.format(totalAvailableSpaceDigits)) + " GB");
            result.put(Constants.DATA_LAKE_TOTAL_USED_SPACE, Double.parseDouble(df.format(totalUsedSpaceDigits)) + " GB");
            result.put(Constants.DATA_LAKE_TOTAL_USED_PERCENTAGE, Double.parseDouble(df.format(totalUsedPercentage)));
            return result;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private double parseDiskSize(String diskSize) {
        diskSize = diskSize.trim().toLowerCase();
        double size = 0;
        if (diskSize.endsWith(Constants.DATA_LAKE_DATA_TYPE_TB)) {
            size = Double.parseDouble(diskSize.replace(Constants.DATA_LAKE_DATA_TYPE_TB, "").trim())*1024;
        }
        else if (diskSize.endsWith(Constants.DATA_LAKE_DATA_TYPE_GB)) {
            size = Double.parseDouble(diskSize.replace(Constants.DATA_LAKE_DATA_TYPE_GB, "").trim());
        } else if (diskSize.endsWith(Constants.DATA_LAKE_DATA_TYPE_MB)) {
            size = Double.parseDouble(diskSize.replace(Constants.DATA_LAKE_DATA_TYPE_MB, "").trim()) / 1024;
        } else if (diskSize.endsWith(Constants.DATA_LAKE_DATA_TYPE_KB)) {
            size = Double.parseDouble(diskSize.replace(Constants.DATA_LAKE_DATA_TYPE_KB, "").trim()) / (1024 * 1024);
        } else if (diskSize.endsWith(Constants.DATA_LAKE_DATA_TYPE_B)) {
            size = Double.parseDouble(diskSize.replace(Constants.DATA_LAKE_DATA_TYPE_B, "").trim()) / (1024 * 1024 * 1024);
        }

        return size;
    }

    private DataLakeCategoryDTO convertToDTO(DataLakeCategoryMaster masterData) {
        DataLakeCategoryDTO dataLakeDto = new DataLakeCategoryDTO();
        BeanUtils.copyProperties(masterData, dataLakeDto);
        LOGGER.info("dataLakeDto = " + dataLakeDto);
        LOGGER.info("masterData = " + masterData);
        double spaceUsedPercentage = 0;
        try {
            LOGGER.info("responseBody");

            spaceUsedPercentage = getDiskSpaceLeftPercentage();
            LOGGER.info("responseBody");

        } catch (Exception e) {

        }
        DataLakeTypeDTO dataLakeTypeDTO = new DataLakeTypeDTO();
        dataLakeTypeDTO.setType(masterData.getType());
        dataLakeTypeDTO.setIcon(masterData.getIcon());
        dataLakeDto.setDataLakeType(dataLakeTypeDTO);
        dataLakeDto.setIndices(String.valueOf(indexCreationServiceImpl.getAllFriendlyName().size()));
        dataLakeDto.setSpaceUsed(String.valueOf(spaceUsedPercentage));
        dataLakeDto.setId(masterData.getId());
        // here we add new  data value
        
        dataLakeDto.setStatus(ElasticIndexUtil.checkElasticStatus() ? "Active" : "Error");
        dataLakeDto.setIcon( connectorMasterStatusRepo.findByName(ElasticIndexUtil.checkElasticStatus() ? "Active" : "Error").getIcon());
        dataLakeDto.setRetention(null);
        dataLakeDto.setDataCategories(indexCreationServiceImpl.findAllDataLakeCategory());
        dataLakeDto.setCompliance(null);
        try {
        	dataLakeDto.setTimeAgo(ingestionTimeAgo());
		} catch (Exception e) {
			LOGGER.error("failed to get last ingestion time  {}", e.getMessage());
			dataLakeDto.setTimeAgo(null);
		}
        
        LOGGER.info("dataLakeDto = " + dataLakeDto);
        return dataLakeDto;
    }

//    private int getTotalIndicesCount() throws IOException {
//        Request request = new Request(Constants.DATA_LAKE_ELASTIC_URL_TYPE_GET, Constants.DATA_LAKE_ELASTIC_FETCH_INDICES_URL);
//        Response response = null;
//        try {
//            response = restHighLevelClient.getLowLevelClient().performRequest(request);
//        } catch (IOException e) {
//            throw new ElasticCustomException(e,HttpStatus.BAD_REQUEST.toString(), "connection.error");
//        }
//        String responseBody = new String(response.getEntity().getContent().readAllBytes());
//        ObjectMapper objectMapper = new ObjectMapper();
//        List<Map<String, Object>> aliasList = objectMapper.readValue(responseBody, new TypeReference<List<Map<String, Object>>>() {});
//
//        Set<String> uniqueAliases = new HashSet<>();
//        for (Map<String, Object> aliasMap : aliasList) {
//            Object aliasObj = aliasMap.get("alias");
//            if (aliasObj != null) {
//                uniqueAliases.add(aliasObj.toString());
//            }
//        }
//        return uniqueAliases.size();
//    }

    public double getDiskSpaceLeftPercentage() throws IOException {
        Request request = new Request(Constants.DATA_LAKE_ELASTIC_URL_TYPE_GET, Constants.DATA_LAKE_ELASTIC_FETCH_ALLOCATION_URL);
        Response response = null;
        try {
            response = restHighLevelClient.getLowLevelClient().performRequest(request);
        } catch (IOException e) {
            throw new ElasticCustomException(e,HttpStatus.BAD_REQUEST.toString(), DataLakeServiceConstants.ELASTICSEARCH_ERROR);
        }
        String responseBody = new String(response.getEntity().getContent().readAllBytes());
        LOGGER.info("Connection success", responseBody);
        ObjectMapper objectMapper = new ObjectMapper();
        List<Map<String, Object>> allocationData = objectMapper.readValue(responseBody, List.class);
        LOGGER.info("allocation data " + allocationData);
        double totalDisk = 0;
        double usedDisk = 0;
        for (Map<String, Object> node : allocationData) {
            if (node.get("disk.total") == null || node.get("disk.used") == null) {
                LOGGER.info("node giving null value " + node + node.get("disk.total") + node.get("disk.used"));
                return 0.0;
            } else {
                LOGGER.info("success node {}" , node);
                usedDisk += parseDiskSize(node.get(Constants.DATA_LAKE_ELASTIC_DISK_USED).toString());
                LOGGER.info("success usedDisk = " + usedDisk + node.get(Constants.DATA_LAKE_ELASTIC_DISK_USED).toString());
                totalDisk += parseDiskSize(node.get(Constants.DATA_LAKE_ELASTIC_TOTAL_DISK_SPACE).toString());
                LOGGER.info("success totalDisk = " + totalDisk + node.get(Constants.DATA_LAKE_ELASTIC_TOTAL_DISK_SPACE).toString());
            }
        }
        double usedPercentage = (totalDisk == 0 ? 0 : usedDisk / totalDisk) * 100;
        DecimalFormat df = new DecimalFormat(Constants.DATA_LAKE_DECIMAL_FORMAT);
        LOGGER.info("success return value = " + Double.parseDouble(df.format(usedPercentage)));
        return Double.parseDouble(df.format(usedPercentage));
    }

    /**
     * These method is use to get average latency and velocity
     *
     * @param indexId
     * @return
     * @throws IOException
     */
    @Override
    public ResponseDTO calculateMetrics(String indexId) {
        String indexIdLowercase = indexId.toLowerCase();
        final long SECONDS_IN_AN_HOUR = 3600;
        ElasticMetricsDTO metricsDTO = new ElasticMetricsDTO();
		try {

		        Request aliasRequest = new Request("GET", "/_alias/" + indexIdLowercase);
		        Response aliasResponse = restHighLevelClient.getLowLevelClient().performRequest(aliasRequest);
		        JsonNode aliasData = mapper.readTree(aliasResponse.getEntity().getContent());

		        Iterator<String> fieldNames = aliasData.fieldNames();
		        if (!fieldNames.hasNext()) {
		            throw new RuntimeException("Alias not found: " + indexIdLowercase);
		        }
		        String actualIndexName = fieldNames.next();

		        Request request = new Request(Constants.DATA_LAKE_ELASTIC_URL_TYPE_GET, Constants.DATA_LAKE_COUNT_URL_PREFIX + actualIndexName + Constants.DATA_LAKE_COUNT_URL_JSON_FORMATER);
		        Response response = restHighLevelClient.getLowLevelClient().performRequest(request);
		      
		        JsonNode responseData = mapper.readTree(response.getEntity().getContent());
		        int docsCount = responseData.get(0).get("docs.count").asInt();
		        if (docsCount == 0) {
		            metricsDTO.setAverageLatency("0 ms");
		            metricsDTO.setDataInFlowVelocity("0 Mbps");
		            return new ResponseDTO(true, metricsDTO, null);
		        }
		        if (responseData.isEmpty() || !responseData.has(0)) {
		            throw new IOException("Invalid response data: no index information found for " + indexIdLowercase);
		        }
		        JsonNode indexInfo = responseData.get(0);
		        String storeSize = indexInfo.get(Constants.DATA_LAKE_STORE).asText();
		        long totalBytes = parseSizeToBytes(storeSize);
		        double dataFlowVelocityMbps = ((double) totalBytes * 8) / (SECONDS_IN_AN_HOUR * 1_000_000);
		        metricsDTO.setDataInFlowVelocity(String.format("%.2f Mbps", dataFlowVelocityMbps));

		        SearchRequest searchRequest = new SearchRequest(indexIdLowercase);
		        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder()
		                .query(QueryBuilders.matchAllQuery())
		                .size(10000);
		        searchRequest.source(searchSourceBuilder);
		        SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
		 
		        List<LocalDateTime> timestamps = new ArrayList<>();
		        for (SearchHit hit : searchResponse.getHits()) {
		            JsonNode source = mapper.convertValue(hit.getSourceAsMap(), JsonNode.class);

		            String timestampStr = source.get(Constants.TIME_STAMP).asText();
		            if (timestampStr != null && !timestampStr.isEmpty()) {
		                LocalDateTime timestamp = LocalDateTime.parse(timestampStr, DateTimeFormatter.ISO_DATE_TIME);
		                timestamps.add(timestamp);
		            }
		        }
		        if (timestamps.size() > 1) {
		            long totalLatencyInSeconds = 0;
		            for (int i = 1; i < timestamps.size(); i++) {
		                Duration duration = Duration.between(timestamps.get(i - 1), timestamps.get(i));
		                totalLatencyInSeconds += Math.abs(duration.getSeconds());
		            }
		            double averageLatencyInMillis = (totalLatencyInSeconds * 1000.0) / (timestamps.size() - 1);
		            metricsDTO.setAverageLatency(String.format("%.2f ms", averageLatencyInMillis));
		        } else {
		            metricsDTO.setAverageLatency("0 ms");
		        }

		        return new ResponseDTO(true, metricsDTO, null);
		} catch (Exception e) {
			throw new ElasticCustomException(e,HttpStatus.BAD_REQUEST.toString(), "connection.error");
		}
       
    }

    /**
     * This method is used to parse the size of elastic data, supporting "mb" (megabytes) and "mbps" (megabits per second).
     *
     * @param size the size string in "mb" or "mbps".
     * @return the size in bytes
     */
    private long parseSizeToBytes(String size) {
        size = size.toLowerCase();

        try {
            if (size.endsWith("gb")) {
                return (long) (Double.parseDouble(size.replace("gb", "").trim()) * 1024 * 1024 * 1024);
            } else if (size.endsWith("mb")) {
                return (long) (Double.parseDouble(size.replace("mb", "").trim()) * 1024 * 1024);
            } else if (size.endsWith("kb")) {
                return (long) (Double.parseDouble(size.replace("kb", "").trim()) * 1024);
            } else if (size.endsWith("b")) {
                return (long) (Double.parseDouble(size.replace("b", "").trim()));
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid size format: " + size, e);
        }

        throw new IllegalArgumentException("Unsupported size format: " + size);
    }

    
    @Override
    public ResponseDTO getParticulerIndexInfo(String aliasName){
    
    		Map<String, Object> chunkTypeAndDataChunk = indexCreationServiceImpl.getChunkTypeAndDataChunk(aliasName);
        	Map<String, Object> map = new HashMap<>();
        	ResponseDTO calculateMetrics = calculateMetrics(aliasName);
        	ElasticMetricsDTO metrics = (ElasticMetricsDTO)calculateMetrics.getData();
            map.put(DataLakeServiceConstants.DATA_CHUNK, chunkTypeAndDataChunk.get(DataLakeServiceConstants.DATA_CHUNK));
            map.put(DataLakeServiceConstants.CHUNK_TYPE, chunkTypeAndDataChunk.get(DataLakeServiceConstants.CHUNK_TYPE));
            map.put(DataLakeServiceConstants.LOG_CATEGORY, chunkTypeAndDataChunk.get(DataLakeServiceConstants.LOG_CATEGORY));
            map.put(DataLakeServiceConstants.COMPLIANCE, null);
            map.put(DataLakeServiceConstants.AVG_LETENCY, metrics.getDataInFlowVelocity());
            map.put(DataLakeServiceConstants.VELOCITY,metrics.getAverageLatency());
            Map<String, String> aliasSizes = ElasticIndexUtil.getAliasSizes(aliasName);
            map.put(DataLakeServiceConstants.STORAGE, aliasSizes.get(aliasName));
            map.put(DataLakeServiceConstants.RETENTION, null);
            map.put(DataLakeServiceConstants.TITLE, aliasName);
    		return new ResponseDTO(true, map, null);	
    }
    
	@Override
	public ResponseDTO getIndexesDetails(int pageNumber, int pageSize, String searchKeyword) {
		List<String> allFriendlyNames = getAllAliasName();

	    if (searchKeyword != null && !searchKeyword.isEmpty()) {
	        allFriendlyNames = allFriendlyNames.stream()
	            .filter(name -> name.toLowerCase().contains(searchKeyword.toLowerCase()))
	            .toList();
	    }

	    int totalCount = allFriendlyNames.size();
	    int fromIndex = pageNumber * pageSize;

	    if (fromIndex >= totalCount) {
	        return new ResponseDTO(true, Map.of(
	            Constants.TOTAL_COUNT, totalCount,
	            DataLakeServiceConstants.DETAILS, List.of()
	        ), null);
	    }

	    int toIndex = Math.min(fromIndex + pageSize, totalCount);
	    List<String> pagedAliases = allFriendlyNames.subList(fromIndex, toIndex);

	    List<Map<String, Object>> results = getLatestIndexInsertTime(pagedAliases);

	    return new ResponseDTO(true, Map.of(
                Constants.TOTAL_COUNT, totalCount,
                DataLakeServiceConstants.DETAILS, results
	    ), null);
	}

	
	public List<Map<String, Object>> getLatestIndexInsertTime(List<String> aliasNames) {
	    if (aliasNames == null || aliasNames.isEmpty()) {
	        return List.of();
	    }

	    Map<String, String> aliasSizes = ElasticIndexUtil.getAliasSizes(aliasNames.toArray(new String[0]));

	    GetAliasesRequest request = new GetAliasesRequest();
	    GetAliasesResponse aliasResponse;
	    try {
	        aliasResponse = restHighLevelClient.indices().getAlias(request, RequestOptions.DEFAULT);
	    } catch (IOException e) {
	        throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), DataLakeServiceConstants.ELASTICSEARCH_ERROR);
	    }

	    Map<String, Set<AliasMetadata>> allAliases = aliasResponse.getAliases();

	    Map<String, String> aliasToWriteIndex = allAliases.entrySet().stream()
	        .flatMap(entry -> {
	            String indexName = entry.getKey();
	            return entry.getValue().stream()
	                .filter(meta -> aliasNames.contains(meta.alias()) && Boolean.TRUE.equals(meta.writeIndex()))
	                .map(meta -> Map.entry(meta.alias(), indexName));
	        })
	        .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a));

        List<MappingOfIndexEntity> allMappingOfIndexEntity = mappingOfIndexRepository.findByIsDeletedFalse();
        List<FriendlyNameRetentionPolicyDTO> friendlyNameRetentionPolicyDTO = new ArrayList<FriendlyNameRetentionPolicyDTO>();
        for (MappingOfIndexEntity entity : allMappingOfIndexEntity) {
            for (MappingOfIndexEntity.MappingIndexWithConnectionInfo mappingInfo : entity.getMappingIndexWithConnectionInfo()) {
                friendlyNameRetentionPolicyDTO.add(
                        new FriendlyNameRetentionPolicyDTO(
                                mappingInfo.getFriendlyName(),
                                entity.getRetentionPolicyId()
                        )
                );
            }
        }



	    return aliasToWriteIndex.entrySet().parallelStream()
	        .map(entry -> {
	            String aliasName = entry.getKey();
	            String indexName = entry.getValue();

	            try {
	                SearchRequest searchRequest = new SearchRequest(indexName);
	                SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
	                sourceBuilder.size(1);
	                sourceBuilder.sort(new FieldSortBuilder(Constants.TIME_STAMP).order(SortOrder.DESC).unmappedType("date"));
	                sourceBuilder.query(QueryBuilders.existsQuery(Constants.TIME_STAMP));
	                sourceBuilder.fetchSource(new String[]{Constants.TIME_STAMP}, null);
	                searchRequest.source(sourceBuilder);

	                SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
	                SearchHit[] hits = response.getHits().getHits();

                    Map<String, Object> chunkTypeAndDataChunk = indexCreationServiceImpl.getChunkTypeAndDataChunk(aliasName);
                    Map<String, Object> map = new HashMap<>();
                    map.put(DataLakeServiceConstants.CHUNK_TYPE, chunkTypeAndDataChunk.get(DataLakeServiceConstants.CHUNK_TYPE));
                    map.put(DataLakeServiceConstants.DATA_CHUNK, chunkTypeAndDataChunk.get(DataLakeServiceConstants.DATA_CHUNK));
                    map.put(DataLakeServiceConstants.LOG_CATEGORY, chunkTypeAndDataChunk.get(DataLakeServiceConstants.LOG_CATEGORY));
                    map.put(DataLakeServiceConstants.INDEX_NAME, aliasName);
                    map.put(DataLakeServiceConstants.INDEX, indexName);
                    map.put(DataLakeServiceConstants.STORAGE, aliasSizes.get(aliasName));

                    String retentionPolicyId = null;

                    for (FriendlyNameRetentionPolicyDTO dto : friendlyNameRetentionPolicyDTO) {
                        if (aliasName.equals(dto.getFriendlyName())) {
                            retentionPolicyId = dto.getRetentionPolicyId();
                            break;
                        }
                    }

                    Optional<DataLakeRetentionPolicyEntity> dataLakeRetentionPolicyEntity= dataLakeRetentionPolicyRepository.findById(retentionPolicyId);

                    int retentionDays = dataLakeRetentionPolicyEntity
                            .map(DataLakeRetentionPolicyEntity::getRetentionDays)
                            .orElse(0);

                    map.put(DataLakeServiceConstants.RETENTION_DAYS,retentionDays+" Days");
                    Double retentionSize = dataLakeRetentionPolicyEntity
                            .map(DataLakeRetentionPolicyEntity::getRetentionSize)
                            .orElse(null);
                    map.put(DataLakeServiceConstants.RETENTION_SIZE,retentionSize+" GB");
	                if (hits != null && hits.length > 0) {
	                    map.put(Constants.TIME_STAMP, hits[0].getSourceAsMap().get(Constants.TIME_STAMP));
	                    return map;
	                }
                    map.put(Constants.TIME_STAMP,null);
                    return map;
	            } catch (Exception e) {
	                throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), DataLakeServiceConstants.ELASTICSEARCH_ERROR);
	            }

	        })
	        .filter(Objects::nonNull)
	        .toList();
	}
	
	// getting all alias name
	private List<String> getAllAliasName() {
	    return indexCreationServiceImpl.getAllFriendlyName()
	                                   .stream()
	                                   .toList();
	}

    // get time ago data ingestion
    public String ingestionTimeAgo() {
    	
    	List<String> allAliasName = getAllAliasName();
    	String timestamp = ElasticIndexUtil.getLastWareHouseIngestionTime(new HashSet<>(allAliasName));
		return ElasticIndexUtil.getTimeAgo(timestamp, ZoneId.of("UTC"));
    	
    }
    
    
	@Override
	public ResponseDTO getdisplayMetrics() {
		
		// Add new data lake here when available.
		
		Map<String, Object> response=new HashMap<>();
		response.put("total_data_lakes", getTotalDataLakeCount());
		response.put("total_utillized_storage", getAvailableSpace().get(Constants.DATA_LAKE_TOTAL_USED_PERCENTAGE));
		
		// The implementation was completed using the formula specified in the Business Analysis requirements document.
		response.put("avg_ingestion_velocity", getIngestionVelocity()/getTotalDataLakeCount()+" MB/s");  
		response.put("total_indexes", indexCreationServiceImpl.getAllFriendlyName().size());
		
		return new ResponseDTO(true, response, null);
	}
      
    
    // return total count of data lake 
    public long getTotalDataLakeCount() {
		return dataLakeRepository.count();
    }
    
    // avg velocity   this method  Convert bytes to megabytes  ingestion documents  is very less which is not possible to return in mb so i return in Kb
    public double getIngestionVelocity() {
        long startTime = System.currentTimeMillis();
        long startSize =getClusterSizeBytes();

        try {
			Thread.sleep(5000);
		} catch (InterruptedException e) {
			  e.printStackTrace();
		      Thread.currentThread().interrupt(); 
		      return 0;
		}
        long endTime = System.currentTimeMillis();
        long endSize =getClusterSizeBytes();
        double mPerSec = calculateClusterPerSec(startSize, endSize, startTime, endTime);
		return Math.round((mPerSec*100) * 1000.0) / 1000.0;   
    }
    
    
    private double calculateClusterPerSec(long startSizeBytes, long endSizeBytes, long startTimeMs, long endTimeMs) {
        long deltaBytes = endSizeBytes
                    - startSizeBytes;
    	    double deltaSeconds = (endTimeMs - startTimeMs) / 1000.0;
    	    if (deltaSeconds <= 0) return 0;
    	    double mbPerSec = deltaBytes / (1024.0 * 1024.0) / deltaSeconds;
    	    return Math.max(mbPerSec, 0);
    }
    

	private long getClusterSizeBytes() {
        RestClient lowLevelClient = restHighLevelClient.getLowLevelClient();
        Request request = new Request("GET", "/_stats/store");
        Response response;
		try {
			response = lowLevelClient.performRequest(request);
			Map<String, Object> responseMap = mapper.readValue(
					response.getEntity().getContent(), Map.class);
			Map<String, Object> all = (Map<String, Object>) responseMap.get("_all");
			Map<String, Object> total = (Map<String, Object>) all.get("total");
			Map<String, Object> store = (Map<String, Object>) total.get("store");
			
			return ((Number) store.get("size_in_bytes")).longValue();
		} catch (IOException e) {
			 throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), DataLakeServiceConstants.ELASTICSEARCH_ERROR);
		}
    }

	@Override
	public ResponseDTO getConfigProtocol(String connectionId) {
		SourceConnector sourceConnector = connectorRepo.findByConnectionID(connectionId);
		if(sourceConnector!=null) {
			List<Map<String, Object>> configList = sourceConnector.getFormFields();
			
			List<Map<String, Object>> result = configList.stream()
				    .filter(config -> Boolean.TRUE.equals(config.get("isShow")))
				    .map(config -> {
				        String key = (String) config.get("key");
				        Map<String, Object> minimalMap = new HashMap<>();
				        minimalMap.put("key", key);
				        minimalMap.put(key, config.get(key)); 
				        return minimalMap;
				    })
				    .toList();
				return new  ResponseDTO(true, result, null);
		}
		return new ResponseDTO(true, List.of(), null);
	}

	@Override
	public ResponseDTO getDataLakeOverview(String dataLakeType) {
	Map<String, Object> responseMap=new HashMap<>();
	switch (dataLakeType) {
	case "CATS-DataLake":
        responseMap.put("storageOverview",storageOverview());
        responseMap.put("healthStatus",healthStatus());
        responseMap.put("keyMetrics",keyMetrics());
		break;

	default:
		break;
	}
	
	
		return new ResponseDTO(true, responseMap, null);
	}

	
	private Map<String, Object> storageOverview() {
		Map<String, Object> availableSpace = getAvailableSpace();
		availableSpace.put("hotStorage", null);
		availableSpace.put("archive", null);
		availableSpace.put("clodStorage", null);
		return availableSpace;
	}


	private Map<String,Object> keyMetrics(){
		Map<String, Object> keyMap=new HashMap<>();
		keyMap.put("logCount", countTotalLogs());
		keyMap.put("indexes", String.valueOf(indexCreationServiceImpl.getAllFriendlyName().size()));
		keyMap.put("avgIngestion",  getIngestionVelocity()/getTotalDataLakeCount()+"ms");
		
		return keyMap;
		
	}
	
	
// This for BA requirement  formula
	private Map<String, Object> healthStatus() {
	    try {
	        Request request = new Request("GET", "/_nodes/stats/http,transport,indices,thread_pool?pretty");
	        Response response = restHighLevelClient.getLowLevelClient().performRequest(request);

	        JsonNode root = mapper.readTree(response.getEntity().getContent());
	        JsonNode nodes = root.path("nodes");

	        long totalLogsIngested = 0;
	        long totalTransportRejected = 0;
	        long totalThreadPoolRejected = 0;
	        int numberOfDataLakes = nodes.size();

	        for (Iterator<Map.Entry<String, JsonNode>> it = nodes.fields(); it.hasNext(); ) {
	            JsonNode node = it.next().getValue();

	            long queryTotal = node.path("indices").path("search").path("query_total").asLong(0);
	            long transportRejected = node.path("transport").path("server_open").asLong(0);
	            long threadRejected = node.path("thread_pool").path("write").path("rejected").asLong(0);

	            totalLogsIngested += queryTotal;
	            totalTransportRejected += transportRejected;
	            totalThreadPoolRejected += threadRejected;
	        }

	        long totalRejected = totalTransportRejected + totalThreadPoolRejected;
	        double latencyMs = numberOfDataLakes == 0 ? 0.0 : (double) totalLogsIngested / numberOfDataLakes;
	        double errorRatePercent = totalLogsIngested == 0 ? 0.0 : ((double) totalRejected / totalLogsIngested) * 100;

	        String healthStatus;
	        if (latencyMs < 50 && errorRatePercent < 1) {
	            healthStatus = "Healthy";
	        } else if (latencyMs < 100 && errorRatePercent < 5) {
	            healthStatus = "Unhealthy";
	        } else {
	            healthStatus = "Degraded";
	        }

	        Map<String, Object> result = new LinkedHashMap<>();
	        result.put("status", healthStatus);
	        result.put("latency", String.format("%.0f ms", latencyMs/getTotalDataLakeCount()));
	        result.put("error_rate", String.format("%.2f%%", errorRatePercent));

	        return result;
	    } catch (Exception e) {
	        throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "elasticsearch.error");
	    }
	}
	
	private long countTotalLogs() {
	    try {
	       
	        Request request = new Request("GET", "/_nodes/stats/indices?pretty");
	        Response response = restHighLevelClient.getLowLevelClient().performRequest(request);

	        JsonNode root = mapper.readTree(response.getEntity().getContent());
	        JsonNode nodes = root.path("nodes");
	        long totalLogsIngested = 0;
	        for (Iterator<Map.Entry<String, JsonNode>> it = nodes.fields(); it.hasNext(); ) {
	            Map.Entry<String, JsonNode> entry = it.next();
	            JsonNode node = entry.getValue();
	            long logsOnNode = node.path("indices").path("indexing").path("index_total").asLong(0);
	            totalLogsIngested += logsOnNode;
	        }

	        return totalLogsIngested;

	    } catch (Exception e) {
	        throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "elasticsearch.error");
	    }
	}

	@Override
	public ResponseDTO getRetentionPolicyByDataLakeId(String datalakeId) {
		
		DataLakeRetentionPolicyEntity dataLakeRetentionPolicy = dataLakeRetentionPolicyRepository.findByDataLakeIdAndIsActive(datalakeId, true).orElseThrow(() -> new CatsCustomException(new IllegalArgumentException("Invalid datalake id"), HttpStatus.BAD_REQUEST.toString(), "data.does.not.exist"));
		DataLakeRetentionPolicyResponseDTO response = new DataLakeRetentionPolicyResponseDTO();
        if(dataLakeRetentionPolicy.getTotalDataLakeSize()==0){
            Map<String, Object> availableSpaceMap = this.getAvailableSpace();
            String space = (String) availableSpaceMap.get(Constants.DATA_LAKE_TOTAL_AVAILABLE_SPACE);
            double dataLakeTotalSize = Double.parseDouble(space.split(" ")[0]);
            dataLakeRetentionPolicy.setTotalDataLakeSize(dataLakeTotalSize);
            dataLakeRetentionPolicy.setAvailableSize(dataLakeTotalSize);
            dataLakeRetentionPolicy = dataLakeRetentionPolicyRepository.save(dataLakeRetentionPolicy);
        }
		response.setAvailableSize(dataLakeRetentionPolicy.getAvailableSize());
		response.setRetentionDays(dataLakeRetentionPolicy.getRetentionDays());
		response.setRetentionSize(dataLakeRetentionPolicy.getRetentionSize());
		
		return new ResponseDTO(true, response, null);
	}

//actual formula to calculate avg and latency dont remove this method
	
//	public Map<String, Object> healthStatus() {
//    try {
//        Request request = new Request("GET", "/_nodes/stats/http,transport,indices,thread_pool?pretty");
//        Response response = restHighLevelClient.getLowLevelClient().performRequest(request);
//
//        JsonNode root = mapper.readTree(response.getEntity().getContent());
//        JsonNode nodes = root.path("nodes");
//
//        long totalQueryTime = 0;
//        long totalQueries = 0;
//        long totalRejected = 0;
//        long totalCompleted = 0;
//
//        for (Iterator<Map.Entry<String, JsonNode>> it = nodes.fields(); it.hasNext(); ) {
//            Map.Entry<String, JsonNode> entry = it.next();
//            JsonNode node = entry.getValue();
//
//            JsonNode indicesSearch = node.path("indices").path("search");
//            totalQueryTime += indicesSearch.path("query_time_in_millis").asLong(0);
//            totalQueries += indicesSearch.path("query_total").asLong(0);
//
//            JsonNode threadPoolSearch = node.path("thread_pool").path("search");
//            totalRejected += threadPoolSearch.path("rejected").asLong(0);
//            totalCompleted += threadPoolSearch.path("completed").asLong(0);
//        }
//
//        double avgLatencyMs = totalQueries == 0 ? 0.0 : (double) totalQueryTime / totalQueries;
//
//        long totalSearchRequests = totalCompleted + totalRejected;
//        double errorRatePercent = totalSearchRequests == 0 ? 0.0 : ((double) totalRejected / totalSearchRequests) * 100;
//
//        Map<String, Object> result = new LinkedHashMap<>();
//        result.put("avg_latency", String.format("%.2f ms", avgLatencyMs));
//        result.put("error_rate", String.format("%.2f%%", errorRatePercent));
//
//        return result;
//
//    } catch (Exception e) {
//        throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "elasticsearch.error");
//    }
//}


}