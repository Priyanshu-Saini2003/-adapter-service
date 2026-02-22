package com.in2it.cats.adapter.dto;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.in2it.cats.adapter.dto.DataPipelineResponseDTO.Status;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SourceConnectionResponseDTO {

	private String id;
	@JsonProperty("domain_id")
	private String domainId;
	@JsonProperty("sub_domain_id")
	private String subDomainId;
	@JsonProperty("adapter_id")
	private String adapterId;
	@JsonProperty("protocol_id")
	private String protocolId;
	@JsonProperty("form_fields")
	private List<Map<String, Object>> formFields;
	@JsonProperty("connection_id")
	private String connectionID;
	@JsonProperty("connection_name")
	private String connectionName;
	private Status status;

}