package com.in2it.cats.adapter.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DataScriptDTO {
	    private String id;
	    @NotBlank(message = "node id can not be blank")
		@NotNull(message = "node id can not be null")
	    private String nodeId;
	    @NotBlank(message = "piplineId can not be blank")
		@NotNull(message = "pipelineId can not be null")
	    private String pipelineId;
	    private String previousNodeId;
	    public String sourceIndexName;
	    @NotBlank(message = "language can not be blank")
		@NotNull(message = "language can not be null")
	    public String language;
	    @NotBlank(message = "script can not be blank")
		@NotNull(message = "script can not be null")
	    public String script;
	    public String chunkType;
	    public String oem;
}