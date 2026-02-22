package com.in2it.cats.adapter.serviceImpl;

import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.DropDownDataResponseDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.exception.ElasticCustomException;
import com.in2it.cats.adapter.service.ITSMiServeService;
import lombok.RequiredArgsConstructor;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.FieldSortBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ITSMiServeServiceImpl implements ITSMiServeService {

	private static final Logger logger = LoggerFactory.getLogger(ITSMiServeServiceImpl.class);

	private final RestHighLevelClient restHighLevelClient;

	@Override
	public ResponseDTO getIServeServicesName() {

		List<DropDownDataResponseDTO> responseList = new ArrayList<>();
		Object[] searchAfter = null;
		int batchSize = 100;
		while (true) {
			SearchRequest searchRequest;
			try {
				searchRequest = new SearchRequest(Constants.INDEX_ISERVE_SERVICES);
			} catch (Exception e) {
				logger.error("Failed to create SearchRequest for index: {}", Constants.INDEX_ISERVE_SERVICES, e);
				return new ResponseDTO(false, responseList, null);
			}
			SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
			sourceBuilder.query(QueryBuilders.matchAllQuery());
			sourceBuilder.fetchSource(new String[] { Constants.PRIMARY_ID, Constants.PRIMARY_NAME }, null);
			sourceBuilder.size(batchSize);
			sourceBuilder.sort(new FieldSortBuilder(Constants.ID).order(SortOrder.ASC));

			if (searchAfter != null) {
				sourceBuilder.searchAfter(searchAfter);
			}

			searchRequest.source(sourceBuilder);

			SearchResponse searchResponse;
			try {
				searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
			} catch (Exception e) {
				logger.error("Elasticsearch search failed for index: {}", Constants.INDEX_ISERVE_SERVICES, e);
				return new ResponseDTO(false, responseList, null);
			}

			SearchHit[] hits = searchResponse.getHits().getHits();
			if (hits.length == 0)
				break;

			for (SearchHit hit : searchResponse.getHits().getHits()) {
				Map<String, Object> source = hit.getSourceAsMap();
				String id = (String) source.get(Constants.PRIMARY_ID);
				if (id == null || id.trim().isEmpty()) {
					continue;
				}
				DropDownDataResponseDTO dto = new DropDownDataResponseDTO();
				dto.setId(id);
				dto.setName((String) source.get(Constants.PRIMARY_NAME));
				responseList.add(dto);
			}
			searchAfter = hits[hits.length - 1].getSortValues();
		}
		logger.info("Successfully fetched {} records from index {}", responseList.size(),
				Constants.INDEX_ISERVE_SERVICES);
		return new ResponseDTO(true, responseList, null);
	}

	@Override
	public ResponseDTO getIserveSubServiceDropDown(String serviceId) {

		List<DropDownDataResponseDTO> result = new ArrayList<>();
		Set<String> seenIds = new HashSet<>();
		Object[] searchAfter = null;
		while (true) {

			SearchSourceBuilder source = new SearchSourceBuilder();
			source.size(1000);
			source.query(QueryBuilders.termQuery(Constants.SERVICE_ID, serviceId));
			source.sort(Constants.ID, SortOrder.ASC);

			if (searchAfter != null) {
				source.searchAfter(searchAfter);
			}

			SearchRequest request = new SearchRequest(Constants.ISERVE_SUB_SERVICES);
			request.source(source);

			SearchResponse response;
			try {
				response = restHighLevelClient.search(request, RequestOptions.DEFAULT);
			} catch (Exception e) {
				throw new ElasticCustomException(e, HttpStatus.BAD_REQUEST.toString(), "connection.error");
			}

			SearchHit[] hits = response.getHits().getHits();

			if (hits.length == 0) {
				break;
			}

			for (SearchHit hit : hits) {
				Map<String, Object> src = hit.getSourceAsMap();

				String id = (String)src.get(Constants.PRIMARY_ID); 

				if (id == null || seenIds.contains(id)) {
					continue;
				}

				seenIds.add(id);

				DropDownDataResponseDTO dto = new DropDownDataResponseDTO();
				dto.setId(id);
				dto.setName((String)src.get(Constants.PRIMARY_NAME));

				result.add(dto);
			}

			searchAfter = hits[hits.length - 1].getSortValues();
		}

		return new ResponseDTO(true, result, null);
	}

}
