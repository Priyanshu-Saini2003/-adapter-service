package com.in2it.cats.adapter.serviceImpl;

import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.bson.Document;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;

import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;

import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.constantData.AdapterServiceConstants;
import com.in2it.cats.adapter.dto.ConnectionFilterDTO;
import com.in2it.cats.adapter.dto.ConnectionListDTO;
import com.in2it.cats.adapter.dto.ConnectionStatus;
import com.in2it.cats.adapter.dto.ConnectionStatus.StatusCount;
import com.in2it.cats.adapter.dto.FilterDropDownCommanDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.entity.MappingOfIndexEntity;
import com.in2it.cats.adapter.entity.SourceConnector;
import com.in2it.cats.adapter.entity.StreamInfoEntity;
import com.in2it.cats.adapter.entity.TenantAdapterEntity;
import com.in2it.cats.adapter.enums.ConnectionStatusEnum;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.master.entity.ConnectionMasterStatus;
import com.in2it.cats.adapter.master.entity.DataLakeCategoryMaster;
import com.in2it.cats.adapter.master.entity.DomainEntity;
import com.in2it.cats.adapter.master.entity.ProtocolEntity;
import com.in2it.cats.adapter.master.entity.SubDomainEntity;
import com.in2it.cats.adapter.repo.AdapterRepository;
import com.in2it.cats.adapter.repo.ConnectorMasterStatusRepo;
import com.in2it.cats.adapter.repo.DataLakeCategoryMasterRepository;
import com.in2it.cats.adapter.repo.DomainRepository;
import com.in2it.cats.adapter.repo.MappingOfIndexRepository;
import com.in2it.cats.adapter.repo.PipelineRepository;
import com.in2it.cats.adapter.repo.ProtocolRepository;
import com.in2it.cats.adapter.repo.SourceConnectorRepo;
import com.in2it.cats.adapter.repo.StreamRepository;
import com.in2it.cats.adapter.repo.SubDomainRepository;
import com.mongodb.client.DistinctIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;

import org.springframework.data.domain.Sort;

@ExtendWith(MockitoExtension.class)
public class AdapterConnectionServiceImplTest {

	@InjectMocks
	private AdapterConnectionServiceImpl adapterConnectionServiceImpl;
	@Mock
	private AdapterRepository adapterRepository;
	@Mock
	private DomainRepository domainRepository;
	@Mock
	private SubDomainRepository subDomainRepository;
	@Mock
	private MongoTemplate mongoTemplate;
	@Mock
	private StreamRepository streamRepository;
	@Mock
	private ProtocolRepository protocolRepository;
	@Mock
	private SourceConnectorRepo sourceConnectorRepo;
	@Mock
	private PipelineRepository pipelineRepository;
	@Mock
	private ConnectorMasterStatusRepo connectorMasterStatusRepo;
	@Mock
	private MappingOfIndexRepository mappingOfIndexRepository;
	@Mock
	private DataLakeCategoryMasterRepository dataLakeCategoryMasterRepository;
	@Mock
	private AdapterStreamServiceImpl adapterStreamServiceImpl;
	@Mock
	MongoCollection<Document> collection;
	@Mock
	DistinctIterable<String> mockDistinctIterable;
	@Mock
	private AggregationResults<SourceConnector> aggregationResults;

	@Mock
	private AggregationResults<Document> countAggregationResults;

	@Test
	void testconnectionFilterItems() {
		when(domainRepository.findAll()).thenReturn(List.of(new DomainEntity()));
		when(subDomainRepository.findAll()).thenReturn(List.of(new SubDomainEntity()));
		when(adapterRepository.findAll()).thenReturn(List.of(new TenantAdapterEntity()));
		when(protocolRepository.findAll()).thenReturn(List.of(new ProtocolEntity()));
		when(connectorMasterStatusRepo.findAll()).thenReturn(List.of(new ConnectionMasterStatus()));
		when(mongoTemplate.getCollection("mapping_of_index")).thenReturn(collection);

		when(collection.distinct("data_lake_type", String.class)).thenReturn(mockDistinctIterable);
		MongoCursor<String> cursor = mock(MongoCursor.class);

		MappingOfIndexEntity mappingEntity = mock(MappingOfIndexEntity.class);
		MappingOfIndexEntity.MappingIndexWithConnectionInfo mappingIndex = mock(
				MappingOfIndexEntity.MappingIndexWithConnectionInfo.class);

		lenient().when(mappingEntity.getMappingIndexWithConnectionInfo()).thenReturn(List.of(mappingIndex));
		lenient().when(mappingIndex.getFriendlyName()).thenReturn("Test Friendly Name");
		lenient().when(mappingOfIndexRepository.findAll()).thenReturn(List.of(mappingEntity));

		ResponseDTO responseDTO = adapterConnectionServiceImpl.connectionFilterItems();
		assertTrue(responseDTO.isSuccess());

	}

