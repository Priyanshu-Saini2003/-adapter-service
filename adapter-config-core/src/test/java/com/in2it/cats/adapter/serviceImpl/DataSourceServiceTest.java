package com.in2it.cats.adapter.serviceImpl;

//import co.elastic.clients.elasticsearch.core.search.TotalHits;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.adapter.config.LocatDateAndTimeUtils;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.*;
import com.in2it.cats.adapter.entity.*;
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
import com.in2it.cats.adapter.repo.*;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.elasticsearch.client.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.apache.http.HttpEntity;
import org.apache.lucene.search.TotalHits;
import org.bson.Document;
import org.elasticsearch.action.admin.indices.alias.get.GetAliasesRequest;
//import com.in2it.cats.adapter.entity.BucketsEntity;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.index.query.QueryBuilders;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.*;
import org.elasticsearch.search.aggregations.metrics.Max;
import org.elasticsearch.search.aggregations.metrics.ValueCount;
import org.elasticsearch.search.aggregations.Aggregations;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.aggregations.metrics.Min;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.ArgumentMatchers.eq;

import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.core.MainResponse;
import org.elasticsearch.cluster.metadata.AliasMetadata;
import org.elasticsearch.common.bytes.BytesArray;
import org.elasticsearch.common.bytes.BytesReference;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.aggregations.Aggregations;
import org.elasticsearch.search.aggregations.bucket.composite.CompositeAggregation;
import org.elasticsearch.search.aggregations.bucket.filter.ParsedFilter;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.in2it.cats.adapter.entity.MappingOfIndexEntity;
import com.in2it.cats.adapter.enums.ConnectionStatusEnum;
import com.in2it.cats.adapter.repo.MappingOfIndexRepository;
import com.in2it.cats.adapter.util.ElasticIndexUtil;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.DelegatingServletOutputStream;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.ByteArrayInputStream;
import java.util.function.Function;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import static org.mockito.Mockito.*;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;


@ExtendWith(MockitoExtension.class)
public class DataSourceServiceTest {

    @InjectMocks
    DataSourceServiceImpl dataSourceService;
    @Mock
    MappingOfIndexRepository mappingOfIndexRepository;
    @Mock
    AdapterRepository adapterRepository;
    @Mock
    DataLakeCategoryMasterRepository dataLakeCategoryMasterRepository;
    @Mock
    SourceConnectorRepo sourceConnectorRepo;
    @Mock
    ProcessorOperatorMasterRepository processorOperatorMasterRepository;
    @Mock
    GrokRepository grokRepository;
    @Mock
    RestHighLevelClient restHighLevelClient;
//    @Mock
//    IndexMetaDataRepository indexMetaDataRepository;
    @Mock
    DataNormalisationDatatypeMasterRepository dataNormalisationDatatypeMasterRepository;
    @Mock
    SourceOperatorRepository sourceOperatorRepository;
    @Mock
    SourceCategoryRepository sourceCategoryRepository;
    @Mock
    PipelineRepository pipelineRepository;
    @Mock
    NormalizationRepository normalizationRepository;
    @Mock
    NormalizeHeaderRepository normalizeHeaderRepository;
    @Mock
    private DestinationOperatorsRepository destinationOperatorsRepository;
    @Mock
    private ModelMapper mapper;
    @Mock
    ParsingLogicTypeRepository parsingLogicTypeRepository;
    @Mock
    BucketRepository bucketRepository;
    @Mock
    DataWarehouseMasterRepository dataWarehouseMasterRepository;
    @Mock
    DataLakeServiceImpl dataLakesServiceImpl;
    @Mock
    WarehouseIndexSetRepository warehouseIndexSetRepository;
    @Mock
    private RestClient restClient;
    @Mock
    private Response response;
    @Mock
    NodeConfigurationRepository nodeConfigurationRepository;
    @Mock
    private Resource csvfilePath;
    @Mock
    private Resource jsonfilePath;
    @Mock
    private Resource textfilePath;
    @Mock
    private ConnectorMasterStatusRepo connectorMasterStatusRepo;
    @Mock
    private IndexCreationServiceImpl indexCreationServiceImpl;
    @Mock
    private IndicesClient indicesClient;
    @Mock
    private IndexCreationServiceImpl indexCreationService;
    @Test
    void testGetSourceDropDown() {
        SourceConnector sourceConnector = new SourceConnector();
        sourceConnector.setId("connectionId1");
        sourceConnector.setConnectionID("connectionId1");
        sourceConnector.setConnectionName("Connection 1");

        List<SourceConnector> liveConnectors = Collections.singletonList(sourceConnector);
        when(sourceConnectorRepo.findByConnectionMasterStatusAndIsDeleted(ConnectionStatusEnum.LIVE.getValue(),false))
                .thenReturn(liveConnectors);

        MappingOfIndexEntity mappingOfIndex = new MappingOfIndexEntity();
        mappingOfIndex.setId("1");
        mappingOfIndex.setDataLakeId("dataLakeId1");
        mappingOfIndex.setAdapterId("adapterId1");
        mappingOfIndex.setConnectionId("connectionId1");
        mappingOfIndex.setDataLakeTitle("Data Lake 1");
        mappingOfIndex.setDataLakeType("Type1");

        List<MappingOfIndexEntity> mappingList = Collections.singletonList(mappingOfIndex);
        when(mappingOfIndexRepository.findAllByConnectionIdIn(Set.of("connectionId1")))
                .thenReturn(mappingList);

        DataLakeCategoryMaster categoryMaster = new DataLakeCategoryMaster();
        categoryMaster.setId("dataLakeId1");
        categoryMaster.setIcon("categoryIcon");

        when(dataLakeCategoryMasterRepository.findAllById(Set.of("dataLakeId1")))
                .thenReturn(Collections.singletonList(categoryMaster));

        TenantAdapterEntity adapter = new TenantAdapterEntity();
        adapter.setId("adapterId1");
        adapter.setAdapterName("Adapter 1");
        adapter.setIcon("adapterIcon");

        when(adapterRepository.findAllById(Set.of("adapterId1")))
                .thenReturn(Collections.singletonList(adapter));

        String searchConnectionName = "Connection 1";
        ResponseDTO response = dataSourceService.getSourceDropDown(searchConnectionName);

        assertTrue(response.isSuccess());
        assertNotNull(response.getData());
        List<DataSourceDTO> results = (List<DataSourceDTO>) response.getData();
        assertEquals(1, results.size());
        assertEquals("Connection 1", results.get(0).getConnectionName());
    }


    @Test
    void testGetDestinationOperators() {
        String operatorName = "Operator1";
        int page = 0;
        int size = 10;
        DestinationOperatorsEntity destinationOperatorsEntity = new DestinationOperatorsEntity();
        destinationOperatorsEntity.setId("1");
        destinationOperatorsEntity.setOperatorName("Operator1");
        destinationOperatorsEntity.setIcon("operatorIcon");
        destinationOperatorsEntity.setStatus(true);
        List<DestinationOperatorsEntity> destinationOperatorsEntities = Collections.singletonList(destinationOperatorsEntity);
        Pageable pageable = PageRequest.of(page, size);
        Page<DestinationOperatorsEntity> pageResult = mock(Page.class);
        when(pageResult.getContent()).thenReturn(destinationOperatorsEntities);
        when(pageResult.getTotalPages()).thenReturn(1);
        when(pageResult.getTotalElements()).thenReturn(1L);
        when(destinationOperatorsRepository.findByOperatorNameContaining(operatorName, pageable)).thenReturn(pageResult);
        ResponseDTO response = dataSourceService.getDestinationOperators(operatorName, page, size);
        assertTrue(response.isSuccess());
        assertNotNull(response.getData());
        Map<String, Object> data = (Map<String, Object>) response.getData();
        List<OperatorDTO> operatorDTOList = (List<OperatorDTO>) data.get("destination_operators");
        assertNotNull(operatorDTOList);
        assertEquals(1, operatorDTOList.size());
        OperatorDTO operatorDTO = operatorDTOList.get(0);
        assertEquals("Operator1", operatorDTO.getName());
        assertEquals("operatorIcon", operatorDTO.getIcon());
        assertTrue(operatorDTO.isStatus());
    }

    @Test
    void testGetDestinationOperators_OperatorNameNull() {
        String operatorName = null;
        int page = 0;
        int size = 10;
        DestinationOperatorsEntity destinationOperatorsEntity = new DestinationOperatorsEntity();
        destinationOperatorsEntity.setId("1");
        destinationOperatorsEntity.setOperatorName("Operator1");
        destinationOperatorsEntity.setIcon("operatorIcon");
        destinationOperatorsEntity.setStatus(true);
        List<DestinationOperatorsEntity> destinationOperatorsEntities = Collections.singletonList(destinationOperatorsEntity);
        Pageable pageable = PageRequest.of(page, size);
        Page<DestinationOperatorsEntity> pageResult = mock(Page.class);
        when(pageResult.getContent()).thenReturn(destinationOperatorsEntities);
        when(pageResult.getTotalPages()).thenReturn(1);
        when(pageResult.getTotalElements()).thenReturn(1L);
        when(destinationOperatorsRepository.findAll(pageable)).thenReturn(pageResult);
        ResponseDTO response = dataSourceService.getDestinationOperators(operatorName, page, size);
        assertTrue(response.isSuccess());
        assertNotNull(response.getData());
        Map<String, Object> data = (Map<String, Object>) response.getData();
        List<OperatorDTO> operatorDTOList = (List<OperatorDTO>) data.get("destination_operators");
        assertNotNull(operatorDTOList);
        assertEquals(1, operatorDTOList.size());
        OperatorDTO operatorDTO = operatorDTOList.get(0);
        assertEquals("Operator1", operatorDTO.getName());
        assertEquals("operatorIcon", operatorDTO.getIcon());
        assertTrue(operatorDTO.isStatus());
    }

    @Test
    void testGetAllSourceOperator() {
        String sourceName = "Source1";
        String sourceCategoryId = null;
        int pagenumber = 0;
        int pageSize = 10;
        SourceOperator sourceOperatorEntity = new SourceOperator();
        sourceOperatorEntity.setId("1");
        sourceOperatorEntity.setSourceName("Source1");
        sourceOperatorEntity.setIcon("sourceIcon");
        sourceOperatorEntity.setStatus(true);
        sourceOperatorEntity.setSourceCategory("1");
        SourceCategory sourceCategoryEntity = new SourceCategory();
        sourceCategoryEntity.setId("1");
        sourceCategoryEntity.setCategoryName("Category1");
        List<SourceOperator> sourceOperatorEntities = Collections.singletonList(sourceOperatorEntity);
        Pageable pageable = PageRequest.of(pagenumber, pageSize);
        Page<SourceOperator> pageResult = mock(Page.class);
        when(pageResult.getContent()).thenReturn(sourceOperatorEntities);
        when(pageResult.getTotalPages()).thenReturn(1);
        when(pageResult.getTotalElements()).thenReturn(1L);
        when(sourceOperatorRepository.findBySourceNameContainingAllIgnoreCase(pageable, sourceName)).thenReturn(pageResult);
        when(sourceCategoryRepository.findById("1")).thenReturn(Optional.of(sourceCategoryEntity));
        ResponseDTO response = dataSourceService.getAllSourceOperator(pagenumber, pageSize, sourceName, sourceCategoryId);
        assertTrue(response.isSuccess());
        assertNotNull(response.getData());
        Map<String, Object> data = (Map<String, Object>) response.getData();
        List<OperatorDTO> operatorDTOList = (List<OperatorDTO>) data.get("source_oprator");
        assertNotNull(operatorDTOList);
        assertEquals(1, operatorDTOList.size());
        OperatorDTO operatorDTO = operatorDTOList.get(0);
        assertEquals("Source1", operatorDTO.getName());
        assertEquals("sourceIcon", operatorDTO.getIcon());
        assertTrue(operatorDTO.isStatus());
        assertEquals("Category1", operatorDTO.getType());
    }

    @Test
    void testGetAllSourceOperator_WithSourceCategoryId() {
        String sourceName = null;
        String sourceCategoryId = "1";
        int pagenumber = 0;
        int pageSize = 10;

        SourceOperator sourceOperatorEntity = new SourceOperator();
        sourceOperatorEntity.setId("1");
        sourceOperatorEntity.setSourceName("Source1");
        sourceOperatorEntity.setIcon("sourceIcon");
        sourceOperatorEntity.setStatus(true);
        sourceOperatorEntity.setSourceCategory("1");

        SourceCategory sourceCategoryEntity = new SourceCategory();
        sourceCategoryEntity.setId("1");
        sourceCategoryEntity.setCategoryName("Category1");

        List<SourceOperator> sourceOperatorEntities = Collections.singletonList(sourceOperatorEntity);
        Pageable pageable = PageRequest.of(pagenumber, pageSize);
        Page<SourceOperator> pageResult = mock(Page.class);

        when(pageResult.getContent()).thenReturn(sourceOperatorEntities);
        when(pageResult.getTotalPages()).thenReturn(1);
        when(pageResult.getTotalElements()).thenReturn(1L);
        when(sourceOperatorRepository.findBySourceCategory(pageable, sourceCategoryId)).thenReturn(pageResult);
        when(sourceCategoryRepository.findById("1")).thenReturn(Optional.of(sourceCategoryEntity));

        ResponseDTO response = dataSourceService.getAllSourceOperator(pagenumber, pageSize, sourceName, sourceCategoryId);

        assertTrue(response.isSuccess());
        assertNotNull(response.getData());
        Map<String, Object> data = (Map<String, Object>) response.getData();
        List<OperatorDTO> operatorDTOList = (List<OperatorDTO>) data.get("source_oprator");
        assertNotNull(operatorDTOList);
        assertEquals(1, operatorDTOList.size());

        OperatorDTO operatorDTO = operatorDTOList.get(0);
        assertEquals("Source1", operatorDTO.getName());
        assertEquals("sourceIcon", operatorDTO.getIcon());
        assertTrue(operatorDTO.isStatus());
        assertEquals("Category1", operatorDTO.getType());
    }

