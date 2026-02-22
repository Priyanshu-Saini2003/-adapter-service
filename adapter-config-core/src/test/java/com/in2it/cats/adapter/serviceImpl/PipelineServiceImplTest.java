package com.in2it.cats.adapter.serviceImpl;

import static org.junit.Assert.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.in2it.cats.adapter.repo.v2.ClassificationV2Repository;
import com.in2it.cats.adapter.repo.v2.EventClassificationRepository;
import com.in2it.cats.adapter.repo.v2.IserveCiDetailsMappingRepository;
import com.in2it.cats.adapter.v2.serviceImpl.PipelineServiceImplV2;
import org.bson.Document;
import org.elasticsearch.client.RestHighLevelClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.adapter.config.SequenceGeneratorConfig;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.DataPipelineResponseDTO;
import com.in2it.cats.adapter.dto.DropDownDataResponseDTO;
import com.in2it.cats.adapter.dto.ParsingLogicTypeDTO;
import com.in2it.cats.adapter.dto.PipelineByIdDTO;
import com.in2it.cats.adapter.dto.PipelineDTO;
import com.in2it.cats.adapter.dto.PipelineFilterDTO;
import com.in2it.cats.adapter.dto.PipelineOverviewDTO;
import com.in2it.cats.adapter.dto.PipelineResponseDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.ScriptParsingConfigDTO;
import com.in2it.cats.adapter.entity.DataMapperEntity;
import com.in2it.cats.adapter.entity.DataMapperEntity.DestinationHeader;
import com.in2it.cats.adapter.entity.DataMapperEntity.SourceHeader;
import com.in2it.cats.adapter.entity.HeaderList;
import com.in2it.cats.adapter.entity.Indices;
import com.in2it.cats.adapter.entity.MappingList;
import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;
import com.in2it.cats.adapter.entity.NodeDetails;
import com.in2it.cats.adapter.entity.NormalizationEntity;
import com.in2it.cats.adapter.entity.PipelineEntity;
import com.in2it.cats.adapter.entity.SourceConnectionEntity;
import com.in2it.cats.adapter.entity.SourceConnector;
import com.in2it.cats.adapter.entity.StreamInfoEntity;
import com.in2it.cats.adapter.entity.WarehouseIndexSetEntity;
import com.in2it.cats.adapter.enums.ApplicationNameEnum;
import com.in2it.cats.adapter.enums.ConnectionStatusEnum;
import com.in2it.cats.adapter.enums.NodeTypeEnum;
import com.in2it.cats.adapter.enums.StageEnum;
import com.in2it.cats.adapter.enums.StandardEnum;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.master.entity.ConfigData;
import com.in2it.cats.adapter.master.entity.ConnectionMasterStatus;
import com.in2it.cats.adapter.master.entity.CustomApplicationInfoEntity;
import com.in2it.cats.adapter.master.entity.IserveCiDetailsMappingEntity;
import com.in2it.cats.adapter.master.entity.ParsingLogicTypeEntiy;
import com.in2it.cats.adapter.master.entity.SchemaDetailsMaster;
//import com.in2it.cats.adapter.repo.BucketsRepository;
import com.in2it.cats.adapter.repo.ClassificationRepository;
import com.in2it.cats.adapter.repo.ConfigDataRepository;
import com.in2it.cats.adapter.repo.ConnectorMasterStatusRepo;
import com.in2it.cats.adapter.repo.CustomApplicationInfoRepository;
import com.in2it.cats.adapter.repo.DataClassificationRepository;
import com.in2it.cats.adapter.repo.DataMapperRepository;
import com.in2it.cats.adapter.repo.NodeConfigurationRepository;
import com.in2it.cats.adapter.repo.NodeDetailsRepository;
import com.in2it.cats.adapter.repo.NormalizationRepository;
import com.in2it.cats.adapter.repo.NormalizeHeaderRepository;
import com.in2it.cats.adapter.repo.ParsingLogicTypeRepository;
import com.in2it.cats.adapter.repo.PipelineRepository;
import com.in2it.cats.adapter.repo.SchemaDetailsMasterRepository;
//import com.in2it.cats.adapter.repo.PipelineStreamInfoRepo;
import com.in2it.cats.adapter.repo.SourceConnectorRepo;
import com.in2it.cats.adapter.repo.SourceConnectorRepository;
import com.in2it.cats.adapter.repo.StreamRepository;
import com.in2it.cats.adapter.repo.WarehouseIndexSetRepository;
import com.in2it.cats.adapter.repo.v2.ParsingRepository;
import com.in2it.cats.adapter.service.ScdfIntegrationService;
import com.in2it.cats.adapter.v2.creational.PipelineBuilder;
import com.in2it.cats.adapter.v2.entity.ClassificationV2Entity;
import com.in2it.cats.adapter.v2.entity.ClassificationV2Entity.Schema;
import com.in2it.cats.adapter.v2.entity.DataScriptEntity;
import com.in2it.cats.adapter.v2.entity.EventClassificationEntity;
import com.in2it.cats.adapter.v2.entity.EventClassificationEntity.BuilderMode;
import com.in2it.cats.adapter.v2.entity.EventClassificationEntity.EventClassificationTagging;
import com.in2it.cats.adapter.v2.entity.EventClassificationEntity.EventClearCondition;
import com.in2it.cats.adapter.v2.entity.ParsingEntity;
import com.in2it.cats.adapter.v2.entity.ParsingEntity.Parser;
import com.in2it.cats.adapter.v2.entity.SelectedEventClassification;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class PipelineServiceImplTest {

	@Spy
    @InjectMocks
    PipelineServiceImpl pipelineService;
    @InjectMocks
    PipelineServiceImplV2 pipelineServicev2;
    @Mock
    PipelineRepository pipelineRepository;
    @Mock
    ParsingLogicTypeRepository parsingLogicTypeRepository;
    @Mock
    ModelMapper mapper;
    @Mock
    RestHighLevelClient restHighLevelClient;
    @Mock
    StreamRepository streamRepository;
    @Mock
    ScdfIntegrationService scdfIntegrationService;
    @Mock
    CustomApplicationInfoRepository customApplicationInfoRepository;
    @Mock
    NodeDetailsRepository nodeDetailsRepo;
    @Mock
    ConnectorMasterStatusRepo connectorMasterStatusRepository;
    @Mock
    SequenceGeneratorConfig sequenceGenerator;
    @Mock
    NormalizeHeaderRepository normalizeHeaderRepository;
    @Mock
    DataClassificationRepository dataClassificationRepository;
    @Mock
    MongoTemplate mongoTemplate;
    @Mock
    NodeConfigurationRepository nodeConfigurationRepo;
    @Mock
    private PipelineEntity pipelineEntity;
    @Mock
    private StreamInfoEntity streamInfoEntity;
    @Mock
    private NodeDetails nodeDetails;
    @Mock
    private ConnectionMasterStatus connectionMasterStatus;
    @Mock
    WarehouseIndexSetRepository warehouseIndexSetRepository;
    @Mock
    ConfigDataRepository configDataRepository;
    @Mock
    SourceConnectorRepo sourceConnectorRepo;
    @Mock
    ClassificationRepository classificationRepository;
    @Mock
    NormalizationRepository normalizationRepository;
    @Mock
    SourceConnectorRepository sourceConnectorRepository;
    @Mock
    ParsingRepository parsingRepository;
    @Mock
    SchemaDetailsMasterRepository schemaDetailsMasterRepository;
    @Mock
    com.fasterxml.jackson.databind.ObjectMapper objectMapper;
    @Mock
    EventClassificationRepository eventClassificationRepository;
    @Mock
    private PipelineBuilder pipelineBuilder;
    @Mock
    private IserveCiDetailsMappingRepository iserveCiDetailsMappingRepository;
    @Mock
    private ClassificationV2Repository classificationV2Repository;
    @Mock
    private DataMapperRepository dataMapperRepository;
    @Test
    public void testIsUniquePipelineName() {
        String pipelineName = "123";
        when(pipelineRepository.existsByPipelineNameAllIgnoreCase(pipelineName)).thenReturn(true);
        boolean expectedResponse = false;
        boolean actualResponse = pipelineService.isUniquePipelineName(pipelineName);
        assertEquals(expectedResponse, actualResponse);
        verify(pipelineRepository, times(1)).existsByPipelineNameAllIgnoreCase(pipelineName);
    }

    @Test
    void testSavePipelineNodes_private_ALL_SOURCE_branch() throws Exception {
        String pipelineId = "pidNS";
        String oldNodeId = "oldS";
        String newNodeId = "newS";
        List<Map<String,Object>> nodes = new ArrayList<>();
        Map<String,Object> node = new HashMap<>();
        node.put(Constants.TYPE, NodeTypeEnum.ALL_SOURCE.getValue());
        node.put(Constants.NODE_IDS, newNodeId);
        node.put(Constants.OLD_NODE_ID, oldNodeId);
        nodes.add(node);

        NodeConfigurationDataEntity oldCfg = new NodeConfigurationDataEntity();
        SourceConnectionEntity oldSrc = new SourceConnectionEntity(); oldSrc.setId("SRCID"); oldSrc.setIndexName("oldIdx");
        oldCfg.setSourceConnectionEntity(oldSrc);
        when(nodeConfigurationRepo.findByNodeId(newNodeId)).thenReturn(Optional.empty());
        when(nodeConfigurationRepo.findByNodeId(oldNodeId)).thenReturn(Optional.of(oldCfg));
        when(sourceConnectorRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(nodeConfigurationRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Method m = PipelineServiceImpl.class.getDeclaredMethod("savePipelineNodes", List.class, String.class, List.class);
        m.setAccessible(true);
        String index = (String) m.invoke(pipelineService, nodes, pipelineId, Collections.emptyList());
        assertEquals("oldIdx", index);
        verify(sourceConnectorRepository, times(1)).save(any());
        verify(nodeConfigurationRepo, times(1)).save(any());
    }

    @Test
    void testSavePipelineNodes_private_NORMALIZATION_branch() throws Exception {
        String pipelineId = "pidNN";
        String oldNodeId = "oldN";
        String newNodeId = "newN";
        List<Map<String,Object>> nodes = new ArrayList<>();
        Map<String,Object> node = new HashMap<>();
        node.put(Constants.TYPE, NodeTypeEnum.NORMALIZATION.getValue());
        node.put(Constants.NODE_IDS, newNodeId);
        node.put(Constants.OLD_NODE_ID, oldNodeId);
        nodes.add(node);
        List<Map<String,Object>> links = List.of(Map.of(Constants.FROM, "X", Constants.TO, newNodeId));

        NodeConfigurationDataEntity oldCfg = new NodeConfigurationDataEntity();
        NormalizationEntity norm = new NormalizationEntity(); oldCfg.setNormalizationEntity(norm); oldCfg.setSampleIndexName("samp");
        when(nodeConfigurationRepo.findByNodeId(newNodeId)).thenReturn(Optional.empty());
        when(nodeConfigurationRepo.findByNodeId(oldNodeId)).thenReturn(Optional.of(oldCfg));
        when(normalizationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(nodeConfigurationRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Method m = PipelineServiceImpl.class.getDeclaredMethod("savePipelineNodes", List.class, String.class, List.class);
        m.setAccessible(true);
        String index = (String) m.invoke(pipelineService, nodes, pipelineId, links);
        assertEquals("", index);
        verify(normalizationRepository, times(1)).save(any());
        verify(nodeConfigurationRepo, times(1)).save(any());
    }

    @Test
    void testSavePipelineNodes_private_WAREHOUSE_branch() throws Exception {
        String pipelineId = "pidNW";
        String oldNodeId = "oldW";
        String newNodeId = "newW";
        List<Map<String,Object>> nodes = new ArrayList<>();
        Map<String,Object> node = new HashMap<>();
        node.put(Constants.TYPE, NodeTypeEnum.WAREHOUSE.getValue());
        node.put(Constants.NODE_IDS, newNodeId);
        node.put(Constants.OLD_NODE_ID, oldNodeId);
        nodes.add(node);
        List<Map<String,Object>> links = List.of(Map.of(Constants.FROM, "X", Constants.TO, newNodeId));

        NodeConfigurationDataEntity oldCfg = new NodeConfigurationDataEntity();
        WarehouseIndexSetEntity wh = new WarehouseIndexSetEntity(); oldCfg.setWarehouseIndexSetEntity(wh);
        when(nodeConfigurationRepo.findByNodeId(newNodeId)).thenReturn(Optional.empty());
        when(nodeConfigurationRepo.findByNodeId(oldNodeId)).thenReturn(Optional.of(oldCfg));
        when(warehouseIndexSetRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(nodeConfigurationRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Method m = PipelineServiceImpl.class.getDeclaredMethod("savePipelineNodes", List.class, String.class, List.class);
        m.setAccessible(true);
        String index = (String) m.invoke(pipelineService, nodes, pipelineId, links);
        assertEquals("", index);
        verify(warehouseIndexSetRepository, times(1)).save(any());
        verify(nodeConfigurationRepo, times(1)).save(any());
    }

    @Test
    void testSavePipeline_CloneTrue_PipelineNotFound_Throws() {
        PipelineDTO dto = new PipelineDTO();
        dto.setPipelineId("missing");
        dto.setNodes(List.of(Map.of(Constants.TYPE, NodeTypeEnum.WAREHOUSE.getValue())));
        when(pipelineRepository.findByPipelineId("missing")).thenReturn(null);
        CatsCustomException ex = assertThrows(CatsCustomException.class, () -> pipelineService.savePipeline(dto, true));
        assertEquals(HttpStatus.BAD_REQUEST.toString(), ex.getErrorCode());
    }

    @Test
    void testDeployPipeline_PipelineEntityInfoNull_NoDeploy() throws Exception {
        String pipelineId = "pidNull";
        PipelineEntity status = new PipelineEntity(); status.setPipelineStatus(ConnectionStatusEnum.NOT_STARTED.getValue()); status.setVersion("1.0.0"); status.setStage("S");
        when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(status, null);
        ResponseDTO resp = pipelineService.deployPipeline(pipelineId);
        assertTrue(resp.isSuccess());
        Thread.sleep(50);
        verify(scdfIntegrationService, times(0)).deployStream(eq(pipelineId), any());
    }

    @Test
    void testSavePipeline_CloneTrue_DeletesDraftAndClones() {
        PipelineDTO dto = new PipelineDTO();
        dto.setPipelineId("pidC");
        dto.setConnectionId("conn-1");
        Map<String,Object> clonedWh = new HashMap<>();
        clonedWh.put(Constants.TYPE, NodeTypeEnum.WAREHOUSE.getValue());
        clonedWh.put(Constants.NODE_IDS, "newW");
        clonedWh.put(Constants.OLD_NODE_ID, "oldW");
        dto.setNodes(List.of(clonedWh));
        dto.setLinks(List.of(Map.of(Constants.FROM, "X", Constants.TO, "newW")));

        PipelineEntity existing = new PipelineEntity();
        existing.setPipelineId("pidC");
        existing.setPipelineStatus(ConnectionStatusEnum.DRAFT.getValue());
        when(pipelineRepository.findByPipelineId("pidC")).thenReturn(existing);

        SourceConnector connector = new SourceConnector();
        connector.setConnectionName("CONNECTION");
        when(sourceConnectorRepo.findByConnectionID("conn-1")).thenReturn(connector);

        NodeConfigurationDataEntity oldCfg = new NodeConfigurationDataEntity();
        WarehouseIndexSetEntity wh = new WarehouseIndexSetEntity();
        oldCfg.setWarehouseIndexSetEntity(wh);
        when(nodeConfigurationRepo.findByNodeId("newW")).thenReturn(Optional.empty());
        when(nodeConfigurationRepo.findByNodeId("oldW")).thenReturn(Optional.of(oldCfg));
        when(warehouseIndexSetRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(nodeConfigurationRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        when(nodeConfigurationRepo.findByPipelineId("pidC")).thenReturn(java.util.Collections.emptyList());

        when(sequenceGenerator.generateId(anyString(), anyString(), anyString(), eq(true))).thenReturn("PIPE_CLONE");
        when(pipelineRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ResponseDTO resp = pipelineService.savePipeline(dto, true);
        assertTrue(resp.isSuccess());
        Map<?,?> data = (Map<?,?>) resp.getData();
        assertEquals("PIPE_CLONE", data.get(Constants.PIPELINE_ID_CREATED));
    }

    @Test
    void testSavePipeline_Update_WithStandard_BumpsVersion() {
        PipelineDTO dto = new PipelineDTO();
        dto.setPipelineId("pidU");
        dto.setPipelineName("n");
        dto.setConnectionId("c");
        dto.setNodes(List.of(Map.of(Constants.TYPE, NodeTypeEnum.WAREHOUSE.getValue())));
        dto.setLinks(List.of(Map.of(Constants.FROM, "X", Constants.TO, "newW")));
        dto.setStandard(StandardEnum.MINOR.getValue());
        dto.setStage(StageEnum.LIVE.getValue());
        dto.setVersion("1.0.0");

        PipelineEntity ex = new PipelineEntity();
        ex.setPipelineId("pidU");
        ex.setVersion("1.0.0");
        when(pipelineRepository.findByPipelineId("pidU")).thenReturn(ex);
        when(pipelineRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ResponseDTO resp = pipelineService.savePipeline(dto, false);
        assertTrue(resp.isSuccess());
        verify(pipelineRepository, atLeastOnce()).save(any());
    }
    
    @Test
    void testSavePipeline_Update_WithStage_BumpsVersion() {
        PipelineDTO dto = new PipelineDTO();
        dto.setPipelineId("pidU");
        dto.setPipelineName("n");
        dto.setConnectionId("c");
        dto.setNodes(List.of(Map.of(Constants.TYPE, NodeTypeEnum.WAREHOUSE.getValue())));
        dto.setLinks(List.of(Map.of(Constants.FROM, "X", Constants.TO, "newW")));
        dto.setStage(StageEnum.LIVE.getValue());
        dto.setVersion("1.0.0");

        PipelineEntity ex = new PipelineEntity();
        ex.setPipelineId("pidU");
        ex.setVersion("1.0.0");
        when(pipelineRepository.findByPipelineId("pidU")).thenReturn(ex);
        when(pipelineRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ResponseDTO resp = pipelineService.savePipeline(dto, false);
        assertTrue(resp.isSuccess());
        verify(pipelineRepository, atLeastOnce()).save(any());
    }

    @Test
    void testHandleProcessorProperties_private() throws Exception {
        setPrivateField(pipelineService, "scdfKafkaIP", "broker:9092");
        com.in2it.cats.adapter.dto.ScdfParsePropertiesDTO dto = new com.in2it.cats.adapter.dto.ScdfParsePropertiesDTO();
        dto.setApplicationProperties(new LinkedHashMap<>());
        dto.setPreviousTopicName("prev");
        dto.setCurrentTopicName("curr");
        dto.setPipeLineId("pid");

        Method m = PipelineServiceImpl.class.getDeclaredMethod("handleProcessorProperties", com.in2it.cats.adapter.dto.ScdfParsePropertiesDTO.class);
        m.setAccessible(true);
        m.invoke(pipelineService, dto);

        Map<String,Object> app = dto.getApplicationProperties();
        assertEquals("broker:9092", app.get("spring.cloud.stream.kafka.binder.brokers"));
        assertEquals("prev", app.get("spring.cloud.stream.bindings.transformMessage-in-0.destination"));
        assertEquals("curr", app.get("spring.cloud.stream.bindings.transformMessage-out-0.destination"));
        assertEquals("curr", app.get("service.node.id"));
        assertEquals("pid", app.get("pipeline.name"));
    }

    @Test
    void testSavePipelineNodes_private_PROCESSOR_branch() throws Exception {
        String pipelineId = "pidN";
        String oldNodeId = "old1";
        String newNodeId = "new1";
        List<Map<String,Object>> nodes = new ArrayList<>();
        Map<String,Object> node = new HashMap<>();
        node.put(Constants.TYPE, NodeTypeEnum.PROCESSOR.getValue());
        node.put(Constants.NODE_IDS, newNodeId);
        node.put(Constants.OLD_NODE_ID, oldNodeId);
        nodes.add(node);
        List<Map<String,Object>> links = List.of(Map.of(Constants.FROM, "X", Constants.TO, newNodeId));

        NodeConfigurationDataEntity oldCfg = new NodeConfigurationDataEntity();
        ParsingEntity pe = new ParsingEntity(); pe.setId("p1");
        oldCfg.setParsingEntity(pe);
        oldCfg.setSampleIndexName("samp");
        when(nodeConfigurationRepo.findByNodeId(newNodeId)).thenReturn(Optional.empty());
        when(nodeConfigurationRepo.findByNodeId(oldNodeId)).thenReturn(Optional.of(oldCfg));
        when(parsingRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(nodeConfigurationRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Method m = PipelineServiceImpl.class.getDeclaredMethod("savePipelineNodes", List.class, String.class, List.class);
        m.setAccessible(true);
        String index = (String) m.invoke(pipelineService, nodes, pipelineId, links);
        assertEquals("", index);
        verify(parsingRepository, times(1)).save(any());
        verify(nodeConfigurationRepo, times(1)).save(any());
    }
    
    @Test
    void testSavePipeline_NewPipeline_ConnectorNull_Throws() {
        PipelineDTO dto = new PipelineDTO();
        dto.setPipelineId(null);
        dto.setConnectionId("conn-123");

        Map<String, Object> node = new HashMap<>();
        node.put(Constants.TYPE, NodeTypeEnum.WAREHOUSE.getValue());
        dto.setNodes(List.of(node));
        when(sourceConnectorRepo.findByConnectionID("conn-123")).thenReturn(null);
        CatsCustomException ex = assertThrows(CatsCustomException.class,() -> pipelineService.savePipeline(dto, false));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.toString(), ex.getErrorCode());
        assertEquals("error.fetching.source.connector", ex.getErrorMsg());

        verify(sourceConnectorRepo, times(1)).findByConnectionID("conn-123");
    }


    @Test
    void testSaveSource_private_existingNodeConfigBranch() throws Exception {
        String nodeId = "n1";
        List<Map<String,Object>> nodes = new ArrayList<>();
        Map<String,Object> node = new HashMap<>();
        node.put(Constants.NODE_IDS, nodeId);
        node.put("type", "All Source");
        Map<String,Object> custom = new HashMap<>();
        custom.put("property", Map.of("index_name", "idxA"));
        node.put("custom_node_properties", custom);
        node.put("id", nodeId);
        nodes.add(node);

        SourceConnectionEntity stored = new SourceConnectionEntity();
        stored.setId("src-1");
        NodeConfigurationDataEntity cfg = new NodeConfigurationDataEntity();
        SourceConnectionEntity scOnCfg = new SourceConnectionEntity(); scOnCfg.setId("src-1");
        cfg.setSourceConnectionEntity(scOnCfg);
        when(nodeConfigurationRepo.findByNodeId(nodeId)).thenReturn(Optional.of(cfg));
        when(sourceConnectorRepository.findById("src-1")).thenReturn(Optional.of(stored));
        when(sourceConnectorRepository.save(any(SourceConnectionEntity.class))).thenAnswer(inv -> inv.getArgument(0));
        when(nodeConfigurationRepo.save(any(NodeConfigurationDataEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        Method m = PipelineServiceImpl.class.getDeclaredMethod("saveSource", List.class, String.class, String.class);
        m.setAccessible(true);
        String index = (String) m.invoke(pipelineService, nodes, "connX", "pidX");
        assertEquals("idxA", index);
        verify(sourceConnectorRepository, times(1)).save(any(SourceConnectionEntity.class));
        verify(nodeConfigurationRepo, times(1)).save(any(NodeConfigurationDataEntity.class));
    }

    @Test
    void testSaveSource_private_newNodeConfigBranch() throws Exception {
        String nodeId = "n2";
        List<Map<String,Object>> nodes = new ArrayList<>();
        Map<String,Object> node = new HashMap<>();
        node.put(Constants.NODE_IDS, nodeId);
        node.put("type", "All Source");
        Map<String,Object> custom = new HashMap<>();
        custom.put("property", Map.of("index_name", "idxB"));
        node.put("custom_node_properties", custom);
        node.put("id", nodeId);
        nodes.add(node);

        when(nodeConfigurationRepo.findByNodeId(nodeId)).thenReturn(Optional.empty());
        when(sourceConnectorRepository.save(any(SourceConnectionEntity.class))).thenAnswer(inv -> inv.getArgument(0));
        when(nodeConfigurationRepo.save(any(NodeConfigurationDataEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        Method m = PipelineServiceImpl.class.getDeclaredMethod("saveSource", List.class, String.class, String.class);
        m.setAccessible(true);
        String index = (String) m.invoke(pipelineService, nodes, "connY", "pidY");
        assertEquals("idxB", index);
        verify(sourceConnectorRepository, times(1)).save(any(SourceConnectionEntity.class));
        verify(nodeConfigurationRepo, times(1)).save(any(NodeConfigurationDataEntity.class));
    }

    //@Test
    void testPrepareProcessingRule_private() throws Exception {

        com.in2it.cats.adapter.v2.entity.ClassificationV2Entity cls = new com.in2it.cats.adapter.v2.entity.ClassificationV2Entity();
        cls.setPipeleineId("pl-1");
        com.in2it.cats.adapter.v2.entity.ClassificationV2Entity.Schema schema = new com.in2it.cats.adapter.v2.entity.ClassificationV2Entity.Schema();
        schema.setSchemaName("SCH");
        schema.setSelectedEventClassification(java.util.Collections.emptyList());
        cls.setSelectedSchemas(List.of(schema));

        when(eventClassificationRepository.findByEventClassificationIdIn(any())).thenReturn(java.util.Collections.emptyList());

        Method m = PipelineServiceImpl.class.getDeclaredMethod("prepareProcessingRule", com.in2it.cats.adapter.v2.entity.ClassificationV2Entity.class);
        m.setAccessible(true);
        @SuppressWarnings("unchecked") Map<String, List<?>> out = (Map<String, List<?>>) m.invoke(pipelineService, cls);
        assertNotNull(out.get("SCH"));
        assertTrue(out.get("SCH").isEmpty());
    }

    @Test
    void testDeleteUnusedConfigNode() {
        String pipelineId = "pidDel";
        PipelineEntity pe = new PipelineEntity();
        Map<String,Object> node = new HashMap<>(); node.put(Constants.NODE_IDS, "keep");
        pe.setNodes(List.of(node));
        pe.setLinks(List.of(Map.of(Constants.FROM, "X", Constants.TO, "newW")));
        when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(pe);
        NodeConfigurationDataEntity n1 = new NodeConfigurationDataEntity(); n1.setNodeId("gone1");
        NodeConfigurationDataEntity n2 = new NodeConfigurationDataEntity(); n2.setNodeId("gone2");
        when(nodeConfigurationRepo.findByPipelineId(pipelineId)).thenReturn(List.of(n1, n2));

        pipelineService.deleteUnusedConfigNode(pipelineId);
        verify(nodeConfigurationRepo, times(1)).deleteByNodeIdIn(eq(List.of("gone1","gone2")));
    }

    @Test
    void testDeployPipeline_InvalidStatus_Throws() throws Exception {
        String pipelineId = "pidBad";
        PipelineEntity status = new PipelineEntity(); status.setPipelineStatus("OTHER");
        when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(status);
        ResponseDTO r = pipelineService.deployPipeline(pipelineId);
        assertTrue(r.isSuccess());
        Thread.sleep(50);
        verify(scdfIntegrationService, times(0)).deployStream(eq(pipelineId), any());
    }

    @Test
    void testHandleSourceAndSinkElasticProperties_private() throws Exception {
        setPrivateField(pipelineService, "clusterNodes", "nodes");
        setPrivateField(pipelineService, "clusterName", "cname");
        setPrivateField(pipelineService, "clusterUserName", "user");
        setPrivateField(pipelineService, "clusterUserPassword", "pass");
        setPrivateField(pipelineService, "scdfKafkaIP", "broker:9092");

        com.in2it.cats.adapter.dto.ScdfParsePropertiesDTO dto = new com.in2it.cats.adapter.dto.ScdfParsePropertiesDTO();
        dto.setApplicationProperties(new LinkedHashMap<>());

        Method m = PipelineServiceImpl.class.getDeclaredMethod("handleSourceAndSinkElasticProperties", com.in2it.cats.adapter.dto.ScdfParsePropertiesDTO.class);
        m.setAccessible(true);
        m.invoke(pipelineService, dto);

        Map<String,Object> app = dto.getApplicationProperties();
        assertEquals("nodes", app.get("spring.data.elasticsearch.cluster-nodes"));
        assertEquals("cname", app.get("spring.data.elasticsearch.cluster-name"));
        assertEquals("user", app.get("spring.elasticsearch.username"));
        assertEquals("pass", app.get("spring.elasticsearch.password"));
        assertEquals("broker:9092", app.get("spring.cloud.stream.kafka.binder.brokers"));
    }

    @Test
    void testHandleSourceElasticProperties_private() throws Exception {
        com.in2it.cats.adapter.dto.ScdfParsePropertiesDTO dto = new com.in2it.cats.adapter.dto.ScdfParsePropertiesDTO();
        dto.setApplicationProperties(new LinkedHashMap<>());
        dto.setIndexName("idx");
        dto.setPauseTimeInMillis(123L);
        dto.setCurrentTopicName("topicA");
        dto.setPipelineVersion("v");
        dto.setPipeLineId("pid");

        Method m = PipelineServiceImpl.class.getDeclaredMethod("handleSourceElasticProperties", com.in2it.cats.adapter.dto.ScdfParsePropertiesDTO.class);
        m.setAccessible(true);
        m.invoke(pipelineService, dto);

        Map<String,Object> app = dto.getApplicationProperties();
        assertEquals("idx", app.get("elastic.destination.indexname"));
        assertEquals(123L, app.get("elastic.destination.startTimestamp"));
        assertEquals("topicA", app.get("spring.cloud.stream.bindings.addMessageToSource-out-0.destination"));
        assertEquals("v", app.get("pipeline.version.name"));
        assertEquals("pid", app.get("stream.id"));
    }

    @Test
    void testHandleSinkElasticProperties_private() throws Exception {
        com.in2it.cats.adapter.dto.ScdfParsePropertiesDTO dto = new com.in2it.cats.adapter.dto.ScdfParsePropertiesDTO();
        dto.setApplicationProperties(new LinkedHashMap<>());
        dto.setWarehouseIndexName("alias1");
        dto.setPreviousTopicName("prevTopic");

        Method m = PipelineServiceImpl.class.getDeclaredMethod("handleSinkElasticProperties", com.in2it.cats.adapter.dto.ScdfParsePropertiesDTO.class);
        m.setAccessible(true);
        m.invoke(pipelineService, dto);

        Map<String,Object> app = dto.getApplicationProperties();
        assertNotNull(app.get("spring.cloud.stream.bindings.messageSaved-in-0.group"));
        assertEquals("alias1", app.get("elastic.destination.indexname"));
        assertEquals("prevTopic", app.get("spring.cloud.stream.bindings.messageSaved-in-0.destination"));
        assertEquals(false, app.get("elastic.destination.isgenerate_logid"));
        assertEquals(true, app.get("elastic.destination.ismulti.warehouse"));
    }

    private static void setPrivateField(Object target, String field, Object value) throws Exception {
        java.lang.reflect.Field f = PipelineServiceImpl.class.getDeclaredField(field);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    void testValidateCustomAppInfo_private_success() throws Exception {
        CustomApplicationInfoEntity e = new CustomApplicationInfoEntity();
        when(customApplicationInfoRepository.findByRegisteredApplicationName("proc")).thenReturn(e);
        Method m = PipelineServiceImpl.class.getDeclaredMethod("validateCustomAppInfo", String.class);
        m.setAccessible(true);
        Object out = m.invoke(pipelineService, "proc");
        assertNotNull(out);
    }

    @Test
    void testValidateCustomAppInfo_private_throws() throws Exception {
        when(customApplicationInfoRepository.findByRegisteredApplicationName("missing")).thenReturn(null);
        Method m = PipelineServiceImpl.class.getDeclaredMethod("validateCustomAppInfo", String.class);
        m.setAccessible(true);
        assertThrows(InvocationTargetException.class, () -> m.invoke(pipelineService, "missing"));
    }

    @Test
    void testValidateConfigData_private_success() throws Exception {
        CustomApplicationInfoEntity app = new CustomApplicationInfoEntity(); app.setApplicationName("APP");
        com.in2it.cats.adapter.master.entity.ConfigData cfg = new com.in2it.cats.adapter.master.entity.ConfigData(); cfg.setType("APP");
        when(configDataRepository.findByType("APP")).thenReturn(cfg);
        Method m = PipelineServiceImpl.class.getDeclaredMethod("validateConfigData", CustomApplicationInfoEntity.class);
        m.setAccessible(true);
        Object out = m.invoke(pipelineService, app);
        assertNotNull(out);
    }

    @Test
    void testValidateConfigData_private_throws() throws Exception {
        CustomApplicationInfoEntity app = new CustomApplicationInfoEntity(); app.setApplicationName("MISS");
        when(configDataRepository.findByType("MISS")).thenReturn(null);
        Method m = PipelineServiceImpl.class.getDeclaredMethod("validateConfigData", CustomApplicationInfoEntity.class);
        m.setAccessible(true);
        assertThrows(InvocationTargetException.class, () -> m.invoke(pipelineService, app));
    }

    @Test
    void testExtractElasticPropertiesOfApplication_private() throws Exception {
        com.in2it.cats.adapter.master.entity.ConfigData cfg = new com.in2it.cats.adapter.master.entity.ConfigData();
        LinkedHashMap<String,Object> props = new LinkedHashMap<>();
        LinkedHashMap<String,Object> app = new LinkedHashMap<>(); app.put("a","b");
        props.put("application", app); cfg.setProperties(props);
        Method m = PipelineServiceImpl.class.getDeclaredMethod("extractElasticPropertiesOfApplication", com.in2it.cats.adapter.master.entity.ConfigData.class);
        m.setAccessible(true);
        @SuppressWarnings("unchecked") LinkedHashMap<String,Object> out = (LinkedHashMap<String,Object>) m.invoke(pipelineService, cfg);
        assertEquals(app, out);
    }

    @Test
    void testPaginateList() {
        List<Map<String,Object>> list = new ArrayList<>();
        list.add(Map.of("i",1)); list.add(Map.of("i",2)); list.add(Map.of("i",3));
        List<Map<String,Object>> page = pipelineService.paginateList(list, 1, 2);
        assertEquals(1, page.size());
        assertEquals(3, page.get(0).get("i"));
    }

    @Test
    void testGetVersionDropDown() {
        String groupId = "G";
        PipelineEntity p = new PipelineEntity();
        p.setVersionAndStage("1.0.0-LIVE"); p.setUpdatedBy("u"); p.setCreatedDate(1L); p.setUpdatedDate(2L); p.setCurrentTag(true); p.setPipelineStatus(ConnectionStatusEnum.LIVE.getValue()); p.setGroupId(groupId); p.setPipelineId("pid");
        when(pipelineRepository.findAllByGroupIds(eq(groupId), any(Sort.class))).thenReturn(List.of(p));
        ResponseDTO resp = pipelineService.getVersionDropDown(groupId);
        assertTrue(resp.isSuccess());
        @SuppressWarnings("unchecked") Map<String,Object> data = (Map<String,Object>) resp.getData();
        @SuppressWarnings("unchecked") List<?> version = (List<?>) data.get("version");
        assertEquals(1, version.size());
    }

    @Test
    void testMarkIsAffectedFalse() {
        PipelineEntity p = new PipelineEntity(); p.setPipelineId("pid"); p.setAffected(true);
        when(pipelineRepository.findByPipelineId("pid")).thenReturn(p);
        when(pipelineRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        ResponseDTO resp = pipelineService.markIsAffectedFalse("pid");
        assertTrue(resp.isSuccess());
        assertFalse(p.isAffected());
    }

    @Test
    void testGetPreviousNodeId_private() throws Exception {
        List<Map<String,Object>> links = new ArrayList<>();
        links.add(new HashMap<>(Map.of(Constants.FROM, "A", Constants.TO, "B")));
        links.add(new HashMap<>(Map.of(Constants.FROM, "B", Constants.TO, "C")));
        Method m = PipelineServiceImpl.class.getDeclaredMethod("getPreviousNodeId", String.class, List.class);
        m.setAccessible(true);
        String prev = (String) m.invoke(pipelineService, "C", links);
        assertEquals("B", prev);
    }

    @Test
    void testDeployPipeline_StatusLive_NoDeploy() throws Exception {
        String pipelineId = "pidZ";
        PipelineEntity status = new PipelineEntity(); status.setPipelineStatus(ConnectionStatusEnum.LIVE.getValue());
        when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(status);
        ResponseDTO r = pipelineService.deployPipeline(pipelineId);
        assertTrue(r.isSuccess());
        Thread.sleep(50);
        verify(scdfIntegrationService, times(0)).deployStream(eq(pipelineId), any());
    }

    @Test
    void testDeployPipeline_Async_ProcessorNode() throws Exception {
        String pipelineId = "pidX";
        PipelineEntity status = new PipelineEntity();
        status.setPipelineStatus(ConnectionStatusEnum.NOT_STARTED.getValue());
        status.setVersion("1.0.0");
        status.setStage(ConnectionStatusEnum.SAVED.getValue());
        when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(status);

        PipelineEntity info = new PipelineEntity();
        info.setPipelineId(pipelineId);
        info.setConnectionId("conn");
        info.setApplicationNames(List.of("nodeA: proc-reg"));
        when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(status, info, info);

        CustomApplicationInfoEntity app = new CustomApplicationInfoEntity();
        app.setApplicationName(ApplicationNameEnum.PROCESSOR.getValue());
        app.setRegisteredApplicationName("proc-reg");
        when(customApplicationInfoRepository.findAll()).thenReturn(List.of(app));

        com.in2it.cats.adapter.master.entity.ConfigData cfg = new com.in2it.cats.adapter.master.entity.ConfigData();
        cfg.setType(ApplicationNameEnum.PROCESSOR.getValue());
        LinkedHashMap<String, Object> props = new LinkedHashMap<>();
        props.put("application", new LinkedHashMap<String, Object>());
        props.put("deployment", new LinkedHashMap<String, Object>());
        cfg.setProperties(props);
        when(configDataRepository.findAll()).thenReturn(List.of(cfg));

        ParsingEntity parsing = new ParsingEntity(); parsing.setId("par1");
        NodeConfigurationDataEntity nodeCfg = new NodeConfigurationDataEntity();
        nodeCfg.setNodeId("nodeA");
        nodeCfg.setParsingEntity(parsing);
        when(nodeConfigurationRepo.findAllByPipelineId(pipelineId)).thenReturn(List.of(nodeCfg));
        when(parsingRepository.findById("par1")).thenReturn(Optional.of(parsing));

        doNothing().when(scdfIntegrationService).deployStream(eq(pipelineId), any());
        when(pipelineRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ResponseDTO r = pipelineService.deployPipeline(pipelineId);
        assertTrue(r.isSuccess());

        Thread.sleep(100);
        verify(scdfIntegrationService, times(1)).deployStream(eq(pipelineId), any());
    }

    //@Test
    void testProcessClassification_private() throws Exception {

        com.in2it.cats.adapter.v2.entity.ClassificationV2Entity cls = new com.in2it.cats.adapter.v2.entity.ClassificationV2Entity();
        com.in2it.cats.adapter.v2.entity.ClassificationV2Entity.Schema sch = new com.in2it.cats.adapter.v2.entity.ClassificationV2Entity.Schema();
        sch.setSchemaName("SCH");
        sch.setSelectedEventClassification(new ArrayList<>());
        cls.setSelectedSchemas(List.of(sch));
        NodeConfigurationDataEntity nodeCfg = new NodeConfigurationDataEntity();
        nodeCfg.setClassificationV2Entity(cls);
        when(eventClassificationRepository.findByEventClassificationIdIn(any())).thenReturn(new ArrayList<>());
        when(objectMapper.writeValueAsString(any())).thenReturn("{}");

        Method m = PipelineServiceImpl.class.getDeclaredMethod("processClassification", NodeConfigurationDataEntity.class);
        m.setAccessible(true);
        String out = (String) m.invoke(pipelineService, nodeCfg);
        assertNotNull(out);
    }
    
   // @Test
    void testProcessClassification_private_CatchBlock() throws Exception {
        ClassificationV2Entity cls = new ClassificationV2Entity();
        ClassificationV2Entity.Schema sch = new ClassificationV2Entity.Schema();
        sch.setSchemaName("SCH");
        sch.setSelectedEventClassification(new ArrayList<>());
        cls.setSelectedSchemas(List.of(sch));

        NodeConfigurationDataEntity nodeCfg = new NodeConfigurationDataEntity();
        nodeCfg.setClassificationV2Entity(cls);

        when(eventClassificationRepository.findByEventClassificationIdIn(any())).thenReturn(new ArrayList<>());

        when(objectMapper.writeValueAsString(any())).thenThrow(new JsonProcessingException("mock exception") {});

        Method method = PipelineServiceImpl.class.getDeclaredMethod("processClassification", NodeConfigurationDataEntity.class);
        method.setAccessible(true);

        InvocationTargetException ex = assertThrows(InvocationTargetException.class, () -> method.invoke(pipelineService, nodeCfg));

        Throwable cause = ex.getCause();
        assertTrue(cause instanceof RuntimeException);
        assertTrue(cause.getMessage().contains("Failed to serialize ProcessingRule"));
    }


    @Test
    void testProcessDataMapper_private() throws Exception {
        DataMapperEntity.SchemaInfo si = new DataMapperEntity.SchemaInfo();
        si.setSchemaName("S1");
        si.setMapperName("");
        List<DataMapperEntity.HeaderInfo> headers = new ArrayList<>();
        DataMapperEntity.HeaderInfo h1 = new DataMapperEntity.HeaderInfo();
        DataMapperEntity.SourceHeader sh = new DataMapperEntity.SourceHeader(); sh.setSourceName("src");
        DataMapperEntity.DestinationHeader dh = new DataMapperEntity.DestinationHeader(); dh.setDestinationName("dest");
        h1.setSourceHeaders(List.of(sh)); h1.setDestinationHeaders(List.of(dh));
        headers.add(h1);
        DataMapperEntity.HeaderInfo h2 = new DataMapperEntity.HeaderInfo();
        DataMapperEntity.DataTransformation dt = new DataMapperEntity.DataTransformation();
        DataMapperEntity.TransformationOperation to = new DataMapperEntity.TransformationOperation(); to.setOperationType("SPLIT");
        dt.setTransformationOperation(to); dt.setScriptKey("k"); h2.setDataTransformation(dt);
        headers.add(h2);
        si.setDataMappingInfo(headers);

        Method m = PipelineServiceImpl.class.getDeclaredMethod("processDataMapper", List.class);
        m.setAccessible(true);
        String out = (String) m.invoke(pipelineService, List.of(si));
        assertNotNull(out);
        assertTrue(out.contains("oneToOneMapping"));
    }

    
    @Test
    void testExtractElasticPropertiesOfDeployment_private() throws Exception {
        com.in2it.cats.adapter.master.entity.ConfigData cfg = new com.in2it.cats.adapter.master.entity.ConfigData();
        LinkedHashMap<String, Object> props = new LinkedHashMap<>();
        LinkedHashMap<String, Object> deployment = new LinkedHashMap<>(); deployment.put("x","y");
        props.put("deployment", deployment);
        cfg.setProperties(props);
        Method m = PipelineServiceImpl.class.getDeclaredMethod("extractElasticPropertiesOfDeployment", com.in2it.cats.adapter.master.entity.ConfigData.class);
        m.setAccessible(true);
        @SuppressWarnings("unchecked") LinkedHashMap<String, Object> out = (LinkedHashMap<String, Object>) m.invoke(pipelineService, cfg);
        assertEquals(deployment, out);
    }

    @Test
    void testProcessNormalization_private() throws Exception {
        NormalizationEntity norm = new NormalizationEntity();
        NormalizationEntity.HeaderMappings hm = new NormalizationEntity.HeaderMappings();
        hm.setHeaderName("H"); hm.setNormalizationLogicType("TRIM"); hm.setMappedHeaderName("M"); hm.setDataType("String");
        norm.setHeaderMappings(List.of(hm));
        NodeConfigurationDataEntity node = new NodeConfigurationDataEntity(); node.setNormalizationEntity(norm);
        Method m = PipelineServiceImpl.class.getDeclaredMethod("processNormalization", NodeConfigurationDataEntity.class);
        m.setAccessible(true);
        String out = (String) m.invoke(pipelineService, node);
        assertNotNull(out);
        assertTrue(out.contains("H"));
    }

    @Test
    void testProcessBuckets_private() throws Exception {
        ParsingEntity parsing = new ParsingEntity(); parsing.setId("P1");
        NodeConfigurationDataEntity node = new NodeConfigurationDataEntity(); node.setParsingEntity(parsing);
        when(parsingRepository.findById("P1")).thenReturn(Optional.of(parsing));
        Method m = PipelineServiceImpl.class.getDeclaredMethod("processBuckets", NodeConfigurationDataEntity.class);
        m.setAccessible(true);
        String out = (String) m.invoke(pipelineService, node);
        assertNotNull(out);
    }

    //@Test
    void testProcessScript_private() throws Exception {
        com.in2it.cats.adapter.v2.entity.DataScriptEntity ds = new com.in2it.cats.adapter.v2.entity.DataScriptEntity();
        ds.setLanguage("js"); ds.setScript("print('x')");
        NodeConfigurationDataEntity node = new NodeConfigurationDataEntity(); node.setDataScriptEntity(ds);
        Method m = PipelineServiceImpl.class.getDeclaredMethod("processScript", NodeConfigurationDataEntity.class);
        m.setAccessible(true);
        String out = (String) m.invoke(pipelineService, node);
        assertNotNull(out);
    }

    @Test
    void testDeployStreams_HappyPath() {
        PipelineEntity pe = new PipelineEntity(); pe.setPipelineId("pid"); pe.setStreamName("s");
        pe.setApplicationNames(List.of("n1: app"));
        LinkedHashMap<String, LinkedHashMap<String, LinkedHashMap<String, Object>>> map = new LinkedHashMap<>();
        LinkedHashMap<String, LinkedHashMap<String, Object>> inner = new LinkedHashMap<>();
        inner.put("application", new LinkedHashMap<>());
        inner.put("deployment", new LinkedHashMap<>());
        map.put("n1", inner);
        doNothing().when(scdfIntegrationService).deployStream(eq("pid"), any());
        when(pipelineRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        pipelineService.deployStreams(pe, map);
        verify(scdfIntegrationService, times(1)).deployStream(eq("pid"), any());
        verify(pipelineRepository, times(1)).save(any(PipelineEntity.class));
    }
    @Test
    void testPublishPipeline_Success_MinimalNodes() {
        PipelineEntity pe = new PipelineEntity();
        pe.setPipelineId("pid-1");
        pe.setPipelineName("streamName");
        pe.setConnectionId("conn-1");
        pe.setPipelineStatus(ConnectionStatusEnum.SAVED.getValue());
        List<Map<String, Object>> nodes = new ArrayList<>();
        nodes.add(Map.of(Constants.NODE_IDS, "n1", Constants.NAME, Constants.PRE_CONFIGURED));
        nodes.add(Map.of(Constants.NODE_IDS, "n2", Constants.NAME, Constants.NORMALIZATION));
        nodes.add(Map.of(Constants.NODE_IDS, "n3", Constants.NAME, Constants.WAREHOUSE));
        nodes.add(Map.of(Constants.NODE_IDS, "n4", Constants.NAME, Constants.DATA_MAPPER));
        nodes.add(Map.of(Constants.NODE_IDS, "n5", Constants.NAME, Constants.CLASSICFICATION));
        nodes.add(Map.of(Constants.NODE_IDS, "n6", Constants.NAME, Constants.DATA_SCRIPT));
        pe.setNodes(nodes);
        pe.setLinks(List.of(Map.of(Constants.FROM, "X", Constants.TO, "newW")));

        when(pipelineRepository.findByPipelineId("pid-1")).thenReturn(pe);
        when(scdfIntegrationService.createStream(eq("pid-1"), any(), anyString(), eq(false))).thenReturn(true);

        when(customApplicationInfoRepository.findByApplicationName(ApplicationNameEnum.SOURCE_ELASTIC.getValue()))
                .thenReturn(buildAppInfo("src-app"));
        when(customApplicationInfoRepository.findByApplicationName(ApplicationNameEnum.NORMALIZATION.getValue()))
                .thenReturn(buildAppInfo("norm-app"));
        when(customApplicationInfoRepository.findByApplicationName(ApplicationNameEnum.SINK_ELASTIC.getValue()))
                .thenReturn(buildAppInfo("sink-app"));
        when(customApplicationInfoRepository.findByApplicationName(ApplicationNameEnum.DATA_MAPPER.getValue()))
                .thenReturn(buildAppInfo("mapper-app"));
        when(customApplicationInfoRepository.findByApplicationName(ApplicationNameEnum.CLASSICFICATION.getValue()))
        		.thenReturn(buildAppInfo("classification-app"));
        when(customApplicationInfoRepository.findByApplicationName(ApplicationNameEnum.SCRIPT_PROCESSOR.getValue()))
        		.thenReturn(buildAppInfo("script-app"));

        when(pipelineRepository.save(any(PipelineEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        ResponseDTO resp = pipelineService.publishPipeline("pid-1");
        assertTrue(resp.isSuccess());
        verify(scdfIntegrationService, times(1)).createStream(eq("pid-1"), any(), anyString(), eq(false));
        verify(pipelineRepository, times(1)).save(any(PipelineEntity.class));
    }

    private CustomApplicationInfoEntity buildAppInfo(String registered) {
        CustomApplicationInfoEntity e = new CustomApplicationInfoEntity();
        e.setRegisteredApplicationName(registered);
        e.setApplicationName(registered);
        return e;
    }

    @Test
    void testPublishPipeline_PipelineNotFound_throws() {
        when(pipelineRepository.findByPipelineId("missing")).thenReturn(null);
        CatsCustomException ex = assertThrows(CatsCustomException.class, () -> pipelineService.publishPipeline("missing"));
        assertEquals(HttpStatus.BAD_REQUEST.toString(), ex.getErrorCode());
    }
    
    @Test
    void testPublishPipeline_AlreadyNotStarted_ReturnsEarly() {
        PipelineEntity pe = new PipelineEntity();
        pe.setPipelineId("pid");
        pe.setPipelineStatus(ConnectionStatusEnum.NOT_STARTED.getValue());

        when(pipelineRepository.findByPipelineId("pid")).thenReturn(pe);

        ResponseDTO resp = pipelineService.publishPipeline("pid");

        assertFalse(resp.isSuccess());
        assertEquals("pipeline already in NOT STARTED stage", resp.getData());
    }
    
    @Test
    void testPublishPipeline_StatusNotSaved_Throws() {
        PipelineEntity pe = new PipelineEntity();
        pe.setPipelineStatus("RUNNING"); // invalid

        when(pipelineRepository.findByPipelineId("pid")).thenReturn(pe);

        CatsCustomException ex = assertThrows(
                CatsCustomException.class,
                () -> pipelineService.publishPipeline("pid")
        );

        assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
    }

    @Test
    void testPublishPipeline_ProcessorNode_NoParsingEntity() {

        PipelineEntity pe = new PipelineEntity();
        pe.setPipelineId("p1");
        pe.setPipelineStatus(ConnectionStatusEnum.SAVED.getValue());
        pe.setPipelineName("stream");
        pe.setConnectionId("c1");

        Map<String,Object> processor = new HashMap<>();
        processor.put(Constants.NODE_IDS, "n1");
        processor.put(Constants.NAME, Constants.PROCESSOR);
        pe.setNodes(List.of(processor));

        NodeConfigurationDataEntity nc = new NodeConfigurationDataEntity();
        ParsingEntity parsingEntity = new ParsingEntity();
        Parser parser = new Parser();
        parser.setGrokPattern("sfdv");
        parsingEntity.setParser(parser);
        nc.setParsingEntity(parsingEntity);
        when(nodeConfigurationRepo.findByNodeId("n1")).thenReturn(Optional.of(nc));

        when(customApplicationInfoRepository.findByApplicationName(ApplicationNameEnum.PROCESSOR.getValue()))
                .thenReturn(buildAppInfo("proc-app"));

        when(scdfIntegrationService.createStream(any(), any(), any(), eq(false))).thenReturn(true);

        when(pipelineRepository.findByPipelineId("p1")).thenReturn(pe);
        when(pipelineRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ResponseDTO res = pipelineService.publishPipeline("p1");

        assertTrue(res.isSuccess());
    }
    
    @Test
    void testPublishPipeline_ProcessorNode_ParsingEntity_NonJsonPattern() {
        PipelineEntity pe = new PipelineEntity();
        pe.setPipelineId("p1");
        pe.setPipelineStatus(ConnectionStatusEnum.SAVED.getValue());
        pe.setPipelineName("stream");
        pe.setConnectionId("c1");

        Map<String, Object> processor = new HashMap<>();
        processor.put(Constants.NODE_IDS, "n1");
        processor.put(Constants.NAME, Constants.PROCESSOR);

        pe.setNodes(List.of(processor));

        ParsingEntity parsingEntity = new ParsingEntity();
        Parser parserEntity = new Parser();
        parserEntity.setGrokPattern("NON_JSON_PATTERN");
        parsingEntity.setParser(parserEntity);

        NodeConfigurationDataEntity nc = new NodeConfigurationDataEntity();
        nc.setParsingEntity(parsingEntity);

        when(nodeConfigurationRepo.findByNodeId("n1")).thenReturn(Optional.of(nc));

        when(customApplicationInfoRepository.findByApplicationName(ApplicationNameEnum.PROCESSOR.getValue()))
                .thenReturn(buildAppInfo("proc-app"));

        when(scdfIntegrationService.createStream(any(), any(), any(), eq(false)))
                .thenReturn(true);

        when(pipelineRepository.findByPipelineId("p1")).thenReturn(pe);
        when(pipelineRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ResponseDTO res = pipelineService.publishPipeline("p1");

        assertTrue(res.isSuccess());
    }


    @Test
    void testPublishPipeline_ProcessorNode_JSONParser() {

        PipelineEntity pe = new PipelineEntity();
        pe.setPipelineId("p2");
        pe.setPipelineStatus(ConnectionStatusEnum.SAVED.getValue());
        pe.setPipelineName("stream");
        pe.setConnectionId("c1");

        Map<String,Object> processor = new HashMap<>();
        processor.put(Constants.NODE_IDS, "n1");
        processor.put(Constants.NAME, Constants.PROCESSOR);

        pe.setNodes(List.of(processor));

        ParsingEntity parsing = new ParsingEntity();
        Parser parser = new Parser();
        parser.setGrokPattern("##JSON_PARSER##");
        parsing.setParser(parser);

        NodeConfigurationDataEntity nc = new NodeConfigurationDataEntity();
        nc.setParsingEntity(parsing);

        when(nodeConfigurationRepo.findByNodeId("n1")).thenReturn(Optional.of(nc));
        when(customApplicationInfoRepository.findByApplicationName(ApplicationNameEnum.JSON_PROCESSOR.getValue()))
                .thenReturn(buildAppInfo("json-proc-app"));

        when(scdfIntegrationService.createStream(any(), any(), any(), eq(false))).thenReturn(true);
        when(pipelineRepository.findByPipelineId("p2")).thenReturn(pe);
        when(pipelineRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ResponseDTO res = pipelineService.publishPipeline("p2");

        assertTrue(res.isSuccess());
    }

    @Test
    void testPublishPipeline_CreateStreamReturnsFalse() {
        PipelineEntity pe = new PipelineEntity();
        pe.setPipelineId("p3");
        pe.setPipelineStatus(ConnectionStatusEnum.SAVED.getValue());
        pe.setPipelineName("stream");
        pe.setConnectionId("c1");
        pe.setNodes(List.of(Map.of(Constants.NODE_IDS, "x1", Constants.NAME, Constants.WAREHOUSE)));

        when(pipelineRepository.findByPipelineId("p3")).thenReturn(pe);

        when(customApplicationInfoRepository.findByApplicationName(ApplicationNameEnum.SINK_ELASTIC.getValue()))
                .thenReturn(buildAppInfo("sink-app"));

        when(scdfIntegrationService.createStream(any(), any(), any(), eq(false))).thenReturn(false);

        ResponseDTO res = pipelineService.publishPipeline("p3");

        assertFalse(res.isSuccess());
    }

    @Test
    void testPublishPipeline_CreateStreamThrows() {

        PipelineEntity pe = new PipelineEntity();
        pe.setPipelineId("p4");
        pe.setPipelineStatus(ConnectionStatusEnum.SAVED.getValue());
        pe.setPipelineName("s");
        pe.setConnectionId("c");
        pe.setNodes(List.of(Map.of(Constants.NODE_IDS, "n1", Constants.NAME, Constants.WAREHOUSE)));

        when(pipelineRepository.findByPipelineId("p4")).thenReturn(pe);

        when(customApplicationInfoRepository.findByApplicationName(ApplicationNameEnum.SINK_ELASTIC.getValue()))
                .thenReturn(buildAppInfo("sink-app"));

        when(scdfIntegrationService.createStream(any(), any(), any(), eq(false)))
                .thenThrow(new RuntimeException("boom"));

        CatsCustomException ex = assertThrows(
                CatsCustomException.class,
                () -> pipelineService.publishPipeline("p4")
        );

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.toString(), ex.getErrorCode());
    }

    
    


    @Test
    void testGetRegisteredApplicationNameByApplicationType() {
        CustomApplicationInfoEntity e = new CustomApplicationInfoEntity();
        e.setRegisteredApplicationName("reg-name");
        when(customApplicationInfoRepository.findByApplicationName(ApplicationNameEnum.NORMALIZATION.getValue())).thenReturn(e);
        String out = pipelineService.getRegisteredApplicationNameByApplicationType(ApplicationNameEnum.NORMALIZATION);
        assertEquals("reg-name", out);
    }

    @Test
    void testGetDataSourceConfigOverview_ReturnsSourceProps() {
        PipelineEntity pe = new PipelineEntity();
        pe.setPipelineId("p");
        Map<String, Object> props = new HashMap<>();
        Map<String, Object> property = new HashMap<>(); property.put("k", "v");
        Map<String, Object> custom = new HashMap<>(); custom.put(Constants.PROPERTY, property);
        Map<String, Object> sourceNode = new HashMap<>();
        sourceNode.put(Constants.CUSTOM_NODE_PROPERTIES, custom);
        sourceNode.put(Constants.TYPE, Constants.SOURCE_NODE);
        pe.setNodes(List.of(sourceNode));
        pe.setLinks(List.of(Map.of(Constants.FROM, "X", Constants.TO, "newW")));
        when(pipelineRepository.findByPipelineId("p")).thenReturn(pe);
        ResponseDTO resp = pipelineService.getDataSourceConfigOverview("p");
        assertTrue(resp.isSuccess());
        assertEquals(property, resp.getData());
    }

    @Test
    void testGetWarehouseOverview_ReturnsDestinationInfo() {
        PipelineEntity pe = new PipelineEntity();
        Map<String, Object> selectedInfo = Map.of("alias", "IDX");
        Map<String, Object> custom = Map.of(Constants.SELECTED_ITEM_INFO, selectedInfo);
        Map<String, Object> wh = new HashMap<>();
        wh.put(Constants.CUSTOM_NODE_PROPERTIES, custom);
        wh.put(Constants.TYPE, Constants.DESTINATION);
        pe.setNodes(List.of(wh));
        when(pipelineRepository.findByPipelineId("p")).thenReturn(pe);
        ResponseDTO resp = pipelineService.getWarehouseOverview("p");
        assertTrue(resp.isSuccess());
        assertEquals(selectedInfo, resp.getData());
    }

    @Test
    void testGetStagesAndStandards() {
        ResponseDTO stages = pipelineService.getStages();
        assertTrue(stages.isSuccess());
        @SuppressWarnings("unchecked") List<DropDownDataResponseDTO> s = (List<DropDownDataResponseDTO>) stages.getData();
        assertEquals(StageEnum.values().length, s.size());

        ResponseDTO standards = pipelineService.getStandards();
        assertTrue(standards.isSuccess());
        @SuppressWarnings("unchecked") List<DropDownDataResponseDTO> st = (List<DropDownDataResponseDTO>) standards.getData();
        assertEquals(StandardEnum.values().length, st.size());
    }

    @Test
    void testCurrentPipeline_PrefersLiveLiveOrLatest() {
        String group = "g";
        PipelineEntity p1 = new PipelineEntity(); p1.setGroupId(group); p1.setPipelineId("p1"); p1.setStage(ConnectionStatusEnum.LIVE.getValue()); p1.setPipelineStatus(ConnectionStatusEnum.LIVE.getValue()); p1.setUpdatedDate(1);
        PipelineEntity p2 = new PipelineEntity(); p2.setGroupId(group); p2.setPipelineId("p2"); p2.setStage(ConnectionStatusEnum.SAVED.getValue()); p2.setPipelineStatus(ConnectionStatusEnum.SAVED.getValue()); p2.setUpdatedDate(2); p2.setReferenceId("parent");
        when(pipelineRepository.findAllByGroupId(group)).thenReturn(List.of(p1, p2));
        when(pipelineRepository.saveAll(any())).thenAnswer(inv -> inv.getArgument(0));
        when(pipelineRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        String selected = pipelineService.currentPipeline(group);
        assertEquals("p1", selected);
    }

    @Test
    void testCreateVersion_Increments() {
        assertEquals("2.0.0", pipelineService.createVersion("1.0.0", StandardEnum.MAJOR.getValue()));
        assertEquals("1.1.0", pipelineService.createVersion("1.0.0", StandardEnum.MINOR.getValue()));
        assertEquals("1.0.1", pipelineService.createVersion("1.0.0", StandardEnum.PATCH.getValue()));
    }

    @Test
    void testDeletePipelineNode_MinimalHappyPath() {
        String pid = "pid"; String nodeId = "n1"; String nextId = "n2";
        PipelineEntity pe = new PipelineEntity(); pe.setPipelineId(pid);
        Map<String,Object> n1 = new HashMap<>(); n1.put(Constants.NODE_IDS, nodeId);
        Map<String,Object> n2 = new HashMap<>(); n2.put(Constants.NODE_IDS, nextId);
        pe.setNodes(new ArrayList<>(List.of(n1, n2)));
        Map<String,Object> link = new HashMap<>(); link.put(Constants.FROM, nodeId); link.put(Constants.TO, nextId); link.put(Constants.TO_HANDLER_ID, "to-"+nodeId);
        pe.setLinks(new ArrayList<>(List.of(link)));
        when(pipelineRepository.findByPipelineId(pid)).thenReturn(pe);
        NodeConfigurationDataEntity cfg = new NodeConfigurationDataEntity(); cfg.setPreviousNodeId("prev");
        when(nodeConfigurationRepo.findByNodeId(nodeId)).thenReturn(Optional.of(cfg));
        when(nodeConfigurationRepo.findByNodeId(nextId)).thenReturn(Optional.of(new NodeConfigurationDataEntity()));
        ResponseDTO resp = pipelineService.deletePipelineNode(pid, nodeId);
        assertTrue(resp.isSuccess());
        verify(pipelineRepository, times(2)).save(any());
    }

    @Test
    void testStopCustomPipeline_Success() {
        PipelineEntity pe = new PipelineEntity(); pe.setPipelineId("pid");
        when(pipelineRepository.findByPipelineId("pid")).thenReturn(pe);
        ResponseDTO resp = pipelineService.stopCustomPipeline("pid");
        assertTrue(resp.isSuccess());
        verify(scdfIntegrationService, times(1)).unDeployStream("pid");
        verify(pipelineRepository, times(1)).save(any(PipelineEntity.class));
    }
    @Test
    public void testIsUniquePipelineNameFailure() {
        String pipelineName = "123";
        when(pipelineRepository.existsByPipelineNameAllIgnoreCase(pipelineName)).thenReturn(false);
        boolean expectedResponse = true;
        boolean actualResponse = pipelineService.isUniquePipelineName(pipelineName);
        assertEquals(expectedResponse, actualResponse);
        verify(pipelineRepository, times(1)).existsByPipelineNameAllIgnoreCase(pipelineName);
    }

    @Test
    public void testGetAllParsingLogicType() {
        List<ParsingLogicTypeEntiy> parsingLogicTypes = new ArrayList<>();
        ParsingLogicTypeEntiy data1 = new ParsingLogicTypeEntiy();
        data1.setId("123");
        data1.setName("ABC");
        parsingLogicTypes.add(data1);
        when(parsingLogicTypeRepository.findAll()).thenReturn(parsingLogicTypes);
        List<ParsingLogicTypeDTO> expectedResponse = new ArrayList<>();
        ParsingLogicTypeDTO dto1 = new ParsingLogicTypeDTO();
        dto1.setId("123");
        dto1.setName("ABC");
        expectedResponse.add(dto1);
        when(mapper.map(data1, ParsingLogicTypeDTO.class)).thenReturn(dto1);
        List<ParsingLogicTypeDTO> actualResponse = pipelineService.getAllParsingLogicType();
        assertNotNull(actualResponse);
        assertEquals(expectedResponse.size(), actualResponse.size());
        assertEquals(expectedResponse.get(0).getId(), actualResponse.get(0).getId());
        assertEquals(expectedResponse.get(0).getName(), actualResponse.get(0).getName());
        verify(parsingLogicTypeRepository, times(1)).findAll();
        verify(mapper, times(1)).map(data1, ParsingLogicTypeDTO.class);
    }

    @Test
    public void testStopPipeline() {
        String pipelineId = "pip_123";
        String connectionId = "con_456";
        String streamName = "stream_789";
        when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(pipelineEntity);
        when(pipelineEntity.getConnectionId()).thenReturn(connectionId);
        when(streamRepository.findAllByConnectionId(connectionId)).thenReturn(Collections.singletonList(streamInfoEntity));
        when(streamInfoEntity.getStreamName()).thenReturn(streamName);
        doNothing().when(scdfIntegrationService).unDeployStream(streamName);
        ConnectionMasterStatus pausedStatus = mock(ConnectionMasterStatus.class);
        when(pipelineRepository.save(pipelineEntity)).thenReturn(pipelineEntity);
        ResponseDTO response = pipelineService.stopPipeline(pipelineId);
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertNotNull(response.getData());
    }

    @Test
    public void testStopPipeline_PipelineIsNull() {
        String pipelineId = "invalid-pipeline-id";
        when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(null);
        CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
            pipelineService.stopPipeline(pipelineId);
        });
        assertEquals(HttpStatus.NOT_FOUND.toString(), exception.getErrorCode());
        assertEquals("object.not.null", exception.getErrorMsg());
    }

    @Test
    public void testStopPipeline_ConnectionIdIsNullOrEmpty() {
        String pipelineId = "valid-pipeline-id";
        PipelineEntity pipeline = mock(PipelineEntity.class);
        when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(pipeline);
        when(pipeline.getConnectionId()).thenReturn(null);
        CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
            pipelineService.stopPipeline(pipelineId);
        });
        assertEquals(HttpStatus.NOT_FOUND.toString(), exception.getErrorCode());
        assertEquals("object.not.null", exception.getErrorMsg());
    }

    @Test
    public void testStopPipeline_StreamInfoListIsNullOrEmpty() {
        String pipelineId = "valid-pipeline-id";
        String connectionId = "valid-connection-id";
        PipelineEntity pipeline = mock(PipelineEntity.class);
        when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(pipeline);
        when(pipeline.getConnectionId()).thenReturn(connectionId);
        when(streamRepository.findAllByConnectionId(connectionId)).thenReturn(null);
        CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
            pipelineService.stopPipeline(pipelineId);
        });
        assertEquals(HttpStatus.NOT_FOUND.toString(), exception.getErrorCode());
        assertEquals("object.not.null", exception.getErrorMsg());
    }

    @Test
    public void testStopPipeline_StreamNameIsNullOrEmpty() {
        String pipelineId = "valid-pipeline-id";
        String connectionId = "valid-connection-id";
        String streamName = null;
        PipelineEntity pipeline = mock(PipelineEntity.class);
        when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(pipeline);
        when(pipeline.getConnectionId()).thenReturn(connectionId);
        StreamInfoEntity streamInfo = mock(StreamInfoEntity.class);
        when(streamInfo.getStreamName()).thenReturn(streamName);
        List<StreamInfoEntity> streamInfoList = new ArrayList<>();
        streamInfoList.add(streamInfo);
        when(streamRepository.findAllByConnectionId(connectionId)).thenReturn(streamInfoList);
        CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
            pipelineService.stopPipeline(pipelineId);
        });
        assertEquals(HttpStatus.NOT_FOUND.toString(), exception.getErrorCode());
        assertEquals("object.not.null", exception.getErrorMsg());
    }

//    @Test
//    public void testGetPipelineById() {
//        String pipelineId = "pipeline_123";
//        PipelineEntity pipelineEntity = new PipelineEntity();
//        pipelineEntity.setId("123");
//        pipelineEntity.setPipelineId(pipelineId);
//        pipelineEntity.setPipelineName("Test Pipeline");
//        pipelineEntity.setNodes(Collections.emptyList());
//        ConnectionMasterStatus pipelineStatus = new ConnectionMasterStatus();
//        pipelineStatus.setName("Active");
//        pipelineStatus.setIcon("active-icon.png");
//        pipelineEntity.setPipelineStatus("");
//        when(pipelineRepository.findById(pipelineId)).thenReturn(Optional.of(pipelineEntity));
//        ResponseDTO response = pipelineService.getPipelineById(pipelineId);
//        assertNotNull(response);
//        assertTrue(response.isSuccess());
//        assertNotNull(response.getData());
//        PipelineByIdDTO pipelineResponse = (PipelineByIdDTO) response.getData();
//        assertEquals("123", pipelineResponse.getId());
//        assertEquals("pipeline_123", pipelineResponse.getPipelineId());
//        assertEquals("Test Pipeline", pipelineResponse.getPipelineName());
//        assertEquals("Active", pipelineResponse.getStatus().getName());
//        assertEquals("active-icon.png", pipelineResponse.getStatus().getIcon());
//        assertEquals("NA", pipelineResponse.getOwners());
//        assertEquals("NA", pipelineResponse.getCollaborators());
//        verify(pipelineRepository, times(1)).findById(pipelineId);
//    }

    @Test
    public void testGetPipelineById_NotFound() {
        String pipelineId = "non_existent_pipeline_id";
        when(pipelineRepository.findById(pipelineId)).thenReturn(Optional.empty());
        CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
            pipelineServicev2.getPipelineById(pipelineId);
        });
        assertEquals(HttpStatus.NOT_FOUND.toString(), exception.getErrorCode());
        assertEquals("pipeline.does.not.exist", exception.getErrorMsg());
        assertTrue(exception.getCause() instanceof IllegalArgumentException);
        assertEquals(Constants.PIPELINE_NOT_FOUND, ((IllegalArgumentException) exception.getCause()).getMessage());
        verify(pipelineRepository, times(1)).findById(pipelineId);
    }

//    @Test
//    public void testGetPipelines() {
//        PipelineFilterDTO filterDTO = new PipelineFilterDTO();
//        filterDTO.setPipelineId("pipeline_123");
//        filterDTO.setStatus("Active");
//        int pageNumber = 0;
//        int pageSize = 10;
//        String pipelineName = "Test Pipeline";
//        PipelineEntity pipelineEntity = new PipelineEntity();
//        pipelineEntity.setId("123");
//        pipelineEntity.setPipelineId("pipeline_123");
//        pipelineEntity.setPipelineName("Test Pipeline");
//        ConnectionMasterStatus pipelineStatus = new ConnectionMasterStatus();
//        pipelineStatus.setName("Active");
//        pipelineStatus.setIcon("active-icon.png");
//        pipelineEntity.setPipelineStatus(pipelineStatus);
//        List<PipelineEntity> pipelineEntities = Collections.singletonList(pipelineEntity);
//        lenient().when(mongoTemplate.aggregate(any(Aggregation.class), eq(PipelineEntity.class), eq(PipelineEntity.class))).thenReturn(mock(AggregationResults.class));
//        lenient().when(mongoTemplate.aggregate(any(Aggregation.class), eq(PipelineEntity.class), eq(Map.class))).thenReturn(mock(AggregationResults.class));
//        ResponseDTO response = pipelineService.getPipelines(filterDTO, pageNumber, pageSize, pipelineName);
//        assertNotNull(response);
//        assertTrue(response.isSuccess());
//        assertNotNull(response.getData());
//        Map<String, Object> finalPipelineData = (Map<String, Object>) response.getData();
//        assertNotNull(finalPipelineData.get("pipelines"));
//        assertNotNull(finalPipelineData.get(Constants.TOTAL_PAGES));
//        assertNotNull(finalPipelineData.get(Constants.TOTAL_COUNT));
//        verify(mongoTemplate, atLeastOnce()).aggregate(any(Aggregation.class), eq(PipelineEntity.class), eq(PipelineEntity.class));
//    }

//    @Test
//    public void testGetPipelinesWithFilters() {
//        PipelineFilterDTO pipelineFilterDTO = new PipelineFilterDTO();
//        pipelineFilterDTO.setPipelineId("pipeline_123");
//        pipelineFilterDTO.setStatus("Active");
//        pipelineFilterDTO.setCreatedDate("2023-01-01");
//        pipelineFilterDTO.setUpdatedDate("2023-01-02");
//        pipelineFilterDTO.setOwners("1");
//        pipelineFilterDTO.setCollaborators("2");
//
//        int pageNumber = 0;
//        int pageSize = 10;
//        PipelineEntity pipelineEntity = new PipelineEntity();
//        pipelineEntity.setId("123");
//        pipelineEntity.setPipelineId("pipeline_123");
//        pipelineEntity.setPipelineName("Test Pipeline");
//        ConnectionMasterStatus pipelineStatus = new ConnectionMasterStatus();
//        pipelineStatus.setName("Active");
//        pipelineStatus.setIcon("active-icon.png");
//        pipelineEntity.setPipelineStatus(pipelineStatus);
//        List<PipelineEntity> pipelineEntities = Collections.singletonList(pipelineEntity);
//        AggregationResults<PipelineEntity> aggregationResults = mock(AggregationResults.class);
//        when(aggregationResults.getMappedResults()).thenReturn(pipelineEntities);
//        lenient().when(mongoTemplate.aggregate(any(Aggregation.class), eq(PipelineEntity.class), eq(PipelineEntity.class)))
//                .thenReturn(aggregationResults);
//        lenient().when(mongoTemplate.aggregate(any(Aggregation.class), eq(PipelineEntity.class), eq(Map.class)))
//                .thenReturn(mock(AggregationResults.class));
//        ResponseDTO response = pipelineService.getPipelines(pipelineFilterDTO, pageNumber, pageSize, null);
//        assertNotNull(response);
//        assertTrue(response.isSuccess());
//        assertNotNull(response.getData());
//        Map<String, Object> finalPipelineData = (Map<String, Object>) response.getData();
//        assertNotNull(finalPipelineData.get("pipelines"));
//        assertNotNull(finalPipelineData.get(Constants.TOTAL_PAGES));
//        assertNotNull(finalPipelineData.get(Constants.TOTAL_COUNT));
//        verify(mongoTemplate, atLeastOnce()).aggregate(any(Aggregation.class), eq(PipelineEntity.class), eq(PipelineEntity.class));
//
//    }

//        @Test
    public void testSavePipelineNewPipeline() {
        PipelineDTO pipelineDTO = new PipelineDTO();
        SourceConnector sourceConnector = new SourceConnector();
        sourceConnector.setConnectionName("connectionName");
        pipelineDTO.setPipelineName("Test Pipeline");
        pipelineDTO.setConnectionId("conn_123");
        pipelineDTO.setNodes(Collections.singletonList(Map.of("nodeKey", "nodeValue")));
        pipelineDTO.setLinks(List.of(Map.of(Constants.FROM, "X", Constants.TO, "newW")));
        ConnectionMasterStatus connectionMasterStatus = new ConnectionMasterStatus();
        connectionMasterStatus.setName("Draft");

        when(connectorMasterStatusRepository.findByName("Draft")).thenReturn(connectionMasterStatus);

        String pipeLineNamePrefix = "PIP_con_";
        when(sequenceGenerator.generateId(eq(Constants.ELASTIC_SEQUENCE), eq(Constants.PIPELINE_ID), eq(pipeLineNamePrefix), eq(true)))
                .thenReturn("PIPE_001");

        when(pipelineRepository.save(any(PipelineEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(sourceConnectorRepo.findByConnectionID(anyString())).thenReturn(sourceConnector);

        ResponseDTO response = pipelineService.savePipeline(pipelineDTO, false);

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertNotNull(response.getData());
        Map<String, Object> responseData = (Map<String, Object>) response.getData();
        assertEquals("PIPE_001", responseData.get(Constants.PIPELINE_ID_CREATED));
        assertEquals("Pipeline Created Successfully!", responseData.get(Constants.MESSAGE_FOR_PIPELINE));

        verify(connectorMasterStatusRepository, times(1)).findByName("Draft");
        verify(sequenceGenerator, times(1)).generateId(eq(Constants.ELASTIC_SEQUENCE), eq(Constants.PIPELINE_ID), eq(pipeLineNamePrefix), eq(true));
        verify(pipelineRepository, times(1)).save(any(PipelineEntity.class));

    }

    @Test
    public void testSavePipeline_PipelineDTOIsNull() {
        PipelineDTO pipelineDTO = null;
        CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
            pipelineService.savePipeline(pipelineDTO, false);
        });
        assertEquals(HttpStatus.BAD_REQUEST.toString(), exception.getErrorCode());
        assertEquals("object.not.null", exception.getErrorMsg());
    }

//        @Test
    public void testSavePipeline_WithInvalidConnectionId() {
        PipelineDTO pipelineDTO = new PipelineDTO();
        pipelineDTO.setPipelineName("Test Pipeline");
        pipelineDTO.setConnectionId("invalid_conn_id");
        pipelineDTO.setNodes(Collections.singletonList(Map.of("nodeKey", "nodeValue")));
        pipelineDTO.setLinks(List.of(Map.of(Constants.FROM, "X", Constants.TO, "newW")));
        
        when(sourceConnectorRepo.findByConnectionID("invalid_conn_id")).thenReturn(null);

        CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
            pipelineService.savePipeline(pipelineDTO, false);
        });

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.toString(), exception.getErrorCode());
        assertEquals("error.fetching.source.connector", exception.getErrorMsg());
    }
    @Test
    void testSavePipeline_UpdatePipeline_Success() {
        PipelineDTO pipelineDTO = new PipelineDTO();
        pipelineDTO.setPipelineId("pipe-123");
        pipelineDTO.setPipelineName("New Pipeline");
        pipelineDTO.setConnectionId("conn-456");
        pipelineDTO.setNodes(List.of(Map.of("type", "source", "id", "node-1")));
        pipelineDTO.setLinks(new ArrayList<>());
        pipelineDTO.setUpdatedBy("user1");

        Map<String, Object> customProps = Map.of(
                "property", Map.of("index_name", "test_index")
        );
        Map<String, Object> node = new HashMap<>();
        node.put("type", "All Source");
        node.put("id", "node-1");
        node.put("custom_node_properties", customProps);
        pipelineDTO.setNodes(List.of(node));

        PipelineEntity existing = new PipelineEntity();
        existing.setPipelineId("pipe-123");
        existing.setVersion("v1");

        ConnectionMasterStatus connectionMasterStatus = new ConnectionMasterStatus();
        connectionMasterStatus.setName("Draft");
        connectionMasterStatus.setIcon("icon");
        connectionMasterStatus.setId("id");

        when(pipelineRepository.findByPipelineId("pipe-123")).thenReturn(existing);
//        when(connectorMasterStatusRepository.findByName("Draft")).thenReturn(connectionMasterStatus);
        when(nodeConfigurationRepo.findByNodeId("node-1")).thenReturn(Optional.empty());

        ResponseDTO response = pipelineService.savePipeline(pipelineDTO, false);

        assertTrue(response.isSuccess());
        assertEquals("pipe-123", ((Map<?, ?>) response.getData()).get(Constants.PIPELINE_ID_CREATED));
    }


    @Test
    void testSavePipeline_CreatePipeline_Success() {
        PipelineDTO pipelineDTO = new PipelineDTO();
        pipelineDTO.setPipelineId("pipe-123");
        pipelineDTO.setPipelineName("New Pipeline");
        pipelineDTO.setConnectionId("conn-456");
        pipelineDTO.setNodes(List.of(Map.of("type", "source", "id", "node-1")));
        pipelineDTO.setLinks(new ArrayList<>());
        pipelineDTO.setUpdatedBy("user1");

        Map<String, Object> customProps = Map.of(
                "property", Map.of("index_name", "test_index")
        );
        Map<String, Object> node = new HashMap<>();
        node.put("type", "All Source");
        node.put("id", "node-1");
        node.put("custom_node_properties", customProps);
        pipelineDTO.setNodes(List.of(node));

        ConnectionMasterStatus connectionMasterStatus = new ConnectionMasterStatus();
        connectionMasterStatus.setName("Draft");
        connectionMasterStatus.setIcon("icon");
        connectionMasterStatus.setId("id");
        SourceConnector connector = new SourceConnector();
        connector.setConnectionName("connection_name");
        when(sourceConnectorRepo.findByConnectionID(pipelineDTO.getConnectionId())).thenReturn(connector);
//        when(connectorMasterStatusRepository.findByName("Draft")).thenReturn(connectionMasterStatus);
        when(nodeConfigurationRepo.findByNodeId("node-1")).thenReturn(Optional.empty());

        ResponseDTO response = pipelineService.savePipeline(pipelineDTO, false);

        assertTrue(response.isSuccess());
    }



//        @Test
    public void testSavePipeline_WithExistingPipelineId() {
        String existingPipelineId = "pipeline_123";
        PipelineDTO pipelineDTO = new PipelineDTO();
        pipelineDTO.setPipelineId(existingPipelineId);
        pipelineDTO.setPipelineName("Updated Pipeline");
        pipelineDTO.setConnectionId("conn_123");
        pipelineDTO.setNodes(Collections.singletonList(Map.of("nodeKey", "nodeValue")));

        ConnectionMasterStatus connectionMasterStatus = new ConnectionMasterStatus();
        connectionMasterStatus.setName("Draft");

        PipelineEntity existingPipeline = new PipelineEntity();
        existingPipeline.setPipelineId(existingPipelineId);
        existingPipeline.setPipelineName("Old Pipeline");
        existingPipeline.setNodes(new ArrayList<>());

        when(connectorMasterStatusRepository.findByName("Draft")).thenReturn(connectionMasterStatus);
        when(pipelineRepository.existsByPipelineId(existingPipelineId)).thenReturn(true);
        when(pipelineRepository.findByPipelineId(existingPipelineId)).thenReturn(existingPipeline);
        when(pipelineRepository.save(any(PipelineEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ResponseDTO response = pipelineService.savePipeline(pipelineDTO, false);

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertNotNull(response.getData());
        Map<String, Object> responseData = (Map<String, Object>) response.getData();
        assertEquals(existingPipelineId, responseData.get(Constants.PIPELINE_ID_CREATED));
        assertEquals("Pipeline Updated Successfully!", responseData.get(Constants.MESSAGE_FOR_PIPELINE));
        verify(pipelineRepository, times(1)).save(any(PipelineEntity.class));
    }

//        @Test
    public void testSavePipeline_WithValidNodesAndSourceConnector() {
        PipelineDTO pipelineDTO = new PipelineDTO();
        pipelineDTO.setPipelineName("Test Pipeline");
        pipelineDTO.setConnectionId("conn_123");
        pipelineDTO.setNodes(Collections.singletonList(Map.of("nodeKey", "nodeValue")));

        SourceConnector sourceConnector = new SourceConnector();
        sourceConnector.setConnectionID("conn_123");
        sourceConnector.setConnectionName("Valid Connection Name");

        ConnectionMasterStatus connectionMasterStatus = new ConnectionMasterStatus();
        connectionMasterStatus.setName("Draft");

        when(connectorMasterStatusRepository.findByName("Draft")).thenReturn(connectionMasterStatus);
        when(sourceConnectorRepo.findByConnectionID("conn_123")).thenReturn(sourceConnector);
        when(sequenceGenerator.generateId(eq(Constants.ELASTIC_SEQUENCE), eq(Constants.PIPELINE_ID), anyString(), eq(true)))
                .thenReturn("PIPE_001");

        when(pipelineRepository.save(any(PipelineEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ResponseDTO response = pipelineService.savePipeline(pipelineDTO, false);

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertNotNull(response.getData());
        Map<String, Object> responseData = (Map<String, Object>) response.getData();
        assertEquals("PIPE_001", responseData.get(Constants.PIPELINE_ID_CREATED));
        assertEquals("Pipeline Created Successfully!", responseData.get(Constants.MESSAGE_FOR_PIPELINE));
        verify(pipelineRepository, times(1)).save(any(PipelineEntity.class));
    }

//        @Test
    public void testSavePipeline_WithEmptyNodes() {
        PipelineDTO pipelineDTO = new PipelineDTO();
        pipelineDTO.setPipelineName("Test Pipeline");
        pipelineDTO.setConnectionId("conn_123");
        pipelineDTO.setNodes(Collections.emptyList());

        SourceConnector sourceConnector = new SourceConnector();
        sourceConnector.setConnectionID("conn_123");
        sourceConnector.setConnectionName("Valid Connection Name");

        ConnectionMasterStatus connectionMasterStatus = new ConnectionMasterStatus();
        connectionMasterStatus.setName("Draft");

        when(connectorMasterStatusRepository.findByName("Draft")).thenReturn(connectionMasterStatus);
        when(sourceConnectorRepo.findByConnectionID("conn_123")).thenReturn(sourceConnector);
        when(sequenceGenerator.generateId(eq(Constants.ELASTIC_SEQUENCE), eq(Constants.PIPELINE_ID), anyString(), eq(true)))
                .thenReturn("PIPE_001");

        when(pipelineRepository.save(any(PipelineEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ResponseDTO response = pipelineService.savePipeline(pipelineDTO, false);

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertNotNull(response.getData());
        Map<String, Object> responseData = (Map<String, Object>) response.getData();
        assertEquals("PIPE_001", responseData.get(Constants.PIPELINE_ID_CREATED));
        assertEquals("Pipeline Created Successfully!", responseData.get(Constants.MESSAGE_FOR_PIPELINE));
    }

    @Test
    public void testSavePipeline_ThrowsExceptionOnGetIndexName() {
        PipelineDTO pipelineDTO = new PipelineDTO();
        pipelineDTO.setPipelineName("Test Pipeline");
        pipelineDTO.setConnectionId("conn_123");

        Map<String, Object> nodeData = new HashMap<>();
        nodeData.put(Constants.NODE_IDS, "nodeId");
        nodeData.put("type", "All Source");
        nodeData.put("custom_node_properties", new HashMap<>());  // Simulating missing "property" key
        pipelineDTO.setNodes(Collections.singletonList(nodeData));

        SourceConnector sourceConnector = new SourceConnector();
        sourceConnector.setConnectionID("conn_123");
        sourceConnector.setConnectionName("Valid Connection Name");

        ConnectionMasterStatus connectionMasterStatus = new ConnectionMasterStatus();
        connectionMasterStatus.setName("Draft");

//        when(connectorMasterStatusRepository.findByName("Draft")).thenReturn(connectionMasterStatus);
        when(sourceConnectorRepo.findByConnectionID("conn_123")).thenReturn(sourceConnector);

        CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
            pipelineService.savePipeline(pipelineDTO, false);
        });

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.toString(), exception.getErrorCode());
        assertEquals("custom.node.properties", exception.getErrorMsg());
    }

//    @Test
//    public void testGetLogPreviewMessages_Success() throws IOException {
//        String pipeLineId = "pipeline123";
//        String nodeId = "node123";
//        String bucketId = "bucket123";
//        int page = 0;
//        int size = 10;
//        NodeConfigurationDataEntity nodeConfigData = mock(NodeConfigurationDataEntity.class);
//        SourceConnectionEntity source = mock(SourceConnectionEntity.class);
//        BucketsEntity buckets = mock(BucketsEntity.class);
//        List<BucketsEntity.Bucket> bucketDetails = new ArrayList<>();
//        BucketsEntity.Bucket bucket = new BucketsEntity.Bucket();
//        bucket.setBucketId(bucketId);
//        bucket.setRawLogs(Arrays.asList("log1", "log2"));
//        bucketDetails.add(bucket);
//        when(nodeConfigurationRepo.findByNodeId(nodeId)).thenReturn(Optional.of(nodeConfigData));
//        when(nodeConfigData.getSourceConnectionEntity()).thenReturn(source);
//        when(source.getIndexName()).thenReturn("test_index");
//        when(nodeConfigData.getBucketsEntity()).thenReturn(buckets);
//        when(buckets.getBucketDetails()).thenReturn(bucketDetails);
//        SearchResponse searchResponse = mock(SearchResponse.class);
//        SearchHits searchHits = mock(SearchHits.class);
//        SearchHit[] searchHitArray = new SearchHit[2];
//        SearchHit hit1 = mock(SearchHit.class);
//        when(hit1.getSourceAsMap()).thenReturn(Map.of("log", "log1_data"));
//        SearchHit hit2 = mock(SearchHit.class);
//        when(hit2.getSourceAsMap()).thenReturn(Map.of("log", "log2_data"));
//        searchHitArray[0] = hit1;
//        searchHitArray[1] = hit2;
//        when(searchHits.getHits()).thenReturn(searchHitArray);
//        org.apache.lucene.search.TotalHits totalHits = mock(org.apache.lucene.search.TotalHits.class);
//        when(searchHits.getTotalHits()).thenReturn(totalHits);
//        when(searchResponse.getHits()).thenReturn(searchHits);
//        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(searchResponse);
//        ResponseDTO responseDTO = pipelineService.getLogPreviewMessages(pipeLineId, nodeId, bucketId, page, size);
//        assertNotNull(responseDTO);
//        assertTrue(responseDTO.isSuccess());
//        assertNotNull(responseDTO.getData());
//        assertTrue(((Map) responseDTO.getData()).containsKey(Constants.COUNT));
//        assertTrue(((Map) responseDTO.getData()).containsKey(Constants.LOG_PREVIEW_MSG));
//        verify(nodeConfigurationRepo, times(1)).findByNodeId(nodeId);
//        verify(restHighLevelClient, times(1)).search(any(SearchRequest.class), eq(RequestOptions.DEFAULT));
//
//        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT))).thenThrow(new CatsCustomException(new IllegalArgumentException(Constants.ERROR_FETCHING_LOGS), HttpStatus.INTERNAL_SERVER_ERROR.toString(), "error.fetching.logs"));
//        CatsCustomException exception =assertThrows(CatsCustomException.class, () -> {
//            pipelineService.getLogPreviewMessages(pipeLineId, nodeId, bucketId, page, size);
//        });
//        assertEquals("error.fetching.logs", exception.getErrorMsg());
//        assertEquals("java.lang.IllegalArgumentException: Error fetching logs", exception.getMessage());
//    }

//    @Test
//    public void testGetLogPreviewMessages_NodeNotFound() {
//
//        String nodeId = "FAILURE";
//        String pipeLineId = "pipeline-123";
//        String bucketId = "B123";
//        int page = 0;
//        int size = 10;
//        when(nodeConfigurationRepo.findByNodeId(nodeId)).thenReturn(Optional.empty());
//        CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
//            pipelineService.getLogPreviewMessages(pipeLineId, nodeId, bucketId, page, size);
//        });
//        assertNotNull(exception);
//        assertEquals(HttpStatus.BAD_REQUEST.toString(), exception.getErrorCode());
//        assertEquals("data.does.not.exist", exception.getErrorMsg());
//        assertTrue(exception.getMessage().contains(Constants.NODE_ID_NOT_EXIST));
//    }

//    @Test
//    public void testGetLogPreviewMessages_SourceNotAvailable() {
//        String nodeId = "123231";
//        String pipeLineId = "pipelineABC";
//        String bucketId = "B123";
//        int page = 0;
//        int size = 10;
//        NodeConfigurationDataEntity nodeConfigData = mock(NodeConfigurationDataEntity.class);
//        when(nodeConfigurationRepo.findByNodeId(nodeId)).thenReturn(Optional.of(nodeConfigData));
//        when(nodeConfigData.getSourceConnectionEntity()).thenReturn(null);
//        CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
//            pipelineService.getLogPreviewMessages(pipeLineId, nodeId, bucketId, page, size);
//        });
//        assertNotNull(exception);
//        assertEquals(HttpStatus.BAD_REQUEST.toString(), exception.getErrorCode());
//        assertEquals("data.does.not.exist", exception.getErrorMsg());
//        assertTrue(exception.getMessage().contains(Constants.SOURCE_NOT_AVAILABLE));
//    }

//    @Test
//    public void testGetLogPreviewMessages_BucketsNotAvailable() {
//        String nodeId = "123";
//        String pipeLineId = "P1213";
//        String bucketId = "B123";
//        int page = 0;
//        int size = 10;
//        NodeConfigurationDataEntity nodeConfigData = mock(NodeConfigurationDataEntity.class);
//        SourceConnectionEntity source = mock(SourceConnectionEntity.class);
//        when(nodeConfigurationRepo.findByNodeId(nodeId)).thenReturn(Optional.of(nodeConfigData));
//        when(nodeConfigData.getSourceConnectionEntity()).thenReturn(source);
//        when(nodeConfigData.getBucketsEntity()).thenReturn(null);
//        CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
//            pipelineService.getLogPreviewMessages(pipeLineId, nodeId, bucketId, page, size);
//        });
//        assertNotNull(exception);
//        assertEquals(HttpStatus.BAD_REQUEST.toString(), exception.getErrorCode());
//        assertEquals("data.does.not.exist", exception.getErrorMsg());
//        assertTrue(exception.getMessage().contains(Constants.BUCKETS_NOT_AVAILABLE));
//    }
//
//    @Test
//    public void testGetLogPreviewMessages_BucketsDetailsNull() {
//        String nodeId = "123";
//        String pipeLineId = "P123";
//        String bucketId = "B123";
//        int page = 0;
//        int size = 10;
//        NodeConfigurationDataEntity nodeConfigData = mock(NodeConfigurationDataEntity.class);
//        SourceConnectionEntity source = mock(SourceConnectionEntity.class);
//        BucketsEntity buckets = mock(BucketsEntity.class);
//        when(nodeConfigurationRepo.findByNodeId(nodeId)).thenReturn(Optional.of(nodeConfigData));
//        when(nodeConfigData.getSourceConnectionEntity()).thenReturn(source);
//        when(nodeConfigData.getBucketsEntity()).thenReturn(buckets);
//        when(buckets.getBucketDetails()).thenReturn(null);
//        CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
//            pipelineService.getLogPreviewMessages(pipeLineId, nodeId, bucketId, page, size);
//        });
//        assertNotNull(exception);
//        assertEquals(HttpStatus.BAD_REQUEST.toString(), exception.getErrorCode());
//        assertEquals("data.does.not.exist", exception.getErrorMsg());
//        assertTrue(exception.getMessage().contains(Constants.BUCKETS_NOT_AVAILABLE));
//    }

//    @Test
//    public void testGetLogPreviewMessages_BucketsDetailsEmpty() {
//        String nodeId = "123";
//        String pipeLineId = "P123";
//        String bucketId = "B123";
//        int page = 0;
//        int size = 10;
//        NodeConfigurationDataEntity nodeConfigData = mock(NodeConfigurationDataEntity.class);
//        SourceConnectionEntity source = mock(SourceConnectionEntity.class);
//        BucketsEntity buckets = mock(BucketsEntity.class);
//        when(nodeConfigurationRepo.findByNodeId(nodeId)).thenReturn(Optional.of(nodeConfigData));
//        when(nodeConfigData.getSourceConnectionEntity()).thenReturn(source);
//        when(nodeConfigData.getBucketsEntity()).thenReturn(buckets);
//        when(buckets.getBucketDetails()).thenReturn(new ArrayList<>());
//        CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
//            pipelineService.getLogPreviewMessages(pipeLineId, nodeId, bucketId, page, size);
//        });
//        assertNotNull(exception);
//        assertEquals(HttpStatus.BAD_REQUEST.toString(), exception.getErrorCode());
//        assertEquals("data.does.not.exist", exception.getErrorMsg());
//        assertTrue(exception.getMessage().contains(Constants.BUCKETS_NOT_AVAILABLE));
//    }

//    @Test
//    public void testGetLogPreviewMessages_BucketIdDoesNotMatch() {
//        String nodeId = "123";
//        String pipeLineId = "P123";
//        String nonMatchingBucketId = "000";
//        String validBucketId = "111";
//        int page = 0;
//        int size = 10;
//        NodeConfigurationDataEntity nodeConfigData = mock(NodeConfigurationDataEntity.class);
//        BucketsEntity buckets = mock(BucketsEntity.class);
//        SourceConnectionEntity source = mock(SourceConnectionEntity.class);
//        List<BucketsEntity.Bucket> bucketList = new ArrayList<>();
//        BucketsEntity.Bucket bucket = mock(BucketsEntity.Bucket.class);
//        when(bucket.getBucketId()).thenReturn(validBucketId);
//        bucketList.add(bucket);
//        when(nodeConfigurationRepo.findByNodeId(nodeId)).thenReturn(Optional.of(nodeConfigData));
//        when(nodeConfigData.getSourceConnectionEntity()).thenReturn(source);
//        when(nodeConfigData.getBucketsEntity()).thenReturn(buckets);
//        when(buckets.getBucketDetails()).thenReturn(bucketList);
//        ResponseDTO responseDTO = pipelineService.getLogPreviewMessages(pipeLineId, nodeId, nonMatchingBucketId, page, size);
//        assertNotNull(responseDTO);
//        assertTrue(responseDTO.isSuccess());
//        assertNotNull(responseDTO.getData());
//        assertFalse(((Map) responseDTO.getData()).containsKey(Constants.COUNT));
//        assertTrue(((Map) responseDTO.getData()).containsKey(Constants.LOG_PREVIEW_MSG));
//        verify(nodeConfigurationRepo, times(1)).findByNodeId(nodeId);
//    }
//
//    @Test
//    public void testGetParseAndUnparseLogsParseType() throws IOException {
//        String pipeLineId = "pipeline123";
//        String nodeId = "node123";
//        String type = Constants.PARSE;
//        String previousNodeId = "previousNode123";
//        int page = 0;
//        int size = 10;
//        NodeConfigurationDataEntity nodeConfigData = mock(NodeConfigurationDataEntity.class);
//        SourceConnectionEntity sourceConnection = mock(SourceConnectionEntity.class);
//        BucketsEntity buckets = mock(BucketsEntity.class);
//        List<BucketsEntity.Bucket> bucketDetails = new ArrayList<>();
//        BucketsEntity.Bucket bucket = new BucketsEntity.Bucket();
//        bucket.setParsedLogs(Arrays.asList(
//                Map.of("log", "parsedLog1"),
//                Map.of("log", "parsedLog2")
//        ));
//        bucketDetails.add(bucket);
//        when(nodeConfigurationRepo.findByNodeId(nodeId)).thenReturn(Optional.of(nodeConfigData));
//        when(nodeConfigData.getBucketsEntity()).thenReturn(buckets);
//        when(buckets.getBucketDetails()).thenReturn(bucketDetails);
//        ResponseDTO responseDTO = pipelineService.getParseAndUnparseLogs(pipeLineId, nodeId, type, previousNodeId, page, size);
//        assertNotNull(responseDTO);
//        assertTrue(responseDTO.isSuccess());
//        assertNotNull(responseDTO.getData());
//        assertTrue(((Map) responseDTO.getData()).containsKey("parsed_logs"));
//        assertTrue(((Map) responseDTO.getData()).containsKey(Constants.COUNT));
//        assertEquals(2, ((List) ((Map) responseDTO.getData()).get("parsed_logs")).size());
//        assertEquals(2, ((Map) responseDTO.getData()).get(Constants.COUNT));
//    }
//
//    @Test
//    public void testGetParseAndUnparseLogsUnparseType() throws IOException {
//        String pipeLineId = "pipeline123";
//        String nodeId = "node123";
//        String type = Constants.UNPARSE;
//        String previousNodeId = "previousNode123";
//        int page = 0;
//        int size = 10;
//        NodeConfigurationDataEntity nodeConfigData = mock(NodeConfigurationDataEntity.class);
//        SourceConnectionEntity sourceConnection = mock(SourceConnectionEntity.class);
//        BucketsEntity buckets = mock(BucketsEntity.class);
//        List<BucketsEntity.Bucket> bucketDetails = new ArrayList<>();
//        BucketsEntity.Bucket bucket = new BucketsEntity.Bucket();
//        bucket.setUnparsedLogs(Arrays.asList("log1", "log2"));
//        bucketDetails.add(bucket);
//        when(nodeConfigurationRepo.findByNodeId(nodeId)).thenReturn(Optional.of(nodeConfigData));
//        when(nodeConfigData.getBucketsEntity()).thenReturn(buckets);
//        when(nodeConfigData.getSourceConnectionEntity()).thenReturn(sourceConnection);
//        when(sourceConnection.getIndexName()).thenReturn("test_index");
//        when(buckets.getBucketDetails()).thenReturn(bucketDetails);
//        SearchResponse searchResponse = mock(SearchResponse.class);
//        SearchHits searchHits = mock(SearchHits.class);
//        SearchHit[] searchHitArray = new SearchHit[2];
//        SearchHit hit1 = mock(SearchHit.class);
//        when(hit1.getSourceAsMap()).thenReturn(Map.of("log", "log1_data"));
//        SearchHit hit2 = mock(SearchHit.class);
//        when(hit2.getSourceAsMap()).thenReturn(Map.of("log", "log2_data"));
//        searchHitArray[0] = hit1;
//        searchHitArray[1] = hit2;
//        when(searchHits.getHits()).thenReturn(searchHitArray);
//        org.apache.lucene.search.TotalHits totalHits = mock(org.apache.lucene.search.TotalHits.class);
//        when(searchHits.getTotalHits()).thenReturn(totalHits);
//        when(searchResponse.getHits()).thenReturn(searchHits);
//        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(searchResponse);
//        ResponseDTO responseDTO = pipelineService.getParseAndUnparseLogs(pipeLineId, nodeId, type, previousNodeId, page, size);
//        assertNotNull(responseDTO);
//        assertTrue(responseDTO.isSuccess());
//        assertNotNull(responseDTO.getData());
//        assertTrue(((Map) responseDTO.getData()).containsKey("unparsed_logs"));
//        assertTrue(((Map) responseDTO.getData()).containsKey(Constants.COUNT));
//        assertEquals(2, ((List) ((Map) responseDTO.getData()).get("unparsed_logs")).size());
//    }
//
//    @Test
//    public void testGetParseAndUnparseLogs_NodeNotFound() {
//        String pipeLineId = "pipeline_123";
//        String nodeId = "invalid-node-id";
//        String type = Constants.PARSE;
//        String previousNodeId = "previous-node-id";
//        int page = 0;
//        int size = 10;
//        when(nodeConfigurationRepo.findByNodeId(nodeId)).thenReturn(Optional.empty());
//        CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
//            pipelineService.getParseAndUnparseLogs(pipeLineId, nodeId, type, previousNodeId, page, size);
//        });
//        assertEquals(HttpStatus.BAD_REQUEST.toString(), exception.getErrorCode());
//        assertTrue(exception.getMessage().contains(Constants.NODE_IS_NULL));
//        assertFalse(exception.getMessage().contains("data.does.not.exist"));
//        verify(nodeConfigurationRepo, times(1)).findByNodeId(nodeId);
//    }


//    @Test
//    public void testPublishPipeline() {
//        String pipelineId = "123";
//        PipelineEntity pipelineEntity = new PipelineEntity();
//        pipelineEntity.setPipelineId(pipelineId);
//        pipelineEntity.setPipelineName("Test Pipeline");
//        pipelineEntity.setConnectionId("1234");
//        ConnectionMasterStatus connectionMasterStatus = new ConnectionMasterStatus();
//        connectionMasterStatus.setName("Draft");
//        pipelineEntity.setPipelineStatus(connectionMasterStatus);
//        pipelineEntity.setNodes(Arrays.asList(
//                Map.of(Constants.NODE_IDS, "node1", Constants.NAME, Constants.PROCESSOR),
//                Map.of(Constants.NODE_IDS, "node2", Constants.NAME, Constants.NORMALIZATION)
//        ));
//
//        when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(pipelineEntity);
//        when(scdfIntegrationService.createStream(any(), any(), any(), anyBoolean())).thenReturn(true);
//        when(customApplicationInfoRepository.findByApplicationName(anyString())).thenReturn(mock(CustomApplicationInfoEntity.class));
//        when(pipelineStreamInfoRepo.save(any(PipelineStreamInfo.class))).thenReturn(mock(PipelineStreamInfo.class));
//
//        ResponseDTO response = pipelineService.publishPipeline(pipelineId);
//        assertNotNull(response);
//        assertTrue(response.isSuccess());
//        assertEquals("Pipeline Published Sucessfully!", ((Map) response.getData()).get("message"));
//        verify(pipelineRepository, times(2)).findByPipelineId(pipelineId);
//        verify(scdfIntegrationService, times(1)).createStream(any(), any(), any(), anyBoolean());
//        verify(pipelineStreamInfoRepo, times(1)).save(any(PipelineStreamInfo.class));
//    }
//
//    @Test
//    public void testPublishPipeline_PipelineNotFound() {
//        String pipelineId = "non_existing_pipeline_id";
//        when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(null);
//        CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
//            pipelineService.publishPipeline(pipelineId);
//        });
//        assertEquals("pipeline.id.error", exception.getErrorMsg());
//        assertEquals(HttpStatus.BAD_REQUEST.toString(), exception.getErrorCode());
//    }
//
//    @Test
//    public void testPublishPipeline_ScdfStreamCreationFailed() {
//        String pipelineId = "12";
//        PipelineEntity pipelineEntity = new PipelineEntity();
//        pipelineEntity.setPipelineId(pipelineId);
//        pipelineEntity.setPipelineName("Test Pipeline");
//        pipelineEntity.setConnectionId("1234");
//        ConnectionMasterStatus connectionMasterStatus = new ConnectionMasterStatus();
//        connectionMasterStatus.setName("Draft");
//        pipelineEntity.setPipelineStatus(connectionMasterStatus);
//        pipelineEntity.setNodes(Arrays.asList(
//                Map.of(Constants.NODE_IDS, "node1", Constants.NAME, Constants.PROCESSOR),
//                Map.of(Constants.NODE_IDS, "node2", Constants.NAME, Constants.NORMALIZATION)
//        ));
//        when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(pipelineEntity);
//        when(scdfIntegrationService.createStream(any(), any(), any(), anyBoolean())).thenReturn(false);
//        CustomApplicationInfoEntity customApplicationInfoEntity = new CustomApplicationInfoEntity();
//        customApplicationInfoEntity.setRegisteredApplicationName("Test Application");
//        when(customApplicationInfoRepository.findByApplicationName(anyString())).thenReturn(customApplicationInfoEntity);
//        ResponseDTO response = pipelineService.publishPipeline(pipelineId);
//        assertNotNull(response);
//        assertFalse(response.isSuccess());
//        assertEquals("Pipeline Not Published!", ((Map) response.getData()).get("message"));
//    }
//
//    @Test
//    public void testPublishPipeline_NullPointerException() {
//        pipelineStreamInfoRepo = null;
//        pipelineService = new PipelineServiceImpl();
//
//        String pipelineId = "existing_pipeline_id";
//        PipelineEntity pipelineEntity = new PipelineEntity();
//        pipelineEntity.setPipelineId(pipelineId);
//        pipelineEntity.setPipelineName("Test Pipeline");
//        pipelineEntity.setConnectionId("test_connection_id");
//        pipelineEntity.setNodes(Arrays.asList(
//                Map.of(Constants.NODE_IDS, "node1", Constants.NAME, Constants.PROCESSOR)
//        ));
//        NullPointerException exception = assertThrows(NullPointerException.class, () -> {
//            pipelineService.publishPipeline(pipelineId);
//        });
//        assertNotNull(exception);
//    }
//
//    @Test
//    public void testPublishPipeline_WithAdditionalNodeNames() {
//        String pipelineId = "123";
//        PipelineEntity pipelineEntity = new PipelineEntity();
//        pipelineEntity.setPipelineId(pipelineId);
//        pipelineEntity.setPipelineName("Test Pipeline");
//        pipelineEntity.setConnectionId("1234");
//        ConnectionMasterStatus connectionMasterStatus = new ConnectionMasterStatus();
//        connectionMasterStatus.setName("Draft");
//        pipelineEntity.setPipelineStatus(connectionMasterStatus);
//        pipelineEntity.setNodes(Arrays.asList(
//                Map.of(Constants.NODE_IDS, "node1", Constants.NAME, Constants.PROCESSOR),
//                Map.of(Constants.NODE_IDS, "node2", Constants.NAME, Constants.NORMALIZATION),
//                Map.of(Constants.NODE_IDS, "node3", Constants.NAME, Constants.CLASSICFICATION),
//                Map.of(Constants.NODE_IDS, "node4", Constants.NAME, Constants.PRE_Configured),
//                Map.of(Constants.NODE_IDS, "node5", Constants.NAME, Constants.WAREHOUSE)
//        ));
//
//        when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(pipelineEntity);
//        when(scdfIntegrationService.createStream(any(), any(), any(), anyBoolean())).thenReturn(true);
//        when(customApplicationInfoRepository.findByApplicationName(anyString())).thenReturn(mock(CustomApplicationInfoEntity.class));
//
//        when(pipelineService.getRegisteredApplicationNameByApplicationType(ApplicationNameEnum.CLASSICFICATION))
//            .thenReturn("Classification App");
//        when(pipelineService.getRegisteredApplicationNameByApplicationType(ApplicationNameEnum.SOURCE_ELASTIC))
//            .thenReturn("PreConfigured App");
//        when(pipelineService.getRegisteredApplicationNameByApplicationType(ApplicationNameEnum.SINK_ELASTIC))
//            .thenReturn("Warehouse App");
//
//        when(pipelineStreamInfoRepo.save(any(PipelineStreamInfo.class))).thenReturn(mock(PipelineStreamInfo.class));
//
//        ResponseDTO response = pipelineService.publishPipeline(pipelineId);
//
//        assertNotNull(response);
//        assertTrue(response.isSuccess());
//        assertEquals("Pipeline Published Sucessfully!", ((Map) response.getData()).get("message"));
//
//    }

//    @Test
//    public void testPublishPipeline_StreamInfoEntityNotNull_NonEmptyMapping() {
//        String pipelineId = "123";
//        PipelineEntity pipelineEntity = new PipelineEntity();
//        pipelineEntity.setPipelineId(pipelineId);
//        pipelineEntity.setPipelineName("Test Pipeline");
//        pipelineEntity.setConnectionId("1234");
//        ConnectionMasterStatus connectionMasterStatus = new ConnectionMasterStatus();
//        connectionMasterStatus.setName("Draft");
//        pipelineEntity.setPipelineStatus(connectionMasterStatus);
//        pipelineEntity.setNodes(Arrays.asList(
//                Map.of(Constants.NODE_IDS, "node1", Constants.NAME, Constants.PROCESSOR),
//                Map.of(Constants.NODE_IDS, "node2", Constants.NAME, Constants.NORMALIZATION)
//        ));
//
//        when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(pipelineEntity);
//        when(scdfIntegrationService.createStream(any(), any(), any(), anyBoolean())).thenReturn(true);
//        when(customApplicationInfoRepository.findByApplicationName(anyString())).thenReturn(mock(CustomApplicationInfoEntity.class));
//
//        StreamInfoEntity streamInfoEntity = mock(StreamInfoEntity.class);
//        List<PipelineStreamInfo> existingMapping = new ArrayList<>();
//        existingMapping.add(mock(PipelineStreamInfo.class));
//        when(streamRepository.findByStreamNameAndConnectionId(pipelineEntity.getIndexName(), pipelineEntity.getConnectionId()))
//            .thenReturn(streamInfoEntity);
//        when(streamInfoEntity.getPipelineStreamMapping()).thenReturn(existingMapping);
//
//        when(pipelineStreamInfoRepo.save(any(PipelineStreamInfo.class))).thenReturn(mock(PipelineStreamInfo.class));
//
//        ResponseDTO response = pipelineService.publishPipeline(pipelineId);
//
//        assertNotNull(response);
//        assertTrue(response.isSuccess());
//        assertEquals("Pipeline Published Sucessfully!", ((Map) response.getData()).get("message"));
//
//        verify(streamRepository, times(1)).save(streamInfoEntity);
//    }
//
//    @Test
//    public void testPublishPipeline_StreamInfoEntityNotNull_EmptyMapping() {
//        String pipelineId = "123";
//        PipelineEntity pipelineEntity = new PipelineEntity();
//        pipelineEntity.setPipelineId(pipelineId);
//        pipelineEntity.setPipelineName("Test Pipeline");
//        pipelineEntity.setConnectionId("1234");
//        ConnectionMasterStatus connectionMasterStatus = new ConnectionMasterStatus();
//        connectionMasterStatus.setName("Draft");
//        pipelineEntity.setPipelineStatus(connectionMasterStatus);
//        pipelineEntity.setNodes(Arrays.asList(
//                Map.of(Constants.NODE_IDS, "node1", Constants.NAME, Constants.PROCESSOR),
//                Map.of(Constants.NODE_IDS, "node2", Constants.NAME, Constants.NORMALIZATION)
//        ));
//
//        when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(pipelineEntity);
//        when(scdfIntegrationService.createStream(any(), any(), any(), anyBoolean())).thenReturn(true);
//        when(customApplicationInfoRepository.findByApplicationName(anyString())).thenReturn(mock(CustomApplicationInfoEntity.class));
//
//        StreamInfoEntity streamInfoEntity = mock(StreamInfoEntity.class);
//        List<PipelineStreamInfo> existingMapping = new ArrayList<>();
//        doReturn(streamInfoEntity).when(streamRepository).findByStreamNameAndConnectionId(pipelineEntity.getIndexName(), pipelineEntity.getConnectionId());
//        when(streamInfoEntity.getPipelineStreamMapping()).thenReturn(existingMapping);
//
//        when(pipelineStreamInfoRepo.save(any(PipelineStreamInfo.class))).thenReturn(mock(PipelineStreamInfo.class));
//
//        ResponseDTO response = pipelineService.publishPipeline(pipelineId);
//
//        assertNotNull(response);
//        assertTrue(response.isSuccess());
//        assertEquals("Pipeline Published Sucessfully!", ((Map) response.getData()).get("message"));
//
//        verify(streamRepository, times(1)).save(streamInfoEntity);
//
//        verify(streamInfoEntity, times(1)).setPipelineStreamMapping(anyList());
//    }
//
//    @Test
//    public void testPublishPipeline_StreamInfoEntityNotNull_EmptyMapping_else() {
//        String pipelineId = "123";
//        PipelineEntity pipelineEntity = new PipelineEntity();
//        pipelineEntity.setPipelineId(pipelineId);
//        pipelineEntity.setPipelineName("Test Pipeline");
//        pipelineEntity.setConnectionId("1234");
//        ConnectionMasterStatus connectionMasterStatus = new ConnectionMasterStatus();
//        connectionMasterStatus.setName("Draft");
//        pipelineEntity.setPipelineStatus(connectionMasterStatus);
//        pipelineEntity.setNodes(Arrays.asList(
//                Map.of(Constants.NODE_IDS, "node1", Constants.NAME, Constants.PROCESSOR),
//                Map.of(Constants.NODE_IDS, "node2", Constants.NAME, Constants.NORMALIZATION)
//        ));
//
//        when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(pipelineEntity);
//        when(scdfIntegrationService.createStream(any(), any(), any(), anyBoolean())).thenReturn(true);
//        when(customApplicationInfoRepository.findByApplicationName(anyString())).thenReturn(mock(CustomApplicationInfoEntity.class));
//
//        StreamInfoEntity streamInfoEntity = mock(StreamInfoEntity.class);
//        List<PipelineStreamInfo> existingMapping = new ArrayList<>();
//        existingMapping.add(mock(PipelineStreamInfo.class));
//
//        doReturn(streamInfoEntity).when(streamRepository).findByStreamNameAndConnectionId(pipelineEntity.getIndexName(), pipelineEntity.getConnectionId());
//        when(streamInfoEntity.getPipelineStreamMapping()).thenReturn(existingMapping);  // Non-empty list
//
//        when(pipelineStreamInfoRepo.save(any(PipelineStreamInfo.class))).thenReturn(mock(PipelineStreamInfo.class));
//
//        ResponseDTO response = pipelineService.publishPipeline(pipelineId);
//
//        assertNotNull(response);
//        assertTrue(response.isSuccess());
//        assertEquals("Pipeline Published Sucessfully!", ((Map) response.getData()).get("message"));
//
//        verify(streamRepository, times(1)).save(streamInfoEntity);
//    }

    @Test
    public void testDeleteNode_PipelineNotFound() {

        String pipelineId = "nonexistent_pipeline_id";
        String nodeId = "node_id";

        when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(null);


        CatsCustomException exception = assertThrows(CatsCustomException.class,
                () -> pipelineService.deleteNode(pipelineId, nodeId));
        assertEquals(HttpStatus.BAD_REQUEST.toString(), exception.getErrorCode());
        verify(pipelineRepository, times(1)).findByPipelineId(pipelineId);
    }

    @Test
    public void testDeleteNode_NodesListNullOrEmpty() {

        String pipelineId = "valid_pipeline_id";
        String nodeId = "node_id";

        PipelineEntity pipelineEntity = new PipelineEntity();
        pipelineEntity.setPipelineId(pipelineId);
        pipelineEntity.setNodes(null);

        when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(pipelineEntity);


        CatsCustomException exception = assertThrows(CatsCustomException.class,
                () -> pipelineService.deleteNode(pipelineId, nodeId));
        assertEquals(HttpStatus.BAD_REQUEST.toString(), exception.getErrorCode());
        verify(pipelineRepository, times(1)).findByPipelineId(pipelineId);
    }

//    @Test
//    public void getDataPipelineTest_Success() throws ParseException {
//
//        String indexName = "testIndex";
//        int page = 0;
//        int size = 2;
//
//        PipelineEntity pipeline1 = new PipelineEntity();
//        pipeline1.setPipelineId("pipelineId1");
//        pipeline1.setPipelineName("Pipeline 1");
//        ConnectionMasterStatus pipelineStatus = new ConnectionMasterStatus();
//        pipelineStatus.setName("statusName");
//        pipelineStatus.setIcon("icon");
//        pipeline1.setPipelineStatus(pipelineStatus);
//
//        PipelineEntity pipeline2 = new PipelineEntity();
//        pipeline2.setPipelineId("pipelineId2");
//        pipeline2.setPipelineName("Pipeline 2");
//        ConnectionMasterStatus pipelineStatus2 = new ConnectionMasterStatus();
//        pipelineStatus2.setName("statusName");
//        pipelineStatus2.setIcon("icon");
//        pipeline2.setPipelineStatus(pipelineStatus);
//
//
//        List<PipelineEntity> allPipelines = Arrays.asList(pipeline1, pipeline2);
//
//        when(pipelineRepository.findByIndexName(indexName.toUpperCase()))
//                .thenReturn(allPipelines);
//
//        ResponseDTO response = pipelineService.getDataPipeline(indexName, page, size);
//
//        assertNotNull(response);
//        assertTrue(response.isSuccess());
//
//        Map<String, Object> finalResponse = (Map<String, Object>) response.getData();
//        assertEquals(2, finalResponse.get(Constants.TOTAL_COUNT));
//
//        List<DataPipelineResponseDTO> message = (List<DataPipelineResponseDTO>) finalResponse.get(Constants.MESSAGE);
//        assertNotNull(message);
//        assertEquals(2, message.size());  // Ensure it returns 2 pipelines for page 0 and size 2
//
//        assertEquals("Pipeline 1", message.get(0).getPipelineName());
//        assertEquals("Pipeline 2", message.get(1).getPipelineName());
//    }

    @Test
    public void getDataPipelineTest_EmptyList() throws ParseException {
        String indexName = "testIndex";
        int page = 0;
        int size = 2;
        List<PipelineEntity> allPipelines = new ArrayList<>();

        when(pipelineRepository.findByIndexName(indexName.toUpperCase()))
                .thenReturn(allPipelines);

        ResponseDTO response = pipelineServicev2.getDataPipeline(indexName, page, size);

        assertNotNull(response);
        assertTrue(response.isSuccess());

        Map<String, Object> finalResponse = (Map<String, Object>) response.getData();
        assertEquals(0, finalResponse.get(Constants.TOTAL_COUNT));

        List<DataPipelineResponseDTO> message = (List<DataPipelineResponseDTO>) finalResponse.get(Constants.MESSAGE);
        assertNotNull(message);
        assertTrue(message.isEmpty());
    }

//    @Test
//    public void getDataPipelineTest_PageOutOfBounds() throws ParseException {
//
//        String indexName = "testIndex";
//        int page = 10;
//        int size = 2;
//        PipelineEntity pipeline1 = new PipelineEntity();
//        pipeline1.setPipelineId("pipelineId");
//        pipeline1.setPipelineName("Pipeline 1");
//
//        ConnectionMasterStatus pipelineStatus = new ConnectionMasterStatus();
//        pipelineStatus.setName("statusName");
//        pipelineStatus.setIcon("icon");
//        pipeline1.setPipelineStatus(pipelineStatus);
//
//        List<PipelineEntity> allPipelines = Arrays.asList(pipeline1);
//
//        when(pipelineRepository.findByIndexName(indexName.toUpperCase()))
//                .thenReturn(allPipelines);
//
//        ResponseDTO response = pipelineService.getDataPipeline(indexName, page, size);
//
//        assertNotNull(response);
//        assertTrue(response.isSuccess());
//
//        Map<String, Object> finalResponse = (Map<String, Object>) response.getData();
//        assertEquals(1, finalResponse.get(Constants.TOTAL_COUNT));
//
//        List<DataPipelineResponseDTO> message = (List<DataPipelineResponseDTO>) finalResponse.get(Constants.MESSAGE);
//        assertNotNull(message);
//        assertTrue(message.isEmpty());
//    }

//    @Test
//    public void getDataPipelineTest_InvalidPageSize() throws ParseException {
//        String indexName = "testIndex";
//        int page = 0;
//        int size = 0;
//        PipelineEntity pipeline1 = new PipelineEntity();
//        pipeline1.setPipelineId("pipelinId");
//        pipeline1.setPipelineName("Pipeline 1");
//        ConnectionMasterStatus pipelineStatus = new ConnectionMasterStatus();
//        pipelineStatus.setName("statusName");
//        pipelineStatus.setIcon("icon");
//        pipeline1.setPipelineStatus(pipelineStatus);
//        List<PipelineEntity> allPipelines = Arrays.asList(pipeline1);
//        when(pipelineRepository.findByIndexName(indexName.toUpperCase()))
//                .thenReturn(allPipelines);
//        ResponseDTO response = pipelineService.getDataPipeline(indexName, page, size);
//        assertNotNull(response);
//        assertTrue(response.isSuccess());
//        Map<String, Object> finalResponse = (Map<String, Object>) response.getData();
//        assertEquals(1, finalResponse.get(Constants.TOTAL_COUNT));
//        List<DataPipelineResponseDTO> message = (List<DataPipelineResponseDTO>) finalResponse.get(Constants.MESSAGE);
//        assertNotNull(message);
//        assertTrue(message.isEmpty());
//    }

    //    @Test
//    public void deployPipelineTest() {
//
//        String pipelineId = "pipeline123";
//
//        PipelineStreamInfo pipelineStreamInfo = new PipelineStreamInfo();
//        pipelineStreamInfo.setPipelineId(pipelineId);
//        pipelineStreamInfo.setApplicationNames(Arrays.asList("node1: app1", "node2: app2"));
//        pipelineStreamInfo.setConnectionId("connection123");
//
//        ConnectionMasterStatus connectionMasterStatus = new ConnectionMasterStatus();
//        connectionMasterStatus.setIcon("icon");
//        connectionMasterStatus.setName(ConnectionStatusEnum.NOT_STARTED.getValue());
//        connectionMasterStatus.setId("statusId");
//
//        PipelineEntity pipelineEntity = new PipelineEntity();
//
//        pipelineEntity.setPipelineStatus(connectionMasterStatus);
//
//        when(pipelineStreamInfoRepo.findByPipelineId(pipelineId)).thenReturn(pipelineStreamInfo);
//
//        NodeConfigurationData nodeConfig1 = new NodeConfigurationData();
//        nodeConfig1.setSource(new SourceConnection("id", "index1", "source1"));
//        nodeConfig1.setBuckets(new Buckets());
//
//        HeaderMappings headerMappings = new HeaderMappings();
//        headerMappings.setDataType("String");
//        headerMappings.setDataValue("String");
//        headerMappings.setDecimalPlace("2");
//        headerMappings.setHeaderName("headerName");
//        headerMappings.setLocalValue("localValue");
//
//        Normalization normalization = new Normalization();
//        normalization.setHeaderMappings(List.of(headerMappings));
//
//        nodeConfig1.setNormalization(normalization);
//
//        WarehouseIndexSet warehouseIndexSet = new WarehouseIndexSet();
//        //warehouseIndexSet.setIndexName("warehouseIndex1");
//        nodeConfig1.setWarehouseIndexSet(warehouseIndexSet);
//
//        when(nodeConfigurationRepo.findByNodeId("node1")).thenReturn(Optional.of(nodeConfig1));
//        when(nodeConfigurationRepo.findByNodeId("node2")).thenReturn(Optional.of(nodeConfig1));
//        CustomApplicationInfoEntity customAppInfo = new CustomApplicationInfoEntity();
//        customAppInfo.setApplicationName("Source Elastic");
//        customAppInfo.setRegisteredApplicationName("registeredApplicationName");
//
//        ConfigData app1ConfigData = new ConfigData();
//        app1ConfigData.setType("app1");
//        LinkedHashMap<String, Object> app1Properties = new LinkedHashMap<>();
//        app1Properties.put("key", new Object());
//        app1Properties.put("application", new LinkedHashMap<String, Object>());
//        app1Properties.put("deployment", new LinkedHashMap<String, Object>());
//        app1ConfigData.setProperties(app1Properties);
//
//        ConfigData app2ConfigData = new ConfigData();
//        app2ConfigData.setType("app2");
//        LinkedHashMap<String, Object> app2Properties = new LinkedHashMap<>();
//        app2Properties.put("key", new Object());
//        app2Properties.put("application", new LinkedHashMap<String, Object>());
//        app2Properties.put("deployment", new LinkedHashMap<String, Object>());
//        app2ConfigData.setProperties(app2Properties);
//
//        ConfigData sourceElasticConfigData = new ConfigData();
//        sourceElasticConfigData.setType("Source Elastic");
//        LinkedHashMap<String, Object> sourceElasticProperties = new LinkedHashMap<>();
//        sourceElasticProperties.put("key", new Object());
//        sourceElasticProperties.put("application", new LinkedHashMap<String, Object>());
//        sourceElasticProperties.put("deployment", new LinkedHashMap<String, Object>());
//        sourceElasticConfigData.setProperties(sourceElasticProperties);
//
//        when(customApplicationInfoRepository.findByRegisteredApplicationName("app1")).thenReturn(customAppInfo);
//        when(customApplicationInfoRepository.findByRegisteredApplicationName("app2")).thenReturn(customAppInfo);
//
//        when(configDataRepository.findByType("Source Elastic")).thenReturn(sourceElasticConfigData);
//
//        LinkedHashMap<String, LinkedHashMap<String, LinkedHashMap<String, Object>>> applicationPropertyTypeMap = new LinkedHashMap<>();
//
//        when(connectorMasterStatusRepository.findByName(Constants.LIVE)).thenReturn(connectionMasterStatus);
//        when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(pipelineEntity);
//        ResponseDTO response = pipelineService.deployPipeline(pipelineId);
//
//        assertNotNull(response);
//        assertTrue(response.isSuccess());
//
//        verify(pipelineStreamInfoRepo).findByPipelineId(pipelineId);
//        verify(nodeConfigurationRepo, times(2)).findByNodeId(anyString());
//
//        pipelineStreamInfo = new PipelineStreamInfo();
//        pipelineStreamInfo.setPipelineId(pipelineId);
//        pipelineStreamInfo.setApplicationNames(Arrays.asList("node1: unknownApp"));
//
//        when(pipelineStreamInfoRepo.findByPipelineId(pipelineId)).thenReturn(pipelineStreamInfo);
//
//        when(customApplicationInfoRepository.findByRegisteredApplicationName("unknownApp")).thenReturn(null);
//
//        assertThrows(CatsCustomException.class, () -> {
//            pipelineService.deployPipeline(pipelineId);
//        });
//
//        when(pipelineStreamInfoRepo.findByPipelineId(pipelineId)).thenReturn(null);
//
//        assertThrows(CatsCustomException.class, () -> {
//            pipelineService.deployPipeline(pipelineId);
//        });
//
//        connectionMasterStatus.setName("Live");
//        pipelineEntity.setPipelineStatus(connectionMasterStatus);
//        ResponseDTO deployPipeline = pipelineService.deployPipeline(pipelineId);
//        assertNotNull(deployPipeline);
//    }
//    @Test
//    void deleteBucketNodeTest() {
//        String pipelineId = "pipelineId";
//        String nodeId = "nodeId";
//
//        PipelineEntity pipelineEntity = new PipelineEntity();
//        pipelineEntity.setPipelineId(pipelineId);
//        pipelineEntity.setNodes(new ArrayList<>(Arrays.asList(
//                Map.of(Constants.NODE_IDS, nodeId),
//                Map.of(Constants.NODE_IDS, "node2"),
//                Map.of(Constants.NODE_IDS, "node3")
//        )));
//        pipelineEntity.setLinks(new ArrayList<>(Arrays.asList(
//                Map.of(Constants.FROM, nodeId, Constants.TO, "node2"),
//                Map.of(Constants.FROM, "node2", Constants.TO, "node3")
//        )));
//
//        when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(pipelineEntity);
//
//        BucketsEntity mockBuckets = new BucketsEntity();
//        NodeConfigurationDataEntity configurationData = new NodeConfigurationDataEntity();
//        configurationData.setBucketsEntity(mockBuckets);
//
//        when(nodeConfigurationRepo.findByNodeId(anyString())).thenReturn(Optional.of(configurationData));
//
//        doNothing().when(bucketsRepository).delete(mockBuckets);
//
//        ResponseDTO response = pipelineService.deleteNode(pipelineId, nodeId);
//
//        assertNotNull(response);
//        assertTrue(response.isSuccess());
//    }


//    @Test
//    void deleteClassificationNodeTest() {
//        String pipelineId = "pipelineId";
//        String nodeId = "nodeId";
//
//        PipelineEntity pipelineEntity = new PipelineEntity();
//        pipelineEntity.setPipelineId(pipelineId);
//        pipelineEntity.setNodes(new ArrayList<>(Arrays.asList(
//                Map.of(Constants.NODE_IDS, nodeId),
//                Map.of(Constants.NODE_IDS, "node2"),
//                Map.of(Constants.NODE_IDS, "node3")
//        )));
//        pipelineEntity.setLinks(new ArrayList<>(Arrays.asList(
//                Map.of(Constants.FROM, nodeId, Constants.TO, "node2"),
//                Map.of(Constants.FROM, "node2", Constants.TO, "node3")
//        )));
//
//        when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(pipelineEntity);
//        NodeConfigurationDataEntity configurationData = new NodeConfigurationDataEntity();
//
//        configurationData.setClassificationEntity(new ClassificationEntity());
//        when(nodeConfigurationRepo.findByNodeId(anyString())).thenReturn(Optional.of(configurationData));
//        ResponseDTO response = pipelineService.deleteNode(pipelineId, nodeId);
//        assertNotNull(response);
//
//    }

    @Test
    void deleteNormalizarionNodeTest() {
        String pipelineId = "pipelineId";
        String nodeId = "nodeId";

        PipelineEntity pipelineEntity = new PipelineEntity();
        pipelineEntity.setPipelineId(pipelineId);
        pipelineEntity.setNodes(new ArrayList<>(Arrays.asList(
                Map.of(Constants.NODE_IDS, nodeId),
                Map.of(Constants.NODE_IDS, "node2"),
                Map.of(Constants.NODE_IDS, "node3")
        )));
        pipelineEntity.setLinks(new ArrayList<>(Arrays.asList(
                Map.of(Constants.FROM, nodeId, Constants.TO, "node2"),
                Map.of(Constants.FROM, "node2", Constants.TO, "node3")
        )));

        when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(pipelineEntity);
        NodeConfigurationDataEntity configurationData = new NodeConfigurationDataEntity();

        configurationData.setNormalizationEntity(new NormalizationEntity());
        when(nodeConfigurationRepo.findByNodeId(anyString())).thenReturn(Optional.of(configurationData));
        ResponseDTO response = pipelineService.deleteNode(pipelineId, nodeId);
        assertNotNull(response);

    }

    @Test
    void deleteWarehouseNodeTest() {
        String pipelineId = "pipelineId";
        String nodeId = "nodeId";
        PipelineEntity pipelineEntity = new PipelineEntity();
        pipelineEntity.setPipelineId(pipelineId);
        pipelineEntity.setNodes(new ArrayList<>(Arrays.asList(
                Map.of(Constants.NODE_IDS, nodeId),
                Map.of(Constants.NODE_IDS, "node2"),
                Map.of(Constants.NODE_IDS, "node3")
        )));
        pipelineEntity.setLinks(new ArrayList<>(Arrays.asList(
                Map.of(Constants.FROM, nodeId, Constants.TO, "node2"),
                Map.of(Constants.FROM, "node2", Constants.TO, "node3")
        )));

        when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(pipelineEntity);
        NodeConfigurationDataEntity configurationData = new NodeConfigurationDataEntity();

        configurationData.setWarehouseIndexSetEntity(new WarehouseIndexSetEntity());
        when(nodeConfigurationRepo.findByNodeId(anyString())).thenReturn(Optional.of(configurationData));
        ResponseDTO response = pipelineService.deleteNode(pipelineId, nodeId);
        assertNotNull(response);

    }

    @Test
    void deleteNodeTest() {
        String pipelineId = "pipelineId";
        String nodeId = "nodeId";

        PipelineEntity pipelineEntity = new PipelineEntity();
        pipelineEntity.setPipelineId(pipelineId);
        pipelineEntity.setNodes(new ArrayList<>(Arrays.asList(
                Map.of(Constants.NODE_IDS, nodeId),
                Map.of(Constants.NODE_IDS, "node2"),
                Map.of(Constants.NODE_IDS, "node3")
        )));

        when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(pipelineEntity);
        NodeConfigurationDataEntity configurationData = new NodeConfigurationDataEntity();

        configurationData.setWarehouseIndexSetEntity(new WarehouseIndexSetEntity());
        when(nodeConfigurationRepo.findByNodeId(anyString())).thenReturn(Optional.of(configurationData));
        ResponseDTO response = pipelineService.deleteNode(pipelineId, nodeId);
        assertNotNull(response);

    }

//    @Test
//    void publishPipelineTest() {
//        String pipelineId = "pipelineId";
//        PipelineEntity pipelineEntity = new PipelineEntity();
//        ConnectionMasterStatus connectionMasterStatus = new ConnectionMasterStatus();
//        connectionMasterStatus.setName("Not Started");
//        pipelineEntity.setPipelineStatus(connectionMasterStatus);
//        when(pipelineRepository.findByPipelineId(anyString())).thenReturn(pipelineEntity);
//        ResponseDTO response = pipelineService.publishPipeline(pipelineId);
//        assertNotNull(response);
//    }

    @Test
    void testGetDataSourceConfigOverview_success() {
        String pipelineId = "pipeline123";

        Map<String, Object> propertyMap = new HashMap<>();
        propertyMap.put(Constants.PROPERTY, Map.of("key1", "value1", "key2", "value2"));

        Map<String, Object> customNodeProps = new HashMap<>();
        customNodeProps.put(Constants.CUSTOM_NODE_PROPERTIES, propertyMap);

        Map<String, Object> nodeMap = new HashMap<>();
        nodeMap.put("type", Constants.SOURCE_NODE);
        nodeMap.put(Constants.CUSTOM_NODE_PROPERTIES, propertyMap);

        List<Map<String, Object>> nodes = List.of(nodeMap);

        PipelineEntity pipelineEntity = new PipelineEntity();
        pipelineEntity.setNodes(nodes);

        when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(pipelineEntity);

        ResponseDTO response = pipelineService.getDataSourceConfigOverview(pipelineId);

        assertTrue(response.isSuccess());
        assertNotNull(response.getData());

        Map<String, Object> result = (Map<String, Object>) response.getData();
        assertEquals("value1", result.get("key1"));
        assertEquals("value2", result.get("key2"));
    }

//    @Test
//    void testGetDataParsingOverview_success() {
//        PipelineOverviewDTO overviewDTO = new PipelineOverviewDTO();
//        overviewDTO.setNodeId("node123");
//        overviewDTO.setPipelineId("pipe456");
//
//        ParsingBucket parsingBucket = new ParsingBucket();
//        parsingBucket.setParsedBucket("bucket-A");
//        parsingBucket.setParsedType("basic-type");
//        parsingBucket.setBucketCount(42);
//        parsingBucket.setParsingLogicType("advanced-type");
//        parsingBucket.setParsingHeaders("header1");
//        parsingBucket.setSelectedLogic("sample-logic");
//
//        BucketsEntity bucket = new BucketsEntity();
//        bucket.setChunkType("chunk-type-1");
//        bucket.setOem("OEM-XYZ");
//        bucket.setParsingBuckets(List.of(parsingBucket));
//
//        when(bucketRepository.findByNodeIdAndPipelineId("node123", "pipe456"))
//                .thenReturn(Optional.of(bucket));
//
//        ResponseDTO response = pipelineService.getDataParsingOverview(overviewDTO);
//
//        assertTrue(response.isSuccess());
//        assertNotNull(response.getData());
//
//        ParsingOverviewDTO result = (ParsingOverviewDTO) response.getData();
//        assertEquals("chunk-type-1", result.getChunk_type());
//        assertEquals("OEM-XYZ", result.getOem());
//        assertEquals(1, result.getBucket_details().size());
//
//        BucketDetails details = result.getBucket_details().get(0);
//        assertEquals("bucket-A", details.getBucket());
//        assertEquals("basic-type", details.getBasicParsingDetails().get("logic_type"));
//        assertEquals(42, details.getBasicParsingDetails().get("total_log_count"));
//        assertEquals("advanced-type", details.getSecondLevelParsingDetails().get("logic_type"));
//        assertEquals("header1", details.getSecondLevelParsingDetails().get("parsing_headers"));
//        assertEquals("sample-logic", details.getSecondLevelParsingDetails().get("logic"));
//    }

//    @Test
//    void testGetDataClassificationOverview_Success() {
//        String nodeId = "node-123";
//        String pipelineId = "pipeline-abc";
//
//
//        ClassificationEntity.HeaderData header1 = new ClassificationEntity.HeaderData();
//        header1.setActive(true);
//        ClassificationEntity.QueryData query1 = new ClassificationEntity.QueryData();
//        query1.setCondition("AND");
//        query1.setHeader("header");
//        query1.setKeywords(new String[]{"keyword1","keyword2"});
//        query1.setLogic("logic");
//        query1.setShowSuggestion(true);
//        query1.setSuggestedKeywords("111");
//        query1.setUploadFile(true);
//        ClassificationEntity.MetricType metricType1 = new ClassificationEntity.MetricType("TypeA", true);
//        ClassificationEntity.MetricCategory metricCategory = new ClassificationEntity.MetricCategory("CategoryA", List.of(metricType1), true);
//
//        ConfigurationDetails configDetails = new ConfigurationDetails();
//        configDetails.setHeaders(List.of(header1));
//        configDetails.setQueryData(List.of(query1));
//        configDetails.setMetricesCategory(List.of(metricCategory));
//
//        ClassificationEntity classification = new ClassificationEntity();
//        classification.setDetails(List.of(configDetails));
//
//        NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
//        nodeConfig.setClassificationEntity(classification);
//
//        Optional<NodeConfigurationDataEntity> nodeOptional = Optional.of(nodeConfig);
//
//        PipelineOverviewDTO overviewDTO = new PipelineOverviewDTO();
//        overviewDTO.setNodeId(nodeId);
//        overviewDTO.setPipelineId(pipelineId);
//
//        when(nodeConfigurationRepo.findByNodeIdAndPipelineId(nodeId, pipelineId)).thenReturn(nodeOptional);
//
//        ResponseDTO response = pipelineService.getDataClassificationOverview(overviewDTO);
//
//        assertTrue(response.isSuccess());
//        assertNotNull(response.getData());
//
//        ClassificationOverviewDTO result = (ClassificationOverviewDTO) response.getData();
//        assertEquals(1, result.getClassificationSetting().size());
//
//        ClassificationSetting setting = result.getClassificationSetting().get(0);
//        assertEquals(1, setting.getHeaderList().size());
//        assertEquals(1, setting.getQueryData().size());
//        assertEquals(1, setting.getMetricesCategory().size());
//
//        verify(nodeConfigurationRepo, times(1)).findByNodeIdAndPipelineId(nodeId, pipelineId);
//    }

    @Test
    void testGetWarehouseOverview_Success() {
        String pipelineId = "pipeline-001";

        Map<String, Object> selectedItemInfo = new HashMap<>();
        selectedItemInfo.put("warehouseName", "Sample Warehouse");

        Map<String, Object> customNodeProps = new HashMap<>();
        customNodeProps.put(Constants.SELECTED_ITEM_INFO, selectedItemInfo);

        Map<String, Object> destinationNode = new HashMap<>();
        destinationNode.put("type", Constants.DESTINATION);
        destinationNode.put(Constants.CUSTOM_NODE_PROPERTIES, customNodeProps);

        PipelineEntity pipeline = new PipelineEntity();
        pipeline.setNodes(List.of(destinationNode));

        when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(pipeline);

        ResponseDTO response = pipelineService.getWarehouseOverview(pipelineId);

        assertTrue(response.isSuccess());
        assertNotNull(response.getData());

        Map<String, Object> responseData = (Map<String, Object>) response.getData();
        assertEquals("Sample Warehouse", responseData.get("warehouseName"));

        verify(pipelineRepository, times(1)).findByPipelineId(pipelineId);
    }


    @Test
    void testGetStandards_Success() {
        ResponseDTO response = pipelineService.getStandards();

        assertTrue(response.isSuccess());
        assertNotNull(response.getData());

        List<DropDownDataResponseDTO> data = (List<DropDownDataResponseDTO>) response.getData();
        assertEquals(StandardEnum.values().length, data.size());

        for (int i = 0; i < StandardEnum.values().length; i++) {
            assertEquals(StandardEnum.values()[i].getValue(), data.get(i).getName());
            assertNotNull(data.get(i).getId());
        }
    }


    @Test
    void testGetStages_Success() {
        ResponseDTO response = pipelineService.getStages();

        assertTrue(response.isSuccess());
        assertNotNull(response.getData());

        List<DropDownDataResponseDTO> data = (List<DropDownDataResponseDTO>) response.getData();
        assertEquals(StageEnum.values().length, data.size());

        for (int i = 0; i < StageEnum.values().length; i++) {
            assertEquals(StageEnum.values()[i].getValue(), data.get(i).getName());
            assertNotNull(data.get(i).getId());
        }
    }


//    @Test
//    void testGetVersionDropDown_Success() {
//        String groupId = "group-123";
//
//        PipelineEntity pipelineEntity = new PipelineEntity();
//        pipelineEntity.setVersionAndStage("v1-Live");
//        pipelineEntity.setUpdatedBy("user1");
//        pipelineEntity.setCreatedDate(System.currentTimeMillis());
//        pipelineEntity.setUpdatedDate(System.currentTimeMillis());
//        pipelineEntity.setCurrentTag(true);
//        pipelineEntity.setGroupId(groupId);
//        pipelineEntity.setPipelineId("pipeline-123");
//
//        ConnectionMasterStatus status = new ConnectionMasterStatus();
//        status.setName("Live");
//        pipelineEntity.setPipelineStatus(status);
//
//        List<PipelineEntity> pipelines = List.of(pipelineEntity);
//        Sort sort = Sort.by(Sort.Direction.DESC, "createdDate");
//        when(pipelineRepository.findAllByGroupIds(groupId, sort)).thenReturn(pipelines);
//
//        String formattedCreatedDate = "2024-05-10 12:00:00";
//        String formattedUpdatedDate = "2024-05-11 13:00:00";
//
//        try (MockedStatic<LocatDateAndTimeUtils> mockedStatic = Mockito.mockStatic(LocatDateAndTimeUtils.class)) {
//            mockedStatic.when(() -> LocatDateAndTimeUtils.locatDateAndTime_7(pipelineEntity.getCreatedDate()))
//                    .thenReturn(formattedCreatedDate);
//            mockedStatic.when(() -> LocatDateAndTimeUtils.locatDateAndTime_7(pipelineEntity.getUpdatedDate()))
//                    .thenReturn(formattedUpdatedDate);
//
//            ResponseDTO response = pipelineService.getVersionDropDown(groupId);
//
//            assertTrue(response.isSuccess());
//            assertNotNull(response.getData());
//
//        }
//    }


//    @Test
//    void testGetCurrentPipelineList_WithName_Success() {
//        int page = 0;
//        int size = 10;
//        String pipelineName = "Test Pipeline";
//
//        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, Constants.UPDATED_DATE));
//
//        ConnectionMasterStatus status = new ConnectionMasterStatus();
//        status.setId(new ObjectId().toHexString());
//        status.setName("Live");
//        status.setIcon("icon");
//
//        PipelineEntity pipeline1 = new PipelineEntity();
//        pipeline1.setPipelineId("pipe-1");
//        pipeline1.setPipelineName(pipelineName);
//
//        pipeline1.setPipelineStatus(status);
//        pipeline1.setAffected(false);
//        pipeline1.setConnectionId("connection_id");
//        pipeline1.setCreatedDate(System.currentTimeMillis());
//        pipeline1.setCurrentTag(true);
//        pipeline1.setGroupId("group-1");
//        pipeline1.setId("id");
//        pipeline1.setIndexName("index_name");
//        pipeline1.setIsdeleted(false);
//        pipeline1.setVersionAndStage("versionAndStage");
//
//        List<PipelineEntity> pipelineList = List.of(pipeline1);
//
//        when(connectorMasterStatusRepository.findByName("Live")).thenReturn(status);
//        when(mongoTemplate.find(any(org.springframework.data.mongodb.core.query.Query.class), eq(PipelineEntity.class))).thenReturn(pipelineList);
//        when(mongoTemplate.count(any(org.springframework.data.mongodb.core.query.Query.class), eq(PipelineEntity.class))).thenReturn(1L);
//
//        ResponseDTO response = pipelineService.getCurrentPipelineList(page, size, pipelineName);
//
//        assertTrue(response.isSuccess());
//        assertNotNull(response.getData());
//        Map<String, Object> responseData = (Map<String, Object>) response.getData();
//        assertEquals(1, ((List<?>) responseData.get("pipelines")).size());
//        assertEquals(1L, responseData.get(Constants.TOTAL_COUNT));
//
//        verify(mongoTemplate, times(1)).find(any(org.springframework.data.mongodb.core.query.Query.class), eq(PipelineEntity.class));
//        verify(mongoTemplate, times(1)).count(any(org.springframework.data.mongodb.core.query.Query.class), eq(PipelineEntity.class));
//    }

    @Test
    void testDeletePipelineNode_Success() {
        String pipelineId = "pipe-123";
        String nodeId = "node-1";
        String previousNodeId = "prev-node";

        Map<String, Object> node1 = new HashMap<>();
        node1.put(Constants.NODE_IDS, nodeId);

        Map<String, Object> node2 = new HashMap<>();
        node2.put(Constants.NODE_IDS, "node-2");

        List<Map<String, Object>> nodes = new ArrayList<>(List.of(node1, node2));

        Map<String, Object> linkFromNode1 = new HashMap<>();
        linkFromNode1.put(Constants.FROM, nodeId);
        linkFromNode1.put(Constants.TO, "node-2");
        linkFromNode1.put(Constants.TO_HANDLER_ID, "handler_" + nodeId);

        List<Map<String, Object>> links = new ArrayList<>(List.of(linkFromNode1));

        PipelineEntity pipelineEntity = new PipelineEntity();
        pipelineEntity.setPipelineId(pipelineId);
        pipelineEntity.setNodes(nodes);
        pipelineEntity.setLinks(links);

        NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
        nodeConfig.setNodeId(nodeId);
        nodeConfig.setPreviousNodeId(previousNodeId);

        NodeConfigurationDataEntity nextNodeConfig = new NodeConfigurationDataEntity();
        nextNodeConfig.setNodeId("node-2");

        when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(pipelineEntity);
        when(nodeConfigurationRepo.findByNodeId(nodeId)).thenReturn(Optional.of(nodeConfig));
        when(nodeConfigurationRepo.findByNodeId("node-2")).thenReturn(Optional.of(nextNodeConfig));

        ResponseDTO response = pipelineService.deletePipelineNode(pipelineId, nodeId);

        assertTrue(response.isSuccess());
        assertEquals("Node Deleted Successfully", response.getData());

        verify(nodeConfigurationRepo).delete(nodeConfig);
        verify(nodeConfigurationRepo).save(nextNodeConfig);
        verify(pipelineRepository, times(2)).save(pipelineEntity);
    }

//    @Test
//    void testRestorePipeline_Success_LiveToLive() {
//        String sourcePipelineId = "source-123";
//        String targetPipelineId = "target-456";
//        String commonGroupId = "group-001";
//
//        PipelineEntity sourcePipeline = new PipelineEntity();
//        sourcePipeline.setPipelineId(sourcePipelineId);
//        sourcePipeline.setGroupId(commonGroupId);
//        sourcePipeline.setStage(StageEnum.LIVE.getValue());
//        sourcePipeline.setCurrentTag(true);
//
//        ConnectionMasterStatus sourceStatus = new ConnectionMasterStatus();
//        sourceStatus.setName(ConnectionStatusEnum.LIVE.getValue());
//        sourcePipeline.setPipelineStatus(sourceStatus);
//
//        PipelineEntity targetPipeline = new PipelineEntity();
//        targetPipeline.setPipelineId(targetPipelineId);
//        targetPipeline.setGroupId(commonGroupId);
//        targetPipeline.setStage(StageEnum.LIVE.getValue());
//        targetPipeline.setCurrentTag(false);
//
//        ConnectionMasterStatus targetStatus = new ConnectionMasterStatus();
//        targetStatus.setName(ConnectionStatusEnum.LIVE.getValue());
//        targetPipeline.setPipelineStatus(targetStatus);
//
//        when(pipelineRepository.findByPipelineId(sourcePipelineId)).thenReturn(sourcePipeline);
//        when(pipelineRepository.findByPipelineId(targetPipelineId)).thenReturn(targetPipeline);
//
//        ResponseDTO response = pipelineService.restorePipeline(sourcePipelineId, targetPipelineId);
//
//        assertTrue(response.isSuccess());
//        assertEquals("Pipeline Restored Successfully", response.getData());
//
//        assertFalse(sourcePipeline.isCurrentTag());
//        assertTrue(targetPipeline.isCurrentTag());
//
//        verify(pipelineRepository).save(targetPipeline);
//        verify(pipelineRepository).save(sourcePipeline);
//    }
//    @Test
//    void testRestorePipeline_Success_AlphaToBeta() {
//        String sourcePipelineId = "source-123";
//        String targetPipelineId = "target-456";
//        String commonGroupId = "group-001";
//
//        PipelineEntity sourcePipeline = new PipelineEntity();
//        sourcePipeline.setPipelineId(sourcePipelineId);
//        sourcePipeline.setGroupId(commonGroupId);
//        sourcePipeline.setStage(StageEnum.ALPHA.getValue());
//        sourcePipeline.setCurrentTag(true);
//
//        ConnectionMasterStatus sourceStatus = new ConnectionMasterStatus();
//        sourceStatus.setName(ConnectionStatusEnum.LIVE.getValue());
//        sourcePipeline.setPipelineStatus(sourceStatus);
//
//        PipelineEntity targetPipeline = new PipelineEntity();
//        targetPipeline.setPipelineId(targetPipelineId);
//        targetPipeline.setGroupId(commonGroupId);
//        targetPipeline.setStage(StageEnum.BETA.getValue());
//        targetPipeline.setCurrentTag(false);
//
//        ConnectionMasterStatus targetStatus = new ConnectionMasterStatus();
//        targetStatus.setName(ConnectionStatusEnum.LIVE.getValue());
//        targetPipeline.setPipelineStatus(targetStatus);
//
//        when(pipelineRepository.findByPipelineId(sourcePipelineId)).thenReturn(sourcePipeline);
//        when(pipelineRepository.findByPipelineId(targetPipelineId)).thenReturn(targetPipeline);
//
//        ResponseDTO response = pipelineService.restorePipeline(sourcePipelineId, targetPipelineId);
//
//        assertTrue(response.isSuccess());
//        assertEquals("Pipeline Restored Successfully", response.getData());
//
//        assertFalse(sourcePipeline.isCurrentTag());
//        assertTrue(targetPipeline.isCurrentTag());
//
//        verify(pipelineRepository).save(targetPipeline);
//        verify(pipelineRepository).save(sourcePipeline);
//    }
//    @Test
//    void testRestorePipeline_Success_BetaToRC() {
//        String sourcePipelineId = "source-123";
//        String targetPipelineId = "target-456";
//        String commonGroupId = "group-001";
//
//        PipelineEntity sourcePipeline = new PipelineEntity();
//        sourcePipeline.setPipelineId(sourcePipelineId);
//        sourcePipeline.setGroupId(commonGroupId);
//        sourcePipeline.setStage(StageEnum.BETA.getValue());
//        sourcePipeline.setCurrentTag(true);
//
//        ConnectionMasterStatus sourceStatus = new ConnectionMasterStatus();
//        sourceStatus.setName(ConnectionStatusEnum.LIVE.getValue());
//        sourcePipeline.setPipelineStatus(sourceStatus);
//
//        PipelineEntity targetPipeline = new PipelineEntity();
//        targetPipeline.setPipelineId(targetPipelineId);
//        targetPipeline.setGroupId(commonGroupId);
//        targetPipeline.setStage(StageEnum.RC.getValue());
//        targetPipeline.setCurrentTag(false);
//
//        ConnectionMasterStatus targetStatus = new ConnectionMasterStatus();
//        targetStatus.setName(ConnectionStatusEnum.LIVE.getValue());
//        targetPipeline.setPipelineStatus(targetStatus);
//
//        when(pipelineRepository.findByPipelineId(sourcePipelineId)).thenReturn(sourcePipeline);
//        when(pipelineRepository.findByPipelineId(targetPipelineId)).thenReturn(targetPipeline);
//
//        ResponseDTO response = pipelineService.restorePipeline(sourcePipelineId, targetPipelineId);
//
//        assertTrue(response.isSuccess());
//        assertEquals("Pipeline Restored Successfully", response.getData());
//
//        assertFalse(sourcePipeline.isCurrentTag());
//        assertTrue(targetPipeline.isCurrentTag());
//
//        verify(pipelineRepository).save(targetPipeline);
//        verify(pipelineRepository).save(sourcePipeline);
//    }
//    @Test
//    void testRestorePipeline_Success_RcToLive() {
//        String sourcePipelineId = "source-123";
//        String targetPipelineId = "target-456";
//        String commonGroupId = "group-001";
//
//        PipelineEntity sourcePipeline = new PipelineEntity();
//        sourcePipeline.setPipelineId(sourcePipelineId);
//        sourcePipeline.setGroupId(commonGroupId);
//        sourcePipeline.setStage(StageEnum.RC.getValue());
//        sourcePipeline.setCurrentTag(true);
//
//        ConnectionMasterStatus sourceStatus = new ConnectionMasterStatus();
//        sourceStatus.setName(ConnectionStatusEnum.LIVE.getValue());
//        sourcePipeline.setPipelineStatus(sourceStatus);
//
//        PipelineEntity targetPipeline = new PipelineEntity();
//        targetPipeline.setPipelineId(targetPipelineId);
//        targetPipeline.setGroupId(commonGroupId);
//        targetPipeline.setStage(StageEnum.LIVE.getValue());
//        targetPipeline.setCurrentTag(false);
//
//        ConnectionMasterStatus targetStatus = new ConnectionMasterStatus();
//        targetStatus.setName(ConnectionStatusEnum.LIVE.getValue());
//        targetPipeline.setPipelineStatus(targetStatus);
//
//        when(pipelineRepository.findByPipelineId(sourcePipelineId)).thenReturn(sourcePipeline);
//        when(pipelineRepository.findByPipelineId(targetPipelineId)).thenReturn(targetPipeline);
//
//        ResponseDTO response = pipelineService.restorePipeline(sourcePipelineId, targetPipelineId);
//
//        assertTrue(response.isSuccess());
//        assertEquals("Pipeline Restored Successfully", response.getData());
//
//        assertFalse(sourcePipeline.isCurrentTag());
//        assertTrue(targetPipeline.isCurrentTag());
//
//        verify(pipelineRepository).save(targetPipeline);
//        verify(pipelineRepository).save(sourcePipeline);
//    }


//    @Test
//    void testStopCustomPipeline_Success() {
//        String pipelineId = "pipe-123";
//
//        PipelineEntity pipeline = new PipelineEntity();
//        pipeline.setPipelineId(pipelineId);
//        ConnectionMasterStatus liveStatus = new ConnectionMasterStatus();
//        liveStatus.setName(ConnectionStatusEnum.LIVE.getValue());
//        pipeline.setPipelineStatus(liveStatus);
//
//        PipelineStreamInfo streamInfo = new PipelineStreamInfo();
//        streamInfo.setPipelineId(pipelineId);
//        streamInfo.setDeploy(true);
//        streamInfo.setLastPauseTime(0);
//
//        ConnectionMasterStatus pausedStatus = new ConnectionMasterStatus();
//        pausedStatus.setName(ConnectionStatusEnum.PAUSED.getValue());
//
//        when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(pipeline);
//        when(pipelineStreamInfoRepo.findByPipelineId(pipelineId)).thenReturn(streamInfo);
//        when(connectorMasterStatusRepository.findByName("Paused")).thenReturn(pausedStatus);
//
//        doNothing().when(scdfIntegrationService).unDeployStream(pipelineId);
//
//        ResponseDTO response = pipelineService.stopCustomPipeline(pipelineId);
//
//        assertTrue(response.isSuccess());
//        assertEquals("Stream undeployed successfully.", ((Map<?, ?>) response.getData()).get(Constants.MESSAGE_FOR_PIPELINE));
//
//        verify(pipelineRepository).findByPipelineId(pipelineId);
//        verify(pipelineStreamInfoRepo).findByPipelineId(pipelineId);
//        verify(scdfIntegrationService).unDeployStream(pipelineId);
//        verify(pipelineRepository).save(pipeline);
//        verify(pipelineStreamInfoRepo).save(streamInfo);
//    }

    @Test
    void testStopCustomPipeline_PipelineNotFound() {
        String pipelineId = "pipe-123";

        when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(null);

        CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
            pipelineService.stopCustomPipeline(pipelineId);
        });
        assertEquals("java.lang.IllegalArgumentException: Pipeline cannot be null", exception.getMessage());
        assertEquals(HttpStatus.NOT_FOUND.toString(), exception.getErrorCode());
    }

//    @Test
//    void testStopCustomPipeline_StreamInfoNotFound() {
//        String pipelineId = "pipe-123";
//
//        PipelineEntity pipeline = new PipelineEntity();
//        pipeline.setPipelineId(pipelineId);
//
//        when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(pipeline);
//        when(pipelineStreamInfoRepo.findByPipelineId(pipelineId)).thenReturn(null);
//
//        CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
//            pipelineService.stopCustomPipeline(pipelineId);
//        });
//        assertEquals("java.lang.IllegalArgumentException: Stream cannot be null", exception.getMessage());
//        assertEquals(HttpStatus.NOT_FOUND.toString(), exception.getErrorCode());
//    }

//    @Test
//    void testStopCustomPipeline_ScdfException() {
//        String pipelineId = "pipe-123";
//
//        PipelineEntity pipeline = new PipelineEntity();
//        pipeline.setPipelineId(pipelineId);
//        ConnectionMasterStatus liveStatus = new ConnectionMasterStatus();
//        liveStatus.setName(ConnectionStatusEnum.LIVE.getValue());
//        pipeline.setPipelineStatus(liveStatus);
//
//        PipelineStreamInfo streamInfo = new PipelineStreamInfo();
//        streamInfo.setPipelineId(pipelineId);
//        streamInfo.setDeploy(true);
//        streamInfo.setLastPauseTime(0);
//
//        when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(pipeline);
//        when(pipelineStreamInfoRepo.findByPipelineId(pipelineId)).thenReturn(streamInfo);
//
//        doThrow(new RuntimeException("SCDF error")).when(scdfIntegrationService).unDeployStream(pipelineId);
//
//        CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
//            pipelineService.stopCustomPipeline(pipelineId);
//        });
//
//        assertEquals("java.lang.IllegalArgumentException: SCDF Service Currently Unavailable", exception.getMessage());
//        assertEquals(HttpStatus.NOT_FOUND.toString(), exception.getErrorCode());
//    }



    @Test
    void testGetPipelineWithConnectionId() {
        String connectionId = "conn-999";
        int page = 0;
        int size = 10;
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, Constants.UPDATED_DATE));

        Page<PipelineEntity> emptyPage = Page.empty();
        when(pipelineRepository.findByConnectionId(connectionId, pageable)).thenReturn(emptyPage);

        ResponseDTO response = pipelineServicev2.getPipelineWithConnectionId(connectionId, page, size);

        assertTrue(response.isSuccess());
        Map<String, Object> responseData = (Map<String, Object>) response.getData();
        List<PipelineResponseDTO> pipelines = (List<PipelineResponseDTO>) responseData.get("pipelines");

        assertNotNull(pipelines);
        assertTrue(pipelines.isEmpty());
        assertEquals(0L, responseData.get(Constants.TOTAL_COUNT));
    }


    @Test
    void testMarkIsAffectedFalse_Success() {
        String pipelineId = "pipe-123";
        PipelineEntity pipeline = new PipelineEntity();
        pipeline.setPipelineId(pipelineId);
        pipeline.setAffected(true);

        when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(pipeline);

        ResponseDTO response = pipelineService.markIsAffectedFalse(pipelineId);

        assertTrue(response.isSuccess());
        assertEquals(Constants.PIPELINE_MARK_UNAFFECTED, response.getData());
        assertFalse(pipeline.isAffected());
    }

    @Test
    void testMarkIsAffectedFalse_PipelineNotFound() {
        String pipelineId = "pipe-999";

        when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(null);

        CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
            pipelineService.markIsAffectedFalse(pipelineId);
        });

        assertEquals(HttpStatus.NOT_FOUND.toString(), exception.getErrorCode());
        assertEquals("object.not.null", exception.getErrorMsg());
    }
    @Test
    void testIsLivePipelineExistWithConnectionId_success() {
        String connectionId = "conn123";
        String statusId = "6459b2f2e1b2c53fa0f7a9a1";

        ConnectionMasterStatus status = new ConnectionMasterStatus();
        

        PipelineEntity pipelineEntity = new PipelineEntity();

//        when(connectorMasterStatusRepository.findByName(ConnectionStatusEnum.LIVE.getValue()))
//                .thenReturn(status);

        when(pipelineRepository.findByConnectionIdAndPipelineStatus(connectionId, ConnectionStatusEnum.LIVE.getValue()))
                .thenReturn(List.of(pipelineEntity));

        ResponseDTO response = pipelineServicev2.isLivePipelineExistWithConnectionId(connectionId);

        assertNotNull(response);
        assertTrue(response.isSuccess());
    }
    
   
    @Test
    void testGetPipelineById_Success() {
        String pipelineId = "pipe-123";
        PipelineEntity pipelineEntity = new PipelineEntity();
        pipelineEntity.setPipelineId(pipelineId);
        pipelineEntity.setPipelineName("Test Pipeline");
        pipelineEntity.setPipelineStatus("Draft");
        
        ConnectionMasterStatus status = new ConnectionMasterStatus();
        status.setIcon("draft-icon");
        
        when(pipelineRepository.findById(pipelineId)).thenReturn(Optional.of(pipelineEntity));
        when(connectorMasterStatusRepository.findByName("Draft")).thenReturn(status);
        
        ResponseDTO response = pipelineServicev2.getPipelineById(pipelineId);
        
        assertTrue(response.isSuccess());
        assertNotNull(response.getData());
        
        PipelineByIdDTO result = (PipelineByIdDTO) response.getData();
        assertEquals(pipelineId, result.getPipelineId());
        assertEquals("Test Pipeline", result.getPipelineName());
    }

    @Test
    void testPublishPipeline_Success() {
        String pipelineId = "pipe-123";
        PipelineEntity pipelineEntity = new PipelineEntity();
        pipelineEntity.setPipelineId(pipelineId);
        pipelineEntity.setPipelineStatus("Saved");
        pipelineEntity.setPipelineName("Test Pipeline");
        pipelineEntity.setConnectionId("conn-456");
        
        List<Map<String, Object>> nodes = new ArrayList<>();
        Map<String, Object> processorNode = new HashMap<>();
        processorNode.put("name", "PROCESSOR");
        processorNode.put("id", "node-1");
        nodes.add(processorNode);
        pipelineEntity.setNodes(nodes);
        
        when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(pipelineEntity);
        when(scdfIntegrationService.createStream("pipe-123", List.of(), "",false)).thenReturn(true);
        
        ResponseDTO response = pipelineService.publishPipeline(pipelineId);
        
        assertTrue(response.isSuccess());
        assertNotNull(response.getData());
        verify(pipelineRepository, times(1)).save(pipelineEntity);
    }


    

//    @Test
    void testDeployPipeline_AlreadyLive() {
        String pipelineId = "pipe-123";
        PipelineEntity pipelineEntity = new PipelineEntity();
        pipelineEntity.setPipelineStatus("Live");
        
        when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(pipelineEntity);
        
        ResponseDTO response = pipelineService.deployPipeline(pipelineId);
        
        assertTrue(response.isSuccess());
        assertEquals("Pipeline already in Live status", response.getData());
    }
    
    @Test
    void testGetPipelineInfo_NotFound() {
        String pipelineId = "nonexistent-pipe";
        when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(null);
        
        CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
            pipelineServicev2.getPipelineInfo(pipelineId);
        });
        
        assertEquals(HttpStatus.BAD_REQUEST.toString(), exception.getErrorCode());
        assertEquals("data.does.not.exist", exception.getErrorMsg());
    }

    @Test
    void testGetDataParsingOverview() {
        PipelineOverviewDTO overviewDTO = new PipelineOverviewDTO();
        overviewDTO.setNodeId("node-123");
        overviewDTO.setPipelineId("pipe-456");
        
        ResponseDTO response = pipelineService.getDataParsingOverview(overviewDTO);
        
        assertTrue(response.isSuccess());
        assertNotNull(response.getData());
    }

    @Test
    void testGetVersionDropDown_Success() {
        String groupId = "group-123";
        PipelineEntity pipeline1 = new PipelineEntity();
        pipeline1.setVersionAndStage("1.0.0-alpha");
        pipeline1.setUpdatedBy("user1");
        pipeline1.setCreatedDate(System.currentTimeMillis());
        pipeline1.setUpdatedDate(System.currentTimeMillis());
        pipeline1.setCurrentTag(true);
        pipeline1.setPipelineStatus("Draft");
        
        when(pipelineRepository.findAllByGroupIds(eq(groupId), any(Sort.class))).thenReturn(List.of(pipeline1));
        
        ResponseDTO response = pipelineService.getVersionDropDown(groupId);
        
        assertTrue(response.isSuccess());
        Map<String, Object> result = (Map<String, Object>) response.getData();
        assertNotNull(result.get("version"));
    }

    @Test
    void testGetVersionDropDown_EmptyList() {
        String groupId = "empty-group";
        when(pipelineRepository.findAllByGroupIds(eq(groupId), any(Sort.class))).thenReturn(Collections.emptyList());
        
        CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
            pipelineService.getVersionDropDown(groupId);
        });
        
        assertEquals(HttpStatus.NOT_FOUND.toString(), exception.getErrorCode());
        assertEquals("object.not.null", exception.getErrorMsg());
    }

    @Test
    void testCreateVersion_Major() {
        String version = "1.2.3";
        String standard = "Major";
        
        String result = pipelineService.createVersion(version, standard);
        assertEquals("2.2.3", result);
    }

    @Test
    void testCreateVersion_Minor() {
        String version = "1.2.3";
        String standard = "Minor";
        
        String result = pipelineService.createVersion(version, standard);
        assertEquals("1.3.3", result);
    }

    @Test
    void testCreateVersion_Patch() {
        String version = "1.2.3";
        String standard = "Patch";
        
        String result = pipelineService.createVersion(version, standard);
        assertEquals("1.2.4", result);
    }
    

    
    @Test
    void testRestorePipeline_Success() {
        String sourcePipelineId = "source-123";
        String targetPipelineId = "target-456";
        
        PipelineEntity source = new PipelineEntity();
        source.setPipelineId(sourcePipelineId);
        source.setCurrentTag(true);
        source.setGroupId("group-123");
        source.setStage("alpha");
        source.setPipelineStatus("LIVE");
        
        PipelineEntity target = new PipelineEntity();
        target.setPipelineId(targetPipelineId);
        target.setCurrentTag(false);
        target.setGroupId("group-123");
        target.setStage("beta");
        target.setPipelineStatus("LIVE");
        
        when(pipelineRepository.findByPipelineId(sourcePipelineId)).thenReturn(source);
        when(pipelineRepository.findByPipelineId(targetPipelineId)).thenReturn(target);
        
        ResponseDTO response = pipelineServicev2.restorePipeline(sourcePipelineId, targetPipelineId);
        
        assertTrue(response.isSuccess());
        assertEquals("Pipeline Restored Successfully", response.getData());

    }

    
    @Test
    void testGetPipelineWithConnectionIdList_Success() {
        String connectionId = "conn-123";
        PipelineEntity pipeline1 = new PipelineEntity();
        pipeline1.setPipelineId("pipe-1");
        PipelineEntity pipeline2 = new PipelineEntity();
        pipeline2.setPipelineId("pipe-2");
        
        when(pipelineRepository.findAllByConnectionId(connectionId)).thenReturn(List.of(pipeline1, pipeline2));
        
        ResponseDTO response = pipelineServicev2.getPipelineWithConnectionIdList(connectionId);
        
        assertTrue(response.isSuccess());
        List<String> result = (List<String>) response.getData();
        assertEquals(2, result.size());
        assertTrue(result.contains("pipe-1"));
        assertTrue(result.contains("pipe-2"));
    }

    
    @Test
    void testGetPipelines_NoFilters_NoPipelineName() {
        int pageNumber = 0;
        int pageSize = 10;
        long totalCount = 25L;
        
        when(pipelineRepository.count()).thenReturn(totalCount);
        when(mongoTemplate.aggregate(any(Aggregation.class), eq(PipelineEntity.class), eq(PipelineEntity.class)))
            .thenReturn(new AggregationResults<>(Collections.emptyList(), new Document()));

        ResponseDTO response = pipelineServicev2.getPipelines(null, pageNumber, pageSize, null);

        assertTrue(response.isSuccess());
        Map<String, Object> result = (Map<String, Object>) response.getData();
        assertEquals(0, ((List<?>) result.get("pipelines")).size());
        assertEquals(totalCount, result.get(Constants.TOTAL_COUNT));
        assertEquals(3, result.get(Constants.TOTAL_PAGES)); // 25 items / 10 per page = 3 pages
    }
    
    @Test
    void testGetPipelines_WithPipelineIdFilter() {
        PipelineFilterDTO filter = new PipelineFilterDTO();
        filter.setPipelineId("pipe-123");
        
        List<PipelineEntity> mockResults = new ArrayList<>();
        PipelineEntity pipeline = new PipelineEntity();
        pipeline.setPipelineId("pipe-123");
        pipeline.setPipelineStatus("status");
        
        ConnectionMasterStatus status = new ConnectionMasterStatus();
        status.setName("status");
        status.setIcon("icon");
        status.setId("id");
        mockResults.add(pipeline);
        when(connectorMasterStatusRepository.findByName("status")).thenReturn(status); 
        when(mongoTemplate.aggregate(any(Aggregation.class), eq(PipelineEntity.class), eq(PipelineEntity.class)))
            .thenReturn(new AggregationResults<>(mockResults, new Document()));
        
        when(mongoTemplate.aggregate(any(Aggregation.class), eq(PipelineEntity.class), eq(Map.class)))
            .thenReturn(new AggregationResults<>(Collections.singletonList(new Document(Constants.TOTAL_COUNT, 1L)), new Document()));

        ResponseDTO response = pipelineServicev2.getPipelines(filter, 0, 10, null);

        assertTrue(response.isSuccess());
        Map<String, Object> result = (Map<String, Object>) response.getData();
        assertEquals(1, ((List<?>) result.get("pipelines")).size());
        assertEquals(1L, result.get(Constants.TOTAL_COUNT));
    }
    
    @Test
    void testGetPipelines_WithStatusFilter() {
        PipelineFilterDTO filter = new PipelineFilterDTO();
        filter.setStatus("LIVE");
        
        ConnectionMasterStatus status = new ConnectionMasterStatus();
        status.setIcon("live-icon");

        when(mongoTemplate.aggregate(any(Aggregation.class), eq(PipelineEntity.class), eq(PipelineEntity.class)))
            .thenReturn(new AggregationResults<>(Collections.emptyList(), new Document()));
        when(mongoTemplate.aggregate(any(Aggregation.class), eq(PipelineEntity.class), eq(Map.class)))
            .thenReturn(new AggregationResults<>(Collections.singletonList(new Document(Constants.TOTAL_COUNT, 0L)), new Document()));

        ResponseDTO response = pipelineServicev2.getPipelines(filter, 0, 10, null);

        assertTrue(response.isSuccess());
        Map<String, Object> result = (Map<String, Object>) response.getData();
        assertEquals(0, ((List<?>) result.get("pipelines")).size());
    }
    
    @Test
    void testGetPipelines_WithDateFilters() {
        PipelineFilterDTO filter = new PipelineFilterDTO();
        filter.setCreatedDate("2023-01-01");
        filter.setUpdatedDate("2023-12-31");
        
        when(mongoTemplate.aggregate(any(Aggregation.class), eq(PipelineEntity.class), eq(PipelineEntity.class)))
            .thenReturn(new AggregationResults<>(Collections.emptyList(), new Document()));
        when(mongoTemplate.aggregate(any(Aggregation.class), eq(PipelineEntity.class), eq(Map.class)))
            .thenReturn(new AggregationResults<>(Collections.singletonList(new Document(Constants.TOTAL_COUNT, 0L)), new Document()));

        ResponseDTO response = pipelineServicev2.getPipelines(filter, 0, 10, null);

        assertTrue(response.isSuccess());
        Map<String, Object> result = (Map<String, Object>) response.getData();
        assertEquals(0, ((List<?>) result.get("pipelines")).size());
    }
    
    @Test
    void testGetPipelines_WithOwnersAndCollaboratorsFilter() {
        PipelineFilterDTO filter = new PipelineFilterDTO();
        filter.setOwners("user1");
        filter.setCollaborators("user2");
        
        when(mongoTemplate.aggregate(any(Aggregation.class), eq(PipelineEntity.class), eq(PipelineEntity.class)))
            .thenReturn(new AggregationResults<>(Collections.emptyList(), new Document()));
        when(mongoTemplate.aggregate(any(Aggregation.class), eq(PipelineEntity.class), eq(Map.class)))
            .thenReturn(new AggregationResults<>(Collections.singletonList(new Document(Constants.TOTAL_COUNT, 0L)), new Document()));

        ResponseDTO response = pipelineServicev2.getPipelines(filter, 0, 10, null);

        assertTrue(response.isSuccess());
        Map<String, Object> result = (Map<String, Object>) response.getData();
        assertEquals(0, ((List<?>) result.get("pipelines")).size());
    }
    
    @Test
    void testGetPipelines_WithPipelineNameSearch() {
        String pipelineName = "test";
        
        List<PipelineEntity> mockResults = new ArrayList<>();
        PipelineEntity pipeline = new PipelineEntity();
        pipeline.setPipelineId("pipe-123");
        pipeline.setPipelineName("Test Pipeline");
        pipeline.setPipelineStatus("status");
        
        ConnectionMasterStatus status = new ConnectionMasterStatus();
        status.setName("status");
        status.setIcon("icon");
        status.setId("id");
        mockResults.add(pipeline);
        when(connectorMasterStatusRepository.findByName("status")).thenReturn(status);

        
        when(mongoTemplate.aggregate(any(Aggregation.class), eq(PipelineEntity.class), eq(PipelineEntity.class)))
            .thenReturn(new AggregationResults<>(mockResults, new Document()));
        when(mongoTemplate.aggregate(any(Aggregation.class), eq(PipelineEntity.class), eq(Map.class)))
            .thenReturn(new AggregationResults<>(Collections.singletonList(new Document(Constants.TOTAL_COUNT, 1L)), new Document()));

        ResponseDTO response = pipelineServicev2.getPipelines(null, 0, 10, pipelineName);

        assertTrue(response.isSuccess());
        Map<String, Object> result = (Map<String, Object>) response.getData();
        assertEquals(1, ((List<?>) result.get("pipelines")).size());
        assertEquals(1L, result.get(Constants.TOTAL_COUNT));
    }
    
    @Test
    void testGetPipelines_WithPagination() {
        int pageNumber = 2;
        int pageSize = 5;
        long totalCount = 25L;
        
        when(pipelineRepository.count()).thenReturn(totalCount);
        when(mongoTemplate.aggregate(any(Aggregation.class), eq(PipelineEntity.class), eq(PipelineEntity.class)))
            .thenReturn(new AggregationResults<>(Collections.emptyList(), new Document()));

        ResponseDTO response = pipelineServicev2.getPipelines(null, pageNumber, pageSize, null);

        assertTrue(response.isSuccess());
        Map<String, Object> result = (Map<String, Object>) response.getData();
        assertEquals(5, result.get(Constants.TOTAL_PAGES)); // 25 items / 5 per page = 5 pages
    }
    
    @Test
    void testGetPipelines_EmptyResult() {
        when(pipelineRepository.count()).thenReturn(0L);
        when(mongoTemplate.aggregate(any(Aggregation.class), eq(PipelineEntity.class), eq(PipelineEntity.class)))
            .thenReturn(new AggregationResults<>(Collections.emptyList(), new Document()));

        ResponseDTO response = pipelineServicev2.getPipelines(null, 0, 10, null);
        
        assertTrue(response.isSuccess());
        Map<String, Object> result = (Map<String, Object>) response.getData();
        assertEquals(0, ((List<?>) result.get("pipelines")).size());
        assertEquals(0L, result.get(Constants.TOTAL_COUNT));
    }
    
    @Test
    void testGetPipelines_MapToResponseDTO() {

        PipelineEntity entity = new PipelineEntity();
        entity.setPipelineId("pipe-123");
        entity.setPipelineName("Test Pipeline");
        entity.setPipelineStatus("LIVE");
        entity.setCreatedDate(System.currentTimeMillis());
        entity.setUpdatedDate(System.currentTimeMillis());
        entity.setGroupId("group-123");
        entity.setConnectionId("conn-456");
        
        ConnectionMasterStatus status = new ConnectionMasterStatus();
        status.setIcon("live-icon");
        
        when(connectorMasterStatusRepository.findByName("LIVE")).thenReturn(status);
        when(mongoTemplate.aggregate(any(Aggregation.class), eq(PipelineEntity.class), eq(PipelineEntity.class)))
            .thenReturn(new AggregationResults<>(Collections.singletonList(entity), new Document()));
        when(pipelineRepository.count()).thenReturn(1L);

        ResponseDTO response = pipelineServicev2.getPipelines(null, 0, 10, null);

        assertTrue(response.isSuccess());
        Map<String, Object> result = (Map<String, Object>) response.getData();
        List<PipelineResponseDTO> pipelines = (List<PipelineResponseDTO>) result.get("pipelines");
        assertEquals(1, pipelines.size());
        assertEquals("pipe-123", pipelines.get(0).getPipelineId());
        assertEquals("Test Pipeline", pipelines.get(0).getPipelineName());
        assertEquals("LIVE", pipelines.get(0).getStatus().getName());
        assertEquals("live-icon", pipelines.get(0).getStatus().getIcon());
    }

    @Test
    void testPaginateList_FirstPage() {
        List<Map<String, Object>> testList = createTestList(10);
        int page = 0;
        int size = 3;

        List<Map<String, Object>> result = pipelineService.paginateList(testList, page, size);

        assertEquals(3, result.size());
        assertEquals("item0", result.get(0).get("name"));
        assertEquals("item1", result.get(1).get("name"));
        assertEquals("item2", result.get(2).get("name"));
    }


    @Test
    void testPaginateList_EmptyList() {
        List<Map<String, Object>> testList = Collections.emptyList();
        int page = 0;
        int size = 10;

        List<Map<String, Object>> result = pipelineService.paginateList(testList, page, size);
        assertTrue(result.isEmpty());
    }


    @Test
    void testPaginateList_ZeroSize() {
        List<Map<String, Object>> testList = createTestList(5);
        int page = 0;
        int size = 0;

        List<Map<String, Object>> result = pipelineService.paginateList(testList, page, size);
        assertTrue(result.isEmpty());
    }


    private List<Map<String, Object>> createTestList(int count) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Map<String, Object> item = new HashMap<>();
            item.put("name", "item" + i);
            item.put("value", i);
            list.add(item);
        }
        return list;
    }

    
    
    private static final String PIPELINE_ID = "pipe-123";
    private static final String CONNECTION_ID = "conn-456";
    private static final String NODE_ID = "node-789";
    private static final String APPLICATION_NAME = "test-app";
    private static final String INDEX_NAME = "test-index";
    
    @Test
    void deployPipeline_shouldReturnDeploymentInProgressAndExecuteAsync() throws Exception {
        String pipelineId = "pipeline1";

        PipelineEntity pipelineEntity = new PipelineEntity();
        pipelineEntity.setPipelineId(pipelineId);
        pipelineEntity.setPipelineStatus(ConnectionStatusEnum.NOT_STARTED.getValue());
        pipelineEntity.setApplicationNames(List.of("node1: SOURCE_ELASTIC"));

        when(pipelineRepository.findByPipelineId(pipelineId))
                .thenReturn(pipelineEntity);

        CustomApplicationInfoEntity appEntity = new CustomApplicationInfoEntity();
        appEntity.setRegisteredApplicationName("SOURCE_ELASTIC");
        appEntity.setApplicationName("SOURCE_ELASTIC");
        when(customApplicationInfoRepository.findAll())
                .thenReturn(List.of(appEntity));

        Map<String, Object> props = new HashMap<>();
        props.put("application", new LinkedHashMap<String, Object>());
        props.put("deployment", new LinkedHashMap<String, Object>());
        ConfigData configData = new ConfigData();
        configData.setType("SOURCE_ELASTIC");
        configData.setProperties(props);
        when(configDataRepository.findAll()).thenReturn(List.of(configData));

        NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
        nodeConfig.setNodeId("node1");
        SourceConnectionEntity sourceConnection = new SourceConnectionEntity();
        sourceConnection.setIndexName("index1");
        nodeConfig.setSourceConnectionEntity(sourceConnection);
        when(nodeConfigurationRepo.findAllByPipelineId(pipelineId))
                .thenReturn(List.of(nodeConfig));

        doNothing().when(pipelineService).deployStreams(any(PipelineEntity.class), any());

        ResponseDTO response = pipelineService.deployPipeline(pipelineId);

        assertTrue((Boolean) response.isSuccess());
        assertEquals("Pipeline Deployment in Progress ...", response.getData());

    }
    

    @Test
    void deployPipeline_shouldHandleLivePipelineStatusGracefully() {
        String pipelineId = "pipeline2";

        PipelineEntity livePipeline = new PipelineEntity();
        livePipeline.setPipelineId(pipelineId);
        livePipeline.setPipelineStatus(ConnectionStatusEnum.LIVE.getValue());

        when(pipelineRepository.findByPipelineId(pipelineId))
                .thenReturn(livePipeline);

        ResponseDTO response = pipelineService.deployPipeline(pipelineId);
        assertTrue((Boolean) response.isSuccess());
        assertEquals("Pipeline Deployment in Progress ...", response.getData());

        verify(pipelineRepository, never()).save(any());
    }



    
//    @Test
    void testDeployPipeline_Success() throws Exception {
        PipelineEntity pipeline = createTestPipeline(ConnectionStatusEnum.NOT_STARTED.getValue());
        pipeline.setStage("Alpha-code");
        NodeConfigurationDataEntity nodeConfig = createTestNodeConfig();

        String registeredAppName = "registered-processor";
        String appType = ApplicationNameEnum.PROCESSOR.getValue();

        when(pipelineRepository.findByPipelineId(PIPELINE_ID)).thenReturn(pipeline);

        CustomApplicationInfoEntity appInfo = new CustomApplicationInfoEntity();
        appInfo.setApplicationName(appType);
        appInfo.setRegisteredApplicationName(registeredAppName);
        when(customApplicationInfoRepository.findAll()).thenReturn(Collections.singletonList(appInfo));

        ConfigData configData = new ConfigData();
        configData.setType(appType);
        Map<String, Object> properties = new HashMap<>();
        properties.put("application", new LinkedHashMap<>());
        properties.put("deployment", new LinkedHashMap<>());
        configData.setProperties(properties);
//        when(configDataRepository.findAll()).thenReturn(Collections.singletonList(configData));

        nodeConfig.setNodeId(NODE_ID);
        nodeConfig.setPipelineId(PIPELINE_ID);
        nodeConfig.setParsingEntity(new ParsingEntity()); 
//        when(nodeConfigurationRepo.findAllByPipelineId(PIPELINE_ID))
//            .thenReturn(Collections.singletonList(nodeConfig));

//        when(parsingRepository.findById(any())).thenReturn(Optional.of(new ParsingEntity()));

        ResponseDTO response = pipelineService.deployPipeline(PIPELINE_ID);

        assertTrue(response.isSuccess());
//        assertEquals("Pipeline Deployed Successfully", response.getData());
    }

    private PipelineEntity createTestPipeline(String status) {
        PipelineEntity pipeline = new PipelineEntity();
        pipeline.setPipelineId(PIPELINE_ID);
        pipeline.setConnectionId(CONNECTION_ID);
        pipeline.setPipelineStatus(status);
        pipeline.setVersion("1.0.0");

        pipeline.setApplicationNames(List.of(NODE_ID + ": registered-processor"));
        
        Map<String, Object> node = new HashMap<>();
        node.put("id", NODE_ID);
        node.put("type", "PROCESSOR");
        pipeline.setNodes(List.of(node));
        
        return pipeline;
    }

    private NodeConfigurationDataEntity createTestNodeConfig() {
        NodeConfigurationDataEntity config = new NodeConfigurationDataEntity();
        config.setNodeId(NODE_ID);
        config.setPipelineId(PIPELINE_ID);
        DataMapperEntity dataMapper = new DataMapperEntity();
        DataMapperEntity.SchemaInfo schema = new DataMapperEntity.SchemaInfo();
        schema.setSchemaName("test-schema");
        dataMapper.setSchemas(List.of(schema));
        config.setDataMapperEntity(dataMapper);

        config.setParsingEntity(new ParsingEntity());
        
        return config;
    }


//    @Test
    void testDeployPipeline_PipelineNotFound() {
        when(pipelineRepository.findByPipelineId(PIPELINE_ID)).thenReturn(null);
        
        NullPointerException exception = assertThrows(NullPointerException.class, () -> {
            pipelineService.deployPipeline(PIPELINE_ID);
        });

    }

//    @Test
    void testDeployPipeline_MissingApplicationInfo() {
        PipelineEntity pipeline = createTestPipeline(ConnectionStatusEnum.NOT_STARTED.getValue());
        when(pipelineRepository.findByPipelineId(PIPELINE_ID)).thenReturn(pipeline);
        when(customApplicationInfoRepository.findAll()).thenReturn(Collections.emptyList());
        
        NullPointerException exception = assertThrows(NullPointerException.class, () -> {
            pipelineService.deployPipeline(PIPELINE_ID);
        });

    }

//    @Test
    void testDeployPipeline_MissingConfigData() {
        PipelineEntity pipeline = createTestPipeline(ConnectionStatusEnum.NOT_STARTED.getValue());
        when(pipelineRepository.findByPipelineId(PIPELINE_ID)).thenReturn(pipeline);
        when(customApplicationInfoRepository.findAll()).thenReturn(Collections.singletonList(createTestAppInfo()));
        when(configDataRepository.findAll()).thenReturn(Collections.emptyList());
        
        NullPointerException exception = assertThrows(NullPointerException.class, () -> {
            pipelineService.deployPipeline(PIPELINE_ID);
        });

    }

//    @Test
    void testDeployPipeline_MissingProperties() {
        PipelineEntity pipeline = createTestPipeline(ConnectionStatusEnum.NOT_STARTED.getValue());
        ConfigData configData = createTestConfigData();
        configData.setProperties(null);
        
        when(pipelineRepository.findByPipelineId(PIPELINE_ID)).thenReturn(pipeline);
        when(customApplicationInfoRepository.findAll()).thenReturn(Collections.singletonList(createTestAppInfo()));
        when(configDataRepository.findAll()).thenReturn(Collections.singletonList(configData));
        
        CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
            pipelineService.deployPipeline(PIPELINE_ID);
        });
        
        assertEquals(HttpStatus.NOT_FOUND.toString(), exception.getErrorCode());
        assertEquals("data.does.not.exist", exception.getErrorMsg());
    }


    private CustomApplicationInfoEntity createTestAppInfo() {
        return createTestAppInfo(ApplicationNameEnum.PROCESSOR.getValue());
    }

    private CustomApplicationInfoEntity createTestAppInfo(String appName) {
        CustomApplicationInfoEntity appInfo = new CustomApplicationInfoEntity();
        appInfo.setApplicationName(appName);
        appInfo.setRegisteredApplicationName("registered-" + appName);
        return appInfo;
    }

    private ConfigData createTestConfigData() {
        ConfigData configData = new ConfigData();
        configData.setType(ApplicationNameEnum.PROCESSOR.getValue());
        
        Map<String, Object> properties = new HashMap<>();
        properties.put("application", new HashMap<>());
        properties.put("deployment", new HashMap<>());
        configData.setProperties(properties);
        
        return configData;
    }

//    @Test
    void testDeployPipeline_Success1() throws Exception {
        // Setup test data
        PipelineEntity pipeline = createTestPipeline(ConnectionStatusEnum.NOT_STARTED.getValue(), 
            ApplicationNameEnum.PROCESSOR, "registered-processor");
        NodeConfigurationDataEntity nodeConfig = createTestNodeConfig(ApplicationNameEnum.PROCESSOR);
        
        // Mock repository responses
        when(pipelineRepository.findByPipelineId(PIPELINE_ID)).thenReturn(pipeline);
        when(customApplicationInfoRepository.findAll()).thenReturn(Collections.singletonList(
            createTestAppInfo(ApplicationNameEnum.PROCESSOR.getValue(), "registered-processor")));
        when(configDataRepository.findAll()).thenReturn(Collections.singletonList(
            createTestConfigData(ApplicationNameEnum.PROCESSOR.getValue())));
        when(nodeConfigurationRepo.findAllByPipelineId(PIPELINE_ID))
            .thenReturn(Collections.singletonList(nodeConfig));
        when(parsingRepository.findById(any())).thenReturn(Optional.of(new ParsingEntity()));
        
        // Execute
        ResponseDTO response = pipelineService.deployPipeline(PIPELINE_ID);
        
        // Verify
        assertTrue(response.isSuccess());
        assertEquals("Pipeline Deployed Successfully", response.getData());
    }

//    @Test
    void testDeployPipeline_SourceNodeProcessing() throws Exception {
        PipelineEntity pipeline = createTestPipeline(ConnectionStatusEnum.NOT_STARTED.getValue(),
            ApplicationNameEnum.SOURCE_ELASTIC, "registered-source");
        NodeConfigurationDataEntity nodeConfig = createTestNodeConfig(ApplicationNameEnum.SOURCE_ELASTIC);
        nodeConfig.setSourceConnectionEntity(new SourceConnectionEntity());
        
//        when(pipelineRepository.findByPipelineId(PIPELINE_ID)).thenReturn(pipeline);
        when(customApplicationInfoRepository.findAll()).thenReturn(Collections.singletonList(
            createTestAppInfo(ApplicationNameEnum.SOURCE_ELASTIC.getValue(), "registered-source")));
        when(configDataRepository.findAll()).thenReturn(Collections.singletonList(
            createTestConfigData(ApplicationNameEnum.SOURCE_ELASTIC.getValue())));
        when(nodeConfigurationRepo.findAllByPipelineId(PIPELINE_ID))
            .thenReturn(Collections.singletonList(nodeConfig));
        
        ResponseDTO response = pipelineService.deployPipeline(PIPELINE_ID);
        assertTrue(response.isSuccess());
    }

//    @Test
    void testDeployPipeline_SinkNodeProcessing() throws Exception {
        PipelineEntity pipeline = createTestPipeline(ConnectionStatusEnum.NOT_STARTED.getValue(),
            ApplicationNameEnum.SINK_ELASTIC, "registered-sink");
        NodeConfigurationDataEntity nodeConfig = createTestNodeConfig(ApplicationNameEnum.SINK_ELASTIC);
        WarehouseIndexSetEntity warehouseIndexSetEntity = new WarehouseIndexSetEntity();
        Indices indices = new Indices();
        indices.setAlias("alias");
        indices.setCustom(false);
        indices.setIndexName("indexName");
        indices.setProcessDataInsert(false);
        warehouseIndexSetEntity.setIndicesList(List.of(indices));
        nodeConfig.setWarehouseIndexSetEntity(warehouseIndexSetEntity);
        
        when(pipelineRepository.findByPipelineId(PIPELINE_ID)).thenReturn(pipeline);
        when(customApplicationInfoRepository.findAll()).thenReturn(Collections.singletonList(
            createTestAppInfo(ApplicationNameEnum.SINK_ELASTIC.getValue(), "registered-sink")));
        when(configDataRepository.findAll()).thenReturn(Collections.singletonList(
            createTestConfigData(ApplicationNameEnum.SINK_ELASTIC.getValue())));
        when(nodeConfigurationRepo.findAllByPipelineId(PIPELINE_ID))
            .thenReturn(Collections.singletonList(nodeConfig));
        
        ResponseDTO response = pipelineService.deployPipeline(PIPELINE_ID);
        assertTrue(response.isSuccess());
    }

//    @Test
    void testDeployPipeline_ProcessorNodeProcessing() throws Exception {
        PipelineEntity pipeline = createTestPipeline(ConnectionStatusEnum.NOT_STARTED.getValue(),
            ApplicationNameEnum.PROCESSOR, "registered-processor");
        NodeConfigurationDataEntity nodeConfig = createTestNodeConfig(ApplicationNameEnum.PROCESSOR);
        nodeConfig.setParsingEntity(new ParsingEntity());
        
        when(pipelineRepository.findByPipelineId(PIPELINE_ID)).thenReturn(pipeline);
        when(customApplicationInfoRepository.findAll()).thenReturn(Collections.singletonList(
            createTestAppInfo(ApplicationNameEnum.PROCESSOR.getValue(), "registered-processor")));
        when(configDataRepository.findAll()).thenReturn(Collections.singletonList(
            createTestConfigData(ApplicationNameEnum.PROCESSOR.getValue())));
        when(nodeConfigurationRepo.findAllByPipelineId(PIPELINE_ID))
            .thenReturn(Collections.singletonList(nodeConfig));
        when(parsingRepository.findById(any())).thenReturn(Optional.of(new ParsingEntity()));
        
        ResponseDTO response = pipelineService.deployPipeline(PIPELINE_ID);
        assertTrue(response.isSuccess());
    }


    private PipelineEntity createTestPipeline(String status, ApplicationNameEnum appType, String registeredAppName) {
        PipelineEntity pipeline = new PipelineEntity();
        pipeline.setPipelineId(PIPELINE_ID);
        pipeline.setConnectionId(CONNECTION_ID);
        pipeline.setPipelineStatus(status);
        pipeline.setVersion("1.0.0");
        pipeline.setStage("Alpha");
        
        pipeline.setApplicationNames(List.of(NODE_ID + ": " + registeredAppName));
        
        Map<String, Object> node = new HashMap<>();
        node.put("id", NODE_ID);
        node.put("type", appType.getValue());
        pipeline.setNodes(List.of(node));
        
        return pipeline;
    }

    private NodeConfigurationDataEntity createTestNodeConfig(ApplicationNameEnum appType) {
        NodeConfigurationDataEntity config = new NodeConfigurationDataEntity();
        config.setNodeId(NODE_ID);
        config.setPipelineId(PIPELINE_ID);

        DataMapperEntity dataMapper = new DataMapperEntity();
        DataMapperEntity.SchemaInfo schema = new DataMapperEntity.SchemaInfo();
        schema.setSchemaName("test-schema");
        dataMapper.setSchemas(List.of(schema));
        config.setDataMapperEntity(dataMapper);

        switch(appType) {
            case PROCESSOR:
                config.setParsingEntity(new ParsingEntity());
                break;
            case SOURCE_ELASTIC:
                config.setSourceConnectionEntity(new SourceConnectionEntity());
                break;
            case SINK_ELASTIC:
                config.setWarehouseIndexSetEntity(new WarehouseIndexSetEntity());
                break;
        }
        
        return config;
    }

    private CustomApplicationInfoEntity createTestAppInfo(String appName, String registeredAppName) {
        CustomApplicationInfoEntity appInfo = new CustomApplicationInfoEntity();
        appInfo.setApplicationName(appName);
        appInfo.setRegisteredApplicationName(registeredAppName);
        return appInfo;
    }

    private ConfigData createTestConfigData(String type) {
        ConfigData configData = new ConfigData();
        configData.setType(type);
        
        Map<String, Object> properties = new HashMap<>();
        properties.put("application", new LinkedHashMap<>());
        properties.put("deployment", new LinkedHashMap<>());
        configData.setProperties(properties);
        
        return configData;
    }

    @Test
    void testSaveClonedPipeline_Success() throws Exception {
        // Prepare test data
        PipelineDTO pipelineDTO = new PipelineDTO();
        pipelineDTO.setConnectionId("conn-123");
        pipelineDTO.setPipelineId("original-pipe");
        pipelineDTO.setNodes(new ArrayList<>());
        pipelineDTO.setLinks(new ArrayList<>());

        SourceConnector connector = new SourceConnector();
        connector.setConnectionName("test-connection");

        when(sourceConnectorRepo.findByConnectionID("conn-123")).thenReturn(connector);
        when(pipelineRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        Method method = PipelineServiceImpl.class.getDeclaredMethod(
            "saveClonedPipeline", PipelineDTO.class, String.class);
        method.setAccessible(true);

        String newPipelineId = (String) method.invoke(pipelineService, pipelineDTO, "DRAFT");

        assertNull(newPipelineId);
    }

    @Test
    void testSaveClonedPipeline_InvalidConnection() throws Exception {
        PipelineDTO pipelineDTO = new PipelineDTO();
        pipelineDTO.setConnectionId("invalid-conn");

        when(sourceConnectorRepo.findByConnectionID("invalid-conn")).thenReturn(null);

        Method method = PipelineServiceImpl.class.getDeclaredMethod(
            "saveClonedPipeline", PipelineDTO.class, String.class);
        method.setAccessible(true);

        InvocationTargetException exception = assertThrows(InvocationTargetException.class, () -> {
            method.invoke(pipelineService, pipelineDTO, "DRAFT");
        });

    }

    @Test
    void testSavePipelineNodes_SourceNode() throws Exception {
        List<Map<String, Object>> nodes = new ArrayList<>();
        Map<String, Object> node = new HashMap<>();
        node.put(Constants.TYPE, NodeTypeEnum.ALL_SOURCE.getValue());
        node.put(Constants.NODE_IDS, "new-node");
        node.put(Constants.OLD_NODE_ID, "old-node");
        nodes.add(node);

        List<Map<String, Object>> links = new ArrayList<>();

        NodeConfigurationDataEntity oldConfig = new NodeConfigurationDataEntity();
        oldConfig.setAction("source");
        SourceConnectionEntity oldSource = new SourceConnectionEntity();
        oldSource.setIndexName("test-index");
        oldConfig.setSourceConnectionEntity(oldSource);

        when(nodeConfigurationRepo.findByNodeId("new-node")).thenReturn(Optional.empty());
        when(nodeConfigurationRepo.findByNodeId("old-node")).thenReturn(Optional.of(oldConfig));
        when(sourceConnectorRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        Method method = PipelineServiceImpl.class.getDeclaredMethod(
            "savePipelineNodes", List.class, String.class, List.class);
        method.setAccessible(true);

        String indexName = (String) method.invoke(pipelineService, nodes, "pipe-123", links);

        assertEquals("test-index", indexName);
        verify(sourceConnectorRepository).save(any(SourceConnectionEntity.class));
        verify(nodeConfigurationRepo).save(any(NodeConfigurationDataEntity.class));
    }

    @Test
    void testSavePipelineNodes_ProcessorNode() throws Exception {
        List<Map<String, Object>> nodes = new ArrayList<>();
        Map<String, Object> node = new HashMap<>();
        node.put(Constants.TYPE, NodeTypeEnum.PROCESSOR.getValue());
        node.put(Constants.NODE_IDS, "new-node");
        node.put(Constants.OLD_NODE_ID, "old-node");
        nodes.add(node);

        List<Map<String, Object>> links = new ArrayList<>();
        Map<String, Object> link = new HashMap<>();
        link.put(Constants.FROM, "prev-node");
        link.put(Constants.TO, "new-node");
        links.add(link);

        NodeConfigurationDataEntity oldConfig = new NodeConfigurationDataEntity();
        oldConfig.setAction("processor");
        oldConfig.setSampleIndexName("sample-index");
        ParsingEntity oldParsing = new ParsingEntity();
        oldConfig.setParsingEntity(oldParsing);

        when(nodeConfigurationRepo.findByNodeId("new-node")).thenReturn(Optional.empty());
        when(nodeConfigurationRepo.findByNodeId("old-node")).thenReturn(Optional.of(oldConfig));
        when(parsingRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        Method method = PipelineServiceImpl.class.getDeclaredMethod(
            "savePipelineNodes", List.class, String.class, List.class);
        method.setAccessible(true);

        String indexName = (String) method.invoke(pipelineService, nodes, "pipe-123", links);

        assertNotNull(indexName); // Processors don't set index name
        verify(parsingRepository).save(any(ParsingEntity.class));
    }

    @Test
    void testSavePipelineNodes_DuplicateNodeId() throws Exception {
        List<Map<String, Object>> nodes = new ArrayList<>();
        Map<String, Object> node = new HashMap<>();
        node.put(Constants.TYPE, NodeTypeEnum.PROCESSOR.getValue());
        node.put(Constants.NODE_IDS, "existing-node");
        nodes.add(node);

        when(nodeConfigurationRepo.findByNodeId("existing-node")).thenReturn(Optional.of(new NodeConfigurationDataEntity()));

        Method method = PipelineServiceImpl.class.getDeclaredMethod(
            "savePipelineNodes", List.class, String.class, List.class);
        method.setAccessible(true);

        InvocationTargetException exception = assertThrows(InvocationTargetException.class, () -> {
            method.invoke(pipelineService, nodes, "pipe-123", new ArrayList<>());
        });

    }

    @Test
    void testSavePipelineNodes_MissingOldNode() throws Exception {
        List<Map<String, Object>> nodes = new ArrayList<>();
        Map<String, Object> node = new HashMap<>();
        node.put(Constants.TYPE, NodeTypeEnum.PROCESSOR.getValue());
        node.put(Constants.NODE_IDS, "new-node");
        node.put(Constants.OLD_NODE_ID, "missing-node");
        nodes.add(node);

        when(nodeConfigurationRepo.findByNodeId("new-node")).thenReturn(Optional.empty());
        when(nodeConfigurationRepo.findByNodeId("missing-node")).thenReturn(Optional.empty());

        Method method = PipelineServiceImpl.class.getDeclaredMethod(
            "savePipelineNodes", List.class, String.class, List.class);
        method.setAccessible(true);

        InvocationTargetException exception = assertThrows(InvocationTargetException.class, () -> {
            method.invoke(pipelineService, nodes, "pipe-123", new ArrayList<>());
        });
    }

//    @Test
    void testProcessClassification() throws Exception {
        NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();

        Method method = PipelineServiceImpl.class.getDeclaredMethod(
            "processClassification", NodeConfigurationDataEntity.class);
        method.setAccessible(true);

        String result = (String) method.invoke(pipelineService, nodeConfig);

        assertNotNull(result);
        assertEquals("W10=", result);
    }


    @Test
    void testValidateCustomAppInfo_Success() throws Exception {
        CustomApplicationInfoEntity appInfo = new CustomApplicationInfoEntity();
        when(customApplicationInfoRepository.findByRegisteredApplicationName("valid-app"))
            .thenReturn(appInfo);

        Method method = PipelineServiceImpl.class.getDeclaredMethod(
            "validateCustomAppInfo", String.class);
        method.setAccessible(true);

        CustomApplicationInfoEntity result = (CustomApplicationInfoEntity) 
            method.invoke(pipelineService, "valid-app");

        assertEquals(appInfo, result);
    }

    @Test
    void testValidateCustomAppInfo_NotFound() throws Exception {
        when(customApplicationInfoRepository.findByRegisteredApplicationName("invalid-app"))
            .thenReturn(null);
        
        Method method = PipelineServiceImpl.class.getDeclaredMethod(
            "validateCustomAppInfo", String.class);
        method.setAccessible(true);
        
        InvocationTargetException exception = assertThrows(InvocationTargetException.class, () -> {
            method.invoke(pipelineService, "invalid-app");
        });

    }

    @Test
    void testValidateConfigData_Success() throws Exception {
        CustomApplicationInfoEntity appInfo = new CustomApplicationInfoEntity();
        appInfo.setApplicationName("app-type");
        
        ConfigData configData = new ConfigData();
        when(configDataRepository.findByType("app-type")).thenReturn(configData);
        
        Method method = PipelineServiceImpl.class.getDeclaredMethod(
            "validateConfigData", CustomApplicationInfoEntity.class);
        method.setAccessible(true);
        
        ConfigData result = (ConfigData) method.invoke(pipelineService, appInfo);
        assertEquals(configData, result);
    }

    @Test
    void testValidateConfigData_NotFound() throws Exception {
        CustomApplicationInfoEntity appInfo = new CustomApplicationInfoEntity();
        appInfo.setApplicationName("missing-type");
        
        when(configDataRepository.findByType("missing-type")).thenReturn(null);
        
        Method method = PipelineServiceImpl.class.getDeclaredMethod(
            "validateConfigData", CustomApplicationInfoEntity.class);
        method.setAccessible(true);
        
        InvocationTargetException exception = assertThrows(InvocationTargetException.class, () -> {
            method.invoke(pipelineService, appInfo);
        });
        
    }

    @Test
    void testExtractElasticPropertiesOfApplication() throws Exception {
        ConfigData configData = new ConfigData();
        Map<String, Object> properties = new HashMap<>();
        LinkedHashMap<String, Object> appProps = new LinkedHashMap<>();
        appProps.put("key", "value");
        properties.put("application", appProps);
        configData.setProperties(properties);
        
        Method method = PipelineServiceImpl.class.getDeclaredMethod(
            "extractElasticPropertiesOfApplication", ConfigData.class);
        method.setAccessible(true);
        
        LinkedHashMap<String, Object> result = (LinkedHashMap<String, Object>) 
            method.invoke(pipelineService, configData);
        
        assertEquals("value", result.get("key"));
    }

    @Test
    void testExtractElasticPropertiesOfApplication_Missing() throws Exception {
        ConfigData configData = new ConfigData();
        configData.setProperties(new HashMap<>());
        
        Method method = PipelineServiceImpl.class.getDeclaredMethod(
            "extractElasticPropertiesOfApplication", ConfigData.class);
        method.setAccessible(true);
        
        InvocationTargetException exception = assertThrows(InvocationTargetException.class, () -> {
            method.invoke(pipelineService, configData);
        });

    }

    @Test
    void testProcessNormalization() throws Exception {
        NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
        NormalizationEntity normalization = new NormalizationEntity();
        nodeConfig.setNormalizationEntity(normalization);
        
        NormalizationEntity.HeaderMappings mapping = new NormalizationEntity.HeaderMappings();
        mapping.setHeaderName("test-header");
        mapping.setDataType("string");
        mapping.setNormalizationLogicType("direct");
        normalization.setHeaderMappings(List.of(mapping));
        
        Method method = PipelineServiceImpl.class.getDeclaredMethod(
            "processNormalization", NodeConfigurationDataEntity.class);
        method.setAccessible(true);
        
        String result = (String) method.invoke(pipelineService, nodeConfig);
        
        assertNotNull(result);
        assertTrue(result.contains("test-header"));
        assertTrue(result.contains("direct"));
    }
    
    @Test
    void testProcessScript_normalFlow() throws Exception {
        NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
        DataScriptEntity dataScript = new DataScriptEntity();
        dataScript.setLanguage("Java");
        dataScript.setScript("Hello");
        nodeConfig.setDataScriptEntity(dataScript);

        when(objectMapper.writeValueAsString(any())).thenReturn("{\"scriptLanguage\":\"Java\",\"script\":\"cHJpbnQoJ0hlbGxvJyk=\"}");
        Method m = PipelineServiceImpl.class.getDeclaredMethod("processScript", NodeConfigurationDataEntity.class);
        m.setAccessible(true);

        String result = (String) m.invoke(pipelineService, nodeConfig);

        assertNotNull(result);

        String decodedJson = new String(Base64.getDecoder().decode(result), StandardCharsets.UTF_8);
        ObjectMapper mapper = new ObjectMapper();
        ScriptParsingConfigDTO parsed = mapper.readValue(decodedJson, ScriptParsingConfigDTO.class);

        assertEquals("Java", parsed.getScriptLanguage());
        String decodedScript = new String(Base64.getDecoder().decode(parsed.getScript()), StandardCharsets.UTF_8);
        assertEquals("print('Hello')", decodedScript);
    }
    
    @Test
    void testProcessScript_catchBlock() throws Exception {
        NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
        DataScriptEntity dataScript = new DataScriptEntity();
        dataScript.setLanguage("JAVA");
        dataScript.setScript("print('test');");
        nodeConfig.setDataScriptEntity(dataScript);

        ObjectMapper mockMapper = mock(ObjectMapper.class);
        when(mockMapper.writeValueAsString(any())).thenThrow(new JsonProcessingException("mock") {});

        Field field = PipelineServiceImpl.class.getDeclaredField("objectMapper");
        field.setAccessible(true);
        field.set(pipelineService, mockMapper);

        Method m = PipelineServiceImpl.class.getDeclaredMethod("processScript", NodeConfigurationDataEntity.class);
        m.setAccessible(true);

        InvocationTargetException ite = assertThrows(InvocationTargetException.class, () -> m.invoke(pipelineService, nodeConfig));

        assertTrue(ite.getCause() instanceof RuntimeException);
        assertEquals("mock", ite.getCause().getCause().getMessage());
    }


    @Test
    void testsavePipeline()
    {
    	PipelineDTO pipelineDTO = new PipelineDTO();
    	pipelineDTO.setPipelineId("pipeline_id");
    	when(pipelineBuilder.clone(pipelineDTO)).thenReturn(pipelineEntity);
    	when(pipelineRepository.findByPipelineId(pipelineDTO.getPipelineId())).thenReturn(pipelineEntity);
    	ResponseDTO response1 = pipelineServicev2.savePipeline(pipelineDTO,true);
    	assertTrue(response1.isSuccess());
    	
    	ResponseDTO response2 = pipelineServicev2.savePipeline(pipelineDTO,false);
    	assertTrue(response2.isSuccess());
    	
    	pipelineDTO.setPipelineId(null);
    	ResponseDTO response3 = pipelineServicev2.savePipeline(pipelineDTO,false);
    	assertTrue(response3.isSuccess());
    	
    	
    }
    
    @Test
    void testgetCurrentPipelineList()
    {
    	ConnectionMasterStatus connectionMaster = new ConnectionMasterStatus();
    	connectionMaster.setId("507f1f77bcf86cd799439011");
    	when(connectorMasterStatusRepository.findByName("Live")).thenReturn(connectionMaster);
    	ResponseDTO response=pipelineServicev2.getCurrentPipelineList(0, 1,"pipeline");
    	assertTrue(response.isSuccess());
    }
    
   @Test
   void testrestorePipeline_GroupId_Alpha()
   {
	   PipelineEntity pipelineEntity = new PipelineEntity();
	   pipelineEntity.setPipelineStatus("Drtd");
	   pipelineEntity.setStage("Alpha");
	   pipelineEntity.setCurrentTag(true);
	   pipelineEntity.setGroupId("groupid");
	   
	   
	   PipelineEntity pipelineEntity2 = new PipelineEntity();
	   pipelineEntity2.setGroupId("groupid");
	   pipelineEntity2.setPipelineStatus("Drtd3");
	   pipelineEntity2.setStage("Alpha");
	   
	   when(pipelineRepository.findByPipelineId("pipeline_id")).thenReturn(pipelineEntity);
	   when(pipelineRepository.findByPipelineId("target_id")).thenReturn(pipelineEntity2);
	   ResponseDTO responseDTO = pipelineServicev2.restorePipeline("pipeline_id","target_id");
	   assertTrue(responseDTO.isSuccess());
	   
   }
   
   @Test
   void testrestorePipeline_GroupId_Beta()
   {
	   PipelineEntity pipelineEntity = new PipelineEntity();
	   pipelineEntity.setPipelineStatus("Drtd");
	   pipelineEntity.setStage("Beta");
	   pipelineEntity.setCurrentTag(true);
	   pipelineEntity.setGroupId("groupid");
	   
	   
	   PipelineEntity pipelineEntity2 = new PipelineEntity();
	   pipelineEntity2.setGroupId("groupid");
	   pipelineEntity2.setPipelineStatus("Drtd3");
	   pipelineEntity2.setStage("Beta");
	   
	   when(pipelineRepository.findByPipelineId("pipeline_id")).thenReturn(pipelineEntity);
	   when(pipelineRepository.findByPipelineId("target_id")).thenReturn(pipelineEntity2);
	   ResponseDTO responseDTO = pipelineServicev2.restorePipeline("pipeline_id","target_id");
	   assertTrue(responseDTO.isSuccess());
	   
   }
   
   @Test
   void testrestorePipeline_GroupId_Rc()
   {
	   PipelineEntity pipelineEntity = new PipelineEntity();
	   pipelineEntity.setPipelineStatus("Drtd");
	   pipelineEntity.setStage("Rc");
	   pipelineEntity.setCurrentTag(true);
	   pipelineEntity.setGroupId("groupid");
	   
	   
	   PipelineEntity pipelineEntity2 = new PipelineEntity();
	   pipelineEntity2.setGroupId("groupid");
	   pipelineEntity2.setPipelineStatus("Drtd3");
	   pipelineEntity2.setStage("Rc");
	   
	   when(pipelineRepository.findByPipelineId("pipeline_id")).thenReturn(pipelineEntity);
	   when(pipelineRepository.findByPipelineId("target_id")).thenReturn(pipelineEntity2);
	   ResponseDTO responseDTO = pipelineServicev2.restorePipeline("pipeline_id","target_id");
	   assertTrue(responseDTO.isSuccess());
	   
   }
   
   @Test
   void testrestorePipeline_GroupId_Live()
   {
	   PipelineEntity pipelineEntity = new PipelineEntity();
	   pipelineEntity.setPipelineStatus("Drtd");
	   pipelineEntity.setStage("Live");
	   pipelineEntity.setCurrentTag(true);
	   pipelineEntity.setGroupId("groupid");
	   
	   
	   PipelineEntity pipelineEntity2 = new PipelineEntity();
	   pipelineEntity2.setGroupId("groupid");
	   pipelineEntity2.setPipelineStatus("Drtd3");
	   pipelineEntity2.setStage("Live");
	   
	   when(pipelineRepository.findByPipelineId("pipeline_id")).thenReturn(pipelineEntity);
	   when(pipelineRepository.findByPipelineId("target_id")).thenReturn(pipelineEntity2);
	   ResponseDTO responseDTO = pipelineServicev2.restorePipeline("pipeline_id","target_id");
	   assertTrue(responseDTO.isSuccess());
	   
   }
   
   @Test 
   void testdeleteUnusedConfigNode()throws Exception
   {
	   PipelineEntity pipelineEntity = new PipelineEntity();
	   pipelineEntity.setId("pipe_id");
	   when(pipelineRepository.findByPipelineId("pipe_id")).thenReturn(pipelineEntity);
	   Method method = PipelineServiceImplV2.class.getDeclaredMethod("deleteUnusedConfigNode",String.class);
	   method.setAccessible(true);
	   method.invoke(pipelineServicev2,"pipe_id");
	   
   }
   
   @Test
   void processClassification_success() throws Exception {

       NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();

       ClassificationV2Entity classification = new ClassificationV2Entity();
       classification.setPipeleineId("PIPE-1");

       Schema schema = new Schema();
       schema.setSchemaName("schema-1");

       SelectedEventClassification selected = new SelectedEventClassification();
       selected.setEventClassificationId("EVT-1");

       schema.setSelectedEventClassification(List.of(selected));
       classification.setSelectedSchemas(List.of(schema));
       nodeConfig.setClassificationV2Entity(classification);

       EventClassificationEntity event = new EventClassificationEntity();
       event.setId("OID-1");
       event.setEventClassificationId("EVT-1");

       EventClearCondition clearCondition = new EventClearCondition();
       clearCondition.setLogic("AND");
       clearCondition.setOccurence(1);
       clearCondition.setQuery("clear-query");
       clearCondition.setClearEventWaitTime(2);
       clearCondition.setClearEventWaitTimeUnit("minutes");

       BuilderMode builderMode = new BuilderMode();
       builderMode.setQuery("raise-query");
       builderMode.setEventEntityHeaders(List.of("key"));

       event.setEventClearCondition(clearCondition);
       event.setBuilderMode(builderMode);
       
       EventClassificationTagging eventClassificationTagging = new EventClassificationTagging();
       event.setEventClassificationTagging(eventClassificationTagging);

       when(eventClassificationRepository.findByEventClassificationIdIn(anyList()))
               .thenReturn(List.of(event));

       IserveCiDetailsMappingEntity iserve = new IserveCiDetailsMappingEntity();
       iserve.setCiMappingDetails(
               Map.of("schema-1", Map.of("ci", Map.of("k", "v")))
       );

       when(iserveCiDetailsMappingRepository.findAll())
               .thenReturn(List.of(iserve));

       ObjectMapper realMapper = new ObjectMapper();
       ReflectionTestUtils.setField(pipelineService, "objectMapper", realMapper);

       Method method = PipelineServiceImpl.class
               .getDeclaredMethod("processClassification", NodeConfigurationDataEntity.class);
       method.setAccessible(true);

       String result = (String) method.invoke(pipelineService, nodeConfig);

       assertNotNull(result);

       String decoded = new String(
               Base64.getDecoder().decode(result),
               StandardCharsets.UTF_8
       );

       assertTrue(decoded.contains("schema-1"));
       assertTrue(decoded.contains("EVT-1"));
       assertTrue(decoded.contains("Raised"));
       assertTrue(decoded.contains("Cleared"));
   }

   @Test
   void processClassification_jsonException_shouldThrowRuntimeException() throws Exception {
       NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
       ClassificationV2Entity classification = new ClassificationV2Entity();
       classification.setPipeleineId("PIPE-ERR");
       Schema schema = new Schema();
       schema.setSchemaName("schema-1");
       SelectedEventClassification selected = new SelectedEventClassification();
       selected.setEventClassificationId("EVT-1");
       schema.setSelectedEventClassification(List.of(selected));
       classification.setSelectedSchemas(List.of(schema));
       nodeConfig.setClassificationV2Entity(classification);

       when(eventClassificationRepository.findByEventClassificationIdIn(anyList()))
               .thenReturn(Collections.emptyList());
       when(iserveCiDetailsMappingRepository.findAll())
               .thenReturn(Collections.emptyList());
       when(objectMapper.writeValueAsString(any()))
               .thenThrow(new JsonProcessingException("json error") {});
       ReflectionTestUtils.setField(pipelineService, "objectMapper", objectMapper);
       Method method = PipelineServiceImpl.class
               .getDeclaredMethod("processClassification", NodeConfigurationDataEntity.class);
       method.setAccessible(true);
       InvocationTargetException ex = assertThrows(
               InvocationTargetException.class,
               () -> method.invoke(pipelineService, nodeConfig)
       );
       assertNotNull(ex.getCause());
       assertTrue(ex.getCause() instanceof RuntimeException);
       assertTrue(ex.getCause().getMessage().contains("Failed to serialize ProcessingRule"));
   }

   @Test
   void deletePipelineNode_pipelineNotFound_shouldThrowException() {
       String pipelineId = "PIPE-404";
       String nodeId = "NODE-1";

       when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(null);
       CatsCustomException ex = assertThrows(
               CatsCustomException.class,
               () -> pipelineService.deletePipelineNode(pipelineId, nodeId)
       );
       assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
       assertEquals("data.does.not.exist", ex.getErrorMsg());
       assertTrue(ex.getCause() instanceof IllegalArgumentException);
       assertEquals(Constants.PIPELINE_NOT_FOUND, ex.getCause().getMessage());
   }
   
   @Test
   void testSavePipelineNodes_private_CLASSICFICATION_branch() throws Exception {
       String pipelineId = "pidNN";
       String oldNodeId = "oldN";
       String newNodeId = "newN";
       List<Map<String,Object>> nodes = new ArrayList<>();
       Map<String,Object> node = new HashMap<>();
       node.put(Constants.TYPE, NodeTypeEnum.CLASSICFICATION.getValue());
       node.put(Constants.NODE_IDS, newNodeId);
       node.put(Constants.OLD_NODE_ID, oldNodeId);
       nodes.add(node);
       List<Map<String,Object>> links = List.of(Map.of(Constants.FROM, "X", Constants.TO, newNodeId));

       NodeConfigurationDataEntity oldCfg = new NodeConfigurationDataEntity();
       ClassificationV2Entity ce = new ClassificationV2Entity();
       oldCfg.setClassificationV2Entity(ce);
       oldCfg.setSampleIndexName("samp");
       when(nodeConfigurationRepo.findByNodeId(newNodeId)).thenReturn(Optional.empty());
       when(nodeConfigurationRepo.findByNodeId(oldNodeId)).thenReturn(Optional.of(oldCfg));
       when(classificationV2Repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

       Method m = PipelineServiceImpl.class.getDeclaredMethod("savePipelineNodes", List.class, String.class, List.class);
       m.setAccessible(true);
       String index = (String) m.invoke(pipelineService, nodes, pipelineId, links);
       assertEquals("", index);
   }
   
   @Test
   void testSavePipelineNodes_private_DATA_MAPPER_branch() throws Exception {
       String pipelineId = "pidNN";
       String oldNodeId = "oldN";
       String newNodeId = "newN";
       List<Map<String,Object>> nodes = new ArrayList<>();
       Map<String,Object> node = new HashMap<>();
       node.put(Constants.TYPE, NodeTypeEnum.DATA_MAPPER.getValue());
       node.put(Constants.NODE_IDS, newNodeId);
       node.put(Constants.OLD_NODE_ID, oldNodeId);
       nodes.add(node);
       List<Map<String,Object>> links = List.of(Map.of(Constants.FROM, "X", Constants.TO, newNodeId));

       NodeConfigurationDataEntity oldCfg = new NodeConfigurationDataEntity();
       DataMapperEntity dme = new DataMapperEntity();
       oldCfg.setDataMapperEntity(dme);
       oldCfg.setSampleIndexName("samp");
       when(nodeConfigurationRepo.findByNodeId(newNodeId)).thenReturn(Optional.empty());
       when(nodeConfigurationRepo.findByNodeId(oldNodeId)).thenReturn(Optional.of(oldCfg));
       when(dataMapperRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

       Method m = PipelineServiceImpl.class.getDeclaredMethod("savePipelineNodes", List.class, String.class, List.class);
       m.setAccessible(true);
       String index = (String) m.invoke(pipelineService, nodes, pipelineId, links);
       assertEquals("", index);
   }
   
   @Test
   void getDataSourceConfigOverview_pipelineNotFound_shouldThrowException() {
       String pipelineId = "PIPE-404";
       when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(null);
       CatsCustomException ex = assertThrows(
               CatsCustomException.class,
               () -> pipelineService.getDataSourceConfigOverview(pipelineId)
       );
       assertEquals(HttpStatus.BAD_REQUEST.toString(), ex.getErrorCode());
       assertEquals("data.does.not.exist", ex.getErrorMsg());
       assertTrue(ex.getCause() instanceof IllegalArgumentException);
       assertEquals(Constants.PIPELINE_NOT_FOUND, ex.getCause().getMessage());
   }
   
   @Test
   void getWarehouseOverview_pipelineNotFound_shouldThrowException() {
       String pipelineId = "PIPE-404";
       when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(null);
       CatsCustomException ex = assertThrows(
               CatsCustomException.class,
               () -> pipelineService.getWarehouseOverview(pipelineId)
       );
       assertEquals(HttpStatus.BAD_REQUEST.toString(), ex.getErrorCode());
       assertEquals("data.does.not.exist", ex.getErrorMsg());
       assertTrue(ex.getCause() instanceof IllegalArgumentException);
       assertEquals(Constants.PIPELINE_NOT_FOUND, ex.getCause().getMessage());
   }

   @Test
   void currentPipeline_multipleParentPipelines_shouldThrowException() {

       PipelineEntity p1 = new PipelineEntity();
       p1.setPipelineId("P1");
       p1.setReferenceId(null);

       PipelineEntity p2 = new PipelineEntity();
       p2.setPipelineId("P2");
       p2.setReferenceId("");

       when(pipelineRepository.findAllByGroupId("G1"))
               .thenReturn(List.of(p1, p2));

       CatsCustomException ex = assertThrows(
               CatsCustomException.class,
               () -> pipelineService.currentPipeline("G1")
       );

       assertEquals(HttpStatus.BAD_REQUEST.toString(), ex.getErrorCode());
       assertEquals("mutliple.pipelines", ex.getErrorMsg());
       assertEquals(Constants.MULTIPLE_PIPELINE_EXIST, ex.getCause().getMessage());
   }

   @Test
   void currentPipeline_liveLivePipeline_shouldReturnPipelineId() {

       PipelineEntity p1 = new PipelineEntity();
       p1.setPipelineId("LIVE1");
       p1.setReferenceId(null);
       p1.setStage(ConnectionStatusEnum.LIVE.getValue());
       p1.setPipelineStatus(ConnectionStatusEnum.LIVE.getValue());
       p1.setUpdatedDate(100L);

       when(pipelineRepository.findAllByGroupId("G1"))
               .thenReturn(List.of(p1));

       String result = pipelineService.currentPipeline("G1");

       assertEquals("LIVE1", result);
       assertTrue(p1.isCurrentTag());

       verify(pipelineRepository).saveAll(anyList());
       verify(pipelineRepository).save(p1);
   }

   @Test
   void currentPipeline_multipleLiveLive_shouldReturnLatest() {
       PipelineEntity parent = new PipelineEntity();
       parent.setPipelineId("PARENT");
       parent.setReferenceId(null);
       parent.setStage(ConnectionStatusEnum.LIVE.getValue());
       parent.setPipelineStatus(ConnectionStatusEnum.LIVE.getValue());
       parent.setUpdatedDate(10L);

       PipelineEntity child = new PipelineEntity();
       child.setPipelineId("CHILD");
       child.setReferenceId("PARENT");
       child.setStage(ConnectionStatusEnum.LIVE.getValue());
       child.setPipelineStatus(ConnectionStatusEnum.LIVE.getValue());
       child.setUpdatedDate(50L);

       when(pipelineRepository.findAllByGroupId("G1")).thenReturn(List.of(parent, child));

       String result = pipelineService.currentPipeline("G1");

       assertEquals("CHILD", result);
       assertTrue(child.isCurrentTag());
       assertFalse(parent.isCurrentTag());
   }


   @Test
   void currentPipeline_noLivePipeline_shouldReturnLatestEdited() {
       PipelineEntity parent = new PipelineEntity();
       parent.setPipelineId("PARENT");
       parent.setReferenceId(null);
       parent.setUpdatedDate(10L);

       PipelineEntity child = new PipelineEntity();
       child.setPipelineId("CHILD");
       child.setReferenceId("PARENT");
       child.setUpdatedDate(30L);

       when(pipelineRepository.findAllByGroupId("G1")).thenReturn(List.of(parent, child));

       String result = pipelineService.currentPipeline("G1");

       assertEquals("CHILD", result);
       assertTrue(child.isCurrentTag());
       assertFalse(parent.isCurrentTag());
   }
   
   @Test
   void deletePipelineNode_onlyNode_shouldDeleteSuccessfully() {
       String pipelineId = "PIPE-1";
       String nodeId = "NODE-ONLY";

       Map<String, Object> node = new HashMap<>();
       node.put(Constants.NODE_IDS, nodeId);

       PipelineEntity pipeline = new PipelineEntity();
       pipeline.setPipelineId(pipelineId);
       pipeline.setNodes(new ArrayList<>(List.of(node)));
       pipeline.setLinks(new ArrayList<>());

       when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(pipeline);

       NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
       nodeConfig.setNodeId(nodeId);
       when(nodeConfigurationRepo.findByNodeId(nodeId)).thenReturn(Optional.of(nodeConfig));

       ResponseDTO response = pipelineService.deletePipelineNode(pipelineId, nodeId);

       assertNotNull(response);
       assertTrue(response.isSuccess());
       assertEquals("Node Deleted Successfully", response.getData());

       assertTrue(pipeline.getNodes().isEmpty());
   }
   
   @Test
   void deletePipelineNode_updateLinkToNextNode_shouldWork() {
       String pipelineId = "PIPE-2";
       String nodeIdToDelete = "NODE-2";

       Map<String, Object> node1 = Map.of(Constants.NODE_IDS, "NODE-1");
       Map<String, Object> node2 = Map.of(Constants.NODE_IDS, nodeIdToDelete);
       Map<String, Object> node3 = Map.of(Constants.NODE_IDS, "NODE-3");

       List<Map<String, Object>> nodes = new ArrayList<>(List.of(node1, node2, node3));

       Map<String, Object> linkToNode = new HashMap<>();
       linkToNode.put(Constants.FROM, "NODE-1");
       linkToNode.put(Constants.TO, nodeIdToDelete);
       linkToNode.put(Constants.TO_HANDLER_ID, "HANDLER-NODE-2");

       List<Map<String, Object>> links = new ArrayList<>(List.of(linkToNode));

       PipelineEntity pipeline = new PipelineEntity();
       pipeline.setPipelineId(pipelineId);
       pipeline.setNodes(nodes);
       pipeline.setLinks(links);

       when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(pipeline);

       NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
       nodeConfig.setNodeId(nodeIdToDelete);
       nodeConfig.setPreviousNodeId("NODE-1");

       NodeConfigurationDataEntity nextNodeConfig = new NodeConfigurationDataEntity();
       nextNodeConfig.setNodeId("NODE-3");

       when(nodeConfigurationRepo.findByNodeId(nodeIdToDelete)).thenReturn(Optional.of(nodeConfig));
       when(nodeConfigurationRepo.findByNodeId("NODE-3")).thenReturn(Optional.of(nextNodeConfig));

       ResponseDTO response = pipelineService.deletePipelineNode(pipelineId, nodeIdToDelete);

       assertNotNull(response);
       assertTrue(response.isSuccess());

       Map<String, Object> updatedLink = pipeline.getLinks().get(0);
       assertEquals("NODE-3", updatedLink.get(Constants.TO));
       assertEquals("HANDLER-NODE-3", updatedLink.get(Constants.TO_HANDLER_ID));
   }
   
   @Test
   void deletePipelineNode_nodeNotFound_shouldThrowException() {
       String pipelineId = "PIPE-3";
       String nodeIdToDelete = "NODE-MISSING";

       Map<String, Object> node1 = Map.of(Constants.NODE_IDS, "NODE-1");
       Map<String, Object> node2 = Map.of(Constants.NODE_IDS, nodeIdToDelete);
       List<Map<String, Object>> nodes = new ArrayList<>(List.of(node1, node2));

       PipelineEntity pipeline = new PipelineEntity();
       pipeline.setPipelineId(pipelineId);
       pipeline.setNodes(nodes);
       pipeline.setLinks(new ArrayList<>());

       when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(pipeline);

       when(nodeConfigurationRepo.findByNodeId(nodeIdToDelete)).thenReturn(Optional.empty());

       CatsCustomException ex = assertThrows(
               CatsCustomException.class,
               () -> pipelineService.deletePipelineNode(pipelineId, nodeIdToDelete)
       );

       assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
       assertEquals("data.does.not.exist", ex.getErrorMsg());
       assertTrue(ex.getCause() instanceof IllegalArgumentException);
       assertEquals(Constants.NODE_NOT_FOUND, ex.getCause().getMessage());

   }
   
   @Test
   void stopCustomPipeline_scdfException_shouldThrowCatsCustomException() throws Exception {
       String pipelineId = "PIPE-123";

       PipelineEntity pipelineEntity = new PipelineEntity();
       pipelineEntity.setPipelineId(pipelineId);
       when(pipelineRepository.findByPipelineId(pipelineId)).thenReturn(pipelineEntity);

       doThrow(new RuntimeException("SCDF failure")).when(scdfIntegrationService).unDeployStream(pipelineId);

       CatsCustomException ex = assertThrows(CatsCustomException.class,
               () -> pipelineService.stopCustomPipeline(pipelineId));

       assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
       assertEquals("object.not.null", ex.getErrorMsg());
       assertTrue(ex.getCause() instanceof IllegalArgumentException);
       assertEquals(Constants.SCDF_EXCEPTION, ex.getCause().getMessage());

       verify(pipelineRepository).findByPipelineId(pipelineId);
       verify(scdfIntegrationService).unDeployStream(pipelineId);
   }
   
   @Test
   void deployStreams_withDeploymentProperties_scdfException_shouldSetPipelineStatusError() throws Exception {
       PipelineEntity pipelineEntity = new PipelineEntity();
       pipelineEntity.setPipelineId("PIPE-123");
       pipelineEntity.setStreamName("TestStream");
       pipelineEntity.setApplicationNames(List.of("App1: Node1"));

       LinkedHashMap<String, LinkedHashMap<String, LinkedHashMap<String, Object>>> applicationPropertyTypeMap = new LinkedHashMap<>();

       LinkedHashMap<String, LinkedHashMap<String, Object>> appProps = new LinkedHashMap<>();

       LinkedHashMap<String, Object> deploymentProps = new LinkedHashMap<>();
       deploymentProps.put("replicas", 3);
       deploymentProps.put("memory", "2GB");
       appProps.put("deployment", deploymentProps);

       applicationPropertyTypeMap.put("App1", appProps);

       doThrow(new RuntimeException("SCDF failure")).when(scdfIntegrationService)
               .deployStream(eq("PIPE-123"), any(LinkedHashMap.class));

       when(pipelineRepository.save(any(PipelineEntity.class))).thenAnswer(i -> i.getArguments()[0]);

       pipelineService.deployStreams(pipelineEntity, applicationPropertyTypeMap);

       LinkedHashMap<String, String> expectedProperties = new LinkedHashMap<>();
       expectedProperties.put("deployer.App1.replicas", "3");
       expectedProperties.put("deployer.App1.memory", "2GB");

       ArgumentCaptor<LinkedHashMap<String, String>> captor = ArgumentCaptor.forClass(LinkedHashMap.class);
       verify(scdfIntegrationService).deployStream(eq("PIPE-123"), captor.capture());

       LinkedHashMap<String, String> capturedMap = captor.getValue();
       assertTrue(capturedMap.entrySet().containsAll(expectedProperties.entrySet()));

       assertEquals(ConnectionStatusEnum.ERROR.getValue(), pipelineEntity.getPipelineStatus());

       verify(pipelineRepository, times(2)).save(pipelineEntity);
   }


   
}
