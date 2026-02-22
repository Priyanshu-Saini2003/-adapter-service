package com.in2it.cats.adapter.serviceImpl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationOperation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.aggregation.GroupOperation;
import org.springframework.data.mongodb.core.aggregation.LookupOperation;
import org.springframework.data.mongodb.core.aggregation.MatchOperation;
import org.springframework.data.mongodb.core.aggregation.ReplaceRootOperation;
import org.springframework.data.mongodb.core.aggregation.UnwindOperation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.adapter.config.SequenceGeneratorConfig;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.constantData.AdapterServiceConstants;
import com.in2it.cats.adapter.dto.ConnectionFilterDTO;
import com.in2it.cats.adapter.dto.ConnectionListDTO;
import com.in2it.cats.adapter.dto.ConnectionStatus;
import com.in2it.cats.adapter.dto.ConnectionStatus.StatusCount;
import com.in2it.cats.adapter.dto.FilterDropDownCommanDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.entity.MappingOfIndexEntity;
import com.in2it.cats.adapter.entity.PipelineEntity;
import com.in2it.cats.adapter.entity.SourceConnector;
import com.in2it.cats.adapter.entity.TenantAdapterEntity;
import com.in2it.cats.adapter.enums.ConnectionStatusEnum;
import com.in2it.cats.adapter.enums.MasterCollectionEnum;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.master.entity.ConnectionMasterStatus;
import com.in2it.cats.adapter.master.entity.DataLakeCategoryMaster;
import com.in2it.cats.adapter.master.entity.DomainEntity;
import com.in2it.cats.adapter.master.entity.ProtocolEntity;
import com.in2it.cats.adapter.master.entity.SubDomainEntity;
import com.in2it.cats.adapter.repo.AdapterRepository;
import com.in2it.cats.adapter.repo.AlarmTypeMasterRepository;
import com.in2it.cats.adapter.repo.ConnectorMasterStatusRepo;
import com.in2it.cats.adapter.repo.DataLakeCategoryMasterRepository;
import com.in2it.cats.adapter.repo.DomainRepository;
import com.in2it.cats.adapter.repo.MappingOfIndexRepository;
import com.in2it.cats.adapter.repo.NodeConfigurationRepository;
import com.in2it.cats.adapter.repo.PipelineRepository;
import com.in2it.cats.adapter.repo.ProtocolRepository;
import com.in2it.cats.adapter.repo.RuleSeverityMasterRepository;
import com.in2it.cats.adapter.repo.SourceConnectorRepo;
import com.in2it.cats.adapter.repo.StreamRepository;
import com.in2it.cats.adapter.repo.SubDomainRepository;
import com.in2it.cats.adapter.repo.WarehouseIndexSetRepository;
import com.in2it.cats.adapter.service.AdapterConnectionService;

@Service
@RequiredArgsConstructor
public class AdapterConnectionServiceImpl implements AdapterConnectionService{

    private final AdapterRepository adapterRepository;

    private final DomainRepository domainRepository;

    private final SubDomainRepository subDomainRepository;

    private final MongoTemplate mongoTemplate;

    private final StreamRepository streamRepository;

    private final ProtocolRepository protocolRepository;

    private final SourceConnectorRepo sourceConnectorRepo;

    private final PipelineRepository pipelineRepository;

    private final ConnectorMasterStatusRepo connectorMasterStatusRepo;

    private final MappingOfIndexRepository mappingOfIndexRepository;

    private final DataLakeCategoryMasterRepository dataLakeCategoryMasterRepository;

    private final AdapterStreamServiceImpl adapterStreamServiceImpl;


