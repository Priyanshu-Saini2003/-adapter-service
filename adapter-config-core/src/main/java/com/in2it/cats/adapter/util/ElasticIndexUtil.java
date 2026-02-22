package com.in2it.cats.adapter.util;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.apache.http.client.config.RequestConfig;
import org.apache.http.nio.entity.NStringEntity;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.lucene.search.TotalHits;
import org.elasticsearch.ElasticsearchStatusException;
import org.elasticsearch.action.ActionListener;
import org.elasticsearch.action.admin.indices.alias.Alias;
import org.elasticsearch.action.admin.indices.alias.get.GetAliasesRequest;
import org.elasticsearch.action.admin.indices.delete.DeleteIndexRequest;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.action.support.master.AcknowledgedResponse;
import org.elasticsearch.client.GetAliasesResponse;
import org.elasticsearch.client.HttpAsyncResponseConsumerFactory;
import org.elasticsearch.client.Request;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.Response;
import org.elasticsearch.client.ResponseException;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.core.CountRequest;
import org.elasticsearch.client.core.CountResponse;
import org.elasticsearch.client.indices.CreateIndexRequest;
import org.elasticsearch.client.indices.CreateIndexResponse;
import org.elasticsearch.client.indices.GetIndexRequest;
import org.elasticsearch.common.settings.Settings;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.index.reindex.BulkByScrollResponse;
import org.elasticsearch.index.reindex.ReindexRequest;
import org.elasticsearch.script.Script;
import org.elasticsearch.script.ScriptType;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.FieldSortBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.elasticsearch.xcontent.XContentType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.adapter.config.LocatDateAndTimeUtils;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.RetentionPolicyDTO;
import com.in2it.cats.adapter.enums.SampleIndexSuffixEnum;
import com.in2it.cats.adapter.exception.CatsCustomException;

import co.elastic.clients.util.ContentType;
import jakarta.annotation.PostConstruct;

@Component
public class ElasticIndexUtil {

	@Value("${elastic.primary.shard.count}")
	private int primaryShards;
	@Value("${elastic.secondary.shard.count}")
	private int secondaryShards;
	@Value("${elastic.segments.with.unit}")
	private String maxSegments;
	@Value("${elastic.index.max.size.with.unit}")
	private String maxSize;

	private static int primaryShardsCount;
	private static int secondaryShardsCount;
	private static String maxSegmentsWithUnit;
	private static String maxSizeWithUnit;

	@PostConstruct
	public void init() {
		primaryShardsCount = primaryShards;
		secondaryShardsCount = secondaryShards;
		maxSegmentsWithUnit = maxSegments;
		maxSizeWithUnit = maxSize;

	}

   private   static  RestHighLevelClient restHighLevelClient;

    public ElasticIndexUtil(RestHighLevelClient restHighLevelClient) {
        this.restHighLevelClient = restHighLevelClient;
    }
	
    public static final Logger logger = LogManager.getLogger(ElasticIndexUtil.class);
    
    /**
     * This method use for  3 shard and 2 replica
     * @param indexName
     * @return
     */

