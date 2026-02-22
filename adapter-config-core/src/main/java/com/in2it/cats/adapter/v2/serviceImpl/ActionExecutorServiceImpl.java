package com.in2it.cats.adapter.v2.serviceImpl;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.in2it.cats.adapter.client.IProcessFeignClient;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.WorkflowRequestDTO;
import com.in2it.cats.adapter.entity.IntegrationEntity;
import com.in2it.cats.adapter.repo.IntegrationEntityRepository;
import com.in2it.cats.adapter.repo.v2.AlertDefinitionRepository;
import com.in2it.cats.adapter.v2.entity.AlertDefinitionEntity;
import lombok.RequiredArgsConstructor;
import org.elasticsearch.action.DocWriteResponse;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.action.update.UpdateRequest;
import org.elasticsearch.action.update.UpdateResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.index.query.TermQueryBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.adapter.client.AdaptorFeign;
import com.in2it.cats.adapter.constantData.ActionExecutorServiceConstants;
import com.in2it.cats.adapter.dto.OpenTicketRequestDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.enums.IndicesEnum;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.master.entity.IServeMapperEntity;
import com.in2it.cats.adapter.repo.v2.IServeMapperRepository;
import com.in2it.cats.adapter.repo.v2.IntegrationInfoRepository;
import com.in2it.cats.adapter.serviceImpl.TaskServiceImpl;
import com.in2it.cats.adapter.v2.entity.IntegrationInfoEntity;
import com.in2it.cats.adapter.v2.service.ActionExecuterService;

@Service
@RequiredArgsConstructor
public class ActionExecutorServiceImpl implements ActionExecuterService {


	private final AdaptorFeign adaptorFeign;

	private final ObjectMapper objectMapper;

	private final IServeMapperRepository iServeMapperRepository;

	private final IntegrationInfoRepository integrationInfoRepository;

	private final RestHighLevelClient restHighLevelClient;

	private final IProcessFeignClient iProcessFeignClient;

	private final AlertDefinitionRepository alertDefinitionRepository;

	private final IntegrationEntityRepository integrationEntityRepository;

	public static String extractRefFromMap(Map<String, Object> response) {

		Map<String, Object> objectsMap = (Map<String, Object>) response.get(ActionExecutorServiceConstants.OBJECTS);
		if (objectsMap == null || objectsMap.isEmpty()) {
			return null;
		}

		Map.Entry<String, Object> firstEntry = objectsMap.entrySet().iterator().next();
		Map<String, Object> incidentData = (Map<String, Object>) firstEntry.getValue();

		Map<String, Object> fieldsMap = (Map<String, Object>) incidentData.get(ActionExecutorServiceConstants.FIELDS);
		if (fieldsMap == null) {
			return null;
		}
		String ticketIdKey= (String) fieldsMap.get("id");
		return (String) fieldsMap.get(ActionExecutorServiceConstants.REFERENCE)+"###"+ticketIdKey;
	}

    public static String replaceCurlyBrackets(String input, Map<String, Object> replacements) {
        if (input == null || replacements == null || replacements.isEmpty()) {
            return input;
        }

        Pattern pattern = Pattern.compile("\\{(.*?)\\}");
        Matcher matcher = pattern.matcher(input);
        StringBuffer result = new StringBuffer();

        while (matcher.find()) {
            String key = matcher.group(1);
            String replacement = replacements.getOrDefault(key, matcher.group(0)).toString(); // keep {key} if not found
            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
        }

        matcher.appendTail(result);
        return result.toString();
    }