	@Test
	void testfilterConnection() {
		ConnectionFilterDTO connectionFilterDTO = new ConnectionFilterDTO();
		connectionFilterDTO.setDataLakeType(List.of("dataLake1"));
		connectionFilterDTO.setAdapterName(List.of("nce_falut"));
		connectionFilterDTO.setIndexId(List.of("IVF_23VVV"));
		connectionFilterDTO.setDomain(List.of("domain1"));
		connectionFilterDTO.setSubDomain(List.of("subDomain1"));
		connectionFilterDTO.setProtocol(List.of("protocol1"));
		connectionFilterDTO.setStatus(List.of("507f191e810c19729de860ea"));

		lenient().when(domainRepository.findById("domain1")).thenReturn(Optional.of(new DomainEntity()));
		lenient().when(subDomainRepository.findById("subDomain1")).thenReturn(Optional.of(new SubDomainEntity()));
		lenient().when(adapterRepository.findById("nce_falut")).thenReturn(Optional.of(new TenantAdapterEntity()));
		lenient().when(protocolRepository.findById("protocol1")).thenReturn(Optional.of(new ProtocolEntity()));
		lenient().when(connectorMasterStatusRepo.findByName("k3fbb")).thenReturn(new ConnectionMasterStatus());

		MappingOfIndexEntity mappingEntity = mock(MappingOfIndexEntity.class);
		MappingOfIndexEntity.MappingIndexWithConnectionInfo mappingIndex = mock(
				MappingOfIndexEntity.MappingIndexWithConnectionInfo.class);

		lenient().when(mappingEntity.getMappingIndexWithConnectionInfo()).thenReturn(List.of(mappingIndex));
		lenient().when(mappingIndex.getFriendlyName()).thenReturn("Test Friendly Name");
		lenient().when(mappingOfIndexRepository.findByConnectionId("GGCG_67HCY"))
				.thenReturn(Optional.of(mappingEntity));

		SourceConnector mockSourceConnector = mock(SourceConnector.class);
		lenient().when(mockSourceConnector.getId()).thenReturn("connectorId");
		lenient().when(mockSourceConnector.getConnectionID()).thenReturn("connectionId");
		lenient().when(mockSourceConnector.getConnectionName()).thenReturn("Test Connection Name");
		lenient().when(mockSourceConnector.getDomainId()).thenReturn("domainId");

		List<SourceConnector> mockConnections = List.of(mockSourceConnector);

		AggregationResults<SourceConnector> aggregationResults = mock(AggregationResults.class);
		lenient().when(aggregationResults.getMappedResults()).thenReturn(mockConnections);

		Document mockCountResult = mock(Document.class);
		lenient().when(mockCountResult.get(Constants.TOTAL)).thenReturn(10);
		AggregationResults<Document> countAggregationResults = mock(AggregationResults.class);
		lenient().when(countAggregationResults.getUniqueMappedResult()).thenReturn(mockCountResult);

		lenient().when(
				mongoTemplate.aggregate(any(Aggregation.class), eq(SourceConnector.class), eq(SourceConnector.class)))
				.thenReturn(aggregationResults);

		lenient().when(mongoTemplate.aggregate(any(Aggregation.class), eq(SourceConnector.class), eq(Document.class)))
				.thenReturn(countAggregationResults);

		ResponseDTO responseDTO = adapterConnectionServiceImpl.filterConnection(connectionFilterDTO, 0, 10,
				"connection1");

		assertTrue(responseDTO.isSuccess());
		if (responseDTO.getData() instanceof Map) {
			Map<String, Object> dataMap = (Map<String, Object>) responseDTO.getData();
			assertEquals(0, ((List<?>) dataMap.get("filterData")).size());
		} else {
			fail("Data is not of expected type Map.");
		}

		verify(mongoTemplate, times(1)).aggregate(any(Aggregation.class), eq(SourceConnector.class),
				eq(SourceConnector.class));
		verify(mongoTemplate, times(1)).aggregate(any(Aggregation.class), eq(SourceConnector.class),
				eq(Document.class));
	}

