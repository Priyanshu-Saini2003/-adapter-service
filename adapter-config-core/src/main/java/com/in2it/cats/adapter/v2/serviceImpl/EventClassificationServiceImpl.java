package com.in2it.cats.adapter.v2.serviceImpl;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import com.in2it.cats.adapter.util.CryptoUtil;
import lombok.RequiredArgsConstructor;
import org.apache.commons.fileupload.FileUploadException;
import org.apache.lucene.search.TotalHits;
import org.bson.Document;
import org.elasticsearch.ElasticsearchStatusException;
import org.elasticsearch.action.admin.indices.alias.get.GetAliasesRequest;
import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.bulk.BulkResponse;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.GetAliasesResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.core.CountRequest;
import org.elasticsearch.client.core.CountResponse;
import org.elasticsearch.client.indices.GetIndexRequest;
import org.elasticsearch.client.indices.GetMappingsRequest;
import org.elasticsearch.client.indices.GetMappingsResponse;
import org.elasticsearch.cluster.metadata.AliasMetadata;
import org.elasticsearch.cluster.metadata.MappingMetadata;
import org.elasticsearch.core.TimeValue;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.rest.RestStatus;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.bucket.composite.CompositeAggregation;
import org.elasticsearch.search.aggregations.bucket.composite.CompositeAggregationBuilder;
import org.elasticsearch.search.aggregations.bucket.composite.TermsValuesSourceBuilder;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationOperation;
import org.springframework.data.mongodb.core.aggregation.GroupOperation;
import org.springframework.data.mongodb.core.aggregation.MatchOperation;
import org.springframework.data.mongodb.core.aggregation.ProjectionOperation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.in2it.cats.adapter.config.SequenceGeneratorConfig;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.EventClassificationListResponseDTO;
import com.in2it.cats.adapter.dto.EventClassificationListResponseDTO.Status;
import com.in2it.cats.adapter.dto.GlobalSchemaNameDTO;
import com.in2it.cats.adapter.dto.PipelineResponseDTO;
import com.in2it.cats.adapter.dto.PipelineStatusDTO;
import com.in2it.cats.adapter.dto.QueryPreviewRequestDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.RetentionPolicyDTO;
import com.in2it.cats.adapter.dto.SchemaResponseDTO;
import com.in2it.cats.adapter.entity.Indices;
import com.in2it.cats.adapter.entity.PipelineEntity;
import com.in2it.cats.adapter.enums.ConnectionStatusEnum;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.exception.ElasticCustomException;
import com.in2it.cats.adapter.master.entity.ConnectionMasterStatus;
import com.in2it.cats.adapter.master.entity.FrameworkMappingEntity;
import com.in2it.cats.adapter.repo.ConnectorMasterStatusRepo;
import com.in2it.cats.adapter.repo.FrameworkMappingRepository;
import com.in2it.cats.adapter.repo.NodeConfigurationRepository;
import com.in2it.cats.adapter.repo.PipelineRepository;
import com.in2it.cats.adapter.repo.WarehouseIndexSetRepository;
import com.in2it.cats.adapter.repo.v2.EventClassificationRepository;
import com.in2it.cats.adapter.repo.v2.EventClassificationTaggingRepository;
import com.in2it.cats.adapter.util.ElasticIndexUtil;
import com.in2it.cats.adapter.v2.dto.DataSuggestionDTO;
import com.in2it.cats.adapter.v2.dto.EventClassificationDTO;
import com.in2it.cats.adapter.v2.dto.FrameworkDropdownDTO;
import com.in2it.cats.adapter.v2.dto.FrameworkMappingDTO;
import com.in2it.cats.adapter.v2.entity.EventClassificationEntity;
import com.in2it.cats.adapter.v2.entity.EventClassificationEntity.SchemaName;
import com.in2it.cats.adapter.v2.service.EventClassificationService;
import com.in2it.cats.workstation.elastic.module.service.ParserService;

import jakarta.servlet.http.HttpServletResponse;


@Service
@RequiredArgsConstructor
public class EventClassificationServiceImpl implements EventClassificationService {

    private final WarehouseIndexSetRepository warehouseIndexSetRepository;

    private final SequenceGeneratorConfig sequenceGenerator;

    private final NodeConfigurationRepository nodeConfigurationRepository;

    private final ModelMapper modelMapper;

    private final EventClassificationTaggingRepository eventClassificationTaggingRepository;

    private final RestHighLevelClient restHighLevelClient;

    private final EventClassificationRepository eventClassificationRepository;

    private final FrameworkMappingRepository frameworkMappingRepository;

    private final ParserService parserService;

    private final MongoTemplate mongoTemplate;

    private final ConnectorMasterStatusRepo connectorMasterStatusRepo;

    private final PipelineRepository pipelineRepository;

    private final CryptoUtil cryptoUtil;

    @Override
    public ResponseDTO getGlobalLevelSchemaName() {
        List<Indices> indicesWithAlias = warehouseIndexSetRepository.findByPipelineIdNotNull().stream().flatMap(entity -> Optional.ofNullable(entity.getIndicesList()).orElse(List.of()).stream()).filter(index -> index.getAlias() != null).toList();
        Set<String> aliasList = indicesWithAlias.stream().map(Indices::getAlias).collect(Collectors.toSet());
        Map<String, String> aliasDocCountMap = getDocCountForAliases(aliasList);
        Map<String, GlobalSchemaNameDTO> uniqueAliases = new LinkedHashMap<>();
        for (Indices index : indicesWithAlias) {
            String alias = index.getAlias();
            if (!uniqueAliases.containsKey(alias)) {
                String indexName = index.getIndexName();
                String docCount = aliasDocCountMap.getOrDefault(alias, "0");
                uniqueAliases.put(alias, new GlobalSchemaNameDTO(alias, indexName, docCount));
            }
        }
        return new ResponseDTO(true, new HashSet<>(uniqueAliases.values()), null);
    }


