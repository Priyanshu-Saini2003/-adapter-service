package com.in2it.cats.adapter.entity;

import java.util.List;

import lombok.EqualsAndHashCode;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import com.in2it.cats.adapter.v2.entity.Node;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Document(collection = "data_mapper")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class DataMapperEntity extends Node {
    @Id
    private String id;
    @Field("pipeline_id")
    private String pipelineId;
    @Field("node_id")
    private String nodeId;
    @Field("previous_node_id")
    private String previousNodeId;
    @Field("schema_info")
    private List<SchemaInfo> schemas;


	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	public static class SchemaInfo
	{
		 String schemaName;
		 String description;
		 boolean isCustom;
		 boolean autoComplete;
		 String mapperName;
		 List<HeaderInfo> dataMappingInfo;
	}

	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	public static class HeaderInfo
	{
		 List<SourceHeader> sourceHeaders;
		 List<DestinationHeader> destinationHeaders;

		 DataTransformation dataTransformation;
	}

	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	public static class SourceHeader
	{
		 String id;
		 String sourceName;
		 String sourceDataType;
		 String sourceData;
	}

	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	public static class DestinationHeader
	{
		 String id;
		 String destinationName;
		 String destinationDataType;
		 boolean isDestinationCustom;
		 String description;
		 String destinationData;
	}

	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	public static class DataTransformation {
		 String scriptKey;
		 TransformationOperation transformationOperation;

	}

	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	public static class TransformationOperation {
		 String operationType;
		 SplitOperation splitOperation;
		 MergeOperation mergeOperation;
	}

	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	public static class SplitOperation {
		 String delimeter;
		 int splitIndex;
		 List<SplitFieldMapping> fieldsMapping;

	}

	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	public static class MergeOperation {
		 String delimeter;

	}

	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	public static class SplitFieldMapping {
		 int part;
		 String splitValue;
		 String mapTo;

	}
}