	public static  boolean checkAndCreateIndex(String indexName, String aliasName, RetentionPolicyDTO retentionPolicyDTO) {
		boolean isWarehouseIndex = false;
		// below '-000001' is appended to give index proper format for the rollover and the 2nd argument is for alias.
		indexName = indexName + "-000001";

		try {

			GetAliasesRequest requestAlias = new GetAliasesRequest(aliasName.trim().toLowerCase());
			boolean existsAlias = restHighLevelClient.indices().existsAlias(requestAlias, RequestOptions.DEFAULT);
			if (existsAlias) {
				return false;
			}

			CreateIndexRequest request = new CreateIndexRequest(indexName);
			request = addMappingProperty(request);
			if (retentionPolicyDTO.isWarehouseIndex()) {
				request.settings(Settings.builder().put(Constants.NUMBER_OF_SHARDS, primaryShardsCount)
						.put(Constants.NUMBER_OF_REPLICAS, secondaryShardsCount)
						.put(Constants.INDEX_REFRESH_INTERVAL, Constants.REFRESH_INTERVAL + "ms") // 1 second refresh interval					
						.put(Constants.INDEX_MAX_RESULT_WINDOW, 10000) // Optional: max result window setting
						.put(Constants.INDEX_TRANSLOG_DURABILITY, "async") // Optional: async durability setting
						.put(Constants.INDEX_MERGE_POLICY, maxSegmentsWithUnit) // Max merged segment size
						.put("index.lifecycle.name", "source-rollover-policy-isense-adapter-v2")
						.put("index.lifecycle.rollover_alias", aliasName));
				request.alias(new Alias(aliasName).writeIndex(true));
				createILMPolicy("source-rollover-policy-isense-adapter-v2");
				createTemplatePolicy(indexName, aliasName);
			} else {
				String policyName = retentionPolicyDTO.getRetentionPolicyName();
				String policySize = retentionPolicyDTO.getRetentionSize()+"gb";
				String max_age= retentionPolicyDTO.getRetentionDays()+"d";
				request.settings(Settings.builder().put(Constants.NUMBER_OF_SHARDS, primaryShardsCount)
						.put(Constants.NUMBER_OF_REPLICAS, secondaryShardsCount)
						.put(Constants.INDEX_REFRESH_INTERVAL, Constants.REFRESH_INTERVAL + "ms") // 1 second refresh interval					
						.put(Constants.INDEX_MAX_RESULT_WINDOW, 10000) // Optional: max result window setting
						.put(Constants.INDEX_TRANSLOG_DURABILITY, "async") // Optional: async durability setting
						.put(Constants.INDEX_MERGE_POLICY, maxSegmentsWithUnit) // Max merged segment size
						.put("index.lifecycle.name", policyName)
						.put("index.lifecycle.rollover_alias", aliasName));
				request.alias(new Alias(aliasName).writeIndex(true));
				createILMPolicy(policyName, policySize,max_age);
				createTemplatePolicy(indexName, aliasName, policyName, policySize);
			}
			CreateIndexResponse indexResponse = restHighLevelClient.indices().create(request, RequestOptions.DEFAULT);
			return indexResponse.isAcknowledged();

		} catch (Exception e) {
			throw new CatsCustomException(new IllegalArgumentException(Constants.CONNECTION_FAILED_TO_CONNECT_ELASTIC),
					HttpStatus.BAD_REQUEST.toString(), "fail.to.create.index");
		}
	}
	
	private static void createTemplatePolicy(String indexName, String aliasName) throws IOException {
	    int lastDashIndex = indexName.lastIndexOf("-");
	    String baseIndexName = indexName.substring(0, lastDashIndex);
	    
	    String templateJson = "{\n" +
	            "  \"index_patterns\": [\"" + baseIndexName + "-*\"],\n" +
	            "  \"template\": {\n" +
	            "    \"mappings\": {\n" +
	            "      \"dynamic_templates\": [\n" +
	            "        {\n" +
	            "          \"strings_as_keywords\": {\n" +
	            "            \"match_mapping_type\": \"string\",\n" +
	            "            \"mapping\": {\n" +
	            "              \"type\": \"keyword\"\n" +
	            "            }\n" +
	            "          }\n" +
	            "        }\n" +
	            "      ]\n" +
	            "    },\n" +
	            "    \"settings\": {\n" +
	            "      \"number_of_shards\": " + primaryShardsCount + ",\n" +
	            "      \"number_of_replicas\": " + secondaryShardsCount + ",\n" +
	            "      \"index.refresh_interval\": \"" + Constants.REFRESH_INTERVAL + "ms\",\n" +
	            "      \"index.max_result_window\": 10000,\n" +
	            "      \"index.translog.durability\": \"async\",\n" +
	            "      \"index.merge.policy.max_merged_segment\": \"" + maxSegmentsWithUnit + "\",\n" +
	            "      \"index.lifecycle.name\": \"source-rollover-policy-isense-adapter-v2\",\n" +
	            "      \"index.lifecycle.rollover_alias\": \"" + aliasName + "\"\n" +
	            "    }\n" +
	            "  }\n" +
	            "}";

	    Request templateRequest = new Request("PUT", "/_index_template/" + baseIndexName + "-template");
	    templateRequest.setJsonEntity(templateJson);
	    restHighLevelClient.getLowLevelClient().performRequest(templateRequest);
	}


