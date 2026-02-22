package com.in2it.cats.adapter.dto;

import java.util.HashMap;

import lombok.Data;

@Data
public class ScdfParsePropertiesDTO {

	        private HashMap<String, Object> applicationProperties;
	        private String protocolName;
	        private String indexName;
	        private String currentTopicName;
	        private String previousTopicName;
	        private String jsonOutput;
	        private String processorGrok;
	        private String connectionId;
	        private String warehouseIndexName;
	        private String classificationJson; 
	        private String pipeLineId;
	        private String pipelineVersion;
			private long pauseTimeInMillis;
}