	@Test
	void testdeleteConnectionDetails() {

		SourceConnector source = new SourceConnector();
		source.setConnectionID("GFFX_88CG");

		when(sourceConnectorRepo.findByConnectionID("GFFX_88CG")).thenReturn(source);

		MappingOfIndexEntity mappingOfIndexEntity = new MappingOfIndexEntity();
		when(mappingOfIndexRepository.findByConnectionId("GFFX_88CG")).thenReturn(Optional.of(mappingOfIndexEntity));

		when(adapterStreamServiceImpl.getStreamNamesFromConnectionIds(Set.of("GFFX_88CG")))
				.thenReturn(Set.of("stream1", "stream2"));
		doNothing().when(adapterStreamServiceImpl).stopStreams(anySet());
		doNothing().when(adapterStreamServiceImpl).disablePipeline(anySet());

		ResponseDTO responseDTO = adapterConnectionServiceImpl.deleteConnectionDetails("GFFX_88CG");

		assertTrue(responseDTO.isSuccess());
		assertEquals(AdapterServiceConstants.CONNECTION_DELETE_TITLE,
				((Map<String, String>) responseDTO.getData()).get(AdapterServiceConstants.TITLE));
		assertEquals(AdapterServiceConstants.CONNECTION_DELETE_DESCRIPTION,
				((Map<String, String>) responseDTO.getData()).get(AdapterServiceConstants.DESCRIPTION));

		verify(sourceConnectorRepo, times(1)).findByConnectionID("GFFX_88CG");
		verify(sourceConnectorRepo, times(1)).save(source);
		verify(mappingOfIndexRepository, times(1)).findByConnectionId("GFFX_88CG");
		verify(mappingOfIndexRepository, times(1)).save(mappingOfIndexEntity);
		verify(adapterStreamServiceImpl, times(1)).getStreamNamesFromConnectionIds(anySet());
		verify(adapterStreamServiceImpl, times(1)).stopStreams(anySet());
		verify(adapterStreamServiceImpl, times(1)).disablePipeline(anySet());
	}

	@Test
	void testIsDisableConnection() throws Exception {
		String connectionId = "testConnectionId";
		boolean isDisable = true;

		SourceConnector source = new SourceConnector();
		source.setConnectionID(connectionId);
		source.setConnectionMasterStatus(ConnectionStatusEnum.LIVE.getValue());

		when(sourceConnectorRepo.findByConnectionID(connectionId)).thenReturn(source);
		when(adapterStreamServiceImpl.getStreamNamesFromConnectionIds(anySet())).thenReturn(Set.of("stream1"));

		Map<String, String> responseMap = new HashMap<>();
		responseMap.put(AdapterServiceConstants.TITLE, AdapterServiceConstants.CONNECTION_DISABLE_TITLE);
		responseMap.put(AdapterServiceConstants.DESCRIPTION, AdapterServiceConstants.CONNECTION_DISABLE_DESCRIPTION);

		ResponseDTO responseDTO = new ResponseDTO(true, responseMap, null);

		ResponseDTO result = adapterConnectionServiceImpl.isDisableConnection(connectionId, isDisable);

		assertEquals(responseDTO, result);
		assertEquals(ConnectionStatusEnum.CONNECTION_DISABLE.getValue(), source.getConnectionMasterStatus());
	}

	@Test
	void testIsDisableConnectionAlreadyDisabled() throws Exception {
		String connectionId = "testConnectionId";
		boolean isDisable = true;

		SourceConnector source = new SourceConnector();
		source.setConnectionID(connectionId);
		source.setConnectionMasterStatus(ConnectionStatusEnum.CONNECTION_DISABLE.getValue());

		when(sourceConnectorRepo.findByConnectionID(connectionId)).thenReturn(source);

		CatsCustomException thrown = assertThrows(CatsCustomException.class, () -> {
			adapterConnectionServiceImpl.isDisableConnection(connectionId, isDisable);
		});

	}

