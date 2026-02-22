package com.in2it.cats.adapter.v2.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.v2.dto.IntegrationRequestDTO;
import com.in2it.cats.adapter.v2.service.ThirdPartyIntegrationService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/v2/integration")
@SecurityRequirement(name = "Cats Adapter-Service")
@CrossOrigin("*")
@Validated
@RequiredArgsConstructor
public class ThirdPartyIntegrationController {

	@Autowired
	private final ThirdPartyIntegrationService integrationService;
	
	@Operation(summary="${integration.domain}")
	@GetMapping("/integration-domain")
	ResponseEntity<?> getAllIntegrationDomain(){
		
     return ResponseEntity.ok(integrationService.getAllIntegrationDomain());
		
	}
	
	
	@Operation(summary="${integration.domain.tool}")
	@GetMapping("/integration-domain-tool")
	ResponseEntity<?> getAllIntegrationTool(@RequestParam String integrationDomainName){
		
		return ResponseEntity.ok(integrationService.getAllIntegrationTool(integrationDomainName));
		
	}
	
	@Operation(summary="${integration.based.tool.name}")
	@GetMapping("/integration-based-tool-name")
	ResponseEntity<?> getAllIntegrationBytoolName(@RequestParam String integrationTool){
		
		return ResponseEntity.ok(integrationService.getAllIntegrationBytoolName(integrationTool));
		
	}
	
	@Operation(summary="${integration.based.tool.name.api}")
	@GetMapping("/integration-based-tool-name-apis")
	ResponseEntity<?> getAllIntegrationBytoolNameApi(@RequestParam String integrationName){
		
		return ResponseEntity.ok(integrationService.getAllIntegrationBytoolNameApi(integrationName));
		
	}

    @Operation(summary="${tool.name.based.solution.area}")
    @GetMapping("/toolName-based-solutionArea")
    ResponseEntity<ResponseDTO> getSolutionAreaByToolName(@RequestParam(required = true, name="toolName") String toolName){

        return ResponseEntity.ok(integrationService.getSolutionAreaByToolName(toolName));

    }

    @Operation(summary="${solution.area.based.sub.solution.area}")
    @GetMapping("/solutionArea-based-subSolutionArea")
    ResponseEntity<ResponseDTO> getSubSolutionAreaBySolutionAreaName(@RequestParam(required = true, name="solutionArea") String solutionAreaName){

        return ResponseEntity.ok(integrationService.getSubSolutionAreaBySolutionAreaName(solutionAreaName));

    }

    @Operation(summary="${sub.solution.area.based.service}")
    @GetMapping("/subSolutionArea-based-service")
    ResponseEntity<ResponseDTO> getServiceBySubSolutionAreaAndSolutionAreaName(@RequestParam(required = true, name="solutionArea") String solutionAreaName, @RequestParam(required = true, name="subSolutionArea") String subSolutionAreaName){

        return ResponseEntity.ok(integrationService.getServiceBySubSolutionAreaAndSolutionAreaName(solutionAreaName,subSolutionAreaName));

    }

	@Operation(summary="${save.integration}")
	@PostMapping("/save-integration")
	ResponseEntity<?> saveIntegration(@RequestBody IntegrationRequestDTO integrationRequest){

		return ResponseEntity.ok(integrationService.saveIntegration(integrationRequest));

	}

    @GetMapping("/is-unique-integration-name")
    @Operation(summary = "${is.unique.integration.name}")
    public ResponseEntity<ResponseDTO> isExternalServiceNameUnique(String integrationName) {
    	return ResponseEntity.ok(integrationService.isIntegrationNameUnique(integrationName));
    }

	@Operation(summary="${3rd-party-integration-list}")
	@GetMapping("/3rd-party-integration-list")
	ResponseEntity<?> get3rdPartyIntegrationList(@RequestParam(defaultValue = "0") int page,@RequestParam(defaultValue = "10") int size,@RequestParam(required = false) String searchValue){
		return ResponseEntity.ok(integrationService.getIntegrationList(page,size,searchValue));

	}


	@Operation(summary="${delete-integration}")
	@DeleteMapping("/delete-integration/{id}")
	ResponseEntity<?> deleteIntegration(@PathVariable String id){
		return ResponseEntity.ok(integrationService.deleteIntegration(id));

	}

	@Operation(summary="${integration.data.id}")
	@GetMapping("/integration-data-by-id")
	ResponseEntity<?> getIntegrationById(@RequestParam String id){
		return ResponseEntity.ok(integrationService.getIntegrationById(id));
		
	}
	
	@Operation(summary="${iserve.severity}")
	@GetMapping("/iserve-severity")
	public ResponseEntity<ResponseDTO> getAllIserveSeverity(){
		return ResponseEntity.ok(integrationService.getAllIserveSeverity());
	}
}