    /**
     * This Method will return all the filter items for connection.
     */
    @Override
    public ResponseDTO connectionFilterItems() {
        Map<String, List<FilterDropDownCommanDTO>> filterDropDownResponse = new LinkedHashMap<>();

        List<FilterDropDownCommanDTO> filterDropDownResponseHelper = new ArrayList<>();

        List<DomainEntity> domains = domainRepository.findAll();
        for (DomainEntity domain : domains) {
            FilterDropDownCommanDTO filterDropDown = new FilterDropDownCommanDTO(domain.getId(), domain.getName());
            filterDropDownResponseHelper.add(filterDropDown);
        }

        filterDropDownResponse.put(Constants.DOMAINS, filterDropDownResponseHelper);

        filterDropDownResponseHelper = new ArrayList<>();
        List<SubDomainEntity> subDomains = subDomainRepository.findAll();
        for (SubDomainEntity subDomain : subDomains) {
            FilterDropDownCommanDTO filterDropDown = new FilterDropDownCommanDTO(subDomain.getId(),
                    subDomain.getSubDomainName());
            filterDropDownResponseHelper.add(filterDropDown);
        }
        filterDropDownResponse.put(Constants.SUBDOMAINS, filterDropDownResponseHelper);

        filterDropDownResponseHelper = new ArrayList<>();
        List<TenantAdapterEntity> adapterNames = adapterRepository.findAll();
        for (TenantAdapterEntity adapterName : adapterNames) {
            FilterDropDownCommanDTO filterDropDown = new FilterDropDownCommanDTO(adapterName.getId(),
                    adapterName.getAdapterName());
            filterDropDownResponseHelper.add(filterDropDown);
        }

        filterDropDownResponse.put(Constants.ADAPTER_CONNECTION_NAME, filterDropDownResponseHelper);

        filterDropDownResponseHelper = new ArrayList<>();
        List<ProtocolEntity> protocols = protocolRepository.findAll();
        for (ProtocolEntity protocol : protocols) {
            FilterDropDownCommanDTO filterDropDown = new FilterDropDownCommanDTO(protocol.getId(),
                    protocol.getProtocolName());
            filterDropDownResponseHelper.add(filterDropDown);
        }
        filterDropDownResponse.put(Constants.PROTOCOL, filterDropDownResponseHelper);

        filterDropDownResponseHelper = new ArrayList<>();
        List<ConnectionMasterStatus> allStatus = connectorMasterStatusRepo.findAll();
        for (ConnectionMasterStatus status : allStatus) {
            FilterDropDownCommanDTO filterDropDown = new FilterDropDownCommanDTO(status.getId(), status.getName());
            filterDropDownResponseHelper.add(filterDropDown);
        }
        filterDropDownResponse.put(Constants.STATUS_CAPITALIZE, filterDropDownResponseHelper);

        filterDropDownResponseHelper = new ArrayList<>();
        List<MappingOfIndexEntity> indexEntities = mappingOfIndexRepository.findByIsDeletedFalse();
        for (MappingOfIndexEntity entity : indexEntities) {
            List<MappingOfIndexEntity.MappingIndexWithConnectionInfo> mappings = entity.getMappingIndexWithConnectionInfo();
            for (MappingOfIndexEntity.MappingIndexWithConnectionInfo mapping : mappings) {
                String friendlyName = mapping.getFriendlyName();
                FilterDropDownCommanDTO filterDropDown = new FilterDropDownCommanDTO(entity.getId(), friendlyName);
                filterDropDownResponseHelper.add(filterDropDown);
            }
        }
        filterDropDownResponse.put(Constants.INDEX_ID, filterDropDownResponseHelper);

        filterDropDownResponseHelper = new ArrayList<>();

        List<DataLakeCategoryMaster> datalakes = dataLakeCategoryMasterRepository.findAllByTypeIn(getUniqueDataLakeType());

        for (DataLakeCategoryMaster entity : datalakes) {
            FilterDropDownCommanDTO filterDropDown = new FilterDropDownCommanDTO(entity.getId(), entity.getType());
            filterDropDownResponseHelper.add(filterDropDown);

        }
        filterDropDownResponse.put(Constants.DATALAKE_TYPE, filterDropDownResponseHelper);
        return new ResponseDTO(true, filterDropDownResponse, null);
    }

    public List<String> getUniqueDataLakeType() {
        return mongoTemplate.getCollection("mapping_of_index")
                .distinct("data_lake_type", String.class)
                .into(new ArrayList<>());
    }