	private static void createTemplatePolicy(String indexName, String aliasName, String policyName, String policySize) throws IOException {
		int lastDashIndex = indexName.lastIndexOf("-");
		if (lastDashIndex == -1) {
			throw new IllegalArgumentException("indexName must contain '-' character");
		}
		String baseIndexName = indexName.substring(0, lastDashIndex);

		String templateJson = String.format("""
        {
          "index_patterns": ["%s-*"],
          "template": {
            "mappings": {
              "dynamic_templates": [
                {
                  "strings_as_keywords": {
                    "match_mapping_type": "string",
                    "mapping": {
                      "type": "keyword"
                    }
                  }
                }
              ]
            },
            "settings": {
              "number_of_shards": %d,
              "number_of_replicas": %d,
              "index.refresh_interval": "%dms",
              "index.max_result_window": 10000,
              "index.translog.durability": "async",
              "index.merge.policy.max_merged_segment": "%s",
              "index.lifecycle.name": "%s",
              "index.lifecycle.rollover_alias": "%s"
            }
          }
        }
        """, baseIndexName, primaryShardsCount, secondaryShardsCount, Constants.REFRESH_INTERVAL, policySize, policyName, aliasName);

		Request templateRequest = new Request("PUT", "/_index_template/" + baseIndexName + "-template");
		templateRequest.setJsonEntity(templateJson);
		restHighLevelClient.getLowLevelClient().performRequest(templateRequest);
	}


	public static void createILMPolicyFromJson(String policyName, String policyJson) throws Exception {
		Request request = new Request("PUT", "_ilm/policy/" + policyName);
		request.setEntity(new NStringEntity(policyJson, ContentType.APPLICATION_JSON));
		restHighLevelClient.getLowLevelClient().performRequest(request);
	}
	
