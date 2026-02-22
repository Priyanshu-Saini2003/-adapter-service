package com.in2it.cats.adapter.serviceImpl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationOperation;
import org.springframework.data.mongodb.core.aggregation.GroupOperation;
import org.springframework.data.mongodb.core.aggregation.LookupOperation;
import org.springframework.data.mongodb.core.aggregation.MatchOperation;
import org.springframework.data.mongodb.core.aggregation.ReplaceRootOperation;
import org.springframework.data.mongodb.core.aggregation.UnwindOperation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.in2it.cats.adapter.config.SequenceGeneratorConfig;
import com.in2it.cats.adapter.config.UUIDUtils;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.constantData.AdapterServiceConstants;
import com.in2it.cats.adapter.dto.AdapterDTO;
import com.in2it.cats.adapter.dto.AdapterDTOs;
import com.in2it.cats.adapter.dto.AdapterIconDTO;
import com.in2it.cats.adapter.dto.AwsCloudWatchConfig;
import com.in2it.cats.adapter.dto.AwsRegionDTO;
import com.in2it.cats.adapter.dto.CategoryDTO;
import com.in2it.cats.adapter.dto.DomainDTO;
import com.in2it.cats.adapter.dto.DropDownDataResponseDTO;
import com.in2it.cats.adapter.dto.FilterDTO;
import com.in2it.cats.adapter.dto.MasterDataDTO;
import com.in2it.cats.adapter.dto.ProcessingTypeDTO;
import com.in2it.cats.adapter.dto.ProtocolDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.SubDomainDTO;
import com.in2it.cats.adapter.dto.TagDTO;
import com.in2it.cats.adapter.entity.OnboardTenantEntity;
import com.in2it.cats.adapter.entity.SourceConnector;
import com.in2it.cats.adapter.entity.TenantAdapterEntity;
import com.in2it.cats.adapter.enums.ConnectionStatusEnum;
import com.in2it.cats.adapter.enums.MasterCollectionEnum;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.master.entity.AdapterIconEntity;
import com.in2it.cats.adapter.master.entity.AdapterOemMaster;
import com.in2it.cats.adapter.master.entity.AwsRegionEntity;
import com.in2it.cats.adapter.master.entity.CategoryEntity;
import com.in2it.cats.adapter.master.entity.DomainEntity;
import com.in2it.cats.adapter.master.entity.ProcessingTypeEntity;
import com.in2it.cats.adapter.master.entity.ProtocolEntity;
import com.in2it.cats.adapter.master.entity.SubDomainEntity;
import com.in2it.cats.adapter.master.entity.TagEntity;
import com.in2it.cats.adapter.repo.AdapterIconRepository;
import com.in2it.cats.adapter.repo.AdapterOemMasterRepository;
import com.in2it.cats.adapter.repo.AdapterRepository;
import com.in2it.cats.adapter.repo.AdapterTagRepository;
import com.in2it.cats.adapter.repo.AwsRegionRepository;
import com.in2it.cats.adapter.repo.OnBoardingTenantRepository;
import com.in2it.cats.adapter.repo.SourceConnectorRepo;
import com.in2it.cats.adapter.repo.WarehouseIndexSetRepository;
import com.in2it.cats.adapter.service.AdpaterService;
import com.in2it.cats.adapter.service.SnmpConnectionService;
import com.in2it.cats.adapter.v2.dto.AdapterViewDTO;
import com.in2it.cats.adapter.v2.util.DropDownDTO;

import lombok.RequiredArgsConstructor;
import software.amazon.awssdk.services.cloudwatchlogs.CloudWatchLogsClient;
import software.amazon.awssdk.services.cloudwatchlogs.model.DescribeLogStreamsRequest;
import software.amazon.awssdk.services.cloudwatchlogs.model.DescribeLogStreamsResponse;
import software.amazon.awssdk.services.cloudwatchlogs.model.LogStream;

@Service
@RequiredArgsConstructor
public class AdpterServiceImpl implements AdpaterService {
	public static final org.apache.logging.log4j.Logger logger = LogManager.getLogger(AdpterServiceImpl.class);

	private final AdapterRepository adapterRepository;

	private final OnBoardingTenantRepository onBoardingTenantRepository;

	private final SnmpConnectionService snmpConnectionService;

	private final SequenceGeneratorConfig sequenceGenerator;

	private final AdapterTagRepository adapterTagRepository;

	private final MongoTemplate mongoTemplate;

	private final SourceConnectorRepo sourceConnectorRepo;

	private final SourceConnectorRepo connectorRepo;

	private final AdapterIconRepository adapterIconRepository;

	private final AdapterOemMasterRepository adapterOemMasterRepository;

	private final ModelMapper mapper;

	private final AdapterStreamServiceImpl adapterStreamServiceImpl;

	private final AwsRegionRepository awsRegionRepository;

	private final WarehouseIndexSetRepository warehouseIndexSetRepository;

	private  final  RedisTemplate<String, Object> redisTemplate;

	private final ObjectMapper objectMapper;

	/**
	 * These static method will get all the tags and if new tags Exist so it will
	 * create that tag
	 *
	 * @param adapterDTO
	 * @return
	 */
	private List<TagEntity> processTags(AdapterDTO adapterDTO) {
		List<TagEntity> existingTagEntities = adapterTagRepository.findAll();
		Map<String, TagEntity> existingTagsMap = existingTagEntities.stream()
				.collect(Collectors.toMap(TagEntity::getTagName, tag -> tag));
		List<TagEntity> tagsToSave = new ArrayList<>();
		for (TagDTO tag : adapterDTO.getTags()) {
			if (existingTagsMap.containsKey(tag.getTagName())) {
				// Reuse existing tag
				tagsToSave.add(existingTagsMap.get(tag.getTagName()));
			} else {
				// Create a new tag
				TagEntity newTag = new TagEntity();
				newTag.setTagName(tag.getTagName());
				TagEntity savedTag = adapterTagRepository.save(newTag);
				tagsToSave.add(savedTag);
			}
		}
		return tagsToSave;
	}

