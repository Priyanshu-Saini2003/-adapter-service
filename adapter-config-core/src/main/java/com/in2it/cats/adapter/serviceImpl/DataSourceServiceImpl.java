package com.in2it.cats.adapter.serviceImpl;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.lucene.search.TotalHits;
import org.bson.Document;
import org.elasticsearch.action.admin.indices.alias.get.GetAliasesRequest;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.GetAliasesResponse;
import org.elasticsearch.client.Request;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.Response;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.cluster.metadata.AliasMetadata;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.index.query.RangeQueryBuilder;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.bucket.composite.CompositeAggregation;
import org.elasticsearch.search.aggregations.bucket.composite.CompositeAggregationBuilder;
import org.elasticsearch.search.aggregations.bucket.composite.CompositeValuesSourceBuilder;
import org.elasticsearch.search.aggregations.bucket.composite.TermsValuesSourceBuilder;
import org.elasticsearch.search.aggregations.metrics.Max;
import org.elasticsearch.search.aggregations.metrics.MaxAggregationBuilder;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.aggregations.metrics.Max;
import org.elasticsearch.search.aggregations.metrics.Min;
import org.elasticsearch.search.aggregations.metrics.ValueCount;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.in2it.cats.adapter.config.LocatDateAndTimeUtils;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.constantData.AdapterServiceConstants;
import com.in2it.cats.adapter.dto.ConnectionListDTO;
import com.in2it.cats.adapter.dto.DataLakeTypeDTO;
import com.in2it.cats.adapter.dto.DataSourceDTO;
import com.in2it.cats.adapter.dto.DataWarehouseDTO;
import com.in2it.cats.adapter.dto.GrokDTO;
import com.in2it.cats.adapter.dto.IndexDataRequestDTO;
import com.in2it.cats.adapter.dto.IndexHeaderDTO;
import com.in2it.cats.adapter.dto.IndexHeaderInfoDTO;
import com.in2it.cats.adapter.dto.OperatorDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.entity.MappingOfIndexEntity;
import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;
import com.in2it.cats.adapter.entity.SourceConnector;
import com.in2it.cats.adapter.entity.TenantAdapterEntity;
import com.in2it.cats.adapter.enums.ConnectionStatusEnum;
import com.in2it.cats.adapter.enums.IndicesEnum;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.exception.ElasticCustomException;
import com.in2it.cats.adapter.master.entity.ConnectionMasterStatus;
import com.in2it.cats.adapter.master.entity.DataLakeCategoryMaster;
import com.in2it.cats.adapter.master.entity.DataNormalisationDatatypeMaster;
import com.in2it.cats.adapter.master.entity.DataWarehouseMaster;
import com.in2it.cats.adapter.master.entity.DestinationOperatorsEntity;
import com.in2it.cats.adapter.master.entity.GrokEntity;
import com.in2it.cats.adapter.master.entity.ParsingLogicTypeEntiy;
import com.in2it.cats.adapter.master.entity.ProcessorOperatorMaster;
import com.in2it.cats.adapter.master.entity.SourceCategory;
import com.in2it.cats.adapter.master.entity.SourceOperator;
import com.in2it.cats.adapter.repo.AdapterRepository;
import com.in2it.cats.adapter.repo.ConnectorMasterStatusRepo;
import com.in2it.cats.adapter.repo.DataLakeCategoryMasterRepository;
import com.in2it.cats.adapter.repo.DataNormalisationDatatypeMasterRepository;
import com.in2it.cats.adapter.repo.DataWarehouseMasterRepository;
import com.in2it.cats.adapter.repo.DestinationOperatorsRepository;
import com.in2it.cats.adapter.repo.GrokRepository;
import com.in2it.cats.adapter.repo.MappingOfIndexRepository;
import com.in2it.cats.adapter.repo.NodeConfigurationRepository;
import com.in2it.cats.adapter.repo.ParsingLogicTypeRepository;
import com.in2it.cats.adapter.repo.ProcessorOperatorMasterRepository;
import com.in2it.cats.adapter.repo.SourceCategoryRepository;
import com.in2it.cats.adapter.repo.SourceConnectorRepo;
import com.in2it.cats.adapter.repo.SourceOperatorRepository;
import com.in2it.cats.adapter.repo.WarehouseIndexSetRepository;
import com.in2it.cats.adapter.service.DataSourceService;
import com.in2it.cats.adapter.util.ElasticIndexUtil;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DataSourceServiceImpl implements DataSourceService {

	private final MappingOfIndexRepository mappingOfIndexRepository;

	private final AdapterRepository adapterRepository;

	private final DataLakeCategoryMasterRepository dataLakeCategoryMasterRepository;

	private final SourceConnectorRepo sourceConnectorRepo;

	private final ProcessorOperatorMasterRepository processorOperatorMasterRepository;

	private final GrokRepository grokRepository;

	private final RestHighLevelClient restHighLevelClient;

	private final DataNormalisationDatatypeMasterRepository dataNormalisationDatatypeMasterRepository;

	private final SourceOperatorRepository sourceOperatorRepository;

	private final SourceCategoryRepository sourceCategoryRepository;

	private final DestinationOperatorsRepository destinationOperatorsRepository;

	private final ParsingLogicTypeRepository parsingLogicTypeRepository;

	private final DataWarehouseMasterRepository dataWarehouseMasterRepository;

	private final DataLakeServiceImpl dataLakesServiceImpl;

	private final ConnectorMasterStatusRepo connectorMasterStatusRepo;

	private final NodeConfigurationRepository nodeConfigurationRepository;

	private final WarehouseIndexSetRepository warehouseIndexSetRepository;

	private final IndexCreationServiceImpl indexCreationService;

	private final MongoTemplate mongoTemplate;

	@Value("classpath:${template.csv.file.path}")
	private Resource csvfilePath;
	@Value("classpath:${template.json.file.path}")
	private Resource jsonfilePath;
	@Value("classpath:${template.text.file.path}")
	private Resource textfilePath;

	public static final Logger logger = LogManager.getLogger(DataSourceServiceImpl.class);

	/**
	 * These service is use for getting the dropdown of source while creating
	 * pipline
	 *
	 * @return
	 */
	@Override
	public ResponseDTO getSourceDropDown(String searchConnectionName) {
		List<SourceConnector> connections = sourceConnectorRepo
				.findByConnectionMasterStatusAndIsDeleted(ConnectionStatusEnum.LIVE.getValue(), false);
		Map<String, SourceConnector> sourceConnectorMap = connections.stream()
				.collect(Collectors.toMap(SourceConnector::getId, connector -> connector));

		List<MappingOfIndexEntity> mappingOfIndexList = mappingOfIndexRepository.findAllByConnectionIdIn(
				connections.stream().map(SourceConnector::getConnectionID).collect(Collectors.toSet()));

		Map<String, DataLakeCategoryMaster> dataLakeCategoryMap = dataLakeCategoryMasterRepository
				.findAllById(mappingOfIndexList.stream().map(MappingOfIndexEntity::getDataLakeId)
						.collect(Collectors.toSet()))
				.stream().collect(Collectors.toMap(DataLakeCategoryMaster::getId, category -> category));

		Map<String, TenantAdapterEntity> tenantAdapterMap = adapterRepository
				.findAllById(
						mappingOfIndexList.stream().map(MappingOfIndexEntity::getAdapterId).collect(Collectors.toSet()))
				.stream().collect(Collectors.toMap(TenantAdapterEntity::getId, adapter -> adapter));

		List<DataSourceDTO> dataSourceDTOS = mappingOfIndexList.stream().map(data -> {
			DataSourceDTO dto = new DataSourceDTO();
			dto.setId(data.getId());
			dto.setDataLakeTitle(data.getDataLakeTitle());
			dto.setDataLakeType(data.getDataLakeType());

			DataLakeCategoryMaster category = dataLakeCategoryMap.get(data.getDataLakeId());
			dto.setDataLakeTypeImage(category != null ? category.getIcon() : "");

			TenantAdapterEntity adapter = tenantAdapterMap.get(data.getAdapterId());
			dto.setConnectionType(adapter != null ? adapter.getAdapterName() : "");
			dto.setConnectionTypeImage(adapter != null && adapter.getIcon() != null ? adapter.getIcon() : "");

			SourceConnector matchingConnectors = sourceConnectorMap.values().stream()
					.filter(connector -> connector.getConnectionID().equals(data.getConnectionId())).findFirst()
					.orElse(null);
			dto.setConnectionName(matchingConnectors == null ? "" : matchingConnectors.getConnectionName());

			dto.setConnectionId(data.getConnectionId());
			return dto;
		}).toList();

		if (searchConnectionName != null && !searchConnectionName.isEmpty()) {
			dataSourceDTOS = dataSourceDTOS.stream()
					.filter(dto -> dto.getConnectionName().toLowerCase().contains(searchConnectionName.toLowerCase()))
					.toList();
		}

		return new ResponseDTO(true, dataSourceDTOS, null);
	}

	/**
	 * These service is use for getting Destination Operators with pagination and
	 * also with searching.
	 *
	 * @param operatorName,
	 * @param page,
	 * @param size,
	 * @return
	 */
	@Override
	public ResponseDTO getDestinationOperators(String operatorName, int page, int size) {
		Map<String, Object> response = new HashMap<>();
		Pageable pageable = PageRequest.of(page, size);
		Page<DestinationOperatorsEntity> allDestinationOperators;
		if (operatorName == null || operatorName.isEmpty()) {
			allDestinationOperators = destinationOperatorsRepository.findAll(pageable);
		} else {
			allDestinationOperators = destinationOperatorsRepository.findByOperatorNameContaining(operatorName,
					pageable);
		}
		List<OperatorDTO> operatorDTOList = new ArrayList<>();

		allDestinationOperators.getContent().forEach(destinationOperatorsEntity -> {
			String sourceCategoryName = "";

			OperatorDTO operatorDTO = new OperatorDTO();
			operatorDTO.setId(destinationOperatorsEntity.getId());
			operatorDTO.setName(destinationOperatorsEntity.getOperatorName());
			operatorDTO.setLabel("");
			operatorDTO.setIcon(destinationOperatorsEntity.getIcon());
			operatorDTO.setOperator("Destination");
			operatorDTO.setType(destinationOperatorsEntity.getOperatorName());
			operatorDTO.setSubType("");
			operatorDTO.setStatus(destinationOperatorsEntity.isStatus());
			operatorDTO.setDefaultNodeProperties(destinationOperatorsEntity.getDefaultNodeProperties());
			operatorDTO.setCustomNodeProperties(destinationOperatorsEntity.getCustomNodeProperties());
			operatorDTOList.add(operatorDTO);
		});

		response.put("destination_operators", operatorDTOList);
		response.put(Constants.TOTAL_PAGES, allDestinationOperators.getTotalPages());
		response.put(Constants.TOTAL_COUNT, allDestinationOperators.getTotalElements());
		return new ResponseDTO(true, response, null);
	}

	/**
	 * These method is mainly used for getting processor operators and also filter
	 * on the basis of name
	 *
	 * @param pageNumber
	 * @param pageSize
	 * @param name
	 * @return
	 */
	@Override
	public Map<String, Object> getAllProcessorOperators(int pageNumber, int pageSize, String name) {
		Pageable pageable = PageRequest.of(pageNumber, pageSize);
		Page<ProcessorOperatorMaster> allProcessorOperators = processorOperatorMasterRepository.findAll(pageable);
		List<ProcessorOperatorMaster> filteredProcessorOperators;
		if (name == null || name.isEmpty()) {
			filteredProcessorOperators = allProcessorOperators.getContent();
		} else {
			filteredProcessorOperators = allProcessorOperators.getContent().stream()
					.filter(operator -> operator.getName().toLowerCase().contains(name.toLowerCase())).toList();
		}
		Map<String, Object> finalProcessorOperatorData = new HashMap<>();

		List<OperatorDTO> operatorDTOList = new ArrayList<>();
		filteredProcessorOperators.forEach(processorOperatorMaster -> {
			String sourceCategoryName = "";

			OperatorDTO operatorDTO = new OperatorDTO();
			operatorDTO.setId(processorOperatorMaster.getId());
			operatorDTO.setName(processorOperatorMaster.getName());
			operatorDTO.setLabel("");
			operatorDTO.setIcon(processorOperatorMaster.getIcon());
			operatorDTO.setOperator("Processor");
			operatorDTO.setType(processorOperatorMaster.getName());
			operatorDTO.setSubType("");
			operatorDTO.setStatus(processorOperatorMaster.isStatus());
			operatorDTO.setDefaultNodeProperties(processorOperatorMaster.getDefaultNodeProperties());
			operatorDTO.setCustomNodeProperties(processorOperatorMaster.getCustomNodeProperties());
			operatorDTOList.add(operatorDTO);
		});

		finalProcessorOperatorData.put("processor_operators", operatorDTOList);
		finalProcessorOperatorData.put(Constants.TOTAL_PAGES, allProcessorOperators.getTotalPages());
		finalProcessorOperatorData.put(Constants.TOTAL_COUNT, allProcessorOperators.getTotalElements());
		return finalProcessorOperatorData;
	}

	/**
	 * These service is use for getting Source Operators with pagination and also
	 * with searching.
	 *
	 * @param sourceName,
	 * @param pagenumber,
	 * @param pageSize,
	 * @return
	 */

	@Override
	public ResponseDTO getAllSourceOperator(int pagenumber, int pageSize, String sourceName, String sourceCategoryId) {

		Page<SourceOperator> sourceOperator = null;
		Pageable pageable = PageRequest.of(pagenumber, pageSize);
		if (sourceName != null) {
			sourceOperator = sourceOperatorRepository.findBySourceNameContainingAllIgnoreCase(pageable, sourceName);
		} else if (sourceCategoryId != null) {
			sourceOperator = sourceOperatorRepository.findBySourceCategory(pageable, sourceCategoryId);
		} else {
			sourceOperator = sourceOperatorRepository.findAll(pageable);
		}

		Map<String, Object> sourceResponse = new HashMap<>();

		List<OperatorDTO> operatorDTOList = new ArrayList<>();
		sourceOperator.getContent().forEach(source -> {
			Optional<SourceCategory> sourceCategory = sourceCategoryRepository.findById(source.getSourceCategory());
			String sourceCategoryName = "";
			if (sourceCategory.isPresent()) {
				sourceCategoryName = sourceCategory.get().getCategoryName();
			}
			OperatorDTO operatorDTO = new OperatorDTO();
			operatorDTO.setId(source.getId());
			operatorDTO.setName(source.getSourceName());
			operatorDTO.setLabel("");
			operatorDTO.setIcon(source.getIcon());
			operatorDTO.setOperator("Source");
			operatorDTO.setType(sourceCategoryName);
			operatorDTO.setSubType(source.getSourceName());
			operatorDTO.setStatus(source.isStatus());
			operatorDTO.setDefaultNodeProperties(source.getDefaultNodeProperties());
			operatorDTO.setCustomNodeProperties(source.getCustomNodeProperties());
			operatorDTOList.add(operatorDTO);
		});

		sourceResponse.put("source_oprator", operatorDTOList);
		sourceResponse.put(Constants.TOTAL_PAGES, sourceOperator.getTotalPages());
		sourceResponse.put(Constants.COUNT, sourceOperator.getTotalElements());

		return new ResponseDTO(true, sourceResponse, null);
	}

	/**
	 * These service is use for getting Source Category with pagination
	 *
	 * @param pagenumber,
	 * @param pageSize,
	 * @return
	 */

	@Override
	public ResponseDTO getAllSourceCategory(int pagenumber, int pageSize) {
		Pageable pageable = PageRequest.of(pagenumber, pageSize);
		Map<String, Object> sourceCategoryResponse = new HashMap<>();
		Page<SourceCategory> sourceCategory = sourceCategoryRepository.findAll(pageable);

		sourceCategoryResponse.put("source_category", sourceCategory.getContent());
		sourceCategoryResponse.put(Constants.TOTAL_PAGES, sourceCategory.getTotalPages());
		sourceCategoryResponse.put(Constants.COUNT, sourceCategory.getTotalElements());
		return new ResponseDTO(true, sourceCategoryResponse, null);
	}

	 @Override
	    public ResponseDTO getIndices(String connectionId, int page, int size) {
	        Optional<MappingOfIndexEntity> indexMappingEntity = mappingOfIndexRepository.findByConnectionId(connectionId);
	        Map<String, Object> paginatedData = new HashMap<>();
	        int totalItems = 0;
	        List<String> friendlyNameList = new ArrayList<>();
	        if (indexMappingEntity.isPresent()) {
	            List<MappingOfIndexEntity.MappingIndexWithConnectionInfo> mappingList = indexMappingEntity.get().getMappingIndexWithConnectionInfo();

	             friendlyNameList = mappingList.stream()
	                    .map(MappingOfIndexEntity.MappingIndexWithConnectionInfo::getFriendlyName)
	                    .toList();
	            totalItems = friendlyNameList.size();

	            int startIndex = page * size;
	            int endIndex = Math.min(startIndex + size, friendlyNameList.size());

	            paginatedData.put(Constants.COUNT, friendlyNameList.size());

	            if (startIndex >= friendlyNameList.size()) {
	                paginatedData.put(Constants.INDEX_LIST, new ArrayList<>());
	                paginatedData.put(Constants.TOTAL_PAGES, (int) Math.ceil((double) totalItems / size));
	                return new ResponseDTO(true, paginatedData, null);
	            } else {
	                friendlyNameList = friendlyNameList.subList(startIndex, endIndex);
	            }
	           
	        }

	        try {

	            Map<String, Map<String, Long>> aliasStats =
	                    getFirstAndLastSyncForAliases(friendlyNameList);

	            List<Map<String, Object>> mergedIndexInfoList = new ArrayList<>();

	            for (Map.Entry<String, Map<String, Long>> entry : aliasStats.entrySet()) {

	                String alias = entry.getKey();
	                Map<String, Long> stats = entry.getValue();

	                Long docsCount = stats.get(Constants.DOCSCOUNT);
	                Long firstSync = stats.get(Constants.FIRST_SYNCLOG);
	                Long lastSync  = stats.get(Constants.LAST_SYNCLOG);

	                Map<String, Object> mergedMap = new HashMap<>();
	                mergedMap.put(Constants.INDEX, alias);
	                mergedMap.put(Constants.DOCSCOUNT, docsCount);

	                if (docsCount != null && docsCount > 0) {

	                    mergedMap.put(
	                    		Constants.FIRST_SYNCLOG,
	                            firstSync == null
	                                    ? null
	                                    : LocatDateAndTimeUtils.localDateAndTime_13(firstSync)
	                    );

	                    mergedMap.put(
	                    		Constants.LAST_SYNCLOG,
	                            lastSync == null
	                                    ? null
	                                    : LocatDateAndTimeUtils.localDateAndTime_13(lastSync)
	                    );

	                } else {
	                    mergedMap.put(Constants.FIRST_SYNCLOG, null);
	                    mergedMap.put(Constants.LAST_SYNCLOG, null);
	                }

	                mergedIndexInfoList.add(mergedMap);
	            }


	            paginatedData.put(Constants.INDEX_LIST, mergedIndexInfoList);
	            paginatedData.put(Constants.TOTAL_PAGES, (int) Math.ceil((double) totalItems / size));
	            return new ResponseDTO(true, paginatedData, null);

	        } catch (Exception e) {
	            throw new CatsCustomException(new IllegalArgumentException(e.getMessage()), HttpStatus.BAD_REQUEST.toString(), "data.does.not.exist");
	        }
	    }
	    
	    
	    public Map<String, Map<String, Long>> getFirstAndLastSyncForAliases(
	            List<String> aliases
	    ) throws IOException {

	        if (aliases == null || aliases.isEmpty()) {
	            return Collections.emptyMap();
	        }

	     
	        GetAliasesRequest aliasRequest =
	                new GetAliasesRequest().aliases(aliases.toArray(new String[0]));

	        GetAliasesResponse aliasResponse =
	                restHighLevelClient.indices()
	                        .getAlias(aliasRequest, RequestOptions.DEFAULT);

	        Map<String, List<String>> aliasToIndices = new HashMap<>();

	        aliasResponse.getAliases().forEach((index, aliasMetaSet) -> {
	            for (AliasMetadata aliasMeta : aliasMetaSet) {
	                aliasToIndices
	                        .computeIfAbsent(aliasMeta.alias(), k -> new ArrayList<>())
	                        .add(index);
	            }
	        });

	        if (aliasToIndices.isEmpty()) {
	            return Collections.emptyMap();
	        }

	        Set<String> allIndices = aliasToIndices.values()
	                .stream()
	                .flatMap(List::stream)
	                .collect(Collectors.toSet());

	        
	        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder()
	                .size(0)
	                .trackTotalHits(false)
	                .aggregation(
	                        AggregationBuilders.terms("by_index")
	                                .field("_index")
	                                .size(allIndices.size())
	                                .subAggregation(AggregationBuilders.min(Constants.FIRST_SYNCLOG).field(Constants.TIME_STAMP))
	                                .subAggregation(AggregationBuilders.max(Constants.LAST_SYNCLOG).field(Constants.TIME_STAMP))
	                                .subAggregation(AggregationBuilders.count(Constants.DOCSCOUNT).field(Constants.ID))
	                );

	        SearchRequest searchRequest =
	                new SearchRequest(allIndices.toArray(new String[0]));
	        searchRequest.source(sourceBuilder);

	        SearchResponse response =
	                restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

	        Terms byIndex = response.getAggregations().get("by_index");

	       
	        Map<String, Map<String, Long>> indexStats = new HashMap<>();

	        for (Terms.Bucket bucket : byIndex.getBuckets()) {

	            Min first = bucket.getAggregations().get(Constants.FIRST_SYNCLOG);
	            Max last  = bucket.getAggregations().get(Constants.LAST_SYNCLOG);
	            ValueCount count = bucket.getAggregations().get(Constants.DOCSCOUNT);

	            Map<String, Long> stats = new HashMap<>();
	            stats.put(
	            		Constants.FIRST_SYNCLOG,
	                    first.getValue() == Double.POSITIVE_INFINITY ? null : (long) first.getValue()
	            );
	            stats.put(
	            		Constants.LAST_SYNCLOG,
	                    last.getValue() == Double.NEGATIVE_INFINITY ? null : (long) last.getValue()
	            );
	            stats.put(
	            		Constants.DOCSCOUNT,
	                    count == null ? 0L : count.getValue()
	            );

	            indexStats.put(bucket.getKeyAsString(), stats);
	        }

	        
	        Map<String, Map<String, Long>> result = new LinkedHashMap<>();

	        for (Map.Entry<String, List<String>> entry : aliasToIndices.entrySet()) {

	            String alias = entry.getKey();
	            List<String> indices = entry.getValue();

	            Long minFirst = null;
	            Long maxLast  = null;
	            long totalDocs = 0L;

	            for (String index : indices) {

	                Map<String, Long> stats = indexStats.get(index);
	                if (stats == null) continue;

	                Long first = stats.get(Constants.FIRST_SYNCLOG);
	                Long last  = stats.get(Constants.LAST_SYNCLOG);
	                Long count = stats.get(Constants.DOCSCOUNT);

	                if (first != null) {
	                    minFirst = (minFirst == null) ? first : Math.min(minFirst, first);
	                }

	                if (last != null) {
	                    maxLast = (maxLast == null) ? last : Math.max(maxLast, last);
	                }

	                if (count != null) {
	                    totalDocs += count;
	                }
	            }

	            Map<String, Long> aliasStats = new HashMap<>();
	            aliasStats.put(Constants.FIRST_SYNCLOG, minFirst);
	            aliasStats.put(Constants.LAST_SYNCLOG, maxLast);
	            aliasStats.put(Constants.DOCSCOUNT, totalDocs);

	            result.put(alias, aliasStats);
	        }

	        return result;
	    }

	public static String getAllKeysCommaSeparated(Map<String, Object> aliasMap) {
		return aliasMap.keySet().stream().collect(Collectors.joining(","));
	}

	@Override
	public ResponseDTO getGroks(String parseId) {
		Optional<ParsingLogicTypeEntiy> parseEntity = parsingLogicTypeRepository.findById(parseId);
		String parser = parseEntity.get().getName();
		switch (parser) {
		case Constants.GROK:
			List<GrokEntity> grokList = grokRepository.findAll();
			return new ResponseDTO(true, grokList, null);
		default:
			return new ResponseDTO(true, new ArrayList<>(), null);
		}
	}

	/**
	 * These method is mainly used for getting the index headers from the index id
	 *
	 * @param indexName
	 * @return
	 */
	@Override
	public IndexHeaderDTO getAllIndexHeaders(String indexName) throws IOException {
		String IndexUri = "/" + indexName.toLowerCase() + Constants.DATA_LAKE_ELASTIC_FETCH_INDEX_MAPPING;
		Request request = new Request(Constants.DATA_LAKE_ELASTIC_URL_TYPE_GET, IndexUri);
		Response response = null;
		try {
			response = restHighLevelClient.getLowLevelClient().performRequest(request);
		} catch (IOException e) {
			throw new ElasticCustomException(e, HttpStatus.BAD_REQUEST.toString(), "connection.error");
		}
		String responseBody = new String(response.getEntity().getContent().readAllBytes());
		ObjectMapper objectMapper = new ObjectMapper();
		JsonNode rootNode = objectMapper.readTree(responseBody);
		JsonNode propertiesNode = rootNode.path(indexName.toLowerCase()).path("mappings").path("properties");
		List<IndexHeaderInfoDTO> headerInfoList = new ArrayList<>();
		Iterator<String> fieldNames = propertiesNode.fieldNames();

		while (fieldNames.hasNext()) {
			String fieldName = fieldNames.next();
			JsonNode fieldNode = propertiesNode.path(fieldName);
			String dataType = fieldNode.path("type").asText();
			IndexHeaderInfoDTO headerInfoDTO = new IndexHeaderInfoDTO();
			headerInfoDTO.setFieldName(fieldName);
			headerInfoDTO.setHeaderName(fieldName.toUpperCase());
			headerInfoDTO.setActive(true);
			headerInfoDTO.setDataType(dataType);
			headerInfoList.add(headerInfoDTO);
		}
		IndexHeaderDTO indexHeaderDTO = new IndexHeaderDTO();
		indexHeaderDTO.setIndexName(indexName.toLowerCase());
		indexHeaderDTO.setHeaderList(headerInfoList);
		return indexHeaderDTO;
	}

	@Override
	public List<DataNormalisationDatatypeMaster> getAllDataNormalisationDataType() {
		List<DataNormalisationDatatypeMaster> allDataNormalisationDatatypeMasterRepository = dataNormalisationDatatypeMasterRepository
				.findAll();
		return allDataNormalisationDatatypeMasterRepository;
	}

	@Override
	public ResponseDTO getIndexDataWithTimestamp(IndexDataRequestDTO requestDTO) {
		String searchName = requestDTO.getSearchName();
		String indexName = requestDTO.getIndexName();
		long startTime = requestDTO.getStartTime();
		long endTime = requestDTO.getEndTime();
		int page = requestDTO.getPage();
		int size = requestDTO.getSize();
		if (size <= 0) {
			size = 10;
		}
		if (searchName == null || searchName.isEmpty()) {
			List<JsonNode> jsonNodeList = new ArrayList<>();
			ObjectMapper mapper = new ObjectMapper();

			SearchRequest searchRequest = new SearchRequest();
			searchRequest.indices(indexName);

			SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
			int offset = page * size;
			sourceBuilder.from(offset);
			sourceBuilder.size(size);

			sourceBuilder.sort("timestamp", SortOrder.DESC);
			if (!requestDTO.isParseType()) {
				sourceBuilder.fetchSource(new String[] { "message", "logid", "timestamp" }, null);
			}

			sourceBuilder.query(QueryBuilders.boolQuery()
					.must(QueryBuilders.matchQuery("config." + Constants.IS_PARSE, requestDTO.isParseType())));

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
					jsonNodeList.add(document);
				} catch (IOException e) {
					e.printStackTrace();
				}
			});

			long totalHits = 0;
			if (searchResponse.getHits() != null) {
				TotalHits hit = searchResponse.getHits().getTotalHits();
				if (hit != null)
					totalHits = hit.value;
			}

			HashMap<String, Object> result = new HashMap<>();
			result.put("total_count", totalHits);
			result.put("rows", jsonNodeList);

			return new ResponseDTO(true, result, null);
		} else {
			List<JsonNode> jsonNodeList = new ArrayList<>();
			ObjectMapper mapper = new ObjectMapper();

			SearchRequest searchRequest = new SearchRequest();
			searchRequest.indices(indexName);

			SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
			int offset = page * size;
			sourceBuilder.from(offset);
			sourceBuilder.size(size);
			sourceBuilder.sort("timestamp", SortOrder.DESC);

			sourceBuilder.query(QueryBuilders.boolQuery()
					.should(QueryBuilders.wildcardQuery("logid", "*" + searchName + "*"))
					.should(QueryBuilders.wildcardQuery("message", "*" + searchName + "*")).minimumShouldMatch(1)
					.filter(QueryBuilders.rangeQuery("timestamp").gte(startTime).lte(endTime)));

			searchRequest.source(sourceBuilder);
			SearchResponse searchResponse = null;

			try {
				searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
			} catch (IOException e) {
				e.printStackTrace();
				HashMap<String, Object> result = new HashMap<>();
				result.put("total_count", 0);
				result.put("rows", new ArrayList<>());
				return new ResponseDTO(true, result, null);
			}

			SearchHits hits = searchResponse.getHits();
			hits.forEach(hit -> {
				try {
					JsonNode document = mapper.readTree(hit.getSourceAsString());
					jsonNodeList.add(document);
				} catch (IOException e) {
					e.printStackTrace();
				}
			});

			long totalHits = 0;
			if (searchResponse.getHits() != null) {
				TotalHits hit = searchResponse.getHits().getTotalHits();
				if (hit != null)
					totalHits = hit.value;
			}

			HashMap<String, Object> result = new HashMap<>();
			result.put("total_count", totalHits);
			result.put("rows", jsonNodeList);

			return new ResponseDTO(true, result, null);
		}

	}

	/**
	 * These method is use to get all bulk messages with added new header
	 *
	 * @param pipelineId
	 * @param nodeId
	 * @return
	 */
	@Override
	public ResponseDTO getMessagesOfNewHeaders(String pipelineId, String nodeId, String previousNodeId, int pageNumber,
			int pageSize) throws IOException {
		Optional<NodeConfigurationDataEntity> nodeConfigurationDataOptional = nodeConfigurationRepository
				.findByNodeId(nodeId);
		if (nodeConfigurationDataOptional.isEmpty()) {
			throw new CatsCustomException(new IllegalArgumentException(Constants.NODE_ID_NOT_EXIST),
					HttpStatus.NOT_FOUND.toString(), "data.does.not.exist");
		}
		List<JsonNode> jsonNodeList = new ArrayList<>();
		ObjectMapper mapper = new ObjectMapper();
		NodeConfigurationDataEntity nodeConfigurationData = nodeConfigurationDataOptional.get();
		String sampleIndexName = nodeConfigurationData.getSampleIndexName().toLowerCase();
		if (sampleIndexName == null) {
			throw new CatsCustomException(new IllegalArgumentException(Constants.INDEX_NOT_FOUND),
					HttpStatus.NOT_FOUND.toString(), "data.does.not.exist");
		}
		SearchRequest searchRequest = new SearchRequest();
		searchRequest.indices(sampleIndexName);

		SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
		int offset = pageNumber * pageSize;
		sourceBuilder.from(offset);
		sourceBuilder.size(pageSize);
		sourceBuilder.query(QueryBuilders.boolQuery());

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
				jsonNodeList.add(document);
			} catch (IOException e) {
				e.printStackTrace();
			}
		});

		long totalHits = 0;
		if (searchResponse.getHits() != null) {
			TotalHits hit = searchResponse.getHits().getTotalHits();
			if (hit != null)
				totalHits = hit.value;
		}
		HashMap<String, Object> result = new HashMap<>();
		result.put(Constants.TOTAL_COUNT, totalHits);
		result.put("normalisations_data", jsonNodeList);
		return new ResponseDTO(true, result, null);

	}

	/**
	 * These method is mainly used for getting the warehouse master data from DB
	 *
	 * @param pageNumber
	 * @param pageSize
	 * @return
	 */
	@Override
	public Map<String, Object> getWarehouseData(int pageNumber, int pageSize, String searchKey) {
		Pageable pageable = PageRequest.of(pageNumber, pageSize);
		Page<DataWarehouseMaster> allDataWarehouseData;
		if (searchKey == null || searchKey.isEmpty())
			allDataWarehouseData = dataWarehouseMasterRepository.findAll(pageable);
		else
			allDataWarehouseData = dataWarehouseMasterRepository.findByTitleContainingAllIgnoreCase(searchKey,
					pageable);

		Page<DataWarehouseDTO> map = allDataWarehouseData.map(this::convertToDTO);
		Map<String, Object> result = new HashMap<>();
		result.put(Constants.DATA_LAKE_GET_ALL_DATA, map.getContent());
		result.put(Constants.DATA_LAKE_PAGINATION_TOTAL_PAGES, map.getTotalPages());
		result.put(Constants.DATA_LAKE_PAGINATION_TOTAL_ELEMENTS, map.getTotalElements());
		return result;
	}

	/**
	 * These method is mainly used for setting the data for warehouse master data
	 */
	public DataWarehouseDTO convertToDTO(DataWarehouseMaster masterData) {

		DataWarehouseDTO dataWarehouseDTO = new DataWarehouseDTO();
		BeanUtils.copyProperties(masterData, dataWarehouseDTO);
		long totalIndices = 0;
		long indexSetCount = 0;
		long warehouseIndexSetCount = 0;
		double spaceUsedPercentage = 0;
		try {
			indexSetCount = warehouseIndexSetRepository.countByConnectionIdExists();
			warehouseIndexSetCount = warehouseIndexSetRepository.countByPipelineIdExists();
			totalIndices = indexSetCount + warehouseIndexSetCount;
			spaceUsedPercentage = dataLakesServiceImpl.getDiskSpaceLeftPercentage();

		} catch (Exception e) {
			throw new CatsCustomException(new IllegalArgumentException(Constants.ERROR_FETCHING_NODE),
					HttpStatus.INTERNAL_SERVER_ERROR.toString(), "error.fetching.node");
		}
		DataLakeTypeDTO dataLakeTypeDTO = new DataLakeTypeDTO();
		dataLakeTypeDTO.setType(masterData.getType());
		dataLakeTypeDTO.setIcon(masterData.getIcon());
		dataWarehouseDTO.setDataLakeType(dataLakeTypeDTO);
		DataWarehouseDTO.WarehouseIndex warehouseIndex = dataWarehouseDTO.new WarehouseIndex();
		warehouseIndex.setIndexSetCount(indexSetCount);
		warehouseIndex.setSecondaryIndexCount(warehouseIndexSetCount);
		warehouseIndex.setTotalIndexCount(totalIndices);
		dataWarehouseDTO.setIndex(warehouseIndex);
		dataWarehouseDTO.setSpaceUsed(String.valueOf(spaceUsedPercentage));
		dataWarehouseDTO.setId(masterData.getId());
		ConnectionMasterStatus status = null;
		if (ElasticIndexUtil.checkElasticStatus())
			status = connectorMasterStatusRepo.findByName(ConnectionStatusEnum.ACTIVE.getValue());
		else
			connectorMasterStatusRepo.findByName(ConnectionStatusEnum.ERROR.getValue());
		ConnectionListDTO.Status warehouseStatus = new ConnectionListDTO.Status();

		warehouseStatus.setStatusIcon(status != null ? status.getIcon() : "");
		warehouseStatus.setStatusName(status != null ? status.getName() : "");
		dataWarehouseDTO.setStatus(warehouseStatus);

		dataWarehouseDTO.setDataCategories(indexCreationService.findAllDataLakeCategory());

		try {

			dataWarehouseDTO.setLastIngestionTime(ElasticIndexUtil.getTimeAgo(
					ElasticIndexUtil.getLastWareHouseIngestionTime(getUniqueAliasesOfWareHouse(masterData.getId())),
					ZoneId.of("UTC")));
		} catch (Exception e) {
			dataWarehouseDTO.setLastIngestionTime(null);
		}

		return dataWarehouseDTO;
	}

	private String getFieldType(Object fieldProperties) {
		if (fieldProperties instanceof Map) {
			Map<String, Object> fieldMap = (Map<String, Object>) fieldProperties;
			if (fieldMap.containsKey("type")) {
				return fieldMap.get("type").toString();
			}
		}
		return "Unknown";
	}

	/**
	 * This service is made for download sample files for the keywords.
	 *
	 * @return
	 */
	@Override
	public void downloadSampleFile(HttpServletResponse response) {
		ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();

		try (ZipOutputStream zipOutputStream = new ZipOutputStream(byteArrayOutputStream)) {

			addFileToZip(zipOutputStream, Constants.FOR_CSV, csvfilePath);
			addFileToZip(zipOutputStream, Constants.FOR_JSON, jsonfilePath);
			addFileToZip(zipOutputStream, Constants.FOR_TXT, textfilePath);

		} catch (IOException e) {
			throw new CatsCustomException(new IllegalArgumentException(Constants.ZIP_CREATION_ERROR),
					HttpStatus.INTERNAL_SERVER_ERROR.toString(), "error.while.creating.zip");
		}

		response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + Constants.ZIP_FILE_NAME + "\"");
		response.setContentType("application/zip");

		try {
			response.getOutputStream().write(byteArrayOutputStream.toByteArray());
			response.getOutputStream().flush();
		} catch (IOException e) {
			throw new CatsCustomException(new IllegalArgumentException("Error while sending ZIP to the response"),
					HttpStatus.INTERNAL_SERVER_ERROR.toString(), "error.while.sending.zip");
		}
	}

	// Helper method to add a file to the ZIP using Resource
	private void addFileToZip(ZipOutputStream zipOutputStream, String zipEntryName, Resource fileResource)
			throws IOException {
		if (!fileResource.exists()) {
			throw new CatsCustomException(new IllegalArgumentException(Constants.FILE_NOT_FOUND),
					HttpStatus.INTERNAL_SERVER_ERROR.toString(), "file.not.found");
		}

		try (InputStream inputStream = fileResource.getInputStream()) {
			zipOutputStream.putNextEntry(new ZipEntry(zipEntryName));
			byte[] buffer = new byte[1024];
			int bytesRead;
			while ((bytesRead = inputStream.read(buffer)) != -1) {
				zipOutputStream.write(buffer, 0, bytesRead);
			}
			zipOutputStream.closeEntry();
		}
	}

	/**
	 * These method is use to search the keyword which respect to headers selected
	 * in normalization
	 *
	 * @param previousNodeId
	 * @param headerName
	 * @param searchName
	 * @return
	 */
	@Override
	public ResponseDTO getKeywordSuggestion(String previousNodeId, String headerName, String searchName) {
		Optional<NodeConfigurationDataEntity> nodeConfigurationDataOptional = nodeConfigurationRepository
				.findByNodeId(previousNodeId);
		if (nodeConfigurationDataOptional.isEmpty()) {
			throw new CatsCustomException(new IllegalArgumentException(Constants.NODE_ID_NOT_EXIST),
					HttpStatus.NOT_FOUND.toString(), "data.does.not.exist");
		}
		String customIndex = nodeConfigurationDataOptional.get().getSampleIndexName();
		ResponseDTO headerSuggestion = getHeaderSuggestion(customIndex, headerName, searchName);
		Map<String, Object> headervalues = (Map<String, Object>) headerSuggestion.getData();
		return new ResponseDTO(true, headervalues.get("header_values"), null);
	}

	private ResponseDTO getHeaderSuggestion(String indexName, String headerName, String searchValue) {
		String fieldName = headerName.toLowerCase();
		SearchRequest searchRequest = new SearchRequest();
		searchRequest.indices(indexName);

		SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
		if (searchValue != null && !searchValue.isEmpty()) {
			searchSourceBuilder.query(QueryBuilders.wildcardQuery(fieldName, "*" + searchValue + "*"));
		} else {
			searchSourceBuilder.query(QueryBuilders.existsQuery(fieldName));
		}

		List<CompositeValuesSourceBuilder<?>> sources = new ArrayList<>();
		TermsValuesSourceBuilder termsValuesSourceBuilder = new TermsValuesSourceBuilder(Constants.UNIQUE + fieldName)
				.field(fieldName).missingBucket(false);
		sources.add(termsValuesSourceBuilder);
		CompositeAggregationBuilder compositeAggregation = AggregationBuilders
				.composite(Constants.UNIQUE + fieldName, sources).size(500);

		searchSourceBuilder.aggregation(compositeAggregation);
		searchRequest.source(searchSourceBuilder);

		try {

			SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
			CompositeAggregation aggregation = searchResponse.getAggregations().get(Constants.UNIQUE + fieldName);
			List<String> uniqueValues = new ArrayList<>();
			for (CompositeAggregation.Bucket bucket : aggregation.getBuckets()) {
				Object keyValue = bucket.getKey().get(Constants.UNIQUE + fieldName);
				if (keyValue != null) {
					uniqueValues.add(keyValue.toString());
				}
			}

			Map<String, Object> finalResponse = new HashMap<>();
			finalResponse.put(Constants.HEADERS_VALUES, uniqueValues);
			finalResponse.put(Constants.TOTAL_COUNT, uniqueValues.size());
			return new ResponseDTO(true, finalResponse, null);
		} catch (IOException e) {
			throw new ElasticCustomException(e, HttpStatus.BAD_REQUEST.toString(), "connection.error");
		}
	}

	@Override
	public ResponseDTO save(GrokDTO grokDTO) {
		GrokEntity entity;
		// update case : as id is present then
		if (grokDTO.getId() != null && !grokDTO.getId().isEmpty()) {
			Optional<GrokEntity> optional = grokRepository.findById(grokDTO.getId());
			if (optional.isEmpty()) {
				throw new CatsCustomException(
						new IllegalArgumentException("Parsing Query corresponding to Id doesn't exist"),
						HttpStatus.NOT_FOUND.toString(), "parsing.logic.notfound");
			}
			entity = optional.get();
			entity.setName(grokDTO.getGrokName());
			entity.setPattern(grokDTO.getGrokPattern());
			entity = grokRepository.save(entity);
			Map<String, String> response = new HashMap<>();
			response.put("id", entity.getId());
			response.put("grokName", entity.getName());
			return new ResponseDTO(true, response, null);
		}

		// Save case: Check uniqueness
		if (!isLogicNameUnique(grokDTO.getGrokName())) {
			throw new CatsCustomException(new IllegalArgumentException(Constants.GROK_NAME_ALREADY_EXIST),
					HttpStatus.BAD_REQUEST.toString(), "grok.name.already.exists");
		}
		entity = new GrokEntity();
		entity.setName(grokDTO.getGrokName());
		entity.setPattern(grokDTO.getGrokPattern());
		entity = grokRepository.save(entity);
		Map<String, String> response = new HashMap<>();
		response.put("id", entity.getId());
		response.put("grokName", entity.getName());
		return new ResponseDTO(true, response, null);
	}

	@Override
	public boolean isLogicNameUnique(String grokName) {
		return grokRepository.findByName(grokName).isEmpty();
	}

	public Set<String> getUniqueAliasesOfWareHouse(String warehouseId) {
		try {
			Aggregation aggregation = Aggregation.newAggregation(
					Aggregation.match(Criteria.where("warehouse_id").is(warehouseId)), Aggregation.unwind("index_name"),
					Aggregation.group("index_name.alias"));

			AggregationResults<Document> results = mongoTemplate.aggregate(aggregation, "warehouse_index_set",
					Document.class);

			return results.getMappedResults().stream().map(doc -> doc.getString("_id")).collect(Collectors.toSet());
		} catch (Exception e) {
			e.printStackTrace();
			return Collections.emptySet();
		}
	}

    @Override
    public ResponseDTO getLogsOfIndex(String indexName, int page, int size) {
    	if (size <= 0) {
            size = 10;
        }
    	List<Map<String, Object>> rows = new ArrayList<>();
    	SearchRequest searchRequest = new SearchRequest(indexName.toLowerCase());
    	
    	SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
    	int offset = page * size;
    	sourceBuilder.from(offset);
    	sourceBuilder.size(size);
    	sourceBuilder.sort(Constants.TIME_STAMP, SortOrder.DESC);
    	sourceBuilder.fetchSource(new String[]{Constants.LOGID, Constants.TIME_STAMP, Constants.MESSAGE},null);
    	
    	searchRequest.source(sourceBuilder);
    	
    	SearchResponse searchResponse;
    	try {
    		searchResponse = restHighLevelClient.search(searchRequest,RequestOptions.DEFAULT);
    	} catch (Exception e) {
    		HashMap<String, Object> result = new HashMap<>();
    		result.put(Constants.COUNT, 0);
    		result.put(Constants.ROWS, rows);
    		return new ResponseDTO(true, result, null);
    	}
    	
    	SearchHits hits = searchResponse.getHits();
    	
    	hits.forEach(hit -> {
    		Map<String, Object> sourceAsMap = hit.getSourceAsMap();
    		if(sourceAsMap.containsKey(Constants.TIME_STAMP)) {
    			String timestamp =(String) sourceAsMap.get(Constants.TIME_STAMP);
    			String formattedTimestamp = LocatDateAndTimeUtils.localDateAndTime_8(timestamp);
    			sourceAsMap.put(Constants.TIME_STAMP, formattedTimestamp);
    		}
    		rows.add(sourceAsMap);
    	});
    	
    	long totalHits = 0;
    	if (hits.getTotalHits() != null) {
    		totalHits = hits.getTotalHits().value;
    	}
    	
    	HashMap<String, Object> result = new HashMap<>();
    	result.put(Constants.COUNT, totalHits);
    	result.put(Constants.ROWS, rows);
    	
    	return new ResponseDTO(true, result, null);
    }

    @Override
    public ResponseDTO getIndexDataWithTimestampUsingConectionName(String connectionName, int page, int size) {
    	if (size <= 0) {
            size = 10;
        }
        Map<String, Object> paginatedData = new HashMap<>();
        List<Map<String, Object>> filterData = new ArrayList<>();

        long now = System.currentTimeMillis();
        long fifteenMinutesAgo = now - (15 * 60 * 1000);
        BoolQueryBuilder finalQuery = QueryBuilders.boolQuery()
                .filter(QueryBuilders.termQuery(AdapterServiceConstants.CONNECTION_NAME ,connectionName))
                .filter(QueryBuilders.rangeQuery(Constants.TIME_STAMP).gte(fifteenMinutesAgo).lte(now)
            );

        MaxAggregationBuilder maxAgg = AggregationBuilders.max("latest_ts").field(Constants.TIME_STAMP);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        int offset = page * size;
        sourceBuilder.from(offset);
        sourceBuilder.size(size);
        sourceBuilder.query(finalQuery);
        sourceBuilder.sort(Constants.TIME_STAMP, SortOrder.DESC);
        sourceBuilder.aggregation(maxAgg);
        
        SearchRequest searchRequest = new SearchRequest(IndicesEnum.CONNECTION_DLQ.getValue());
        
        searchRequest.source(sourceBuilder);
        
        SearchResponse searchResponse;
        try {
        searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (Exception e) {
    		throw new CatsCustomException(
    				new IllegalArgumentException(e.getMessage()),
    				HttpStatus.BAD_REQUEST.toString(),
    				"data.does.not.exist"
    				);
    	}
        
        SearchHits hits = searchResponse.getHits();
        hits.forEach(hit -> {
        	Map<String, Object> sourceAsMap = hit.getSourceAsMap();
        	if(sourceAsMap.containsKey(Constants.TIME_STAMP)) {
    			long timestamp = (long) sourceAsMap.get(Constants.TIME_STAMP);
    			String formattedTimestamp = LocatDateAndTimeUtils.localDateAndTime_14(timestamp);
    			sourceAsMap.put(Constants.TIME_STAMP, formattedTimestamp);
    		}
        	filterData.add(sourceAsMap);
        });
        
        String lastStatusChangeTime = "";
        Max maxAggResult = searchResponse.getAggregations().get("latest_ts");
        if (maxAggResult != null && maxAggResult.getValue() != Double.NEGATIVE_INFINITY) {
            long latestTs = (long) maxAggResult.getValue();
            lastStatusChangeTime = LocatDateAndTimeUtils.localDateAndTime_14(latestTs);
        }
        
        long totalHits = hits.getTotalHits() != null ? hits.getTotalHits().value : 0;

        if (offset >= totalHits) {
            paginatedData.put(Constants.TOTAL_COUNT, totalHits);
            paginatedData.put(Constants.LAST_DETECTED, lastStatusChangeTime);
            paginatedData.put(Constants.FILTER_DATA, filterData);
            return new ResponseDTO(true, paginatedData, null);
        }
        
        paginatedData.put(Constants.TOTAL_COUNT, totalHits);
        paginatedData.put(Constants.LAST_DETECTED, lastStatusChangeTime);
        paginatedData.put(Constants.FILTER_DATA, filterData);
        return new ResponseDTO(true, paginatedData, null);
    }
}