    /**
     * This method use for  1 shard and 1 replica
     * @param indexName
     * @return
     */
	public static  boolean customIndexCreation(String indexName) {
		try {
			GetIndexRequest getIndexRequest = new GetIndexRequest(indexName);
			boolean indexExists = restHighLevelClient.indices().exists(getIndexRequest, RequestOptions.DEFAULT);
			if (indexExists) {
				return false;
			}
			CreateIndexRequest request = new CreateIndexRequest(indexName);
			request = addMappingProperty(request);
			request.settings(Settings.builder().put(Constants.NUMBER_OF_SHARDS, primaryShardsCount)
					.put(Constants.NUMBER_OF_REPLICAS, secondaryShardsCount)
					.put(Constants.INDEX_REFRESH_INTERVAL, Constants.REFRESH_INTERVAL + "ms") // 1 second refresh interval
					.put(Constants.INDEX_MAX_RESULT_WINDOW, 10000) // Optional: max result window setting
					.put(Constants.INDEX_TRANSLOG_DURABILITY, "async") // Optional: async durability setting
					.put(Constants.INDEX_MERGE_POLICY, maxSegmentsWithUnit) // Max merged segment size
					
					);
			CreateIndexResponse indexResponse = restHighLevelClient.indices().create(request, RequestOptions.DEFAULT);
			return indexResponse.isAcknowledged();
		} catch (Exception e) {
			throw new CatsCustomException(new IllegalArgumentException(Constants.CONNECTION_FAILED_TO_CONNECT_ELASTIC),
					HttpStatus.BAD_REQUEST.toString(), "fail.to.create.index");
		}
	}
	
	
	  public static boolean transferData(String sourceIndexName, String destinationIndexName, long startTime, long endTime){
		  	customIndexCreation(destinationIndexName);
	        ReindexRequest request = new ReindexRequest()
	                .setSourceIndices(sourceIndexName)
	                .setDestIndex(destinationIndexName)
	                .setRefresh(true); // Refresh the index after reindexing


	        if(startTime > 0 && endTime > 0){
	            String starTimezone = LocatDateAndTimeUtils.localDateAndTime_9(startTime);
	            String endTimezone = LocatDateAndTimeUtils.localDateAndTime_9(endTime);

	            QueryBuilder rangeQuery = QueryBuilders.rangeQuery(Constants.TIME_STAMP)
	                    .gte(starTimezone)
	                    .lte(endTimezone);
	            request.setSourceQuery(rangeQuery);
	        }

	        Map<String, Object> params = new HashMap<>();
	        if (destinationIndexName.contains(SampleIndexSuffixEnum.PARSING.getValue())) {
	            params.put(Constants.CONFIG, Map.of(Constants.IS_PARSE, false));
	        }
	        if (destinationIndexName.contains(SampleIndexSuffixEnum.CLASSIFICATION.getValue())) {
	            params.put(Constants.IS_CLASSIFIED,false);
	        }
	        
	        if (destinationIndexName.contains(SampleIndexSuffixEnum.SCRIPT.getValue())) {
	            params.put(Constants.CONFIG, Map.of(Constants.IS_PARSE, false));
	        }

	        String scriptSource = """
	            // Remove 'config' if it exists
	            if (ctx._source.containsKey('config')) {
	                ctx._source.remove('config');
	            }
	 
	            // Add the default config map if present
	            if (params.containsKey('config')) {
	                ctx._source.config = params.config;
	            }
	 
	            // Add classification field if present
	            if (params.containsKey('isClassified')) {
	                ctx._source.isClassified = params.isClassified;
	            }
	 
	            // Merge firstLayer fields into root
	            if (ctx._source.containsKey('firstLayer')) {
	                def firstLayer = ctx._source.remove('firstLayer');
	                if (firstLayer instanceof Map) {
	                    for (entry in firstLayer.entrySet()) {
	                        ctx._source.put(entry.getKey(), entry.getValue());
	                    }
	                }
	            }
	            
	            // Merge scripted fields into root
	            if (ctx._source.containsKey('scripted')) {
	                def firstLayer = ctx._source.remove('scripted');
	                if (firstLayer instanceof Map) {
	                    for (entry in firstLayer.entrySet()) {
	                        ctx._source.put(entry.getKey(), entry.getValue());
	                    }
	                }
	            }
	 
	            // Merge secondLayer fields into root


				if (ctx._source.containsKey('secondLayer')) {
				    def secondLayer = ctx._source.remove('secondLayer');
				
				    if (secondLayer instanceof List) {
				        for (def mapItem : secondLayer) {
				            if (mapItem instanceof Map) {
				                for (entry in mapItem.entrySet()) {
				                    def key = entry.getKey();
				                    def value = entry.getValue();
				                    if (value instanceof Map) {
				                        for (nestedEntry in value.entrySet()) {
				                            ctx._source.put(nestedEntry.getKey(), nestedEntry.getValue());
				                        }
				                    }
				                }
				            }
				        }
				    }
				}
	        """;

	        request.setScript(new Script(ScriptType.INLINE, "painless", scriptSource, params));
	        request.setSize(1500);
	        request.setConflicts("proceed");
	        RequestOptions requestOptionsWithTimeout = RequestOptions.DEFAULT.toBuilder()
	                .setRequestConfig(RequestConfig.custom()
	                        .setSocketTimeout(300_000) // 5 minutes
	                        .setConnectTimeout(60_000) // 1 minute
	                        .build()
	                )
	                .setHttpAsyncResponseConsumerFactory(
	                        new HttpAsyncResponseConsumerFactory.HeapBufferedResponseConsumerFactory(30 * 1024 * 1024)
	                )
	                .build();
	        try {
	            BulkByScrollResponse reindexResponse = restHighLevelClient.reindex(request, requestOptionsWithTimeout);

	            long createdDocs = reindexResponse.getCreated();     
	            if (createdDocs == 0) {
	                deleteCustomIndex(destinationIndexName);
	                throw new CatsCustomException(new IllegalArgumentException(Constants.REINDEX_EXCEPTION),
	                        HttpStatus.NO_CONTENT.toString(), "unable.to.process");
	            }
	            
	        }catch (IOException e){
	            deleteCustomIndex(destinationIndexName);
	            throw new CatsCustomException(new IllegalArgumentException("something went wrong in source index"),
	                    HttpStatus.BAD_REQUEST.toString(), "unable.to.process");

	        }

	        return true;
	    }
	  
	    @SuppressWarnings("deprecation")
		public static ResponseDTO deleteCustomIndex(String customIndexName) {

	        AtomicBoolean atomicBoolean=new AtomicBoolean();

	        try {
	            DeleteIndexRequest request = new DeleteIndexRequest(customIndexName);

	            restHighLevelClient.indices().deleteAsync(request, RequestOptions.DEFAULT, new ActionListener<AcknowledgedResponse>() {
	                @Override
	                public void onResponse(AcknowledgedResponse acknowledgedResponse) {
	                    if (acknowledgedResponse.isAcknowledged()) {
	                        atomicBoolean.set(true);
	                        logger.info("Index '{}' deleted successfully.", customIndexName);
	                    } else {
	                        logger.warn("Index '{}' deletion not acknowledged.", customIndexName);
	                    }
	                }

	                @Override
	                public void onFailure(Exception e) {
	                    logger.warn("Index '{}' deletion not acknowledged.", customIndexName);
	                }
	            });
	        } catch (Exception e) {
	            throw new CatsCustomException(new IllegalArgumentException(Constants.CONNECTION_FAILED_TO_CONNECT_ELASTIC),
	                    HttpStatus.BAD_REQUEST.toString(), "delete.index.msg");
	        }

	        return new ResponseDTO(true, atomicBoolean, null);

	    }