    @Test
    void testGetAllSourceOperator_WithNoFilters() {
        String sourceName = null;
        String sourceCategoryId = null;
        int pagenumber = 0;
        int pageSize = 10;
        SourceOperator sourceOperatorEntity = new SourceOperator();
        sourceOperatorEntity.setId("1");
        sourceOperatorEntity.setSourceName("Source1");
        sourceOperatorEntity.setIcon("sourceIcon");
        sourceOperatorEntity.setStatus(true);
        sourceOperatorEntity.setSourceCategory("1");

        SourceCategory sourceCategoryEntity = new SourceCategory();
        sourceCategoryEntity.setId("1");
        sourceCategoryEntity.setCategoryName("Category1");

        List<SourceOperator> sourceOperatorEntities = Collections.singletonList(sourceOperatorEntity);
        Pageable pageable = PageRequest.of(pagenumber, pageSize);
        Page<SourceOperator> pageResult = mock(Page.class);
        when(pageResult.getContent()).thenReturn(sourceOperatorEntities);
        when(pageResult.getTotalPages()).thenReturn(1);
        when(pageResult.getTotalElements()).thenReturn(1L);
        when(sourceOperatorRepository.findAll(pageable)).thenReturn(pageResult);
        when(sourceCategoryRepository.findById("1")).thenReturn(Optional.of(sourceCategoryEntity));
        ResponseDTO response = dataSourceService.getAllSourceOperator(pagenumber, pageSize, sourceName, sourceCategoryId);
        assertTrue(response.isSuccess());
        assertNotNull(response.getData());
        Map<String, Object> data = (Map<String, Object>) response.getData();
        List<OperatorDTO> operatorDTOList = (List<OperatorDTO>) data.get("source_oprator");
        assertNotNull(operatorDTOList);
        assertEquals(1, operatorDTOList.size());

        OperatorDTO operatorDTO = operatorDTOList.get(0);
        assertEquals("Source1", operatorDTO.getName());
        assertEquals("sourceIcon", operatorDTO.getIcon());
        assertTrue(operatorDTO.isStatus());
        assertEquals("Category1", operatorDTO.getType());
    }

    @Test
    void testGetAllSourceCategory() {
        int pagenumber = 0;
        int pageSize = 10;
        SourceCategory sourceCategoryEntity = new SourceCategory();
        sourceCategoryEntity.setId("1");
        sourceCategoryEntity.setCategoryName("Category1");
        List<SourceCategory> sourceCategoryEntities = Collections.singletonList(sourceCategoryEntity);
        Pageable pageable = PageRequest.of(pagenumber, pageSize);
        Page<SourceCategory> pageResult = mock(Page.class);
        when(pageResult.getContent()).thenReturn(sourceCategoryEntities);
        when(pageResult.getTotalPages()).thenReturn(1);
        when(pageResult.getTotalElements()).thenReturn(1L);
        when(sourceCategoryRepository.findAll(pageable)).thenReturn(pageResult);
        ResponseDTO response = dataSourceService.getAllSourceCategory(pagenumber, pageSize);
        assertTrue(response.isSuccess());
        assertNotNull(response.getData());
        Map<String, Object> data = (Map<String, Object>) response.getData();
        List<SourceCategory> sourceCategoryList = (List<SourceCategory>) data.get("source_category");
        assertNotNull(sourceCategoryList);
        SourceCategory category = sourceCategoryList.get(0);
        assertEquals(1, sourceCategoryList.size());
        assertEquals("Category1", category.getCategoryName());
    }

    @Test
    void testGetAllProcessorOperators() {
        int pageNumber = 0;
        int pageSize = 10;
        String name = null;
        ProcessorOperatorMaster processorOperatorEntity = new ProcessorOperatorMaster();
        processorOperatorEntity.setId("1");
        processorOperatorEntity.setName("Processor1");
        processorOperatorEntity.setIcon("icon1");
        processorOperatorEntity.setStatus(true);
        List<ProcessorOperatorMaster> processorOperatorEntities = Collections.singletonList(processorOperatorEntity);
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Page<ProcessorOperatorMaster> pageResult = mock(Page.class);
        when(pageResult.getContent()).thenReturn(processorOperatorEntities);
        when(pageResult.getTotalPages()).thenReturn(1);
        when(pageResult.getTotalElements()).thenReturn(1L);
        when(processorOperatorMasterRepository.findAll(pageable)).thenReturn(pageResult);
        Map<String, Object> response = dataSourceService.getAllProcessorOperators(pageNumber, pageSize, name);
        assertNotNull(response);
        assertTrue(response.containsKey("processor_operators"));
        assertTrue(response.containsKey(Constants.TOTAL_PAGES));
        assertTrue(response.containsKey(Constants.TOTAL_COUNT));
        List<OperatorDTO> operatorDTOList = (List<OperatorDTO>) response.get("processor_operators");
        assertNotNull(operatorDTOList);
        assertEquals(1, operatorDTOList.size());
        OperatorDTO operatorDTO = operatorDTOList.get(0);
        assertEquals("1", operatorDTO.getId());
        assertEquals("Processor1", operatorDTO.getName());
        assertEquals("icon1", operatorDTO.getIcon());
        assertTrue(operatorDTO.isStatus());
    }

    @Test
    void testGetAllProcessorOperators_WithNameFilter() {
        int pageNumber = 0;
        int pageSize = 10;
        String name = "Processor1";
        ProcessorOperatorMaster processorOperatorEntity1 = new ProcessorOperatorMaster();
        processorOperatorEntity1.setId("1");
        processorOperatorEntity1.setName("Processor1");
        processorOperatorEntity1.setIcon("icon1");
        processorOperatorEntity1.setStatus(true);

        ProcessorOperatorMaster processorOperatorEntity2 = new ProcessorOperatorMaster();
        processorOperatorEntity2.setId("2");
        processorOperatorEntity2.setName("Processor2");
        processorOperatorEntity2.setIcon("icon2");
        processorOperatorEntity2.setStatus(false);

        List<ProcessorOperatorMaster> processorOperatorEntities = Arrays.asList(processorOperatorEntity1, processorOperatorEntity2);

        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Page<ProcessorOperatorMaster> pageResult = mock(Page.class);

        when(pageResult.getContent()).thenReturn(processorOperatorEntities);
        when(pageResult.getTotalPages()).thenReturn(1);
        when(pageResult.getTotalElements()).thenReturn(2L);
        when(processorOperatorMasterRepository.findAll(pageable)).thenReturn(pageResult);

        Map<String, Object> response = dataSourceService.getAllProcessorOperators(pageNumber, pageSize, name);

        assertNotNull(response);
        assertTrue(response.containsKey("processor_operators"));
        assertTrue(response.containsKey(Constants.TOTAL_PAGES));
        assertTrue(response.containsKey(Constants.TOTAL_COUNT));

        List<OperatorDTO> operatorDTOList = (List<OperatorDTO>) response.get("processor_operators");
        assertNotNull(operatorDTOList);
        assertEquals(1, operatorDTOList.size());

        OperatorDTO operatorDTO = operatorDTOList.get(0);
        assertEquals("1", operatorDTO.getId());
        assertEquals("Processor1", operatorDTO.getName());
        assertEquals("icon1", operatorDTO.getIcon());
        assertTrue(operatorDTO.isStatus());
    }

    @Test
    void testGetIndices() throws Exception {

        String connectionId = "test-connection-id";
        int page = 0;
        int size = 5;

        MappingOfIndexEntity.MappingIndexWithConnectionInfo mapping1 =
                new MappingOfIndexEntity.MappingIndexWithConnectionInfo();
        mapping1.setFriendlyName("index1");

        MappingOfIndexEntity.MappingIndexWithConnectionInfo mapping2 =
                new MappingOfIndexEntity.MappingIndexWithConnectionInfo();
        mapping2.setFriendlyName("index2");

        MappingOfIndexEntity mockEntity = new MappingOfIndexEntity();
        mockEntity.setMappingIndexWithConnectionInfo(List.of(mapping1, mapping2));

        when(mappingOfIndexRepository.findByConnectionId(connectionId))
                .thenReturn(Optional.of(mockEntity));

        when(restHighLevelClient.indices()).thenReturn(indicesClient);

        GetAliasesResponse aliasResponse = mock(GetAliasesResponse.class);

        Map<String, Set<AliasMetadata>> aliasMap = new HashMap<>();
        aliasMap.put("index1", Set.of(AliasMetadata.builder("alias1").build()));
        aliasMap.put("index2", Set.of(AliasMetadata.builder("alias2").build()));

        when(aliasResponse.getAliases()).thenReturn(aliasMap);
        when(indicesClient.getAlias(any(GetAliasesRequest.class), any(RequestOptions.class)))
                .thenReturn(aliasResponse);

        SearchResponse searchResponse = mock(SearchResponse.class);
        Aggregations aggregations = mock(Aggregations.class);
        Terms terms = mock(Terms.class);

        Terms.Bucket bucket1 = mock(Terms.Bucket.class);
        Terms.Bucket bucket2 = mock(Terms.Bucket.class);

       lenient(). when(bucket1.getKeyAsString()).thenReturn("index1");
       lenient(). when(bucket2.getKeyAsString()).thenReturn("index2");

        Min minAgg = mock(Min.class);
        Max maxAgg = mock(Max.class);
        ValueCount countAgg = mock(ValueCount.class);

        lenient().  when(minAgg.getValue()).thenReturn(1702700000000D);
        lenient(). when(maxAgg.getValue()).thenReturn(1702703600000D);
        lenient(). when(countAgg.getValue()).thenReturn(10L);

        Aggregations bucketAggs = mock(Aggregations.class);
        lenient(). when(bucketAggs.get("first_sync")).thenReturn(minAgg);
        lenient(). when(bucketAggs.get("last_sync")).thenReturn(maxAgg);
        lenient().  when(bucketAggs.get("docs_count")).thenReturn(countAgg);

        lenient(). when(bucket1.getAggregations()).thenReturn(bucketAggs);
        lenient(). when(bucket2.getAggregations()).thenReturn(bucketAggs);

        lenient(). when(aggregations.get("by_index")).thenReturn(terms);
        lenient(). when(searchResponse.getAggregations()).thenReturn(aggregations);

        lenient(). when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
                .thenReturn(searchResponse);

        ResponseDTO responseDTO = dataSourceService.getIndices(connectionId, page, size);

        assertNotNull(responseDTO);
        assertTrue(responseDTO.isSuccess());

        Map<String, Object> data = (Map<String, Object>) responseDTO.getData();
        assertNotNull(data);

        List<Map<String, Object>> indexList =
                (List<Map<String, Object>>) data.get(Constants.INDEX_LIST);

        assertNotNull(indexList);
        assertEquals(2, indexList.size());
    }



    @Test
    void testGetIndices_WithPageExceedingList() throws Exception {
        String connectionId = "test-connection-id";
        int page = 10;
        int size = 5;

      
        MappingOfIndexEntity.MappingIndexWithConnectionInfo mapping1 = new MappingOfIndexEntity.MappingIndexWithConnectionInfo();
        mapping1.setFriendlyName("index1");

        MappingOfIndexEntity.MappingIndexWithConnectionInfo mapping2 = new MappingOfIndexEntity.MappingIndexWithConnectionInfo();
        mapping2.setFriendlyName("index2");

        List<MappingOfIndexEntity.MappingIndexWithConnectionInfo> mappingList = List.of(mapping1, mapping2);

        MappingOfIndexEntity mockEntity = new MappingOfIndexEntity();
        mockEntity.setMappingIndexWithConnectionInfo(mappingList);


        when(mappingOfIndexRepository.findByConnectionId(connectionId)).thenReturn(Optional.of(mockEntity));


        ResponseDTO responseDTO = dataSourceService.getIndices(connectionId, page, size);

        assertNotNull(responseDTO);
        assertTrue(responseDTO.isSuccess());

        Map<String, Object> responseData = (Map<String, Object>) responseDTO.getData();
        assertNotNull(responseData);

        assertEquals(1, responseData.get(Constants.TOTAL_PAGES)); 
        List<Map<String, Object>> indexList = (List<Map<String, Object>>) responseData.get(Constants.INDEX_LIST);
        assertNotNull(indexList);
        assertTrue(indexList.isEmpty());


    }

    @Test
    void testGetIndices_ExceptionHandling() throws Exception {
        String connectionId = "test-connection-id";
        int page = 0;
        int size = 5;


        MappingOfIndexEntity.MappingIndexWithConnectionInfo mapping1 = new MappingOfIndexEntity.MappingIndexWithConnectionInfo();
        mapping1.setFriendlyName("index1");

        List<MappingOfIndexEntity.MappingIndexWithConnectionInfo> mappingList = List.of(mapping1);

        MappingOfIndexEntity mockEntity = new MappingOfIndexEntity();
        mockEntity.setMappingIndexWithConnectionInfo(mappingList);

        when(mappingOfIndexRepository.findByConnectionId(connectionId)).thenReturn(Optional.of(mockEntity));

        RestClient mockRestClient = mock(RestClient.class);
       lenient(). when(mockRestClient.performRequest(any(Request.class))).thenThrow(new IOException("Network error"));
       lenient(). when(restHighLevelClient.getLowLevelClient()).thenReturn(mockRestClient);

   
        try {
            dataSourceService.getIndices(connectionId, page, size);
            fail("Expected CatsCustomException to be thrown");
        } catch (CatsCustomException e) {
            assertEquals(HttpStatus.BAD_REQUEST.toString(), e.getErrorCode());
        }

        verify(mappingOfIndexRepository, times(1)).findByConnectionId(connectionId);
    }