    public Map<String, String> getDocCountForAliases(Set<String> aliases) {
        Map<String, String> aliasToCount = new HashMap<>();
        if (aliases == null || aliases.isEmpty()) return aliasToCount;

        try {
            GetAliasesResponse getAliasesResponse = restHighLevelClient.indices().getAlias(new GetAliasesRequest(), RequestOptions.DEFAULT);
            Map<String, String> aliasToIndex = new HashMap<>();
            for (Map.Entry<String, Set<AliasMetadata>> entry : getAliasesResponse.getAliases().entrySet()) {
                String indexName = entry.getKey();
                for (AliasMetadata aliasMetadata : entry.getValue()) {
                    String alias = aliasMetadata.alias();
                    if (aliases.contains(alias)) {
                        aliasToIndex.put(alias, indexName);
                    }
                }
            }

            Set<String> indicesToSearch = new HashSet<>(aliasToIndex.values());
            SearchRequest searchRequest = new SearchRequest(indicesToSearch.toArray(new String[0]));
            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder().size(0).aggregation(AggregationBuilders.terms("by_index").field("_index").size(indicesToSearch.size()));
            searchRequest.source(sourceBuilder);

            SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            Terms terms = response.getAggregations().get("by_index");

            Map<String, Long> indexToDocCount = new HashMap<>();
            for (Terms.Bucket bucket : terms.getBuckets()) {
                indexToDocCount.put(bucket.getKeyAsString(), bucket.getDocCount());
            }

            // Process alias counts and fallback to alias_signature if needed
            for (String alias : aliases) {
                String index = aliasToIndex.get(alias);
                long docCount = index != null ? indexToDocCount.getOrDefault(index, 0L) : 0L;
                if (docCount == 0) {
                    String signatureIndex = alias + "_event-classification";
                    try {
                        // Check if alias_event-classification exists
                        boolean exists = restHighLevelClient.indices().exists(new GetIndexRequest(signatureIndex), RequestOptions.DEFAULT);

                        if (exists) {
                            // Fetch doc count for alias_event-classification index
                            SearchRequest sigSearchRequest = new SearchRequest(signatureIndex);
                            SearchSourceBuilder sigSourceBuilder = new SearchSourceBuilder().size(0);
                            sigSearchRequest.source(sigSourceBuilder);
                            SearchResponse searchResponse = restHighLevelClient.search(sigSearchRequest, RequestOptions.DEFAULT);

                            if(searchResponse.getHits()!=null){
                                TotalHits hit=searchResponse.getHits().getTotalHits();
                                if(hit!=null)
                                    docCount=hit.value;
                            }
                        }
                    } catch (Exception ignored) {
                        docCount = 0;
                    }
                }
                aliasToCount.put(alias, String.valueOf(docCount));
            }
        } catch (Exception e) {
            throw new ElasticCustomException(e, HttpStatus.NOT_FOUND.toString(), "data.does.not.exist");
        }

        return aliasToCount;
    }

    @Override
    public ResponseDTO getSignatureList() {

        return null;
    }