	/**
	 * These these is use to save the details of adapter
	 *
	 * @return
	 */

	@Override
	public ResponseDTO saveAdapter(AdapterDTO adapterDTO) {
		TenantAdapterEntity adapterEntity = new TenantAdapterEntity();
		adapterEntity.setAdapterName(adapterDTO.getAdapterName());

		String productName = adapterDTO.getProductName();
		Optional<OnboardTenantEntity> onBoardingTenants = onBoardingTenantRepository
				.findByProductNameIgnoreCase(productName);
		if (onBoardingTenants.isEmpty()) {
			throw new CatsCustomException(new IllegalArgumentException(AdapterServiceConstants.TENANT_NAME_IS_NULL),
					HttpStatus.NOT_FOUND.toString(), AdapterServiceConstants.TENANT_DOES_NOT_EXIST);
		}
		adapterEntity.setTenantId(onBoardingTenants.get().getId());
		CategoryDTO category = adapterDTO.getCategory();
		CategoryEntity categoryEntity = mapper.map(category, CategoryEntity.class);
		adapterEntity.setCategory(categoryEntity);

		DomainDTO domain = adapterDTO.getDomain();
		DomainEntity domainEntity = mapper.map(domain, DomainEntity.class);
		adapterEntity.setDomain(domainEntity);

		List<SubDomainDTO> subDomains = adapterDTO.getSubDomains();
		List<SubDomainEntity> subDomainEntities = subDomains.stream()
				.map(subdomain -> mapper.map(subdomain, SubDomainEntity.class)).toList();
		adapterEntity.setSubDomains(subDomainEntities);

		List<TagEntity> tagsToSave = processTags(adapterDTO);
		adapterEntity.setTags(tagsToSave);
		adapterEntity.setCustom(true);
		adapterEntity.setType(adapterDTO.getType());

		List<ProcessingTypeDTO> processingTypes = adapterDTO.getProcessingTypes();
		List<ProcessingTypeEntity> processingTypeEntities = processingTypes.stream()
				.map(processingType -> mapper.map(processingType, ProcessingTypeEntity.class)).toList();
		adapterEntity.setProcessingTypes(processingTypeEntities);

		List<ProtocolDTO> protocols = adapterDTO.getProtocols();
		List<ProtocolEntity> protocolEntities = protocols.stream()
				.map(protocol -> mapper.map(protocol, ProtocolEntity.class)).toList();
		adapterEntity.setProtocols(protocolEntities);
		adapterEntity.setProtocolInfo(adapterDTO.getProtocolsInfo());
		adapterEntity.setStatus(true);
		adapterEntity.setIcon(adapterDTO.getIcon());
		adapterEntity.setOem(adapterDTO.getOem());
		adapterEntity = adapterRepository.save(adapterEntity);

		return new ResponseDTO(true, adapterEntity, null);
	}

	/**
	 * This method is used to check Adaptor is present with the Entered adaptorName
	 * or not.
	 *
	 * @param adapterName
	 * @return
	 */
	@Override
	public ResponseDTO isAdapterExist(String adapterName) {
		Optional<TenantAdapterEntity> tenantAdapterObj = adapterRepository.findByAdapterName(adapterName);

		if (tenantAdapterObj.isEmpty())
			return new ResponseDTO(true, false, null);
		else
			return new ResponseDTO(true, true, null);
	}

	/**
	 * This method is used to update saved Adapter Status.
	 *
	 * @return
	 */
	@Override
	public ResponseDTO updateAdapterStatus(String adapterId, boolean currStatus) throws CatsCustomException {
		Optional<TenantAdapterEntity> adapterEntity = adapterRepository.findById(adapterId);
		if (adapterEntity.isPresent()) {
			if (!currStatus) {
				Set<String> liveConnectionIds = disableAdapterConnections(adapterId);
				adapterStreamServiceImpl.disablePipeline(liveConnectionIds);
			}
			TenantAdapterEntity tenantAdapterEntity = adapterEntity.get();
			tenantAdapterEntity.setStatus(currStatus);
			adapterRepository.save(tenantAdapterEntity);
			return new ResponseDTO(true, "AdapterStatus updated to " + currStatus + " Successfully", null);
		} else {
			throw new CatsCustomException(new IllegalArgumentException(AdapterServiceConstants.ADAPTER_NAME_IS_NULL),
					HttpStatus.NOT_FOUND.toString(), AdapterServiceConstants.DATA_DOES_NOT_EXIST);
		}

	}

	/**
	 * This method is filter,search(title),pagination,sorting on tenant Adapter.
	 *
	 *
	 * @return
	 */

