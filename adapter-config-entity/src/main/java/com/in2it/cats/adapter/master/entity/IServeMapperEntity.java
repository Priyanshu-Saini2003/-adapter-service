package com.in2it.cats.adapter.master.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Document(collection = "MASTER_ISERVE_MAPPER")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class IServeMapperEntity {
	   @Id
       private String id;
	   private String version;
	   private String operation;
	   private int org_id;
	   private int caller_id;
	   private String availability;
	   private String vendor_reference_number;
	   private int service_id;
	   private int group;
	   private String class_name;
	   private String authorization;
	   private String origin;
	   private int servicesubcategory_id;
	   private int functionalci_id;
	   private String output_fields;
	   private String cookie;
	   private String iprocess_version;
	   private int iprocess_priority;
}