		public static CreateIndexRequest addMappingProperty(CreateIndexRequest request){

			String mappingsJson = "{\n" +
					"  \"mappings\": {\n" +
					"    \"dynamic_templates\": [\n" +
					"      {\n" +
					"        \"strings_as_keywords\": {\n" +
					"          \"match_mapping_type\": \"string\",\n" +
					"          \"mapping\": {\n" +
					"            \"type\": \"keyword\"\n" +
					"          }\n" +
					"        }\n" +
					"      }\n" +
					"    ]\n" +
					"  }\n" +
					"}";
			request.source(mappingsJson, XContentType.JSON);

			return request;

		}

	public static void createILMPolicy(String policyName) throws IOException {

		try {
			Request request = new Request("GET", "_ilm/policy/" + policyName);
			restHighLevelClient.getLowLevelClient().performRequest(request);
			// Policy exists
			logger.info("ILM Policy already exists: {} " + policyName);
		} catch (ResponseException e) {
			if (e.getResponse().getStatusLine().getStatusCode() == 404) {

				String policyJson = "{\n" +
						"  \"policy\": {\n" +
						"    \"phases\": {\n" +
						"      \"hot\": {\n" +
						"        \"actions\": {\n" +
						"          \"rollover\": {\n" +
						"            \"max_size\": \"" + maxSizeWithUnit + "\"\n" +
						"          }\n" +
						"        }\n" +
						"      }\n" +
						"    }\n" +
						"  }\n" +
						"}";

				Request request = new Request("PUT", "_ilm/policy/" + policyName);
				request.setJsonEntity(policyJson);
				Response response = restHighLevelClient.getLowLevelClient().performRequest(request);

				logger.info("ILM policy created: {} " + response.getStatusLine());

			}


		}
	}
	

	
	public static void createILMPolicy(String policyName, String policySize, String maxAge) throws IOException {
		
		String policyJson = String.format("""
		        {
		          "policy": {
		            "phases": {
		              "hot": {
		                "actions": {
		                  "rollover": {
		                    "max_size": "%s",
		                    "max_age":"%s"
		                  }
		                }
		              }
		            }
		          }
		        }
		        """, policySize,maxAge);
		

	    try {
	        Request getRequest = new Request("GET", "_ilm/policy/" + policyName);
	        restHighLevelClient.getLowLevelClient().performRequest(getRequest);
	        // Policy exists
	        logger.info("ILM Policy already exists: {}", policyName);
	    } catch (ResponseException e) {
	        if (e.getResponse().getStatusLine().getStatusCode() == 404) {

	            Request putRequest = new Request("PUT", "_ilm/policy/" + policyName);
	            putRequest.setJsonEntity(policyJson);

	            Response response = restHighLevelClient.getLowLevelClient().performRequest(putRequest);

	            logger.info("ILM policy created: {}", response.getStatusLine());
	        } else {
	            // Rethrow or handle other exceptions as needed
	            throw e;
	        }
	    }
	}

	
	public static boolean deleteIndex(String indexName) {
        DeleteIndexRequest request = new DeleteIndexRequest(indexName);

        try {
        	restHighLevelClient.indices().delete(request, RequestOptions.DEFAULT);
            logger.info("Index deleted: {}", indexName);
            return true;
        } catch (ElasticsearchStatusException e) {
            if (e.status().getStatus() == 404) {
                logger.warn("Index does not exist: {}", indexName);
            } else {
                logger.error("Elasticsearch error while deleting index: {}", indexName, e);
                throw new CatsCustomException(new IllegalArgumentException(Constants.CONNECTION_FAILED_TO_CONNECT_ELASTIC),
	                    HttpStatus.BAD_REQUEST.toString(), "delete.index.msg");
            }
        } catch (IOException e) {
            logger.error("IO exception while deleting index: {}", indexName, e);
        }
        return false;
    }

	
	/**
	 * 
	 * @param aliases
	 * @return return list of all indexes 
	 */
	public static List<String> getAllIndexUsingAliasName(List<String> aliases){
		    GetAliasesRequest aliasRequest = new GetAliasesRequest(aliases.toArray(new String[0]));
	        GetAliasesResponse aliasResponse;
			try {
				aliasResponse = restHighLevelClient.indices().getAlias(aliasRequest, RequestOptions.DEFAULT);
				Set<String> indices = aliasResponse.getAliases().keySet();
			    return new ArrayList<>(indices);
			 
			} catch (IOException e) {
				 throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "elasticsearch.error");
			} 
	}
	
	
	/**
	 * 
	 * @param aliases
	 * @return  all count of indexes present in my elastic
	 */
	public long getAllIndexCountBasedOnAliasName(List<String> aliases) {
		
	         CountRequest countRequest = new CountRequest(aliases.toArray(new String[0]));
	        countRequest.query(QueryBuilders.matchAllQuery());

	        try {
				CountResponse countResponse = restHighLevelClient.count(countRequest, RequestOptions.DEFAULT);
				return countResponse.getCount();
			} catch (IOException e) {
				 throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "elasticsearch.error");
			}
	}