	@Override
	public ResponseDTO openTicket(OpenTicketRequestDTO openTicketRequestDTO) {

		String ticketInfo = null;

		try {
			SearchResponse alertSearchResponse = getAlertDetails(openTicketRequestDTO.getAlertId());
			Map<String, Object> alert = alertSearchResponse.getHits().getHits()[0].getSourceAsMap();
			if(alert.get(ActionExecutorServiceConstants.TICKET_ID) != null) throw new CatsCustomException(new IllegalArgumentException(ActionExecutorServiceConstants.TICKET_ALREADY_CREATED), HttpStatus.CONFLICT.toString(), ActionExecutorServiceConstants.TICKET_ALREADY_EXIST);

			IntegrationInfoEntity integrationInfo = integrationInfoRepository
					.findById(openTicketRequestDTO.getIntegrationTag().getId()).get();

			Map<String, String> collectHeaderMap = integrationInfo.getSchemaHeaderMappings().stream()
					.filter(Objects::nonNull)
					.flatMap((IntegrationInfoEntity.SchemaHeaderMapping schemaHeaderMapping) -> {
						List<IntegrationInfoEntity.HeaderIntegration> headerIntegrations = schemaHeaderMapping
								.getHeaderIntegrations();
						return headerIntegrations != null ? headerIntegrations.stream() : Stream.empty();
					}).filter(Objects::nonNull)
					.collect(Collectors.toMap(IntegrationInfoEntity.HeaderIntegration::getIntegratedHeader,
							IntegrationInfoEntity.HeaderIntegration::getSelectedHeader,
							(existing, replacement) -> existing // handles duplicate keys
					));

			List<IServeMapperEntity> iserveMapp = iServeMapperRepository.findAll();
			Map<String, Object> iserveMasterMap = objectMapper.convertValue(iserveMapp.get(0), Map.class);

			Map<String, String> customMapperMap = collectHeaderMap;

			String authorization =(String)iserveMasterMap.get(ActionExecutorServiceConstants.AUTHORIZATION) ;

			Map<String, Object> map = new HashMap<>();
			map.put(ActionExecutorServiceConstants.OPERATION, iserveMasterMap.get(ActionExecutorServiceConstants.OPERATION));
            map.put(ActionExecutorServiceConstants.COMMENT,  replaceCurlyBrackets(customMapperMap.get(ActionExecutorServiceConstants.COMMENT),alert));
			//map.put(ActionExecutorServiceConstants.COMMENT, alert.getOrDefault(customMapperMap.get(ActionExecutorServiceConstants.COMMENT),"NA"));
			map.put(ActionExecutorServiceConstants.CLASS, iserveMasterMap.get(ActionExecutorServiceConstants.CLASS_NAME));
			map.put(ActionExecutorServiceConstants.OUTPUT_FIELDS, iserveMasterMap.get(ActionExecutorServiceConstants.OUTPUT_FIELDS));

			Map<String, Object> fieldsMap = new HashMap<>();
			fieldsMap.put(ActionExecutorServiceConstants.ORG_ID, iserveMasterMap.get(ActionExecutorServiceConstants.ORG_ID));
			fieldsMap.put(ActionExecutorServiceConstants.CALLER_ID, iserveMasterMap.get(ActionExecutorServiceConstants.CALLER_ID));
			fieldsMap.put(ActionExecutorServiceConstants.ORIGIN, iserveMasterMap.get(ActionExecutorServiceConstants.ORIGIN));
			fieldsMap.put(ActionExecutorServiceConstants.TITLE, replaceCurlyBrackets(customMapperMap.get(ActionExecutorServiceConstants.TITLE),alert));
			fieldsMap.put(ActionExecutorServiceConstants.DESCRIPTION, replaceCurlyBrackets(customMapperMap.get(ActionExecutorServiceConstants.DESCRIPTION),alert));
			fieldsMap.put(ActionExecutorServiceConstants.AVAILABILITY,iserveMasterMap.get(ActionExecutorServiceConstants.AVAILABILITY));
			fieldsMap.put(ActionExecutorServiceConstants.VENDOR_REFERENCE_NUMBER,iserveMasterMap.get(ActionExecutorServiceConstants.VENDOR_REFERENCE_NUMBER));
			fieldsMap.put(ActionExecutorServiceConstants.SERVICE_ID, iserveMasterMap.get(ActionExecutorServiceConstants.SERVICE_ID));
			fieldsMap.put(ActionExecutorServiceConstants.SERVICE_SUBCATEGORY_ID, iserveMasterMap.get(ActionExecutorServiceConstants.SERVICE_SUBCATEGORY_ID));
			fieldsMap.put(ActionExecutorServiceConstants.GROUP,iserveMasterMap.get(ActionExecutorServiceConstants.GROUP));
			String version = (String) iserveMasterMap.get(ActionExecutorServiceConstants.VERSION);


			List<Map<String, Object>> list = new ArrayList<>();
			Map<String, Object> cisMap = new HashMap<>();
			cisMap.put(ActionExecutorServiceConstants.FUNCTIONAL_CI_ID, iserveMasterMap.get(ActionExecutorServiceConstants.FUNCTIONAL_CI_ID));
			list.add(cisMap);

			fieldsMap.put(ActionExecutorServiceConstants.FUNCTIONAL_CIS_LIST, list);

			map.put(ActionExecutorServiceConstants.FIELDS, fieldsMap);

			ObjectMapper mapper = new ObjectMapper();
			String jsonData = mapper.writeValueAsString(map);

			float f = Float.parseFloat(version);
			String cookie = iserveMasterMap.get(ActionExecutorServiceConstants.COOKIE).toString();
			Map<String, Object> response = adaptorFeign.createIncidentV2(authorization,cookie,f,jsonData);
			ticketInfo = extractRefFromMap(response);


			if(ticketInfo == null ) throw new CatsCustomException(new IllegalArgumentException(ActionExecutorServiceConstants.TICKET_CREATION_FAILED), HttpStatus.NOT_FOUND.toString(), ActionExecutorServiceConstants.DATA_DOSE_NOT_EXIST);

			alert.put(ActionExecutorServiceConstants.TICKET_ID, ticketInfo.split("###")[0]);
			alert.put(ActionExecutorServiceConstants.TICKET_ID_KEY, ticketInfo.split("###")[1]);

			updateAlert(alertSearchResponse, alert);

		} catch ( JsonProcessingException e) {
			e.printStackTrace();
		}

		return new ResponseDTO(true, Map.of(ActionExecutorServiceConstants.TICKET_ID,ticketInfo.split("###")[0],ActionExecutorServiceConstants.MESSAGE,ActionExecutorServiceConstants.TICKET_CREATED_SUCCESSFULLY), null);
	}