    @Override
    public ResponseDTO filterConnection(ConnectionFilterDTO connectionFilterDTO, int pageNo, int pageS,
                                        String connectionName) {
        List<ConnectionListDTO> connectionListDTOs = new ArrayList<>();
        List<AggregationOperation> aggregationOperations = new ArrayList<>();
        List<String> indexIdList = new ArrayList<>();
        if (connectionFilterDTO != null) {
            if (connectionFilterDTO.getIndexId() != null && !connectionFilterDTO.getIndexId().isEmpty()) {
                indexIdList.addAll(connectionFilterDTO.getIndexId());
            }

            if (connectionFilterDTO.getAdapterName() != null && !connectionFilterDTO.getAdapterName().isEmpty()) {
                MatchOperation adapterName = Aggregation.match(Criteria.where(Constants.ADAPTER_ID).in(connectionFilterDTO.getAdapterName()));
                aggregationOperations.add(adapterName);

            }

            if (connectionFilterDTO.getDomain() != null && !connectionFilterDTO.getDomain().isEmpty()) {
                MatchOperation domains = Aggregation.match(Criteria.where(Constants.DOMAINID).in(connectionFilterDTO.getDomain()));
                aggregationOperations.add(domains);

            }
            if (connectionFilterDTO.getSubDomain() != null && !connectionFilterDTO.getSubDomain().isEmpty()) {
                MatchOperation subDomains = Aggregation.match(Criteria.where(Constants.SUB_DOMAINID).in(connectionFilterDTO.getSubDomain()));
                aggregationOperations.add(subDomains);
            }

            if (connectionFilterDTO.getProtocol() != null && !connectionFilterDTO.getProtocol().isEmpty()) {
                MatchOperation protocols = Aggregation.match(Criteria.where(Constants.PROTOCOLID).in(connectionFilterDTO.getProtocol()));
                aggregationOperations.add(protocols);
            }
            if (connectionFilterDTO.getStatus() != null && !connectionFilterDTO.getStatus().isEmpty()) {
                List<ConnectionMasterStatus> masterStatus = connectorMasterStatusRepo.findAllByIdIn(connectionFilterDTO.getStatus());
                List<String> statusList = masterStatus.stream().map(e -> e.getName()).toList();
                MatchOperation status = Aggregation.match(Criteria.where(Constants.CONNECTION_MASTER_STATUS).in(statusList));
                aggregationOperations.add(status);
            }
            if (connectionName != null && !connectionName.isEmpty()) {
                String escapedConnectionName = Pattern.quote(connectionName);
                if (connectionName.matches("^[^a-zA-Z0-9]+$")) {
                    LinkedHashMap<String, Object> data = new LinkedHashMap<>();
                    data.put(Constants.COUNT, 0);
                    data.put(Constants.FILTER_DATA, connectionListDTOs);
                    return new ResponseDTO(true, data, null);
                }
                MatchOperation matchByConnectionName = Aggregation.match(Criteria.where(Constants.CONNECTION_NAME).regex(".*" + escapedConnectionName + ".*", "i"));
                aggregationOperations.add(matchByConnectionName);
            }
            GroupOperation groupOperation = Aggregation.group(Constants.ID).first(Aggregation.ROOT).as(Constants.DOCUMENT);
            aggregationOperations.add(groupOperation);

            ReplaceRootOperation replaceRootOperation = Aggregation.replaceRoot(Constants.DOCUMENT);
            aggregationOperations.add(replaceRootOperation);

            // sorting by adapter name
            Sort sort = Sort.by(Sort.Order.desc(Constants.CREATED_DATE));
            aggregationOperations.add(Aggregation.sort(sort));

            int pageNumber = pageNo + 1;
            int pageSize = pageS;

            int skip = (pageNumber - 1) * pageSize;

            List<AggregationOperation> countAggregationOperations = new ArrayList<>(aggregationOperations);

            aggregationOperations.add(Aggregation.match(Criteria.where(Constants.IS_DELETE).in(false)));
            aggregationOperations.add(Aggregation.skip(skip));
            aggregationOperations.add(Aggregation.limit(pageSize));

            Aggregation aggregation = Aggregation.newAggregation(aggregationOperations);
            List<SourceConnector> connections = mongoTemplate
                    .aggregate(aggregation, SourceConnector.class, SourceConnector.class).getMappedResults();

            countAggregationOperations.add(Aggregation.match(Criteria.where(Constants.IS_DELETE).in(false)));
            countAggregationOperations.add(Aggregation.count().as(Constants.TOTAL));
            Aggregation countAggregation = Aggregation.newAggregation(countAggregationOperations);

            Document result = mongoTemplate.aggregate(countAggregation, SourceConnector.class, Document.class).getUniqueMappedResult();
//            totalCount = result != null
//                    ? (result.get(Constants.TOTAL) instanceof Integer ? (Integer) result.get(Constants.TOTAL)
//                    : Math.toIntExact((Long) result.get(Constants.TOTAL)))
//                    : 0;


            if (connections == null || connections.isEmpty()) {
                LinkedHashMap<String, Object> data = new LinkedHashMap<>();
                data.put(Constants.COUNT, 0);
                data.put(Constants.FILTER_DATA, List.of());
                return new ResponseDTO(true, data, null);
            }

            for (SourceConnector connection : connections) {
                AtomicBoolean atomicStatus = new AtomicBoolean(true);
                ConnectionListDTO connectionDTO = new ConnectionListDTO();
                connectionDTO.setId(connection.getId());
                connectionDTO.setConnectionId(connection.getConnectionID());
                connectionDTO.setConnectionName(connection.getConnectionName());
                if (connection.getDomainId() != null) {
                    Optional<DomainEntity> domain = domainRepository.findById(connection.getDomainId());
                    if (domain.isPresent()) {
                        connectionDTO.setDomain(domain.get().getName());
                    }
                }
                if (connection.getSubDomainId() != null) {
                    Optional<SubDomainEntity> subDomain = subDomainRepository.findById(connection.getSubDomainId());
                    if (subDomain.isPresent()) {
                        connectionDTO.setSubDomains(subDomain.get().getSubDomainName());
                    }
                }
                if (connection.getAdapterId() != null) {
                    Optional<TenantAdapterEntity> adapter = adapterRepository.findById(connection.getAdapterId());
                    if (adapter.isPresent()) {
                        connectionDTO.setAdapterName(adapter.get().getAdapterName());
                    }
                }
                if (connection.getProtocolId() != null) {
                    Optional<ProtocolEntity> protocol = protocolRepository.findById(connection.getProtocolId());
                    if (protocol.isPresent()) {
                        connectionDTO.setProtocols(protocol.get().getProtocolName());
                    }
                }
                connectionDTO.setIndexId(new ArrayList<>());
                if (connection.getConnectionMasterStatus() != null) {
                    ConnectionListDTO.Status status = new ConnectionListDTO.Status();
                    status.setStatusName(connection.getConnectionMasterStatus());
                    status.setStatusIcon(connectorMasterStatusRepo.findByName(connection.getConnectionMasterStatus()).getIcon());
                    connectionDTO.setStatus(status);
                }

                ConnectionListDTO.DataLakeType dataLakeType = new ConnectionListDTO.DataLakeType();
                mappingOfIndexRepository.findByConnectionId(connection.getConnectionID())
                        .ifPresent(mapping -> {
                            List<String> friendlyNames = mapping.getMappingIndexWithConnectionInfo().stream()
                                    .map(MappingOfIndexEntity.MappingIndexWithConnectionInfo::getFriendlyName)
                                    .filter(Objects::nonNull)
                                    .toList();

                            if (!indexIdList.isEmpty() && indexIdList.contains(mapping.getId())) {
                                atomicStatus.set(false);
                            }
                            connectionDTO.setIndexId(friendlyNames);
                            dataLakeType.setDataLakeName(mapping.getDataLakeType());
                            dataLakeCategoryMasterRepository.findById(mapping.getDataLakeId())
                                    .ifPresent(dl -> dataLakeType.setDataLakeIcon(dl.getIcon()));
                        });
                connectionDTO.setDataLakeType(dataLakeType);
                if (atomicStatus.get() && indexIdList.isEmpty()) {
                    connectionListDTOs.add(connectionDTO);
                } else if (!atomicStatus.get()) {
                    connectionListDTOs.add(connectionDTO);
                }
            }

        }
        LinkedHashMap<String, Object> data = new LinkedHashMap<>();
        data.put(Constants.COUNT, connectionListDTOs.size());
        data.put(Constants.FILTER_DATA, connectionListDTOs);
        return new ResponseDTO(true, data, null);

    }

