package com.in2it.cats.adapter.master.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection ="MASTER_SOURCE_CATEGORY" )
public class SourceCategory {

	 @Id
	private String id;
	
	@JsonProperty("category_name")
	@Field("category_name")
	private String categoryName;
	 
    @JsonIgnore
    private Object target; 

    @JsonIgnore
    private Object source; 
}
