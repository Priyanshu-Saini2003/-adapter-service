package com.in2it.cats.adapter.serviceImpl;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;

import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPFile;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.PartitionInfo;
import org.apache.kafka.common.config.SslConfigs;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.logging.log4j.LogManager;
import org.modelmapper.ModelMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.adapter.config.SequenceGeneratorConfig;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.DataPipelineResponseDTO.Status;
import com.in2it.cats.adapter.dto.FTPRequestDTO;
import com.in2it.cats.adapter.dto.FtpBrowseRequestDTO;
import com.in2it.cats.adapter.dto.FtpConnectionConfig;
import com.in2it.cats.adapter.dto.LogCategoryDTO;
import com.in2it.cats.adapter.dto.MappingOfIndexDTO;
import com.in2it.cats.adapter.dto.ProtocolDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.RetentionPolicyDTO;
import com.in2it.cats.adapter.dto.RetentionPolicyRequestDTO;
import com.in2it.cats.adapter.dto.SourceConnectionResponseDTO;
import com.in2it.cats.adapter.dto.SubDomainWithAdapterResponseDTO;
import com.in2it.cats.adapter.entity.MappingOfIndexEntity;
import com.in2it.cats.adapter.entity.PipelineEntity;
import com.in2it.cats.adapter.entity.SourceConnector;
import com.in2it.cats.adapter.entity.TenantAdapterEntity;
import com.in2it.cats.adapter.enums.ConnectionStatusEnum;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.master.entity.DataLakeRetentionPolicyEntity;
import com.in2it.cats.adapter.master.entity.DomainEntity;
import com.in2it.cats.adapter.master.entity.LogCategoryMaster;
import com.in2it.cats.adapter.master.entity.ProtocolEntity;
import com.in2it.cats.adapter.master.entity.SubDomainEntity;
import com.in2it.cats.adapter.repo.AdapterRepository;
import com.in2it.cats.adapter.repo.ConnectorMasterStatusRepo;
import com.in2it.cats.adapter.repo.DataLakeRetentionPolicyRepository;
import com.in2it.cats.adapter.repo.DomainRepository;
import com.in2it.cats.adapter.repo.LogCategoryMasterRepository;
import com.in2it.cats.adapter.repo.MappingOfIndexRepository;
import com.in2it.cats.adapter.repo.PipelineRepository;
import com.in2it.cats.adapter.repo.SourceConnectorRepo;
import com.in2it.cats.adapter.repo.SubDomainRepository;
import com.in2it.cats.adapter.repo.v2.APIMethodRepository;
import com.in2it.cats.adapter.repo.v2.AuthTypeRepository;
import com.in2it.cats.adapter.repo.v2.ContentTypeRepository;
import com.in2it.cats.adapter.repo.v2.SSLProtocolRepository;
import com.in2it.cats.adapter.repo.v2.ScheduleRepository;
import com.in2it.cats.adapter.service.ConnectionService;
import com.in2it.cats.adapter.service.DataLakeService;
import com.in2it.cats.adapter.service.IndexCreationService;
import com.in2it.cats.adapter.service.RetentionPolicyService;


@Component
@RequiredArgsConstructor
public class ConnectionServiceImpl implements ConnectionService {

    private final SubDomainRepository subDomainRepository;

    private final AdapterRepository adapterRepository;

    private final SourceConnectorRepo connectorRepo;

    private final DomainRepository domainRepository;

    private final IndexCreationService indexCreationService;

    private final ModelMapper modelMapper;

    private final SequenceGeneratorConfig sequenceGenerator;

    private final MappingOfIndexRepository mappingOfIndexRepository;

    private final PipelineRepository pipelineRepository;

    private final ConnectorMasterStatusRepo connectorMasterStatusRepo;

    private final LogCategoryMasterRepository logCategoryMasterRepository;

    private final ScheduleRepository scheduleRepository;

    private final APIMethodRepository apiMethodRepository;

    private final AuthTypeRepository authTypeRepository;

    private final ContentTypeRepository contentTypeRepository;