	@Test
	void testIsDisableConnectionAlreadyLive() throws Exception {
		String connectionId = "testConnectionId";
		boolean isDisable = false;

		SourceConnector source = new SourceConnector();
		source.setConnectionID(connectionId);
		source.setConnectionMasterStatus(ConnectionStatusEnum.LIVE.getValue());

		when(sourceConnectorRepo.findByConnectionID(connectionId)).thenReturn(source);

		CatsCustomException thrown = assertThrows(CatsCustomException.class, () -> {
			adapterConnectionServiceImpl.isDisableConnection(connectionId, isDisable);
		});

	}

	@Test
	void testIsDisableConnectionNotFound() throws Exception {
		String connectionId = "testConnectionId";
		boolean isDisable = true;

		when(sourceConnectorRepo.findByConnectionID(connectionId)).thenReturn(null);

		CatsCustomException thrown = assertThrows(CatsCustomException.class, () -> {
			adapterConnectionServiceImpl.isDisableConnection(connectionId, isDisable);
		});

	}

	@Test
	void testDiscardConnection() throws Exception {
		String connectionId = "testConnectionId";

		SourceConnector source = new SourceConnector();
		source.setConnectionID(connectionId);
		source.setConnectionMasterStatus(ConnectionStatusEnum.LIVE.getValue());

		StreamInfoEntity streamInfoEntity = new StreamInfoEntity();
		streamInfoEntity.setStreamName("testStreamName");

		when(sourceConnectorRepo.findByConnectionID(connectionId)).thenReturn(source);
		when(mappingOfIndexRepository.findByConnectionId(connectionId))
				.thenReturn(Optional.of(new MappingOfIndexEntity()));
		when(streamRepository.findByConnectionId(connectionId)).thenReturn(streamInfoEntity);

		doNothing().when(adapterStreamServiceImpl).stopStreams(anySet());

		ResponseDTO response = adapterConnectionServiceImpl.discardConnection(connectionId);

		assertTrue(response.isSuccess());
		assertEquals(AdapterServiceConstants.CONNECTION_DISCARDED_SUCCESS, response.getData());

		verify(sourceConnectorRepo).deleteByConnectionID(connectionId);
		verify(mappingOfIndexRepository).deleteByConnectionId(connectionId);
		verify(adapterStreamServiceImpl).stopStreams(anySet());
	}

	@Test
	void testGetInputConnectionById_Found() {

		String connectionId = "testConnectionId";

		SourceConnector source = new SourceConnector();
		source.setId("1");
		source.setConnectionID(connectionId);
		source.setConnectionName("Test Connection");
		source.setDomainId("domainId");
		source.setSubDomainId("subDomainId");
		source.setAdapterId("adapterId");
		source.setProtocolId("protocolId");
		source.setConnectionMasterStatus("ACTIVE");

		DomainEntity domainEntity = new DomainEntity();
		domainEntity.setName("Test Domain");
		SubDomainEntity subDomainEntity = new SubDomainEntity();
		subDomainEntity.setSubDomainName("Test SubDomain");
		TenantAdapterEntity tenantAdapterEntity = new TenantAdapterEntity();
		tenantAdapterEntity.setAdapterName("Test Adapter");
		ProtocolEntity protocolEntity = new ProtocolEntity();
		protocolEntity.setProtocolName("HTTP");

		when(sourceConnectorRepo.findById(connectionId)).thenReturn(Optional.of(source));
		when(domainRepository.findById(source.getDomainId())).thenReturn(Optional.of(domainEntity));
		when(subDomainRepository.findById(source.getSubDomainId())).thenReturn(Optional.of(subDomainEntity));
		when(adapterRepository.findById(source.getAdapterId())).thenReturn(Optional.of(tenantAdapterEntity));
		when(protocolRepository.findById(source.getProtocolId())).thenReturn(Optional.of(protocolEntity));

		MappingOfIndexEntity mapping = new MappingOfIndexEntity();
		MappingOfIndexEntity.MappingIndexWithConnectionInfo mappingInfo = new MappingOfIndexEntity.MappingIndexWithConnectionInfo();
		mappingInfo.setFriendlyName("Friendly Name");
		mapping.setMappingIndexWithConnectionInfo(Arrays.asList(mappingInfo));
		mapping.setDataLakeType("DataLakeType");
		DataLakeCategoryMaster dataLakeCategoryEntity = new DataLakeCategoryMaster();
		dataLakeCategoryEntity.setIcon("dataLakeIcon");
		when(mappingOfIndexRepository.findByConnectionId(connectionId)).thenReturn(Optional.of(mapping));
		when(dataLakeCategoryMasterRepository.findById(any())).thenReturn(Optional.of(dataLakeCategoryEntity));
		when(connectorMasterStatusRepo.findByName(source.getConnectionMasterStatus()))
				.thenReturn(new ConnectionMasterStatus());

		ResponseDTO response = adapterConnectionServiceImpl.getInputConnectionById(connectionId);

		assertTrue(response.isSuccess());
		assertEquals(1, ((List) response.getData()).size());
		ConnectionListDTO connectionDTO = ((List<ConnectionListDTO>) response.getData()).get(0);
		assertEquals("Test Connection", connectionDTO.getConnectionName());
		assertEquals("Test Domain", connectionDTO.getDomain());
		assertEquals("Test SubDomain", connectionDTO.getSubDomains());
		assertEquals("Test Adapter", connectionDTO.getAdapterName());
		assertEquals("HTTP", connectionDTO.getProtocols());
		assertEquals("ACTIVE", connectionDTO.getStatus().getStatusName());
		assertNotNull(connectionDTO.getIndexId());
		assertTrue(connectionDTO.getIndexId().contains("Friendly Name"));
	}