	@Override
	@Transactional
	public ResponseDTO filterAdapter(FilterDTO filterDTO, int pageNo, int pageSizes, String adapterNames) {
		List<AdapterDTOs> adpterAdapterDTOs = new ArrayList<>();

		// Initialize the aggregation list
		List<AggregationOperation> aggregationOperations = new ArrayList<>();

		if (filterDTO != null) {
			// add match operation for domain filter (if domain is provided)
			if (filterDTO.getDomain() != null && !filterDTO.getDomain().isEmpty()) { // forefinkey
				List<ObjectId> objectIds = filterDTO.getDomain().stream().map(ObjectId::new).toList();
				MatchOperation domainIds = Aggregation.match(Criteria.where(Constants.DOMAIN_ID).in(objectIds));
				aggregationOperations.add(domainIds);
				LookupOperation lookupDomianIds = LookupOperation.newLookup()
						.from(MasterCollectionEnum.MASTER_DOMAIN.name()).localField(Constants.DOMAIN_ID)
						.foreignField(Constants.ID).as(Constants.DOMAIN_DETAILS);
				aggregationOperations.add(lookupDomianIds);
				UnwindOperation unwindDomainDetails = Aggregation.unwind(Constants.DOMAIN_DETAILS);
				aggregationOperations.add(unwindDomainDetails);

			}
			// adapter_name is search exact name or like
			if (adapterNames != null && !adapterNames.isEmpty()) {
				String escapedAdapterName = Pattern.quote(adapterNames);
				if (adapterNames.matches("^[^a-zA-Z0-9]+$")) {
					LinkedHashMap<String, Object> data = new LinkedHashMap<>();
					data.put(Constants.COUNT, adpterAdapterDTOs.size());
					data.put(Constants.FILTER_DATA, adpterAdapterDTOs);
					return new ResponseDTO(true, data, null);
				}
				MatchOperation matchByTitle = Aggregation
						.match(Criteria.where(Constants.ADAPTER_NAME).regex(".*" + escapedAdapterName + ".*", "i"));
				aggregationOperations.add(matchByTitle);
			}

			if (filterDTO.getStatus() != null && !filterDTO.getStatus().isEmpty()) {
				MatchOperation matchByStatus = Aggregation
						.match(Criteria.where(Constants.STATUS).in(filterDTO.getStatus()));
				aggregationOperations.add(matchByStatus);
			}

			if (filterDTO.getCategory() != null && !filterDTO.getCategory().isEmpty()) {
				List<ObjectId> objectIds = filterDTO.getCategory().stream().map(ObjectId::new).toList();
				MatchOperation categoryIds = Aggregation.match(Criteria.where(Constants.CATEGORY_ID).in(objectIds));
				aggregationOperations.add(categoryIds);
				LookupOperation lookupCategoryIds = LookupOperation.newLookup()
						.from(MasterCollectionEnum.MASTER_CATEGORY.name()).localField(Constants.CATEGORY_ID)
						.foreignField(Constants.ID).as(Constants.CATEGORY_DETAILS);
				aggregationOperations.add(lookupCategoryIds);
				UnwindOperation unwindCategoryDetails = Aggregation.unwind(Constants.CATEGORY_DETAILS);
				aggregationOperations.add(unwindCategoryDetails);
			}

			if (filterDTO.getProcessingType() != null && !filterDTO.getProcessingType().isEmpty()) {
				List<ObjectId> objectIds = filterDTO.getProcessingType().stream().map(ObjectId::new).toList();
				MatchOperation processingTypesIds = Aggregation
						.match(Criteria.where(Constants.PROCESSING_TYPES_ID).in(objectIds));
				aggregationOperations.add(processingTypesIds);
				LookupOperation lookupProcessingIds = LookupOperation.newLookup()
						.from(MasterCollectionEnum.MASTER_PROCESSING_TYPE.name())
						.localField(Constants.PROCESSING_TYPES_ID).foreignField(Constants.ID)
						.as(Constants.PROCESSING_TYPES_DETAILS);
				aggregationOperations.add(lookupProcessingIds);
				UnwindOperation unwindProcessingTypeDetails = Aggregation.unwind(Constants.PROCESSING_TYPES_DETAILS);
				aggregationOperations.add(unwindProcessingTypeDetails);
			}

			if (filterDTO.getProtocol() != null && !filterDTO.getProtocol().isEmpty()) {
				List<ObjectId> objectIds = filterDTO.getProtocol().stream().map(ObjectId::new).toList();
				MatchOperation protocolsTypesIds = Aggregation
						.match(Criteria.where(Constants.PROTOCOL_ID).in(objectIds));
				aggregationOperations.add(protocolsTypesIds);
				LookupOperation lookupProtocolIds = LookupOperation.newLookup()
						.from(MasterCollectionEnum.MASTER_PROTOCOL.name()).localField(Constants.PROTOCOL_ID)
						.foreignField(Constants.ID).as(Constants.PROTOCOL_DETAILS);
				aggregationOperations.add(lookupProtocolIds);
				UnwindOperation unwindProctocolDetails = Aggregation.unwind(Constants.PROTOCOL_DETAILS);
				aggregationOperations.add(unwindProctocolDetails);
			}

			if (filterDTO.getType() != null && !filterDTO.getType().isEmpty()) {
				MatchOperation matchByDomain = Aggregation
						.match(Criteria.where(Constants.TYPE).in(filterDTO.getType().toLowerCase()));
				aggregationOperations.add(matchByDomain);
			}

			if (filterDTO.getSubDomain() != null && !filterDTO.getSubDomain().isEmpty()) {
				List<ObjectId> objectIds = filterDTO.getSubDomain().stream().map(ObjectId::new).toList();
				MatchOperation matchBySubDomainIds = Aggregation
						.match(Criteria.where(Constants.SUBDOMAIN_ID).in(objectIds));
				aggregationOperations.add(matchBySubDomainIds);
				LookupOperation lookupSubDomains = LookupOperation.newLookup()
						.from(MasterCollectionEnum.MASTER_SUBDOMAIN.name()).localField(Constants.SUBDOMAIN_ID)
						.foreignField(Constants.ID).as(Constants.SUBDOMAIN_DETAILS);
				aggregationOperations.add(lookupSubDomains);
				UnwindOperation unwindSubDomainDetails = Aggregation.unwind(Constants.SUBDOMAIN_DETAILS);
				aggregationOperations.add(unwindSubDomainDetails);
			}
		}

		GroupOperation groupOperation = Aggregation.group(Constants.ID).first(Aggregation.ROOT).as(Constants.DOCUMENT);
		aggregationOperations.add(groupOperation);

		ReplaceRootOperation replaceRootOperation = Aggregation.replaceRoot(Constants.DOCUMENT);
		aggregationOperations.add(replaceRootOperation);

		Sort sort = Sort.by(Sort.Order.desc(Constants.CREATED_DATE));
		aggregationOperations.add(Aggregation.sort(sort));

		int pageNumber = pageNo + 1;
		int pageSize = pageSizes;

		int skip = (pageNumber - 1) * pageSize;

		List<AggregationOperation> countAggregationOperations = new ArrayList<>(aggregationOperations);

		aggregationOperations.add(Aggregation.skip(skip));
		aggregationOperations.add(Aggregation.limit(pageSize));

		// sorting by adapter name

		Aggregation aggregation = Aggregation.newAggregation(aggregationOperations);
		List<TenantAdapterEntity> tenantAdapterList = mongoTemplate
				.aggregate(aggregation, TenantAdapterEntity.class, TenantAdapterEntity.class).getMappedResults();

		countAggregationOperations.add(Aggregation.count().as(Constants.TOTAL));
		Aggregation countAggregation = Aggregation.newAggregation(countAggregationOperations);
		// Fetch the count
		Document result = mongoTemplate.aggregate(countAggregation, TenantAdapterEntity.class, Document.class)
				.getUniqueMappedResult();
		Integer totalCount = result != null
				? (result.get(Constants.TOTAL) instanceof Integer ? (Integer) result.get(Constants.TOTAL)
						: Math.toIntExact((Long) result.get(Constants.TOTAL)))
				: 0;

		if (tenantAdapterList == null || tenantAdapterList.isEmpty()) {
			LinkedHashMap<String, Object> data = new LinkedHashMap<>();
			data.put(Constants.COUNT, 0);
			data.put(Constants.FILTER_DATA, List.of());

			return new ResponseDTO(true, data, null);
		}

		for (TenantAdapterEntity tennatAdapter : tenantAdapterList) {
			AdapterDTOs adapterDTOs = new AdapterDTOs();
			adapterDTOs.setAdapterId(tennatAdapter.getId());
			adapterDTOs.setOem(tennatAdapter.getOem());
			adapterDTOs.setAdapterName(tennatAdapter.getAdapterName());
			adapterDTOs.setCategory(tennatAdapter.getCategory().getCategoryName() != null
					? tennatAdapter.getCategory().getCategoryName()
					: "");

			adapterDTOs
					.setDomain(tennatAdapter.getDomain().getName() != null ? tennatAdapter.getDomain().getName() : "");

			if (tennatAdapter.getSubDomains() != null && !tennatAdapter.getSubDomains().isEmpty()) {
				List<String> subDomains = new ArrayList<>();
				if (tennatAdapter.getSubDomains() != null) {
					for (SubDomainEntity subDomainEntity : tennatAdapter.getSubDomains()) {
						subDomains.add(subDomainEntity.getSubDomainName());
					}
				}
				adapterDTOs.setSubDomains(subDomains);
			} else {
				adapterDTOs.setSubDomains(Arrays.asList());
			}

			if (tennatAdapter.getProcessingTypes() != null && !tennatAdapter.getProcessingTypes().isEmpty()) {
				List<String> processingType = new ArrayList<>();
				if (tennatAdapter.getProcessingTypes() != null) {
					for (ProcessingTypeEntity processingTypeEntity : tennatAdapter.getProcessingTypes()) {
						if (processingTypeEntity != null)
							processingType.add(processingTypeEntity.getProcessingName());
					}
				}
				adapterDTOs.setProcessingType(processingType);
			} else {
				adapterDTOs.setProcessingType(Arrays.asList());
			}

			if (tennatAdapter.getProtocols() != null && !tennatAdapter.getProtocols().isEmpty()) {
				List<String> proctcolList = new ArrayList<>();
				if (tennatAdapter.getProtocols() != null) {
					for (ProtocolEntity protocolEntity : tennatAdapter.getProtocols()) {
						if (protocolEntity != null)
							proctcolList.add(protocolEntity.getProtocolName());
					}
				}
				adapterDTOs.setProtocols(proctcolList);
			} else {
				adapterDTOs.setProtocols(Arrays.asList());
			}

			if (tennatAdapter.getTags() != null && !tennatAdapter.getTags().isEmpty()) {
				List<String> tagList = new ArrayList<>();
				if (tennatAdapter.getTags() != null) {
					for (TagEntity tagEntity : tennatAdapter.getTags()) {
						if (tagEntity != null)
							tagList.add(tagEntity.getTagName());
					}
				}
				adapterDTOs.setTags(tagList);
			} else {
				adapterDTOs.setTags(Arrays.asList());
			}

			adapterDTOs.setStatus(tennatAdapter.isStatus());
			adapterDTOs.setType(tennatAdapter.getType() != null ? tennatAdapter.getType() : "");
			adpterAdapterDTOs.add(adapterDTOs);
		}

		LinkedHashMap<String, Object> data = new LinkedHashMap<>();
		data.put(Constants.COUNT, totalCount);
		data.put(Constants.FILTER_DATA, adpterAdapterDTOs);

		return new ResponseDTO(true, data, null);
	}