    private final SSLProtocolRepository sslProtocolRepository;

    private final DataLakeRetentionPolicyRepository dataLakeRetentionPolicyRepository;

    private final RetentionPolicyService retentionPolicyService;

    private final DataLakeService dataLakeService;
    
    private final SnmpConnectionServiceImpl snmpConnectionServiceImpl;
    
    private final ObjectMapper objectMapper;

    public static final org.apache.logging.log4j.Logger logger = LogManager.getLogger(ConnectionServiceImpl.class);
    /**
     * This method is used to fetch Topic List from either kafka or activemq.
     *
     * @return
     */
    @Override
    public ResponseDTO getTopicList(String connectionId) {
        SourceConnector sourceConnector = connectorRepo.findByConnectionID(connectionId);
        Properties consumerProps = new Properties();


        if (sourceConnector != null) {
            List<Map<String, Object>> listFormFields = (List<Map<String, Object>>) sourceConnector.getFormFields();

            if (listFormFields.contains("SSL")) {
                listFormFields.forEach(e -> {

                    if (e.containsKey(Constants.BOOTSTRAP_SERVERS)) {
                        logger.info((String) e.get(Constants.BOOTSTRAP_SERVERS));
                        String bootstrapServers = (String) e.get(Constants.BOOTSTRAP_SERVERS);
                        consumerProps.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
                    }
                    if (e.containsKey(Constants.TRUSTSTORE_PASSWORD)) {
                        logger.info((String) e.get(Constants.TRUSTSTORE_PASSWORD));
                        String trustStorePassword = (String) e.get(Constants.TRUSTSTORE_PASSWORD);
                        consumerProps.put(SslConfigs.SSL_TRUSTSTORE_PASSWORD_CONFIG, trustStorePassword);
                    }
                    if (e.containsKey(Constants.KEYSTORE_PASSWORD)) {
                        String keystorePassword = (String) e.get(Constants.KEYSTORE_PASSWORD);
                        logger.info((String) e.get(Constants.KEYSTORE_PASSWORD));
                        consumerProps.put(SslConfigs.SSL_KEYSTORE_PASSWORD_CONFIG, keystorePassword);
                    }
                    if (e.containsKey(Constants.KEYPASSWORD)) {
                        logger.info((String) e.get(Constants.KEYPASSWORD));
                        String keyPassword = (String) e.get(Constants.KEYPASSWORD);
                        consumerProps.put(SslConfigs.SSL_KEY_PASSWORD_CONFIG, keyPassword);
                    }
                    if (e.containsKey(Constants.TRUSTORE)) {
                        logger.info(e.get(Constants.TRUSTORE));
                        consumerProps.put(SslConfigs.SSL_TRUSTSTORE_LOCATION_CONFIG, e.get(Constants.TRUSTORE));
                    }

                    if (e.containsKey(Constants.KEYSTORE)) {
                        logger.info(e.get(Constants.KEYSTORE));
                        consumerProps.put(SslConfigs.SSL_KEYSTORE_LOCATION_CONFIG, e.get(Constants.KEYSTORE));
                    }
                });
                consumerProps.put(Constants.SECURITY_PROTOCOL, Constants.SSL);
                consumerProps.put(SslConfigs.SSL_ENABLED_PROTOCOLS_CONFIG, Constants.TLSV);
            }

            listFormFields.forEach(e -> {

                if (e.containsKey(Constants.BOOTSTRAP_SERVERS)) {
                    logger.info((String) e.get(Constants.BOOTSTRAP_SERVERS));
                    String bootstrapServers = (String) e.get(Constants.BOOTSTRAP_SERVERS);
                    consumerProps.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
                }
            });

            consumerProps.put(ConsumerConfig.GROUP_ID_CONFIG, UUID.randomUUID().toString());
            consumerProps.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, Constants.EARLIEST);
            consumerProps.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
            consumerProps.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);

        }
        try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(consumerProps)) {
            consumer.listTopics();
            Map<String, List<PartitionInfo>> topics = consumer.listTopics();
            List<String> topicNames = topics.keySet().stream().sorted(String.CASE_INSENSITIVE_ORDER).toList();
            logger.info("List of topics" + topicNames);
            return new ResponseDTO(true, topicNames, null);

        } catch (Exception e) {
            logger.error("Kafka connection failed: {}", e.getMessage());
            e.printStackTrace();
        }
        return new ResponseDTO(true, Arrays.asList(), null);
    }

    /**
     * This method is made to fetch SubDomains With Adapter
     *
     * @param domainId
     * @return ResponseDTO
     */
    
    @Override
    public ResponseDTO getSubDomainsWithAdapter(String domainId, boolean isCustom, String searchKey) {
        String normalizedSearchKey = searchKey != null && !searchKey.isEmpty() ? searchKey.trim().toLowerCase() : "";
        DomainEntity domain = domainRepository.findById(domainId).orElseThrow(() -> new CatsCustomException(new IllegalArgumentException(Constants.DATA_NOT_FOUND),HttpStatus.NOT_FOUND.toString(), "data.does.not.exist"));
        boolean isAllDomains = Constants.ALL.equalsIgnoreCase(domain.getName());
    
        List<TenantAdapterEntity> adapters;
        if (isAllDomains) {
            adapters = adapterRepository.findByCustomAndStatus(isCustom, true);
        } else {
            adapters = adapterRepository.findByDomainAndStatusAndCustom(domain, true, isCustom);
        }

        if (!normalizedSearchKey.isEmpty()) {
            adapters = adapters.stream()
                    .filter(adapter -> adapter.getAdapterName().toLowerCase().contains(normalizedSearchKey))
                    .toList();
        }

        Set<String> relevantSubDomainIds = adapters.stream()
                .flatMap(adapter -> adapter.getSubDomains().stream())
                .map(SubDomainEntity::getId)
                .collect(Collectors.toSet());

        List<SubDomainEntity> subDomains = isAllDomains 
                ? subDomainRepository.findAllById(relevantSubDomainIds)
                : subDomainRepository.findAllByDomainId(domainId);

        Map<String, List<SubDomainWithAdapterResponseDTO>> response = new LinkedHashMap<>();

        Map<String, List<TenantAdapterEntity>> adaptersBySubDomainId = adapters.stream()
                .flatMap(adapter -> adapter.getSubDomains().stream()
                        .map(subDomain -> new AbstractMap.SimpleEntry<>(subDomain.getId(), adapter)))
                .collect(Collectors.groupingBy(
                        Map.Entry::getKey,
                        Collectors.mapping(Map.Entry::getValue, Collectors.toList())
                ));
        subDomains.forEach(subDomain -> {
            List<SubDomainWithAdapterResponseDTO> adapterDTOs = adaptersBySubDomainId
                    .getOrDefault(subDomain.getId(), Collections.emptyList())
                    .stream()
                    .map(adapter -> new SubDomainWithAdapterResponseDTO(
                            adapter.getId(),
                            adapter.getTenantId(),
                            adapter.getAdapterName(),
                            subDomain.getId(),
                            adapter.getIcon()))
                    .toList();
            
            if (!adapterDTOs.isEmpty()) {
                response.put(subDomain.getSubDomainName(), adapterDTOs);
            }
        });

        return new ResponseDTO(true, response, null);
    }
    
    
    
    

    /**
     * This method is made to fetch SubDomains With Adapter
     *
     * @param adapterId
     * @return ResponseDTO
     */
    @Override
    public ResponseDTO getProtocolsByAdapterId(String adapterId) {

        Optional<TenantAdapterEntity> adapter = adapterRepository.findById(adapterId);
        if (adapter.isEmpty()) {
            throw new CatsCustomException(new IllegalArgumentException(Constants.ADAPTER_IS_NULL),
                    HttpStatus.NOT_FOUND.toString(), "data.does.not.exist");
        }
        List<ProtocolDTO> response = new ArrayList<>();
        for (ProtocolEntity protocol : adapter.get().getProtocols()) {
            ProtocolDTO protocolDto = modelMapper.map(protocol, ProtocolDTO.class);
            response.add(protocolDto);
        }
        return new ResponseDTO(true, response, null);


    }

    /**
     * This method is made to save Mapping Of Index With Associated Topics
     *
     * @param mappingOfIndexDto
     * @return ResponseDTO
     */

    @Override
    public ResponseDTO saveMappingOfIndexWithAssociatedTopics(MappingOfIndexDTO mappingOfIndexDto) {
        Map<String, Object> response = new HashMap<>();
        Map<String, MappingOfIndexDTO.IndexMappingDTO> indexWithTopicsMap = mappingOfIndexDto.getMappingIndexWithTopics();
        Set<String> friendlyNames = indexWithTopicsMap.keySet();
        DataLakeRetentionPolicyEntity dataLakeRetentionPolicyEntity = dataLakeRetentionPolicyRepository.findByIsActive(true).orElseThrow(() -> new CatsCustomException(new IllegalArgumentException("invalid data lake id"), HttpStatus.BAD_REQUEST.toString(), "invalid.request"));

        MappingOfIndexEntity mappingEntity = new MappingOfIndexEntity();

        RetentionPolicyRequestDTO retentionPolicyRequestDTO = new RetentionPolicyRequestDTO();
        if(dataLakeRetentionPolicyEntity.getTotalDataLakeSize()==0){
            Map<String, Object> availableSpaceMap = dataLakeService.getAvailableSpace();
            String space = (String) availableSpaceMap.get(Constants.DATA_LAKE_TOTAL_AVAILABLE_SPACE);
            double dataLakeTotalSize = Double.valueOf(space.split(" ")[0]);
            if(mappingOfIndexDto.getRetentionSize() > dataLakeTotalSize - (dataLakeTotalSize *(Constants.RETENTION_ROL_OVER_PERCENTAGE/100))) throw new CatsCustomException(new IllegalArgumentException("Memory size exceeded."), HttpStatus.BAD_REQUEST.toString(),"invalid.request");
        }else{
            if(mappingOfIndexDto.getRetentionSize() > dataLakeRetentionPolicyEntity.getAvailableSize() || mappingOfIndexDto.getRetentionSize() > dataLakeRetentionPolicyEntity.getTotalDataLakeSize()-(dataLakeRetentionPolicyEntity.getTotalDataLakeSize()*0.2)) throw new CatsCustomException(new IllegalArgumentException("Memory size exceeded."), HttpStatus.BAD_REQUEST.toString(),"invalid.request");
        }
        retentionPolicyRequestDTO.setRetentionDays(mappingOfIndexDto.getRetentionDays());
        retentionPolicyRequestDTO.setRetentionSize(mappingOfIndexDto.getRetentionSize());
        retentionPolicyRequestDTO.setDataLakeId(mappingOfIndexDto.getDataLakeId());
        retentionPolicyRequestDTO.setArchivalEnable(mappingOfIndexDto.isArchivalEnable());
        retentionPolicyRequestDTO.setUpdate(false);
        String newRetentionPolicyId = retentionPolicyService.createAndUpdateRetentionPolicy(retentionPolicyRequestDTO);
        mappingEntity.setRetentionPolicyId(newRetentionPolicyId);

        Optional<MappingOfIndexEntity> existingMappingOpt = mappingOfIndexRepository.findByConnectionId(mappingOfIndexDto.getConnectionId());
        boolean isNewIndex = existingMappingOpt.isEmpty();
        if (isNewIndex) {
            for (String name : friendlyNames) {
                ResponseDTO existsResponse = indexCreationService.isFriendlyNameExistsInMappingOfIndex(name, mappingOfIndexDto.getConnectionId());
                boolean exists = (boolean) existsResponse.getData();
                if (exists) {
                    throw new CatsCustomException(new IllegalArgumentException(Constants.FRIENDLY_NAME_ALREADY_EXISTS), HttpStatus.BAD_REQUEST.toString(), "friendly.name.already.exists");
                }
            }
        } else {
            mappingEntity = existingMappingOpt.get();
            List<PipelineEntity> pipelines = pipelineRepository.findAllByConnectionId(mappingOfIndexDto.getConnectionId());
            for (PipelineEntity pipeline : pipelines) {
                pipeline.setAffected(true);
                pipelineRepository.save(pipeline);
            }
        }
        mappingEntity.setAdapterId(mappingOfIndexDto.getAdapterId());
        mappingEntity.setConnectionId(mappingOfIndexDto.getConnectionId());
        mappingEntity.setDataLakeCategory(mappingOfIndexDto.getDataLakeCategory());
        mappingEntity.setDataLakeEncryption(mappingOfIndexDto.getDataLakeEncryption());
        mappingEntity.setDataLakeId(mappingOfIndexDto.getDataLakeId());
        mappingEntity.setDataLakeTitle(mappingOfIndexDto.getDataLakeTitle());
        mappingEntity.setDataLakeType(mappingOfIndexDto.getDataLakeType());
        mappingEntity.setEncryptionEnable(mappingOfIndexDto.isEncryptionEnable());
        mappingEntity.setEncryptionType(mappingOfIndexDto.getEncryptionType());
        List<MappingOfIndexEntity.MappingIndexWithConnectionInfo> mappingList = new ArrayList<>();
        List<String> createdIndexIds = new ArrayList<>();
        List<Map<String, String>> chunkAndIndexList = new ArrayList<>();
        for (String name : friendlyNames) {
            MappingOfIndexDTO.IndexMappingDTO dto = indexWithTopicsMap.get(name);
            Map<String, String> chunkAndIndex = new HashMap<>();
            String generatedIndexName = sequenceGenerator.generateId(Constants.ELASTIC_SEQUENCE, mappingOfIndexDto.getConnectionId(), mappingOfIndexDto.getConnectionId() + "_", true);
            logger.info("Index generated with sequence: {}", generatedIndexName);
            RetentionPolicyDTO retentionPolicyDTO = new RetentionPolicyDTO();
            retentionPolicyDTO.setRetentionDays(mappingOfIndexDto.getRetentionDays());
            retentionPolicyDTO.setRetentionSize(mappingOfIndexDto.getRetentionSize()*0.2);
            retentionPolicyDTO.setWarehouseIndex(false);
            retentionPolicyDTO.setRetentionPolicyName(mappingOfIndexDto.getConnectionId());
            Map<String, Object> indexResponse = indexCreationService.createIndex(generatedIndexName,
                    mappingOfIndexDto.getConnectionId(), dto.getChunkType(), name.toLowerCase(), retentionPolicyDTO);
            String dataLakeIndexId = null;
            if (indexResponse.isEmpty() && existingMappingOpt.isPresent()) {
                for (MappingOfIndexEntity.MappingIndexWithConnectionInfo existing : existingMappingOpt.get().getMappingIndexWithConnectionInfo()) {
                    if (existing.getFriendlyName().equals(name)) {
                        dataLakeIndexId = existing.getIndexName();
                        break;
                    }
                }
                if (dataLakeIndexId == null) continue;
            } else {
                dataLakeIndexId = (String) indexResponse.get(Constants.DATALAKE_INDEX_ID_FOR_INDEX);
            }
            List<MappingOfIndexEntity.ConnectionInfo> topicsList = new ArrayList<>();
            for (MappingOfIndexDTO.IndexMappingDTO.TopicsInfo topicDto : dto.getTopics()) {
                MappingOfIndexEntity.ConnectionInfo topicEntity = new MappingOfIndexEntity.ConnectionInfo();
                topicEntity.setTopic(topicDto.getTopic());
                topicEntity.setCategorization(topicDto.getCategorization());
                topicsList.add(topicEntity);
            }
            MappingOfIndexEntity.MappingIndexWithConnectionInfo mapping = new MappingOfIndexEntity.MappingIndexWithConnectionInfo();
            mapping.setIndexName(dataLakeIndexId);
            mapping.setChunkType(dto.getChunkType());
            mapping.setSeparator(dto.getSeparator());
            mapping.setFileLocation(dto.getFileLocation());
            if (dto.getLogGroup() != null && !dto.getLogGroup().isEmpty()) {
            	mapping.setLogGroup(dto.getLogGroup());
			}
            mapping.setFriendlyName(name);
            mapping.setIsSyncSource(false);
            mapping.setConnectionInfo(topicsList);
            mappingList.add(mapping);
            createdIndexIds.add(dataLakeIndexId);
            chunkAndIndex.put("chunk_type", dto.getChunkType());
            chunkAndIndex.put("index_id", dataLakeIndexId);
            chunkAndIndexList.add(chunkAndIndex);
        }
        if (!mappingList.isEmpty()) {
            mappingEntity.setMappingIndexWithConnectionInfo(mappingList);
        }
        mappingOfIndexRepository.save(mappingEntity);
        SourceConnector sourceConnector = connectorRepo.findByConnectionID(mappingOfIndexDto.getConnectionId());
        TenantAdapterEntity adapterEntity = adapterRepository.findById(mappingOfIndexDto.getAdapterId())
                .orElseThrow(() -> new CatsCustomException(new IllegalArgumentException(Constants.ADAPTER_IS_NULL),
                        HttpStatus.NOT_FOUND.toString(), "data.does.not.exist"));
        if (existingMappingOpt.isPresent()) {
            sourceConnector.setConnectionMasterStatus(ConnectionStatusEnum.NOT_STARTED.getValue());
            connectorRepo.save(sourceConnector);
            return saveMappingOfIndexWithAssociatedTopicsHelper(createdIndexIds, Constants.INDEX_CREATION_UPDATE_MSG,
                    Constants.INDEX_CREATION_UPDATE_DESCRIPTION, adapterEntity, chunkAndIndexList, friendlyNames);
        } else {
            sourceConnector.setConnectionMasterStatus(ConnectionStatusEnum.NOT_STARTED.getValue());
            connectorRepo.save(sourceConnector);
            return saveMappingOfIndexWithAssociatedTopicsHelper(createdIndexIds, Constants.INDEX_CREATION_SUCCESS_MSG,
                    Constants.INDEX_CREATION_SUCCESS_DESCRIPTION, adapterEntity, chunkAndIndexList, friendlyNames);
        }
    }



    private ResponseDTO saveMappingOfIndexWithAssociatedTopicsHelper(List<String> responseHelper,String msg, String description, TenantAdapterEntity adapterEntity, List<Map<String, String>> chunkAndindexes, Set<String> keySet)
    {
    	
    	 Map<String, Object> responseMap = new HashMap<>();
         responseMap.put(Constants.INDEX_ID_FOR_INDEX, keySet);
         responseMap.put(Constants.MESSAGE_FOR_INDEX, msg);
         responseMap.put(Constants.DESCRIPTION_FOR_INDEX, description);
         responseMap.put("oem", adapterEntity.getOem());
         responseMap.put("adapter_name",adapterEntity.getAdapterName() );
         responseMap.put("domain", adapterEntity.getDomain().getName());
         responseMap.put("sub_domains", adapterEntity.getSubDomains().stream().map(subdomain -> subdomain.getSubDomainName()).toList());
         responseMap.put("tags", adapterEntity.getTags().stream().map(tag -> tag.getTagName()).toList());
         responseMap.put("index_with_chunktype", chunkAndindexes);
         responseMap.put(Constants.USER_FRIENDLY_INDICES, keySet);
         
         
         return new ResponseDTO(true, responseMap, null);
    }
    /**
     * This service method is made to get information of the existing connection on the basis of given connectionId.
     *
     * @param connectionId
     * @return ResponseDTO
     */
    @Override
    public ResponseDTO getExistingConnectionInfo(String connectionId) {
    	SourceConnector sourceConnectorObj = connectorRepo.findByConnectionID(connectionId);
    	if(sourceConnectorObj == null)
    	{
    		throw new CatsCustomException(new IllegalArgumentException(Constants.DATA_NOT_FOUND),
                    HttpStatus.NOT_FOUND.toString(), "data.does.not.exist");
    	}
    	else
    	{
    		SourceConnectionResponseDTO sourceConnectionResponseDTO = new SourceConnectionResponseDTO();
    		BeanUtils.copyProperties(sourceConnectorObj, sourceConnectionResponseDTO);
    		String connectionMasterStatus = sourceConnectorObj.getConnectionMasterStatus();
    		Status status = new Status();
    		status.setIcon(connectorMasterStatusRepo.findByName(connectionMasterStatus).getIcon());
    		status.setStatus_name(connectionMasterStatus);
    		sourceConnectionResponseDTO.setStatus(status);
    		return new ResponseDTO(true, sourceConnectionResponseDTO, null);
    	}
    	
    }
    /**
     * This service method is made to get information of the existing mapping of index on the basis of given connectionId.
     *
     * @param connectionId
     * @return ResponseDTO
     */
    @Override
    public ResponseDTO getExistingMappingOfIndexInfo(String connectionId) {

        Optional<MappingOfIndexEntity> mappingOfIndexOptional = mappingOfIndexRepository.findByConnectionId(connectionId);

        if (mappingOfIndexOptional.isEmpty()) {
            throw new CatsCustomException(
                    new IllegalArgumentException(Constants.DATA_NOT_FOUND),
                    HttpStatus.NOT_FOUND.toString(),
                    "data.does.not.exist"
            );
        }

        MappingOfIndexEntity entity = mappingOfIndexOptional.get();
        MappingOfIndexDTO dto = new MappingOfIndexDTO();
        dto.setConnectionId(entity.getConnectionId());
        dto.setDataLakeId(entity.getDataLakeId());
        dto.setDataLakeTitle(entity.getDataLakeTitle());
        dto.setDataLakeType(entity.getDataLakeType());
        dto.setDataLakeEncryption(entity.getDataLakeEncryption());
        dto.setDataLakeCategory(entity.getDataLakeCategory());
        dto.setAdapterId(entity.getAdapterId());
        DataLakeRetentionPolicyEntity retentionPolicy = dataLakeRetentionPolicyRepository.findById(entity.getRetentionPolicyId()).orElseThrow(() ->  new CatsCustomException(new IllegalArgumentException(Constants.DATA_NOT_FOUND), HttpStatus.NOT_FOUND.toString(), "data.does.not.exist"));
        dto.setRetentionDays(retentionPolicy.getRetentionDays());
        dto.setRetentionSize(retentionPolicy.getRetentionSize());
        dto.setArchivalEnable(retentionPolicy.isArchivalEnable());
        dto.setEncryptionEnable(entity.isEncryptionEnable());
        dto.setEncryptionType(entity.getEncryptionType());

        Map<String, MappingOfIndexDTO.IndexMappingDTO> dtoMappings = new HashMap<>();

        if (entity.getMappingIndexWithConnectionInfo() != null) {
            for (MappingOfIndexEntity.MappingIndexWithConnectionInfo entry : entity.getMappingIndexWithConnectionInfo()) {
                String indexName = entry.getFriendlyName();

                MappingOfIndexDTO.IndexMappingDTO detailDto = new MappingOfIndexDTO.IndexMappingDTO();
                detailDto.setChunkType(entry.getChunkType());
                detailDto.setLogGroup(entry.getLogGroup());
                if (entry.getConnectionInfo() != null) {
                    List<MappingOfIndexDTO.IndexMappingDTO.TopicsInfo> categoriesList = entry.getConnectionInfo().stream()
                            .map(topicInfo -> {
                                MappingOfIndexDTO.IndexMappingDTO.TopicsInfo catDto =
                                        new MappingOfIndexDTO.IndexMappingDTO.TopicsInfo();
                                catDto.setTopic(topicInfo.getTopic());
                                catDto.setCategorization(topicInfo.getCategorization());
                                return catDto;
                            })
                            .toList();
                    detailDto.setTopics(categoriesList);
                }
                detailDto.setSeparator(entry.getSeparator());
                detailDto.setFileLocation(entry.getFileLocation());
                dtoMappings.put(indexName, detailDto);
            }
        }
        dto.setMappingIndexWithTopics(dtoMappings);
        return new ResponseDTO(true, dto, null);
    }

    /**
     * This method return all categories of log.
     */
	@Override
	public ResponseDTO getAllLogCategory() {
		List<LogCategoryMaster> logCategory = logCategoryMasterRepository.findAll();
		List<LogCategoryDTO> logCategoryDto = logCategory.stream().map(category -> modelMapper.map(category, LogCategoryDTO.class)).toList();
		return new ResponseDTO(true, logCategoryDto, null);
	}

    @Override
    public ResponseDTO getScheduleList() {
        return new ResponseDTO(true,scheduleRepository.findAll(),null);
    }

    @Override
    public ResponseDTO getContentTypeList() {
        return new ResponseDTO(true,contentTypeRepository.findAll(),null);
    }

    @Override
    public ResponseDTO getAuthTypeList() {
        return new ResponseDTO(true,authTypeRepository.findAll(),null);
    }

    @Override
    public ResponseDTO getApiMethodList() {
        return new ResponseDTO(true,apiMethodRepository.findAll(),null);
    }

    @Override
    public ResponseDTO getSSLProtocolList() {
        return new ResponseDTO(true,sslProtocolRepository.findAll(),null);
    }
    
    @Override
    public ResponseDTO getAllFtpFiles(FTPRequestDTO ftpRequestDTO) {

        SourceConnector sourceConnector =
                connectorRepo.findByConnectionID(ftpRequestDTO.getConnectionId());

        if(sourceConnector == null)
    	{
    		throw new CatsCustomException(new IllegalArgumentException(Constants.DATA_NOT_FOUND),
                    HttpStatus.NOT_FOUND.toString(), "data.does.not.exist");
    	}
        Map<String, Object> wrapper = new HashMap<>();
        wrapper.put("formFields",sourceConnector.getFormFields());

        String formFieldsAsString;
        try {
            formFieldsAsString = objectMapper.writeValueAsString(wrapper);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to convert formFields to String", e);
        }

        FtpConnectionConfig config =
                snmpConnectionServiceImpl.parseFtpConfig(formFieldsAsString);

        FtpBrowseRequestDTO ftpBrowseRequestDTO = new FtpBrowseRequestDTO();
        ftpBrowseRequestDTO.setFtpConnectionConfig(config);
        ftpBrowseRequestDTO.setRemotePath(ftpRequestDTO.getRemotePath());

        List<String> resultList = listFiles(ftpBrowseRequestDTO);

        return new ResponseDTO(true, resultList, null);
    }


    
    public List<String> listFiles(FtpBrowseRequestDTO config) {

        FTPClient ftpClient = new FTPClient();
        List<String> result = new ArrayList<>();

        try {
            ftpClient.setConnectTimeout(10000);
            ftpClient.connect(config.getFtpConnectionConfig().getIp(),config.getFtpConnectionConfig().getPort());
            ftpClient.login(config.getFtpConnectionConfig().getUserName(), config.getFtpConnectionConfig().getPassword());

            ftpClient.enterLocalPassiveMode();

            FTPFile[] files = ftpClient.listFiles(config.getRemotePath());

            for (FTPFile file : files) {
                String fullPath = config.getRemotePath() + "/" + file.getName();

                result.add(file.getName());
            }

            return result;

        } catch (Exception e) {
        	logger.error("FTP list failed: {}", e.getMessage(), e);
            throw new RuntimeException("Unable to fetch FTP file list");
        } finally {
            try {
                if (ftpClient.isConnected()) {
                    ftpClient.logout();
                    ftpClient.disconnect();
                }
            } catch (Exception ignored) {}
        }
    }
}