	@Test
	void testGetAllConnectionDetails() {

		when(mongoTemplate.count(any(Query.class), eq(SourceConnector.class))).thenReturn(10L);

		ConnectionStatus.StatusCount notStarted = new ConnectionStatus.StatusCount();
		notStarted.setName(Constants.NOT_STARTED);
		notStarted.setCount(2L);

		ConnectionStatus.StatusCount paused = new ConnectionStatus.StatusCount();
		paused.setName(Constants.PAUSED);
		paused.setCount(3L);

		ConnectionStatus.StatusCount error = new ConnectionStatus.StatusCount();
		error.setName(Constants.ERROR);
		error.setCount(1L);

		ConnectionStatus.StatusCount live = new ConnectionStatus.StatusCount();
		live.setName(Constants.LIVE);
		live.setCount(4L);

		List<ConnectionStatus.StatusCount> statusCounts = Arrays.asList(notStarted, paused, error, live);

		AggregationResults<ConnectionStatus.StatusCount> aggregationResults = new AggregationResults<>(statusCounts,
				new Document());

		when(mongoTemplate.aggregate(any(Aggregation.class), eq(AdapterServiceConstants.TENANT_SOURCE),
				eq(ConnectionStatus.StatusCount.class))).thenReturn(aggregationResults);

		ConnectionStatus response = adapterConnectionServiceImpl.getAllConnectionDetails();

		assertEquals(10L, response.getTotalConnection());
		assertEquals(2L, response.getNotStarted());
		assertEquals(3L, response.getPaused());
		assertEquals(1L, response.getError());
		assertEquals(4L, response.getLive());

		verify(mongoTemplate, times(1)).count(any(Query.class), eq(SourceConnector.class));
		verify(mongoTemplate, times(1)).aggregate(any(Aggregation.class), eq(AdapterServiceConstants.TENANT_SOURCE),
				eq(ConnectionStatus.StatusCount.class));
	}
	
