package com.in2it.cats.adapter.serviceImpl;

import java.nio.charset.StandardCharsets;
import java.sql.SQLOutput;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.in2it.cats.adapter.dto.*;
import com.in2it.cats.adapter.enums.IndicesEnum;
import com.in2it.cats.adapter.v2.serviceImpl.ClassificationServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.adapter.config.LocatDateAndTimeUtils;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.constantData.AdapterServiceConstants;
import com.in2it.cats.adapter.dto.ConnectionInfoParametersAPI.AuthType;
import com.in2it.cats.adapter.dto.ConnectionInfoParametersAPI.Parameters;
import com.in2it.cats.adapter.entity.MappingOfIndexEntity;
import com.in2it.cats.adapter.entity.MappingOfIndexEntity.MappingIndexWithConnectionInfo;
import com.in2it.cats.adapter.entity.PipelineEntity;
import com.in2it.cats.adapter.entity.SourceConnector;
import com.in2it.cats.adapter.entity.StreamInfoEntity;
import com.in2it.cats.adapter.entity.TenantAdapterEntity;
import com.in2it.cats.adapter.enums.ApplicationNameEnum;
import com.in2it.cats.adapter.enums.ConnectionStatusEnum;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.master.entity.ConfigData;
import com.in2it.cats.adapter.master.entity.DomainEntity;
import com.in2it.cats.adapter.master.entity.ProtocolEntity;
import com.in2it.cats.adapter.master.entity.SubDomainEntity;
import com.in2it.cats.adapter.repo.AdapterRepository;
import com.in2it.cats.adapter.repo.ConfigDataRepository;
import com.in2it.cats.adapter.repo.DomainRepository;
import com.in2it.cats.adapter.repo.MappingOfIndexRepository;
import com.in2it.cats.adapter.repo.PipelineRepository;
import com.in2it.cats.adapter.repo.ProtocolRepository;
import com.in2it.cats.adapter.repo.SourceConnectorRepo;
import com.in2it.cats.adapter.repo.StreamRepository;
import com.in2it.cats.adapter.repo.SubDomainRepository;
import com.in2it.cats.adapter.service.AdapterStreamService;
import com.in2it.cats.adapter.service.ScdfIntegrationService;
import com.in2it.cats.adapter.v2.dto.AuthCredentials;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdapterStreamServiceImpl implements AdapterStreamService {

	private static final Logger logger = LoggerFactory.getLogger(AdapterStreamServiceImpl.class);

	@Value(AdapterServiceConstants.SCDF_KAFKA_IP)
	private String scdfKafkaIP;

	@Value(AdapterServiceConstants.ES_CLUSTER_NODES)
	private String clusterNodes;

	@Value(AdapterServiceConstants.ES_CLUSTER_NAME)
	private String clusterName;

	@Value(AdapterServiceConstants.ES_USERNAME)
	private String clusterUserName;

	@Value(AdapterServiceConstants.ES_PASSWORD)
	private String clusterUserPassword;

	@Value(AdapterServiceConstants.SCDF_INTERNAL_KAFKA_TOPIC)
	private String scdfInternalKafkaTopic;

	@Value(AdapterServiceConstants.KAFKA_MAX_REQUEST_SIZE)
	private String kafkaMaxRequestSize;

	@Value(AdapterServiceConstants.REDIS_SENTINEL_MASTER)
	private String redisMaster;

	@Value(AdapterServiceConstants.REDIS_SENTINEL_NODES)
	private String redisNodes;

	@Value("${elasticsearch.auth.enabled}")
	private boolean authEnabled;

	@Value("${security.encryption.key}")
	private String base64Key;

	private final SourceConnectorRepo sourceConnectorRepo;

	private final AdapterRepository adapterRepository;

	private final ProtocolRepository protocolRepository;

	private final MappingOfIndexRepository mappingOfIndexRepository;

	private final StreamRepository streamRepository;

	private final ScdfIntegrationService scdfIntegrationService;

	private final ConfigDataRepository configDataRepository;

	private final DomainRepository domainRepository;

	private final SubDomainRepository subDomainRepository;

	private final ObjectMapper objectMapper;

	private final PipelineRepository pipelineRepository;

	private final ClassificationServiceImpl classificationServiceImpl;

	@Override
	public HashMap<String, String> startStreaming(String connectionId) {

		CompletableFuture.runAsync(() -> {
			classificationServiceImpl.createElastiIndices(List.of(IndicesEnum.CONNECTION_DLQ.getValue()));
			try {
				SourceConnector sourceConnector = sourceConnectorRepo.findByConnectionID(connectionId);
				TenantAdapterEntity tenantAdapterEntity = adapterRepository.findById(sourceConnector.getAdapterId())
						.get();
				if (sourceConnector == null)
					throw new CatsCustomException(
							new RuntimeException(AdapterServiceConstants.CONNECTOR_NOT_EXIST_MESSAGE),
							HttpStatus.INTERNAL_SERVER_ERROR.toString(),
							AdapterServiceConstants.CONNECTOR_NOT_EXIST_CODE);

				if (sourceConnector.getConnectionMasterStatus().equals(ConnectionStatusEnum.LIVE.getValue()))
					return;
				if (!sourceConnector.getConnectionMasterStatus().equals(ConnectionStatusEnum.NOT_STARTED.getValue()))
					return;

				ProtocolEntity protocolEntity = protocolRepository.findById(sourceConnector.getProtocolId())
						.orElseThrow(() -> new CatsCustomException(
								new RuntimeException(AdapterServiceConstants.PROTOCOL_NOT_EXIST_MESSAGE),
								HttpStatus.INTERNAL_SERVER_ERROR.toString(),
								AdapterServiceConstants.PROTOCOL_NOT_EXIST_CODE));
				MappingOfIndexEntity mapping = mappingOfIndexRepository.findByConnectionId(connectionId)
						.orElseThrow(() -> new CatsCustomException(
								new RuntimeException(AdapterServiceConstants.CONNECTOR_NOT_EXIST_MESSAGE),
								HttpStatus.INTERNAL_SERVER_ERROR.toString(),
								AdapterServiceConstants.CONNECTOR_NOT_EXIST_CODE));
				Map<String, String> indexWithAlias = new HashMap<>();
				Map<String, List<String>> indexWithTopics = new HashMap<>();
				Map<String, String> indexWithChunkType = new HashMap<>();
				Map<String, String> indexWithTopicCategorization = new HashMap<>();
				Map<String, String> indexWithLogGroup = new HashMap<>();
				Map<String, String> indexWithFileLocation = new HashMap<>();
				Map<String, String> indexWithFileSeparator = new HashMap<>();

				List<String> tags = tenantAdapterEntity.getTags().stream().map(tag -> tag.getTagName()).toList();

				for (MappingOfIndexEntity.MappingIndexWithConnectionInfo miwt : mapping
						.getMappingIndexWithConnectionInfo()) {
					String indexName = miwt.getIndexName();
					String alias = miwt.getFriendlyName();
					String chunkType = miwt.getChunkType();
					List<String> topics = miwt.getConnectionInfo().stream()
							.map(MappingOfIndexEntity.ConnectionInfo::getTopic).toList();
					indexWithAlias.put(indexName, alias);
					indexWithTopics.put(indexName, topics);
					indexWithChunkType.put(indexName, chunkType);
					indexWithLogGroup.put(indexName, miwt.getLogGroup());
					indexWithFileLocation.put(indexName,miwt.getFileLocation());
					indexWithFileSeparator.put(indexName,miwt.getSeparator());
					StringBuilder categorization = new StringBuilder();
					for (MappingOfIndexEntity.ConnectionInfo connInfo : miwt.getConnectionInfo()) {
						categorization.append(connInfo.getTopic()).append(":").append(connInfo.getCategorization());
						categorization.append(",");
					}
					categorization.replace(categorization.length() - 1, categorization.length(), "");
					indexWithTopicCategorization.put(indexName, categorization.toString());
				}

				Map<String, StreamInfoEntity> streamInfoEntityMap = streamRepository.findAllByConnectionId(connectionId)
						.stream().collect(Collectors.toMap(s -> s.getStreamName().toLowerCase(), Function.identity()));

				indexWithTopics.forEach((index, topicList) -> {
					String alias = indexWithAlias.get(index);
					String chunkType = indexWithChunkType.get(index);
					StreamInfoEntity streamInfo = streamInfoEntityMap.get(alias.toLowerCase());
					if (streamInfo == null) {
						throw new CatsCustomException(
								new RuntimeException(AdapterServiceConstants.STREAM_NOT_CREATED_MESSAGE),
								HttpStatus.INTERNAL_SERVER_ERROR.toString(),
								AdapterServiceConstants.STREAM_NOT_CREATED_CODE);
					}
					String topicCategorization = indexWithTopicCategorization.get(index);
					List<String> subDomainList = tenantAdapterEntity.getSubDomains().stream()
							.map(SubDomainEntity::getSubDomainName).toList();
					ConnectionInfoParameters connectionInfo = new ConnectionInfoParameters(alias, chunkType,
							tenantAdapterEntity.getDomain().getName(), subDomainList, tenantAdapterEntity.getOem(),
							topicCategorization, topicList, sourceConnector.getConnectionName(),
							indexWithLogGroup.get(index),indexWithFileLocation.getOrDefault(index,null),indexWithFileSeparator.getOrDefault(index,null), tags);
					deployStreamPipeline(protocolEntity, sourceConnector, streamInfo, connectionInfo);
				});

				updateConnectorStatus(sourceConnector);
			} catch (Exception e) {
				logger.info(" Deployment failed  : {}", e.getMessage());
			}

		});

		HashMap<String, String> response = new HashMap<>();
		response.put(AdapterServiceConstants.MESSAGE, AdapterServiceConstants.DEPLOYMENT_IN_PROGRESS_MESSAGE);
		return response;
	}

	private void updateConnectorStatus(SourceConnector sourceConnector) {
		sourceConnector.setConnectionMasterStatus(ConnectionStatusEnum.LIVE.getValue());
		sourceConnectorRepo.save(sourceConnector);
	}

	private void deployStreamPipeline(ProtocolEntity protocolEntity, SourceConnector sourceConnector,
			StreamInfoEntity streamInfo, ConnectionInfoParameters connectionInfo) {
		// added below code so as per chunk type processor cannot be applied, and stream
		// has only source and sink applications
		connectionInfo.setChunkType(Constants.REMOVE_CHUNK_TYPE);
		if (sourceConnector.getConnectionMasterStatus().equals(ConnectionStatusEnum.PAUSED.getValue()))
			scdfIntegrationService.unDeployStream(streamInfo.getStreamName());
		int i = 0;
		String sourceTopic = null;
		HashMap<String, String> finalProperties = new HashMap<>();
		List<String> configTypes = new ArrayList<>();
		configTypes.add(protocolEntity.getProtocolName());
		configTypes.add(ApplicationNameEnum.SINK_ELASTIC.getValue());
		if (connectionInfo.getChunkType().equalsIgnoreCase(AdapterServiceConstants.CHUNK_TYPE_SYSLOG))
			configTypes.add(ApplicationNameEnum.SYSLOG_PROCESSOR.getValue());
		if (connectionInfo.getChunkType().equalsIgnoreCase(AdapterServiceConstants.CHUNK_TYPE_JSON))
			configTypes.add(ApplicationNameEnum.JSON_PROCESSOR.getValue());
		if (connectionInfo.getChunkType().equalsIgnoreCase(AdapterServiceConstants.CHUNK_TYPE_XML))
			configTypes.add(ApplicationNameEnum.XML_TO_JSON_PROCESSOR.getValue());

		Map<String, ConfigData> configDataMap = configDataRepository.findByTypeIn(configTypes).stream()
				.collect(Collectors.toMap(ConfigData::getType, Function.identity()));

		ConfigData sourceConfig = configDataMap.get(protocolEntity.getProtocolName());
		if (sourceConfig != null) {
			HashMap<String, Object> sourceProperties = (HashMap<String, Object>) sourceConfig.getProperties();
			HashMap<String, String> applicationProperties = (HashMap<String, String>) sourceProperties
					.get(AdapterServiceConstants.APPLICATION);
			String configType = sourceConfig.getType();

			if (configType.equalsIgnoreCase(ApplicationNameEnum.SOURCE_KAFKA_STREAM.getValue())) {
				applicationProperties.put(AdapterServiceConstants.KAFKA_TOPIC_CATEGORY,
						connectionInfo.getCategorization());
				applicationProperties = handleKafkaProperties(applicationProperties, sourceConnector, connectionInfo);
				sourceTopic = applicationProperties.get(AdapterServiceConstants.BINDING_INTERNAL_PRODUCER_OUT);
			} else if (configType.equalsIgnoreCase(ApplicationNameEnum.SOURCE_ACTIVEMQ.getValue())) {
				applicationProperties = handleActiveMqProperties(applicationProperties, sourceConnector,
						connectionInfo.getTopics());
				sourceTopic = applicationProperties.get(AdapterServiceConstants.BINDING_ADD_MESSAGE_TO_SOURCE_OUT);
			} else if (configType.equalsIgnoreCase(ApplicationNameEnum.REST_API_V2.getValue())) {
				applicationProperties = handleRestApiProperties(applicationProperties, sourceConnector);
				sourceTopic = applicationProperties.get(AdapterServiceConstants.BINDING_INTERNAL_PRODUCER_OUT);
			} else if (configType.equalsIgnoreCase(ApplicationNameEnum.SOURCE_CLOUDWATCH.getValue())) {
				applicationProperties = handleSourceCloudWatchProperties(applicationProperties, sourceConnector,
						connectionInfo);
				sourceTopic = applicationProperties.get(AdapterServiceConstants.BINDING_INTERNAL_PRODUCER_OUT);
			}else if (configType.equalsIgnoreCase(ApplicationNameEnum.SOURCE_FTP.getValue())) {
				applicationProperties = handleFtpProperties(applicationProperties, sourceConnector,
						connectionInfo);
				sourceTopic = applicationProperties.get(AdapterServiceConstants.BINDING_INTERNAL_PRODUCER_OUT);
			}

			// sourceTopic =
			// applicationProperties.get("spring.cloud.stream.bindings.internalProducer-out-0.destination");
//			if (sourceTopic == null)
//				sourceTopic = applicationProperties.get("spring.cloud.stream.bindings.addMessageToSource-out-0.destination");

			// adding k8 specific properties for all source types
			applicationProperties.put(AdapterServiceConstants.MANAGEMENT_SERVER_PORT,
					AdapterServiceConstants.MANAGEMENT_PORT_VALUE);
			applicationProperties.put(AdapterServiceConstants.MANAGEMENT_BASE_PATH,
					AdapterServiceConstants.ACTUATOR_PATH);

			sourceProperties.put("application", applicationProperties);
			finalProperties = getFinalSCDFProperties(sourceProperties, streamInfo, i, finalProperties);
			i++;

		}
		ConfigData processorConfig = null;
		if (connectionInfo.getChunkType().equalsIgnoreCase(AdapterServiceConstants.CHUNK_TYPE_SYSLOG)) {
			processorConfig = configDataMap.get(ApplicationNameEnum.SYSLOG_PROCESSOR.getValue());
		} else if (connectionInfo.getChunkType().equalsIgnoreCase(AdapterServiceConstants.CHUNK_TYPE_JSON)) {
			processorConfig = configDataMap.get(ApplicationNameEnum.JSON_PROCESSOR.getValue());
		} else if (connectionInfo.getChunkType().equalsIgnoreCase(AdapterServiceConstants.CHUNK_TYPE_XML)) {
			processorConfig = configDataMap.get(ApplicationNameEnum.XML_TO_JSON_PROCESSOR.getValue());
		}

		if (processorConfig != null) {
			HashMap<String, Object> processProperties = (HashMap<String, Object>) processorConfig.getProperties();
			HashMap<String, String> applicationProperties = (HashMap<String, String>) processProperties
					.get("application");
			applicationProperties = handleProcessorProperties(applicationProperties, connectionInfo.getAlias());

			applicationProperties.put(AdapterServiceConstants.BINDING_TRANSFORM_IN, sourceTopic);
			applicationProperties.put(AdapterServiceConstants.BINDING_TRANSFORM_OUT, connectionInfo.getAlias());

			// adding k8 specific properties for all processors
			applicationProperties.put(AdapterServiceConstants.MANAGEMENT_SERVER_PORT,
					AdapterServiceConstants.MANAGEMENT_PORT_VALUE);
			applicationProperties.put(AdapterServiceConstants.MANAGEMENT_BASE_PATH,
					AdapterServiceConstants.ACTUATOR_PATH);

			processProperties.put(AdapterServiceConstants.APPLICATION, applicationProperties);
			finalProperties = getFinalSCDFProperties(processProperties, streamInfo, i, finalProperties);
			i++;
		}

		ConfigData sinkConfig = configDataMap.get(ApplicationNameEnum.SINK_ELASTIC.getValue());
		if (sinkConfig != null) {
			HashMap<String, Object> sinkProperties = (HashMap<String, Object>) sinkConfig.getProperties();
			HashMap<String, String> applicationProperties = (HashMap<String, String>) sinkProperties
					.get(AdapterServiceConstants.APPLICATION);

			applicationProperties = handleSinkElasticProperties(applicationProperties, connectionInfo.getAlias(),
					sourceConnector);

			if (connectionInfo.getChunkType() != null && (connectionInfo.getChunkType()
					.equalsIgnoreCase(AdapterServiceConstants.CHUNK_TYPE_SYSLOG)
					|| connectionInfo.getChunkType().equalsIgnoreCase(AdapterServiceConstants.CHUNK_TYPE_JSON)
					|| connectionInfo.getChunkType().equalsIgnoreCase(AdapterServiceConstants.CHUNK_TYPE_XML))) {
				applicationProperties.put(AdapterServiceConstants.BINDING_MESSAGE_SAVED_IN, connectionInfo.getAlias());
			} else {
				applicationProperties.put(AdapterServiceConstants.BINDING_MESSAGE_SAVED_IN, sourceTopic);
			}

			// adding k8 specific properties for all sink types
			applicationProperties.put(AdapterServiceConstants.MANAGEMENT_SERVER_PORT,
					AdapterServiceConstants.MANAGEMENT_PORT_VALUE);
			applicationProperties.put(AdapterServiceConstants.MANAGEMENT_BASE_PATH,
					AdapterServiceConstants.ACTUATOR_PATH);

			sinkProperties.put(AdapterServiceConstants.APPLICATION, applicationProperties);


			finalProperties = getFinalSCDFProperties(sinkProperties, streamInfo, i, finalProperties);

		}

		try {
			scdfIntegrationService.deployStream(streamInfo.getStreamName(), finalProperties);

		} catch (Exception e) {
			sourceConnector.setConnectionMasterStatus(ConnectionStatusEnum.CONNECTION_ERROR.getValue());
			sourceConnectorRepo.save(sourceConnector);
		}

	}

	private HashMap<String, String> handleProcessorProperties(HashMap<String, String> applicationProperties,
			String indexName) {
		applicationProperties.forEach((key, value) -> {
			switch (key) {
			case AdapterServiceConstants.BINDING_TRANSFORM_IN:
				applicationProperties.put(key, "");
				break;
			case AdapterServiceConstants.BINDING_TRANSFORM_OUT:
				applicationProperties.put(key, indexName);
				break;
			}
		});
		applicationProperties.put(AdapterServiceConstants.SPRING_CLOUD_STREAM_KAFKA_BROKERS, scdfKafkaIP);
		return applicationProperties;
	}

	private HashMap<String, String> handleSinkElasticProperties(HashMap<String, String> applicationProperties,
			String indexName, SourceConnector sourceConnector) {
		applicationProperties.forEach((key, value) -> {
			switch (key) {
			case AdapterServiceConstants.ELASTIC_INDEX_NAME:
				applicationProperties.put(key, indexName.toLowerCase());
				break;
			case AdapterServiceConstants.ELASTIC_LOG_ID:
				applicationProperties.put(key, sourceConnector.getConnectionID());
				break;
			case AdapterServiceConstants.SPRING_BINDING_DESTINATION:
				applicationProperties.put(key, indexName);
				break;
			case AdapterServiceConstants.SPRING_BINDING_GROUP:
				applicationProperties.put(key, UUID.randomUUID().toString());
				break;
			case AdapterServiceConstants.STREAM_ID:
				applicationProperties.put(key, indexName);
				break;
			case AdapterServiceConstants.REDIS_MASTER:
				applicationProperties.put(key, redisMaster);
				break;
			case AdapterServiceConstants.REDIS_NODES:
				applicationProperties.put(key, redisNodes);
				break;
			}
		});

		applicationProperties.put(AdapterServiceConstants.ELASTIC_IS_MULTI_WAREHOUSE, "false");
		applicationProperties.put(AdapterServiceConstants.CONNECTION_FAILURE_TOPIC, scdfInternalKafkaTopic);
		applicationProperties.put(AdapterServiceConstants.SPRING_ELASTICSEARCH_CLUSTER_NODES, clusterNodes);
		applicationProperties.put(AdapterServiceConstants.SPRING_ELASTICSEARCH_CLUSTER_NAME, clusterName);
		applicationProperties.put(AdapterServiceConstants.SPRING_ELASTICSEARCH_USERNAME, clusterUserName);
		applicationProperties.put(AdapterServiceConstants.SPRING_ELASTICSEARCH_PASSWORD, clusterUserPassword);
		applicationProperties.put(AdapterServiceConstants.SPRING_CLOUD_STREAM_KAFKA_BROKERS, scdfKafkaIP);
		applicationProperties.put("elasticsearch.auth.enabled",authEnabled+"");
		applicationProperties.put("security.encryption.key",base64Key);
		return applicationProperties;
	}

	private HashMap<String, String> getFinalSCDFProperties(HashMap<String, Object> properties,
			StreamInfoEntity streamInfoEntity, int position, HashMap<String, String> finalProperties) {

		String applicationName = streamInfoEntity.getApplicationNames().get(position).split(":")[0];

		HashMap<String, String> applicationProperties = (HashMap<String, String>) properties
				.get(AdapterServiceConstants.APPLICATION);
		HashMap<String, String> deploymentProperties = (HashMap<String, String>) properties
				.get(AdapterServiceConstants.DEPLOYMENT);

		applicationProperties.forEach((s, s2) -> finalProperties.put("app." + applicationName + "." + s, s2));
		deploymentProperties.forEach((s, s2) -> finalProperties.put("deployer." + applicationName + "." + s, s2));
		return finalProperties;
	}

	private HashMap<String, String> handleKafkaProperties(HashMap<String, String> applicationProperties,
			SourceConnector sourceConnector, ConnectionInfoParameters connectionInfo) {
		applicationProperties.forEach((key, value) -> {
			switch (key) {
			case AdapterServiceConstants.EXTERNAL_KAFKA_BOOTSTRAP_SERVERS,
					AdapterServiceConstants.EXTERNAL_KAFKA_GROUP_ID:

				List<Map<String, Object>> listOfMaps = sourceConnector.getFormFields();
				Optional<Map<String, Object>> result = listOfMaps.stream().filter(map -> map.containsKey(value))
						.findFirst();

				applicationProperties.put(key, result.isEmpty() ? "" : (String) result.get().get(value));
				break;
			case AdapterServiceConstants.BINDING_INTERNAL_PRODUCER_OUT:
				applicationProperties.put(key, UUID.randomUUID().toString() + "-source");
				break;
			case AdapterServiceConstants.CONNECTION_DETAILS:
				applicationProperties.put(key, getConnectionDetails(connectionInfo));
				break;
			case AdapterServiceConstants.EXTERNAL_KAFKA_TOPIC_ID:
				if (connectionInfo.getTopics().size() > 0)
					applicationProperties.put(key,
							connectionInfo.getTopics().size() == 1 ? connectionInfo.getTopics().get(0)
									: String.join(",", connectionInfo.getTopics()));
				break;

           case AdapterServiceConstants.REDIS_MASTER:
				applicationProperties.put(key, redisMaster);
				break;
           case AdapterServiceConstants.REDIS_NODES:
				applicationProperties.put(key, redisNodes);
				break;
			}
		});
		applicationProperties.put(AdapterServiceConstants.KAFKA_BINDER_BROKERS, scdfKafkaIP);
		applicationProperties.put(AdapterServiceConstants.CONNECTION_FAILURE_TOPIC, scdfInternalKafkaTopic);
		return applicationProperties;
	}

	private String getConnectionDetails(ConnectionInfoParameters connectionInfo) {
		try {
			String jsonString = objectMapper.writeValueAsString(connectionInfo);
			return Base64.getEncoder().encodeToString(jsonString.getBytes(StandardCharsets.UTF_8));
		} catch (JsonProcessingException e) {
			throw new CatsCustomException(new IllegalArgumentException("base 64 conversion issue"),
					HttpStatus.INTERNAL_SERVER_ERROR.toString(), "base64.conversion.failed");
		}
	}

	private HashMap<String, String> handleActiveMqProperties(HashMap<String, String> applicationProperties,
			SourceConnector sourceConnector, List<String> topicList) {
		applicationProperties.forEach((key, value) -> {
			switch (key) {
			case AdapterServiceConstants.SPRING_ACTIVEMQ_BROKER_URL, AdapterServiceConstants.SPRING_ACTIVEMQ_USER,
					AdapterServiceConstants.SPRING_ACTIVEMQ_PASSWORD:

				List<Map<String, Object>> listOfMaps = sourceConnector.getFormFields();
				Optional<Map<String, Object>> result = listOfMaps.stream().filter(map -> map.containsKey(value))
						.findFirst();

				applicationProperties.put(key, result.isEmpty() ? "" : (String) result.get().get(value));
				break;
			case AdapterServiceConstants.BINDING_ADD_MESSAGE_TO_SOURCE_OUT:
				applicationProperties.put(key, UUID.randomUUID().toString());
				break;
			case AdapterServiceConstants.ACTIVE_MQ_TOPIC:
				if (topicList.size() > 0)
					applicationProperties.put(key,
							topicList.size() == 1 ? topicList.get(0) : String.join(",", topicList));
				break;
			}
		});
		applicationProperties.put(AdapterServiceConstants.KAFKA_BINDER_BROKERS, scdfKafkaIP);
		return applicationProperties;
	}

	private HashMap<String, String> handleRestApiProperties(HashMap<String, String> applicationProperties,
			SourceConnector sourceConnector) {
		applicationProperties.forEach((key, value) -> {
			switch (key) {
			case AdapterServiceConstants.KAFKA_BINDER_BROKERS:
				applicationProperties.put(key, scdfInternalKafkaTopic);
				break;
			case AdapterServiceConstants.KAFKA_PRODUCER_MAX_REQUEST_SIZE:
				applicationProperties.put(key, kafkaMaxRequestSize);
				break;
			case AdapterServiceConstants.CONNECTION_DETAILS:
				String objectInfo = restApiConnectionObjectSetup(sourceConnector);
				applicationProperties.put(key, objectInfo);
				break;

			case AdapterServiceConstants.BINDING_INTERNAL_PRODUCER_OUT:
				applicationProperties.put(key, UUID.randomUUID().toString());
				break;
			}
		});
		applicationProperties.put(AdapterServiceConstants.KAFKA_BINDER_BROKERS, scdfKafkaIP);
		return applicationProperties;
	}

	private String restApiConnectionObjectSetup(SourceConnector sourceConnector) {
		ConnectionInfoParametersAPI connectionInfoParametersAPI = new ConnectionInfoParametersAPI();

		DomainEntity domain = domainRepository.findById(sourceConnector.getDomainId())
				.orElseThrow(() -> new CatsCustomException(
						new IllegalArgumentException(AdapterServiceConstants.CONNECTION_DOSE_NOT_EXIST),
						HttpStatus.NOT_FOUND.toString(), AdapterServiceConstants.DATA_DOES_NOT_EXIST));
		SubDomainEntity subDomain = subDomainRepository.findById(sourceConnector.getSubDomainId())
				.orElseThrow(() -> new CatsCustomException(
						new IllegalArgumentException(AdapterServiceConstants.CONNECTION_DOSE_NOT_EXIST),
						HttpStatus.NOT_FOUND.toString(), AdapterServiceConstants.DATA_DOES_NOT_EXIST));
		TenantAdapterEntity adapter = adapterRepository.findById(sourceConnector.getAdapterId())
				.orElseThrow(() -> new CatsCustomException(
						new IllegalArgumentException(AdapterServiceConstants.CONNECTION_DOSE_NOT_EXIST),
						HttpStatus.NOT_FOUND.toString(), AdapterServiceConstants.DATA_DOES_NOT_EXIST));
		ProtocolEntity protocol = protocolRepository.findById(sourceConnector.getProtocolId())
				.orElseThrow(() -> new CatsCustomException(
						new IllegalArgumentException(AdapterServiceConstants.CONNECTION_DOSE_NOT_EXIST),
						HttpStatus.NOT_FOUND.toString(), AdapterServiceConstants.DATA_DOES_NOT_EXIST));

		Optional<MappingOfIndexEntity> mappingOfIndex = mappingOfIndexRepository
				.findByConnectionId(sourceConnector.getConnectionID());

		if (mappingOfIndex.isPresent()) {
			List<MappingIndexWithConnectionInfo> mappingIndexWithConnectionInfo = mappingOfIndex.get()
					.getMappingIndexWithConnectionInfo();

			List<MappingOfIndexEntity.ConnectionInfo> connInfos = mappingIndexWithConnectionInfo.get(0)
					.getConnectionInfo();
			connectionInfoParametersAPI.setChunkType(mappingIndexWithConnectionInfo.get(0).getChunkType());
			connectionInfoParametersAPI.setAlias(mappingIndexWithConnectionInfo.get(0).getFriendlyName());
			connectionInfoParametersAPI.setCategorization(connInfos.get(0).getCategorization());
		}

		connectionInfoParametersAPI.setDomain(domain.getName());
		connectionInfoParametersAPI.setSubDomain(subDomain.getSubDomainName());
		connectionInfoParametersAPI.setOem(adapter.getOem());
		connectionInfoParametersAPI.setProtocol(protocol.getProtocolName());
		connectionInfoParametersAPI.setConnectionName(sourceConnector.getConnectionName());

		List<Map<String, Object>> formInfo = sourceConnector.getFormFields();
		Map<String, Object> visibleKeyValues = extractVisibleKeyValues(formInfo);

		connectionInfoParametersAPI.setStart(LocatDateAndTimeUtils
				.parseToLocalDateTime_12((String) visibleKeyValues.get(AdapterServiceConstants.BATCH_START))); // localdatetime
		if (((String) visibleKeyValues.get("batch_end_date")) != null) {
			connectionInfoParametersAPI.setEnd(LocatDateAndTimeUtils
					.parseToLocalDateTime_12((String) visibleKeyValues.get(AdapterServiceConstants.BATCH_END_DATE))); // localdatetime
		}

		connectionInfoParametersAPI.setSchedule(
				(boolean) visibleKeyValues.get(AdapterServiceConstants.SCHEDULE).equals(AdapterServiceConstants.REPEAT)
						? true
						: false);

		connectionInfoParametersAPI.setScheduleTime(visibleKeyValues.get(AdapterServiceConstants.SCHEDULE_EVERY) != null
				? ((Number) visibleKeyValues.get(AdapterServiceConstants.SCHEDULE_EVERY)).longValue()
				: 0);
		connectionInfoParametersAPI
				.setScheduleUnit((String) visibleKeyValues.get(AdapterServiceConstants.SCHEDULE_OPTION));

		connectionInfoParametersAPI.setUrl((String) visibleKeyValues.get(AdapterServiceConstants.URL));
		connectionInfoParametersAPI.setMethod((String) visibleKeyValues.get(AdapterServiceConstants.METHOD));

		connectionInfoParametersAPI.setHeaders(
				convertMapToObject((Map<String, String>) visibleKeyValues.get(AdapterServiceConstants.HEADER)));
		connectionInfoParametersAPI.setQueryParameters(convertMapToObject(
				(Map<String, String>) visibleKeyValues.get(AdapterServiceConstants.QUERY_PARAMETERS)));

		connectionInfoParametersAPI.setBody(visibleKeyValues.get(AdapterServiceConstants.BODY));
		connectionInfoParametersAPI.setContentType((String) visibleKeyValues.get(AdapterServiceConstants.CONTENT_TYPE));

		connectionInfoParametersAPI.setTimeout(visibleKeyValues.get(AdapterServiceConstants.TIMEOUT) != null
				? ((Number) visibleKeyValues.get(AdapterServiceConstants.TIMEOUT)).longValue()
				: 0);
		connectionInfoParametersAPI
				.setTimeOutUnit((String) visibleKeyValues.get(AdapterServiceConstants.TIMEOUT_OPTION));

		connectionInfoParametersAPI.setRetryCount(visibleKeyValues.get(AdapterServiceConstants.RETRY_COUNT) != null
				? ((Number) visibleKeyValues.get(AdapterServiceConstants.RETRY_COUNT)).intValue()
				: 0);

		connectionInfoParametersAPI.setAuthType(visibleKeyValues.get("auth_type") != null
				? AuthType.valueOf((String) visibleKeyValues.get(AdapterServiceConstants.AUTH_TYPE))
				: AuthType.NONE);

		connectionInfoParametersAPI.setSslVerify(visibleKeyValues.get(AdapterServiceConstants.SSL_VERIFY) != null
				? (boolean) visibleKeyValues.get(AdapterServiceConstants.SSL_VERIFY)
				: false);
		connectionInfoParametersAPI
				.setTrustStorePassword((String) visibleKeyValues.get(AdapterServiceConstants.TRUSTSTORE_PASSWORD));
		connectionInfoParametersAPI
				.setKeyStorePassword((String) visibleKeyValues.get(AdapterServiceConstants.KEYSTORE_PASSWORD));
		connectionInfoParametersAPI.setKeyPassword((String) visibleKeyValues.get(AdapterServiceConstants.KEY_PASSWORD));
		connectionInfoParametersAPI
				.setHostnameVerification(visibleKeyValues.get(AdapterServiceConstants.HOSTNAME_VERIFICATION) != null
						? (boolean) visibleKeyValues.get(AdapterServiceConstants.HOSTNAME_VERIFICATION)
						: false);
		connectionInfoParametersAPI
				.setCertificateFile((String) visibleKeyValues.get(AdapterServiceConstants.CERTIFICATE_FILE));
		connectionInfoParametersAPI
				.setTruststoreFile((String) visibleKeyValues.get(AdapterServiceConstants.TRUSTSTORE_FILE));
		connectionInfoParametersAPI
				.setKeyStoreFile((String) visibleKeyValues.get(AdapterServiceConstants.KEYSTORE_FILE));
		connectionInfoParametersAPI
				.setSslTslProtocol((String) visibleKeyValues.get(AdapterServiceConstants.SSL_TSL_PROTOCOL));

		AuthCredentials authCredentials = new AuthCredentials();
		switch (visibleKeyValues.get(AdapterServiceConstants.AUTH_TYPE) != null
				? (String) visibleKeyValues.get(AdapterServiceConstants.AUTH_TYPE)
				: AdapterServiceConstants.NO_AUTH) {
		case AdapterServiceConstants.BASIC:
			// BASIC
			authCredentials.setUsername((String) visibleKeyValues.get(AdapterServiceConstants.USERNAME));
			authCredentials.setPassword((String) visibleKeyValues.get(AdapterServiceConstants.PASSWORD));
			break;

		case AdapterServiceConstants.BEARER:

			// BEARER
			authCredentials.setToken((String) visibleKeyValues.get(AdapterServiceConstants.TOKEN_URL));
			break;
		case AdapterServiceConstants.API_KEY:
			// API_KEY
			authCredentials.setKey((String) visibleKeyValues.get(AdapterServiceConstants.KEY1));
			authCredentials.setHeaderName((String) visibleKeyValues.get(AdapterServiceConstants.HEADER_NAME));

			break;

		default:
			break;
		}

		connectionInfoParametersAPI.setAuthCredentials(authCredentials);

		try {
			String jsonString = objectMapper.writeValueAsString(connectionInfoParametersAPI);
			return Base64.getEncoder().encodeToString(jsonString.getBytes(StandardCharsets.UTF_8));
		} catch (JsonProcessingException e) {

			throw new CatsCustomException(new IllegalArgumentException("base 64 conversion issue"),
					HttpStatus.INTERNAL_SERVER_ERROR.toString(), "base64.conversion.failed");
		}

	}

	private List<Parameters> convertMapToObject(Map<String, String> queryParameter) {

		Map<String, Parameters> tempMap = new HashMap<>();

		for (Map.Entry<String, String> entry : queryParameter.entrySet()) {
			String fullKey = entry.getKey();
			String value = entry.getValue();
            if(value==null || value.isEmpty()){
                continue;
            }
			String[] parts = fullKey.split("_");

			String field = parts[0];
			String index = parts[1];
			Parameters qp = tempMap.getOrDefault(index, new Parameters(null, null, null));

			switch (field) {
			case AdapterServiceConstants.KEY:
				qp.setKey(value);
				break;
			case AdapterServiceConstants.VALUE:
				qp.setValue(value);
				break;
			case AdapterServiceConstants.TYPE:
				qp.setType(value);
				break;
			}

			tempMap.put(index, qp);
		}

		return new ArrayList<>(tempMap.values());
	}

	private Map<String, Object> extractVisibleKeyValues(List<Map<String, Object>> input) {
		Map<String, Object> result = new HashMap<>();

		for (Map<String, Object> item : input) {
			boolean isNestedHandled = false;

			if (item.containsKey(AdapterServiceConstants.KEY)) {
				String key = (String) item.get(AdapterServiceConstants.KEY);
				Object isShow = item.get(AdapterServiceConstants.IS_SHOW);

				if (Boolean.TRUE.equals(isShow) && item.containsKey(key)) {
					result.put(key, item.get(key));
				}

				if (item.containsKey(AdapterServiceConstants.KEY_NUM)) {
					String keyNum = (String) item.get(AdapterServiceConstants.KEY_NUM);
					if (item.containsKey(keyNum)) {
						result.put(keyNum, item.get(keyNum));
					}
				}

				Object matchingField = item.get(key);
				if (matchingField instanceof List) {
					List<?> list = (List<?>) matchingField;
					if (!list.isEmpty() && list.get(0) instanceof Map) {
						Map<String, Object> nestedResult = extractVisibleKeyValues((List<Map<String, Object>>) list);
						result.put(key, nestedResult);
						isNestedHandled = true;
					}
				}
			}

			for (Map.Entry<String, Object> entry : item.entrySet()) {
				Object value = entry.getValue();

				if (value instanceof List) {
					List<?> list = (List<?>) value;
					if (!list.isEmpty() && list.get(0) instanceof Map) {
						Map<String, Object> nestedResult = extractVisibleKeyValues((List<Map<String, Object>>) list);

						if (!isNestedHandled) {
							result.putAll(nestedResult);
						}
					}
				} else if (value instanceof Map) {
					Map<String, Object> nestedMap = (Map<String, Object>) value;
					Map<String, Object> nestedResult = extractVisibleKeyValues(Collections.singletonList(nestedMap));

					if (!isNestedHandled) {
						result.putAll(nestedResult);
					}
				}
			}
		}
		return result;
	}

	public Set<String> getStreamNamesFromConnectionIds(Set<String> connectionIds) {
		return mappingOfIndexRepository.findAllByConnectionIdIn(connectionIds).stream()
				.flatMap(mapping -> mapping.getMappingIndexWithConnectionInfo().stream())
				.map(MappingOfIndexEntity.MappingIndexWithConnectionInfo::getFriendlyName).filter(Objects::nonNull)
				.collect(Collectors.toSet());
	}

	public void stopStreams(Set<String> streamNames) {
		for (String streamName : streamNames) {
			try {
				scdfIntegrationService.unDeployStream(streamName);
			} catch (Exception e) {
				logger.error("Failed to undeploy stream: {}", streamName, e);
			}
		}
	}

	public void disablePipeline(Set<String> connectionIds) {
		List<PipelineEntity> pipelines = pipelineRepository.findAllByConnectionIdIn(connectionIds);

		Set<String> livePipelineIds = pipelines.stream()
				.filter(pipeline -> ConnectionStatusEnum.LIVE.getValue().equals(pipeline.getPipelineStatus()))
				.map(PipelineEntity::getPipelineId).collect(Collectors.toSet());

		if (!livePipelineIds.isEmpty())
			stopStreams(livePipelineIds);

		pipelines.forEach(pipeline -> pipeline.setPipelineStatus(ConnectionStatusEnum.ADAPTER_DISABLE.getValue()));
		pipelineRepository.saveAll(pipelines);
	}

	private HashMap<String, String> handleSourceCloudWatchProperties(HashMap<String, String> applicationProperties,
			SourceConnector sourceConnector, ConnectionInfoParameters connectionInfo) {
		List<Map<String, Object>> listFormFields = (List<Map<String, Object>>) sourceConnector.getFormFields();
		AwsCloudWatchConfig awsCloudConfig = convertIntoAwsConfig(listFormFields);

		applicationProperties.forEach((key, value) -> {
			switch (key) {
				case AdapterServiceConstants.CLOUDWATCH_REGION:
					applicationProperties.put(key, awsCloudConfig.getRegion());
					break;
				case AdapterServiceConstants.CLOUDWATCH_ACCESS_KEY:
					applicationProperties.put(key, awsCloudConfig.getAccessKey());
					break;

				case AdapterServiceConstants.CLOUDWATCH_SECRET_KEY:
					applicationProperties.put(key, awsCloudConfig.getSecretKey());
					break;

				case AdapterServiceConstants.CLOUDWATCH_ENDPOINT:
					applicationProperties.put(key, awsCloudConfig.getCloudWatchEndpoint());
					break;

				case AdapterServiceConstants.AWS_STS_ROLE_ARN:
					applicationProperties.put(key, awsCloudConfig.getRoleArn());
					break;

				case AdapterServiceConstants.CLOUDWATCH_CONNECTIONDETAILS:
					applicationProperties.put(key, prepareAwsConnectionDetails(connectionInfo));

					break;
				case AdapterServiceConstants.BINDING_INTERNAL_PRODUCER_OUT:
					applicationProperties.put(key, UUID.randomUUID().toString());
					break;
			}
		});

		return applicationProperties;

	}

	private String prepareAwsConnectionDetails(ConnectionInfoParameters connectionInfo) {
		CloudwatchConnectionDetails cloudWatchConnectDetails = new CloudwatchConnectionDetails();
		cloudWatchConnectDetails.setLogGroup(connectionInfo.getLogGroup());
		cloudWatchConnectDetails.setLogStreamWildCards(connectionInfo.getTopics());
		cloudWatchConnectDetails.setDomain(connectionInfo.getDomain());
		cloudWatchConnectDetails.setSubDomains(connectionInfo.getSubDomains());
		cloudWatchConnectDetails.setOem(connectionInfo.getOem());
		cloudWatchConnectDetails.setCategorization(connectionInfo.getCategorization().split(":")[1]);
		cloudWatchConnectDetails.setChunkType(connectionInfo.getChunkType());
		cloudWatchConnectDetails.setConnectionName(connectionInfo.getConnectionName());
		String connectionDetail = AwsConnectionDetailsToBase64(cloudWatchConnectDetails);
		return connectionDetail;
	}

	private AwsCloudWatchConfig convertIntoAwsConfig(List<Map<String, Object>> listFormFields) {
		AwsCloudWatchConfig awsCloudConfig = new AwsCloudWatchConfig();
		for (Map<String, Object> field : listFormFields) {

			if (field.containsKey("credential_access_key")) {
				awsCloudConfig.setAccessKey((String) field.get("credential_access_key"));
			} else if (field.containsKey("credential_secret_key")) {
				awsCloudConfig.setSecretKey((String) field.get("credential_secret_key"));
			} else if (field.containsKey("aws_region")) {
				awsCloudConfig.setRegion((String) field.get("aws_region"));
			} else if (field.containsKey("cloudwatch_endpoint")) {
				awsCloudConfig.setCloudWatchEndpoint((String) field.get("cloudwatch_endpoint"));
			} else if (field.containsKey("role_arn")) {
				awsCloudConfig.setRoleArn((String) field.get("role_arn"));
			}
		}

		return awsCloudConfig;
	}

	public String AwsConnectionDetailsToBase64(CloudwatchConnectionDetails connectionDetails) {
		try {
			String jsonString = objectMapper.writeValueAsString(connectionDetails);
			return Base64.getEncoder().encodeToString(jsonString.getBytes(StandardCharsets.UTF_8));
		} catch (JsonProcessingException e) {
			throw new CatsCustomException(new IllegalArgumentException("base 64 conversion issue"),
					HttpStatus.INTERNAL_SERVER_ERROR.toString(), "cloudwatch.connectiondetail.base64.error");
		}
	}



	private HashMap<String, String> handleFtpProperties(HashMap<String, String> applicationProperties,
														SourceConnector sourceConnector, ConnectionInfoParameters connectionInfo) {
		List<Map<String, Object>> listFormFields = (List<Map<String, Object>>) sourceConnector.getFormFields();
		Map<String, Object> ftpConfigMAp = extractVisibleKeyValues(listFormFields);

		applicationProperties.forEach((key, value) -> {
			switch (key) {
				case AdapterServiceConstants.FTP_CONNECTION_DETAILS:
					applicationProperties.put(key, prepareFtpConnectionDetails(sourceConnector,connectionInfo));
					break;
				case AdapterServiceConstants.BINDING_INTERNAL_PRODUCER_OUT:
					applicationProperties.put(key, UUID.randomUUID().toString());
					break;
				case AdapterServiceConstants.KAFKA_BINDER_BROKERS:
					applicationProperties.put(key, scdfKafkaIP);
					break;
			}
		});

		return applicationProperties;

	}

	private String prepareFtpConnectionDetails(SourceConnector sourceConnector,ConnectionInfoParameters connectionInfo) {
		Map<String, Object> formDataMap = extractVisibleKeyValues(sourceConnector.getFormFields());
		int port = ((Number) formDataMap.get(Constants.PORT)).intValue();
		boolean isSchedule = AdapterServiceConstants.REPEAT.equalsIgnoreCase((String) formDataMap.get(AdapterServiceConstants.SCHEDULE))? true: false;

		FtpConnectionDetailsDTO ftpConnectionDetailsDTO = new FtpConnectionDetailsDTO();
		ftpConnectionDetailsDTO.setHost((String)formDataMap.get(Constants.IP));
		ftpConnectionDetailsDTO.setPort(port);
		ftpConnectionDetailsDTO.setUserName((String)formDataMap.get(Constants.USER_NAME));
		ftpConnectionDetailsDTO.setPassword((String)formDataMap.get(Constants.PASSWORD));
		ftpConnectionDetailsDTO.setSchedule(isSchedule);
		ftpConnectionDetailsDTO.setStart((String)formDataMap.get(AdapterServiceConstants.BATCH_START));
		ftpConnectionDetailsDTO.setEnd((String)formDataMap.get(AdapterServiceConstants.BATCH_END_DATE));
		if(isSchedule){
			long scheduleEvery = ((Number)formDataMap.get(AdapterServiceConstants.SCHEDULE_EVERY)).longValue();
			ftpConnectionDetailsDTO.setScheduleTime(scheduleEvery);
		}

		ftpConnectionDetailsDTO.setScheduleUnit((String)formDataMap.get(AdapterServiceConstants.SCHEDULE_OPTION));
		ftpConnectionDetailsDTO.setScheduleUnit((String)formDataMap.get(AdapterServiceConstants.SCHEDULE_OPTION));


		ftpConnectionDetailsDTO.setFileLocation(connectionInfo.getFileLocation());
		ftpConnectionDetailsDTO.setSeparator(connectionInfo.getFileSeparator());
		ftpConnectionDetailsDTO.setWildCard(connectionInfo.getTopics());

		ftpConnectionDetailsDTO.setDomain(connectionInfo.getDomain());
		ftpConnectionDetailsDTO.setSubDomain(connectionInfo.getSubDomains());
		ftpConnectionDetailsDTO.setOem(connectionInfo.getOem());
		ftpConnectionDetailsDTO.setCategory(connectionInfo.getCategorization().split(":")[1]);
		ftpConnectionDetailsDTO.setChunkType(connectionInfo.getChunkType());
		ftpConnectionDetailsDTO.setConnectionName(connectionInfo.getConnectionName());
		ftpConnectionDetailsDTO.setTag(connectionInfo.getTags());


		String connectionDetail = ftpConnectionDetailsToBase64(ftpConnectionDetailsDTO);
		return connectionDetail;
	}

	public String ftpConnectionDetailsToBase64(FtpConnectionDetailsDTO ftpConnectionDetailsDTO) {
		try {
			String jsonString = objectMapper.writeValueAsString(ftpConnectionDetailsDTO);
			return Base64.getEncoder().encodeToString(jsonString.getBytes(StandardCharsets.UTF_8));
		} catch (JsonProcessingException e) {
			throw new CatsCustomException(new IllegalArgumentException("base 64 conversion issue"),
					HttpStatus.INTERNAL_SERVER_ERROR.toString(), "ftp.connectiondetail.base64.error");
		}
	}



}