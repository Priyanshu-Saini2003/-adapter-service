package com.in2it.cats.adapter.v2.serviceImpl;

import static com.in2it.cats.adapter.config.LocatDateAndTimeUtils.localDateAndTime_11;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import com.in2it.cats.adapter.repo.v2.*;
import com.in2it.cats.adapter.v2.entity.*;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.DropDownDataResponseDTO;
import com.in2it.cats.adapter.dto.IntegrationInfoDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.master.entity.IServeSeverityEntity;
import com.in2it.cats.adapter.master.entity.InegrationToolEntity;
import com.in2it.cats.adapter.master.entity.IntegrationDomainEntity;
import com.in2it.cats.adapter.master.entity.IntegrationMasterEntity;
import com.in2it.cats.adapter.master.entity.ServiceEntity;
import com.in2it.cats.adapter.master.entity.SolutionAreaEntity;
import com.in2it.cats.adapter.master.entity.SubSolutionAreaEntity;
import com.in2it.cats.adapter.v2.dto.InegrationToolDTO;
import com.in2it.cats.adapter.v2.dto.IntegrationDTO;
import com.in2it.cats.adapter.v2.dto.IntegrationRequestDTO;
import com.in2it.cats.adapter.v2.dto.IntegrationSourceDTO;
import com.in2it.cats.adapter.v2.service.ThirdPartyIntegrationService;

@Service
@RequiredArgsConstructor
public class ThirdPartyIntegrationServiceImpl implements ThirdPartyIntegrationService {

    private final IntegrationInfoRepository integrationInfoRepository;

    private final ThirdPartyIntegrationRepository integrationDomainRepository;

    private final InegrationToolRepository inegrationToolRepository;

    private final IntegrationMasterRepository integrationMasterRepository;

    private final ModelMapper modelMapper;

    private final IServeSeverityRepository iServeSevertyRepository;

    private final SolutionAreaMasterRepository solutionAreaMasterRepository;

    private final SubSolutionAreaMasterRepository subSolutionAreaMasterRepository;

    private final ServiceMasterRepository serviceMasterRepository;



	/**
	 * Get all integration domain in 3rd party integration
	 * @return
	 */
	@Override
	public ResponseDTO getAllIntegrationDomain() {
		List<IntegrationDomainEntity> integration = integrationDomainRepository.findAll();
		List<DropDownDataResponseDTO> collectIntegration = integration.stream()
				.map(entity -> modelMapper.map(entity, DropDownDataResponseDTO.class)).toList();

		return new ResponseDTO(true, collectIntegration, null);
	}


	/**
	 *  Retrieves a list of integration tools associated with a given integration domain name.
	 * @param integrationDoaminName
	 * @return
	 */
	@Override
	public ResponseDTO getAllIntegrationTool(String integrationDoaminName) {
		List<InegrationToolDTO> collectIntegrationTool=new ArrayList<>();
		if(integrationDoaminName!=null && !integrationDoaminName.isEmpty()) {
            List<InegrationToolEntity> integrationTool=new ArrayList<>();
            if(integrationDoaminName.equalsIgnoreCase("All")){
                integrationTool =inegrationToolRepository.findAll();
            }else{
                integrationTool=inegrationToolRepository.findAllByIntegrationDomainName(integrationDoaminName);
            }
            collectIntegrationTool = integrationTool.stream()
                    .map(entity -> modelMapper.map(entity, InegrationToolDTO.class)).toList();

        }
		return new ResponseDTO(true, collectIntegrationTool, null);
	}

	/**
	 *
	 * @param integrationToolName
	 * @return list of all integration name with size
	 */
	@Override
	public ResponseDTO getAllIntegrationBytoolName(String integrationToolName) {
		if(integrationToolName==null || integrationToolName.isEmpty()) {
			   throw new CatsCustomException(new IllegalArgumentException("integrationToolName not to be null or empty"), HttpStatus.NOT_FOUND.toString(), Constants.DATA_DOES_NOT_EXIST);
		}
		List<IntegrationMasterEntity> allByToolName = integrationMasterRepository.findAllByToolName(integrationToolName);
		
		List<IntegrationDTO> responseIntegration = allByToolName.stream().map(tool -> {
			IntegrationDTO integrationDTO = new IntegrationDTO();
			if(tool.getIntegrationApi()!=null) {
				integrationDTO.setSize(tool.getIntegrationApi().size());
			}
			integrationDTO.setId(tool.getId());
			integrationDTO.setName(tool.getIntegrationName());
			return integrationDTO;
		}).toList();
		return new ResponseDTO(true, responseIntegration, null);
	}

