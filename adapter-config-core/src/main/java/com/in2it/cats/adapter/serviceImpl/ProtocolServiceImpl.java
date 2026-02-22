package com.in2it.cats.adapter.serviceImpl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.AdapterResponseDTO;
import com.in2it.cats.adapter.dto.ProtocolDTO;
import com.in2it.cats.adapter.entity.TenantAdapterEntity;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.master.entity.ProtocolEntity;
import com.in2it.cats.adapter.repo.AdapterRepository;
import com.in2it.cats.adapter.repo.ConnectorRepository;
import com.in2it.cats.adapter.repo.ProtocolRepository;
import com.in2it.cats.adapter.service.ProtocolService;

@Service
@RequiredArgsConstructor
public class ProtocolServiceImpl implements ProtocolService {

	private final ProtocolRepository repository;

	private final ModelMapper mapper;

	private final AdapterRepository adapterRepository;

	/**
	 * This method gets list of ids of processingType and returns list of respective
	 * protocols.
	 */
	@Override
	public List<ProtocolDTO> getProtocolsByProcessingTypeId(List<String> processingTypeIds) {
		List<ProtocolDTO> protocolDtos = new ArrayList<>();
		processingTypeIds.stream().forEach(typeId -> {
			List<ProtocolEntity> protocols = repository.findByProcessingTypeId(typeId);
			List<ProtocolDTO> dtos = protocols.stream().map(protocol -> mapper.map(protocol, ProtocolDTO.class))
					.toList();
			protocolDtos.addAll(dtos);
		});
		return protocolDtos;
	}

	/*
	 * This method return all saved configuration of protocol.
	 */
	@Override
	public Object getSavedProtocolConfiguration(String adapterId, String protocolId) {

		TenantAdapterEntity adapter = adapterRepository.findById(adapterId)
				.orElseThrow(() -> new CatsCustomException(new IllegalArgumentException(Constants.ADAPTER_IS_NULL),
						HttpStatus.BAD_REQUEST.toString(), "data.does.not.exist"));

		if (protocolId == null || protocolId.isEmpty()) {
			AdapterResponseDTO adapterResponseDTO=new AdapterResponseDTO();
			BeanUtils.copyProperties(adapter,adapterResponseDTO);
			return adapterResponseDTO;
		}

		HashMap<String, Object> protocolModules = adapter.getProtocolInfo();
		if (protocolModules.isEmpty())
			throw new CatsCustomException(new IllegalArgumentException(Constants.MODULE_IS_EMPTY),
					HttpStatus.BAD_REQUEST.toString(), "data.does.not.exist");

		ProtocolEntity protocol = repository.findById(protocolId)
				.orElseThrow(() -> new CatsCustomException(new IllegalArgumentException(Constants.ADAPTER_IS_NULL),
						HttpStatus.BAD_REQUEST.toString(), "data.does.not.exist"));

		String protocolName = protocol.getProtocolName();
		for (String protocolKey : protocolModules.keySet()) {
			if (protocolKey.equals(protocolName)) {
				return protocolModules.get(protocolKey);
			}
		}

		return new ArrayList<>();

	}

}
