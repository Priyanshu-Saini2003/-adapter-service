package com.in2it.cats.adapter.dto;

import java.util.HashMap;
import java.util.List;

import lombok.Data;

@Data
public class AdapterResponseDTO {

	private String id;
	private String tenantId;
	private String adapterName;
	private DomainDTO domain;
	private List<SubDomainDTO> subDomains;
	private List<TagDTO> tags;
	private String type;
	private List<ProcessingTypeDTO> processingTypes;
	private List<ProtocolDTO> protocols;
	private HashMap<String, Object> protocolInfo;
	private CategoryDTO category;
	private boolean status;
	private String icon;

}