	/**
	 *
	 * @param integrationName
	 * @return
	 * All api associated with tool name integration
	 */
	@Override
	public ResponseDTO getAllIntegrationBytoolNameApi(String integrationName) {
		Map<String, Object> responseMap=new HashMap<>();
		if(integrationName==null || integrationName.isEmpty()) {
			   throw new CatsCustomException(new IllegalArgumentException("integrationName not to be null or empty"), HttpStatus.NOT_FOUND.toString(), Constants.DATA_DOES_NOT_EXIST);
		}
		IntegrationMasterEntity allByIntegrationName = integrationMasterRepository.findByIntegrationName(integrationName);
		List<IntegrationMasterEntity.IntegrationApi> integrationApi = allByIntegrationName.getIntegrationApi();
		responseMap.put("integration_api", integrationApi);
	    
		return new ResponseDTO(true, responseMap, null);
	}

    /**
     * Get List of Solution Area by using Tool Name
     * @param toolName
     * @return
     */
    @Override
    public ResponseDTO getSolutionAreaByToolName(String toolName) {
        if(toolName==null || toolName.isEmpty()) {
            throw new CatsCustomException(new IllegalArgumentException("Tool Name not to be null or empty"), HttpStatus.NOT_FOUND.toString(), Constants.DATA_DOES_NOT_EXIST);
        }
        List<SolutionAreaEntity> allByToolName = solutionAreaMasterRepository.findAllByToolName(toolName);
        List<String> allSolutionAreaName=allByToolName.stream()
                .map(SolutionAreaEntity::getSolutionAreaName)
                .collect(Collectors.toList());

        return new ResponseDTO(true, allSolutionAreaName, null);
    }

    /**
     * Get List of Sub Solution Area by using Solution Area
     * @param solutionAreaName
     * @return
     */
    @Override
    public ResponseDTO getSubSolutionAreaBySolutionAreaName(String solutionAreaName) {
        if(solutionAreaName==null || solutionAreaName.isEmpty()) {
            throw new CatsCustomException(new IllegalArgumentException("Solution Area not to be null or empty"), HttpStatus.NOT_FOUND.toString(), Constants.DATA_DOES_NOT_EXIST);
        }
        List<SubSolutionAreaEntity> allBySolutionAreaName = subSolutionAreaMasterRepository.findAllBySolutionAreaName(solutionAreaName);

        List<String> allSubSolutionAreaName=allBySolutionAreaName.stream()
                .map(SubSolutionAreaEntity::getSubSolutionAreaName)
                .collect(Collectors.toList());

        return new ResponseDTO(true, allSubSolutionAreaName, null);

    }

    /**
     * Get List of Service by using Solution Area and Sub Solution Area
     * @param solutionAreaName
     * @param subSolutionAreaName
     * @return
     */
    @Override
    public ResponseDTO getServiceBySubSolutionAreaAndSolutionAreaName(String solutionAreaName, String subSolutionAreaName) {
        if(solutionAreaName==null || solutionAreaName.isEmpty()) {
            throw new CatsCustomException(new IllegalArgumentException("Solution Area not to be null or empty"), HttpStatus.NOT_FOUND.toString(), Constants.DATA_DOES_NOT_EXIST);
        }
        if(subSolutionAreaName==null || subSolutionAreaName.isEmpty()) {
            throw new CatsCustomException(new IllegalArgumentException("Sub Solution Area not to be null or empty"), HttpStatus.NOT_FOUND.toString(), Constants.DATA_DOES_NOT_EXIST);
        }
        List<ServiceEntity> allBySolutionAreaName = serviceMasterRepository.findAllBySolutionAreaNameAndSubSolutionAreaName(solutionAreaName,subSolutionAreaName);


        List<String> allServiceName=allBySolutionAreaName.stream()
                .map(ServiceEntity::getServiceName)
                .collect(Collectors.toList());

        return new ResponseDTO(true, allServiceName, null);

    }


    @Override
    public ResponseDTO saveIntegration(IntegrationRequestDTO integrationRequest) {
        String msg = null;
        if (integrationRequest.getId() != null) {
            Optional<IntegrationInfoEntity> integrationInfo = integrationInfoRepository.findById(integrationRequest.getId());
            if (integrationInfo.isPresent()) {
                IntegrationInfoEntity integrationInfoEntity = integrationInfo.get();
                integrationInfoEntity = modelMapper.map(integrationRequest, IntegrationInfoEntity.class);
                integrationInfoEntity.setActive(true);
                integrationInfoEntity.setUpdatedOn(LocalDateTime.now());
                integrationInfoRepository.save(integrationInfoEntity);
                msg = "Integration updated successfully!";
            }
        } else {
            IntegrationInfoEntity integrationInfoEntity = modelMapper.map(integrationRequest, IntegrationInfoEntity.class);
            integrationInfoEntity.setActive(true);
            integrationInfoEntity.setCreatedOn(LocalDateTime.now());
            integrationInfoEntity.setUpdatedOn(LocalDateTime.now());
            integrationInfoRepository.save(integrationInfoEntity);
            msg = "Integration saved successfully!";
        }
        return new ResponseDTO(true, msg, null);
    }


