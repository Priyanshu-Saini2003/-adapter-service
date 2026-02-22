package com.in2it.cats.adapter.serviceImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.entity.SourceConnector;
import com.in2it.cats.adapter.entity.StreamInfoEntity;
import com.in2it.cats.adapter.enums.ApplicationNameEnum;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.master.entity.CustomApplicationInfoEntity;
import com.in2it.cats.adapter.master.entity.ProtocolEntity;
import com.in2it.cats.adapter.repo.CustomApplicationInfoRepository;
import com.in2it.cats.adapter.repo.ProtocolRepository;
import com.in2it.cats.adapter.repo.SourceConnectorRepo;
import com.in2it.cats.adapter.repo.StreamRepository;
import com.in2it.cats.adapter.service.ScdfIntegrationService;
import com.in2it.cats.adapter.service.StreamCreationService;

@Service
@RequiredArgsConstructor
public class StreamCreationServiceImpl implements StreamCreationService {


    private final CustomApplicationInfoRepository customApplicationInfoRepository;

    private final StreamRepository streamRepository;

    private final ScdfIntegrationService scdfIntegrationService;

    private final SourceConnectorRepo sourceConnectorRepo;

    private final ProtocolRepository protocolRepository;


    @Override
    public String getRegisteredApplicationNameByApplicationType(ApplicationNameEnum applicationName) {

        CustomApplicationInfoEntity customApplicationInfoEntity = customApplicationInfoRepository.findByApplicationName(applicationName.getValue());

        return customApplicationInfoEntity.getRegisteredApplicationName();
    }

    @Override
    public void createStreams(String connectionId,String indexName, String chunk) {
        // added below code so as per chunk type processor cannot be applied, and stream has only source and sink applications
        String chunkType = Constants.REMOVE_CHUNK_TYPE;
        SourceConnector sourceConnector = sourceConnectorRepo.findByConnectionID(connectionId);
        String sourceApplicationName = "";
        if (sourceConnector != null){
            Optional<ProtocolEntity> protocolEntityOptional = protocolRepository.findById(sourceConnector.getProtocolId());
            if (protocolEntityOptional.isPresent()) {
                sourceApplicationName = customApplicationInfoRepository.findByApplicationName(protocolEntityOptional.get().getProtocolName()).getRegisteredApplicationName();
            }
        }
        String sinkApplicationName = getRegisteredApplicationNameByApplicationType(ApplicationNameEnum.SINK_ELASTIC);

        String streamName = indexName;
        List<String> streamDef = new ArrayList<>();
        streamDef.add(sourceApplicationName+"-"+indexName+": "+sourceApplicationName);
        if(chunkType != null && chunkType.equalsIgnoreCase("SYSLOG")){
            String syslogProcessorApplicationName = getRegisteredApplicationNameByApplicationType(ApplicationNameEnum.SYSLOG_PROCESSOR);
            streamDef.add(syslogProcessorApplicationName+"-"+indexName+": "+syslogProcessorApplicationName);
        }else if (chunkType != null && chunkType.equalsIgnoreCase("JSON")){
            String jsonProcessorApplicationName = getRegisteredApplicationNameByApplicationType(ApplicationNameEnum.JSON_PROCESSOR);
            streamDef.add(jsonProcessorApplicationName+"-"+indexName+": "+jsonProcessorApplicationName);
        }else if(chunkType != null && chunkType.equalsIgnoreCase("XML")){
            String xmlToJsonProcessorApplicationName = getRegisteredApplicationNameByApplicationType(ApplicationNameEnum.XML_TO_JSON_PROCESSOR);
            streamDef.add(xmlToJsonProcessorApplicationName+"-"+indexName+": "+xmlToJsonProcessorApplicationName);
        }
        streamDef.add(sinkApplicationName+"-"+indexName+": "+sinkApplicationName);
        String streamDesc = "";
        boolean isCreated = false;
        StreamInfoEntity streamInfoEntity = new StreamInfoEntity();
        StreamInfoEntity existingStream = streamRepository.findByStreamName(streamName);

        try {
            if(existingStream != null){
                scdfIntegrationService.destroyStream(streamName);
                streamInfoEntity = existingStream;
            }
            isCreated = scdfIntegrationService.createStream(streamName,streamDef,streamDesc,false);
        } catch (Exception e) {
            throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "core.srv.issue");
        }
        if (isCreated){
            streamInfoEntity.setConnectionId(connectionId);
            streamInfoEntity.setStreamName(streamName);
            streamInfoEntity.setApplicationNames(streamDef);
            streamInfoEntity.setStreamDefinition(streamDef.toString());
            streamInfoEntity.setStreamDescription(streamDesc);
            streamInfoEntity.setDeploy(false);
            streamRepository.save(streamInfoEntity);
        }
    }
}