    @Override
    public void downloadCsvTemplate(HttpServletResponse response) {
        String fileName = "Template.csv";
        response.setContentType("application/octet-stream");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"");
        try (PrintWriter writer = response.getWriter()) {
            writer.println("fields,data_type,description");
            writer.flush();
        } catch (Exception e) {
            throw new CatsCustomException(new IllegalArgumentException("Error writing CSV file"), HttpStatus.BAD_REQUEST.toString(), "download.csv.error");
        }
    }


    @Override
    public ResponseDTO uploadCsvFile(MultipartFile multipartFile, String schemaName) {
        List<Map<String, String>> records = new ArrayList<>();
        ResponseDTO responseDTO = new ResponseDTO();
        BulkRequest bulkRequest = new BulkRequest();
        String aliasName = schemaName.toLowerCase() + "_event-classification";

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(multipartFile.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            String[] headers = null;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                String[] fields = line.split(",", -1);
                if (lineNumber == 0) {
                    headers = fields;
                    if (headers.length == 0 || Arrays.stream(headers).allMatch(String::isBlank)) {
                        throw new CatsCustomException(new FileUploadException("Upload failed"), HttpStatus.BAD_REQUEST.toString(), "file.uploading.error.blank.headers");
                    }
                } else {
                    Map<String, String> row = new LinkedHashMap<>();
                    for (int i = 0; i < headers.length; i++) {
                        row.put(headers[i].trim(), i < fields.length ? fields[i].trim() : "");
                    }
                    row.put("timestamp", Instant.now().toString());
                    records.add(row);
                    IndexRequest indexRequest = new IndexRequest(aliasName).id(UUID.randomUUID().toString()).source(row);
                    bulkRequest.add(indexRequest);
                }
                lineNumber++;
            }
            if (lineNumber == 0) {
                throw new CatsCustomException(new FileUploadException("Upload failed"), HttpStatus.BAD_REQUEST.toString(), "file.uploading.error.empty.file");
            }

            if (records.isEmpty()) {
                throw new CatsCustomException(new FileUploadException("Upload failed"), HttpStatus.BAD_REQUEST.toString(), "file.uploading.error.no.data");
            }

            RetentionPolicyDTO retentionPolicyDTO = new RetentionPolicyDTO();
            retentionPolicyDTO.setWarehouseIndex(true);
            boolean indexCreated = ElasticIndexUtil.checkAndCreateIndex(aliasName, aliasName,retentionPolicyDTO);
            if (!indexCreated) {
                throw new CatsCustomException(new RuntimeException("Failed to create index"), HttpStatus.INTERNAL_SERVER_ERROR.toString(), "fail.to.create.index");
            }
            BulkResponse bulkResponse = restHighLevelClient.bulk(bulkRequest, RequestOptions.DEFAULT);
            if (bulkResponse.hasFailures()) {
                throw new CatsCustomException(new RuntimeException("Failed to index all records: " + bulkResponse.buildFailureMessage()), HttpStatus.INTERNAL_SERVER_ERROR.toString(), "elasticsearch.bulk.failure");
            }

            Map<String, Object> responseMap = new HashMap<>();
            responseMap.put(Constants.TOTAL_COUNT, records.size());
            responseMap.put("records", records);

            return new ResponseDTO(true, responseMap, null);

        } catch (IOException e) {
            throw new CatsCustomException(new FileUploadException("Error while reading CSV file"), HttpStatus.BAD_REQUEST.toString(), "file.uploading.error");
        }
    }


    @Override
    public ResponseDTO getSchemaDocumentInfo(SchemaResponseDTO responseDTO) {
        try {
            Map<String, Object> resultData = fetchDocumentsByAlias(responseDTO.getSchemaName(), responseDTO.getSize(), responseDTO.getSearchAfter());


            List<Map<String, Object>> documents = (List<Map<String, Object>>) resultData.get("documents");

            long totalCount = (long) resultData.get(Constants.TOTAL_COUNT);

            if (documents.isEmpty()) {
                String fallbackAlias = responseDTO.getSchemaName() + "_event-classification";
                resultData = fetchDocumentsByAlias(fallbackAlias, responseDTO.getSize(), responseDTO.getSearchAfter());
                documents = (List<Map<String, Object>>) resultData.get("documents");
                totalCount = (long) resultData.get(Constants.TOTAL_COUNT);
            }

            Map<String, Object> responseData = new HashMap<>();
            responseData.put("documents", documents);
            responseData.put(Constants.TOTAL_COUNT, totalCount);
            responseData.put("search_after", resultData.get("search_after"));

            return new ResponseDTO(true, responseData, null);
        } catch (Exception e) {
            throw new CatsCustomException(new IllegalArgumentException("Indices not present for alias: " + responseDTO.getSchemaName()), HttpStatus.NOT_FOUND.toString(), "missing.request.body.msg.notexist");
        }
    }


    private Map<String, Object> fetchDocumentsByAlias(String aliasName, int size, String searchAfter) {
        List<Map<String, Object>> allDocuments = new ArrayList<>();
        Object[] nextSearchAfter = null;
        long totalCount = 0L;

        Set<String> uniqueKeys = new TreeSet<>();

        try {

            GetAliasesRequest aliasesRequest = new GetAliasesRequest(aliasName);
            GetAliasesResponse getAliasesResponse =
                    restHighLevelClient.indices().getAlias(aliasesRequest, RequestOptions.DEFAULT);

            Set<String> indices = getAliasesResponse.getAliases().keySet();
            if (indices.isEmpty()) {
                throw new CatsCustomException(
                        new IllegalArgumentException("Indices not present for alias: " + aliasName),
                        HttpStatus.NOT_FOUND.toString(),
                        "missing.request.body.msg.notexist"
                );
            }

            String indexName = indices.iterator().next();

            GetMappingsRequest mappingsRequest = new GetMappingsRequest();
            mappingsRequest.indices(aliasName);

            GetMappingsResponse mappingsResponse =
                    restHighLevelClient.indices().getMapping(mappingsRequest, RequestOptions.DEFAULT);

            for (Map.Entry<String, MappingMetadata> entry : mappingsResponse.mappings().entrySet()) {
                MappingMetadata metaData = entry.getValue();
                Map<String, Object> source = metaData.getSourceAsMap();
                Map<String, Object> properties = (Map<String, Object>) source.get("properties");

                if (properties != null) {
                    uniqueKeys.addAll(extractFields(properties, null));
                }
            }

            CountRequest countRequest = new CountRequest(indexName);
            countRequest.query(QueryBuilders.matchAllQuery());
            totalCount = restHighLevelClient.count(countRequest, RequestOptions.DEFAULT).getCount();

            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder()
                    .query(QueryBuilders.matchAllQuery())
                    .size(size)
                    .sort(Constants.TIME_STAMP, SortOrder.DESC);

            if (searchAfter != null && !searchAfter.isBlank()) {
                sourceBuilder.searchAfter(new Object[]{searchAfter});
            }

            SearchRequest searchRequest = new SearchRequest(indexName).source(sourceBuilder);
            SearchResponse searchResponse =
                    restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

            SearchHit[] hits = searchResponse.getHits().getHits();

            for (SearchHit hit : hits) {
                Map<String, Object> sourceMapEncrypted = hit.getSourceAsMap();

//                Map<String, Object> sourceMap = cryptoUtil.decryptFields(sourceMapEncrypted,Set.of("message"));
                Map<String, Object> finalMap = new LinkedHashMap<>();
                for (String key : uniqueKeys) {
                    Object value = getValueByKey(sourceMapEncrypted, key);
                    finalMap.put(key, value);
                }

                allDocuments.add(finalMap);
            }

            if (hits.length > 0) {
                nextSearchAfter = hits[hits.length - 1].getSortValues();
            }

        } catch (IOException ioException) {
            throw new ElasticCustomException(ioException, HttpStatus.BAD_REQUEST.toString(), "connection.error");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("documents", allDocuments);
        result.put("search_after",
                (nextSearchAfter != null && nextSearchAfter.length > 0) ? nextSearchAfter[0] : null);
        result.put(Constants.TOTAL_COUNT, totalCount);

        return result;
    }

    private Object getValueByKey(Map<String, Object> source, String key) {
        String[] parts = key.split("\\.");
        Object current = source;

        for (String part : parts) {
            if (!(current instanceof Map)) {
                return null;
            }
            current = ((Map<String, Object>) current).get(part);
            if (current == null) {
                return null;
            }
        }
        return current;
    }


    @SuppressWarnings("unchecked")
    private Set<String> extractFields(Map<String, Object> properties, String parent) {
        Set<String> fields = new HashSet<>();

        for (Map.Entry<String, Object> entry : properties.entrySet()) {
            String fieldName = (parent == null) ? entry.getKey() : parent + "." + entry.getKey();
            fields.add(fieldName);

            Map<String, Object> fieldProps = (Map<String, Object>) entry.getValue();
            if (fieldProps.containsKey("properties")) {
                fields.addAll(extractFields((Map<String, Object>) fieldProps.get("properties"), fieldName));
            }
        }
        return fields;
    }


    @Override
    public ResponseDTO createEventClassification(EventClassificationDTO eventClassificationDTO) {

        EventClassificationEntity entity = new EventClassificationEntity();
        if (eventClassificationDTO.getId() != null) {
            entity = eventClassificationRepository.findById(eventClassificationDTO.getId())
                    .orElseThrow(() -> new CatsCustomException(new IllegalArgumentException("Event classification doesn't Exist"),
                            HttpStatus.NOT_FOUND.toString(), "data.does.not.exist"));

        } else {
            String name = eventClassificationDTO.getEventClassificationName();
            if (!name.matches("^[a-zA-Z0-9 ]+$")) {
                throw new CatsCustomException(new IllegalArgumentException("Event classification name must not contain special characters"),HttpStatus.BAD_REQUEST.toString(),"special.character.not.allowed");
            }
            entity.setEventClassificationName(name);
            String prefix = "EV" + extractCodeFromName(eventClassificationDTO.getEventClassificationName());
            String generatedEventInstance = sequenceGenerator.generateId(Constants.ELASTIC_SEQUENCE, "EventInstance", prefix, true);
            entity.setEventClassificationId(generatedEventInstance);
            entity.setCreatedOn(LocalDateTime.now());
        }

        List<SchemaName> schemaList = new ArrayList<>();
        eventClassificationDTO.getSchemaName().stream().forEach(schema -> {
            SchemaName nameSchemaName = new SchemaName();
            nameSchemaName.setFlag(schema.isFlag());
            nameSchemaName.setIndexName(schema.getIndexName());
            nameSchemaName.setSchema(schema.getSchema());
            schemaList.add(nameSchemaName);
        });


        // Generate ID
        entity.setOrigin("User");
        entity.setSchemaName(schemaList);
        entity.setFrameworkMapping(eventClassificationDTO.getFrameworkMapping());
        entity.setTechniques(eventClassificationDTO.getTechniques());
        if(eventClassificationDTO.isStatus()){
            entity.setStatus(ConnectionStatusEnum.DRAFT.getValue());
        }else {
            entity.setTrigger(true);
            entity.setStatus(ConnectionStatusEnum.ENABLE.getValue());
        }
        // Map BuilderMode
        EventClassificationDTO.BuilderMode builderModeDTO = eventClassificationDTO.getBuilderMode();
        EventClassificationEntity.BuilderMode builderMode = new EventClassificationEntity.BuilderMode();
        builderMode.setSelectedBuilderMode(builderModeDTO.getSelectedBuilderMode());
        builderMode.setEventEntityHeaders(builderModeDTO.getEventEntityHeaders());
        builderMode.setQuery(builderModeDTO.getQuery());
        builderMode.setBuilderData(builderModeDTO.getBuilderData());
        entity.setBuilderMode(builderMode);

        // Map EventClassificationTagging
        EventClassificationDTO.EventClassificationTagging tagging = eventClassificationDTO.getEventClassificationTagging();
        EventClassificationEntity.EventClassificationTagging taggingEntity = new EventClassificationEntity.EventClassificationTagging();
        taggingEntity.setCategory(tagging.getCategory());
        taggingEntity.setAssociatedSubCategory(tagging.getAssociatedSubCategory());
        taggingEntity.setLowlevelCategory(tagging.getLowlevelCategory());
        taggingEntity.setEventType(tagging.getEventType());
        taggingEntity.setGroupBy(tagging.getGroupBy());
        entity.setEventClassificationTagging(taggingEntity);

        // Map EventClearCondition
        EventClassificationDTO.EventClearCondition clearConditionDTO = eventClassificationDTO.getEventClearCondition();
        if (clearConditionDTO != null) {
            EventClassificationEntity.EventClearCondition clearConditionEntity = new EventClassificationEntity.EventClearCondition();
            clearConditionEntity.setSelectedBuilderMode(clearConditionDTO.getSelectedBuilderMode());
            clearConditionEntity.setEventEntityHeaders(clearConditionDTO.getEventEntityHeaders());
            clearConditionEntity.setQuery(clearConditionDTO.getQuery());
            clearConditionEntity.setClearEventWaitTime(clearConditionDTO.getClearEventWaitTime());
            clearConditionEntity.setClearEventWaitTimeUnit(clearConditionDTO.getClearEventWaitTimeUnit());
            clearConditionEntity.setClearEventWaitApplied(clearConditionDTO.isClearEventWaitApplied());
            clearConditionEntity.setLogic(clearConditionDTO.getLogic());
            clearConditionEntity.setLogicApplied(clearConditionDTO.isLogicApplied());
            clearConditionEntity.setOccurence(clearConditionDTO.getOccurence());
            clearConditionEntity.setOccurenceApplied(clearConditionDTO.isOccurenceApplied());
            clearConditionEntity.setEditBuilderData(clearConditionDTO.getEditBuilderData());
            entity.setEventClearCondition(clearConditionEntity);
        }
        eventClassificationRepository.save(entity);
        Map<String, String> finalresp = new HashMap<>();
        if (eventClassificationDTO.getId() != null) {
            finalresp.put("msg", "Event Classification Updated Successfully!");
            finalresp.put("description", "Your event classification rule has been updated and is now active");
        } else {
            finalresp.put("msg", "Event Classification Created Successfully!");
            finalresp.put("description", "Your event classification rule has been saved and is now active");
        }

        return new ResponseDTO(true, finalresp, null);
    }


    private String extractCodeFromName(String name) {
        StringBuilder uppercase = new StringBuilder();
        for (char c : name.toCharArray()) {
            if (Character.isUpperCase(c)) {
                uppercase.append(c);
            }
        }
        if (uppercase.length() >= 2) {
            return uppercase.substring(0, 2);
        } else if (uppercase.length() == 1) {

            char firstUpper = uppercase.charAt(0);
            for (char c : name.toCharArray()) {
                if (Character.isLetter(c) && c != firstUpper) {
                    return ("" + firstUpper + c).toUpperCase();
                }
            }
            return uppercase.append(name.charAt(0)).substring(0, 2).toUpperCase();
        } else {
            return name.substring(0, Math.min(2, name.length())).toUpperCase();
        }
    }


    @Override
    public boolean isEventClassificationNameExists(String eventClassificationName) {
        return eventClassificationRepository.existsByEventClassificationName(eventClassificationName);
    }


    @Override
    public ResponseDTO frameworkMappingWithSerarch(String search, String frameWorkName) {
        List<FrameworkMappingEntity> frameworkMappingEntities = null;
        if (search != null && !search.isEmpty()) {

            frameworkMappingEntities = searchFrameworkMatchingOnly(search);
        } else {
//            frameworkMappingEntities = frameworkMappingRepository.findAll();
            frameworkMappingEntities = frameworkMappingRepository.findAllByFrameWorkName( frameWorkName);
        }

        List<FrameworkMappingDTO> frameworkMappingDTO = frameworkMappingEntities.stream()
                .map(entity -> modelMapper.map(entity, FrameworkMappingDTO.class))
                .toList();

        return new ResponseDTO(true, frameworkMappingDTO, null);
    }

    private List<FrameworkMappingEntity> searchFrameworkMatchingOnly(String search) {
        String regex = ".*" + Pattern.quote(search) + ".*";

        Document matchStage = new Document("$match", new Document());

        Document techniqueFilter = new Document("$filter", new Document()
                .append("input", "$$t.techniques")
                .append("as", "tech")
                .append("cond", new Document("$or", List.of(
                        new Document("$regexMatch", new Document()
                                .append("input", "$$tech.techniques_name")
                                .append("regex", regex)
                                .append("options", "i")
                        ),
                        new Document("$gt", List.of(
                                new Document("$size", new Document("$filter", new Document()
                                        .append("input", "$$tech.sub_techniques")
                                        .append("as", "sub")
                                        .append("cond", new Document("$regexMatch", new Document()
                                                .append("input", "$$sub.sub_techniques_name")
                                                .append("regex", regex)
                                                .append("options", "i")
                                        ))
                                )),
                                0
                        ))
                )))
        );


        Document tacticMap = new Document("$map", new Document()
                .append("input", "$tactics")
                .append("as", "t")
                .append("in", new Document("$cond", List.of(
                        new Document("$regexMatch", new Document()
                                .append("input", "$$t.tactics_name")
                                .append("regex", regex)
                                .append("options", "i")
                        ),
                        "$$t",
                        new Document()
                                .append("tactics_name", "$$t.tactics_name")
                                .append("techniques", techniqueFilter)
                )))
        );

        Document tacticFilter = new Document("$filter", new Document()
                .append("input", tacticMap)
                .append("as", "t")
                .append("cond", new Document("$or", List.of(
                        new Document("$regexMatch", new Document()
                                .append("input", "$$t.tactics_name")
                                .append("regex", regex)
                                .append("options", "i")
                        ),
                        new Document("$gt", List.of(
                                new Document("$size", "$$t.techniques"),
                                0
                        ))
                )))
        );

        Document projectStage = new Document("$project", new Document()
                .append("frame_work_name", 1)
                .append("tactics", tacticFilter)
        );

        List<Document> pipeline = List.of(matchStage, projectStage);

        return mongoTemplate.execute("MASTER_DATA_FRAMEWORK_MAPPING", collection -> {
            List<FrameworkMappingEntity> result = new ArrayList<>();
            collection.aggregate(pipeline).forEach(doc -> {
                FrameworkMappingEntity mapped = mongoTemplate.getConverter().read(FrameworkMappingEntity.class, doc);
                result.add(mapped);
            });
            return result;
        });
    }


    @Override
    public ResponseDTO getEventCategoryDropdown() {

        List<String> allEventcatgory = eventClassificationTaggingRepository.findDistinctEventCategories();
        return new ResponseDTO(true, allEventcatgory, null);
    }


    @Override
    public ResponseDTO getAssociatedSubcategoryDropdown(List<String> eventCategory) {
        List<String> allAssociatedSubcategory = eventClassificationTaggingRepository.findAllAssociatedSubcategory(eventCategory);
        return new ResponseDTO(true, allAssociatedSubcategory, null);
    }


    @Override
    public ResponseDTO getLowLevelCategoryDropdown(List<String> eventCategory, List<String> associatedSubcategory) {
        List<String> allLowLevelCategory = eventClassificationTaggingRepository.findAllLowLevelCategory(eventCategory, associatedSubcategory);
        return new ResponseDTO(true, allLowLevelCategory, null);
    }


    @Override
    public ResponseDTO getEventTypeDropdown(List<String> eventCategory, List<String> associatedSubcategory,
    		List<String> lowLevelCategory) {
        List<String> allEventType = eventClassificationTaggingRepository.findAllEventType(eventCategory, associatedSubcategory, lowLevelCategory);
        return new ResponseDTO(true, allEventType, null);
    }


    @Override
    public ResponseDTO eventclassificationEnableDisable(String eventClassificationId, boolean isEnable) {

        var response = new HashMap<String, String>();
        EventClassificationEntity classificationEntity = eventClassificationRepository.findByEventClassificationIdAndIsDeleted(eventClassificationId, false);

        if (classificationEntity == null) {
            throw new CatsCustomException(
                    new IllegalArgumentException("event ID not found in event classification."),
                    HttpStatus.NOT_FOUND.toString(), "data.does.not.exist"
            );
        }
        if (isEnable) {

            classificationEntity.setStatus(ConnectionStatusEnum.ENABLE.getValue());
            classificationEntity.setTrigger(true);
            response.put("title", "Enable");
            response.put("discription", "The classification has been successfully enable. ");

        } else {

            Set<String> pipelineIdsByEventId = getPipelineIdsByEventId(eventClassificationId);
            boolean existsByPipelineIdAndPipelineStatus = pipelineRepository.existsByPipelineIdInAndPipelineStatus(pipelineIdsByEventId, ConnectionStatusEnum.LIVE.getValue());
            if (existsByPipelineIdAndPipelineStatus) {
                throw new CatsCustomException(new IllegalArgumentException("Before delete disable event classification and pause pipeline"), HttpStatus.BAD_REQUEST.toString(), "data.does.not.exist");
            }
            classificationEntity.setStatus(ConnectionStatusEnum.DISABLE.getValue());
            classificationEntity.setTrigger(false);
            response.put("title", "Disable");
            response.put("discription", "The event classification has been successfully disable.");

        }

        eventClassificationRepository.save(classificationEntity);
        return new ResponseDTO(true, response, null);
    }


    @Override
    public ResponseDTO testAndPreview(QueryPreviewRequestDTO queryPreviewRequestDTO, int page, int size) {
        Map<String, Object> response = new HashMap<>();
        List<Map<String, Object>> allDocuments = new ArrayList<>();
        long totalCount = 0L;
        QueryBuilder parsedQuery;
        String schemaName = queryPreviewRequestDTO.getSchemaName();
        String query = queryPreviewRequestDTO.getQuery();
        try {
            parsedQuery = parserService.queryStringParser(query);
        } catch (Exception e) {
            throw new CatsCustomException(new IllegalArgumentException("search query is invalid"),
                    HttpStatus.BAD_REQUEST.toString(), "parsing.error");
        }

        int offset = page * size;

        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder().query(parsedQuery).from(offset).size(size);

        SearchRequest searchRequest = new SearchRequest(schemaName).source(sourceBuilder);

        try {
            SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

            if(searchResponse.getHits()!=null){
                TotalHits hit=searchResponse.getHits().getTotalHits();
                if(hit!=null)
                    totalCount=hit.value;
            }
            SearchHit[] hits = searchResponse.getHits().getHits();

            for (SearchHit hit : hits) {
                Map<String, Object> sourceMap = hit.getSourceAsMap();
//                Set<String> decryptKeys = Set.of("message");
//                Map<String, Object> sourceMap = cryptoUtil.decryptFields(sourceMapEncrypted, decryptKeys);
                Map<String, Object> cleanedMap = new LinkedHashMap<>();
                for (Map.Entry<String, Object> entry : sourceMap.entrySet()) {
                    cleanedMap.put(entry.getKey().trim(), entry.getValue() != null ? entry.getValue() : "");
                }
                allDocuments.add(cleanedMap);
            }

            response.put(Constants.DOCUMENT, allDocuments);
            response.put(Constants.TOTAL_COUNT, totalCount);
        } catch (IOException e) {
            throw new ElasticCustomException(e, HttpStatus.BAD_REQUEST.toString(), "connection.error");
        }


        return new ResponseDTO(true, response, null);
    }


    @Override
    public ResponseDTO eventclassificationDelete(String eventClassificationId) {

        var response = new HashMap<String, String>();
        EventClassificationEntity classificationEntity = eventClassificationRepository.findByEventClassificationIdAndIsDeleted(eventClassificationId, false);

        if (classificationEntity == null) {
            throw new CatsCustomException(
                    new IllegalArgumentException("event ID not found in event classification."),
                    HttpStatus.NOT_FOUND.toString(), "data.does.not.exist"
            );
        }

        if ((classificationEntity.getStatus().equalsIgnoreCase(ConnectionStatusEnum.DISABLE.getValue())) || classificationEntity.getStatus().equalsIgnoreCase(ConnectionStatusEnum.DRAFT.getValue())) {

            classificationEntity.setDeleted(true);
            eventClassificationRepository.save(classificationEntity);
            response.put("title", "Delete classifiaction");
            response.put("discription", "Classification has been successfully deleted.");
        } else {
            throw new CatsCustomException(new IllegalArgumentException("Before delete disable event classification and pause pipeline"), HttpStatus.BAD_REQUEST.toString(), "data.does.not.exist");
        }


        return new ResponseDTO(true, response, null);
    }

    @Override
    public ResponseDTO cloneEventClassification(String eventClassificationId) {
        EventClassificationEntity existingEventClassification = eventClassificationRepository.findById(eventClassificationId)
                .orElseThrow(() -> new CatsCustomException(new IllegalArgumentException("Event classification dose not found with given Id"), HttpStatus.BAD_REQUEST.toString(), "data.does.not.exist"));
        String generatedEventInstance = sequenceGenerator.generateId(Constants.ELASTIC_SEQUENCE, "EventInstance", "EventInstance" + "_", true);
        existingEventClassification.setId(null);
        existingEventClassification.setEventClassificationId(generatedEventInstance);
        existingEventClassification.setEventClassificationName(existingEventClassification.getEventClassificationName() + "_CL");
        existingEventClassification.setOrigin("User");
        eventClassificationRepository.save(existingEventClassification);

        return new ResponseDTO(true, "The event classification has been cloned successfully.", null);
    }


    @Override
    public ResponseDTO getEventClassificationList(String schemaName, int page, int size, String searchKey) {
        Map<String, Object> response = new HashMap<>();
        List<EventClassificationListResponseDTO> eventClassificationsList = new ArrayList<>();
        long count;
        Pageable pageable = PageRequest.of(page, size, Sort.by("updated_on").descending());
        if (searchKey != null && !searchKey.isEmpty() && (schemaName == null || schemaName.isEmpty())) {
            Page<EventClassificationEntity> eventClassificationsPage = eventClassificationRepository.findByEventClassificationNameContainingIgnoreCaseAndIsDeleted(searchKey, false, pageable);
            eventClassificationsList = prepareEventClassificationListResponse(eventClassificationsPage.getContent());
            count = eventClassificationsPage.getTotalElements();
        } else if (schemaName == null || schemaName.isEmpty()) {

            Page<EventClassificationEntity> eventClassificationsPage = eventClassificationRepository.findByIsDeleted(false, pageable);
            eventClassificationsList = prepareEventClassificationListResponse(eventClassificationsPage.getContent());
            count = eventClassificationsPage.getTotalElements();
        } else {
            Page<EventClassificationEntity> eventClassificationsPage = findByIndexNameWithTrueFlagPaginated(schemaName, searchKey, pageable);
            eventClassificationsList = prepareEventClassificationListResponse(eventClassificationsPage.getContent());
            count = eventClassificationsPage.getTotalElements();
        }

        response.put(Constants.TOTAL_COUNT, count);
        response.put("eventsClassifications", eventClassificationsList);
        return new ResponseDTO(true, response, null);
    }

    private List<EventClassificationListResponseDTO> prepareEventClassificationListResponse(List<EventClassificationEntity> eventClassificationEntities) {
        List<EventClassificationListResponseDTO> response = new ArrayList<>();
        eventClassificationEntities.forEach(eventClassification -> {
            EventClassificationListResponseDTO eventClassificationListResponseDTO = new EventClassificationListResponseDTO();
            eventClassificationListResponseDTO.setId(eventClassification.getId());
            
            ConnectionMasterStatus status = connectorMasterStatusRepo.findByName(eventClassification.getStatus());
            eventClassificationListResponseDTO.setStatus(new Status(status.getName(), status.getIcon()));
            eventClassificationListResponseDTO.setEventClassificationId(eventClassification.getEventClassificationId());
//            eventClassificationListResponseDTO.setEventCategory(eventClassification.getEventClassificationTagging().getCategory());
//            eventClassificationListResponseDTO.setAssociatedSubcategory(eventClassification.getEventClassificationTagging().getAssociatedSubCategory());
//            eventClassificationListResponseDTO.setLowLevelCategory(eventClassification.getEventClassificationTagging().getLowlevelCategory());
            eventClassificationListResponseDTO.setEventClassificationName(eventClassification.getEventClassificationName());
//            eventClassificationListResponseDTO.setGroupBy(eventClassification.getEventClassificationTagging().getGroupBy());
//            eventClassificationListResponseDTO.setTechniques(eventClassification.getTechniques());
            eventClassificationListResponseDTO.setOrigin(eventClassification.getOrigin());

            eventClassification.getSchemaName().stream()
                    .filter(SchemaName::isFlag)
                    .findFirst()
                    .ifPresent(schema -> eventClassificationListResponseDTO.setSchema(schema.getSchema()));

            eventClassificationListResponseDTO.setTrigger(eventClassification.getStatus().equalsIgnoreCase("enable") ? true : false);

            eventClassificationListResponseDTO.setCreatedBy(eventClassification.getCreatedBy());

            eventClassificationListResponseDTO.setEventType(eventClassification.getEventClassificationTagging().getEventType());
            eventClassificationListResponseDTO.setCreatedOn(eventClassification.getCreatedOn().toLocalDate().toString());

            response.add(eventClassificationListResponseDTO);

        });


        return response;
    }


    public Page<EventClassificationEntity> findByIndexNameWithTrueFlagPaginated(String schemaName, String searchKey, Pageable pageable) {
        // Create base criteria for schema_name and is_deleted
        Criteria baseCriteria = new Criteria().andOperator(
                Criteria.where("schema_name")
                        .elemMatch(Criteria.where("flag").is(true)
                                .and("schema").is(schemaName)),
                Criteria.where("is_deleted").is(false)
        );

        // Add search criteria if searchKey is provided
        Criteria searchCriteria = new Criteria();
        if (searchKey != null && !searchKey.isEmpty()) {
            searchCriteria = Criteria.where("event_classification_name")
                    .regex(searchKey, "i"); // Case-insensitive regex search
        }

        // Combine criteria
        Criteria finalCriteria = new Criteria().andOperator(baseCriteria, searchCriteria);

        // Match operation with combined criteria
        AggregationOperation match = Aggregation.match(finalCriteria);

        // Count total (only non-deleted documents matching criteria)
        Aggregation countAggregation = Aggregation.newAggregation(match, Aggregation.count().as("total"));
        long total = mongoTemplate.aggregate(countAggregation, "event-classification", Document.class)
                .getMappedResults()
                .stream()
                .findFirst()
                .map(doc -> doc.getInteger("total"))
                .orElse(0);

        // Main query with pagination
        Aggregation aggregation = Aggregation.newAggregation(
                match,
                Aggregation.sort(Sort.Direction.DESC, "updated_on"),
                Aggregation.skip((long) pageable.getPageNumber() * pageable.getPageSize()),
                Aggregation.limit(pageable.getPageSize())
        );

        List<EventClassificationEntity> content = mongoTemplate
                .aggregate(aggregation, "event-classification", EventClassificationEntity.class)
                .getMappedResults();

        return new PageImpl<>(content, pageable, total);
    }
    
	@Override
	public ResponseDTO frameworkMappingDropdown() {
	
	return new ResponseDTO(true,List.of(new FrameworkDropdownDTO(UUID.randomUUID().toString(),"Mitre Mapping")) , null);
	}


	@Override
	public ResponseDTO getPipelineByEventId(String eventId, int page, int size) {
		 Map<String, Object> response = new HashMap<>();
		
		 Set<String> pipelineIdsByEventIds = getPipelineIdsByEventId(eventId);
		 Pageable pageable = PageRequest.of(page, size);
		 
		 Page<PipelineEntity> pipelinesPage = pipelineRepository.findAllByPipelineIdInAndPipelineStatus(pipelineIdsByEventIds, ConnectionStatusEnum.LIVE.getValue(),pageable);

		
		List<PipelineResponseDTO> pipelineResponseDTOs = new ArrayList<>(); 
//		Page<PipelineEntity> pipelinesPage = pipelineRepository.findAll(pageable);
		List<PipelineEntity> pipelines = pipelinesPage.getContent();
		pipelineResponseDTOs = pipelines.stream().map(pipeline -> {
			PipelineResponseDTO pipelineResponseDTO = new PipelineResponseDTO();
			pipelineResponseDTO.setAffected(false);
			pipelineResponseDTO.setGroupId(pipeline.getGroupId());
			pipelineResponseDTO.setConnectionId(pipeline.getConnectionId());
			pipelineResponseDTO.setPipelineId(pipeline.getPipelineId());
			pipelineResponseDTO.setPipelineName(pipeline.getPipelineName());
			pipelineResponseDTO.setId(pipeline.getId());
			pipelineResponseDTO.setVersionAndStage(pipeline.getVersionAndStage());
			ConnectionMasterStatus status = connectorMasterStatusRepo.findByName(pipeline.getPipelineStatus());
			PipelineStatusDTO pipelineStatusDTO = new PipelineStatusDTO();
			pipelineStatusDTO.setName(status.getName());
			pipelineStatusDTO.setIcon(status.getIcon());
			pipelineResponseDTO.setStatus(pipelineStatusDTO);
			return pipelineResponseDTO;
		} ).toList();
		
		response.put("pipelines", pipelineResponseDTOs);
		response.put(Constants.TOTAL_COUNT, pipelinesPage.getTotalElements());
		return new ResponseDTO(true, response, null);
	}


	@Override
	public ResponseDTO getTotalDocumentCountOfIndex(String indexName) {

		CountRequest countRequest = new CountRequest(indexName);
		countRequest.query(QueryBuilders.matchAllQuery());
		try {
			CountResponse countResponse = restHighLevelClient.count(countRequest, RequestOptions.DEFAULT);

			return new ResponseDTO(true, countResponse.getCount(), null);
		} catch (IOException e) {
			throw new ElasticCustomException(e, HttpStatus.BAD_REQUEST.toString(), "connection.error");
		}
	}


	@Override
	public ResponseDTO getEventClassification(String id) {
		Optional<EventClassificationEntity> eventClassification = eventClassificationRepository.findById(id);
		if(eventClassification.isEmpty()) {
			   throw new CatsCustomException(new IllegalArgumentException("id does not exist "), HttpStatus.NOT_FOUND.toString(), "data.does.not.exist");

		}
		Map<String, Object> result = new HashMap<>();
		eventClassification.get().setUpdatedOn(null);
		eventClassification.get().setCreatedOn(null);
        result.put("event-classification",eventClassification.get());
		return new ResponseDTO(true, result, null);
	}
	
	
	 public Set<String> getPipelineIdsByEventId(String eventId) {
	        MatchOperation match = Aggregation.match(
	            Criteria.where("selected_schema.selected_event_classifications.event_classification_id").is(eventId)
	        );

	        ProjectionOperation project = Aggregation.project("pipeline_id");

	        GroupOperation group = Aggregation.group("pipeline_id");

	        Aggregation aggregation = Aggregation.newAggregation(match, project, group);

	        List<org.bson.Document> results = mongoTemplate.aggregate(aggregation, "classification_v2", org.bson.Document.class)
	                                                      .getMappedResults();
	        return results.stream()
	                      .map(doc -> doc.getString("_id"))
	                      .collect(Collectors.toSet());
	    }
	 
	 @Override
     public ResponseDTO newHeaderSuggestionAndDataSuggestion(DataSuggestionDTO dto) {
         String alias = dto.getSchemaName();
         String header = dto.getHeaderName();

         if (header == null || header.isEmpty()) {
             throw new CatsCustomException(
                     new IllegalArgumentException("Header is required"),
                     HttpStatus.BAD_REQUEST.toString(),
                     "header.required"
             );
         }

         try {
             GetAliasesRequest aliasRequest = new GetAliasesRequest(alias);
             GetAliasesResponse aliasResponse = restHighLevelClient.indices().getAlias(aliasRequest, RequestOptions.DEFAULT);
             Set<String> indices = aliasResponse.getAliases().keySet();

             if (indices.isEmpty()) {
                 throw new CatsCustomException(new IllegalArgumentException("Index not found"),
                         HttpStatus.NOT_FOUND.toString(), "index.not.found");
             }

             String[] indicesArray = indices.toArray(new String[0]);

             List<String> suggestions = fetchFieldValuesFromESOptimized(indicesArray, header);

             return new ResponseDTO(true,
                     suggestions,
                     null);

         } catch (Exception e) {
             throw new CatsCustomException(new IllegalArgumentException("Error fetching data"),
                     HttpStatus.INTERNAL_SERVER_ERROR.toString(), "data.fetch.error");
         }
     }

    private List<String> fetchFieldValuesFromESOptimized(String[] indices, String fieldName) throws IOException {
        Set<String> uniqueValues = new LinkedHashSet<>();
        Map<String, Object> afterKey = null;
        int maxIterations = 1000;
        int iteration = 0;
        final int MAX_RESULTS = Integer.MAX_VALUE;

        while (iteration < maxIterations && uniqueValues.size() < MAX_RESULTS) {
            SearchRequest searchRequest = new SearchRequest(indices);
            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
            sourceBuilder.size(0);
            sourceBuilder.timeout(TimeValue.timeValueSeconds(30));

            CompositeAggregationBuilder compositeAgg = AggregationBuilders
                    .composite("composite_agg",
                            List.of(new TermsValuesSourceBuilder(fieldName)
                                    .field(fieldName)
                                    .missingBucket(true)))
                    .size(1000);

            if (afterKey != null) {
                compositeAgg.aggregateAfter(afterKey);
            }

            sourceBuilder.aggregation(compositeAgg);
            searchRequest.source(sourceBuilder);

            SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            CompositeAggregation agg = response.getAggregations().get("composite_agg");

            if (agg.getBuckets().isEmpty()) {
                break;
            }

            for (CompositeAggregation.Bucket bucket : agg.getBuckets()) {
                Object keyValue = bucket.getKey().get(fieldName);
                if (keyValue != null) {
                    uniqueValues.add(keyValue.toString());
                }
            }

            afterKey = agg.afterKey();
            if (afterKey == null || afterKey.isEmpty()) {
                break;
            }
            iteration++;
        }
        return new ArrayList<>(uniqueValues);
    }
}