	private boolean updateAlert(SearchResponse alertSearchResponse, Map<String, Object> alert) {
		String index = alertSearchResponse.getHits().getHits()[0].getIndex();
		String id = alertSearchResponse.getHits().getHits()[0].getId();
		UpdateRequest updateRequest = new UpdateRequest(index, id).doc(alert);
		UpdateResponse updateResponse;
		try {
			updateResponse = restHighLevelClient.update(updateRequest, RequestOptions.DEFAULT);
			return (updateResponse.getResult() == DocWriteResponse.Result.UPDATED);
		} catch (Exception e) {
            throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "failure.update.index.document");
		}

	}

	public SearchResponse getAlertDetails(String alertId) {

		SearchRequest searchRequest = new SearchRequest(IndicesEnum.ALERTS.getValue());
		SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
		TermQueryBuilder termQuery = QueryBuilders.termQuery(ActionExecutorServiceConstants.ALERT_ID, alertId);
		searchSourceBuilder.query(termQuery);

		searchRequest.source(searchSourceBuilder);
		try {
			return restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
		} catch (IOException e) {
            throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "failure.update.index.document");
		}

	}

	@Override
	public ResponseDTO triggerWorkflowWithRunbookId(String alertId, String runbookId, String integrationId) {


		SearchResponse alertSearchResponse = getAlertDetails(alertId);

		Map<String, Object> alert = alertSearchResponse.getHits().getHits()[0].getSourceAsMap();
//		if(alert.get(ActionExecutorServiceConstants.WORKFLOW_ID) != null) throw new CatsCustomException(new IllegalArgumentException(ActionExecutorServiceConstants.WORKFLOW_TRIGGERED), HttpStatus.CONFLICT.toString(), "workflow.already.triggered");
		integrationId = integrationId.split("---")[1];
		IntegrationInfoEntity integrationInfo = integrationInfoRepository.findById(integrationId).orElseThrow(() -> new CatsCustomException(new IllegalArgumentException(ActionExecutorServiceConstants.INVALID_INTEGRATION_ID), HttpStatus.BAD_REQUEST.toString(), "data.does.not.exist"));
		if(!integrationInfo.isRunbook()) throw new CatsCustomException(new IllegalArgumentException("Not a runbook integration"), HttpStatus.BAD_REQUEST.toString(), "invalid.request.parameters");

		String schemaName = alert.get(ActionExecutorServiceConstants.SCHEMA_NAME) != null ? (String) alert.get(ActionExecutorServiceConstants.SCHEMA_NAME) : null;
		if(schemaName == null) throw new CatsCustomException(new IllegalArgumentException(ActionExecutorServiceConstants.SCHEMA_NAME_NOT_PRESENT), HttpStatus.BAD_REQUEST.toString(), "iterate.response.index");

		Map<String, String> collectHeaderMap = getSchemaIntegrationMapping(schemaName,integrationInfo.getSchemaHeaderMappings());

		IServeMapperEntity iServeMapper = iServeMapperRepository.findAll().stream().findFirst().orElseThrow(() -> new CatsCustomException(new IllegalArgumentException(ActionExecutorServiceConstants.INVALID_INTEGRATION_ID), HttpStatus.BAD_REQUEST.toString(), "data.does.not.exist"));
		String version = iServeMapper.getIprocess_version();
		int priority = iServeMapper.getIprocess_priority();

		WorkflowRequestDTO workflowRequestDTO =  new WorkflowRequestDTO();
		workflowRequestDTO.setName(integrationInfo.getApiInfo().getWorkflow());
		workflowRequestDTO.setPriority(priority);
		workflowRequestDTO.setVersion(version);
		 Map<String, String> inputMap = new HashMap<>();

	        if (collectHeaderMap != null && !collectHeaderMap.isEmpty()) {
	            collectHeaderMap.forEach((key, value) -> {
	                if (value != null) {
	                    String resolvedValue = replaceCurlyBrackets(value, alert);
	                    inputMap.put(key, resolvedValue);
	                }
	            });
	        }
	        inputMap.put("SID", alertId + "---" + integrationId);
	        workflowRequestDTO.setInput(inputMap);
		String ticketId = alert.get("ticketIdKey") == null ? "N/A" :(String) alert.get("ticketIdKey");
		ResponseEntity<String> iprocessResponse = iProcessFeignClient.triggerWorkflow(workflowRequestDTO, "isense", ticketId);
	    //IntegrationEntity integration =integrationEntityRepository.findByRef(ticketId).orElse(null);
		//ResponseEntity<String> iprocessResponse = iProcessFeignClient.triggerWorkflow(workflowRequestDTO, "isense", integration!=null?integration.getTicketId():ticketId);
		if (iprocessResponse.getStatusCode() != HttpStatus.OK) throw new CatsCustomException(new IllegalArgumentException("not able to proceed with iprocess"), HttpStatus.INTERNAL_SERVER_ERROR.toString(), "service.err.msg");

//		alert.put(ActionExecutorServiceConstants.WORKFLOW_ID, iprocessResponse.getBody());
		if(alert.get("incidentCount") != null) {
			int count = (int) alert.get("incidentCount");
			alert.put("incidentCount", count + 1);
		}
		updateAlert(alertSearchResponse, alert);

		return new ResponseDTO(true,iprocessResponse.getBody(), null);
	}

	private Map<String, String> getSchemaIntegrationMapping(String schemaName, List<IntegrationInfoEntity.SchemaHeaderMapping> schemaHeaderMappings){
		return schemaHeaderMappings.stream()
				.filter(schema -> schemaName.equals(schema.getSchemaName()))
				.findFirst()
				.map(schema -> schema.getHeaderIntegrations().stream()
						.filter(Objects::nonNull)
						.collect(Collectors.toMap(
								IntegrationInfoEntity.HeaderIntegration::getIntegratedHeader,
								IntegrationInfoEntity.HeaderIntegration::getSelectedHeader,
								(a, b) -> a
						)))
				.orElse(Collections.emptyMap());

	}

	@Override
	public ResponseDTO openTicketByAlertId(String alertId) {


		String ticketInfo = null;

		try {
			SearchResponse alertSearchResponse = getAlertDetails(alertId);
			Map<String, Object> alert = alertSearchResponse.getHits().getHits()[0].getSourceAsMap();
			if(alert.get(ActionExecutorServiceConstants.TICKET_ID) != null) throw new CatsCustomException(new IllegalArgumentException(ActionExecutorServiceConstants.TICKET_ALREADY_CREATED), HttpStatus.CONFLICT.toString(), ActionExecutorServiceConstants.TICKET_ALREADY_EXIST);

			String alertName = (String) alert.get("alertName");
			AlertDefinitionEntity alertDefinition = alertDefinitionRepository.findByAlertName(alertName).orElseThrow(() -> new CatsCustomException(new IllegalArgumentException("alert name in not valid"), HttpStatus.BAD_REQUEST.toString(), ActionExecutorServiceConstants.DATA_DOSE_NOT_EXIST));
			String integrationDataId = alertDefinition.getAlertActions().stream().filter(action -> "iServe".equalsIgnoreCase(action.getTool())).findFirst().orElseThrow(() -> new CatsCustomException(new IllegalArgumentException("Iserve integration is not available" ), HttpStatus.BAD_REQUEST.toString(), ActionExecutorServiceConstants.DATA_DOSE_NOT_EXIST))
					.getIntegrationDataId();

			IntegrationInfoEntity integrationInfo = integrationInfoRepository
					.findById(integrationDataId).get();


			Map<String, String> collectHeaderMap = integrationInfo.getSchemaHeaderMappings().stream()
					.filter(Objects::nonNull)
					.flatMap((IntegrationInfoEntity.SchemaHeaderMapping schemaHeaderMapping) -> {
						List<IntegrationInfoEntity.HeaderIntegration> headerIntegrations = schemaHeaderMapping
								.getHeaderIntegrations();
						return headerIntegrations != null ? headerIntegrations.stream() : Stream.empty();
					}).filter(Objects::nonNull)
					.collect(Collectors.toMap(IntegrationInfoEntity.HeaderIntegration::getIntegratedHeader,
							IntegrationInfoEntity.HeaderIntegration::getSelectedHeader,
							(existing, replacement) -> existing // handles duplicate keys
					));

			List<IServeMapperEntity> iserveMapp = iServeMapperRepository.findAll();
			Map<String, Object> iserveMasterMap = objectMapper.convertValue(iserveMapp.get(0), Map.class);

			Map<String, String> customMapperMap = collectHeaderMap;

			String authorization =(String)iserveMasterMap.get(ActionExecutorServiceConstants.AUTHORIZATION) ;

			Map<String, Object> map = new HashMap<>();
			map.put(ActionExecutorServiceConstants.OPERATION, iserveMasterMap.get(ActionExecutorServiceConstants.OPERATION));
			map.put(ActionExecutorServiceConstants.COMMENT,  replaceCurlyBrackets(customMapperMap.get(ActionExecutorServiceConstants.COMMENT),alert));
//			map.put(ActionExecutorServiceConstants.COMMENT, alert.getOrDefault(customMapperMap.get(ActionExecutorServiceConstants.COMMENT),"NA"));
			map.put(ActionExecutorServiceConstants.CLASS, iserveMasterMap.get(ActionExecutorServiceConstants.CLASS_NAME));
			map.put(ActionExecutorServiceConstants.OUTPUT_FIELDS, iserveMasterMap.get(ActionExecutorServiceConstants.OUTPUT_FIELDS));

			Map<String, Object> fieldsMap = new HashMap<>();
			fieldsMap.put(ActionExecutorServiceConstants.ORG_ID, iserveMasterMap.get(ActionExecutorServiceConstants.ORG_ID));
			fieldsMap.put(ActionExecutorServiceConstants.CALLER_ID, iserveMasterMap.get(ActionExecutorServiceConstants.CALLER_ID));
			fieldsMap.put(ActionExecutorServiceConstants.ORIGIN, iserveMasterMap.get(ActionExecutorServiceConstants.ORIGIN));
			fieldsMap.put(ActionExecutorServiceConstants.TITLE, replaceCurlyBrackets(customMapperMap.get(ActionExecutorServiceConstants.TITLE),alert));
			fieldsMap.put(ActionExecutorServiceConstants.DESCRIPTION, replaceCurlyBrackets(customMapperMap.get(ActionExecutorServiceConstants.DESCRIPTION),alert));
			fieldsMap.put(ActionExecutorServiceConstants.AVAILABILITY,iserveMasterMap.get(ActionExecutorServiceConstants.AVAILABILITY));
			fieldsMap.put(ActionExecutorServiceConstants.VENDOR_REFERENCE_NUMBER,iserveMasterMap.get(ActionExecutorServiceConstants.VENDOR_REFERENCE_NUMBER));
			fieldsMap.put(ActionExecutorServiceConstants.SERVICE_ID, alertDefinition.getAlertConfiguration().getServiceId());
			fieldsMap.put(ActionExecutorServiceConstants.SERVICE_SUBCATEGORY_ID, alertDefinition.getAlertConfiguration().getSubServiceId());
//			fieldsMap.put(ActionExecutorServiceConstants.SERVICE_ID, iserveMasterMap.get(ActionExecutorServiceConstants.SERVICE_ID));
//			fieldsMap.put(ActionExecutorServiceConstants.SERVICE_SUBCATEGORY_ID, iserveMasterMap.get(ActionExecutorServiceConstants.SERVICE_SUBCATEGORY_ID));
			fieldsMap.put(ActionExecutorServiceConstants.GROUP,iserveMasterMap.get(ActionExecutorServiceConstants.GROUP));
			String version = (String) iserveMasterMap.get(ActionExecutorServiceConstants.VERSION);


			List<Map<String, Object>> list = new ArrayList<>();
			Object functionalCiId = replaceCurlyBrackets(
					customMapperMap.get(ActionExecutorServiceConstants.FUNCTIONAL_CI_ID),
					alert
			);
			if (functionalCiId != null && !functionalCiId.toString().trim().isEmpty()) {
				Map<String, Object> cisMap = new HashMap<>();
				cisMap.put(ActionExecutorServiceConstants.FUNCTIONAL_CI_ID, functionalCiId);
				list.add(cisMap);
			}
			fieldsMap.put(ActionExecutorServiceConstants.FUNCTIONAL_CIS_LIST, list);

			map.put(ActionExecutorServiceConstants.FIELDS, fieldsMap);

			ObjectMapper mapper = new ObjectMapper();
			String jsonData = mapper.writeValueAsString(map);

			float f = Float.parseFloat(version);
			String cookie = iserveMasterMap.get(ActionExecutorServiceConstants.COOKIE).toString();
			Map<String, Object> response = adaptorFeign.createIncidentV2(authorization,cookie,f,jsonData);
			ticketInfo = extractRefFromMap(response);


			if(ticketInfo == null ) throw new CatsCustomException(new IllegalArgumentException(ActionExecutorServiceConstants.TICKET_CREATION_FAILED), HttpStatus.NOT_FOUND.toString(), ActionExecutorServiceConstants.DATA_DOSE_NOT_EXIST);
			if(alert.get("incidentCount") != null) {
				int count = (int) alert.get("incidentCount");
				alert.put("incidentCount", count + 1);
			}
			alert.put(ActionExecutorServiceConstants.TICKET_ID, ticketInfo.split("###")[0]);
			alert.put(ActionExecutorServiceConstants.TICKET_ID_KEY, ticketInfo.split("###")[1]);
			updateAlert(alertSearchResponse, alert);

		} catch ( JsonProcessingException e) {
			e.printStackTrace();
		}

		return new ResponseDTO(true, Map.of(ActionExecutorServiceConstants.TICKET_ID,ticketInfo.split("###")[0],ActionExecutorServiceConstants.MESSAGE,ActionExecutorServiceConstants.TICKET_CREATED_SUCCESSFULLY), null);
	}
}