package com.in2it.cats.adapter.serviceImpl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.adapter.client.TenantBackendClient;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.constantData.AdapterServiceConstants;
import com.in2it.cats.adapter.dto.DropDownDataResponseDTO;
import com.in2it.cats.adapter.dto.FilterDropDownCommanDTO;
import com.in2it.cats.adapter.dto.MasterDataDTO;
import com.in2it.cats.adapter.dto.NormalizeHeaderDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.SubDomainResponseDTO;
import com.in2it.cats.adapter.entity.DataMapperEntity;
import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;
import com.in2it.cats.adapter.entity.NormalizationEntity;
import com.in2it.cats.adapter.entity.OnboardTenantEntity;
import com.in2it.cats.adapter.entity.PipelineEntity;
import com.in2it.cats.adapter.entity.WarehouseIndexSetEntity;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.master.entity.AdapterTypeClassEntity;
import com.in2it.cats.adapter.master.entity.AlarmTypeMaster;
import com.in2it.cats.adapter.master.entity.CategoryEntity;
import com.in2it.cats.adapter.master.entity.ChunkTypeMaster;
import com.in2it.cats.adapter.master.entity.DomainEntity;
import com.in2it.cats.adapter.master.entity.ProcessingTypeEntity;
import com.in2it.cats.adapter.master.entity.ProtocolEntity;
import com.in2it.cats.adapter.master.entity.RuleSeverityMaster;
import com.in2it.cats.adapter.master.entity.SubDomainEntity;
import com.in2it.cats.adapter.repo.AdapterClassTypeRepository;
import com.in2it.cats.adapter.repo.AlarmTypeMasterRepository;
import com.in2it.cats.adapter.repo.CategoryRepository;
import com.in2it.cats.adapter.repo.ChunkTypeMasterRepository;
import com.in2it.cats.adapter.repo.DomainRepository;
import com.in2it.cats.adapter.repo.NodeConfigurationRepository;
import com.in2it.cats.adapter.repo.OnBoardingTenantRepository;
import com.in2it.cats.adapter.repo.PipelineRepository;
import com.in2it.cats.adapter.repo.ProcessingTypeRepository;
import com.in2it.cats.adapter.repo.ProtocolRepository;
import com.in2it.cats.adapter.repo.RuleSeverityMasterRepository;
import com.in2it.cats.adapter.repo.SubDomainRepository;
import com.in2it.cats.adapter.service.AdapterManagementService;
import com.in2it.cats.adapter.v2.dto.ClassificationV2DTO;
import com.in2it.cats.adapter.v2.entity.ParsingEntity;

import jakarta.servlet.http.HttpServletRequest;

@Service
@RequiredArgsConstructor
public class AdapterManagementServiceImpl implements AdapterManagementService{

	private final TenantBackendClient tenantBackendClient;

	private final OnBoardingTenantRepository onBoardingTenantRepository;

	private final DomainRepository domainRepository;

	private final SubDomainRepository subDomainRepository;

	private final CategoryRepository categoryRepository;

	private final ChunkTypeMasterRepository chunkTypeMasterRepository;

	private final ModelMapper mapper;

	private final ProcessingTypeRepository processingTypeRepository;

	private final AdapterClassTypeRepository adapterClassTypeRepository;

	private final ProtocolRepository protocolRepository;

	private final RuleSeverityMasterRepository ruleSeverityMasterRepository;

	private final AlarmTypeMasterRepository alarmTypeMasterRepository;

	private final NodeConfigurationRepository nodeConfigurationRepository;

	private final PipelineRepository pipelineRepository;
	
