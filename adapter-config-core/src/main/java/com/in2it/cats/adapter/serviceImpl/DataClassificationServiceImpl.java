package com.in2it.cats.adapter.serviceImpl;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.elasticsearch.xcontent.XContentType;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.LogDataPreviewDTO;
import com.in2it.cats.adapter.dto.ParseUnparseRequestDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.entity.ClassificationEntity;
import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.exception.ElasticCustomException;
import com.in2it.cats.adapter.master.entity.ClassificationCondition;
import com.in2it.cats.adapter.master.entity.GroupByMaster;
import com.in2it.cats.adapter.master.entity.MetricCategory;
import com.in2it.cats.adapter.repo.ClassificationConditionRepository;
import com.in2it.cats.adapter.repo.GroupByRepository;
import com.in2it.cats.adapter.repo.MetricCategoryRepository;
import com.in2it.cats.adapter.repo.NodeConfigurationRepository;
import com.in2it.cats.adapter.service.DataClassificationService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DataClassificationServiceImpl implements DataClassificationService {

	private final ClassificationConditionRepository classificationConditionRepository;

	private final MetricCategoryRepository metricCategoryRepository;

	private final RestHighLevelClient restHighLevelClient;

	private final NodeConfigurationRepository nodeConfigurationRepository;

	private final GroupByRepository groupByRepository;

	/**
	 * This service method use to get all classification condition dropdown
	 *
	 * @return List of condition
	 */

	@Override
	public ResponseDTO getAllClassificationCondition() {

		List<ClassificationCondition> allCondition = classificationConditionRepository.findAll();

		return new ResponseDTO(true, allCondition, null);
	}

	/**
	 * This service method use to get all the bucket data for classification
	 *
	 * @param nodeId
	 * @param previousNodeId
	 * @param page
	 * @param size
	 * @return
	 */
	@Override
	public Map<String, Object> getClassificationBucketData(String nodeId, String previousNodeId, int page, int size) {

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
		int offset = page * size;
		sourceBuilder.from(offset);
		sourceBuilder.size(size);
		sourceBuilder.query(QueryBuilders.boolQuery());

		searchRequest.source(sourceBuilder);

		SearchResponse searchResponse = null;
		try {
			searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
		} catch (Exception e) {
			HashMap<String, Object> result = new HashMap<>();
			result.put("total_count", 0);
			result.put("rows", new ArrayList<>());
			return result;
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
		return result;
	}

	/**
	 * This service method use to get all the headers
	 *
	 * @param nodeId
	 * @param previousNodeId
	 * @return
	 */
	public void classifyLogData(List<ClassificationEntity.ConfigurationDetails> details, String indexName) {
		try {
			Scroll scroll = new Scroll(TimeValue.timeValueMinutes(1));
			String scrollId = null;
			for (ClassificationEntity.ConfigurationDetails detail : details) { // to get each detail one by one to match
																				// and add in classification headers
				List<ClassificationEntity.QueryData> queryData = detail.getQueryData(); // get all query data

				ArrayList<String> metricCategory = new ArrayList<>();
				ArrayList<String> metricType = new ArrayList<>();
				String groupBy = null;

				BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
				for (ClassificationEntity.QueryData data : queryData) { // loop to get each query data one by one to
																		// match and add in classification headers
					BoolQueryBuilder dataQuery = buildConditionQuery(data);
					if (data.getLogic() != null && !data.getLogic().isEmpty()) {
						applyLogicalOperator(boolQuery, data.getLogic(), dataQuery);
					} else {
						boolQuery = dataQuery;
					}
				}
				// metricCategory
				if (detail.getMetricesCategory() != null && !detail.getMetricesCategory().isEmpty()) {
					for (ClassificationEntity.MetricCategory metric : detail.getMetricesCategory()) {
						metricCategory.add(metric.getMetricCategoryName());
					}
				}

				// metricType
				if (detail.getMetricesCategory() != null) {
					for (ClassificationEntity.MetricCategory metric : detail.getMetricesCategory()) {
						if (metric.getMetricType() != null && !metric.getMetricType().isEmpty()) {
							for (ClassificationEntity.MetricType metricTypeItem : metric.getMetricType()) {
								metricType.add(metricTypeItem.getMetricTypeName());
							}
						}
					}
				}
				// groupBy
				if (detail.getGroupBy() != null && !detail.getGroupBy().isEmpty()) {
					groupBy = detail.getGroupBy();
				}

				Map<String, Object> classifiedData = new HashMap<>();
				classifiedData.put("classification", "Classified");
				classifiedData.put("metric_category", metricCategory);
				classifiedData.put("metric_types", metricType);
				classifiedData.put("group_by", groupBy);

				SearchRequest searchRequest = new SearchRequest(indexName);
				SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
				sourceBuilder.query(boolQuery);

				sourceBuilder.size(2500);
				searchRequest.scroll(scroll);
				searchRequest.source(sourceBuilder);
				SearchResponse searchResponse = null;
				try {
					searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
				} catch (IOException e) {
					throw new ElasticCustomException(e, HttpStatus.BAD_REQUEST.toString(), Constants.CONNECTION_ERROR);
				}
				scrollId = searchResponse.getScrollId();

				while (searchResponse.getHits().getHits().length > 0) {
					SearchHit[] hits = searchResponse.getHits().getHits();
					processClassifiedData(hits, indexName, classifiedData);
					SearchScrollRequest scrollRequest = new SearchScrollRequest(scrollId);
					scrollRequest.scroll(scroll);
					try {
						searchResponse = restHighLevelClient.scroll(scrollRequest, RequestOptions.DEFAULT);
					} catch (IOException e) {
						throw new ElasticCustomException(e, HttpStatus.BAD_REQUEST.toString(),
								Constants.CONNECTION_ERROR);
					}
					scrollId = searchResponse.getScrollId();
				}
			}
			if (scrollId != null)
				clearScroll(scrollId);
		} catch (Exception e) {
			throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "fail.to.search.logs");
		}
	}

	private void processClassifiedData(SearchHit[] hits, String indexName, Map<String, Object> classifiedData) {
		BulkRequest bulkRequest = new BulkRequest();
		for (SearchHit hit : hits) {
			String docId = hit.getId();
			Map<String, Object> data = hit.getSourceAsMap();
			data.putAll(classifiedData);
			IndexRequest indexRequest = new IndexRequest(indexName).id(docId).source(data, XContentType.JSON);
			bulkRequest.add(indexRequest);

		}

		bulkRequest.setRefreshPolicy(WriteRequest.RefreshPolicy.WAIT_UNTIL);
		if (bulkRequest.requests() != null && !bulkRequest.requests().isEmpty()) {
			try {
				restHighLevelClient.bulk(bulkRequest, RequestOptions.DEFAULT);
			} catch (IOException e) {
				throw new ElasticCustomException(e, HttpStatus.BAD_REQUEST.toString(), Constants.CONNECTION_ERROR);
			}
		}
	}

	private BoolQueryBuilder buildConditionQuery(ClassificationEntity.QueryData queryData) {
		BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
		if (queryData.getCondition().equals((Constants.CONTAINS))) {
			for (String value : queryData.getKeywords()) {
				boolQuery.should(QueryBuilders.wildcardQuery(queryData.getHeader(), "*" + value + "*"));
			}
			boolQuery.minimumShouldMatch(1);
			return boolQuery;
		} else if (queryData.getCondition().equals((Constants.MATCHES))) {
			return boolQuery.must(QueryBuilders.termsQuery(queryData.getHeader(), queryData.getKeywords()));
		} else if (queryData.getCondition().equals(Constants.DOES_NOT_CONTAIN)) {
			for (String value : queryData.getKeywords()) {
				boolQuery.mustNot(QueryBuilders.wildcardQuery(queryData.getHeader(), "*" + value + "*"));
			}
			return boolQuery;
		} else if (queryData.getCondition().equals(Constants.DOES_NOT_MATCH)) {
			return boolQuery.mustNot(QueryBuilders.termsQuery(queryData.getHeader(), queryData.getKeywords()));
		} else {
			return boolQuery;
		}
	}

	private void applyLogicalOperator(BoolQueryBuilder boolQuery, String logical, QueryBuilder query) {
		switch (logical) {
		case "AND":
			boolQuery.must(query);
			break;
		case "OR":
			boolQuery.should(query);
			break;
		case "NOT":
			boolQuery.mustNot(query);
			break;
		}
	}

	@Override
	public ResponseDTO metricCategoryAndTypeDropDown() {
		List<MetricCategory> metricCategories = metricCategoryRepository.findAll();
		return new ResponseDTO(true, metricCategories, null);
	}

	@Override
	public ResponseDTO groupByDropDown() {
		List<String> groupByList = groupByRepository.findAll().stream().map(GroupByMaster::getName).toList();

		return new ResponseDTO(true, groupByList, null);
	}

	@Override
	public ResponseDTO getPreviewMessages(LogDataPreviewDTO previewDTO) {

		Map<String, Object> response = new HashMap<>();

		Optional<NodeConfigurationDataEntity> nodeConfig = nodeConfigurationRepository
				.findByNodeId(previewDTO.getNodeId());
		String sampleIndexName = null;
		if (nodeConfig.isPresent()) {
			sampleIndexName = nodeConfig.get().getSampleIndexName();
		}
		List<Map<String, Object>> finalPrevievMessages = new ArrayList<>();
		SearchRequest searchRequest = new SearchRequest(sampleIndexName);
		SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
		searchSourceBuilder.sort(Constants.TIME_STAMP, SortOrder.DESC);
		searchRequest.source(searchSourceBuilder);
		BoolQueryBuilder boolQuery = QueryBuilders.boolQuery()
				.must(QueryBuilders.termQuery(Constants.PARSER_VALUE, previewDTO.getParserValue()))
				.must(QueryBuilders.termQuery(Constants.ISPARSE, true))
				.must(QueryBuilders.termQuery(Constants.BUCKET_NAME, previewDTO.getBucketName()));
		if (!previewDTO.isDataPreview()) {
			boolQuery.mustNot(QueryBuilders.existsQuery(Constants.SECOND_LAYER));
		}
		searchSourceBuilder.query(boolQuery);
		int offset = previewDTO.getPage() * previewDTO.getSize();
		searchSourceBuilder.from(offset);
		searchSourceBuilder.size(previewDTO.getSize());

		searchRequest.source(searchSourceBuilder);
		try {
			SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
			SearchHit[] hits = searchResponse.getHits().getHits();
			for (SearchHit searchHit : hits) {
				Map<String, Object> previewMessage = searchHit.getSourceAsMap();
				previewMessage.remove(Constants.CONFIG);
				Map<String, Object> firstlayerData = (Map<String, Object>) previewMessage.get(Constants.FIRST_LAYER);
				if (firstlayerData != null && !firstlayerData.isEmpty()) {
					previewMessage.putAll(firstlayerData);
				}

				previewMessage.remove(Constants.FIRST_LAYER);
				if (previewDTO.isDataPreview()) {
					if (previewMessage.containsKey(Constants.SECOND_LAYER)) {
						Map<String, Object> secondLayerData = (Map<String, Object>) previewMessage
								.get(Constants.SECOND_LAYER);
						previewMessage.putAll(secondLayerData);
						finalPrevievMessages.add(previewMessage);
					}
				} else {

					finalPrevievMessages.add(previewMessage);
				}
				if (previewMessage.containsKey(Constants.SECOND_LAYER)) {
					previewMessage.remove(Constants.SECOND_LAYER);
				}

			}
			long totalHits = 0;
			if (searchResponse.getHits() != null) {
				TotalHits hit = searchResponse.getHits().getTotalHits();
				if (hit != null)
					totalHits = hit.value;
			}
			response.put(Constants.COUNT, totalHits);
		} catch (IOException e) {
			throw new ElasticCustomException(e, HttpStatus.BAD_REQUEST.toString(), Constants.CONNECTION_ERROR);
		}

		response.put(Constants.MESSAGES, finalPrevievMessages);

		return new ResponseDTO(true, response, null);
	}

	@Override
	public ResponseDTO getPasedAndUnparsedLog(ParseUnparseRequestDTO requestDTO) {

		Map<String, Object> response = new HashMap<>();
		Optional<NodeConfigurationDataEntity> nodeConfig = nodeConfigurationRepository
				.findByNodeId(requestDTO.getNodeId());
		String sampleIndexName = null;
		if (nodeConfig.isPresent()) {
			sampleIndexName = nodeConfig.get().getSampleIndexName();
		}
		List<Map<String, Object>> finalPrevievMessages = new ArrayList<>();
		SearchRequest searchRequest = new SearchRequest(sampleIndexName);
		SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
		searchSourceBuilder.sort(Constants.TIME_STAMP, SortOrder.DESC);
		searchRequest.source(searchSourceBuilder);
		int offset = requestDTO.getPage() * requestDTO.getSize();
		searchSourceBuilder.from(offset);
		searchSourceBuilder.size(requestDTO.getSize());
		searchRequest.source(searchSourceBuilder);
		if (requestDTO.isParsed()) {
			BoolQueryBuilder boolQuery = QueryBuilders.boolQuery()
					.must(QueryBuilders.termQuery(Constants.ISPARSE, true));
			searchSourceBuilder.query(boolQuery);
		} else {
			BoolQueryBuilder boolQuery = QueryBuilders.boolQuery()
					.must(QueryBuilders.termQuery(Constants.ISPARSE, false));
			searchSourceBuilder.query(boolQuery);
		}

		try {
			SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
			SearchHit[] hits = searchResponse.getHits().getHits();
			for (SearchHit searchHit : hits) {
				Map<String, Object> previewMessage = searchHit.getSourceAsMap();
				previewMessage.remove(Constants.CONFIG);

				if (requestDTO.isParsed()) {
					Map<String, Object> firstlayerData = (Map<String, Object>) previewMessage
							.get(Constants.FIRST_LAYER);
					if (firstlayerData != null && !firstlayerData.isEmpty()) {
						previewMessage.putAll(firstlayerData);
					}
					previewMessage.remove(Constants.FIRST_LAYER);
					if (previewMessage.containsKey(Constants.SECOND_LAYER)) {
						Map<String, Object> secondLayerData = (Map<String, Object>) previewMessage
								.get(Constants.SECOND_LAYER);
						previewMessage.putAll(secondLayerData);
						previewMessage.remove(Constants.SECOND_LAYER);
					}
				}
				finalPrevievMessages.add(previewMessage);

			}
			long totalHits = 0;
			if (searchResponse.getHits() != null) {
				TotalHits hit = searchResponse.getHits().getTotalHits();
				if (hit != null)
					totalHits = hit.value;
			}
			response.put(Constants.COUNT, totalHits);
		} catch (IOException e) {
			throw new CatsCustomException(new IllegalArgumentException(Constants.ERROR_FETCHING_LOGS),
					HttpStatus.INTERNAL_SERVER_ERROR.toString(), "error.fetching.logs");
		}

		response.put(Constants.MESSAGES, finalPrevievMessages);

		return new ResponseDTO(true, response, null);
	}

	private void clearScroll(String scrollId) throws IOException {
		ClearScrollRequest clearScrollRequest = new ClearScrollRequest();
		clearScrollRequest.addScrollId(scrollId);
		try {
			restHighLevelClient.clearScroll(clearScrollRequest, RequestOptions.DEFAULT);
		} catch (IOException e) {
			throw new ElasticCustomException(e, HttpStatus.BAD_REQUEST.toString(), Constants.CONNECTION_ERROR);
		}
	}
}