	@Test
	void testConnectionFilterItems_IndexAndDataLakeCovered() {

	    DomainEntity domain = new DomainEntity();
	    domain.setId("D1");
	    domain.setName("Domain1");

	    when(domainRepository.findAll())
	            .thenReturn(List.of(domain));

	    SubDomainEntity subDomain = new SubDomainEntity();
	    subDomain.setId("SD1");
	    subDomain.setSubDomainName("SubDomain1");

	    when(subDomainRepository.findAll())
	            .thenReturn(List.of(subDomain));

	    TenantAdapterEntity adapter = new TenantAdapterEntity();
	    adapter.setId("A1");
	    adapter.setAdapterName("Adapter1");

	    when(adapterRepository.findAll())
	            .thenReturn(List.of(adapter));

	    ProtocolEntity protocol = new ProtocolEntity();
	    protocol.setId("P1");
	    protocol.setProtocolName("HTTP");

	    when(protocolRepository.findAll())
	            .thenReturn(List.of(protocol));

	    ConnectionMasterStatus status = new ConnectionMasterStatus();
	    status.setId("S1");
	    status.setName("LIVE");

	    when(connectorMasterStatusRepo.findAll())
	            .thenReturn(List.of(status));

	    MappingOfIndexEntity.MappingIndexWithConnectionInfo mappingInfo =
	            new MappingOfIndexEntity.MappingIndexWithConnectionInfo();
	    mappingInfo.setFriendlyName("Friendly_Index_Name");

	    MappingOfIndexEntity mappingEntity = new MappingOfIndexEntity();
	    mappingEntity.setId("IDX_1");
	    mappingEntity.setMappingIndexWithConnectionInfo(List.of(mappingInfo));

	    when(mappingOfIndexRepository.findByIsDeletedFalse())
	            .thenReturn(List.of(mappingEntity));

	    MongoCollection<Document> collection = mock(MongoCollection.class);
	    DistinctIterable<String> distinctIterable = mock(DistinctIterable.class);

	    when(mongoTemplate.getCollection("mapping_of_index"))
	            .thenReturn(collection);
	    when(collection.distinct("data_lake_type", String.class))
	            .thenReturn(distinctIterable);
	    when(distinctIterable.into(any()))
	            .thenReturn(List.of("DATALAKE_TYPE_1"));

	    DataLakeCategoryMaster dataLake = new DataLakeCategoryMaster();
	    dataLake.setId("DL1");
	    dataLake.setType("DATALAKE_TYPE_1");

	    when(dataLakeCategoryMasterRepository.findAllByTypeIn(any()))
	            .thenReturn(List.of(dataLake));

	    ResponseDTO response = adapterConnectionServiceImpl.connectionFilterItems();

	    assertTrue(response.isSuccess());

	    Map<String, List<FilterDropDownCommanDTO>> data =
	            (Map<String, List<FilterDropDownCommanDTO>>) response.getData();

	    assertTrue(data.containsKey(Constants.INDEX_ID));
	    assertEquals(1, data.get(Constants.INDEX_ID).size());
	    assertEquals("Friendly_Index_Name",
	            data.get(Constants.INDEX_ID).get(0).getFieldName());

	    assertTrue(data.containsKey(Constants.DATALAKE_TYPE));
	    assertEquals(1, data.get(Constants.DATALAKE_TYPE).size());
	    assertEquals("DATALAKE_TYPE_1",
	            data.get(Constants.DATALAKE_TYPE).get(0).getFieldName());
	}
	
	@Test
	void testFilterConnection_onlySpecialCharactersInConnectionName() {

	    ConnectionFilterDTO filterDTO = new ConnectionFilterDTO();

	    ResponseDTO response = adapterConnectionServiceImpl
	            .filterConnection(filterDTO, 0, 10, "@@@###");

	    assertTrue(response.isSuccess());

	    Map<String, Object> data = (Map<String, Object>) response.getData();

	    assertEquals(0, data.get(Constants.COUNT));
	    assertTrue(((List<?>) data.get(Constants.FILTER_DATA)).isEmpty());
	}

	@Test
	void testFilterConnection_noConnectionsReturnedFromMongo() {
	    ConnectionFilterDTO filterDTO = new ConnectionFilterDTO();
	    AggregationResults<SourceConnector> emptyData =
	            new AggregationResults<>(List.of(), new Document());
	    when(mongoTemplate.aggregate(
	            any(Aggregation.class),
	            eq(SourceConnector.class),
	            eq(SourceConnector.class)
	    )).thenReturn(emptyData);

	    Document countDoc = new Document();
	    countDoc.put(Constants.TOTAL, 0);

	    AggregationResults<Document> countResults =
	            new AggregationResults<>(List.of(countDoc), new Document());

	    when(mongoTemplate.aggregate(
	            any(Aggregation.class),
	            eq(SourceConnector.class),
	            eq(Document.class)
	    )).thenReturn(countResults);

	    ResponseDTO response = adapterConnectionServiceImpl
	            .filterConnection(filterDTO, 0, 10, "validName");

	    Map<String, Object> data = (Map<String, Object>) response.getData();

	    assertEquals(0, data.get(Constants.COUNT));
	    assertTrue(((List<?>) data.get(Constants.FILTER_DATA)).isEmpty());
	}
	