	/**
	 * This method is used to delete adapter .
	 *
	 * @return
	 */
	public ResponseDTO deleteAdapter(String adapterId) {
		Map<String, String> response = new LinkedHashMap<>();

		Optional<TenantAdapterEntity> existingAdapterObj = adapterRepository.findById(adapterId);
		if (existingAdapterObj.isEmpty()) {

			throw new CatsCustomException(new IllegalArgumentException(AdapterServiceConstants.ADAPTER_DOES_NOT_EXIST),
					HttpStatus.NOT_FOUND.toString(), AdapterServiceConstants.DATA_DOES_NOT_EXIST);
		}
		adapterRepository.deleteById(adapterId);
		response.put(AdapterServiceConstants.MESSAGE, AdapterServiceConstants.ADAPTER_DELETE_SUCCESS_MESSAGE);
		response.put(AdapterServiceConstants.DESCRIPTION, AdapterServiceConstants.ADAPTER_DELETE_SUCCESS_DESCRIPTION);

		return new ResponseDTO(true, response, null);
	}

	/**
	 * This method returns list of all adapter icons.
	 */
	@Override
	public List<AdapterIconDTO> getAllAdapterIcons() {
		List<AdapterIconEntity> adapterIcons = adapterIconRepository.findAll();
		return adapterIcons.stream().map(icon -> mapper.map(icon, AdapterIconDTO.class)).toList();
	}

