package com.in2it.cats.adapter.serviceImpl;

import java.io.IOException;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.apache.lucene.search.TotalHits;
import org.elasticsearch.action.admin.indices.alias.get.GetAliasesRequest;
import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.search.ClearScrollRequest;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.action.search.SearchScrollRequest;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.indices.GetIndexRequest;
import org.elasticsearch.client.indices.GetMappingsRequest;
import org.elasticsearch.client.indices.GetMappingsResponse;
import org.elasticsearch.cluster.metadata.MappingMetadata;
import org.elasticsearch.core.TimeValue;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.index.query.TermQueryBuilder;
import org.elasticsearch.search.Scroll;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.in2it.cats.adapter.config.SequenceGeneratorConfig;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.AvailableSchemasDTO;
import com.in2it.cats.adapter.dto.AvailableSchemasResponseDTO;
import com.in2it.cats.adapter.dto.CustomSchemaDTO;
import com.in2it.cats.adapter.dto.DataMapperDTO;
import com.in2it.cats.adapter.dto.DataPreviewDTO;
import com.in2it.cats.adapter.dto.DefaultHeadersDTO;
import com.in2it.cats.adapter.dto.IndexOverviewResponseDTO;
import com.in2it.cats.adapter.dto.ListOfSchemaDTO;
import com.in2it.cats.adapter.dto.MergeMapperTransformationDTO;
import com.in2it.cats.adapter.dto.PreviewDataRequestDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.RetentionPolicyDTO;
import com.in2it.cats.adapter.dto.SchemaDTO;
import com.in2it.cats.adapter.dto.SchemaHeaderDetailsDTO;
import com.in2it.cats.adapter.dto.SelectHeadersDTO;
import com.in2it.cats.adapter.dto.SelectHeadersResponseDTO;
import com.in2it.cats.adapter.dto.SelectedMapperInfoRequestDTO;
import com.in2it.cats.adapter.dto.SelectedMapperInformationDTO;
import com.in2it.cats.adapter.dto.SplitMapperTransformationDTO;
import com.in2it.cats.adapter.dto.WareHouseIndexRequestDTO;
import com.in2it.cats.adapter.dto.WarehousePreviewData;
import com.in2it.cats.adapter.entity.CustomSchemaEntity;
import com.in2it.cats.adapter.entity.DataMapperEntity;
import com.in2it.cats.adapter.entity.DataMapperEntity.HeaderInfo;
import com.in2it.cats.adapter.entity.DataMapperEntity.SchemaInfo;
import com.in2it.cats.adapter.entity.HeaderList;
import com.in2it.cats.adapter.entity.HeaderMappingList;
import com.in2it.cats.adapter.entity.Indices;
import com.in2it.cats.adapter.entity.MappingList;
import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;
import com.in2it.cats.adapter.entity.WarehouseIndexSetEntity;
import com.in2it.cats.adapter.enums.CatExceptionMessageEnum;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.exception.ElasticCustomException;
import com.in2it.cats.adapter.master.entity.DefaultHeadersEntity;
import com.in2it.cats.adapter.master.entity.MasterSchemaEntity;
import com.in2it.cats.adapter.master.entity.SchemaDetailsMaster;
import com.in2it.cats.adapter.repo.CustomSchemaRepository;
import com.in2it.cats.adapter.repo.DataMapperRepository;
import com.in2it.cats.adapter.repo.DefaultHeadersRepository;
import com.in2it.cats.adapter.repo.MasterSchemaRepository;
import com.in2it.cats.adapter.repo.NodeConfigurationRepository;
import com.in2it.cats.adapter.repo.SchemaDetailsMasterRepository;
import com.in2it.cats.adapter.repo.WarehouseIndexSetRepository;
import com.in2it.cats.adapter.service.DataMapperService;
import com.in2it.cats.adapter.util.ElasticIndexUtil;
import com.in2it.cats.adapter.v2.entity.ClassificationV2Entity;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DataMapperServiceImpl implements DataMapperService {

	private final SchemaDetailsMasterRepository schemaDetailsMasterRepository;

	private final CustomSchemaRepository customSchemaRepository;

	private final ModelMapper mapper;

	private final RestHighLevelClient restHighLevelClient;

	private final DefaultHeadersRepository defaultHeadersRepository;

	private final NodeConfigurationRepository nodeConfigurationRepository;

	private final DataMapperRepository dataMapperRepository;

	private final MasterSchemaRepository masterSchemaRepository;

	private final NodeConfigurationRepository nodeConfigRepo;

	private final SequenceGeneratorConfig sequenceGeneratorConfig;

	private final WarehouseIndexSetRepository warehouseIndexSetRepository;

	@Override
	public ResponseDTO getMasterSchemaList(List<String> sourceHeaders) {
		List<SchemaDetailsMaster> masterSchemas = schemaDetailsMasterRepository.findAll();
		List<SchemaDTO> schemas = masterSchemas.stream().map(schema -> mapToSchemaDto(schema, sourceHeaders)).toList();
		return new ResponseDTO(true, schemas, null);
	}

	private SchemaDTO mapToSchemaDto(SchemaDetailsMaster schema, List<String> sourceHeaders) {
		SchemaDTO schemaDTO = new SchemaDTO();
		Map<String, Integer> percentageList = matchSchema(sourceHeaders);
		if (!percentageList.isEmpty())
			schemaDTO.setMatchingPer(percentageList.get(schema.getSchemaName()));
		schemaDTO.setMapperCount(schema.getMappingList().size());
		schemaDTO.setSchemaDesc(schema.getSchemaDescription());
		schemaDTO.setSchemaName(schema.getSchemaName());
		return schemaDTO;
	}

	@Override
	public ResponseDTO saveCustomSchema(CustomSchemaDTO customSchemaDTO) {
		CustomSchemaEntity entity = new CustomSchemaEntity();
		entity.setPipelineId(customSchemaDTO.getPipelineId());
		entity.setNodeId(customSchemaDTO.getNodeId());
		entity.setSchemaName(customSchemaDTO.getSchemaName());
		entity.setIsActive(customSchemaDTO.getIsActive());
		entity.setDescription(customSchemaDTO.getDescription());

		if (customSchemaDTO.getDefaultHeaders() != null && !customSchemaDTO.getDefaultHeaders().isEmpty()) {
			List<CustomSchemaEntity.DefaultHeaders> entityHeaders = customSchemaDTO.getDefaultHeaders().stream()
					.map(dtoHeader -> {
						CustomSchemaEntity.DefaultHeaders entityHeader = new CustomSchemaEntity().new DefaultHeaders();
						entityHeader.setFields(dtoHeader.getFields());
						entityHeader.setDataType(dtoHeader.getDataType());
						entityHeader.setDescription(dtoHeader.getDescription());
						return entityHeader;
					}).toList();

			entity.setDefaultHeaders(entityHeaders);
		}
		CustomSchemaEntity customSchemaEntity = customSchemaRepository.save(entity);
		return new ResponseDTO(true, customSchemaEntity, null);
	}

	private Map<String, Integer> matchSchema(List<String> sourceHeader) {
		List<SchemaDetailsMaster> allSchemas = schemaDetailsMasterRepository.findAll();
		Map<String, Integer> schemaMatchPercentages = new HashMap<>();
		for (SchemaDetailsMaster schema : allSchemas) {
			List<HeaderList> headers = schema.getHeaderList();
			Set<String> schemaColumnNames = headers.stream().map(HeaderList::getColumnName).collect(Collectors.toSet());

			long matchedCount = sourceHeader.stream().filter(schemaColumnNames::contains).count();

			double matchPercentage = (double) matchedCount / sourceHeader.size() * 100;
			schemaMatchPercentages.put(schema.getSchemaName(), (int) Math.round(matchPercentage));
		}
		return schemaMatchPercentages;
	}

	@Override
	public ResponseDTO getSchemaDetails(String schemaName, int page, int size) {
		if (schemaName == null || schemaName.isBlank() || page < 0 || size <= 0) {
			throw new CatsCustomException(new IllegalArgumentException(Constants.INVALID_PAGINGNATION_DETAILS),
					HttpStatus.BAD_REQUEST.toString(), "invalid.request.parameters");
		}

		Map<String, Object> response = new HashMap<>();
		SchemaDetailsMaster schemaDetailsMaster = schemaDetailsMasterRepository.findBySchemaName(schemaName)
				.orElseThrow(() -> new CatsCustomException(new IllegalArgumentException(),
						HttpStatus.BAD_REQUEST.toString(), Constants.SCHEMA_DOSE_NOT_EXIST));
		List<HeaderList> headerList = schemaDetailsMaster.getHeaderList();
		if (headerList == null || headerList.isEmpty() || size <= 0 || page < 0) {
			response.put(Constants.TOTAL_COUNT, 0);
			response.put(Constants.SCHEMA_HEADERS_DETAIL, Collections.emptyList());
			return new ResponseDTO(true, response, null);
		}
		response.put(Constants.TOTAL_COUNT, headerList.size());

		int fromIndex = page * size;
		if (fromIndex >= headerList.size()) {
			response.put(Constants.SCHEMA_HEADERS_DETAIL, Collections.emptyList());
			return new ResponseDTO(true, response, null);
		}

		int toIndex = Math.min(fromIndex + size, headerList.size());
		headerList = headerList.subList(fromIndex, toIndex);

		List<SchemaHeaderDetailsDTO> headerDetails = headerList.stream()
				.map(headerDetail -> mapper.map(headerDetail, SchemaHeaderDetailsDTO.class)).toList();

		response.put(Constants.SCHEMA_HEADERS_DETAIL, headerDetails);
		return new ResponseDTO(true, response, null);
	}

	@Override
	public ResponseDTO getMapperList(List<String> schemaNames) {
		List<SchemaDetailsMaster> schemaDetailMasters = schemaDetailsMasterRepository
				.findAllBySchemaNameIn(schemaNames);

		Map<String, Long> mapperFieldCounts = schemaDetailMasters.stream()
				.filter(schema -> schema.getMappingList() != null).flatMap(schema -> schema.getMappingList().stream())
				.filter(mapping -> mapping.getHeaderMappingList() != null)
				.collect(Collectors.groupingBy(MappingList::getMapperName,
						Collectors.summingLong(mapping -> mapping.getHeaderMappingList().size())));
		List<Map<String, Object>> responseData = mapperFieldCounts.entrySet().stream().map(entry -> {
			Map<String, Object> map = new HashMap<>();
			map.put("mapper_name", entry.getKey());
			map.put("total_fields", entry.getValue() + " Fields");
			return map;
		}).toList();
		return new ResponseDTO(true, responseData, null);
	}

	@Override
	public ResponseDTO splitOperation(SplitMapperTransformationDTO dto) {
		try {
			LinkedHashMap<String, Integer> destMap = dto.getSplitHeaderIndexMapping();
			String escapedDelimiter = dto.getDelimiter().replace("\\", "\\\\").replace("\"", "\\\"");
			StringBuilder script = new StringBuilder();
			script.append("var splitArray = obj['").append(dto.getSourceHeader()).append("'].split('")
					.append(escapedDelimiter).append("'); ");

			for (Map.Entry<String, Integer> entry : destMap.entrySet()) {
				script.append(Constants.OBJECT_PREFIX).append(entry.getKey()).append("'] = splitArray[")
						.append(entry.getValue()).append("]; ");
			}

			return new ResponseDTO(true, script.toString().trim(), null);
		} catch (Exception e) {
			throw new CatsCustomException(e, HttpStatus.BAD_REQUEST.toString(), "script.error");
		}
	}

	@Override
	public ResponseDTO mergeOperation(MergeMapperTransformationDTO dto) {
		try {
			ArrayList<String> fields = dto.getSourceHeaderList();
			String delimiter = dto.getDelimiter();

			StringBuilder scriptBuilder = new StringBuilder("var mergeData = ");
			for (int i = 0; i < fields.size(); i++) {
				scriptBuilder.append("obj['").append(fields.get(i)).append("']");
				if (i < fields.size() - 1) {
					scriptBuilder.append(" + '").append(delimiter).append("' + ");
				}
			}
			scriptBuilder.append(";");
			scriptBuilder.append("obj['").append(dto.getDestinationHeader()).append("'] = mergeData;");

			return new ResponseDTO(true, scriptBuilder.toString(), null);
		} catch (Exception e) {
			throw new CatsCustomException(e, HttpStatus.BAD_REQUEST.toString(), "script.error");
		}
	}

	/**
	 * This service is made to get default headers for custom schema.
	 *
	 * @return ResponseDTO
	 */
	@Override
	public ResponseDTO getDefaultHeaders(int page, int size) {
		Pageable pageable = PageRequest.of(page, size);
		Page<DefaultHeadersEntity> allDefaultHeaders = defaultHeadersRepository.findAll(pageable);
		List<DefaultHeadersDTO> allDefaultHeadersResponse = new ArrayList<>();

		for (DefaultHeadersEntity defaultHeader : allDefaultHeaders.getContent()) {
			DefaultHeadersDTO defaultHeadersDTO = mapper.map(defaultHeader, DefaultHeadersDTO.class);
			allDefaultHeadersResponse.add(defaultHeadersDTO);
		}

		Map<String, Object> response = new HashMap<>();
		response.put(Constants.HTTP_HEADERS, allDefaultHeadersResponse);
		response.put(Constants.TOTAL_COUNT, allDefaultHeaders.getTotalElements());
		return new ResponseDTO(true, response, null);
	}

	/**
	 * This service is made to check the schema_name exists or not on elastic.
	 * 
	 * @param schemaName
	 *
	 * @return ResponseDTO
	 */
	@Override
	public ResponseDTO isSchemaNameExists(String schemaName) {

		boolean exists = false;
		try {
			GetIndexRequest request = new GetIndexRequest(schemaName);
			exists = restHighLevelClient.indices().exists(request, RequestOptions.DEFAULT);

		} catch (IOException e) {
			throw new ElasticCustomException(e, HttpStatus.BAD_REQUEST.toString(), "connection.error");
		}
		return new ResponseDTO(true, exists, null);

	}

	@Override
	public ResponseDTO isUniqueAliasName(String aliasName) {

		if (aliasName.length() < 8) {
			throw new CatsCustomException(
					new IllegalArgumentException(
							CatExceptionMessageEnum.SCHEMA_NAME_MUST_BE_8_OR_CHARACTER_LONG.getMessage()),
					CatExceptionMessageEnum.SCHEMA_NAME_MUST_BE_8_OR_CHARACTER_LONG.getErrorCode(),
					"invalid.request.parameters");
		}

		if (Character.isDigit(aliasName.charAt(0))) {
			throw new CatsCustomException(
					new IllegalArgumentException(
							CatExceptionMessageEnum.SCHEMA_NAME_CANNOT_START_WITH_NUMBERS.getMessage()),
					CatExceptionMessageEnum.SCHEMA_NAME_CANNOT_START_WITH_NUMBERS.getErrorCode(),
					"invalid.request.parameters");
		}

		if (!aliasName.matches("^[a-zA-Z][a-zA-Z0-9-]*$")) {
			throw new CatsCustomException(new IllegalArgumentException(
					CatExceptionMessageEnum.SCHEMA_NAME_ONLY_CONTAINS_ALPHANUMERIC_CHARS_AND_HYPHENS.getMessage()),
					CatExceptionMessageEnum.SCHEMA_NAME_ONLY_CONTAINS_ALPHANUMERIC_CHARS_AND_HYPHENS.getErrorCode(),
					"invalid.request.parameters");
		}

		GetAliasesRequest request = new GetAliasesRequest(aliasName.trim().toLowerCase());
		try {
			boolean existsAlias = restHighLevelClient.indices().existsAlias(request, RequestOptions.DEFAULT);
			if (existsAlias)
				return new ResponseDTO(true, false, null);
			return new ResponseDTO(true, true, null);
		} catch (IOException e) {
			throw new ElasticCustomException(e, HttpStatus.BAD_REQUEST.toString(), "connection.error");
		}
	}

	@Override
	public ResponseDTO getSourceHeader(String pipelineId, String nodeId) {
		Optional<NodeConfigurationDataEntity> nodeConfigurationData = nodeConfigurationRepository
				.findByNodeIdAndPipelineId(nodeId, pipelineId);
		List<Map<String, Object>> headerList = new ArrayList<>();
		if (nodeConfigurationData.isPresent()) {
			String sampleIndexName = nodeConfigurationData.get().getSampleIndexName();
			try {
				// for datatype
				GetMappingsRequest mappingsRequest = new GetMappingsRequest().indices(sampleIndexName);
				GetMappingsResponse mappingsResponse = null;
				try {
					mappingsResponse = restHighLevelClient.indices().getMapping(mappingsRequest,
							RequestOptions.DEFAULT);
				} catch (IOException e) {
					throw new ElasticCustomException(e, HttpStatus.BAD_REQUEST.toString(), "connection.error");
				}

				MappingMetadata metadata = mappingsResponse.mappings().get(sampleIndexName);
				Map<String, Object> mapping = metadata.sourceAsMap();
				Map<String, Object> properties = (Map<String, Object>) mapping.get(Constants.PROPERTIES);
				properties.remove(Constants.CONFIG);
				Map<String, String> dataTypes = propertiesFlatten(properties);
				//
				SearchRequest searchRequest = new SearchRequest(sampleIndexName);
				SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
				sourceBuilder.sort(Constants.TIME_STAMP, SortOrder.DESC);
				sourceBuilder.size(1);
				searchRequest.source(sourceBuilder);
				SearchResponse response = null;
				try {
					response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
				} catch (IOException e) {
					throw new ElasticCustomException(e, HttpStatus.BAD_REQUEST.toString(), "connection.error");
				}

				SearchHit[] searchHits = response.getHits().getHits();
				if (searchHits.length > 0) {
					Map<String, Object> sourceAsMap = response.getHits().getAt(0).getSourceAsMap();
					sourceAsMap.remove(Constants.CONFIG);
					headerList = headerFlatten(sourceAsMap);
					Set<String> existingHeaderNames = new HashSet<>();
					for (Map<String, Object> header : headerList) {
						String name = (String) header.get(Constants.HEADER_NAME);
						if (name != null) {
							existingHeaderNames.add(name);
						}
					}

					for (String fieldName : dataTypes.keySet()) {
						if (!existingHeaderNames.contains(fieldName)) {
							Map<String, Object> missingHeader = new HashMap<>();
							missingHeader.put(Constants.HEADER_NAME, fieldName);
							missingHeader.put(Constants.SAMPLE_VALUE, null);  // or use "" if you prefer empty string
							headerList.add(missingHeader);
						}
					}
					dataTypeMapping(dataTypes, headerList);
				}
			} catch (Exception e) {
				throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "retrieve.error.mssg");
			}
			return new ResponseDTO(true, headerList, null);
		}
		return new ResponseDTO(true, headerList, null);
	}

	private List<Map<String, Object>> headerFlatten(Map<String, Object> sourceAsMap) {
		List<Map<String, Object>> headerList = new ArrayList<>();
		Set<Map.Entry<String, Object>> entrySet = sourceAsMap.entrySet();
		Iterator<Map.Entry<String, Object>> iterator = entrySet.iterator();
		while (iterator.hasNext()) {
			Map.Entry<String, Object> entry = iterator.next();
			String currentKey = entry.getKey();
			Object value = entry.getValue();
			if (value instanceof Map) {
				List<Map<String, Object>> flattenHeaders = headerFlatten((Map<String, Object>) value);
				headerList.addAll(flattenHeaders);
				iterator.remove();
			} else if (value instanceof ArrayList) {

				Map<String, Object> combinedMap = ((List<?>) value).stream().filter(item -> item instanceof Map<?, ?>)
						.flatMap(item -> ((Map<?, ?>) item).entrySet().stream())
						.filter(entry1 -> entry.getKey() instanceof String)
						.collect(Collectors.toMap(entry1 -> entry.getKey(), Map.Entry::getValue, (v1, v2) -> v2));

				List<Map<String, Object>> flattenHeaders = headerFlatten(combinedMap);
				headerList.addAll(flattenHeaders);
				iterator.remove();

			} else {
				Map<String, Object> responseMap = new HashMap<>();
				responseMap.put(Constants.HEADER_NAME, currentKey);
				responseMap.put(Constants.SAMPLE_VALUE, value);
				headerList.add(responseMap);
				iterator.remove();
			}
		}
		return headerList;
	}

	private Map<String, String> propertiesFlatten(Map<String, Object> propertiesMap) {
		Map<String, String> response = new HashMap<>();
		for (Map.Entry<String, Object> entry : propertiesMap.entrySet()) {
			String fieldName = entry.getKey();
			Map<String, Object> fieldProps = (Map<String, Object>) entry.getValue();

			if (fieldProps.containsKey("type")) {
				String type = (String) fieldProps.get("type");
				if (type.equals("keyword")) { // In elasticSearch string dataType is treated as keyword.
					type = "String";
				}
				response.put(fieldName, type);
			}

			if (fieldProps.containsKey("properties")) {
				Map<String, Object> nestedProps = (Map<String, Object>) fieldProps.get("properties");
				Map<String, String> recursionData = propertiesFlatten(nestedProps);
				response.putAll(recursionData);
			}
		}
		return response;
	}

	private List<Map<String, Object>> dataTypeMapping(Map<String, String> propertiesMap,
			List<Map<String, Object>> headerList) {
		for (Map<String, Object> headerInfo : headerList) {
			if (propertiesMap.containsKey(headerInfo.get(Constants.HEADER_NAME))) {
				headerInfo.put(Constants.DATA_TYPE, propertiesMap.get(headerInfo.get(Constants.HEADER_NAME)));
			} else {
				headerInfo.put(Constants.DATA_TYPE, Constants.STRING);
			}
		}
		return headerList;
	}

	@Override
	public ResponseDTO saveDataMapper(DataMapperDTO dataMapperDTO) {

		Optional<NodeConfigurationDataEntity> existingNode = nodeConfigurationRepository
				.findByNodeId(dataMapperDTO.getNodeId());
		existingNode.ifPresent(node -> {
			if (node.getDataMapperEntity() != null)
				dataMapperRepository.delete(node.getDataMapperEntity());
			nodeConfigurationRepository.delete(node);
			ElasticIndexUtil.deleteIndex(node.getSampleIndexName());
		});

		DataMapperEntity dataMapperEntity = mapper.map(dataMapperDTO, DataMapperEntity.class);
		dataMapperEntity.setId(null);
		dataMapperEntity = dataMapperRepository.save(dataMapperEntity);

		NodeConfigurationDataEntity nodeConfigurationData = new NodeConfigurationDataEntity();
		if (existingNode.isPresent())
			nodeConfigurationData = existingNode.get();
		nodeConfigurationData.setPipelineId(dataMapperDTO.getPipelineId());
		nodeConfigurationData.setNodeId(dataMapperDTO.getNodeId());
		nodeConfigurationData.setPreviousNodeId(dataMapperDTO.getPreviousNodeId());
		nodeConfigurationData.setAction("mapped");
		nodeConfigurationData.setDataMapperEntity(dataMapperEntity);
		try {
			String customIndexName = executeTransformationAndSave(dataMapperDTO);
			nodeConfigurationData.setSampleIndexName(customIndexName);
			nodeConfigurationRepository.save(nodeConfigurationData);

		} catch (IOException e) {
			throw new CatsCustomException(new IllegalArgumentException("unable to process transformation"),
					HttpStatus.BAD_REQUEST.toString(), "transformation.unsupported");
		}

		return new ResponseDTO(true, "Fields mapped successfully!!!", null);
	}

	private String saveMasterShema(String schemaName) {

		if (masterSchemaRepository.findByFriendlyName(schemaName).isEmpty()) {

			String indexName = Constants.MASTER_SCHEMA_PREFIX.toLowerCase() + schemaName.toLowerCase() + Constants.DASH;
			indexName = sequenceGeneratorConfig.generateId(Constants.ELASTIC_SEQUENCE, Constants.MASTER_SCHEMA_SEQ,
					indexName, true) + Constants.MASTER_SCHEMA_SUFFIX;

			RetentionPolicyDTO retentionPolicyDTO = new RetentionPolicyDTO();
			retentionPolicyDTO.setWarehouseIndex(true);
			boolean isCreated = ElasticIndexUtil.checkAndCreateIndex(indexName.toLowerCase(), schemaName.toLowerCase(),
					retentionPolicyDTO);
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
				return indexName;
			}
		}
		return null;
	}

	/**
	 * This service is made to show data For Select Headers On Basis Of Schema.
	 * 
	 * @param selectHeadersDTO
	 *
	 * @return ResponseDTO
	 */
	@Override
	public ResponseDTO dataForSelectHeadersOnBasisOfSchema(SelectHeadersDTO selectHeadersDTO) {
		SelectHeadersResponseDTO response = new SelectHeadersResponseDTO();

		Optional<DataMapperEntity> schemas = dataMapperRepository
				.findByNodeIdAndPipelineId(selectHeadersDTO.getNodeId(), selectHeadersDTO.getPipelineId());
		List<SchemaInfo> schemaInfoList = new ArrayList<>();
		if (schemas.isPresent()) {
			schemaInfoList = schemas.get().getSchemas();
		}

		List<HeaderInfo> headers = null;
		int mappedFields = 0;
		int customFields = 0;
		List<Map<String, Object>> headerResponseList = new ArrayList<>();
		for (SchemaInfo schemaInfo : schemaInfoList) {
			if (schemaInfo.getSchemaName().equalsIgnoreCase(selectHeadersDTO.getSchemaName())) {
				headers = schemaInfo.getDataMappingInfo();
				break;
			}
		}
		for (HeaderInfo headerInfo : headers) {
			for (DataMapperEntity.DestinationHeader destinationHeader : headerInfo.getDestinationHeaders()) {
				Map<String, Object> resp = new HashMap<>();
				if (destinationHeader.isDestinationCustom()) {
					resp.put(Constants.FIELD_TYPE, Constants.FIELD_TYPE_CUSTOM);
					customFields++;
				} else {
					resp.put(Constants.FIELD_TYPE, Constants.FIELD_TYPE_MAPPED);
					mappedFields++;
				}
				resp.put(Constants.DATA_TYPE, destinationHeader.getDestinationDataType());
				resp.put(Constants.HEADER_NAME, destinationHeader.getDestinationName());
				resp.put(Constants.DESCRIPTION_FOR_INDEX, destinationHeader.getDescription());
				resp.put(Constants.SAMPLE_VALUE, destinationHeader.getDestinationData());
				headerResponseList.add(resp);
			}
		}

		if (selectHeadersDTO.getRequestFieldType() != null
				&& !selectHeadersDTO.getRequestFieldType().equalsIgnoreCase(Constants.FIELD_TYPE_TOTAL)) {
			List<Map<String, Object>> headerInfoList = new ArrayList<>();
			for (Map<String, Object> headerInfo : headerResponseList) {
				if (headerInfo.get("fieldType").toString().equalsIgnoreCase(selectHeadersDTO.getRequestFieldType()))
					headerInfoList.add(headerInfo);

			}
			headerResponseList = headerInfoList;
		}

		String searchText = selectHeadersDTO.getSearchKey();
		if (searchText != null && !searchText.trim().isEmpty()) {
			String searchLower = searchText.toLowerCase();
			headerResponseList = headerResponseList.stream().filter(h -> h.get("headerName") != null
					&& h.get("headerName").toString().toLowerCase().contains(searchLower)).toList();
		}

		response.setCount(customFields + mappedFields);
		response.setCustomFieldsCount(customFields);
		response.setMappedFieldsCount(mappedFields);

		if (headerResponseList.size() > (selectHeadersDTO.getPageSize() * selectHeadersDTO.getPageNumber())) {
			int endingIndex = (headerResponseList.size() < (selectHeadersDTO.getPageNumber() + 1)
					* selectHeadersDTO.getPageSize()) ? headerResponseList.size()
							: (selectHeadersDTO.getPageNumber() + 1) * selectHeadersDTO.getPageSize();
			List<Map<String, Object>> reponseHelper = headerResponseList
					.subList(selectHeadersDTO.getPageSize() * selectHeadersDTO.getPageNumber(), endingIndex);
			response.setHeaderList(reponseHelper);
			return new ResponseDTO(true, response, null);
		}
		response.setHeaderList(Collections.emptyList());
		return new ResponseDTO(true, response, null);
	}

	/**
	 * This service is made to show data on data preview page.
	 * 
	 * @param dataPreviewDTO
	 *
	 * @return ResponseDTO
	 */
	@Override
	public ResponseDTO dataPreviewForSchema(DataPreviewDTO dataPreviewDTO) {
		Optional<NodeConfigurationDataEntity> nodeConfigurationData = nodeConfigRepo
				.findByNodeIdAndPipelineId(dataPreviewDTO.getNodeId(), dataPreviewDTO.getPipelineId());
		if (!nodeConfigurationData.isEmpty()) {
			Map<String, Object> finalResponse = new HashMap<>();
			List<Map<String, Object>> responseHelper = new ArrayList<>();
			long totalCount = 0;
			try {
				int from = dataPreviewDTO.getPageNumber() * dataPreviewDTO.getPageSize();

				SearchRequest searchRequest = new SearchRequest(nodeConfigurationData.get().getSampleIndexName());
				QueryBuilder query = QueryBuilders.termQuery(Constants.SCHEMA_NAME, dataPreviewDTO.getSchemaName());
				SearchSourceBuilder sourceBuilder = new SearchSourceBuilder()
						.fetchSource(new String[] {}, new String[] { Constants.SCHEMA_NAME }).query(query).from(from)
						.size(dataPreviewDTO.getPageSize());

				searchRequest.source(sourceBuilder);

				SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

				if (response.getHits() != null) {
					TotalHits hit = response.getHits().getTotalHits();
					if (hit != null)
						totalCount = hit.value;
				}
				for (SearchHit hit : response.getHits().getHits()) {
					Map<String, Object> sourceMap = hit.getSourceAsMap();
					responseHelper.add(sourceMap);
				}

			} catch (IOException e) {
				throw new CatsCustomException(
						new IllegalArgumentException(CatExceptionMessageEnum.ELASTIC_IS_DOWN.getMessage()),
						CatExceptionMessageEnum.ELASTIC_IS_DOWN.getErrorCode(), "default.error.msg");
			}

			finalResponse.put(Constants.TOTAL_COUNT, totalCount);
			finalResponse.put(Constants.PREVIEW_DATA, responseHelper);
			return new ResponseDTO(true, finalResponse, null);
		} else {
			throw new CatsCustomException(
					new IllegalArgumentException(CatExceptionMessageEnum.DATA_NOT_FOUND.getMessage()),
					CatExceptionMessageEnum.DATA_NOT_FOUND.getErrorCode(), "data.not.present");
		}

	}

	/**
	 * This service is made to show selected Mapper Informations.
	 * 
	 * @param selectedMapperInfoRequestDTO
	 *
	 * @return ResponseDTO
	 */
	@Override
	public ResponseDTO selectedMapperInfo(SelectedMapperInfoRequestDTO selectedMapperInfoRequestDTO) {

		Map<String, Object> finalResponse = new HashMap<>();
		Optional<SchemaDetailsMaster> schemaDetailsMasterOptional = schemaDetailsMasterRepository
				.findBySchemaName(selectedMapperInfoRequestDTO.getSchemaName());

		if (schemaDetailsMasterOptional.isEmpty()) {
			throw new CatsCustomException(
					new IllegalArgumentException(CatExceptionMessageEnum.DATA_NOT_FOUND.getMessage()),
					CatExceptionMessageEnum.DATA_NOT_FOUND.getErrorCode(), "data.not.present");
		}

		SchemaDetailsMaster schemaDetailsMaster = schemaDetailsMasterOptional.get();

		Optional<MappingList> matchingMapper = schemaDetailsMaster.getMappingList().stream()
				.filter(m -> m.getMapperName().equalsIgnoreCase(selectedMapperInfoRequestDTO.getMapperName()))
				.findFirst();

		if (matchingMapper.isEmpty()) {
			finalResponse.put(Constants.TOTAL_COUNT, 0);
			finalResponse.put(Constants.DATA_KEY, Collections.emptyList());
			return new ResponseDTO(true, finalResponse, null);
		}

		List<HeaderMappingList> fullList = matchingMapper.get().getHeaderMappingList();

		List<SelectedMapperInformationDTO> customObjectList = fullList.stream()
				.map(h -> new SelectedMapperInformationDTO(h.getSourceColumnName(), h.getDestinationColumnName(),
						h.getDescription()))
				.toList();
		finalResponse.put(Constants.TOTAL_COUNT, customObjectList.size());
		finalResponse.put(Constants.DATA_KEY, customObjectList);
		return new ResponseDTO(true, finalResponse, null);
	}

	@Override
	public ResponseDTO availableSchemasForSelection(AvailableSchemasDTO availableSchemasDTO) {
		NodeConfigurationDataEntity nodeConfigurationDataEntity = nodeConfigRepo
				.findByNodeIdAndPipelineId(availableSchemasDTO.getPreviousNodeId(), availableSchemasDTO.getPipelineId())
				.orElseThrow(() -> new CatsCustomException(
						new IllegalArgumentException(CatExceptionMessageEnum.DATA_NOT_FOUND.getMessage()),
						CatExceptionMessageEnum.DATA_NOT_FOUND.getErrorCode(), "data.not.present"));
		DataMapperEntity dataMapperEntity = nodeConfigurationDataEntity.getDataMapperEntity();
		ClassificationV2Entity classificationV2Entity = nodeConfigurationDataEntity.getClassificationV2Entity();

		List<AvailableSchemasResponseDTO> response = new ArrayList<>();
		if (dataMapperEntity != null) {
			List<SchemaInfo> schemaInfoList = dataMapperEntity.getSchemas();
			if (schemaInfoList.isEmpty())
				throw new CatsCustomException(
						new IllegalArgumentException(CatExceptionMessageEnum.SCHEMA_INFO_NOT_FOUND.getMessage()),
						CatExceptionMessageEnum.SCHEMA_INFO_NOT_FOUND.getErrorCode(), "data.not.present");

			String searchKey = availableSchemasDTO.getSearchKey();
			boolean isSearchActive = searchKey != null && !searchKey.trim().isEmpty();
			String searchLower = isSearchActive ? searchKey.trim().toLowerCase() : null;

			response = schemaInfoList.stream().map(SchemaInfo::getSchemaName)
					.filter(name -> !isSearchActive || (name != null && name.toLowerCase().contains(searchLower)))
					.map(schemaName -> {
						AvailableSchemasResponseDTO availableSchemasResponseDTO = new AvailableSchemasResponseDTO();
						availableSchemasResponseDTO.setSchemaName(schemaName);
						availableSchemasResponseDTO.setCustom(true);
						masterSchemaRepository.findByFriendlyName(schemaName).ifPresent(master -> {
							availableSchemasResponseDTO.setIndexName(master.getIndexName());
							availableSchemasResponseDTO.setCustom(false);
						});

						return availableSchemasResponseDTO;
					}).toList();

		} else if (classificationV2Entity != null) {

			List<ClassificationV2Entity.Schema> selectedSchemas = classificationV2Entity.getSelectedSchemas();
			if (selectedSchemas.isEmpty())
				throw new CatsCustomException(
						new IllegalArgumentException(CatExceptionMessageEnum.SCHEMA_INFO_NOT_FOUND.getMessage()),
						CatExceptionMessageEnum.SCHEMA_INFO_NOT_FOUND.getErrorCode(), "data.not.present");

			response = selectedSchemas.stream().map(schema -> {
				AvailableSchemasResponseDTO availableSchemasResponseDTO = new AvailableSchemasResponseDTO();
				availableSchemasResponseDTO.setSchemaName(schema.getSchemaName());
				availableSchemasResponseDTO.setCustom(schema.getSchemaName().toLowerCase().endsWith("_cs"));
				availableSchemasResponseDTO.setIndexName(schema.getSchemaId());
				return availableSchemasResponseDTO;
			}).toList();

		}

		return new ResponseDTO(true, response, null);
	}

	/**
	 * This method create index for warehouse if it is not present and save the
	 * warehouse node.
	 */
	@Override
	public ResponseDTO createWarehouseSchema(WareHouseIndexRequestDTO wareHouseIndexRequestDTO) {

		WarehouseIndexSetEntity warehouseIndexSet = new WarehouseIndexSetEntity();
		List<Indices> indicesList = new ArrayList<>();
		WarehouseIndexSetEntity wareHouseIsPresent = warehouseIndexSetRepository
				.findByPipelineId(wareHouseIndexRequestDTO.getPipelineId());

		if (wareHouseIsPresent != null)
			warehouseIndexSet = wareHouseIsPresent;

		String connectionId = wareHouseIndexRequestDTO.getConnectionId();
		List<WareHouseIndexRequestDTO.Indices> schemas = wareHouseIndexRequestDTO.getSchemas();
		String indexName;

		for (WareHouseIndexRequestDTO.Indices schema : schemas) {
			Indices indices = new Indices();
			if (schema.getSchemaName().toLowerCase().endsWith("_cs")) {
				indexName = Constants.MASTER_SCHEMA_PREFIX.toLowerCase() + connectionId.toLowerCase() + Constants.DASH;
				indexName = sequenceGeneratorConfig.generateId(Constants.ELASTIC_SEQUENCE, connectionId, indexName,
						true) + Constants.MASTER_SCHEMA_SUFFIX;
				RetentionPolicyDTO retentionPolicyDTO = new RetentionPolicyDTO();
				retentionPolicyDTO.setWarehouseIndex(true);
				boolean indexResponse = ElasticIndexUtil.checkAndCreateIndex(indexName,
						schema.getSchemaName().toLowerCase(), retentionPolicyDTO);
				if (!indexResponse) {
					for (com.in2it.cats.adapter.entity.Indices indeces : warehouseIndexSet.getIndicesList()) {
						if (indeces.getAlias().equalsIgnoreCase(schema.getSchemaName())) {
							indexName = indeces.getIndexName();
							break;
						}
					}
				}
			} else {
				indexName = saveMasterShema(schema.getSchemaName().toLowerCase());
				if (indexName == null) {
					MasterSchemaEntity masterSchema = masterSchemaRepository
							.findByFriendlyName(schema.getSchemaName().toLowerCase())
							.orElseThrow(() -> new CatsCustomException(
									new IllegalArgumentException(CatExceptionMessageEnum.DATA_NOT_FOUND.getMessage()),
									CatExceptionMessageEnum.DATA_NOT_FOUND.getErrorCode(), "data.not.present"));
					indexName = masterSchema.getIndexName();
				}
			}
			indices.setAlias(schema.getSchemaName());
			indices.setCustom(schema.isCustom());
			indices.setProcessDataInsert(schema.isProcessDataInsert());
			indices.setIndexName(indexName);
			indicesList.add(indices);
		}
		warehouseIndexSet.setWarehouseId(wareHouseIndexRequestDTO.getWarehouseId());
		warehouseIndexSet.setPipelineId(wareHouseIndexRequestDTO.getPipelineId());
		warehouseIndexSet.setShards(Constants.SHARDS);
		warehouseIndexSet.setReplicas(Constants.REPLICAS);
		warehouseIndexSet.setRefresh_interval(Constants.REFRESH_INTERVAL);
		warehouseIndexSet.setMaxSegments(Constants.MAXSEGMENTS);
		warehouseIndexSet.setNodeId(wareHouseIndexRequestDTO.getNodeId());
		warehouseIndexSet.setIndicesList(indicesList);
		WarehouseIndexSetEntity saveIndex = warehouseIndexSetRepository.save(warehouseIndexSet);
		Optional<NodeConfigurationDataEntity> existingNode = nodeConfigurationRepository
				.findByNodeId(wareHouseIndexRequestDTO.getNodeId());
		NodeConfigurationDataEntity nodeConfigurationData = new NodeConfigurationDataEntity();

		if (existingNode.isPresent())
			nodeConfigurationData = existingNode.get();

		nodeConfigurationData.setWarehouseIndexSetEntity(saveIndex);
		nodeConfigurationData.setPipelineId(wareHouseIndexRequestDTO.getPipelineId());
		nodeConfigurationData.setNodeId(wareHouseIndexRequestDTO.getNodeId());
		nodeConfigurationData.setPreviousNodeId(wareHouseIndexRequestDTO.getPreviousNodeId());
		nodeConfigurationData.setAction(Constants.WAREHOUSE_ACTION);
		nodeConfigurationRepository.save(nodeConfigurationData);
		return new ResponseDTO(true, "warehouse schema created successfully", null);
	}

	@Override
	public ResponseDTO getPreviewData(PreviewDataRequestDTO dataRequestDTO, int page, int size) {

		NodeConfigurationDataEntity nodeConfig = nodeConfigRepo
				.findByNodeIdAndPipelineId(dataRequestDTO.getNodeId(), dataRequestDTO.getPipelineId())
				.orElseThrow(() -> new CatsCustomException(
						new IllegalArgumentException(CatExceptionMessageEnum.DATA_NOT_FOUND.getMessage()),
						CatExceptionMessageEnum.DATA_NOT_FOUND.getErrorCode(), "data.not.present"));
		String sampleIndexName = nodeConfig.getSampleIndexName();
		String schemaName = dataRequestDTO.getSchemaName();
		List<Map<String, Object>> response = new ArrayList<>();
		SearchRequest searchRequest = new SearchRequest(sampleIndexName);
		SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

		TermQueryBuilder termQuery = QueryBuilders.termQuery(Constants.SCHEMA_NAME, schemaName);
		sourceBuilder.fetchSource(new String[] {}, new String[] { Constants.SCHEMA_NAME });
		sourceBuilder.query(termQuery);
		sourceBuilder.from(page * size);
		sourceBuilder.size(size);
		sourceBuilder.sort(Constants.TIME_STAMP, SortOrder.DESC);

		searchRequest.source(sourceBuilder);
		LinkedHashMap<String, Object> finalResponse = new LinkedHashMap<>();
		SearchResponse searchResponse;
		try {
			searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

			for (SearchHit hit : searchResponse.getHits()) {
				Map<String, Object> data = hit.getSourceAsMap();
				data.values().removeIf(Objects::isNull);
				response.add(data);
			}

			long totalHits = 0;
			if (searchResponse.getHits() != null) {
				TotalHits hits = searchResponse.getHits().getTotalHits();
				if (hits != null)
					totalHits = hits.value;
			}

			finalResponse.put(Constants.COUNT, totalHits);
		} catch (IOException e) {
			throw new ElasticCustomException(e, HttpStatus.BAD_REQUEST.toString(), "connection.error");
		}
		finalResponse.put(Constants.PREVIEW_DATA, response);
		return new ResponseDTO(true, finalResponse, null);

	}

	/**
	 * These method is for performing the transformation operation case-1 : when
	 * transformation is null so it will directly mapper (source-->destination)
	 * case-2: when transformation is not null so based on transformation pattern
	 * like split and merge operation will be perform.
	 * 
	 * @param dto
	 * @throws IOException
	 */
	public String executeTransformationAndSave(DataMapperDTO dto) throws IOException {
		Optional<NodeConfigurationDataEntity> nodeConfig = nodeConfigurationRepository
				.findByNodeIdAndPipelineId(dto.getPreviousNodeId(), dto.getPipelineId());
		if (!nodeConfig.isPresent()) {
			throw new CatsCustomException(
					new IllegalArgumentException("Node config not found for nodeId: " + dto.getNodeId()),
					HttpStatus.NOT_FOUND.toString(), "node.id.error");
		}

		String sourceIndex = nodeConfig.get().getSampleIndexName();
		String newIndexName = dto.getNodeId() + "_" + UUID.randomUUID() + "_mapper";

		Scroll scroll = new Scroll(TimeValue.timeValueMinutes(1L));
		SearchRequest searchRequest = new SearchRequest(sourceIndex).scroll(scroll);
		List<Map<String, Object>> transformedDocuments = new ArrayList<>();

		if (dto.getSchemas() != null) {
			for (DataMapperDTO.SchemaInfoDTO schema : dto.getSchemas()) {
				SearchSourceBuilder sourceBuilder = new SearchSourceBuilder().fetchSource((String) null, null)
						.size(100);
				searchRequest.source(sourceBuilder);

				SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
				String scrollId = searchResponse.getScrollId();
				SearchHit[] searchHits = searchResponse.getHits().getHits();

				while (searchHits != null && searchHits.length > 0) {
					for (SearchHit hit : searchHits) {
						Map<String, Object> sourceMap = hit.getSourceAsMap();
						Map<String, Object> transformedMap = new HashMap<>(sourceMap);
						String timestamp = (String) sourceMap.get("timestamp");

						if (schema.getDataMappingInfo() != null) {
							for (DataMapperDTO.HeaderInfoDTO mappingInfo : schema.getDataMappingInfo()) {
								List<DataMapperDTO.SourceHeaderDTO> sourceHeaders = mappingInfo.getSourceHeaders();
								List<DataMapperDTO.DestinationHeaderDTO> destinationHeaders = mappingInfo
										.getDestinationHeaders();

								if (mappingInfo.getDataTransformation() == null) {
									// Direct Mapping
									if (sourceHeaders != null && destinationHeaders != null
											&& sourceHeaders.size() == destinationHeaders.size()) {
										for (int i = 0; i < sourceHeaders.size(); i++) {
											Object val = sourceMap.get(sourceHeaders.get(i).getSourceName());
											if (val != null) {
												transformedMap.put(destinationHeaders.get(i).getDestinationName(),
														val.toString());
											}
											// Remove source field
											transformedMap.remove(sourceHeaders.get(i).getSourceName());
										}
									}
								} else {
									// Transformation
									String operationType = mappingInfo.getDataTransformation()
											.getTransformationOperation().getOperationType();

									if ("merge".equalsIgnoreCase(operationType)) {
										DataMapperDTO.MergeOperation mergeOp = mappingInfo.getDataTransformation()
												.getTransformationOperation().getMergeOperation();
										String delimiter = (mergeOp != null && mergeOp.getDelimeter() != null)
												? mergeOp.getDelimeter()
												: " ";

										if (sourceHeaders != null && destinationHeaders != null
												&& destinationHeaders.size() == 1) {
											String mergedValue = sourceHeaders.stream()
													.map(header -> sourceMap.get(header.getSourceName()))
													.filter(Objects::nonNull).map(Object::toString)
													.collect(Collectors.joining(delimiter));

											transformedMap.put(destinationHeaders.get(0).getDestinationName(),
													mergedValue);

											for (DataMapperDTO.SourceHeaderDTO sourceHeader : sourceHeaders) {
												transformedMap.remove(sourceHeader.getSourceName());
											}
										}

									} else if ("split".equalsIgnoreCase(operationType)) {
										if (sourceHeaders != null && !sourceHeaders.isEmpty()) {
											Object valObj = sourceMap.get(sourceHeaders.get(0).getSourceName());
											if (valObj != null) {
												DataMapperDTO.SplitOperation splitOp = mappingInfo
														.getDataTransformation().getTransformationOperation()
														.getSplitOperation();
												String delimiter = splitOp.getDelimeter();
												List<DataMapperDTO.SplitFieldMapping> fieldMappings = splitOp
														.getFieldsMapping();

												String[] splitParts = valObj.toString().split(Pattern.quote(delimiter));

												for (DataMapperDTO.SplitFieldMapping fieldMap : fieldMappings) {
													Integer partIndex = fieldMap.getPart();
													String mapToField = fieldMap.getMapTo();

													if (partIndex != null && mapToField != null
															&& partIndex < splitParts.length) {
														transformedMap.put(mapToField, splitParts[partIndex]);
													}
												}

												transformedMap.remove(sourceHeaders.get(0).getSourceName());
											}
										}
									}
								}
							}
						}
						transformedMap.put(Constants.SCHEMA_NAME, schema.getSchemaName());
						transformedMap.put(Constants.TIME_STAMP, timestamp);

						List<String> nestedKeysToFlatten = Arrays.asList("firstLayer", "secondLayer", "scripted");
						for (String nestedKey : nestedKeysToFlatten) {
							Object nestedValue = transformedMap.remove(nestedKey);
							if (nestedValue instanceof Map) {
								Map<?, ?> nestedMap = (Map<?, ?>) nestedValue;
								for (Map.Entry<?, ?> entry : nestedMap.entrySet()) {
									if (entry.getKey() != null) {
										transformedMap.put(entry.getKey().toString(), entry.getValue());
									}
								}
							}
						}
						transformedMap.remove("config");
						transformedDocuments.add(transformedMap);
					}

					SearchScrollRequest scrollRequest = new SearchScrollRequest(scrollId).scroll(scroll);
					searchResponse = restHighLevelClient.scroll(scrollRequest, RequestOptions.DEFAULT);
					scrollId = searchResponse.getScrollId();
					searchHits = searchResponse.getHits().getHits();
				}

				ClearScrollRequest clearScrollRequest = new ClearScrollRequest();
				clearScrollRequest.addScrollId(scrollId);
				restHighLevelClient.clearScroll(clearScrollRequest, RequestOptions.DEFAULT);
			}
		}

		ElasticIndexUtil.customIndexCreation(newIndexName);

		BulkRequest bulkRequest = new BulkRequest();
		for (Map<String, Object> doc : transformedDocuments) {
			IndexRequest indexRequest = new IndexRequest(newIndexName).source(doc);
			bulkRequest.add(indexRequest);
		}
		restHighLevelClient.bulk(bulkRequest, RequestOptions.DEFAULT);
		return newIndexName;
	}

	@Override
	public ResponseDTO getWarehouseIndexOverview(String pipelineId, int page, int size) {
		WarehouseIndexSetEntity indexSet = warehouseIndexSetRepository.findByPipelineId(pipelineId);
		if (indexSet == null) {
			throw new CatsCustomException(
					new IllegalArgumentException(CatExceptionMessageEnum.SCHEMA_INFO_NOT_FOUND.getMessage()),
					CatExceptionMessageEnum.SCHEMA_INFO_NOT_FOUND.getErrorCode(), "data.not.present");
		}

		List<Indices> filteredIndices = indexSet.getIndicesList().stream().filter(Indices::isProcessDataInsert)
				.toList();

		int fromIndex = Math.max(0, Math.min(page * size, filteredIndices.size()));
		int toIndex = Math.min(fromIndex + size, filteredIndices.size());
		List<Indices> paginatedIndices = filteredIndices.subList(fromIndex, toIndex);

		List<IndexOverviewResponseDTO> overviewDTOs = paginatedIndices.stream().map(index -> {
			IndexOverviewResponseDTO dto = new IndexOverviewResponseDTO();
			dto.setIndexId(index.getIndexName());
			dto.setSchemaName(index.getAlias());
			dto.setSchemaType(index.isCustom() ? Constants.CUSTOM : Constants.MASTER);
			return dto;
		}).toList();

		return new ResponseDTO(true,
				Map.of(Constants.INDICES, overviewDTOs, Constants.TOTAL_COUNT, overviewDTOs.size()), null);
	}

	@Override
	public ResponseDTO getSchemaHeaderDetails(String schemaName) {
		if (schemaName == null || schemaName.isBlank()) {
			throw new CatsCustomException(new IllegalArgumentException(Constants.INVALID_SCHEMA_NAME),
					HttpStatus.BAD_REQUEST.toString(), "invalid.request.parameters");
		}
		Map<String, Object> response = new HashMap<>();
		SchemaDetailsMaster schemaDetailsMaster = schemaDetailsMasterRepository.findBySchemaName(schemaName)
				.orElseThrow(() -> new CatsCustomException(new IllegalArgumentException(),
						HttpStatus.BAD_REQUEST.toString(), Constants.SCHEMA_DOSE_NOT_EXIST));
		List<HeaderList> headerList = schemaDetailsMaster.getHeaderList();
		List<SchemaHeaderDetailsDTO> schemaHeaderDetailsList = headerList.stream().map(e -> {
			SchemaHeaderDetailsDTO schemaHeaderDetailsDTO = new SchemaHeaderDetailsDTO();
			schemaHeaderDetailsDTO.setColumnName(e.getColumnName());
			schemaHeaderDetailsDTO.setDataType(e.getDataType());
			schemaHeaderDetailsDTO.setActive(e.isActive());
			schemaHeaderDetailsDTO.setColumnDescription(e.getColumnDescription());
			return schemaHeaderDetailsDTO;
		}).toList();
		response.put(Constants.SCHEMA_HEADERS_DETAIL, schemaHeaderDetailsList);
		return new ResponseDTO(true, response, null);
	}

	/**
	 * These method is for previewing the warehouse data
	 * 
	 * @param warehousePreviewData
	 * @param page
	 * @param size
	 * @return
	 */
	@Override
	public ResponseDTO getPreviewDataForWareHouse(WarehousePreviewData warehousePreviewData, int page, int size) {

		NodeConfigurationDataEntity nodeConfig = nodeConfigRepo
				.findByNodeIdAndPipelineId(warehousePreviewData.getPreviousNodeId(),
						warehousePreviewData.getPipelineId())
				.orElseThrow(() -> new CatsCustomException(
						new IllegalArgumentException(CatExceptionMessageEnum.DATA_NOT_FOUND.getMessage()),
						CatExceptionMessageEnum.DATA_NOT_FOUND.getErrorCode(), "data.not.present"));
		String sampleIndexName = nodeConfig.getSampleIndexName();
		String schemaName = warehousePreviewData.getSchemaName();
		List<Map<String, Object>> response = new ArrayList<>();
		SearchRequest searchRequest = new SearchRequest(sampleIndexName);
		SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

		TermQueryBuilder termQuery = QueryBuilders.termQuery("schemaName", schemaName);
		sourceBuilder.fetchSource(new String[] {}, new String[] { "schemaName" });
		sourceBuilder.query(termQuery);
		sourceBuilder.from(page * size);
		sourceBuilder.size(size);
		sourceBuilder.sort(Constants.TIME_STAMP, SortOrder.DESC);

		searchRequest.source(sourceBuilder);
		LinkedHashMap<String, Object> finalResponse = new LinkedHashMap<>();
		SearchResponse searchResponse;
		try {
			searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

			for (SearchHit hit : searchResponse.getHits()) {
				Map<String, Object> data = hit.getSourceAsMap();
				data.values().removeIf(Objects::isNull);
				response.add(data);
			}
			long totalHits = 0;
			if (searchResponse.getHits() != null) {
				TotalHits hit = searchResponse.getHits().getTotalHits();
				if (hit != null)
					totalHits = hit.value;
			}
			finalResponse.put(Constants.COUNT, totalHits);
		} catch (Exception e) {
			throw new ElasticCustomException(e, HttpStatus.BAD_REQUEST.toString(), "connection.error");
		}
		finalResponse.put(Constants.PREVIEW_DATA, response);
		return new ResponseDTO(true, finalResponse, null);

	}

	@Override
	public ResponseDTO getSchemaHeder(String schemaName) {

		if (schemaName == null || schemaName.isBlank()) {
			throw new CatsCustomException(new IllegalArgumentException(Constants.INVALID_SCHEMA_NAME),
					HttpStatus.BAD_REQUEST.toString(), "invalid.request.parameters");
		}
		SchemaDetailsMaster schemaDetailsMaster = schemaDetailsMasterRepository.findBySchemaName(schemaName)
				.orElseThrow(() -> new CatsCustomException(new IllegalArgumentException(),
						HttpStatus.BAD_REQUEST.toString(), Constants.SCHEMA_DOSE_NOT_EXIST));
		List<HeaderList> headerList = schemaDetailsMaster.getHeaderList();
		List<String> listOfHeader = headerList.stream().map(HeaderList::getColumnName).toList();

		return new ResponseDTO(true, Map.of("header", listOfHeader), null);
	}

	@Override
	public ResponseDTO getListSchemaHeder(ListOfSchemaDTO schemaNames) {
		if (schemaNames == null || schemaNames.getSchemaName().isEmpty()) {
			throw new CatsCustomException(new IllegalArgumentException(Constants.INVALID_SCHEMA_NAME),
					HttpStatus.BAD_REQUEST.toString(), "invalid.request.parameters");
		}
		List<SchemaDetailsMaster> schemaDetailMasters = schemaDetailsMasterRepository
				.findAllBySchemaNameIn(schemaNames.getSchemaName());
		Set<String> listOfHeader = schemaDetailMasters.stream()
				.flatMap(schemaHeader -> schemaHeader.getHeaderList().stream()).map(HeaderList::getColumnName).collect(Collectors.toSet());
		return new ResponseDTO(true, Map.of("header", listOfHeader), null);
	}
}