	@Test
	void testFilterConnection_mappingIndexAndDataLakeCovered() {
	    ConnectionFilterDTO filterDTO = new ConnectionFilterDTO();
	    filterDTO.setIndexId(List.of("IDX_1"));
	    SourceConnector source = new SourceConnector();
	    source.setId("SRC_1");
	    source.setConnectionID("CONN_1");
	    source.setConnectionName("Test Connection");
	    source.setDomainId("D1");
	    source.setSubDomainId("SD1");
	    source.setAdapterId("A1");
	    source.setProtocolId("P1");
	    source.setConnectionMasterStatus("LIVE");

	    AggregationResults<SourceConnector> dataResults =
	            new AggregationResults<>(List.of(source), new Document());

	    when(mongoTemplate.aggregate(
	            any(Aggregation.class),
	            eq(SourceConnector.class),
	            eq(SourceConnector.class)
	    )).thenReturn(dataResults);

	    Document countDoc = new Document(Constants.TOTAL, 1);
	    AggregationResults<Document> countResults =
	            new AggregationResults<>(List.of(countDoc), new Document());

	    when(mongoTemplate.aggregate(
	            any(Aggregation.class),
	            eq(SourceConnector.class),
	            eq(Document.class)
	    )).thenReturn(countResults);

	    DomainEntity domain = new DomainEntity();
	    domain.setName("DomainName");
	    when(domainRepository.findById("D1")).thenReturn(Optional.of(domain));

	    SubDomainEntity subDomain = new SubDomainEntity();
	    subDomain.setSubDomainName("SubDomainName");
	    when(subDomainRepository.findById("SD1")).thenReturn(Optional.of(subDomain));

	    TenantAdapterEntity adapter = new TenantAdapterEntity();
	    adapter.setAdapterName("AdapterName");
	    when(adapterRepository.findById("A1")).thenReturn(Optional.of(adapter));

	    ProtocolEntity protocol = new ProtocolEntity();
	    protocol.setProtocolName("HTTP");
	    when(protocolRepository.findById("P1")).thenReturn(Optional.of(protocol));

	    ConnectionMasterStatus status = new ConnectionMasterStatus();
	    status.setIcon("live-icon");
	    when(connectorMasterStatusRepo.findByName("LIVE")).thenReturn(status);

	    MappingOfIndexEntity.MappingIndexWithConnectionInfo info =
	            new MappingOfIndexEntity.MappingIndexWithConnectionInfo();
	    info.setFriendlyName("Friendly_Index");

	    MappingOfIndexEntity mapping = new MappingOfIndexEntity();
	    mapping.setId("IDX_1");
	    mapping.setDataLakeType("DATALAKE");
	    mapping.setDataLakeId("DL_1");
	    mapping.setMappingIndexWithConnectionInfo(List.of(info));

	    when(mappingOfIndexRepository.findByConnectionId("CONN_1"))
	            .thenReturn(Optional.of(mapping));

	    DataLakeCategoryMaster dataLake = new DataLakeCategoryMaster();
	    dataLake.setIcon("dl-icon");

	    when(dataLakeCategoryMasterRepository.findById("DL_1"))
	            .thenReturn(Optional.of(dataLake));

	    ResponseDTO response = adapterConnectionServiceImpl
	            .filterConnection(filterDTO, 0, 10, "Test");

	    Map<String, Object> data = (Map<String, Object>) response.getData();
	    List<ConnectionListDTO> list =
	            (List<ConnectionListDTO>) data.get(Constants.FILTER_DATA);

	    assertEquals(1, list.size());

	    ConnectionListDTO dto = list.get(0);

	    assertEquals(List.of("Friendly_Index"), dto.getIndexId());
	    assertEquals("DATALAKE", dto.getDataLakeType().getDataLakeName());
	    assertEquals("dl-icon", dto.getDataLakeType().getDataLakeIcon());
	}