	/**
	 * This service is used to get all the data of adapter oem master data.
	 *
	 * @return ResponseDTO
	 */
	@Override
	public ResponseDTO getAdapterOEMs() {
		List<MasterDataDTO> response = new ArrayList<>();
		List<AdapterOemMaster> adapterOemMasterList = adapterOemMasterRepository.findAll();
		for (AdapterOemMaster adapterOemMaster : adapterOemMasterList) {
			response.add(mapper.map(adapterOemMaster, MasterDataDTO.class));
		}
		return new ResponseDTO(true, response, null);
	}

//	private List<DataClassificationDetailsDTO> mapToDataClassificationDTOList(
//			List<ClassificationEntity.ConfigurationDetails> detailsList) {
//		List<DataClassificationDetailsDTO> dtoList = new ArrayList<>();
//		for (ClassificationEntity.ConfigurationDetails detail : detailsList) {
//			DataClassificationDetailsDTO dto = new DataClassificationDetailsDTO();
//			if (detail.getHeaders() != null) {
//				List<DataClassificationHeaderDataDTO> headerDTOs = new ArrayList<>();
//				for (ClassificationEntity.HeaderData header : detail.getHeaders()) {
//					DataClassificationHeaderDataDTO headerDTO = new DataClassificationHeaderDataDTO();
//					headerDTO.setHeaderName(header.getHeaderName());
//					headerDTO.setHeaderDataType(header.getHeaderDataType());
//
//					// for UI-Suport
//					headerDTO.setActive(header.getActive());
//					headerDTO.setFieldName(header.getFieldName());
//					headerDTO.setIsSelected(header.getIsSelected());
//
//					headerDTOs.add(headerDTO);
//				}
//				dto.setHeaders(headerDTOs);
//				dto.setAdd_metric_cat(detail.getAdd_metric_cat());
//				dto.setAdd_group_cat(detail.getAdd_group_cat());
//				dto.setCatSearchStr(detail.getCatSearchStr());
//				dto.setGroupDropdown(detail.getGroupDropdown());
//				dto.setIs_category_exists(detail.getIs_category_exists());
//				dto.setIsSubmitted(detail.getIsSubmitted());
//				dto.setMetricDropdown(detail.getMetricDropdown());
//				dto.setMetrics_category(detail.getMetrics_category());
//				dto.setIs_group_exists(detail.getIs_group_exists());
//				dto.setShowCatDropdown(detail.getShowCatDropdown());
//				dto.setShowGroupDropdown(detail.getShowGroupDropdown());
//				dto.setShowTypeDropdown(detail.getShowTypeDropdown());
//				dto.setGroupSearchStr(detail.getGroupSearchStr());
//				dto.setTypeSearchStr(detail.getTypeSearchStr());
//				dto.setIsEdit(detail.getIsEdit());
//				dto.setShowDetails(detail.getShowDetails());
//				dto.setMetrics_type(detail.getMetrics_type());
//			}
//			if (detail.getQueryData() != null) {
//				List<DataClassificationQueryDataDTO> queryDTOs = new ArrayList<>();
//				for (ClassificationEntity.QueryData query : detail.getQueryData()) {
//					DataClassificationQueryDataDTO queryDTO = new DataClassificationQueryDataDTO();
//					queryDTO.setLogic(query.getLogic());
//					queryDTO.setHeader(query.getHeader());
//					queryDTO.setCondition(query.getCondition());
//					queryDTO.setKeywords(query.getKeywords());
//
//					// for UI-Suport
//					queryDTO.setShowSuggestion(query.getShowSuggestion());
//					queryDTO.setSuggestedKeywords(query.getSuggestedKeywords());
//					queryDTO.setUploadFile(query.getUploadFile());
//
//					queryDTOs.add(queryDTO);
//				}
//				dto.setQueryData(queryDTOs);
//			}
//
//			if (detail.getMetricesCategory() != null) {
//				List<MetricesCategoryDTO> metricsDTOs = new ArrayList<>();
//				for (ClassificationEntity.MetricCategory metric : detail.getMetricesCategory()) {
//					MetricesCategoryDTO metricDTO = new MetricesCategoryDTO();
//					metricDTO.setMetricCategoryName(metric.getMetricCategoryName());
//					metricDTO.setCustom(metric.getIsCustom() != null ? metric.getIsCustom() : false);
//
//					if (metric.getMetricType() != null) {
//						List<MetricTypeDTO> metricTypeDTOList = new ArrayList<>();
//						for (ClassificationEntity.MetricType mt : metric.getMetricType()) {
//							MetricTypeDTO mtDTO = new MetricTypeDTO();
//							mtDTO.setMetricTypeName(mt.getMetricTypeName());
//							mtDTO.setCustom(mt.getIsCustom() != null ? mt.getIsCustom() : false);
//							metricTypeDTOList.add(mtDTO);
//						}
//						metricDTO.setMetricTypes(metricTypeDTOList);
//					}
//					metricsDTOs.add(metricDTO);
//				}
//				dto.setMetricesCategory(metricsDTOs);
//			}
//			dto.setClassificationGroupBy(detail.getGroupBy());
//
//			dtoList.add(dto);
//		}
//		return dtoList;
//	}

