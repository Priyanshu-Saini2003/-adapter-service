package com.in2it.cats.adapter.v2.dto;

import java.util.List;

import com.in2it.cats.adapter.dto.SelectedEventClassificationDTO;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClassificationV2DTO {

	@NotEmpty(message = "Pipeline Id must not be empty.")
	@NotNull(message = "Pipeline Id must not be null.")
	private String pipeleineId;

	@NotEmpty(message = "Node Id must not be empty.")
	@NotNull(message = "Node Id must not be null.")
	private String nodeId;

	@NotEmpty(message = "Previous node Id must not be empty.")
	@NotNull(message = "Previous node Id must not be null.")
	private String previousNodeId;

	private List<Schema> selectedSchemas;
	
	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public static class Schema {
		private String schemaName;

		private String schemaId;

		private String schemaInfo;

		private List<SelectedEventClassificationDTO> selectedEventClassification;
		
	}
}