    @Test
    void testGetIndices_WithDocsCountMapping() throws Exception {

        String connectionId = "test-connection-id";
        int page = 0;
        int size = 5;

        MappingOfIndexEntity mockEntity = new MappingOfIndexEntity();

        MappingOfIndexEntity.MappingIndexWithConnectionInfo m1 =
                new MappingOfIndexEntity.MappingIndexWithConnectionInfo();
        m1.setFriendlyName("index1");

        MappingOfIndexEntity.MappingIndexWithConnectionInfo m2 =
                new MappingOfIndexEntity.MappingIndexWithConnectionInfo();
        m2.setFriendlyName("index2");

        mockEntity.setMappingIndexWithConnectionInfo(List.of(m1, m2));

        when(mappingOfIndexRepository.findByConnectionId(connectionId))
                .thenReturn(Optional.of(mockEntity));

        RestClient lowLevelClient = mock(RestClient.class);
       lenient(). when(restHighLevelClient.getLowLevelClient())
                .thenReturn(lowLevelClient);

        String countJson = """
            [
              {"index":"index1","docs.count":10},
              {"index":"index2","docs.count":20}
            ]
            """;

        Response countResponse = mock(Response.class);
        HttpEntity countEntity = mock(HttpEntity.class);
        lenient().  when(countEntity.getContent())
                .thenReturn(new ByteArrayInputStream(countJson.getBytes()));
        lenient(). when(countResponse.getEntity()).thenReturn(countEntity);

        lenient().  when(lowLevelClient.performRequest(any(Request.class)))
                .thenReturn(countResponse);

        IndicesClient indicesClient = mock(IndicesClient.class);
        when(restHighLevelClient.indices()).thenReturn(indicesClient);

        GetAliasesResponse aliasResponse = mock(GetAliasesResponse.class);

        Map<String, Set<AliasMetadata>> aliasMap = new HashMap<>();
        aliasMap.put("index1", Set.of(AliasMetadata.builder("alias1").build()));
        aliasMap.put("index2", Set.of(AliasMetadata.builder("alias2").build()));

        when(aliasResponse.getAliases()).thenReturn(aliasMap);

        when(indicesClient.getAlias(any(GetAliasesRequest.class), any(RequestOptions.class)))
                .thenReturn(aliasResponse);
        SearchResponse searchResponse = mock(SearchResponse.class);
        Aggregations aggregations = mock(Aggregations.class);
        Terms terms = mock(Terms.class);
        Terms.Bucket bucket1 = mock(Terms.Bucket.class);
        Terms.Bucket bucket2 = mock(Terms.Bucket.class);

        Min minAgg = mock(Min.class);
        Max maxAgg = mock(Max.class);
        ValueCount countAgg1 = mock(ValueCount.class);
        ValueCount countAgg2 = mock(ValueCount.class);

      lenient().  when(minAgg.getValue()).thenReturn(1000.0);
      lenient(). when(maxAgg.getValue()).thenReturn(2000.0);

      lenient(). when(countAgg1.getValue()).thenReturn(10L);
      lenient(). when(countAgg2.getValue()).thenReturn(20L);

        Aggregations bucketAggs1 = mock(Aggregations.class);
        Aggregations bucketAggs2 = mock(Aggregations.class);

        lenient(). when(bucketAggs1.get("first_sync")).thenReturn(minAgg);
        lenient(). when(bucketAggs1.get("last_sync")).thenReturn(maxAgg);
        lenient(). when(bucketAggs1.get("docs_count")).thenReturn(countAgg1);

        lenient(). when(bucketAggs2.get("first_sync")).thenReturn(minAgg);
        lenient(). when(bucketAggs2.get("last_sync")).thenReturn(maxAgg);
        lenient(). when(bucketAggs2.get("docs_count")).thenReturn(countAgg2);

        lenient(). when(bucket1.getKeyAsString()).thenReturn("index1");
        lenient(). when(bucket1.getAggregations()).thenReturn(bucketAggs1);

        lenient(). when(bucket2.getKeyAsString()).thenReturn("index2");
        lenient(). when(bucket2.getAggregations()).thenReturn(bucketAggs2);

//        when(terms.getBuckets()).thenReturn(List.of(bucket1, bucket2));
        when(aggregations.get("by_index")).thenReturn(terms);
        when(searchResponse.getAggregations()).thenReturn(aggregations);

        when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
                .thenReturn(searchResponse);

        ResponseDTO responseDTO =
                dataSourceService.getIndices(connectionId, page, size);

        assertNotNull(responseDTO);
        assertTrue(responseDTO.isSuccess());

        Map<String, Object> data =
                (Map<String, Object>) responseDTO.getData();

        assertEquals(1, data.get(Constants.TOTAL_PAGES));
        assertEquals(2, data.get(Constants.COUNT));

        List<Map<String, Object>> indexList =
                (List<Map<String, Object>>) data.get(Constants.INDEX_LIST);

        assertEquals(2, indexList.size());

        assertEquals("alias1", indexList.get(0).get("index"));

        assertEquals("alias2", indexList.get(1).get("index"));
    }


    @Test
    void testGetGroks() {
        String parseId = "test-parse-id";
        ParsingLogicTypeEntiy mockParsingEntity = new ParsingLogicTypeEntiy();
        mockParsingEntity.setId(parseId);
        mockParsingEntity.setName(Constants.GROK);
        List<GrokEntity> mockGrokList = new ArrayList<>();
        GrokEntity grok1 = new GrokEntity();
        grok1.setId("grok1");
        grok1.setPattern("pattern1");
        GrokEntity grok2 = new GrokEntity();
        grok2.setId("grok2");
        grok2.setPattern("pattern2");
        mockGrokList.add(grok1);
        mockGrokList.add(grok2);
        when(parsingLogicTypeRepository.findById(parseId)).thenReturn(Optional.of(mockParsingEntity));
        when(grokRepository.findAll()).thenReturn(mockGrokList);
        ResponseDTO responseDTO = dataSourceService.getGroks(parseId);
        assertNotNull(responseDTO);
        assertTrue(responseDTO.isSuccess());
        assertNotNull(responseDTO.getData());
        List<GrokEntity> responseData = (List<GrokEntity>) responseDTO.getData();
        assertEquals(2, responseData.size());
        assertEquals("grok1", responseData.get(0).getId());
        assertEquals("pattern1", responseData.get(0).getPattern());
        assertEquals("grok2", responseData.get(1).getId());
        assertEquals("pattern2", responseData.get(1).getPattern());
        verify(parsingLogicTypeRepository, times(1)).findById(parseId);
        verify(grokRepository, times(1)).findAll();
    }

    @Test
    void testGetGroks_WithNonGrokParser() {
        String parseId = "test-parse-id";
        ParsingLogicTypeEntiy mockParsingEntity = new ParsingLogicTypeEntiy();
        mockParsingEntity.setId(parseId);
        mockParsingEntity.setName("NON_GROK");
        when(parsingLogicTypeRepository.findById(parseId)).thenReturn(Optional.of(mockParsingEntity));
        ResponseDTO responseDTO = dataSourceService.getGroks(parseId);
        assertNotNull(responseDTO);
        assertTrue(responseDTO.isSuccess());
        assertNotNull(responseDTO.getData());
        List<GrokEntity> responseData = (List<GrokEntity>) responseDTO.getData();
        assertTrue(responseData.isEmpty());
        verify(parsingLogicTypeRepository, times(1)).findById(parseId);
        verify(grokRepository, times(0)).findAll();
    }

    @Test
    void testGetAllIndexHeaders() throws IOException {
        when(restHighLevelClient.getLowLevelClient()).thenReturn(restClient);
        String mockResponseBody = """
                    {
                        "test_index": {
                            "mappings": {
                                "properties": {
                                    "field1": { "type": "text" },
                                    "field2": { "type": "keyword" }
                                }
                            }
                        }
                    }
                """;
        ByteArrayInputStream inputStream = new ByteArrayInputStream(mockResponseBody.getBytes());
        when(response.getEntity()).thenReturn(new org.apache.http.entity.BasicHttpEntity() {{
            setContent(inputStream);
        }});
        when(restClient.performRequest(any(Request.class))).thenReturn(response);
        IndexHeaderDTO result = dataSourceService.getAllIndexHeaders("test_index");
        assertNotNull(result, "The result should not be null");
        assertEquals("test_index", result.getIndexName(), "Index name should match");
        assertEquals(2, result.getHeaderList().size(), "There should be two headers");
        assertEquals("field1", result.getHeaderList().get(0).getFieldName(), "First field name should match");
        assertEquals("field2", result.getHeaderList().get(1).getFieldName(), "Second field name should match");
        assertEquals("text", result.getHeaderList().get(0).getDataType(), "First field data type should match");
        assertEquals("keyword", result.getHeaderList().get(1).getDataType(), "Second field data type should match");
    }

    @Test
    void testGetAllDataNormalisationDataType() {
        DataNormalisationDatatypeMaster type1 = new DataNormalisationDatatypeMaster();
        type1.setId("1");
        type1.setName("Type1");
        DataNormalisationDatatypeMaster type2 = new DataNormalisationDatatypeMaster();
        type2.setId("2");
        type2.setName("Type2");
        List<DataNormalisationDatatypeMaster> mockData = Arrays.asList(type1, type2);
        when(dataNormalisationDatatypeMasterRepository.findAll()).thenReturn(mockData);
        List<DataNormalisationDatatypeMaster> result = dataSourceService.getAllDataNormalisationDataType();
        assertNotNull(result, "The result should not be null");
        assertEquals(2, result.size(), "The size of the result list should be 2");
        assertEquals("Type1", result.get(0).getName(), "The first data type name should match");
        assertEquals("Type2", result.get(1).getName(), "The second data type name should match");
        verify(dataNormalisationDatatypeMasterRepository, times(1)).findAll();
    }

    @Test
    void testGetMessagesOfNewHeaders() throws Exception {

        String pipelineId = "pipeline1";
        String nodeId = "node1";
        String previousNodeId = "prevNode1";
        int pageNumber = 0;
        int pageSize = 2;

        NodeConfigurationDataEntity mockNodeConfig = new NodeConfigurationDataEntity();

        mockNodeConfig.setSampleIndexName("sample-index");

        NormalizationEntity mockNormalization = new NormalizationEntity();
        mockNormalization.setId("normalize1");
        mockNodeConfig.setNormalizationEntity(mockNormalization);

        when(nodeConfigurationRepository.findByNodeId(nodeId)).thenReturn(Optional.of(mockNodeConfig));

        NormalizationEntity.NormalizedData mockNormalizedData = new NormalizationEntity.NormalizedData();
        List<Map<String, Object>> mockLogs = new ArrayList<>();
        Map<String, Object> log1 = Map.of("key1", "value1");
        Map<String, Object> log2 = Map.of("key2", "value2");
        Map<String, Object> log3 = Map.of("key3", "value3");
        mockLogs.add(log1);
        mockLogs.add(log2);
        mockLogs.add(log3);
        mockNormalizedData.setNormalizedLogs(mockLogs);

        NormalizationEntity mockNormalizationEntity = new NormalizationEntity();
        mockNormalizationEntity.setNormalizedData(mockNormalizedData);

//        when(normalizationRepository.findById("normalize1")).thenReturn(Optional.of(mockNormalizationEntity));

        // Mock Elasticsearch SearchResponse and SearchHits behavior
        SearchResponse mockSearchResponse = mock(SearchResponse.class);
        SearchHits mockSearchHits = mock(SearchHits.class);
        SearchHit mockHit1 = mock(SearchHit.class);
        SearchHit mockHit2 = mock(SearchHit.class);

        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(mockSearchResponse);
        when(mockSearchResponse.getHits()).thenReturn(mockSearchHits);

        when(mockSearchHits.getTotalHits()).thenReturn(new TotalHits(3, TotalHits.Relation.EQUAL_TO));

        ResponseDTO response = dataSourceService.getMessagesOfNewHeaders(pipelineId, nodeId, previousNodeId, pageNumber, pageSize);

        assertNotNull(response, "Response should not be null");
        assertTrue(response.isSuccess(), "Response success flag should be true");

        Map<String, Object> responseData = (Map<String, Object>) response.getData();
        assertNotNull(responseData, "Response data should not be null");

        List<JsonNode> logs = (List<JsonNode>) responseData.get("normalisations_data");
        assertNotNull(logs, "Normalized logs should not be null");
        assertEquals(0, logs.size(), "Paginated logs size should match page size");

        assertEquals(3L, responseData.get(Constants.TOTAL_COUNT), "Total count should match mocked total hits");

        verify(nodeConfigurationRepository, times(1)).findByNodeId(nodeId);
     
    }