	public Set<String> disableAdapterConnections(String adapterId) {
		List<SourceConnector> connectors = sourceConnectorRepo.findByAdapterId(adapterId);
		if (connectors.isEmpty())
			return Collections.emptySet();

		Set<String> liveConnectionIds = connectors.stream()
				.filter(connector -> ConnectionStatusEnum.LIVE.getValue().equals(connector.getConnectionMasterStatus()))
				.map(SourceConnector::getConnectionID).collect(Collectors.toSet());

		if (!liveConnectionIds.isEmpty()) {
			Set<String> connectionStream = adapterStreamServiceImpl.getStreamNamesFromConnectionIds(liveConnectionIds);
			adapterStreamServiceImpl.stopStreams(connectionStream);
		}

		connectors.forEach(
				connector -> connector.setConnectionMasterStatus(ConnectionStatusEnum.ADAPTER_DISABLE.getValue()));
		sourceConnectorRepo.saveAll(connectors);

		return liveConnectionIds;
	}

	/**
	 * These method is for get the single adapter based on selection
	 *
	 * @param adapterId
	 * @return
	 */
	@Override
	public ResponseDTO getAdapterById(String adapterId) {
		Optional<TenantAdapterEntity> optional = adapterRepository.findById(adapterId);

		if (optional.isPresent()) {
			TenantAdapterEntity entity = optional.get();
			AdapterDTO dto = new AdapterDTO();
			dto.setCustom(entity.isCustom());
			dto.setAdapterName(entity.getAdapterName());
			dto.setId(entity.getId());
			dto.setTenantId(entity.getTenantId());
			dto.setProductName(entity.getAdapterName());

			DomainDTO domainDTO = new DomainDTO();
			domainDTO.setId(entity.getDomain().getId());
			domainDTO.setName(entity.getDomain().getName());
			dto.setDomain(domainDTO);

			List<SubDomainDTO> subDomainDTOs = entity.getSubDomains().stream().map(sub -> {
				SubDomainDTO dto2 = new SubDomainDTO();
				dto2.setDomainId(sub.getDomainId());
				dto2.setSubDomainName(sub.getSubDomainName());
				dto2.setId(sub.getId());
				return dto2;
			}).toList();
			dto.setSubDomains(subDomainDTOs);

			if (entity.getTags() != null) {
				List<TagDTO> tagDTOs = entity.getTags().stream().map(tag -> new TagDTO(tag.getId(), tag.getTagName()))
						.toList();
				dto.setTags(tagDTOs);
			}

			dto.setType(entity.getType());

			List<ProcessingTypeDTO> processingTypeDTOs = entity.getProcessingTypes().stream().map(pt -> {
				ProcessingTypeDTO dto2 = new ProcessingTypeDTO();
				dto2.setId(pt.getId());
				dto2.setProcessingName(pt.getProcessingName());
				dto2.setImage(pt.getImage());
				return dto2;
			}).toList();
			dto.setProcessingTypes(processingTypeDTOs);

			List<ProtocolDTO> protocolDTOs = entity.getProtocols().stream().map(p -> {
				ProtocolDTO dto3 = new ProtocolDTO();
				dto3.setId(p.getId());
				dto3.setProtocolName(p.getProtocolName());
				dto3.setProcessingTypeId(p.getProcessingTypeId());
				return dto3;
			}).toList();
			dto.setProtocols(protocolDTOs);
			dto.setProtocolsInfo(entity.getProtocolInfo());

			CategoryDTO categoryDTO = new CategoryDTO();
			categoryDTO.setId(entity.getCategory().getId());
			categoryDTO.setCategoryName(entity.getCategory().getCategoryName());
			dto.setCategory(categoryDTO);

			dto.setStatus(entity.isStatus());
			dto.setIcon(entity.getIcon());
			dto.setOem(entity.getOem());
			return new ResponseDTO(true, dto, null);
		} else {
			throw new CatsCustomException(new IllegalArgumentException(AdapterServiceConstants.ADAPTER_DOES_NOT_EXIST),
					HttpStatus.NOT_FOUND.toString(), AdapterServiceConstants.DATA_DOES_NOT_EXIST);
		}
	}