	/**
	 * These method is mainly use to onBaoard the Tenant
	 *
	 * @return
	 */
	@Override
	public ResponseDTO onBoardTenant(HttpServletRequest request, Integer productId) {
		String tenantId = (String) request.getAttribute(AdapterServiceConstants.TENANT_ID);
		if (tenantId == null) {
			throw new CatsCustomException(new IllegalArgumentException(AdapterServiceConstants.TENANT_ID_IS_NULL),
					HttpStatus.UNAUTHORIZED.toString(), AdapterServiceConstants.TENANT_DOES_NOT_EXIST);
		}

		HashMap<String, Object> getAllProductList;
		try {
			getAllProductList = tenantBackendClient.getProductList(AdapterServiceConstants.TEST, Long.parseLong(tenantId));
		} catch (Exception e) {
			throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), AdapterServiceConstants.DEFAULT_ERROR_MSG);
		}
		List<HashMap<String, Object>> data = (List<HashMap<String, Object>>) getAllProductList.get(AdapterServiceConstants.DATA_KEY);
		Integer userProductId = Integer.valueOf(request.getHeader(AdapterServiceConstants.PRODUCT_ID_KEY));
		Optional<OnboardTenantEntity> onBoardingTenantEntity = onBoardingTenantRepository
				.findByProductId(userProductId);
		if (onBoardingTenantEntity.isPresent()) {
			throw new CatsCustomException(new IllegalArgumentException(AdapterServiceConstants.TENANT_ALREADY_ONBOARDED),
					HttpStatus.INTERNAL_SERVER_ERROR.toString(), AdapterServiceConstants.TENANT_ALREADY_EXIST);
		}
		String productName = null;
		OnboardTenantEntity onboardTenantEntity = new OnboardTenantEntity();
		for (HashMap<String, Object> productDetails : data) {
			Integer productIdFromToken = (Integer) productDetails.get(AdapterServiceConstants.PRODUCT_ID_KEY);
			if (userProductId.equals(productIdFromToken)) {
				productName = (String) productDetails.get(AdapterServiceConstants.PRODUCT_NAME_KEY);
				onboardTenantEntity.setProductName(productName);
				onboardTenantEntity.setAclTenantId(Long.parseLong(tenantId));
				onboardTenantEntity.setProductId(Integer.valueOf(request.getHeader(AdapterServiceConstants.PRODUCT_ID)));
				onboardTenantEntity.setCurrentTimeStamp(LocalDateTime.now());
				onboardTenantEntity = onBoardingTenantRepository.save(onboardTenantEntity);
				break;
			}
		}
		if (productName == null) {
			throw new CatsCustomException(new IllegalArgumentException(AdapterServiceConstants.TENANT_NAME_IS_NULL),
					HttpStatus.NOT_FOUND.toString(), AdapterServiceConstants.TENANT_DOES_NOT_EXIST);
		}
		return new ResponseDTO(true, onboardTenantEntity, null);
	}

	/**
	 * This method is used to fetch Domain List.
	 *
	 * @return
	 */
	@Override
	public ResponseDTO getDomains(boolean isStanderd) {
		List<DomainEntity> domains = domainRepository.findAll();
		List<DropDownDataResponseDTO> domainsResponse = new ArrayList<>();

		for (DomainEntity domain : domains) {
			DropDownDataResponseDTO domainResponseDTO = new DropDownDataResponseDTO(domain.getId(), domain.getName());
			domainsResponse.add(domainResponseDTO);
		}

		return new ResponseDTO(true, domainsResponse, null);
	}


	@Override
	public ResponseDTO getDomains() {
		List<DomainEntity> domains = domainRepository.findAll();
		List<DomainEntity> list = domains.stream().filter(domain -> !domain.getName().equalsIgnoreCase(AdapterServiceConstants.ALL)).toList();
		List<DropDownDataResponseDTO> domainsResponse = new ArrayList<>();

		for (DomainEntity domain : list) {
			DropDownDataResponseDTO domainResponseDTO = new DropDownDataResponseDTO(domain.getId(), domain.getName());
			domainsResponse.add(domainResponseDTO);
		}

		return new ResponseDTO(true, domainsResponse, null);
	}
	
	
	/**
	 * This method is used to fetch SubDomain List.
	 *
	 * @return
	 */
	@Override
	public ResponseDTO getSubDomains(String domainId) {
		List<SubDomainEntity> subDomains = subDomainRepository.findAllByDomainId(domainId);

		List<SubDomainResponseDTO> subDomainsResponse = new ArrayList<>();

		for (SubDomainEntity subDomain : subDomains) {
			SubDomainResponseDTO subDomainResponseDTO = new SubDomainResponseDTO(subDomain.getId(),
					subDomain.getDomainId(), subDomain.getSubDomainName());
			subDomainsResponse.add(subDomainResponseDTO);
		}

		return new ResponseDTO(true, subDomainsResponse, null);
	}

	
	/**
	 * This method is used to fetch Category List.
	 *
	 * @return
	 */
	@Override
	public ResponseDTO getCategories() {
		List<CategoryEntity> categories = categoryRepository.findAll();
		List<DropDownDataResponseDTO> categoriesResponse = new ArrayList<>();

		for (CategoryEntity category : categories) {
			DropDownDataResponseDTO categoryResponseDTO = new DropDownDataResponseDTO(category.getId(),
					category.getCategoryName());
			categoriesResponse.add(categoryResponseDTO);
		}
		return new ResponseDTO(true, categoriesResponse, null);

	}
	
	
	/**
	 * This service is used to get all the data of adapter ChunkTypes master data.
	 *
	 * @return ResponseDTO
	 */
	@Override
	public ResponseDTO getChunkTypes() {
		List<MasterDataDTO> response = new ArrayList<>();
		List<ChunkTypeMaster> chunkTypeMasterList = chunkTypeMasterRepository.findAll();
		for(ChunkTypeMaster chunkTypeMaster : chunkTypeMasterList)
		{
			response.add(mapper.map(chunkTypeMaster, MasterDataDTO.class));
		}
		return new ResponseDTO(true, response, null);
	}

	/**
	 * This method is used to get all filter items.
	 *
	 * @return
	 */
	@Override
	public ResponseDTO allFilterItems() {

		// Made for final response
		Map<String, List<FilterDropDownCommanDTO>> filterDropDownResponse = new HashMap<>();

		// Used to make inner list object
		List<FilterDropDownCommanDTO> filterDropDownResponseHelper = new ArrayList<>();
		// Used to get all Domains from DataBase
		List<DomainEntity> domains = domainRepository.findAll();
		// Converting DomainEntity to FilterDropDownCommanDTO Objects
		for (DomainEntity domain : domains) {
			FilterDropDownCommanDTO filterDropDown = new FilterDropDownCommanDTO(domain.getId(), domain.getName());
			filterDropDownResponseHelper.add(filterDropDown);
		}
		// Added filterDropDownResponseHelper into final response for domains
		filterDropDownResponse.put(Constants.DOMAINS, filterDropDownResponseHelper);

		// Re-initialize inner list object
		filterDropDownResponseHelper = new ArrayList<>();
		// Used to get all SubDomains from DataBase
		List<SubDomainEntity> subDomains = subDomainRepository.findAll();
		// Converting SubDomainEntity to FilterDropDownCommanDTO Objects
		for (SubDomainEntity subDomain : subDomains) {
			FilterDropDownCommanDTO filterDropDown = new FilterDropDownCommanDTO(subDomain.getId(),
					subDomain.getSubDomainName());
			filterDropDownResponseHelper.add(filterDropDown);
		}
		// Added filterDropDownResponseHelper into final response for sub-Domains
		filterDropDownResponse.put(Constants.SUBDOMAINS, filterDropDownResponseHelper);

		// Re-initialize inner list object
		filterDropDownResponseHelper = new ArrayList<>();
		// Used to get all categories from DataBase
		List<CategoryEntity> categories = categoryRepository.findAll();
		// Converting CategoryEntity to FilterDropDownCommanDTO Objects
		for (CategoryEntity category : categories) {
			FilterDropDownCommanDTO filterDropDown = new FilterDropDownCommanDTO(category.getId(),
					category.getCategoryName());
			filterDropDownResponseHelper.add(filterDropDown);
		}
		// Added filterDropDownResponseHelper into final response for Categories
		filterDropDownResponse.put(Constants.CATEGORY, filterDropDownResponseHelper);

		// Re-initialize inner list object
		filterDropDownResponseHelper = new ArrayList<>();
		// Used to get all processingTypes from DataBase
		List<ProcessingTypeEntity> processingTypes = processingTypeRepository.findAll();
		// Converting ProcessingTypeEntity to FilterDropDownCommanDTO Objects
		for (ProcessingTypeEntity processingType : processingTypes) {
			FilterDropDownCommanDTO filterDropDown = new FilterDropDownCommanDTO(processingType.getId(),
					processingType.getProcessingName());
			filterDropDownResponseHelper.add(filterDropDown);
		}
		// Added filterDropDownResponseHelper into final response for processingTypes
		filterDropDownResponse.put(Constants.PROCESSING_TYPE, filterDropDownResponseHelper);

		// Re-initialize inner list object
		filterDropDownResponseHelper = new ArrayList<>();
		// Used to get all adapterTypeClasses from DataBase
		List<AdapterTypeClassEntity> adapterTypeClasses = adapterClassTypeRepository.findAll();
		// Converting AdapterTypeClassEntity to FilterDropDownCommanDTO Objects
		for (AdapterTypeClassEntity adapterTypeClass : adapterTypeClasses) {

			FilterDropDownCommanDTO filterDropDown = new FilterDropDownCommanDTO(adapterTypeClass.getName(),
					adapterTypeClass.getName());
			filterDropDownResponseHelper.add(filterDropDown);
		}
		// Added filterDropDownResponseHelper into final response for AdapterType
		filterDropDownResponse.put(Constants.ADAPTER_TYPE, filterDropDownResponseHelper);

		// Re-initialize inner list object
		filterDropDownResponseHelper = new ArrayList<>();
		// Used to get all protocols from DataBase
		List<ProtocolEntity> protocols = protocolRepository.findAll();
		// Converting ProtocolEntity to FilterDropDownCommanDTO Objects
		for (ProtocolEntity protocol : protocols) {
			FilterDropDownCommanDTO filterDropDown = new FilterDropDownCommanDTO(protocol.getId(),
					protocol.getProtocolName());
			filterDropDownResponseHelper.add(filterDropDown);
		}
		// Added filterDropDownResponseHelper into final response for protocols
		filterDropDownResponse.put(Constants.PROTOCOL, filterDropDownResponseHelper);

		// Re-initialize inner list object
		filterDropDownResponseHelper = new ArrayList<>();
		// Added Active State to the Status Section
		FilterDropDownCommanDTO filterDropDown = new FilterDropDownCommanDTO(true, AdapterServiceConstants.ACTIVE);
		filterDropDownResponseHelper.add(filterDropDown);
		// Added InActive State to the Status Section
		filterDropDown = new FilterDropDownCommanDTO(false, AdapterServiceConstants.IN_ACTIVE);
		filterDropDownResponseHelper.add(filterDropDown);
		// Added filterDropDownResponseHelper into final response for status
		filterDropDownResponse.put(Constants.STATUS_CAPITALIZE, filterDropDownResponseHelper);

		return new ResponseDTO(true, filterDropDownResponse, null);
	}

	/**
	 * These method is used to get the severity of the rule
	 *
	 * @return
	 */
	@Override
	public List<RuleSeverityMaster> getAllRuleSeverity() {
		return ruleSeverityMasterRepository.findAll();
	}

	/**
	 * These method is used to get the alarm type
	 *
	 * @return
	 */
	@Override
	public List<AlarmTypeMaster> getAllAlarmType() {
		return alarmTypeMasterRepository.findAll();
	}


	/**
	 * These method is mainly use to get the parser rule details based on
	 * @param nodeId
	 * @param pipelineId
	 * @return
	 */
	@Override
	public ResponseDTO getParserNodeDetails(String nodeId, String pipelineId) {
		if ((nodeId == null || nodeId.isEmpty()) && (pipelineId == null || pipelineId.isEmpty())) {
			throw new CatsCustomException(
					new IllegalArgumentException(AdapterServiceConstants.INVALID_NODE_OR_PIPELINE_ID),
					HttpStatus.BAD_REQUEST.toString(), AdapterServiceConstants.DATA_DOES_NOT_EXIST
			);
		}

		Map<String, Object> result = new HashMap<>();

		if ((pipelineId != null && !pipelineId.isEmpty()) && (nodeId == null || nodeId.isEmpty())) {
			List<NodeConfigurationDataEntity> nodeConfigList = nodeConfigurationRepository.findByPipelineId(pipelineId);

			if (nodeConfigList == null || nodeConfigList.isEmpty()) {
				throw new CatsCustomException(
						new IllegalArgumentException(AdapterServiceConstants.NO_NODE_CONFIG_FOR_PIPELINE),
						HttpStatus.NOT_FOUND.toString(), AdapterServiceConstants.DATA_DOES_NOT_EXIST
				);
			}

			List<Object> sources = new ArrayList<>();
			List<ParsingEntity> bucketsList = new ArrayList<>();
			List<NormalizeHeaderDTO> normalizationsDTOs = new ArrayList<>();
			ClassificationV2DTO classificationV2DTO = null;
			List<WarehouseIndexSetEntity> warehouseIndexSets = new ArrayList<>();
			List<DataMapperEntity> dataMappers = new ArrayList<>();

			for (NodeConfigurationDataEntity nodeConfig : nodeConfigList) {
				if (nodeConfig.getSourceConnectionEntity() != null) {
					Optional<PipelineEntity> pipelineEntity = pipelineRepository.findByNodeIdInNodes(nodeConfig.getNodeId());
					if (pipelineEntity.isEmpty()) {
						throw new CatsCustomException(
								new IllegalArgumentException(AdapterServiceConstants.NO_NODE_CONFIG_FOR_NODE),
								HttpStatus.NOT_FOUND.toString(), AdapterServiceConstants.DATA_DOES_NOT_EXIST
						);
					}
					PipelineEntity pipelineEntity1 = pipelineEntity.get();
					Map<String, Object> matchingNode = pipelineEntity1.getNodes().stream()
							.filter(node -> nodeConfig.getNodeId().equals(node.get(AdapterServiceConstants.ID)))
							.findFirst()
							.orElseThrow(() -> new CatsCustomException(
									new IllegalArgumentException(AdapterServiceConstants.NODE_ID_NOT_FOUND_MESSAGE),
									HttpStatus.NOT_FOUND.toString(), AdapterServiceConstants.NODE_ID_NOT_FOUND_CODE
							));
					sources.add(matchingNode);
				}
				if (nodeConfig.getParsingEntity() != null) {
					bucketsList.add(nodeConfig.getParsingEntity());
				}
				if (nodeConfig.getNormalizationEntity() != null && nodeConfig.getNormalizationEntity().getHeaderMappings() != null) {
					normalizationsDTOs.add(mapToNormalizeHeaderDTO(nodeConfig));
				}
				if (nodeConfig.getClassificationV2Entity() != null) {
					classificationV2DTO = mapper.map(nodeConfig.getClassificationV2Entity(), ClassificationV2DTO.class);
				}
				if (nodeConfig.getWarehouseIndexSetEntity() != null) {
					warehouseIndexSets.add(nodeConfig.getWarehouseIndexSetEntity());
				}
				if (nodeConfig.getDataMapperEntity() != null) {
					dataMappers.add(nodeConfig.getDataMapperEntity());
				}
			}

			if (!sources.isEmpty()) result.put(AdapterServiceConstants.SOURCE, sources);
			if (!bucketsList.isEmpty()) result.put(AdapterServiceConstants.BUCKETS, bucketsList);
			if (!normalizationsDTOs.isEmpty()) result.put(AdapterServiceConstants.NORMALIZATION, normalizationsDTOs);
			if (classificationV2DTO != null) result.put(AdapterServiceConstants.CLASSIFICATION, classificationV2DTO);
			if (!warehouseIndexSets.isEmpty()) result.put(AdapterServiceConstants.WAREHOUSE_INDEX_SET, warehouseIndexSets);
			if (!dataMappers.isEmpty()) result.put(AdapterServiceConstants.DATA_MAPPER, dataMappers);
		}

		if (nodeId != null && !nodeId.isEmpty() && pipelineId != null && !pipelineId.isEmpty()) {
			Optional<NodeConfigurationDataEntity> nodeDetailsOpt = nodeConfigurationRepository.findByNodeIdAndPipelineId(nodeId, pipelineId);

			if (nodeDetailsOpt.isPresent()) {
				NodeConfigurationDataEntity nodeDetails = nodeDetailsOpt.get();

				if (nodeDetails.getSourceConnectionEntity() != null) {
					Optional<PipelineEntity> pipelineEntity = pipelineRepository.findByNodeIdInNodes(nodeDetails.getNodeId());
					if (pipelineEntity.isEmpty()) {
						throw new CatsCustomException(
								new IllegalArgumentException(AdapterServiceConstants.NO_NODE_CONFIG_FOR_NODE),
								HttpStatus.NOT_FOUND.toString(), AdapterServiceConstants.DATA_DOES_NOT_EXIST
						);
					}
					PipelineEntity pipelineEntity1 = pipelineEntity.get();
					Map<String, Object> matchingNode = pipelineEntity1.getNodes().stream()
							.filter(node -> nodeDetails.getNodeId().equals(node.get("id")))
							.findFirst()
							.orElseThrow(() -> new CatsCustomException(
									new IllegalArgumentException(AdapterServiceConstants.NODE_ID_NOT_FOUND_MESSAGE),
									HttpStatus.NOT_FOUND.toString(),AdapterServiceConstants.NODE_ID_NOT_FOUND_CODE
							));
					result.put(AdapterServiceConstants.SOURCE, matchingNode);
				}
				if (nodeDetails.getParsingEntity() != null) {
					result.put(AdapterServiceConstants.BUCKETS, nodeDetails.getParsingEntity());
				}
				if (nodeDetails.getNormalizationEntity() != null && nodeDetails.getNormalizationEntity().getHeaderMappings() != null) {
					result.put(AdapterServiceConstants.NORMALIZATION, List.of(mapToNormalizeHeaderDTO(nodeDetails)));
				}
				if (nodeDetails.getClassificationV2Entity() != null) {
					ClassificationV2DTO classificationDTOs = mapper.map(nodeDetails.getClassificationV2Entity(), ClassificationV2DTO.class);
					result.put(AdapterServiceConstants.CLASSIFICATION, classificationDTOs);
				}
				if (nodeDetails.getWarehouseIndexSetEntity() != null) {
					result.put(AdapterServiceConstants.WAREHOUSE_INDEX_SET, nodeDetails.getWarehouseIndexSetEntity());
				}
				if (nodeDetails.getDataMapperEntity() != null) {
					result.put(AdapterServiceConstants.DATA_MAPPER, nodeDetails.getDataMapperEntity());
				}
			} else {
				throw new CatsCustomException(
						new IllegalArgumentException(AdapterServiceConstants.NO_NODE_DETAILS_FOUND),
						HttpStatus.NOT_FOUND.toString(), AdapterServiceConstants.DATA_DOES_NOT_EXIST
				);
			}
		}
		return new ResponseDTO(true, result, null);
	}
	
	private NormalizeHeaderDTO mapToNormalizeHeaderDTO(NodeConfigurationDataEntity nodeConfig) {
		List<NormalizeHeaderDTO.NormalizationSetting> settings = new ArrayList<>();

		for (NormalizationEntity.HeaderMappings mapping : nodeConfig.getNormalizationEntity().getHeaderMappings()) {
			List<NormalizeHeaderDTO.LookupSetting> lookupSettings = new ArrayList<>();
			if (mapping.getLookupSetting() != null) {
				for (NormalizationEntity.LookupSetting lookup : mapping.getLookupSetting()) {
					lookupSettings.add(new NormalizeHeaderDTO.LookupSetting(
							lookup.getDefaultValue(),
							lookup.getLookupValue()
					));
				}
			}
			settings.add(new NormalizeHeaderDTO.NormalizationSetting(
					mapping.getHeaderName(),
					mapping.getMappedHeaderName(),
					mapping.getDataType(),
					mapping.getDataValue(),
					mapping.getDecimalPlace(),
					mapping.isThousandSeparator(),
					mapping.getLocalValue(),
					mapping.getNormalizationLogicType(),
					lookupSettings
			));
		}
		NormalizeHeaderDTO dto = new NormalizeHeaderDTO();
		dto.setNodeId(nodeConfig.getNodeId());
		dto.setPipelineId(nodeConfig.getPipelineId());
		dto.setPreviousNodeId(nodeConfig.getPreviousNodeId());
		dto.setNormalizationSetting(settings);
		return dto;
	}
}
