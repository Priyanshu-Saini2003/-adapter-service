package com.in2it.cats.adapter.v2.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection ="data_script")
public class DataScriptEntity {

	    @Id
	    private String id;
	    private String nodeId;
	    private String pipelineId;
	    private String previousNodeId;
	    public String sourceIndexName;
	    public String language;
	    public String script;
	    public String chunkType;
	    public String oem;
	   
}
