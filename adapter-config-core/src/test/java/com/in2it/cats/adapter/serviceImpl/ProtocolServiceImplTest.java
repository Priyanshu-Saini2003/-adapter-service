package com.in2it.cats.adapter.serviceImpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.AdapterResponseDTO;
import com.in2it.cats.adapter.dto.ProtocolDTO;
import com.in2it.cats.adapter.entity.TenantAdapterEntity;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.master.entity.ProtocolEntity;
import com.in2it.cats.adapter.repo.AdapterRepository;
import com.in2it.cats.adapter.repo.ProtocolRepository;

@ExtendWith(MockitoExtension.class)
public class ProtocolServiceImplTest {

	@Mock
	private ProtocolRepository repository;

	@Mock
	private ModelMapper mapper;

	@Mock
	private AdapterRepository adapterRepository;

	@InjectMocks
	private ProtocolServiceImpl protocolServiceImpl;

	private ProtocolDTO protocolDTO;
	private ProtocolEntity protocol;

	@BeforeEach
	public void setUp() {
		protocolDTO = new ProtocolDTO("id", "name", "type");
		protocol = new ProtocolEntity();
		protocol.setId(protocolDTO.getId());
		protocol.setProtocolName(protocol.getProtocolName());
		protocol.setProcessingTypeId(protocolDTO.getProcessingTypeId());

	}

	@Test
	void getProtocolsByTypeIdTest() {
		ProtocolDTO protocolDTO1 = new ProtocolDTO("1", "protocol1", "type");

		ProtocolEntity protocol1 = new ProtocolEntity();
		protocol1.setId(protocolDTO1.getId());
		protocol1.setProtocolName(protocolDTO1.getProtocolName());
		protocol1.setProcessingTypeId(protocolDTO1.getProcessingTypeId());

		List<ProtocolEntity> protocols = new ArrayList<>();
		protocols.add(protocol);
		protocols.add(protocol1);

		List<ProtocolDTO> dtos = new ArrayList<>();
		dtos.add(protocolDTO);
		dtos.add(protocolDTO1);

		when(repository.findByProcessingTypeId("type")).thenReturn(protocols);

		List<ProtocolDTO> retrivedDtos = protocolServiceImpl.getProtocolsByProcessingTypeId(List.of("type"));

		assertNotNull(retrivedDtos);
		assertEquals(2, retrivedDtos.size());
	}

	@Test
	public void getSavedProtocolConfigurationTest() {
		TenantAdapterEntity adapter = new TenantAdapterEntity();
		adapter.setId("adapterId");
		adapter.setAdapterName("Adapter1");
		adapter.setProtocolInfo(new HashMap<>() {
			{
				put("Protocol1", new ArrayList<>());
			}
		});

		ProtocolEntity protocol = new ProtocolEntity();
		protocol.setId("protocolId");
		protocol.setProtocolName("Protocol1");

		when(adapterRepository.findById("adapterId")).thenReturn(Optional.of(adapter));
		when(adapterRepository.findById("wrongAdapterId")).thenReturn(Optional.empty());
		when(repository.findById("protocolId")).thenReturn(Optional.of(protocol));
		when(repository.findById("wrongProtocolId")).thenReturn(Optional.empty());

		// Test valid scenario with protocolId provided
		Object response = protocolServiceImpl.getSavedProtocolConfiguration("adapterId", "protocolId");
		assertNotNull(response);
		assertTrue(response instanceof ArrayList);
		assertEquals(0, ((ArrayList) response).size()); // Assuming empty array for the protocol

		// Test valid scenario with protocolId null or empty
		Object noProtocolResponse = protocolServiceImpl.getSavedProtocolConfiguration("adapterId", null);
		assertNotNull(noProtocolResponse);
		assertTrue(noProtocolResponse instanceof AdapterResponseDTO);
		assertEquals("Adapter1", ((AdapterResponseDTO) noProtocolResponse).getAdapterName()); // Check for valid
																								// AdapterDTO response

		// Test adapter not found (Invalid adapterId)
		try {
			protocolServiceImpl.getSavedProtocolConfiguration("wrongAdapterId", "protocolId");
		} catch (CatsCustomException ex) {
			assertEquals("java.lang.IllegalArgumentException: " + Constants.ADAPTER_IS_NULL, ex.getMessage());
		}

		// Test protocol not found (Invalid protocolId)
		try {
			protocolServiceImpl.getSavedProtocolConfiguration("adapterId", "wrongProtocolId");
		} catch (CatsCustomException ex) {
			assertEquals("java.lang.IllegalArgumentException: " + Constants.ADAPTER_IS_NULL, ex.getMessage());
		}

		// Test empty protocol modules (Protocols exist but empty module map)
		adapter.setProtocolInfo(new HashMap<>()); // Empty protocol modules map
		try {
			protocolServiceImpl.getSavedProtocolConfiguration("adapterId", "protocolId");
		} catch (CatsCustomException ex) {
			assertEquals("java.lang.IllegalArgumentException: " + Constants.MODULE_IS_EMPTY, ex.getMessage());

		}

		// Test case where no matching protocol name found in the protocol modules
		adapter.setProtocolInfo(new HashMap<>() {
			{
				put("Protocol2", new ArrayList<>());
			}
		});
		Object noMatchingProtocolResponse = protocolServiceImpl.getSavedProtocolConfiguration("adapterId",
				"protocolId");
		assertNotNull(noMatchingProtocolResponse);
		assertTrue(noMatchingProtocolResponse instanceof ArrayList);
		assertEquals(0, ((ArrayList) noMatchingProtocolResponse).size()); // Assuming empty list due to no match
	}

}