// Check elastic status if try then true otherwise false
   public static boolean checkElasticStatus() {
       try {
           restHighLevelClient.info(RequestOptions.DEFAULT);
           return true;
       } catch (IOException e) {
           return false;
       }
   }
   

   public static String getTimeAgo(String timestamp, ZoneId zone) {
	   if (!timestamp.endsWith("Z")) {
           timestamp = timestamp + "Z";
       }
       Instant instant = Instant.parse(timestamp);
       LocalDateTime dateTime = LocalDateTime.ofInstant(instant, ZoneId.of("UTC"));
	   
       ZonedDateTime nowZoned = ZonedDateTime.now(zone);
       ZonedDateTime inputZoned = dateTime.atZone(zone);
       if (inputZoned.isAfter(nowZoned)) {
           return "Just now";
       }

       long years = ChronoUnit.YEARS.between(inputZoned, nowZoned);
       inputZoned = inputZoned.plusYears(years);

       long months = ChronoUnit.MONTHS.between(inputZoned, nowZoned);
       inputZoned = inputZoned.plusMonths(months);

       long days = ChronoUnit.DAYS.between(inputZoned, nowZoned);
       inputZoned = inputZoned.plusDays(days);

       long hours = ChronoUnit.HOURS.between(inputZoned, nowZoned);
       inputZoned = inputZoned.plusHours(hours);

       long minutes = ChronoUnit.MINUTES.between(inputZoned, nowZoned);

       StringBuilder sb = new StringBuilder();
       if (years > 0) sb.append(years).append(" year").append(years > 1 ? "s" : "").append(" ");
       if (months > 0) sb.append(months).append(" month").append(months > 1 ? "s" : "").append(" ");
       if (days > 0) sb.append(days).append(" day").append(days > 1 ? "s" : "").append(" ");
       if (hours > 0) sb.append(hours).append(" hour").append(hours > 1 ? "s" : "").append(" ");
       if (minutes > 0) sb.append(minutes).append(" minute").append(minutes > 1 ? "s" : "").append(" ");

       String result = sb.toString().trim();
       return result.isEmpty() ? "Just now" : result + " ago";
   }

   
   public static Map<String, String> getAliasSizes(String... aliases) {
	    if (aliases == null || aliases.length == 0) return Collections.emptyMap();

	    try {
	        ObjectMapper mapper = new ObjectMapper();
	        String aliasPath = "/_cat/aliases/" + String.join(",", aliases) + "?format=json&h=alias,index";
	        Response aliasResp = restHighLevelClient.getLowLevelClient().performRequest(new Request("GET", aliasPath));
	        JsonNode aliasJson = mapper.readTree(aliasResp.getEntity().getContent());

	        Map<String, Set<String>> aliasToIndices = new HashMap<>();
	        for (JsonNode node : aliasJson) {
	            String alias = node.get("alias").asText();
	            String index = node.get("index").asText();
	            aliasToIndices.computeIfAbsent(alias, k -> new HashSet<>()).add(index);
	        }

	        Set<String> allIndices = aliasToIndices.values().stream().flatMap(Set::stream).collect(Collectors.toSet());
	        if (allIndices.isEmpty()) return Collections.emptyMap();

	        String indicesPath = "/_cat/indices/" + String.join(",", allIndices) + "?format=json&bytes=b&h=index,store.size";
	        Response indicesResp = restHighLevelClient.getLowLevelClient().performRequest(new Request("GET", indicesPath));
	        JsonNode indicesJson = mapper.readTree(indicesResp.getEntity().getContent());

	        Map<String, Long> indexSizes = StreamSupport.stream(indicesJson.spliterator(), false)
	            .collect(Collectors.toMap(n -> n.get("index").asText(), n -> n.get("store.size").asLong(0L)));

	        return aliasToIndices.entrySet().stream().collect(Collectors.toMap(
	            Map.Entry::getKey,
	            e -> bytesToGB(e.getValue().stream().mapToLong(i -> indexSizes.getOrDefault(i, 0L)).sum())
	        ));

	    } catch (Exception e) {
	        logger.error("Failed to get alias sizes", e);
	        return Collections.emptyMap();
	    }
	}
   
   public static String bytesToGB(long bytes) {
       double gb=Math.round((bytes / (1024.0 * 1024.0 * 1024.0)) * 1000.0) / 1000.0;
        return String.format("%.4f GB", gb);
    }
    
   
   public static Map<String, String> getIndexSizes(String... indices) {
	    String indexPattern = indices.length > 0 ? String.join(",", indices) : "*";
	    JsonNode indicesJson = null;
	    
	    try {
	        Request request = new Request("GET", "/_cat/indices/" + indexPattern + "?format=json&bytes=b&h=index,store.size");
	        Response response = restHighLevelClient.getLowLevelClient().performRequest(request);
	        ObjectMapper mapper = new ObjectMapper();
	        indicesJson = mapper.readTree(response.getEntity().getContent());
	    } catch (IOException e) {
	    	logger.debug("Unable to fetch data: {}", e.getMessage());
	        return Collections.emptyMap();
	    }

	    if (indicesJson == null || !indicesJson.isArray()) {
	        return Collections.emptyMap();
	    }

	    Map<String, Long> aliasSizeMap = new HashMap<>();
	    Set<String> aliasSet = indices.length > 0 ? new HashSet<>(Arrays.asList(indices)) : Collections.emptySet();

	    for (JsonNode indexNode : indicesJson) {
	        String indexName = indexNode.path("index").asText();
	        long storeSize = indexNode.path("store.size").asLong(0L);

	        if (aliasSet.isEmpty()) {
	            aliasSizeMap.merge(indexName, storeSize, Long::sum);
	        } else {
	            for (String alias : aliasSet) {
	                if (indexName.contains(alias + "-")) {
	                    aliasSizeMap.merge(alias, storeSize, Long::sum);
	                    break;
	                }
	            }
	        }
	    }

	    Map<String, String> result = new HashMap<>();
	    for (Map.Entry<String, Long> entry : aliasSizeMap.entrySet()) {
	        result.put(entry.getKey(), bytesToGB(entry.getValue()));
	    }
	    
	    return result;
	}
   
   public static String getLastWareHouseIngestionTime(Set<String> indices) {
       if (indices == null || indices.isEmpty()) {
           return null;
       }
       
       String[] indicesArray = indices.toArray(new String[0]);
       String timestampField = "timestamp";
       
       SearchRequest searchRequest = new SearchRequest(indicesArray);
       SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
       
       sourceBuilder.size(1);
       sourceBuilder.sort(new FieldSortBuilder(timestampField).order(SortOrder.DESC));
       sourceBuilder.fetchSource(new String[]{timestampField}, null);
       
       searchRequest.source(sourceBuilder);
       
       try {
           SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
           SearchHits hits = searchResponse.getHits();

           long totalHits=0;
           if(searchResponse.getHits()!=null){
               TotalHits hit=searchResponse.getHits().getTotalHits();
               if(hit!=null)
                   totalHits=hit.value;
           }
           if (totalHits == 0) {
               return null;
           }
           
           SearchHit latestHit = hits.getAt(0);
           Map<String, Object> sourceMap = latestHit.getSourceAsMap();
           Object timestampValue = sourceMap.get(timestampField);
           
           if (timestampValue != null) {
               return timestampValue.toString();
           }
       } catch (IOException e) {
           e.printStackTrace();
       }
       
       return null;
   }

   public static Script getVendorModelVersionsScript() {
		return new Script("doc['vendor'].value + '|' + doc['model'].value");
   }
}