    /**
     * These method is mainly use to get the integration list with pagination
     *
     * @param page
     * @param size
     * @param searchValue
     * @return
     */
    @Override
    public ResponseDTO getIntegrationList(int page, int size, String searchValue) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdOn"));
        Page<IntegrationInfoEntity> alertPage;

        if (searchValue != null && !searchValue.isEmpty()) {
            alertPage = integrationInfoRepository.findByNameContainingIgnoreCaseAndIsActive(searchValue,true ,pageable);
        } else {
            alertPage = integrationInfoRepository.findByIsActive(true,pageable);
        }
        List<IntegrationInfoEntity> alertList = alertPage.getContent();
        List<IntegrationSourceDTO> dtoList = new ArrayList<>();
        for (IntegrationInfoEntity integrationInfoEntity : alertList) {
            IntegrationSourceDTO integrationSourceDTO = new IntegrationSourceDTO();
            integrationSourceDTO.setId(integrationInfoEntity.getId());
            integrationSourceDTO.setName(integrationInfoEntity.getName());
            integrationSourceDTO.setToolName(integrationInfoEntity.getToolName());
            integrationSourceDTO.setSelectedIntegration(integrationInfoEntity.getSelectedIntegration());

            List<IntegrationInfoEntity.SchemaHeaderMapping> mappings = integrationInfoEntity.getSchemaHeaderMappings();
            if (mappings != null) {
                List<String> schemaNames = mappings.stream().map(IntegrationInfoEntity.SchemaHeaderMapping::getSchemaName).toList();
                integrationSourceDTO.setSchemaName(schemaNames);
            }
            IntegrationInfoEntity.APIInfo apiInfo = integrationInfoEntity.getApiInfo();
            if (apiInfo != null) {
                StringBuilder apiDetails = new StringBuilder();
                if (apiInfo.getMethodType() != null) {
                    apiDetails.append(apiInfo.getMethodType());
                }
                if (apiInfo.getDescription() != null) {
                    apiDetails.append(" ").append(apiInfo.getDescription());
                }
                integrationSourceDTO.setApi(apiDetails.toString());
            }
            integrationSourceDTO.setUpdatedOn(localDateAndTime_11(integrationInfoEntity.getUpdatedOn()));

            dtoList.add(integrationSourceDTO);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("list", dtoList);
        result.put(Constants.TOTAL_COUNT, alertPage.getTotalElements());
        return new ResponseDTO(true, result, null);
    }

    @Override
	public ResponseDTO isIntegrationNameUnique(String integrationName) {
		return new ResponseDTO(true, !integrationInfoRepository.existsByNameAndIsActive(integrationName,true), null);
	}

    @Override
    public ResponseDTO deleteIntegration(String id) {
        Optional<IntegrationInfoEntity> integrationInfo=integrationInfoRepository.findById(id);
       if(integrationInfo.isPresent()){
           IntegrationInfoEntity integration=integrationInfo.get();
           integration.setActive(false);
           integrationInfoRepository.save(integration);
       }
        return new ResponseDTO(true,"Integration deleted successfully",null);
    }

    @Override
    public ResponseDTO getIntegrationById(String id) {
        Optional<IntegrationInfoEntity> integrationOpt = integrationInfoRepository.findById(id);
        if (integrationOpt.isEmpty()) {
            throw new CatsCustomException(new IllegalArgumentException("id does not exist"), HttpStatus.NOT_FOUND.toString(), Constants.DATA_DOES_NOT_EXIST
            );
        }
        IntegrationInfoEntity integrationEntity = integrationOpt.get();
        IntegrationInfoDTO integrationInfoDTO = modelMapper.map(integrationEntity, IntegrationInfoDTO.class);
        Map<String, Object> result = new HashMap<>();
        result.put("integration", integrationInfoDTO);
        return new ResponseDTO(true, result, null);
    }



    @Override
	public ResponseDTO getAllIserveSeverity() {
		List<IServeSeverityEntity> severties = iServeSevertyRepository.findAll();
		List<String> severtiesList = severties.stream().map(severty -> severty.getName()).toList();
		return new ResponseDTO(true, severtiesList, null);
	}

   
}