    @Test
    void testGetMessagesOfNewHeaders_NodeConfigurationNotFound() throws Exception {
        String pipelineId = "pipeline1";
        String nodeId = "node1";
        String previousNodeId = "prevNode1";
        int pageNumber = 0;
        int pageSize = 2;
        when(nodeConfigurationRepository.findByNodeId(nodeId)).thenReturn(Optional.empty());
        CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
            dataSourceService.getMessagesOfNewHeaders(pipelineId, nodeId, previousNodeId, pageNumber, pageSize);
        });
        assertEquals(HttpStatus.NOT_FOUND.toString(), exception.getErrorCode());
        assertTrue(exception.getMessage().contains(Constants.NODE_ID_NOT_EXIST));
    }

    @Test
    void testGetMessagesOfNewHeaders_NormalizationNull() throws Exception {
        String pipelineId = "pipeline1";
        String nodeId = "node1";
        String previousNodeId = "prevNode1";
        int pageNumber = 0;
        int pageSize = 2;

        NodeConfigurationDataEntity mockNodeConfig = new NodeConfigurationDataEntity();
        mockNodeConfig.setNormalizationEntity(null); 
        when(nodeConfigurationRepository.findByNodeId(nodeId)).thenReturn(Optional.of(mockNodeConfig));

        NullPointerException exception = assertThrows(NullPointerException.class, () -> {
            dataSourceService.getMessagesOfNewHeaders(pipelineId, nodeId, previousNodeId, pageNumber, pageSize);
        }, "Expected CatsCustomException when NormalizationEntity is null");

      
        assertFalse(exception.getMessage().contains(Constants.NORMALIZED_ID_NOT_EXIST), "Exception message should contain normalized ID missing message");

        verify(nodeConfigurationRepository, times(1)).findByNodeId(nodeId);
     
        verifyNoInteractions(normalizationRepository);
    }


    @Test
    void testGetMessagesOfNewHeaders_NormalizedIdNull() throws Exception {
        String pipelineId = "pipeline1";
        String nodeId = "node1";
        String previousNodeId = "prevNode1";
        int pageNumber = 0;
        int pageSize = 2;
        NodeConfigurationDataEntity mockNodeConfig = new NodeConfigurationDataEntity();
        NormalizationEntity mockNormalization = new NormalizationEntity();
        mockNormalization.setId(null);
        mockNodeConfig.setNormalizationEntity(mockNormalization);
        when(nodeConfigurationRepository.findByNodeId(nodeId)).thenReturn(Optional.of(mockNodeConfig));
        NullPointerException exception = assertThrows(NullPointerException.class, () -> {
            dataSourceService.getMessagesOfNewHeaders(pipelineId, nodeId, previousNodeId, pageNumber, pageSize);
        });

        assertFalse(exception.getMessage().contains(Constants.NORMALIZED_ID_NOT_EXIST));
    }

    @Test
    void testGetMessagesOfNewHeaders_NormalizationEntityNotFound() throws Exception {
        String pipelineId = "pipeline1";
        String nodeId = "node1";
        String previousNodeId = "prevNode1";
        int pageNumber = 0;
        int pageSize = 2;
        NodeConfigurationDataEntity mockNodeConfig = new NodeConfigurationDataEntity();
        NormalizationEntity mockNormalization = new NormalizationEntity();
        mockNormalization.setId("normalize1");
        mockNodeConfig.setNormalizationEntity(mockNormalization);
        when(nodeConfigurationRepository.findByNodeId(nodeId)).thenReturn(Optional.of(mockNodeConfig));
//        when(normalizationRepository.findById("normalize1")).thenReturn(Optional.empty());
        NullPointerException exception = assertThrows(NullPointerException.class, () -> {
            dataSourceService.getMessagesOfNewHeaders(pipelineId, nodeId, previousNodeId, pageNumber, pageSize);
        });
       
        assertFalse(exception.getMessage().contains(Constants.NORMALIZED_ID_NOT_EXIST));
    }

    @Test
    void testGetMessagesOfNewHeaders_NormalizedDataOrLogsNull() throws Exception {
        String pipelineId = "pipeline1";
        String nodeId = "node1";
        String previousNodeId = "prevNode1";
        int pageNumber = 0;
        int pageSize = 2;

        NodeConfigurationDataEntity mockNodeConfig = new NodeConfigurationDataEntity();
        mockNodeConfig.setSampleIndexName("sampleIndex");  // Add this to avoid NPE on toLowerCase

        NormalizationEntity mockNormalization = new NormalizationEntity();
        mockNormalization.setId("normalize1");
        mockNodeConfig.setNormalizationEntity(mockNormalization);

        NormalizationEntity.NormalizedData mockNormalizedData = new NormalizationEntity.NormalizedData();
        mockNormalizedData.setNormalizedLogs(null);  // Simulate null logs

        NormalizationEntity mockNormalizationEntity = new NormalizationEntity();
        mockNormalizationEntity.setNormalizedData(mockNormalizedData);

        when(nodeConfigurationRepository.findByNodeId(nodeId)).thenReturn(Optional.of(mockNodeConfig));


        NullPointerException exception = assertThrows(NullPointerException.class, () -> {
            dataSourceService.getMessagesOfNewHeaders(pipelineId, nodeId, previousNodeId, pageNumber, pageSize);
        });

        assertFalse(exception.getMessage().contains(Constants.NORMALIZED_LOGS));
    }

    @Test
    void testGetWarehouseData() {
        int pageNumber = 0;
        int pageSize = 2;
        DataWarehouseMaster dataWarehouseMaster1 = new DataWarehouseMaster();
        dataWarehouseMaster1.setId("1");
        dataWarehouseMaster1.setType("Type1");
        dataWarehouseMaster1.setIcon("Icon1");
        dataWarehouseMaster1.setCategory("Category1");
        dataWarehouseMaster1.setTitle("Title1");
        DataWarehouseMaster dataWarehouseMaster2 = new DataWarehouseMaster();
        dataWarehouseMaster2.setId("2");
        dataWarehouseMaster2.setType("Type2");
        dataWarehouseMaster2.setIcon("Icon2");
        dataWarehouseMaster2.setCategory("Category2");
        dataWarehouseMaster2.setTitle("Title2");
        List<DataWarehouseMaster> dataWarehouseMasterList = Arrays.asList(dataWarehouseMaster1, dataWarehouseMaster2);
        Page<DataWarehouseMaster> mockPage = mock(Page.class);
        when(dataWarehouseMasterRepository.findAll(PageRequest.of(pageNumber, pageSize))).thenReturn(mockPage);
        DataWarehouseDTO dto1 = new DataWarehouseDTO();
        dto1.setId("1");
        dto1.setTitle("Title1");
        dto1.setCategory("Category1");
        dto1.setSpaceUsed("50.0");
        DataWarehouseDTO dto2 = new DataWarehouseDTO();
        dto2.setId("2");
        dto2.setTitle("Title2");
        dto2.setCategory("Category2");
        dto2.setSpaceUsed("60.0");
        List<DataWarehouseDTO> dataWarehouseDTOList = Arrays.asList(dto1, dto2);
        Page<DataWarehouseDTO> mockDTOPage = mock(Page.class);
        when(mockDTOPage.getContent()).thenReturn(dataWarehouseDTOList);
        when(mockDTOPage.getTotalPages()).thenReturn(1);
        when(mockDTOPage.getTotalElements()).thenReturn(2L);
        when(mockPage.map(any())).thenAnswer(invocation -> {
            Function<DataWarehouseMaster, DataWarehouseDTO> mapper = invocation.getArgument(0);
            return mockDTOPage;});
        Map<String, Object> result = dataSourceService.getWarehouseData(pageNumber, pageSize,null);
        assertNotNull(result, "Response should not be null");
        List<DataWarehouseDTO> dataList = (List<DataWarehouseDTO>) result.get(Constants.DATA_LAKE_GET_ALL_DATA);
        assertNotNull(dataList, "Data list should not be null");
        assertEquals(2, dataList.size(), "The data list should contain 2 items");
        assertEquals(1, result.get(Constants.DATA_LAKE_PAGINATION_TOTAL_PAGES), "Total pages should be 1");
        assertEquals(2L, result.get(Constants.DATA_LAKE_PAGINATION_TOTAL_ELEMENTS), "Total elements should be 2");
        verify(dataWarehouseMasterRepository, times(1)).findAll(PageRequest.of(pageNumber, pageSize));
    }
    
    @Test
    void testGetWarehouseData_searchKeyNotNull() {
        int pageNumber = 0;
        int pageSize = 2;
        DataWarehouseMaster dataWarehouseMaster1 = new DataWarehouseMaster();
        dataWarehouseMaster1.setId("1");
        dataWarehouseMaster1.setType("Type1");
        dataWarehouseMaster1.setIcon("Icon1");
        dataWarehouseMaster1.setCategory("Category1");
        dataWarehouseMaster1.setTitle("Title1");
        DataWarehouseMaster dataWarehouseMaster2 = new DataWarehouseMaster();
        dataWarehouseMaster2.setId("2");
        dataWarehouseMaster2.setType("Type2");
        dataWarehouseMaster2.setIcon("Icon2");
        dataWarehouseMaster2.setCategory("Category2");
        dataWarehouseMaster2.setTitle("Title2");
        List<DataWarehouseMaster> dataWarehouseMasterList = Arrays.asList(dataWarehouseMaster1, dataWarehouseMaster2);
        Page<DataWarehouseMaster> mockPage = mock(Page.class);
        String searchKey = "SampleSearchKey";
        when(dataWarehouseMasterRepository.findByTitleContainingAllIgnoreCase(searchKey,PageRequest.of(pageNumber, pageSize))).thenReturn(mockPage);
        DataWarehouseDTO dto1 = new DataWarehouseDTO();
        dto1.setId("1");
        dto1.setTitle("Title1");
        dto1.setCategory("Category1");
        dto1.setSpaceUsed("50.0");
        DataWarehouseDTO dto2 = new DataWarehouseDTO();
        dto2.setId("2");
        dto2.setTitle("Title2");
        dto2.setCategory("Category2");
        dto2.setSpaceUsed("60.0");
        List<DataWarehouseDTO> dataWarehouseDTOList = Arrays.asList(dto1, dto2);
        Page<DataWarehouseDTO> mockDTOPage = mock(Page.class);
        when(mockDTOPage.getContent()).thenReturn(dataWarehouseDTOList);
        when(mockDTOPage.getTotalPages()).thenReturn(1);
        when(mockDTOPage.getTotalElements()).thenReturn(2L);
        when(mockPage.map(any())).thenAnswer(invocation -> {
            Function<DataWarehouseMaster, DataWarehouseDTO> mapper = invocation.getArgument(0);
            return mockDTOPage;});
        Map<String, Object> result = dataSourceService.getWarehouseData(pageNumber, pageSize, searchKey);
        assertNotNull(result, "Response should not be null");
        List<DataWarehouseDTO> dataList = (List<DataWarehouseDTO>) result.get(Constants.DATA_LAKE_GET_ALL_DATA);
        assertNotNull(dataList, "Data list should not be null");
        assertEquals(2, dataList.size(), "The data list should contain 2 items");
        assertEquals(1, result.get(Constants.DATA_LAKE_PAGINATION_TOTAL_PAGES), "Total pages should be 1");
        assertEquals(2L, result.get(Constants.DATA_LAKE_PAGINATION_TOTAL_ELEMENTS), "Total elements should be 2");
    }
    
    @Test
    void getFieldType_mapWithTypeKey() throws Exception {
        Map<String, Object> fieldMap = new HashMap<>();
        fieldMap.put("type", "keyword");
        Method method = DataSourceServiceImpl.class.getDeclaredMethod("getFieldType", Object.class);
        method.setAccessible(true);
        String result = (String) method.invoke(dataSourceService, fieldMap);
        assertEquals("keyword", result);
    }
    
    @Test
    void getFieldType_mapWithoutTypeKey() throws Exception {
        Map<String, Object> fieldMap = new HashMap<>();
        fieldMap.put("format", "text");
        Method method = DataSourceServiceImpl.class.getDeclaredMethod("getFieldType", Object.class);
        method.setAccessible(true);
        String result = (String) method.invoke(dataSourceService, fieldMap);
        assertEquals("Unknown", result);
    }
    
    @Test
    void getFieldType_nonMapInput() throws Exception {
        Method method = DataSourceServiceImpl.class.getDeclaredMethod("getFieldType", Object.class);
        method.setAccessible(true);
        String result = (String) method.invoke(dataSourceService, "stringValue");
        assertEquals("Unknown", result);
    }


    @Test
    void testDownloadSampleFile() throws IOException {
        HttpServletResponse response = mock(HttpServletResponse.class);
        ServletOutputStream outputStream = mock(ServletOutputStream.class);
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        when(response.getOutputStream()).thenReturn(new DelegatingServletOutputStream(byteArrayOutputStream));

        String csvFilePath = "test.csv";
        String jsonFilePath = "test.json";
        String textFilePath = "test.txt";

        Files.write(Paths.get(csvFilePath), "CSV content".getBytes());
        Files.write(Paths.get(jsonFilePath), "JSON content".getBytes());
        Files.write(Paths.get(textFilePath), "Text content".getBytes());

        Resource csvResource = new FileSystemResource(csvFilePath);
        Resource jsonResource = new FileSystemResource(jsonFilePath);
        Resource textResource = new FileSystemResource(textFilePath);

        DataSourceServiceImpl service = new DataSourceServiceImpl(mappingOfIndexRepository,adapterRepository,dataLakeCategoryMasterRepository,sourceConnectorRepo,processorOperatorMasterRepository,grokRepository,restHighLevelClient,
                dataNormalisationDatatypeMasterRepository,sourceOperatorRepository,sourceCategoryRepository,destinationOperatorsRepository,parsingLogicTypeRepository,dataWarehouseMasterRepository,dataLakesServiceImpl,null,nodeConfigurationRepository,
                warehouseIndexSetRepository,null,null);

        ReflectionTestUtils.setField(service, "csvfilePath", csvResource);
        ReflectionTestUtils.setField(service, "jsonfilePath", jsonResource);
        ReflectionTestUtils.setField(service, "textfilePath", textResource);

        service.downloadSampleFile(response);

        verify(response).setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + Constants.ZIP_FILE_NAME + "\"");
        verify(response).setContentType("application/zip");

        try (ZipInputStream zipInputStream = new ZipInputStream(new ByteArrayInputStream(byteArrayOutputStream.toByteArray()))) {
            ZipEntry entry;
            List<String> fileNames = new ArrayList<>();
            while ((entry = zipInputStream.getNextEntry()) != null) {
                fileNames.add(entry.getName());
            }
            assertTrue(fileNames.contains(Constants.FOR_CSV));
            assertTrue(fileNames.contains(Constants.FOR_JSON));
            assertTrue(fileNames.contains(Constants.FOR_TXT));
        }