	@Test
	void testFilterConnection_allOptionalFieldsPresent() {
	    ConnectionFilterDTO filterDTO = new ConnectionFilterDTO();
	    SourceConnector connector = new SourceConnector();
	    connector.setId("ID1");
	    connector.setConnectionID("CID1");
	    connector.setConnectionName("TestConn");
	    connector.setDomainId("D1");
	    connector.setSubDomainId("SD1");
	    connector.setAdapterId("A1");
	    connector.setProtocolId("P1");
	    connector.setConnectionMasterStatus("ACTIVE");

	    AggregationResults<SourceConnector> dataResults =
	            new AggregationResults<>(List.of(connector), new Document());

	    when(mongoTemplate.aggregate(
	            any(Aggregation.class),
	            eq(SourceConnector.class),
	            eq(SourceConnector.class)
	    )).thenReturn(dataResults);

	    Document countDoc = new Document();
	    countDoc.put(Constants.TOTAL, 1);

	    AggregationResults<Document> countResults =
	            new AggregationResults<>(List.of(countDoc), new Document());

	    when(mongoTemplate.aggregate(
	            any(Aggregation.class),
	            eq(SourceConnector.class),
	            eq(Document.class)
	    )).thenReturn(countResults);

	    DomainEntity domain = new DomainEntity();
	    domain.setName("Finance");
	    when(domainRepository.findById("D1")).thenReturn(Optional.of(domain));

	    SubDomainEntity subDomain = new SubDomainEntity();
	    subDomain.setSubDomainName("Payments");
	    when(subDomainRepository.findById("SD1")).thenReturn(Optional.of(subDomain));

	    TenantAdapterEntity adapter = new TenantAdapterEntity();
	    adapter.setAdapterName("SAP");
	    when(adapterRepository.findById("A1")).thenReturn(Optional.of(adapter));

	    ProtocolEntity protocol = new ProtocolEntity();
	    protocol.setProtocolName("HTTP");
	    when(protocolRepository.findById("P1")).thenReturn(Optional.of(protocol));

	    ConnectionMasterStatus status = new ConnectionMasterStatus();
	    status.setIcon("green");
	    when(connectorMasterStatusRepo.findByName("ACTIVE")).thenReturn(status);

	    when(mappingOfIndexRepository.findByConnectionId("CID1"))
	            .thenReturn(Optional.empty());

	    ResponseDTO response = adapterConnectionServiceImpl
	            .filterConnection(filterDTO, 0, 10, "Test");

	    Map<String, Object> data = (Map<String, Object>) response.getData();
	    List<ConnectionListDTO> list =
	            (List<ConnectionListDTO>) data.get(Constants.FILTER_DATA);

	    assertEquals(1, list.size());

	    ConnectionListDTO dto = list.get(0);
	    assertEquals("Finance", dto.getDomain());
	    assertEquals("Payments", dto.getSubDomains());
	    assertEquals("SAP", dto.getAdapterName());
	    assertEquals("HTTP", dto.getProtocols());
	    assertEquals("ACTIVE", dto.getStatus().getStatusName());
	}
	
	@Test
	void testDeleteConnectionDetails_mappingNotFound_shouldThrowException() {
	    String connectionId = "CONN_1";
	    SourceConnector source = new SourceConnector();
	    source.setConnectionID(connectionId);
	    when(sourceConnectorRepo.findByConnectionID(connectionId)).thenReturn(source);
	    when(adapterStreamServiceImpl.getStreamNamesFromConnectionIds(anySet())).thenReturn(Set.of("stream1"));
	    doNothing().when(adapterStreamServiceImpl).stopStreams(anySet());
	    doNothing().when(adapterStreamServiceImpl).disablePipeline(anySet());
	    when(mappingOfIndexRepository.findByConnectionId(connectionId)).thenReturn(Optional.empty());
	    CatsCustomException ex = assertThrows(
	            CatsCustomException.class,
	            () -> adapterConnectionServiceImpl.deleteConnectionDetails(connectionId)
	    );
	    assertEquals(AdapterServiceConstants.DATA_DOES_NOT_EXIST, ex.getErrorMsg());
	    assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
	}
	
	@Test
	void testDeleteConnectionDetails_sourceNotFound_shouldThrowException() {
	    String connectionId = "CONN_NOT_EXIST";
	    when(sourceConnectorRepo.findByConnectionID(connectionId)).thenReturn(null);
	    CatsCustomException ex = assertThrows(
	            CatsCustomException.class,
	            () -> adapterConnectionServiceImpl.deleteConnectionDetails(connectionId)
	    );
	    assertEquals(AdapterServiceConstants.DATA_DOES_NOT_EXIST, ex.getErrorMsg());
	    assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
	}
	
	@Test
	void testDiscardConnection_connectionNotFound_shouldThrowException() {
	    String connectionId = "INVALID_CONN_ID";
	    when(sourceConnectorRepo.findByConnectionID(connectionId)).thenReturn(null);
	    CatsCustomException exception = assertThrows(
	            CatsCustomException.class,
	            () -> adapterConnectionServiceImpl.discardConnection(connectionId)
	    );
	    assertEquals(AdapterServiceConstants.DATA_DOES_NOT_EXIST, exception.getErrorMsg());
	    assertEquals(HttpStatus.NOT_FOUND.toString(), exception.getErrorCode());
	}



}
