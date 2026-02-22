//package com.in2it.cats.adapter.serviceImpl;
//
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.ArgumentMatchers.anyList;
//import static org.mockito.ArgumentMatchers.anySet;
//import static org.mockito.ArgumentMatchers.anyString;
//import static org.mockito.Mockito.never;
//import static org.mockito.Mockito.verify;
//import static org.mockito.Mockito.when;
//
//import java.util.Arrays;
//import java.util.List;
//import java.util.Optional;
//
//import org.bson.types.ObjectId;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.test.util.ReflectionTestUtils;
//
//import com.in2it.cats.adapter.entity.ConnectionMasterStatus;
//import com.in2it.cats.adapter.entity.PipelineEntity;
//import com.in2it.cats.adapter.entity.SourceConnectionEntity;
//import com.in2it.cats.adapter.entity.SourceConnector;
//import com.in2it.cats.adapter.enums.ConnectionStatusEnum;
//import com.in2it.cats.adapter.repo.ConnectorMasterStatusRepo;
//import com.in2it.cats.adapter.repo.PipelineRepository;
//import com.in2it.cats.adapter.repo.SourceConnectorRepo;
//import com.in2it.cats.adapter.repo.SourceConnectorRepository;
//import com.in2it.cats.adapter.service.AdapterStreamService;
//import com.in2it.cats.adapter.service.AdpaterService;
//import com.in2it.cats.adapter.service.PipelineService;
//import com.in2it.cats.adapter.service.ScdfIntegrationService;
//
//@ExtendWith(MockitoExtension.class)
//public class ScdfKafkaConsumerServiceTest {
//
//    @Mock
//    private AdpaterService adpaterService;
//
//    @Mock
//    AdapterStreamService adapterStreamService;
//
//    @Mock
//    private PipelineService pipelineService;
//
//    @Mock
//    private ScdfIntegrationService scdfIntegrationService;
//
//    @Mock
//    private PipelineRepository pipelineRepository;
//
//    @Mock
//    private SourceConnectorRepo sourceConnectorRepo;
//
//    @Mock
//    private SourceConnectorRepository sourceConnectorRepository;
//
//    @Mock
//    private ConnectorMasterStatusRepo connectorMasterStatusRepo;
//
//    @InjectMocks
//    private ScdfKafkaConsumerServiceImpl scdfKafkaConsumerService;
//
//    private static final String TEST_KAFKA_BROKER = "test-broker:9092";
//    private static final String PIPELINE_ID = "P123";
//    private static final String CONNECTION_ID = "i456";
//    private static final String ERROR_MESSAGE = "Test error message";
//
//    @BeforeEach
//    void setUp() {
//        ReflectionTestUtils.setField(scdfKafkaConsumerService, "scdfInternalKafkaBroker", TEST_KAFKA_BROKER);
//    }
//
////    @Test
////    void processScdfKafkaMessage_WithPipelineId_ShouldUpdatePipelineStatus() {
////
////        PipelineEntity pipelineEntity = new PipelineEntity();
////        pipelineEntity.setPipelineId(PIPELINE_ID);
////        pipelineEntity.setPipelineStatus(ConnectionStatusEnum.LIVE.getValue());
////
////        when(pipelineRepository.findByPipelineId(PIPELINE_ID)).thenReturn(pipelineEntity);
////
////        scdfKafkaConsumerService.processScdfKafkaMessage(PIPELINE_ID, ERROR_MESSAGE);
////
////        verify(pipelineRepository).findByPipelineId(PIPELINE_ID);
////        verify(scdfIntegrationService).unDeployStream(PIPELINE_ID);
////        verify(pipelineRepository).save(pipelineEntity);
////        assert pipelineEntity.getPipelineStatus() == ConnectionStatusEnum.NOT_STARTED.getValue();
////    }
////
////    @Test
////    void processScdfKafkaMessage_WithNonLivePipeline_ShouldNotUpdate() {
////
////        PipelineEntity pipelineEntity = new PipelineEntity();
////        pipelineEntity.setPipelineId(PIPELINE_ID);
////        pipelineEntity.setPipelineStatus(ConnectionStatusEnum.NOT_STARTED.getValue());
////
////        when(pipelineRepository.findByPipelineId(PIPELINE_ID)).thenReturn(pipelineEntity);
////
////        scdfKafkaConsumerService.processScdfKafkaMessage(PIPELINE_ID, ERROR_MESSAGE);
////
////        verify(pipelineRepository).findByPipelineId(PIPELINE_ID);
////        verify(scdfIntegrationService, never()).unDeployStream(anyString());
////        verify(pipelineRepository, never()).save(any());
////    }
////
////    @Test
////    void processScdfKafkaMessage_WithConnectionId_ShouldUpdateConnectionStatus() {
////
////        SourceConnectionEntity sourceConnectionEntity = new SourceConnectionEntity();
////        sourceConnectionEntity.setIndexName(CONNECTION_ID);
////        sourceConnectionEntity.setConnectionId("CONN123");
////
////        SourceConnector sourceConnector = new SourceConnector();
////        sourceConnector.setConnectionID("CONN123");
////        sourceConnector.setConnectionMasterStatus(ConnectionStatusEnum.LIVE.getValue());
////
////        when(sourceConnectorRepository.findByIndexName(CONNECTION_ID))
////            .thenReturn(Optional.of(sourceConnectionEntity));
////        when(sourceConnectorRepository.findByConnectionId("CONN123"))
////            .thenReturn(Arrays.asList(sourceConnectionEntity));
////        when(sourceConnectorRepo.findByConnectionID("CONN123"))
////            .thenReturn(sourceConnector);
////
////        scdfKafkaConsumerService.processScdfKafkaMessage(CONNECTION_ID, ERROR_MESSAGE);
////
////        verify(sourceConnectorRepository).findByIndexName(CONNECTION_ID);
////        verify(scdfIntegrationService).unDeployStream(CONNECTION_ID);
////        verify(sourceConnectorRepo).save(sourceConnector);
////        assert sourceConnector.getConnectionMasterStatus() == ConnectionStatusEnum.NOT_STARTED.getValue();
////    }
////
////    @Test
////    void processScdfKafkaMessage_WithNonLiveConnection_ShouldNotUpdate() {
////        SourceConnectionEntity sourceConnectionEntity = new SourceConnectionEntity();
////        sourceConnectionEntity.setIndexName(CONNECTION_ID);
////        sourceConnectionEntity.setConnectionId("CONN123");
////
////        SourceConnector sourceConnector = new SourceConnector();
////        sourceConnector.setConnectionID("CONN123");
////        sourceConnector.setConnectionMasterStatus(ConnectionStatusEnum.NOT_STARTED.getValue());
////
////        when(sourceConnectorRepository.findByIndexName(CONNECTION_ID))
////            .thenReturn(Optional.of(sourceConnectionEntity));
////        when(sourceConnectorRepo.findByConnectionID("CONN123"))
////            .thenReturn(sourceConnector);
////
////        scdfKafkaConsumerService.processScdfKafkaMessage(CONNECTION_ID, ERROR_MESSAGE);
////
////        verify(sourceConnectorRepository).findByIndexName(CONNECTION_ID);
////        verify(scdfIntegrationService, never()).unDeployStream(anyString());
////        verify(sourceConnectorRepo, never()).save(any());
////    }
////
////    @Test
////    void processScdfKafkaMessage_WithInvalidStreamId_ShouldLogError() {
////        scdfKafkaConsumerService.processScdfKafkaMessage("INVALID123", ERROR_MESSAGE);
////
////        verify(pipelineRepository, never()).findByPipelineId(anyString());
////        verify(sourceConnectorRepository, never()).findByIndexName(anyString());
////    }
////
////    @Test
////    void stopAllLiveConnectionsAndPipelines_ShouldProcessAllLiveStreams() {
////
////        ConnectionMasterStatus status = new ConnectionMasterStatus();
////        status.setId("6875d76a1605cd684800dfee");
////
////        PipelineEntity pipeline = new PipelineEntity();
////        pipeline.setPipelineId(PIPELINE_ID);
////        pipeline.setPipelineStatus("Live");
////
////        SourceConnector connector = new SourceConnector();
////        connector.setConnectionID("CONN123");
////
////        SourceConnectionEntity connectionEntity = new SourceConnectionEntity();
////        connectionEntity.setIndexName(CONNECTION_ID);
////
////        when(connectorMasterStatusRepo.findByName(ConnectionStatusEnum.LIVE.getValue()))
////            .thenReturn(status);
////        when(pipelineRepository.findPipelineStatusById(new ObjectId(status.getId())))
////            .thenReturn(Arrays.asList(pipeline));
////        when(sourceConnectorRepo.findByConnectionMasterStatusId(new ObjectId(status.getId())))
////            .thenReturn(Arrays.asList(connector));
////        when(sourceConnectorRepository.findByConnectionId("CONN123"))
////            .thenReturn(Arrays.asList(connectionEntity));
////        when(pipelineRepository.findByPipelineId(PIPELINE_ID))
////        .thenReturn(pipeline);
////
////        scdfKafkaConsumerService.stopAllLiveConnectionsAndPipelines();
////
////        verify(connectorMasterStatusRepo).findByName(ConnectionStatusEnum.LIVE.getValue());
////        verify(scdfIntegrationService).unDeployStream(PIPELINE_ID);
////
////    }
////
////    @Test
////    void restartStreams_WithConnectionsAndPipelines_ShouldRestartAll() {
////
////        List<String> streamIds = Arrays.asList("CONN123", "P123");
////
////        SourceConnector connector = new SourceConnector();
////        connector.setConnectionID("CONN123");
////        connector.setConnectionMasterStatus(ConnectionStatusEnum.LIVE.getValue());
////
////        PipelineEntity pipeline = new PipelineEntity();
////        pipeline.setPipelineId("P123");
////        pipeline.setPipelineStatus(ConnectionStatusEnum.LIVE.getValue());
////
////        when(sourceConnectorRepo.findAllByConnectionIDIn(anySet()))
////            .thenReturn(Arrays.asList(connector));
////        when(pipelineRepository.findAllByPipelineIdIn(anySet()))
////            .thenReturn(Arrays.asList(pipeline));
////
////        scdfKafkaConsumerService.restartStreams(streamIds);
////
////        verify(sourceConnectorRepo).saveAll(anyList());
////        verify(pipelineRepository).saveAll(anyList());
////        verify(adapterStreamService).startStreaming("CONN123");
////        verify(pipelineService).deployPipeline("P123");
////        assert connector.getConnectionMasterStatus() == ConnectionStatusEnum.NOT_STARTED.getValue();
////        assert pipeline.getPipelineStatus() == ConnectionStatusEnum.NOT_STARTED.getValue();
////    }
//
//
//}