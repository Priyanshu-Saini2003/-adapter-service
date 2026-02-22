//package com.in2it.cats.adapter.serviceImpl;
//
//import lombok.RequiredArgsConstructor;
//import org.apache.logging.log4j.LogManager;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Service;
//
//import com.in2it.cats.adapter.repo.ConnectorMasterStatusRepo;
//import com.in2it.cats.adapter.repo.PipelineRepository;
//import com.in2it.cats.adapter.repo.SourceConnectorRepo;
//import com.in2it.cats.adapter.repo.SourceConnectorRepository;
//import com.in2it.cats.adapter.service.AdapterStreamService;
//import com.in2it.cats.adapter.service.AdpaterService;
//import com.in2it.cats.adapter.service.PipelineService;
//import com.in2it.cats.adapter.service.ScdfIntegrationService;
//import com.in2it.cats.adapter.service.ScdfKafkaConsumerService;
//
//@Service
//@RequiredArgsConstructor
//public class ScdfKafkaConsumerServiceImpl implements ScdfKafkaConsumerService {
//
//
//    private ScdfIntegrationService scdfIntegrationService;
//
//    private PipelineRepository pipelineRepository;
//
//    private SourceConnectorRepo sourceConnectorRepo;
//
//    private SourceConnectorRepository sourceConnectorRepository;
//
//    private ConnectorMasterStatusRepo connectorMasterStatusRepo;
//
//    private AdapterStreamService adapterStreamService;
//
//
//    @Value("${scdf.internal.kafka.brokers}")
//    private String scdfInternalKafkaBroker;
//
//    public static final org.apache.logging.log4j.Logger logger = LogManager.getLogger(ScdfKafkaConsumerServiceImpl.class);
//
////    @Override
////    public void processScdfKafkaMessage(String streamId, String errorMessage){
////    if(streamId.startsWith("P")) {
////        // stream created is for custom pipeline
////        logger.info("stream of type custom pipeline obtained from kafka due to error is {}",streamId);
////        long pipelineStopTime = System.currentTimeMillis();
////        PipelineEntity pipelineInfo = pipelineRepository.findByPipelineId(streamId);
////        if(pipelineInfo.getPipelineStatus() != ConnectionStatusEnum.LIVE.getValue()){
////            return;
////        }
////       // ConnectionMasterStatus connectionStatusInfo = connectorMasterStatusRepo.findByName("Not Started");
////        pipelineInfo.setPipelineStatus(ConnectionStatusEnum.NOT_STARTED.getValue());
////        pipelineInfo.setErrorMessage(errorMessage);
////        pipelineInfo.setUpdatedDate(pipelineStopTime);
////        try {
////            scdfIntegrationService.unDeployStream(streamId);
////        } catch (Exception e) {
////            logger.info("exception thrown while starting the pipeline : {} and exception : {}",streamId,e.getMessage());
////        }
////        pipelineRepository.save(pipelineInfo);
////        logger.info("stream of type custom pipeline {} stopped and marked status as not started associated with it {}",streamId);
////    }
////        else if(streamId.startsWith("i")) {
////            // stream created is for connection
////        logger.info("stream of type default connection obtained from kafka due to error is {}",streamId);
////        long connectionStopTime = System.currentTimeMillis();
////        Optional<SourceConnectionEntity> sourceConnectorInfo = sourceConnectorRepository.findByIndexName(streamId);
////      //  ConnectionMasterStatus connectionStatusInfo = connectorMasterStatusRepo.findByName(ConnectionStatusEnum.NOT_STARTED.getValue());
////        List<String> connnectionStreams = new ArrayList<>();
////        if(sourceConnectorInfo.isPresent()){
////            String connectionId = sourceConnectorInfo.get().getConnectionId();
////            List<SourceConnectionEntity> connectionList = sourceConnectorRepository.findByConnectionId(connectionId);
////            for(SourceConnectionEntity connection : connectionList){
////                connnectionStreams.add(connection.getIndexName());
////            }
////          SourceConnector sourceConnectioninfo = sourceConnectorRepo.findByConnectionID(connectionId);
////            if(sourceConnectioninfo.getConnectionMasterStatus() != ConnectionStatusEnum.LIVE.getValue()){
////                return;
////            }
////            sourceConnectioninfo.setConnectionMasterStatus(ConnectionStatusEnum.NOT_STARTED.getValue());
////            sourceConnectioninfo.setErrorMessage(errorMessage);
////            for(String indexName : connnectionStreams){
////                try {
////                    scdfIntegrationService.unDeployStream(indexName);
////                } catch (Exception e) {
////                    logger.info("exception thrown while starting the connection : {} and exception : {}",streamId,e.getMessage());
////                }
////            }
////            sourceConnectorRepo.save(sourceConnectioninfo);
////        }
////    }
////            else{
////        logger.info("stream obtained from kafka is not in expected format and stream id is {}",streamId);
////        }
////    }
//
////    @Override
////    public void stopAllLiveConnectionsAndPipelines(){
////       List<String> streamListToStop = getListOfConnectionsAndPipelinesToStop();
////        for(String streamId:streamListToStop){
////            processScdfKafkaMessage(streamId,"Internal stream kafka brokers are down : "+scdfInternalKafkaBroker);
////        }
////    }
////
////    private List<String> getListOfConnectionsAndPipelinesToStop() {
////        List<String> liveStreamList = new ArrayList<>();
////        ConnectionMasterStatus connectionStatusInfo = connectorMasterStatusRepo.findByName(ConnectionStatusEnum.LIVE.getValue());
////        ObjectId statusId = new ObjectId(connectionStatusInfo.getId());
////        List<PipelineEntity> pipelineEntityList = pipelineRepository.findPipelineStatusById(statusId);
////        for(PipelineEntity pipeline:pipelineEntityList){
////            liveStreamList.add(pipeline.getPipelineId());
////        }
////
////        List<SourceConnector> connectionList = sourceConnectorRepo.findByConnectionMasterStatusId(statusId);
////
////        for(SourceConnector connection:connectionList){
////           List<SourceConnectionEntity> connectionListByIndexList =  sourceConnectorRepository.findByConnectionId(connection.getConnectionID());
////            for(SourceConnectionEntity sourceConnection:connectionListByIndexList){
////                liveStreamList.add(sourceConnection.getIndexName());
////            }
////        }
////        return liveStreamList;
////    }
//
////    @Async
////    @Override
////    public void restartStreams(List<String> streamIds){
////        List<String> connectList = new ArrayList<>();
////        List<String> pipelineList = new ArrayList<>();
////       // ConnectionMasterStatus connectionStatusInfo = connectorMasterStatusRepo.findByName(ConnectionStatusEnum.NOT_STARTED.getValue());
////        List<SourceConnector> connectionList = sourceConnectorRepo.findAllByConnectionIDIn(streamIds.stream().collect(Collectors.toSet()));
////        for (SourceConnector sourceConnector:connectionList){
////            connectList.add(sourceConnector.getConnectionID());
////            sourceConnector.setConnectionMasterStatus(ConnectionStatusEnum.NOT_STARTED.getValue());
////        }
////        sourceConnectorRepo.saveAll(connectionList);
////
////        List<PipelineEntity> pipeLineConnectionList = pipelineRepository.findAllByPipelineIdIn(streamIds.stream().collect(Collectors.toSet()));
////        for (PipelineEntity pipeline:pipeLineConnectionList){
////            pipelineList.add(pipeline.getPipelineId());
////            pipeline.setPipelineStatus(ConnectionStatusEnum.NOT_STARTED.getValue());
////        }
////        pipelineRepository.saveAll(pipeLineConnectionList);
////
////        for(String connectId:connectList){
////            try {
////            	adapterStreamService.startStreaming(connectId);
////            } catch (Exception e) {
////                logger.info("exception thrown while starting the connection : {} and excpetion : {}",connectId,e.getMessage());
////            }
////        }
////
////        for(String pipelineId:pipelineList){
////            try {
////                pipelineService.deployPipeline(pipelineId);
////            } catch (Exception e) {
////                logger.info("exception thrown while starting the pipeline : {} and exception : {}",pipelineId,e.getMessage());
////            }
////        }
////    }
//}