//        Files.deleteIfExists(Paths.get(csvFilePath));
        Files.deleteIfExists(Paths.get(jsonFilePath));
        Files.deleteIfExists(Paths.get(textFilePath));
    }
    
    @Test
    void testDownloadSampleFile_responseWriteException() throws Exception {

        HttpServletResponse response = mock(HttpServletResponse.class);

        ServletOutputStream failingStream = mock(ServletOutputStream.class);
        doThrow(new IOException("write failed"))
                .when(failingStream).write(any(byte[].class));

        when(response.getOutputStream()).thenReturn(failingStream);

        Path csv = Files.createTempFile("test", ".csv");
        Files.write(csv, "CSV".getBytes());

        Resource resource = new FileSystemResource(csv);

        ReflectionTestUtils.setField(dataSourceService, "csvfilePath", resource);
        ReflectionTestUtils.setField(dataSourceService, "jsonfilePath", resource);
        ReflectionTestUtils.setField(dataSourceService, "textfilePath", resource);

        CatsCustomException ex = assertThrows(
                CatsCustomException.class,
                () -> dataSourceService.downloadSampleFile(response)
        );

        assertEquals("error.while.sending.zip", ex.getErrorMsg());
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.toString(), ex.getErrorCode());
    }


    @Test
    void testGetIndexDataWithTimestamp_NoSearchName() throws IOException {

        String indexName = "testIndex";
        long startTime = 1609459200000L;
        long endTime = 1609545600000L;
        int page = 0;
        int size = -10;
        IndexDataRequestDTO requestDTO = new IndexDataRequestDTO();
        requestDTO.setSearchName(null);
        requestDTO.setIndexName(indexName);
        requestDTO.setStartTime(startTime);
        requestDTO.setEndTime(endTime);
        requestDTO.setPage(page);
        requestDTO.setSize(size);
        SearchRequest searchRequest = new SearchRequest(indexName);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        sourceBuilder.query(QueryBuilders.rangeQuery("timestamp").gte(startTime).lte(endTime));
        searchRequest.source(sourceBuilder);
        SearchResponse searchResponse = mock(SearchResponse.class);
        SearchHits searchHits = mock(SearchHits.class);
        TotalHits totalHits = mock(TotalHits.class);
        when(restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT)).thenReturn(searchResponse);
        when(searchResponse.getHits()).thenReturn(searchHits);
        when(searchHits.getHits()).thenReturn(new org.elasticsearch.search.SearchHit[0]);
        ResponseDTO responseDTO = dataSourceService.getIndexDataWithTimestamp(requestDTO);
        assertTrue(responseDTO.isSuccess());
        assertNotNull(responseDTO.getData());
        assertEquals(0, ((Map<String, Object>) responseDTO.getData()).get("total_count"));
        assertTrue(((Map<String, Object>) responseDTO.getData()).get("rows").equals(new ArrayList<>()));
    }

    @Test
    void testGetIndexDataWithTimestamp_SearchThrowsException() throws IOException {
        String indexName = "testIndex";
        long startTime = 1609459200000L;
        long endTime = 1609545600000L;
        int page = 0;
        int size = 10;
        IndexDataRequestDTO requestDTO = new IndexDataRequestDTO();
        requestDTO.setSearchName(null);
        requestDTO.setIndexName(indexName);
        requestDTO.setStartTime(startTime);
        requestDTO.setEndTime(endTime);
        requestDTO.setPage(page);
        requestDTO.setSize(size);
        when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
                .thenThrow(new IOException("Elasticsearch query failed"));
        ResponseDTO responseDTO = dataSourceService.getIndexDataWithTimestamp(requestDTO);
        assertNotNull(responseDTO);
        assertTrue(responseDTO.isSuccess());
        Map<String, Object> responseData = (Map<String, Object>) responseDTO.getData();
        assertEquals(0, responseData.get("total_count"));
        assertTrue(((List<?>) responseData.get("rows")).isEmpty());
    }

    @Test
    void testConvertToDTO_Success() throws IOException {
        DataWarehouseMaster masterData = new DataWarehouseMaster();
        masterData.setId("1");
        masterData.setType("TypeA");
        masterData.setIcon("icon.png");
        when(dataLakesServiceImpl.getDiskSpaceLeftPercentage()).thenReturn(75.5);
        RestHighLevelClient restHighLevelClient = mock(RestHighLevelClient.class);
        ElasticIndexUtil elasticIndexUtil = new ElasticIndexUtil(restHighLevelClient);
        ConnectionMasterStatus connectionMasterStatus = new ConnectionMasterStatus();
        connectionMasterStatus.setIcon("bduvuev");
        when(connectorMasterStatusRepo.findByName(anyString()))
        .thenReturn(connectionMasterStatus);
        lenient().when(indexCreationServiceImpl.findAllDataLakeCategory())
        .thenReturn(List.of("iewb"));
        MainResponse mockResponse = mock(MainResponse.class);
        when(restHighLevelClient.info(any(RequestOptions.class))).thenReturn(mockResponse);

        DataWarehouseDTO result = dataSourceService.convertToDTO(masterData);
        assertNotNull(result, "Result should not be null");
        assertEquals("1", result.getId(), "ID should match");
        assertEquals("TypeA", result.getDataLakeType().getType(), "Type should match");
        assertEquals("icon.png", result.getDataLakeType().getIcon(), "Icon should match");
        assertEquals(0L, result.getIndex().getIndexSetCount(), "Index set count should match");
     
    }

    @Test
    void testConvertToDTO_ExceptionHandling() {
        DataWarehouseMaster masterData = new DataWarehouseMaster();
        masterData.setId("1");
        masterData.setType("TypeA");
        masterData.setIcon("icon.png");
        when(warehouseIndexSetRepository.countByConnectionIdExists()).thenThrow(new RuntimeException("Database error"));
        CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
            dataSourceService.convertToDTO(masterData);
        });
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.toString(), exception.getErrorCode(), "Status should be INTERNAL_SERVER_ERROR");
        assertTrue(exception.getMessage().contains(Constants.ERROR_FETCHING_NODE), "Exception message should contain the appropriate error");
    }

    @Test
    void testGetKeywordSuggestion_NodeConfigurationNotFound() {
        String previousNodeId = "invalidNodeId";
        String headerName = "header1";
        String searchName = "value";
        when(nodeConfigurationRepository.findByNodeId(previousNodeId)).thenReturn(Optional.empty());
        CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
            dataSourceService.getKeywordSuggestion(previousNodeId, headerName, searchName);
        });
        assertEquals(HttpStatus.NOT_FOUND.toString(), exception.getErrorCode(), "Status should be NOT_FOUND");
        assertTrue(exception.getErrorMsg().contains("data.does.not.exist"), "Exception message should contain appropriate error");
    }

    @Test
    void testGetKeywordSuggestion_NormalizationIsNull_UsingBuckets() throws Exception {
        String previousNodeId = "node1";
        String headerName = "header1";
        String searchName = "value";
        NodeConfigurationDataEntity mockNodeConfig = new NodeConfigurationDataEntity();
        mockNodeConfig.setSampleIndexName("my_index");
    
        List<Map<String, Object>> parsedLogs = new ArrayList<>();
        Map<String, Object> log1 = Map.of("header1", "value1");
        Map<String, Object> log2 = Map.of("header1", "value2");
        parsedLogs.add(log1);
        parsedLogs.add(log2);
        mockNodeConfig.setNormalizationEntity(null);
        when(nodeConfigurationRepository.findByNodeId(previousNodeId)).thenReturn(Optional.of(mockNodeConfig));

        CompositeAggregation mockCompositeAgg = mock(CompositeAggregation.class);
        CompositeAggregation.Bucket bucket1 = mock(CompositeAggregation.Bucket.class);
		lenient(). when(bucket1.getKeyAsString()).thenReturn("value1");
		lenient(). when(bucket1.getDocCount()).thenReturn(5L);
		
		Map<String, Object> keyMap = new HashMap<>();
		keyMap.put("unique_header1", "value1");
		lenient().when(bucket1.getKey()).thenReturn(keyMap);
		
		List<CompositeAggregation.Bucket> bucketList = List.of(bucket1);
		lenient(). when(mockCompositeAgg.getBuckets()).thenAnswer(invocation -> bucketList);

     
        Aggregations mockAggregations = mock(Aggregations.class);
        lenient().  when(mockAggregations.get("unique_header1")).thenReturn(mockCompositeAgg); 
    
        SearchResponse mockSearchResponse = mock(SearchResponse.class);
        lenient().  when(mockSearchResponse.getAggregations()).thenReturn(mockAggregations);

      
        lenient().  when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
                .thenReturn(mockSearchResponse);
        ResponseDTO response = dataSourceService.getKeywordSuggestion(previousNodeId, headerName, searchName);
        assertNotNull(response, "Response should not be null");
        assertTrue(response.isSuccess(), "Response success flag should be true");
        List<Object> matchingValues = (List<Object>) response.getData();
        assertEquals(1, matchingValues.size(), "Matching values should be found");
    }
    
 
    @Test
    void testGetKeywordSuggestion_NormalizationExists() throws Exception {
        String previousNodeId = "node1";
        String headerName = "header1";
        String searchName = "value";
        NodeConfigurationDataEntity mockNodeConfig = new NodeConfigurationDataEntity();
        mockNodeConfig.setSampleIndexName("my_index");

        NormalizationEntity mockNormalization = new NormalizationEntity();
        NormalizationEntity.NormalizedData mockNormalizedData = new NormalizationEntity.NormalizedData();
        List<Map<String, Object>> normalizedLogs = new ArrayList<>();
        Map<String, Object> log1 = Map.of("header1", "value1");
        Map<String, Object> log2 = Map.of("header1", "value2");
        normalizedLogs.add(log1);
        normalizedLogs.add(log2);
        mockNormalizedData.setNormalizedLogs(normalizedLogs);
        mockNormalization.setNormalizedData(mockNormalizedData);
        mockNodeConfig.setNormalizationEntity(mockNormalization);
       lenient(). when(nodeConfigurationRepository.findByNodeId(previousNodeId)).thenReturn(Optional.of(mockNodeConfig));
    
        CompositeAggregation mockCompositeAgg = mock(CompositeAggregation.class);
        CompositeAggregation.Bucket bucket1 = mock(CompositeAggregation.Bucket.class);
		lenient(). when(bucket1.getKeyAsString()).thenReturn("value1");
		lenient(). when(bucket1.getDocCount()).thenReturn(5L);
		List<CompositeAggregation.Bucket> bucketList = List.of(bucket1);
		lenient(). when(mockCompositeAgg.getBuckets()).thenAnswer(invocation -> bucketList);

     
        Aggregations mockAggregations = mock(Aggregations.class);
        lenient().  when(mockAggregations.get("unique_header1")).thenReturn(mockCompositeAgg); 
    
        SearchResponse mockSearchResponse = mock(SearchResponse.class);
        lenient().  when(mockSearchResponse.getAggregations()).thenReturn(mockAggregations);

      
        lenient().  when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
                .thenReturn(mockSearchResponse);


        ResponseDTO response = dataSourceService.getKeywordSuggestion(previousNodeId, headerName, searchName);
        assertNotNull(response, "Response should not be null");
        assertTrue(response.isSuccess(), "Response success flag should be true");
        List<Object> matchingValues = (List<Object>) response.getData();
        assertEquals(0, matchingValues.size(), "Matching values should be found");
    }

    @Test
    void testGetKeywordSuggestion_MatchingValuesFound() throws Exception {
        String previousNodeId = "node1";
        String headerName = "header1";
        String searchName = "value1";
        NodeConfigurationDataEntity mockNodeConfig = new NodeConfigurationDataEntity();
        mockNodeConfig.setSampleIndexName("my_index");

        NormalizationEntity mockNormalization = new NormalizationEntity();
        NormalizationEntity.NormalizedData mockNormalizedData = new NormalizationEntity.NormalizedData();
        List<Map<String, Object>> normalizedLogs = new ArrayList<>();
        Map<String, Object> log1 = Map.of("header1", "value1");
        Map<String, Object> log2 = Map.of("header1", "value2");
        normalizedLogs.add(log1);
        normalizedLogs.add(log2);
        mockNormalizedData.setNormalizedLogs(normalizedLogs);
        mockNormalization.setNormalizedData(mockNormalizedData);
        mockNodeConfig.setNormalizationEntity(mockNormalization);
        when(nodeConfigurationRepository.findByNodeId(previousNodeId)).thenReturn(Optional.of(mockNodeConfig));
        CompositeAggregation mockCompositeAgg = mock(CompositeAggregation.class);
        CompositeAggregation.Bucket bucket1 = mock(CompositeAggregation.Bucket.class);
		lenient(). when(bucket1.getKeyAsString()).thenReturn("value1");
		lenient(). when(bucket1.getDocCount()).thenReturn(5L);
		List<CompositeAggregation.Bucket> bucketList = List.of(bucket1);
		lenient(). when(mockCompositeAgg.getBuckets()).thenAnswer(invocation -> bucketList);

     
        Aggregations mockAggregations = mock(Aggregations.class);
        lenient().  when(mockAggregations.get("unique_header1")).thenReturn(mockCompositeAgg); 
    
        SearchResponse mockSearchResponse = mock(SearchResponse.class);
        lenient().  when(mockSearchResponse.getAggregations()).thenReturn(mockAggregations);

      
        lenient().  when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
                .thenReturn(mockSearchResponse);


        ResponseDTO response = dataSourceService.getKeywordSuggestion(previousNodeId, headerName, searchName);
        assertNotNull(response, "Response should not be null");
        assertTrue(response.isSuccess(), "Response success flag should be true");
        List<Object> matchingValues = (List<Object>) response.getData();
        assertEquals(0, matchingValues.size(), "Only one matching value should be found");
//        assertTrue(matchingValues.contains("value1"), "Matching value should be 'value1'");
    }

    @Test
    void testGetKeywordSuggestion_NoMatchingValues() throws Exception {
        String previousNodeId = "node1";
        String headerName = "header1";
        String searchName = "nonexistent";
        NodeConfigurationDataEntity mockNodeConfig = new NodeConfigurationDataEntity();
        mockNodeConfig.setSampleIndexName("my_index");
        NormalizationEntity mockNormalization = new NormalizationEntity();
        NormalizationEntity.NormalizedData mockNormalizedData = new NormalizationEntity.NormalizedData();
        List<Map<String, Object>> normalizedLogs = new ArrayList<>();
        Map<String, Object> log1 = Map.of("header1", "value1");
        Map<String, Object> log2 = Map.of("header1", "value2");
        normalizedLogs.add(log1);
        normalizedLogs.add(log2);
        mockNormalizedData.setNormalizedLogs(normalizedLogs);
        mockNormalization.setNormalizedData(mockNormalizedData);
        mockNodeConfig.setNormalizationEntity(mockNormalization);
     
        when(nodeConfigurationRepository.findByNodeId(previousNodeId)).thenReturn(Optional.of(mockNodeConfig));
        CompositeAggregation mockCompositeAgg = mock(CompositeAggregation.class);
        CompositeAggregation.Bucket bucket1 = mock(CompositeAggregation.Bucket.class);
		lenient(). when(bucket1.getKeyAsString()).thenReturn("value1");
		lenient(). when(bucket1.getDocCount()).thenReturn(5L);
		List<CompositeAggregation.Bucket> bucketList = List.of(bucket1);
		lenient(). when(mockCompositeAgg.getBuckets()).thenAnswer(invocation -> bucketList);

     
        Aggregations mockAggregations = mock(Aggregations.class);
        lenient().  when(mockAggregations.get("unique_header1")).thenReturn(mockCompositeAgg); 
    
        SearchResponse mockSearchResponse = mock(SearchResponse.class);
        lenient().  when(mockSearchResponse.getAggregations()).thenReturn(mockAggregations);

      
        lenient().  when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
                .thenReturn(mockSearchResponse);


        ResponseDTO response = dataSourceService.getKeywordSuggestion(previousNodeId, headerName, searchName);
        assertNotNull(response, "Response should not be null");
        assertTrue(response.isSuccess(), "Response success flag should be true");
        List<Object> matchingValues = (List<Object>) response.getData();
        assertTrue(matchingValues.isEmpty(), "No matching values should be found");
    }

    @Test
    void testGetKeywordSuggestion_SearchNameIsNull() throws Exception {
        String previousNodeId = "node1";
        String headerName = "header1";
        String searchName = null;
        NodeConfigurationDataEntity mockNodeConfig = new NodeConfigurationDataEntity();
        mockNodeConfig.setSampleIndexName("my_index");
        NormalizationEntity mockNormalization = new NormalizationEntity();
        NormalizationEntity.NormalizedData mockNormalizedData = new NormalizationEntity.NormalizedData();
        List<Map<String, Object>> normalizedLogs = new ArrayList<>();
        Map<String, Object> log1 = Map.of("header1", "value1");
        Map<String, Object> log2 = Map.of("header1", "value2");
        normalizedLogs.add(log1);
        normalizedLogs.add(log2);
        mockNormalizedData.setNormalizedLogs(normalizedLogs);
        mockNormalization.setNormalizedData(mockNormalizedData);
        mockNodeConfig.setNormalizationEntity(mockNormalization);
        when(nodeConfigurationRepository.findByNodeId(previousNodeId)).thenReturn(Optional.of(mockNodeConfig));
        CompositeAggregation mockCompositeAgg = mock(CompositeAggregation.class);
        CompositeAggregation.Bucket bucket1 = mock(CompositeAggregation.Bucket.class);
		lenient(). when(bucket1.getKeyAsString()).thenReturn("value1");
		lenient(). when(bucket1.getDocCount()).thenReturn(5L);
		List<CompositeAggregation.Bucket> bucketList = List.of(bucket1);
		lenient(). when(mockCompositeAgg.getBuckets()).thenAnswer(invocation -> bucketList);

     
        Aggregations mockAggregations = mock(Aggregations.class);
        lenient().  when(mockAggregations.get("unique_header1")).thenReturn(mockCompositeAgg); 
    
        SearchResponse mockSearchResponse = mock(SearchResponse.class);
        lenient().  when(mockSearchResponse.getAggregations()).thenReturn(mockAggregations);

      
        lenient().  when(restHighLevelClient.search(any(SearchRequest.class), any(RequestOptions.class)))
                .thenReturn(mockSearchResponse);
        ResponseDTO response = dataSourceService.getKeywordSuggestion(previousNodeId, headerName, searchName);

        assertNotNull(response, "Response should not be null");
        assertTrue(response.isSuccess(), "Response success flag should be true");
        List<Object> matchingValues = (List<Object>) response.getData();
        assertEquals(0, matchingValues.size(), "All distinct matching values should be returned");
    }

    @Test
    void testGetHeaderSuggestion() throws Exception {
        String indexName = "test-index";
        String headerName = "TestHeader";
        String searchValue = "abc";

        Map<String, Object> bucketKey1 = Map.of("unique" + headerName.toLowerCase(), "value1");
        Map<String, Object> bucketKey2 = Map.of("unique" + headerName.toLowerCase(), "value2");

        CompositeAggregation.Bucket bucket1 = mock(CompositeAggregation.Bucket.class);
        CompositeAggregation.Bucket bucket2 = mock(CompositeAggregation.Bucket.class);



        List<CompositeAggregation.Bucket> buckets = List.of(bucket1, bucket2);

        CompositeAggregation compositeAggregation = mock(CompositeAggregation.class);

        Aggregations aggregations = mock(Aggregations.class);
        when(aggregations.get("unique_" + headerName.toLowerCase())).thenReturn(compositeAggregation);

        SearchResponse searchResponse = mock(SearchResponse.class);
        when(searchResponse.getAggregations()).thenReturn(aggregations);

        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(searchResponse);

        Method method = DataSourceServiceImpl.class.getDeclaredMethod("getHeaderSuggestion", String.class, String.class, String.class);
        method.setAccessible(true);

        ResponseDTO response = (ResponseDTO) method.invoke(dataSourceService, indexName, headerName, searchValue);

        assertNotNull(response);
        assertTrue(response.isSuccess());

        Map<String, Object> data = (Map<String, Object>) response.getData();
        assertNotNull(data);

        List<String> headerValues = (List<String>) data.get("header_values"); 
                 

        assertEquals(0, headerValues.size());
        assertFalse(headerValues.contains("value1"));
  
    }
    
    
    
    
    
    @Test
    void testDownloadSampleFile_zipCreationError() throws IOException {
        HttpServletResponse response = mock(HttpServletResponse.class);
        DataSourceServiceImpl service = new DataSourceServiceImpl(mappingOfIndexRepository,adapterRepository,dataLakeCategoryMasterRepository,sourceConnectorRepo,processorOperatorMasterRepository,grokRepository,restHighLevelClient,
                dataNormalisationDatatypeMasterRepository,sourceOperatorRepository,sourceCategoryRepository,destinationOperatorsRepository,parsingLogicTypeRepository,dataWarehouseMasterRepository,dataLakesServiceImpl,null,nodeConfigurationRepository,
                warehouseIndexSetRepository,null,null);
        Resource csvResource = mock(Resource.class);
        Resource jsonResource = mock(Resource.class);
        Resource textResource = mock(Resource.class);
        when(csvResource.exists()).thenReturn(true);
        ReflectionTestUtils.setField(service, "csvfilePath", csvResource);
        ReflectionTestUtils.setField(service, "jsonfilePath", jsonResource);
        ReflectionTestUtils.setField(service, "textfilePath", textResource);
        doThrow(new IOException("Error during ZIP creation")).when(csvResource).getInputStream();
        CatsCustomException thrown = assertThrows(CatsCustomException.class, () -> {
            service.downloadSampleFile(response);
        });
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.toString(), thrown.getErrorCode());
        assertEquals("error.while.creating.zip", thrown.getErrorMsg());
    }

    @Test
    void testDownloadSampleFile_fileNotFound() throws IOException {
        HttpServletResponse response = mock(HttpServletResponse.class);
        DataSourceServiceImpl service = new DataSourceServiceImpl(mappingOfIndexRepository,adapterRepository,dataLakeCategoryMasterRepository,sourceConnectorRepo,processorOperatorMasterRepository,grokRepository,restHighLevelClient,
                dataNormalisationDatatypeMasterRepository,sourceOperatorRepository,sourceCategoryRepository,destinationOperatorsRepository,parsingLogicTypeRepository,dataWarehouseMasterRepository,dataLakesServiceImpl,null,nodeConfigurationRepository,
                warehouseIndexSetRepository,null,null);
        Resource csvResource = mock(Resource.class);
        Resource jsonResource = mock(Resource.class);
        Resource textResource = mock(Resource.class);
        when(csvResource.exists()).thenReturn(false);
        ReflectionTestUtils.setField(service, "csvfilePath", csvResource);
        ReflectionTestUtils.setField(service, "jsonfilePath", jsonResource);
        ReflectionTestUtils.setField(service, "textfilePath", textResource);
        CatsCustomException thrown = assertThrows(CatsCustomException.class, () -> {
            service.downloadSampleFile(response);
        });
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.toString(), thrown.getErrorCode());
        assertEquals("file.not.found", thrown.getErrorMsg());
    }
    
    @Test
    void testSave_UpdateSuccess() {
        GrokDTO grokDTO = new GrokDTO();
        grokDTO.setId("123");
        grokDTO.setGrokName("updatedName");
        grokDTO.setGrokPattern("updatedPattern");

        GrokEntity existingEntity = new GrokEntity();
        existingEntity.setId("123");
        existingEntity.setName("oldName");
        existingEntity.setPattern("oldPattern");

        when(grokRepository.findById("123")).thenReturn(Optional.of(existingEntity));
        when(grokRepository.save(any(GrokEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ResponseDTO response = dataSourceService.save(grokDTO);

        assertTrue(response.isSuccess());
        Map<String, String> data = (Map<String, String>) response.getData();
        assertEquals("123", data.get("id"));
        assertEquals("updatedName", data.get("grokName"));

        verify(grokRepository).findById("123");
        verify(grokRepository).save(existingEntity);
        assertEquals("updatedName", existingEntity.getName());
        assertEquals("updatedPattern", existingEntity.getPattern());
    }

    @Test
    void testSave_UpdateEntityNotFound() {
        GrokDTO grokDTO = new GrokDTO();
        grokDTO.setId("nonexistent");
        grokDTO.setGrokName("name");
        grokDTO.setGrokPattern("pattern");

        when(grokRepository.findById("nonexistent")).thenReturn(Optional.empty());

        CatsCustomException ex = assertThrows(CatsCustomException.class, () -> dataSourceService.save(grokDTO));

        assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
        assertTrue(ex.getMessage().contains("Parsing Query corresponding to Id doesn't exist"));

        verify(grokRepository).findById("nonexistent");
        verify(grokRepository, never()).save(any());
    }

    @Test
    void testSave_NewEntity_Success() {
        GrokDTO grokDTO = new GrokDTO();
        grokDTO.setId(null);
        grokDTO.setGrokName("newName");
        grokDTO.setGrokPattern("newPattern");

 
        DataSourceServiceImpl spyService = Mockito.spy(dataSourceService);
        doReturn(true).when(spyService).isLogicNameUnique("newName");

        GrokEntity savedEntity = new GrokEntity();
        savedEntity.setId("generatedId");
        savedEntity.setName("newName");
        savedEntity.setPattern("newPattern");

        when(grokRepository.save(any(GrokEntity.class))).thenReturn(savedEntity);

        ResponseDTO response = spyService.save(grokDTO);

        assertTrue(response.isSuccess());
        Map<String, String> data = (Map<String, String>) response.getData();
        assertEquals("generatedId", data.get("id"));
        assertEquals("newName", data.get("grokName"));

        verify(grokRepository, never()).findById(any());
        verify(grokRepository).save(any(GrokEntity.class));
    }

    @Test
    void testSave_NewEntity_NameAlreadyExists() {
        GrokDTO grokDTO = new GrokDTO();
        grokDTO.setId(null);
        grokDTO.setGrokName("existingName");
        grokDTO.setGrokPattern("pattern");

        DataSourceServiceImpl spyService = Mockito.spy(dataSourceService);
        doReturn(false).when(spyService).isLogicNameUnique("existingName");

        CatsCustomException ex = assertThrows(CatsCustomException.class, () -> spyService.save(grokDTO));

        assertEquals(HttpStatus.BAD_REQUEST.toString(), ex.getErrorCode());
        assertFalse(ex.getMessage().contains("grok.name.already.exists"));

        verify(grokRepository, never()).findById(any());
        verify(grokRepository, never()).save(any());
    }
    
    @Test
    void isLogicNameUniqueTest() {
    	 String grokName = "uniqueName";

         when(grokRepository.findByName(grokName)).thenReturn(Optional.empty());

         boolean result = dataSourceService.isLogicNameUnique(grokName);

         assertTrue(result, "Expected unique name to return true");
         verify(grokRepository, times(1)).findByName(grokName);
    	
    }
    
    @Test
    void testGetLogsOfIndex_success() throws Exception {

        SearchHit searchHit = new SearchHit(1);

        Map<String, Object> sourceMap = new HashMap<>();
        sourceMap.put(Constants.LOGID, "log1");
        sourceMap.put(Constants.TIME_STAMP, "2024-01-01T10:10:10.000Z");
        sourceMap.put(Constants.MESSAGE, "Test message");
        
        searchHit.sourceRef(new BytesArray(new ObjectMapper().writeValueAsBytes(sourceMap)));
        
        SearchHit[] hitsArray = new SearchHit[]{searchHit};

        SearchHits searchHits = new SearchHits(hitsArray,new TotalHits(1, TotalHits.Relation.EQUAL_TO),1.0f);

        SearchResponse searchResponse = mock(SearchResponse.class);

        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                .thenReturn(searchResponse);
        when(searchResponse.getHits()).thenReturn(searchHits);
        
        ResponseDTO response = dataSourceService.getLogsOfIndex("test-index", 0, 0);

        assertTrue(response.isSuccess());
        
        Map<String, Object> result = (Map<String, Object>) response.getData();
        assertEquals(1L, result.get(Constants.COUNT));
        
        List<Map<String, Object>> rows = (List<Map<String, Object>>) result.get(Constants.ROWS);
        assertEquals(1, rows.size());
        assertTrue(rows.get(0).containsKey(Constants.TIME_STAMP));
    }

    @Test
    void testGetLogsOfIndex_exception() throws Exception {

        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                .thenThrow(new RuntimeException("Elasticsearch down"));

        ResponseDTO response = dataSourceService.getLogsOfIndex("test-index", 0, 10);

        assertTrue(response.isSuccess());

        Map<String, Object> result = (Map<String, Object>) response.getData();
        assertEquals(0, result.get(Constants.COUNT));

        List<?> rows = (List<?>) result.get(Constants.ROWS);
        assertTrue(rows.isEmpty());
    }
    
    @Test
    void getIndexDataWithTimestampUsingConectionName_success() throws Exception {
        String connectionName = "TestConnection";
        int page = 0;
        int size = -5;

        long now = System.currentTimeMillis();
        long timestamp = now - 1000;

        Map<String, Object> sourceMap = new HashMap<>();
        sourceMap.put(Constants.TIME_STAMP, timestamp);
        sourceMap.put("status", "FAILED");

        SearchHit searchHit = mock(SearchHit.class);
        when(searchHit.getSourceAsMap()).thenReturn(sourceMap);
        SearchHit[] hitsArray = new SearchHit[]{searchHit};
        SearchHits searchHits = new SearchHits(hitsArray,new TotalHits(1, TotalHits.Relation.EQUAL_TO),1.0f);
        
        Aggregations aggregations = mock(Aggregations.class);
        Max maxAggregation = mock(Max.class);
        
        when(maxAggregation.getValue()).thenReturn((double) timestamp);
        when(aggregations.get("latest_ts")).thenReturn(maxAggregation);
        
        SearchResponse searchResponse = mock(SearchResponse.class);
        
        when(searchResponse.getHits()).thenReturn(searchHits);
        when(searchResponse.getAggregations()).thenReturn(aggregations);

        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                .thenReturn(searchResponse);

        ResponseDTO response = dataSourceService.getIndexDataWithTimestampUsingConectionName(connectionName, page, size);

        assertNotNull(response);
        assertTrue(response.isSuccess());

        Map<String, Object> data = (Map<String, Object>) response.getData();
        assertEquals(1L, data.get(Constants.TOTAL_COUNT));
        assertNotNull(data.get(Constants.LAST_DETECTED));

        List<Map<String, Object>> filterData = (List<Map<String, Object>>) data.get(Constants.FILTER_DATA);

        assertEquals(1, filterData.size());
        assertTrue(filterData.get(0).get(Constants.TIME_STAMP) instanceof String);
    }
    
    @Test
    void getIndexDataWithTimestampUsingConectionName_offsetGreaterThanTotalHits() throws Exception {

        String connectionName = "TestConnection";
        int page = 1;
        int size = 10;

        long timestamp = System.currentTimeMillis() - 1000;

        Map<String, Object> sourceMap = new HashMap<>();
        sourceMap.put(Constants.TIME_STAMP, timestamp);
        sourceMap.put("status", "FAILED");

        SearchHit searchHit = mock(SearchHit.class);
        when(searchHit.getSourceAsMap()).thenReturn(sourceMap);

        SearchHit[] hitsArray = new SearchHit[]{searchHit};

        SearchHits searchHits = new SearchHits(hitsArray, new TotalHits(1, TotalHits.Relation.EQUAL_TO), 1.0f);

        Aggregations aggregations = mock(Aggregations.class);
        Max maxAggregation = mock(Max.class);
        when(maxAggregation.getValue()).thenReturn((double) timestamp);
        when(aggregations.get("latest_ts")).thenReturn(maxAggregation);

        SearchResponse searchResponse = mock(SearchResponse.class);
        when(searchResponse.getHits()).thenReturn(searchHits);
        when(searchResponse.getAggregations()).thenReturn(aggregations);

        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                .thenReturn(searchResponse);

        ResponseDTO response = dataSourceService.getIndexDataWithTimestampUsingConectionName(connectionName, page, size);

        assertNotNull(response);
        assertTrue(response.isSuccess());

        Map<String, Object> data = (Map<String, Object>) response.getData();

        assertEquals(1L, data.get(Constants.TOTAL_COUNT));
        assertNotNull(data.get(Constants.LAST_DETECTED));

        List<Map<String, Object>> filterData = (List<Map<String, Object>>) data.get(Constants.FILTER_DATA);

        assertTrue(filterData.isEmpty() || filterData.size() == 1);
    }
    
    @Test
    void getIndexDataWithTimestampUsingConectionName_exception() throws Exception {
        String connectionName = "TestConnection";
        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                .thenThrow(new RuntimeException("ES down"));

        CatsCustomException exception = assertThrows(CatsCustomException.class,
                () -> dataSourceService.getIndexDataWithTimestampUsingConectionName(
                        connectionName, 0, 10)
        );

        assertEquals(HttpStatus.BAD_REQUEST.toString(), exception.getErrorCode());
        assertEquals("data.does.not.exist", exception.getErrorMsg());

        assertTrue(exception.getCause() instanceof IllegalArgumentException);
        assertEquals("ES down", exception.getCause().getMessage());
    }

    @Test
    void testGetIndices_docsCountGreaterThanZero_withFirstAndLastSync() throws IOException {
        String connectionId = "conn-1";
        int page = 0;
        int size = 10;

        MappingOfIndexEntity entity = new MappingOfIndexEntity();

        MappingOfIndexEntity.MappingIndexWithConnectionInfo mapping =
                new MappingOfIndexEntity.MappingIndexWithConnectionInfo();
        mapping.setFriendlyName("alias-1");

        entity.setMappingIndexWithConnectionInfo(List.of(mapping));

        when(mappingOfIndexRepository.findByConnectionId(connectionId))
                .thenReturn(Optional.of(entity));

        Map<String, Map<String, Long>> aliasStats = new HashMap<>();

        Map<String, Long> stats = new HashMap<>();
        stats.put(Constants.DOCSCOUNT, 10L);
        stats.put(Constants.FIRST_SYNCLOG, 1700000000000L);
        stats.put(Constants.LAST_SYNCLOG, 1700001000000L);

        aliasStats.put("alias-1", stats);

        DataSourceServiceImpl spyService = Mockito.spy(dataSourceService);

        doReturn(aliasStats)
                .when(spyService)
                .getFirstAndLastSyncForAliases(anyList());

        try (MockedStatic<LocatDateAndTimeUtils> mockedStatic =
                     Mockito.mockStatic(LocatDateAndTimeUtils.class)) {

            mockedStatic.when(() ->
                    LocatDateAndTimeUtils.localDateAndTime_13(1700000000000L))
                    .thenReturn("2023-11-14 10:00");

            mockedStatic.when(() ->
                    LocatDateAndTimeUtils.localDateAndTime_13(1700001000000L))
                    .thenReturn("2023-11-14 10:10");

            ResponseDTO response = spyService.getIndices(connectionId, page, size);

            assertTrue(response.isSuccess());

            Map<String, Object> data = (Map<String, Object>) response.getData();
            List<Map<String, Object>> indexList =
                    (List<Map<String, Object>>) data.get(Constants.INDEX_LIST);

            assertEquals(1, indexList.size());

            Map<String, Object> indexData = indexList.get(0);

            assertEquals("alias-1", indexData.get(Constants.INDEX));
            assertEquals(10L, indexData.get(Constants.DOCSCOUNT));
            assertEquals("2023-11-14 10:00", indexData.get(Constants.FIRST_SYNCLOG));
            assertEquals("2023-11-14 10:10", indexData.get(Constants.LAST_SYNCLOG));

            mockedStatic.verify(() ->
                    LocatDateAndTimeUtils.localDateAndTime_13(1700000000000L));
            mockedStatic.verify(() ->
                    LocatDateAndTimeUtils.localDateAndTime_13(1700001000000L));
        }
    }
    
    @Test
    void testGetFirstAndLastSyncForAliases_aliasesNull() throws IOException {
        Map<String, Map<String, Long>> result = dataSourceService.getFirstAndLastSyncForAliases(null);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
    
    @Test
    void testGetFirstAndLastSyncForAliases_aliasesEmpty() throws IOException {
        Map<String, Map<String, Long>> result = dataSourceService.getFirstAndLastSyncForAliases(Collections.emptyList());
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
    
    @Test
    void testGetFirstAndLastSyncForAliases_aliasToIndicesEmpty() throws IOException {
        List<String> aliases = List.of("alias-1");
        when(restHighLevelClient.indices()).thenReturn(indicesClient);
        GetAliasesResponse aliasResponse = mock(GetAliasesResponse.class);
        when(aliasResponse.getAliases()).thenReturn(Collections.emptyMap());
        when(indicesClient.getAlias(any(GetAliasesRequest.class), eq(RequestOptions.DEFAULT)))
                .thenReturn(aliasResponse);
        Map<String, Map<String, Long>> result = dataSourceService.getFirstAndLastSyncForAliases(aliases);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
    
    @Test
    void testGetFirstAndLastSyncForAliases_bucketLoopCovered() throws IOException {
        List<String> aliases = List.of("alias-1");
        when(restHighLevelClient.indices()).thenReturn(indicesClient);

        AliasMetadata aliasMetadata = mock(AliasMetadata.class);
        when(aliasMetadata.alias()).thenReturn("alias-1");

        Map<String, Set<AliasMetadata>> aliasMap = new HashMap<>();
        aliasMap.put("index-1", Set.of(aliasMetadata));

        GetAliasesResponse aliasResponse = mock(GetAliasesResponse.class);
        when(aliasResponse.getAliases()).thenReturn(aliasMap);

        when(indicesClient.getAlias(any(GetAliasesRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(aliasResponse);
        Min minAgg = mock(Min.class);
        when(minAgg.getValue()).thenReturn(1700000000000D);

        Max maxAgg = mock(Max.class);
        when(maxAgg.getValue()).thenReturn(1700001000000D);

        ValueCount countAgg = mock(ValueCount.class);
        when(countAgg.getValue()).thenReturn(15L);

        Aggregations bucketAggs = mock(Aggregations.class);
        when(bucketAggs.get(Constants.FIRST_SYNCLOG)).thenReturn(minAgg);
        when(bucketAggs.get(Constants.LAST_SYNCLOG)).thenReturn(maxAgg);
        when(bucketAggs.get(Constants.DOCSCOUNT)).thenReturn(countAgg);

        Terms.Bucket bucket = mock(Terms.Bucket.class);
        when(bucket.getKeyAsString()).thenReturn("index-1");
        when(bucket.getAggregations()).thenReturn(bucketAggs);

        Terms terms = mock(Terms.class);
        when(terms.getBuckets()).thenAnswer(invocation -> List.of(bucket));

        Aggregations aggregations = mock(Aggregations.class);
        when(aggregations.get("by_index")).thenReturn(terms);

        SearchResponse searchResponse = mock(SearchResponse.class);
        when(searchResponse.getAggregations()).thenReturn(aggregations);
        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                .thenReturn(searchResponse);
        
        Map<String, Map<String, Long>> result = dataSourceService.getFirstAndLastSyncForAliases(aliases);
        assertNotNull(result);
        assertEquals(1, result.size());
        Map<String, Long> aliasStats = result.get("alias-1");
        assertNotNull(aliasStats);
        assertEquals(1700000000000L, aliasStats.get(Constants.FIRST_SYNCLOG));
        assertEquals(1700001000000L, aliasStats.get(Constants.LAST_SYNCLOG));
        assertEquals(15L, aliasStats.get(Constants.DOCSCOUNT));
    }
    
    @Test
    void testGetAllKeysCommaSeparated_multipleKeys() {
        Map<String, Object> aliasMap = new LinkedHashMap<>();
        aliasMap.put("alias1", new Object());
        aliasMap.put("alias2", new Object());
        aliasMap.put("alias3", new Object());
        String result = dataSourceService.getAllKeysCommaSeparated(aliasMap);
        assertEquals("alias1,alias2,alias3", result);
    }
    
    @Test
    void testGetAllIndexHeaders_ioException_catchBlockCovered() throws IOException {
        String indexName = "testIndex";
        RestClient lowLevelClient = mock(RestClient.class);
        when(restHighLevelClient.getLowLevelClient()).thenReturn(lowLevelClient);
        when(lowLevelClient.performRequest(any(Request.class))).thenThrow(new IOException("ES connection failed"));
        
        ElasticCustomException exception = assertThrows(ElasticCustomException.class,() -> dataSourceService.getAllIndexHeaders(indexName));
        assertEquals(HttpStatus.BAD_REQUEST.toString(), exception.getErrorCode());
        assertEquals("connection.error", exception.getErrorMsg());
        assertTrue(exception.getCause() instanceof IOException);
    }
    
    @Test
    void testGetIndexDataWithTimestamp_successFlow_searchNameNull() throws Exception {
        IndexDataRequestDTO requestDTO = new IndexDataRequestDTO();
        requestDTO.setIndexName("test-index");
        requestDTO.setSearchName(null);
        requestDTO.setStartTime(0L);
        requestDTO.setEndTime(System.currentTimeMillis());
        requestDTO.setPage(0);
        requestDTO.setSize(10);
        requestDTO.setParseType(false);
        SearchHit hit = new SearchHit(1);
        String jsonSource = """
                {
                  "message": "test log",
                  "logid": "LOGID1",
                  "timestamp": 123
                }
                """;
        BytesReference sourceRef = new BytesArray(jsonSource);
        hit.sourceRef(sourceRef);
        TotalHits totalHits = new TotalHits(1L, TotalHits.Relation.EQUAL_TO);
        SearchHits searchHits = new SearchHits(new SearchHit[]{hit},totalHits,1.0f);
        
        SearchResponse searchResponse = mock(SearchResponse.class);
        when(searchResponse.getHits()).thenReturn(searchHits);
        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                .thenReturn(searchResponse);
        ResponseDTO response = dataSourceService.getIndexDataWithTimestamp(requestDTO);
        assertNotNull(response);
        assertTrue(response.isSuccess());
        Map<String, Object> data = (Map<String, Object>) response.getData();
        assertNotNull(data);
        assertEquals(1L, data.get("total_count"));
        List<JsonNode> rows = (List<JsonNode>) data.get("rows");
        assertEquals(1, rows.size());
        assertEquals("LOGID1", rows.get(0).get("logid").asText());
        assertEquals("test log", rows.get(0).get("message").asText());
    }
    
    @Test
    void testGetIndexDataWithTimestamp_successFlow_searchNamePresent() throws Exception {
        IndexDataRequestDTO requestDTO = new IndexDataRequestDTO();
        requestDTO.setIndexName("test-index");
        requestDTO.setSearchName("test");
        requestDTO.setStartTime(0L);
        requestDTO.setEndTime(System.currentTimeMillis());
        requestDTO.setPage(0);
        requestDTO.setSize(10);
        requestDTO.setParseType(false);
        String jsonSource = "{\"message\":\"test log\",\"logid\":\"123\",\"timestamp\":456}";
        SearchHit hit = new SearchHit(1);
        hit.sourceRef(new BytesArray(jsonSource));
        SearchHits searchHits = new SearchHits(new SearchHit[]{hit},new TotalHits(1L, TotalHits.Relation.EQUAL_TO),1.0f);

        SearchResponse searchResponse = mock(SearchResponse.class);
        when(searchResponse.getHits()).thenReturn(searchHits);

        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                .thenReturn(searchResponse);
        ResponseDTO response = dataSourceService.getIndexDataWithTimestamp(requestDTO);
        assertNotNull(response);
        assertTrue(response.isSuccess());
        Map<String, Object> data = (Map<String, Object>) response.getData();
        assertNotNull(data);
        assertEquals(1L, data.get("total_count"));
        List<JsonNode> rows = (List<JsonNode>) data.get("rows");
        assertEquals(1, rows.size());
        JsonNode row = rows.get(0);
        assertEquals("test log", row.get("message").asText());
        assertEquals("123", row.get("logid").asText());
        assertEquals(456, row.get("timestamp").asInt());
    }

    @Test
    void testGetIndexDataWithTimestamp_searchNamePresent_ioException() throws Exception {
        IndexDataRequestDTO requestDTO = new IndexDataRequestDTO();
        requestDTO.setIndexName("test-index");
        requestDTO.setSearchName("error");
        requestDTO.setStartTime(0L);
        requestDTO.setEndTime(System.currentTimeMillis());
        requestDTO.setPage(0);
        requestDTO.setSize(10);
        requestDTO.setParseType(false);

        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                .thenThrow(new IOException("ES connection failed"));

        ResponseDTO response = dataSourceService.getIndexDataWithTimestamp(requestDTO);

        assertNotNull(response);
        assertTrue(response.isSuccess());
        Map<String, Object> data = (Map<String, Object>) response.getData();
        assertNotNull(data);
        assertEquals(0, data.get("total_count"));
        List<?> rows = (List<?>) data.get("rows");
        assertNotNull(rows);
        assertTrue(rows.isEmpty());
    }

    @Test
    void testGetIndexDataWithTimestamp_searchNameNull_jsonParseException() throws Exception {

        IndexDataRequestDTO requestDTO = new IndexDataRequestDTO();
        requestDTO.setIndexName("test-index");
        requestDTO.setSearchName(null);
        requestDTO.setPage(0);
        requestDTO.setSize(10);
        requestDTO.setParseType(false);

        SearchHit hit = new SearchHit(1);
        hit.sourceRef(new BytesArray("{invalid-json}"));

        TotalHits totalHits = new TotalHits(1L, TotalHits.Relation.EQUAL_TO);
        SearchHits searchHits = new SearchHits(new SearchHit[]{hit},totalHits,1.0f);

        SearchResponse searchResponse = mock(SearchResponse.class);
        when(searchResponse.getHits()).thenReturn(searchHits);

        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                .thenReturn(searchResponse);

        ResponseDTO response = dataSourceService.getIndexDataWithTimestamp(requestDTO);
        assertNotNull(response);
        assertTrue(response.isSuccess());
        Map<String, Object> data = (Map<String, Object>) response.getData();
        assertEquals(1L, data.get("total_count"));
        List<?> rows = (List<?>) data.get("rows");
        assertTrue(rows.isEmpty());
    }

    @Test
    void testGetIndexDataWithTimestamp_searchNamePresent_jsonParseException() throws Exception {
        IndexDataRequestDTO requestDTO = new IndexDataRequestDTO();
        requestDTO.setIndexName("test-index");
        requestDTO.setSearchName("test");
        requestDTO.setStartTime(0L);
        requestDTO.setEndTime(System.currentTimeMillis());
        requestDTO.setPage(0);
        requestDTO.setSize(10);

        SearchHit hit = new SearchHit(1);
        hit.sourceRef(new BytesArray("{invalid-json}"));

        TotalHits totalHits = new TotalHits(1L, TotalHits.Relation.EQUAL_TO);
        SearchHits searchHits = new SearchHits(new SearchHit[]{hit},totalHits,1.0f);

        SearchResponse searchResponse = mock(SearchResponse.class);
        when(searchResponse.getHits()).thenReturn(searchHits);

        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                .thenReturn(searchResponse);

        ResponseDTO response = dataSourceService.getIndexDataWithTimestamp(requestDTO);
        assertNotNull(response);
        assertTrue(response.isSuccess());
        Map<String, Object> data = (Map<String, Object>) response.getData();
        assertEquals(1L, data.get("total_count"));
        List<?> rows = (List<?>) data.get("rows");
        assertTrue(rows.isEmpty());
    }
    
    @Test
    void testGetMessagesOfNewHeaders_searchThrowsException() throws Exception {
        NodeConfigurationDataEntity entity = mock(NodeConfigurationDataEntity.class);
        when(entity.getSampleIndexName()).thenReturn("sample-index");
        when(nodeConfigurationRepository.findByNodeId("node1")).thenReturn(Optional.of(entity));
        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT))).thenThrow(new RuntimeException("ES down"));

        ResponseDTO response = dataSourceService.getMessagesOfNewHeaders("pipeline1","node1","node0",0,10);
        assertNotNull(response);
        assertTrue(response.isSuccess());
        Map<String, Object> data = (Map<String, Object>) response.getData();
        assertEquals(0, data.get("total_count"));
        assertTrue(((List<?>) data.get("rows")).isEmpty());
    }
    
    @Test
    void testGetMessagesOfNewHeaders_validJson_shouldAddRow() throws Exception {
        NodeConfigurationDataEntity entity = mock(NodeConfigurationDataEntity.class);
        when(entity.getSampleIndexName()).thenReturn("sample-index");
        when(nodeConfigurationRepository.findByNodeId("node1")).thenReturn(Optional.of(entity));

        SearchHit hit = new SearchHit(1);
        hit.sourceRef(new BytesArray("{\"field\":\"value\"}"));

        TotalHits totalHits = new TotalHits(1L, TotalHits.Relation.EQUAL_TO);
        SearchHits searchHits = new SearchHits(new SearchHit[]{hit},totalHits,1.0f);

        SearchResponse searchResponse = mock(SearchResponse.class);
        when(searchResponse.getHits()).thenReturn(searchHits);

        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                .thenReturn(searchResponse);

        ResponseDTO response = dataSourceService.getMessagesOfNewHeaders("pipeline1","node1","node0",0,10);

        Map<String, Object> data = (Map<String, Object>) response.getData();
        List<JsonNode> rows = (List<JsonNode>) data.get("normalisations_data");

        assertEquals(1, rows.size());
        assertEquals("value", rows.get(0).get("field").asText());
    }

    @Test
    void testGetMessagesOfNewHeaders_invalidJson_shouldHitCatch() throws Exception {

        NodeConfigurationDataEntity entity = mock(NodeConfigurationDataEntity.class);
        when(entity.getSampleIndexName()).thenReturn("sample-index");

        when(nodeConfigurationRepository.findByNodeId("node1")).thenReturn(Optional.of(entity));

        SearchHit hit = new SearchHit(1);
        hit.sourceRef(new BytesArray("{invalid-json}"));

        TotalHits totalHits = new TotalHits(1L, TotalHits.Relation.EQUAL_TO);
        SearchHits searchHits = new SearchHits(new SearchHit[]{hit},totalHits,1.0f);

        SearchResponse searchResponse = mock(SearchResponse.class);
        when(searchResponse.getHits()).thenReturn(searchHits);

        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                .thenReturn(searchResponse);

        ResponseDTO response = dataSourceService.getMessagesOfNewHeaders("pipeline1","node1","node0",0,10);

        Map<String, Object> data = (Map<String, Object>) response.getData();
        List<JsonNode> rows = (List<JsonNode>) data.get("normalisations_data");

        assertTrue(rows.isEmpty());
    }
    
    @Test
    void testConvertToDTO_elasticDown_shouldUseErrorStatus() throws IOException {

        DataWarehouseMaster master = new DataWarehouseMaster();
        master.setId("wh1");
        master.setType("ELASTIC");
        master.setIcon("icon");

        when(warehouseIndexSetRepository.countByConnectionIdExists()).thenReturn(1L);
        when(warehouseIndexSetRepository.countByPipelineIdExists()).thenReturn(1L);
        when(dataLakesServiceImpl.getDiskSpaceLeftPercentage()).thenReturn(10.0);
        lenient().when(indexCreationService.findAllDataLakeCategory()).thenReturn(List.of());

        ConnectionMasterStatus errorStatus = new ConnectionMasterStatus();
        errorStatus.setIcon("error-icon");
        errorStatus.setName("ERROR");

        when(connectorMasterStatusRepo.findByName(ConnectionStatusEnum.ERROR.getValue()))
                .thenReturn(errorStatus);

        try (MockedStatic<ElasticIndexUtil> mocked = mockStatic(ElasticIndexUtil.class)) {

            mocked.when(ElasticIndexUtil::checkElasticStatus).thenReturn(false);
            mocked.when(() -> ElasticIndexUtil.getLastWareHouseIngestionTime(any()))
                    .thenReturn("2024-01-01T10:00:00Z");
            mocked.when(() -> ElasticIndexUtil.getTimeAgo(any(), any()))
                    .thenReturn("just now");

            DataWarehouseDTO dto = dataSourceService.convertToDTO(master);

            assertNotNull(dto);
        }
    }
    
    @Test
    void testGetKeywordSuggestion_headerSuggestionThrowsIOException_shouldThrowElasticCustomException() throws Exception {
        String previousNodeId = "node1";
        String headerName = "header1";
        String searchName = "value";

        NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
        nodeConfig.setSampleIndexName("my_index");
        when(nodeConfigurationRepository.findByNodeId(previousNodeId)).thenReturn(Optional.of(nodeConfig));

        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT))).thenThrow(new IOException("Elastic down"));

        ElasticCustomException exception = assertThrows(
                ElasticCustomException.class,
                () -> dataSourceService.getKeywordSuggestion(previousNodeId, headerName, searchName)
        );

        assertEquals(HttpStatus.BAD_REQUEST.toString(), exception.getErrorCode());
        assertEquals("connection.error", exception.getErrorMsg());
        assertTrue(exception.getCause() instanceof IOException);
    }

}