    @Override
    public ConnectionStatus getAllConnectionDetails() {

        Query query = new Query();
        query.addCriteria(Criteria.where(AdapterServiceConstants.IS_DELETED).is(false));
        long count = mongoTemplate.count(query, SourceConnector.class);

        ConnectionStatus responseStatus=new ConnectionStatus();
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where(AdapterServiceConstants.CONNECTION_MASTER_STATUS).ne(null)),
                Aggregation.match(Criteria.where(AdapterServiceConstants.IS_DELETED).in(false)),
                Aggregation.lookup(AdapterServiceConstants.MASTER_CONNECTION_STATUS, AdapterServiceConstants.CONNECTION_MASTER_STATUS,  AdapterServiceConstants.NAME, AdapterServiceConstants.CONNECTION_MASTER_STATUS_DETAILS),
                Aggregation.unwind(AdapterServiceConstants.CONNECTION_MASTER_STATUS_DETAILS, true),
                Aggregation.match(Criteria.where(AdapterServiceConstants.CONNECTION_MASTER_STATUS_DETAILS_NAME).ne(null)),
                Aggregation.group(AdapterServiceConstants.CONNECTION_MASTER_STATUS_DETAILS_NAME).count().as(AdapterServiceConstants.COUNT),
                Aggregation.project(AdapterServiceConstants.COUNT).and(AdapterServiceConstants.NAME).previousOperation()
        );


        AggregationResults<StatusCount> results1 = mongoTemplate.aggregate(aggregation, AdapterServiceConstants.TENANT_SOURCE, ConnectionStatus.StatusCount.class);

        List<StatusCount> mappedResults = results1.getMappedResults();

        for (StatusCount statusCount : mappedResults) {

            if(statusCount.getName().equalsIgnoreCase(Constants.NOT_STARTED)) {
                responseStatus.setNotStarted(statusCount.getCount());
            }
            else if(statusCount.getName().equalsIgnoreCase(Constants.PAUSED)){

                responseStatus.setPaused(statusCount.getCount());
            }
            else if(statusCount.getName().equalsIgnoreCase(Constants.ERROR) ) {
                responseStatus.setError(statusCount.getCount());
            }
            else if(statusCount.getName().equalsIgnoreCase(Constants.LIVE) ){
                responseStatus.setLive(statusCount.getCount());
            }
        }

        responseStatus.setTotalConnection(count);

        return responseStatus;
    }



    @Override
    public ResponseDTO deleteConnectionDetails(String connectionId) {

        var response=new HashMap<String, String>();
        SourceConnector source = sourceConnectorRepo.findByConnectionID(connectionId);

        if (source != null) {

            source.setDeleted(true);
            sourceConnectorRepo.save(source);
            Set<String> setConnectionId = Set.of(connectionId);
            Set<String> streamNamesFromConnectionIds = adapterStreamServiceImpl.getStreamNamesFromConnectionIds(setConnectionId);
            adapterStreamServiceImpl.stopStreams(streamNamesFromConnectionIds);
            adapterStreamServiceImpl.disablePipeline(setConnectionId);

            MappingOfIndexEntity mappingOfIndexEntity = mappingOfIndexRepository.findByConnectionId(connectionId).orElseThrow(() -> new CatsCustomException(new IllegalArgumentException(AdapterServiceConstants.ID_DOES_NOT_EXIST),
                    HttpStatus.NOT_FOUND.toString(), AdapterServiceConstants.DATA_DOES_NOT_EXIST));

            mappingOfIndexEntity.setDeleted(true);
            mappingOfIndexRepository.save(mappingOfIndexEntity);

            response.put(AdapterServiceConstants.TITLE, AdapterServiceConstants.CONNECTION_DELETE_TITLE);
            response.put(AdapterServiceConstants.DESCRIPTION, AdapterServiceConstants.CONNECTION_DELETE_DESCRIPTION);

        }else {
            throw new CatsCustomException(new IllegalArgumentException(AdapterServiceConstants.ID_DOES_NOT_EXIST),
                    HttpStatus.NOT_FOUND.toString(), AdapterServiceConstants.DATA_DOES_NOT_EXIST);
        }
        return new ResponseDTO(true, response, null);
    }

    @Override
    public ResponseDTO isDisableConnection(String connectionId, boolean isDisable) {

        var response=new HashMap<String, String>();
        SourceConnector source = sourceConnectorRepo.findByConnectionID(connectionId);

        if (source != null) {

            if(isDisable) {
                if(ConnectionStatusEnum.CONNECTION_DISABLE.getValue().equalsIgnoreCase(source.getConnectionMasterStatus())){
                    throw new CatsCustomException(
                            new IllegalArgumentException(AdapterServiceConstants.CONNECTION_ALREADY_DISABLE_MSG),
                            HttpStatus.NOT_FOUND.toString(), AdapterServiceConstants.DATA_DOES_NOT_EXIST
                    );
                }
                Set<String> setConnectionId = Set.of(connectionId);
                Set<String> streamNamesFromConnectionIds = adapterStreamServiceImpl.getStreamNamesFromConnectionIds(setConnectionId);
                adapterStreamServiceImpl.stopStreams(streamNamesFromConnectionIds);
                disablePipelineWithConnectionId(setConnectionId);
                source.setConnectionMasterStatus(ConnectionStatusEnum.CONNECTION_DISABLE.getValue());
                sourceConnectorRepo.save(source);

                response.put(AdapterServiceConstants.TITLE, AdapterServiceConstants.CONNECTION_DISABLE_TITLE);
                response.put(AdapterServiceConstants.DESCRIPTION, AdapterServiceConstants.CONNECTION_DISABLE_DESCRIPTION);
            }else {
                if(ConnectionStatusEnum.LIVE.getValue().equalsIgnoreCase(source.getConnectionMasterStatus())){
                    throw new CatsCustomException(
                            new IllegalArgumentException(AdapterServiceConstants.CONNECTION_ALREADY_LIVE_MSG),
                            HttpStatus.NOT_FOUND.toString(), AdapterServiceConstants.DATA_DOES_NOT_EXIST
                    );
                }
                adapterStreamServiceImpl.startStreaming(connectionId);
                source.setConnectionMasterStatus(ConnectionStatusEnum.LIVE.getValue());
                sourceConnectorRepo.save(source);

                response.put(AdapterServiceConstants.TITLE,AdapterServiceConstants.CONNECTION_ENABLE_TITLE);
                response.put(AdapterServiceConstants.DESCRIPTION, AdapterServiceConstants.CONNECTION_ENABLE_DESCRIPTION);
            }


        }else {
            throw new CatsCustomException(new IllegalArgumentException(Constants.CONNECTION_SOURCE_ID),
                    HttpStatus.NOT_FOUND.toString(),AdapterServiceConstants.DATA_DOES_NOT_EXIST);
        }
        return new ResponseDTO(true, response, null);

    }

    private void disablePipelineWithConnectionId(Set<String> connectionIds) {
        List<PipelineEntity> pipelines = pipelineRepository.findAllByConnectionIdIn(connectionIds);

        Set<String> livePipelineIds = pipelines.stream()
                .filter(pipeline -> ConnectionStatusEnum.LIVE.getValue().equals(pipeline.getPipelineStatus()))
                .map(PipelineEntity::getPipelineId)
                .collect(Collectors.toSet());

        if (!livePipelineIds.isEmpty()) adapterStreamServiceImpl.stopStreams(livePipelineIds);

        pipelines.forEach(pipeline -> pipeline.setPipelineStatus(ConnectionStatusEnum.CONNECTION_DISABLE.getValue()));
        pipelineRepository.saveAll(pipelines);
    }


    /**
     * This method is for getting single connection for preview
     * @param Id
     * @return
     */
    @Override
    public ResponseDTO getInputConnectionById(String id){
        Optional<SourceConnector> connections = sourceConnectorRepo.findById(id);
        List<ConnectionListDTO> connectionListDTOs = new ArrayList<>();
        if(connections.isPresent()) {
            SourceConnector connection=connections.get();
            ConnectionListDTO connectionDTO = new ConnectionListDTO();
            connectionDTO.setId(connection.getId());
            connectionDTO.setConnectionId(connection.getConnectionID());
            connectionDTO.setConnectionName(connection.getConnectionName());
            if (connection.getDomainId() != null) {
                Optional<DomainEntity> domain = domainRepository.findById(connection.getDomainId());
                domain.ifPresent(domainEntity -> connectionDTO.setDomain(domainEntity.getName()));
            }
            if (connection.getSubDomainId() != null) {
                Optional<SubDomainEntity> subDomain = subDomainRepository.findById(connection.getSubDomainId());
                subDomain.ifPresent(subDomainEntity -> connectionDTO.setSubDomains(subDomainEntity.getSubDomainName()));
            }
            if (connection.getAdapterId() != null) {
                Optional<TenantAdapterEntity> adapter = adapterRepository.findById(connection.getAdapterId());
                adapter.ifPresent(tenantAdapterEntity -> connectionDTO.setAdapterName(tenantAdapterEntity.getAdapterName()));
            }
            if (connection.getProtocolId() != null) {
                Optional<ProtocolEntity> protocol = protocolRepository.findById(connection.getProtocolId());
                protocol.ifPresent(protocolEntity -> connectionDTO.setProtocols(protocolEntity.getProtocolName()));
            }
            if (connection.getConnectionMasterStatus() != null) {
                ConnectionListDTO.Status status = new ConnectionListDTO.Status();
                status.setStatusName(connection.getConnectionMasterStatus());
                status.setStatusIcon(connectorMasterStatusRepo.findByName(connection.getConnectionMasterStatus()).getIcon());
                connectionDTO.setStatus(status);
            }
            connectionDTO.setIndexId(new ArrayList<>());

            ConnectionListDTO.DataLakeType dataLakeType = new ConnectionListDTO.DataLakeType();
            mappingOfIndexRepository.findByConnectionId(connection.getConnectionID())
                    .ifPresent(mapping -> {
                        List<String> friendlyNames = mapping.getMappingIndexWithConnectionInfo().stream()
                                .map(MappingOfIndexEntity.MappingIndexWithConnectionInfo::getFriendlyName)
                                .filter(Objects::nonNull)
                                .toList();
                        connectionDTO.setIndexId(friendlyNames);
                        dataLakeType.setDataLakeName(mapping.getDataLakeType());
                        dataLakeCategoryMasterRepository.findById(mapping.getDataLakeId())
                                .ifPresent(dl -> dataLakeType.setDataLakeIcon(dl.getIcon()));
                    });
            connectionDTO.setDataLakeType(dataLakeType);
            connectionDTO.setProtocolType(connection.getFormFields());
            connectionListDTOs.add(connectionDTO);
        }else {
            throw new CatsCustomException(new IllegalArgumentException(AdapterServiceConstants.CONNECTION_NOT_EXIST),HttpStatus.NOT_FOUND.toString(),AdapterServiceConstants.DATA_DOES_NOT_EXIST);
        }
        return new ResponseDTO(true, connectionListDTOs, null);
    }

    @Override
    public ResponseDTO discardConnection(String connectionId) {
        if(connectionId!=null && !connectionId.isEmpty()){
            SourceConnector connections = sourceConnectorRepo.findByConnectionID(connectionId);
            if(connections!=null){
                sourceConnectorRepo.deleteByConnectionID(connectionId);

            }else {
                throw new CatsCustomException(new IllegalArgumentException(AdapterServiceConstants.CONNECTION_NOT_EXIST),HttpStatus.NOT_FOUND.toString(),AdapterServiceConstants.DATA_DOES_NOT_EXIST);
            }
            Optional<MappingOfIndexEntity> mappingOfIndexRepositoryByConnectionId=mappingOfIndexRepository.findByConnectionId(connectionId);
            if(mappingOfIndexRepositoryByConnectionId.isPresent()){
                mappingOfIndexRepository.deleteByConnectionId(connectionId);
            }
            if(connections.getConnectionMasterStatus().equals(ConnectionStatusEnum.LIVE.getValue())){
                adapterStreamServiceImpl.stopStreams(Set.of(streamRepository.findByConnectionId(connectionId).getStreamName()));
            }
        }
        return new ResponseDTO(true,AdapterServiceConstants.CONNECTION_DISCARDED_SUCCESS,null);
    }

}