	/**
	 * These method is to update the adapter
	 *
	 * @param responseDTO
	 * @return
	 */
	@Override
	public ResponseDTO updateAdapter(AdapterDTO responseDTO) {
		Optional<TenantAdapterEntity> adapterOptional = adapterRepository.findById(responseDTO.getId());

		if (adapterOptional.isPresent()) {
			TenantAdapterEntity adapterEntity = adapterOptional.get();
			adapterEntity.setCustom(responseDTO.isCustom());
			adapterEntity.setAdapterName(responseDTO.getAdapterName());
			adapterEntity.setOem(responseDTO.getOem());
			adapterEntity.setIcon(responseDTO.getIcon());
			adapterEntity.setStatus(responseDTO.isStatus());

			DomainEntity domain = new DomainEntity();
			domain.setId(responseDTO.getDomain().getId());
			domain.setName(responseDTO.getDomain().getName());
			adapterEntity.setDomain(domain);

			List<SubDomainEntity> subDomainEntities = new ArrayList<>();
			responseDTO.getSubDomains().forEach(data -> {
				SubDomainEntity subDomainEntity = new SubDomainEntity();
				subDomainEntity.setId(data.getId());
				subDomainEntity.setDomainId(data.getDomainId());
				subDomainEntity.setSubDomainName(data.getSubDomainName());
				subDomainEntities.add(subDomainEntity);
			});
			adapterEntity.setSubDomains(subDomainEntities);

			if (responseDTO.getTags() != null) {
				List<TagEntity> tagEntities = new ArrayList<>();
				responseDTO.getTags().forEach(data -> {
					TagEntity tagEntity = new TagEntity();
					tagEntity.setId(data.getId());
					tagEntity.setTagName(data.getTagName());
					tagEntities.add(tagEntity);
				});
				adapterEntity.setTags(tagEntities);
			}
			CategoryEntity category = new CategoryEntity();
			category.setId(responseDTO.getCategory().getId());
			category.setCategoryName(responseDTO.getCategory().getCategoryName());
			adapterEntity.setCategory(category);

			List<ProcessingTypeEntity> processingTypes = responseDTO.getProcessingTypes().stream().map(data -> {
				ProcessingTypeEntity entity = new ProcessingTypeEntity();
				entity.setId(data.getId());
				entity.setProcessingName(data.getProcessingName());
				entity.setImage(data.getImage());
				return entity;
			}).toList();
			adapterEntity.setProcessingTypes(processingTypes);

			List<ProtocolEntity> protocolEntities = responseDTO.getProtocols().stream().map(p -> {
				ProtocolEntity entity = new ProtocolEntity();
				entity.setId(p.getId());
				entity.setProtocolName(p.getProtocolName());
				entity.setProcessingTypeId(p.getProcessingTypeId());
				return entity;
			}).toList();
			adapterEntity.setProtocols(protocolEntities);
			adapterEntity.setProtocolInfo(responseDTO.getProtocolsInfo());
			adapterRepository.save(adapterEntity);
			Map<String, String> finalResponse = new HashMap<>();
			finalResponse.put(AdapterServiceConstants.MSG, AdapterServiceConstants.ADAPTER_UPDATED_MSG);
			finalResponse.put(AdapterServiceConstants.DESCRIPTION, AdapterServiceConstants.ADAPTER_UPDATED_DESCRIPTION);
			return new ResponseDTO(true, finalResponse, null);
		} else {
			throw new CatsCustomException(new IllegalArgumentException(AdapterServiceConstants.ADAPTER_DOES_NOT_EXIST),
					HttpStatus.NOT_FOUND.toString(), AdapterServiceConstants.DATA_DOES_NOT_EXIST);
		}
	}

	@Override
	public ResponseDTO getAdapterViewById(String adapterId) {
		Optional<TenantAdapterEntity> optional = adapterRepository.findById(adapterId);
		if (optional.isPresent()) {
			TenantAdapterEntity entity = optional.get();
			List<String> subDomains = entity.getSubDomains().stream().map(SubDomainEntity::getSubDomainName).toList();
			List<String> tags = entity.getTags() != null ? entity.getTags().stream().map(TagEntity::getTagName).toList()
					: List.of();
			List<String> processingTypes = entity.getProcessingTypes().stream()
					.map(ProcessingTypeEntity::getProcessingName).toList();
			List<String> protocols = entity.getProtocols().stream().map(ProtocolEntity::getProtocolName).toList();
			AdapterViewDTO dto = new AdapterViewDTO(entity.getAdapterName(),
					entity.getCategory() != null ? entity.getCategory().getCategoryName() : null,
					entity.getDomain() != null ? entity.getDomain().getName() : null, subDomains, entity.getOem(), tags,
					processingTypes, protocols, entity.getProtocolInfo());
			return new ResponseDTO(true, dto, null);
		} else {
			throw new CatsCustomException(new IllegalArgumentException(AdapterServiceConstants.ADAPTER_DOES_NOT_EXIST),
					HttpStatus.NOT_FOUND.toString(), AdapterServiceConstants.DATA_DOES_NOT_EXIST);
		}
	}

	@Override
	public ResponseDTO getAwsRegions() {
		List<AwsRegionEntity> regions = awsRegionRepository.findAll();
		List<AwsRegionDTO> response = regions.stream().map(icon -> mapper.map(icon, AwsRegionDTO.class)).toList();
		return new ResponseDTO(true, response, null);

	}

	@Override
	public ResponseDTO getLogStreams(String connectionId, String logGroup) {
		SourceConnector sourceConnector = connectorRepo.findByConnectionID(connectionId);

		List<Map<String, Object>> listFormFields = (List<Map<String, Object>>) sourceConnector.getFormFields();

		AwsCloudWatchConfig awsCloudConfig = convertIntoAwsConfig(listFormFields);
		DescribeLogStreamsResponse describestreams = null;
		try (CloudWatchLogsClient cloudwatchlogclient = snmpConnectionService.getAwsCloudWatchClient(awsCloudConfig)) {

			DescribeLogStreamsRequest request = DescribeLogStreamsRequest.builder().logGroupName(logGroup).build();

			describestreams = cloudwatchlogclient.describeLogStreams(request);
			List<String> streamNames = describestreams.logStreams().stream().map(LogStream::logStreamName).toList();

			return new ResponseDTO(true, streamNames, null);

		} catch (Exception ex) {
			throw new CatsCustomException(
					new IllegalArgumentException("Failed to fetch CloudWatch log streams: " + ex.getMessage()),
					HttpStatus.BAD_REQUEST.toString(), "cloudwatch.logstream.error");

		}
	}

