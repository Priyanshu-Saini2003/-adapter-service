package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ParseUnparseRequestDTO {
	
	@JsonProperty("node_id")
	@NotBlank(message = "Node Id must not be blank ")
	@NotNull(message = "Node Id must not be null")
	private String nodeId;
	
	@JsonProperty("is_parsed")
	private boolean isParsed;
	
	private int page;
	
	@Schema(defaultValue = "10", description = "The size of the result set")
	private int size;
	
	@JsonProperty("search_after_key")
	private String searchAfterKey;

}
