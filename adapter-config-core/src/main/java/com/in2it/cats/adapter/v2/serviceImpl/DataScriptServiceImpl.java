package com.in2it.cats.adapter.v2.serviceImpl;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.lucene.search.TotalHits;
import org.elasticsearch.action.bulk.BulkItemResponse;
import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.bulk.BulkResponse;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortBuilders;
import org.elasticsearch.search.sort.SortOrder;
import org.elasticsearch.xcontent.XContentType;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.in2it.cats.adapter.config.UUIDUtils;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.CustomIndexDataRequestDTO;
import com.in2it.cats.adapter.dto.DataScriptDTO;
import com.in2it.cats.adapter.dto.IndexDataRequestDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.SimplifiedDataDTO;
import com.in2it.cats.adapter.dto.SimplifiedRowDTO;
import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;
import com.in2it.cats.adapter.enums.SampleIndexSuffixEnum;
import com.in2it.cats.adapter.enums.ScriptLanguage;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.exception.ElasticCustomException;
import com.in2it.cats.adapter.repo.NodeConfigurationRepository;
import com.in2it.cats.adapter.repo.v2.DataScriptRepository;
import com.in2it.cats.adapter.repo.v2.DefaultScriptMasterRepository;
import com.in2it.cats.adapter.util.ElasticIndexUtil;
import com.in2it.cats.adapter.util.ScriptUtil;
import com.in2it.cats.adapter.v2.dto.ScriptLanguageResponseDTO;
import com.in2it.cats.adapter.v2.dto.ScriptResponse;
import com.in2it.cats.adapter.v2.dto.ValidateScriptRequestDTO;
import com.in2it.cats.adapter.v2.entity.DataScriptEntity;
import com.in2it.cats.adapter.v2.service.DataScriptService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DataScriptServiceImpl implements DataScriptService {

	public static final Logger logger = LogManager.getLogger(DataScriptServiceImpl.class);
	private final DefaultScriptMasterRepository defaultScriptMasterRepository;

	private final ModelMapper mapper;

	private final NodeConfigurationRepository nodeConfigurationRepository;

	private final DataScriptRepository dataScriptRepository;

	private final DataParsingServiceImpl dataParsingServiceImpl;

	private final ObjectMapper objectMapper;

	private final RestHighLevelClient restHighLevelClient;

	@Override
	public ResponseDTO getSourceDataWithTimestamp(CustomIndexDataRequestDTO requestDTO) {
		String indexName = requestDTO.getNodeId() + "_" + UUIDUtils.generateId()
				+ SampleIndexSuffixEnum.SCRIPT.getValue();
		Optional<NodeConfigurationDataEntity> nodeConfig = nodeConfigurationRepository
				.findByNodeId(requestDTO.getNodeId());
		boolean isUpdated = true;
		if (requestDTO.getIndexName() != null && !requestDTO.getIndexName().isEmpty()) {
			if (nodeConfig.isPresent()) {
				isUpdated = false;
				NodeConfigurationDataEntity entityData = nodeConfig.get();
				String sampleIndexName = entityData.getSampleIndexName();
				ElasticIndexUtil.deleteCustomIndex(sampleIndexName);
				entityData.setSampleIndexName(indexName);
				Optional<DataScriptEntity> scripts = dataScriptRepository
						.findById(entityData.getDataScriptEntity().getId());
				if (!scripts.get().getSourceIndexName().equals(requestDTO.getIndexName())) {
					if (scripts.isPresent()) {
						scripts.get().setSourceIndexName(requestDTO.getIndexName());
						dataScriptRepository.save(scripts.get());
					}
				}
				nodeConfigurationRepository.save(entityData);
			}
		}
		// when api hit first time
		if (nodeConfig.isEmpty()) {
			isUpdated = false;
			NodeConfigurationDataEntity nodeEntity = new NodeConfigurationDataEntity();
			nodeEntity.setPipelineId(requestDTO.getPipelineId());
			nodeEntity.setNodeId(requestDTO.getNodeId());
			nodeEntity.setPreviousNodeId(requestDTO.getPreviousNodeId());
			nodeEntity.setAction("script");
			nodeEntity.setSampleIndexName(indexName);

			DataScriptEntity scripts = new DataScriptEntity();
			scripts.setSourceIndexName(requestDTO.getIndexName());
			scripts = dataScriptRepository.save(scripts);
			nodeEntity.setDataScriptEntity(scripts);
			nodeConfigurationRepository.save(nodeEntity);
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

			if (requestDTO.getIndexName() == null || requestDTO.getIndexName().isEmpty()) {

				Optional<NodeConfigurationDataEntity> nodeConfigurationData = nodeConfigurationRepository
						.findByNodeId(requestDTO.getPreviousNodeId());
				if (nodeConfigurationData.isPresent()) {
					requestDTO.setIndexName(nodeConfigurationData.get().getSampleIndexName());
				}
			}
			boolean transferData = ElasticIndexUtil.transferData(requestDTO.getIndexName(), indexName,
					requestDTO.getStartTime(), requestDTO.getEndTime());
			if (transferData) {
				indexDataWithTimestamp = dataParsingServiceImpl.getIndexDataWithTimestamp(reIndexDataRequestDTO);
			}
		} else {

			logger.info("Index '{}' already exits.", indexName);
			indexDataWithTimestamp = dataParsingServiceImpl.getIndexDataWithTimestamp(reIndexDataRequestDTO);

		}

		Map<String, Object> dataMap = objectMapper
				.convertValue(indexDataWithTimestamp != null ? indexDataWithTimestamp.getData() : Map.of(), Map.class);
		List<Map<String, Object>> originalRows = (List<Map<String, Object>>) dataMap.get("rows");

		List<SimplifiedRowDTO> simplifiedRows = originalRows.stream()
				.map(row -> new SimplifiedRowDTO((String) row.get("message"), (String) row.get("logid"),
						(String) row.get("timestamp")))
				.toList();

		SimplifiedDataDTO simplifiedData = new SimplifiedDataDTO(((Number) dataMap.get("count")).intValue(),
				simplifiedRows, (String) dataMap.get("search_after_key"));

		return new ResponseDTO(true, simplifiedData, null);
	}

	@Override
	public ResponseDTO getAllScriptLanguages() {
		List<ScriptLanguageResponseDTO> scriptLanguages = defaultScriptMasterRepository.findAll().stream()
				.map(scriptLanguage -> mapper.map(scriptLanguage, ScriptLanguageResponseDTO.class)).toList();
		return new ResponseDTO(true, scriptLanguages, null);
	}

	@Override
	public ResponseDTO getScriptedData(String nodeId, int page, int size) {

		NodeConfigurationDataEntity nodeConfig = nodeConfigurationRepository.findByNodeId(nodeId)
				.orElseThrow(() -> new CatsCustomException(
						new IllegalArgumentException("Node config not found for nodeId: " + nodeId),
						HttpStatus.NOT_FOUND.toString(), "node.id.error"));
		String sampleIndexName = nodeConfig.getSampleIndexName();

		List<JsonNode> jsonNodeList = new ArrayList<>();
		ObjectMapper mapper = new ObjectMapper();

		SearchRequest searchRequest = new SearchRequest();
		searchRequest.indices(sampleIndexName);

		SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
		int safePage = Math.max(page, 1);
		int from = (safePage - 1) * size;
		sourceBuilder.from(from);
		sourceBuilder.size(size);

		sourceBuilder.sort(Constants.TIME_STAMP, SortOrder.DESC);

		BoolQueryBuilder boolQuery = QueryBuilders.boolQuery().must(QueryBuilders.matchQuery(Constants.ISPARSE, true));
		sourceBuilder.query(boolQuery);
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

		for (SearchHit hit : hits.getHits()) {
			try {
				JsonNode document = mapper.readTree(hit.getSourceAsString());

				if (document.has(Constants.CONFIG)) {
					((ObjectNode) document).remove(Constants.CONFIG);
				}

				if (document.has(Constants.SCRIPTED)) {
					JsonNode scriptJsonNode = document.get(Constants.SCRIPTED);
					((ObjectNode) document).remove(Constants.SCRIPTED);
					if (!scriptJsonNode.isEmpty()) {
						((ObjectNode) document).putAll((ObjectNode) scriptJsonNode);
					}
				}

				jsonNodeList.add(document);

			} catch (IOException e) {
				e.printStackTrace();
			}
		}

		long totalHits = 0;
		if (searchResponse.getHits() != null) {
			TotalHits hit = searchResponse.getHits().getTotalHits();
			if (hit != null)
				totalHits = hit.value;
		}
		HashMap<String, Object> result = new HashMap<>();
		result.put(Constants.TOTAL_COUNT, totalHits);
		result.put(Constants.ROWS, jsonNodeList);
		return new ResponseDTO(true, result, null);

	}

	@Override
	public ResponseDTO validateScript(ValidateScriptRequestDTO validateScriptRequestDTO) {
		NodeConfigurationDataEntity nodeConfigurationDataEntity = nodeConfigurationRepository
				.findByNodeId(validateScriptRequestDTO.getNodeId()).orElseThrow();
		String sampleIndexName = nodeConfigurationDataEntity.getSampleIndexName();

		SearchRequest searchRequest = new SearchRequest(sampleIndexName);
		SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
		searchSourceBuilder.sort(SortBuilders.fieldSort(Constants.TIME_STAMP).order(SortOrder.DESC));
		searchSourceBuilder.size(1);
		searchSourceBuilder.query(QueryBuilders.matchAllQuery());
		searchRequest.source(searchSourceBuilder);
		Map<String, Object> doc = new HashMap<>();

		try {
			SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
			if (searchResponse.getHits().getHits().length > 0) {
				SearchHit hit = searchResponse.getHits().getHits()[0];
				doc = hit.getSourceAsMap();
			}
		} catch (Exception e) {
			throw new ElasticCustomException(new IllegalArgumentException("Error executing search request"),
					HttpStatus.INTERNAL_SERVER_ERROR.toString(), "unable.to.fetch.data");
		}

		ScriptResponse scriptResponse = ScriptUtil.executeScript(validateScriptRequestDTO.getScript(), doc,
				ScriptLanguage.fromValue(validateScriptRequestDTO.getLanguage()));
		if (!scriptResponse.isSuccess()) {
			throw new CatsCustomException(new IllegalArgumentException("Error in provided script"),
					HttpStatus.BAD_REQUEST.toString(), "invalid.script");
		}
		return new ResponseDTO(scriptResponse.getOutput() != null, null, null);
	}

	@Override
	public ResponseDTO testAndRunScript(ValidateScriptRequestDTO validateScriptRequestDTO) {
		String searchAfterKey = null;
		final int size = 100;

		NodeConfigurationDataEntity nodeConfig = nodeConfigurationRepository
				.findByNodeId(validateScriptRequestDTO.getNodeId())
				.orElseThrow(() -> new CatsCustomException(
						new IllegalArgumentException(
								"Node config not found for nodeId: " + validateScriptRequestDTO.getNodeId()),
						HttpStatus.NOT_FOUND.toString(), "node.id.error"));

		String sampleIndexName = nodeConfig.getSampleIndexName();

		do {
			SearchRequest searchRequest = new SearchRequest(sampleIndexName);
			SearchSourceBuilder sourceBuilder = new SearchSourceBuilder().size(size).sort("timestamp", SortOrder.DESC);

			if (searchAfterKey != null) {
				try {
					long searchAfterTimestamp = Long.parseLong(searchAfterKey);
					sourceBuilder.searchAfter(new Object[] { searchAfterTimestamp });
				} catch (NumberFormatException e) {
					logger.warn("Invalid searchAfterKey: {}", searchAfterKey);
					break;
				}
			}

			searchRequest.source(sourceBuilder);

			try {
				SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
				SearchHits hits = searchResponse.getHits();
				SearchHit[] hitArray = hits.getHits();

				if (hitArray.length == 0) {
					break;
				}

				processBatch(hitArray, sampleIndexName, validateScriptRequestDTO);

				Object[] sortValues = hitArray[hitArray.length - 1].getSortValues();
				searchAfterKey = (sortValues.length > 0) ? String.valueOf(sortValues[0]) : null;

			} catch (IOException e) {
				throw new CatsCustomException(new IllegalArgumentException(e.getMessage()),
						HttpStatus.BAD_REQUEST.toString(), "invalid.script");
			}

		} while (searchAfterKey != null);

		return new ResponseDTO(true, "script applied successfully..", null);
	}

	private void processBatch(SearchHit[] hits, String indexName, ValidateScriptRequestDTO validateScriptRequestDTO) {
		BulkRequest bulkRequest = new BulkRequest();

		for (SearchHit hit : hits) {
			try {
				Map<String, Object> updatedDocument = processDocument(hit, validateScriptRequestDTO.getScript(),
						validateScriptRequestDTO.getLanguage());

				if (updatedDocument != null) {
					IndexRequest indexRequest = new IndexRequest(indexName).id(hit.getId()).source(updatedDocument,
							XContentType.JSON);
					bulkRequest.add(indexRequest);
				}

			} catch (Exception e) {
				logger.error("Error processing document ID: {}", hit.getId(), e);
			}
		}

		if (bulkRequest.numberOfActions() > 0) {
			try {
				BulkResponse bulkResponse = restHighLevelClient.bulk(bulkRequest, RequestOptions.DEFAULT);
				handleBulkResponse(bulkResponse);
			} catch (IOException e) {
				logger.error("Bulk update failed", e);
				throw new ElasticCustomException(new IllegalArgumentException("Bulk update failed"),
						HttpStatus.INTERNAL_SERVER_ERROR.toString(), "elasticsearch.bulk.failure");
			}
		}
	}

	private Map<String, Object> processDocument(SearchHit hit, String script, String language) {
		Map<String, Object> doc = hit.getSourceAsMap();
		if (doc == null) {
			logger.warn("Document source is null for ID: {}", hit.getId());
			return null;
		}

		try {
			ScriptResponse scriptResponse = ScriptUtil.executeScript(script, doc, ScriptLanguage.fromValue(language));
			Map<String, Object> config = (Map<String, Object>) doc.get("config");
			if (config == null) {
				config = new HashMap<>();
				doc.put("config", config);
			}

			if (scriptResponse.getOutput() != null) {
				if (doc.containsKey("scripted"))
					doc.remove("scripted");
				doc.put("scripted", scriptResponse.getOutput());
				config.put("isParse", true);
			} else {
				if (doc.containsKey("scripted"))
					doc.remove("scripted");
				config.put("isParse", false);
			}

		} catch (Exception e) {
			logger.error("Error executing script for document ID: {}", hit.getId(), e);
		}

		return doc;
	}

	private void handleBulkResponse(BulkResponse response) {
		if (response.hasFailures()) {
			for (BulkItemResponse item : response.getItems()) {
				if (item.isFailed()) {
					logger.error("Failed to update document {}: {}", item.getId(), item.getFailureMessage());
				}
			}
		}
	}

	@Override
//	public ResponseDTO saveScriptDetails(DataScriptDTO dataScriptDTO) {
//		DataScriptEntity dataScriptEntity = objectMapper.convertValue(dataScriptDTO, DataScriptEntity.class);
//	
//		Optional<DataScriptEntity> scriptData = dataScriptRepository.findByPipelineIdAndNodeId(dataScriptDTO.getPipelineId(), dataScriptDTO.getNodeId());
//		if(scriptData.isPresent()) {
//			dataScriptEntity.setId(scriptData.get().getId());
//		}
//		
//		dataScriptRepository.save(dataScriptEntity);
//
//        Optional<NodeConfigurationDataEntity> nodeConfigurationDataEntityOptional = nodeConfigurationRepository.findByNodeIdAndPipelineId(dataScriptDTO.getNodeId(), dataScriptDTO.getPipelineId());
//
//        if (nodeConfigurationDataEntityOptional.isPresent()) {
//            NodeConfigurationDataEntity nodeConfigurationDataEntity = nodeConfigurationDataEntityOptional.get();
//            nodeConfigurationDataEntity.setDataScriptEntity(dataScriptEntity);
//            nodeConfigurationRepository.save(nodeConfigurationDataEntity);
//        }
//        return new ResponseDTO(true, "Node save successfully!", null);
//	}

	public ResponseDTO saveScriptDetails(DataScriptDTO dataScriptDTO) {
		DataScriptEntity dataScriptEntity = objectMapper.convertValue(dataScriptDTO, DataScriptEntity.class);
		Optional<NodeConfigurationDataEntity> nodeConfigurationDataEntityOptional = nodeConfigurationRepository
				.findByNodeIdAndPipelineId(dataScriptDTO.getNodeId(), dataScriptDTO.getPipelineId());
		Optional<DataScriptEntity> scriptData = dataScriptRepository
				.findById(nodeConfigurationDataEntityOptional.get().getDataScriptEntity().getId());

		if (scriptData.equals(scriptData)) {
			dataScriptEntity.setId(scriptData.get().getId());
		}
		dataScriptRepository.save(dataScriptEntity);
		if (nodeConfigurationDataEntityOptional.isPresent()) {
			NodeConfigurationDataEntity nodeConfigurationDataEntity = nodeConfigurationDataEntityOptional.get();
			nodeConfigurationDataEntity.setDataScriptEntity(dataScriptEntity);
			nodeConfigurationRepository.save(nodeConfigurationDataEntity);
		}
		return new ResponseDTO(true, "Node save successfully!", null);
	}

}
