package com.in2it.cats.adapter.v2.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class FrameworkMappingDTO {
	private String id;
	 @JsonProperty("frame_work_name")
	private String frameWorkName;
	 @JsonProperty("tactics")
	private List<TacticDTO> tactics;

	@Data
	public static class TacticDTO {
		@JsonProperty("tactics_name")
		private String tacticsName;
		@JsonProperty("techniques")
		private List<TechniqueDTO> techniques;
	}

	@Data
	public static class TechniqueDTO {
		@JsonProperty("techniques_name")
		private String techniquesName;
		@JsonProperty("sub_techniques")
		private List<SubTechniqueDTO> subTechniques;
	}

	@Data
	public static class SubTechniqueDTO {
		@JsonProperty("sub_techniques_name")
		private String subTechniquesName;
	}

}