	@Override
	public ResponseDTO getLogGroups(String connectionId) {
		SourceConnector sourceConnector = connectorRepo.findByConnectionID(connectionId);
		List<Map<String, Object>> listFormFields = (List<Map<String, Object>>) sourceConnector.getFormFields();
		AwsCloudWatchConfig awsCloudConfig = convertIntoAwsConfig(listFormFields);
		Map<Boolean, List<String>> logGroupNames = snmpConnectionService.testCloudWatchConnection(awsCloudConfig);
		if (logGroupNames.containsKey(false)) {
			throw new CatsCustomException(new IllegalArgumentException("Verify the details of Connection."),
					HttpStatus.BAD_REQUEST.toString(), "cloudwatch.loggroup.error");
		}
		return new ResponseDTO(true, logGroupNames.get(true), null);
	}

	private AwsCloudWatchConfig convertIntoAwsConfig(List<Map<String, Object>> listFormFields) {
		AwsCloudWatchConfig awsCloudConfig = new AwsCloudWatchConfig();
		for (Map<String, Object> field : listFormFields) {

			if (field.containsKey("credential_access_key")) {
				awsCloudConfig.setAccessKey((String) field.get("credential_access_key"));
			} else if (field.containsKey("credential_secret_key")) {
				awsCloudConfig.setSecretKey((String) field.get("credential_secret_key"));
			} else if (field.containsKey("aws_region")) {
				awsCloudConfig.setRegion((String) field.get("aws_region"));
			} else if (field.containsKey("cloudwatch_endpoint")) {
				awsCloudConfig.setCloudWatchEndpoint((String) field.get("cloudwatch_endpoint"));
			} else if (field.containsKey("role_arn")) {
				awsCloudConfig.setRoleArn((String) field.get("role_arn"));
			}
		}

		return awsCloudConfig;
	}

	/**
	 * This method is used to get the logs metrics for a connection.
	 * @param connectionName
	 * @return count of total logs, ingested logs and ingestion issues
	 */
	@Override
	public ResponseDTO getViewConnectionLogsMetrics(String connectionName) {

		String sourceKey = Constants.CONNECTION+":"+connectionName+":"+Constants.SOURCE;
		String sinkKey = Constants.CONNECTION+":"+connectionName+":"+Constants.SINK;

		String sourceJson = (String) redisTemplate.opsForValue().get(sourceKey);
		String sinkJson   = (String) redisTemplate.opsForValue().get(sinkKey);


		Map<String, String> source = sourceJson != null ? jsonToMap(sourceJson) : Collections.emptyMap();
		Map<String, String> sink = sinkJson != null ?jsonToMap(sinkJson) : Collections.emptyMap();


		long totalProcessedCount = getLong(source, Constants.TOTAL_PROCESSED_COUNT);
		long passCount           = getLong(sink,   Constants.PASS_COUNT);
		long dlqCount            = getLong(source, Constants.DLQ_COUNT) + getLong(sink, Constants.DLQ_COUNT);

		Map<String, Long> metrics = Map.of(
				Constants.TOTAL_LOGS_COUNT, totalProcessedCount,
				Constants.LOGS_INGESTED_COUNT,           passCount,
				Constants.INGESTION_ISSUES_COUNT,            dlqCount
		);

		return new ResponseDTO(true, metrics, null);
	}


	private Map<String, String> jsonToMap(String json) {
		if (json == null || json.isBlank()) {
			return Collections.emptyMap();
		}
		try {
			return objectMapper.readValue(
					json, new TypeReference<Map<String, String>>() {}
			);
		} catch (Exception e) {
			return Collections.emptyMap();
		}
	}


	private long getLong(Map<String, String> map, String key) {
		if (map == null) {
			return 0L;
		}

		String value = map.get(key);
		if (value == null || value.trim().isEmpty()) {
			return 0L;
		}

		try {
			return Long.parseLong(value.trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}
	
	@Override
	public ResponseDTO getEncryptionTypeDropDown() {
	    String[] encryptionTypes = {
	        "AES-128 (128-bit key)",
	        "AES-192 (192-bit key)",
	        "AES-256 (256-bit key)"
	    };
	    List<DropDownDataResponseDTO> encryption = getListWithUUID(encryptionTypes);
	    return new ResponseDTO(true, encryption, null);
	}
	
	@Override
	public ResponseDTO getSeparatorTypeDropDown() {
	    String[] separatorTypes = {",",";","\t","|",":","^","~"};

	    List<DropDownDataResponseDTO> separator = getListWithUUID(separatorTypes);

	    return new ResponseDTO(true, separator, null);
	}
	
	
	private List<DropDownDataResponseDTO> getListWithUUID(String[] types)
	{
		List<DropDownDataResponseDTO> dropDownDataDtos = new ArrayList<>();
		for (String type : types) {
	        DropDownDataResponseDTO dto = new DropDownDataResponseDTO();
	        dto.setId(UUIDUtils.generateId());
	        dto.setName(type);
	        dropDownDataDtos.add(dto);
	    }
		return dropDownDataDtos;
	}


}
