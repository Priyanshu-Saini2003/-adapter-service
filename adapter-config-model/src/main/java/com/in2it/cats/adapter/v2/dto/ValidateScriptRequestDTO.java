package com.in2it.cats.adapter.v2.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ValidateScriptRequestDTO {
	
	@NotBlank(message = "node id can not be blank")
	@NotNull(message = "node id can not be null")
    private String nodeId;
	
	@NotBlank(message = "language can not be blank")
	@NotNull(message = "language can not be null")
    private String language;
	
	@NotBlank(message = "script can not be blank")
	@NotNull(message = "script can not be null")
    private String script;
}
