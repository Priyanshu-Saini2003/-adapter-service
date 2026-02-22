package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubDomainWithAdapterResponseDTO {

	@JsonProperty("adapter_id")
    private String adapterId;
	@JsonProperty("tenant_id")
    private String tenantId;
	@JsonProperty("adapter_name")
    private String adapterName;
	@JsonProperty("sub_domain_id")
	private String subDomainId;

    private String icon;

}
