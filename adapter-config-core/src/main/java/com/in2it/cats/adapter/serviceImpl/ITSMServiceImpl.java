package com.in2it.cats.adapter.serviceImpl;

import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import com.in2it.cats.adapter.dto.WorkLogResponseDTO;
import lombok.RequiredArgsConstructor;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.xcontent.XContentType;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.RetentionPolicyDTO;
import com.in2it.cats.adapter.entity.Indices;
import com.in2it.cats.adapter.entity.IntegrationEntity;
import com.in2it.cats.adapter.entity.WarehouseIndexSetEntity;
import com.in2it.cats.adapter.enums.IndicesEnum;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.repo.IntegrationEntityRepository;
import com.in2it.cats.adapter.repo.WarehouseIndexSetRepository;
import com.in2it.cats.adapter.service.ITSMService;
import com.in2it.cats.adapter.util.ElasticIndexUtil;

@Service
@RequiredArgsConstructor
public class ITSMServiceImpl implements ITSMService {

    private final ObjectMapper objectMapper;

    private final ModelMapper modelMapper;

    private final RestHighLevelClient restHighLevelClient;

    private final WarehouseIndexSetRepository warehouseIndexSetRepository;

    private final IntegrationEntityRepository integrationEntityRepository;

    @Override
    public String saveInfo(Map<String, Object> map) {
   // try {
        IntegrationEntity integrationEntity = mapToIntegrationEntity(map);

        integrationEntityRepository.findByRef(integrationEntity.getRef())
                .ifPresent(integrationEntityRepository::delete);

        integrationEntityRepository.save(integrationEntity);
//        RetentionPolicyDTO retentionPolicyDTO = new RetentionPolicyDTO();
//        retentionPolicyDTO.setWarehouseIndex(true);
//    boolean indexResponse=ElasticIndexUtil.checkAndCreateIndex(IndicesEnum.ALERT_INFO.getValue(), IndicesEnum.ALERT_INFO.getValue(),retentionPolicyDTO);
//    Map<String,String> document=flattenJson(map);
//        IndexRequest request = new IndexRequest(IndicesEnum.ALERT_INFO.getValue())
//                .source(document, XContentType.JSON);
//        restHighLevelClient.index(request, RequestOptions.DEFAULT);
//        if(indexResponse){
//            WarehouseIndexSetEntity warehouseIndexSetEntity=populateWarehouseIndexSet(IndicesEnum.ALERT_INFO.getValue(),IndicesEnum.ALERT_INFO.getValue());
//            warehouseIndexSetRepository.save(warehouseIndexSetEntity);
//        }
//    } catch (Exception e) {
//        throw new CatsCustomException(new IllegalArgumentException(Constants.CONNECTION_FAILED_TO_CONNECT_ELASTIC),
//            HttpStatus.BAD_REQUEST.toString(), "fail.to.create.index");
//    }
        return "Information accepted.";
    }

    private List<WorkLogResponseDTO> extractAllLogs(String logData) {
        List<WorkLogResponseDTO> logs = new ArrayList<>();

        if (logData == null || logData.isBlank()) {
            return logs;
        }

        Matcher matcher = LOG_PATTERN.matcher(logData);

        while (matcher.find()) {
            WorkLogResponseDTO log = new WorkLogResponseDTO();
            log.setDateTime(matcher.group(1).trim());
            log.setUserName(matcher.group(2).trim());
            log.setWorklogEntry(matcher.group(3).trim());
            logs.add(log);
        }

        return logs;
    }

    private static final Pattern LOG_PATTERN = Pattern.compile(
            "={10,}\\s*(\\d{4}-\\d{2}-\\d{2}\\s\\d{2}:\\d{2}:\\d{2})\\s*:\\s*(.*?)\\s*\\(.*?\\)\\s*={10,}\\s*([\\s\\S]*?)(?=\\n={10,}|$)",
            Pattern.MULTILINE
    );

    @SuppressWarnings("unchecked")
    private IntegrationEntity mapToIntegrationEntity(Map<String, Object> payload) {
        IntegrationEntity entity = new IntegrationEntity();
        if (payload == null || payload.isEmpty()) {
            return entity;
        }
        entity.setName(getString(payload, "name"));
        entity.setVersion(getInteger(payload, "version"));
        entity.setPriority(getInteger(payload, "priority"));

        Object inputObj = payload.get("input");
        if (!(inputObj instanceof Map)) {
            return entity;
        }
        Map<String, Object> input = (Map<String, Object>) inputObj;
        entity.setSid(getString(input, "SID"));
        entity.setTicketId(getString(input, "ticket_id"));
        entity.setRef(getString(input, "ref"));
        entity.setTitle(getString(input, "title"));
        entity.setOrgId(getString(input, "org_id"));
        entity.setOrgName(getString(input, "org_name"));
        entity.setStatus(getString(input, "status"));
        entity.setDescription(getString(input, "description"));
        entity.setService(getString(input, "service"));
        entity.setServiceId(getString(input, "service_id"));
        entity.setSubservice(getString(input, "subservice"));
        entity.setSubserviceId(getString(input, "subservice_id"));
        entity.setCI(getString(input, "CI"));
        entity.setPublicLog( mapLogs(extractAllLogs(normalizeLog(input.get("public_log")))));
        entity.setPrivateLog( mapLogs(extractAllLogs(normalizeLog(input.get("private_log")))));
        return entity;
    }

    private List<IntegrationEntity.WorkLogData> mapLogs(List<WorkLogResponseDTO> dtos) {
        if (dtos == null || dtos.isEmpty()) {
            return Collections.emptyList();
        }
        return dtos.stream()
                .map(dto -> modelMapper.map(dto, IntegrationEntity.WorkLogData.class))
                .toList();
    }

    private String normalizeLog(Object logObj) {
        if (logObj == null) return null;
        if (logObj instanceof String) {
            return (String) logObj;
        }
        if (logObj instanceof List) {
            StringBuilder sb = new StringBuilder();
            for (Object obj : (List<?>) logObj) {
                if (obj != null) {
                    sb.append(obj.toString()).append("\n");
                }
            }
            return sb.toString();
        }

        return logObj.toString();
    }

    private String getString(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value != null ? String.valueOf(value) : null;
    }

    private Integer getInteger(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        if (value instanceof String) {
            try {
                return Integer.parseInt((String) value);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }




    private Map<String, String> flattenJson(Map json) throws Exception {
        JsonNode root = objectMapper.valueToTree(json);
        Map<String, String> result = new HashMap<>();
        flatten("", root, result);
        return result;
      }

      private void flatten(String prefix, JsonNode node, Map<String, String> out) {
        if (node.isObject()) {
            Iterator<Map.Entry<String, JsonNode>> fields = node.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> entry = fields.next();
                flatten(prefix + entry.getKey() + "_", entry.getValue(), out);
            }
        } else if (node.isArray()) {
            for (int i = 0; i < node.size(); i++) {
                flatten(prefix + i + "_", node.get(i), out);
            }
        } else {
            String key = prefix.endsWith("_") ? prefix.substring(0, prefix.length() - 1) : prefix;
            out.put(key, node.asText());
        }
    }

    private WarehouseIndexSetEntity populateWarehouseIndexSet(String indexName, String friendlyName) {
        WarehouseIndexSetEntity warehouseIndexSet = new WarehouseIndexSetEntity();
        Indices indices = new Indices();
        indices.setIndexName(indexName);
        indices.setAlias(friendlyName);
        warehouseIndexSet.setIndicesList(Arrays.asList(indices));
        populateWarehouseIndexSetFields(warehouseIndexSet);
        return warehouseIndexSet;
    }

    private void populateWarehouseIndexSetFields(WarehouseIndexSetEntity warehouseIndexSet) {
        warehouseIndexSet.setShards(Constants.SHARDS);
        warehouseIndexSet.setReplicas(Constants.REPLICAS);
        warehouseIndexSet.setRefresh_interval(Constants.REFRESH_INTERVAL);
        warehouseIndexSet.setMaxSegments(Constants.MAXSEGMENTS);
        warehouseIndexSet.setCreatedAt(LocalDateTime.now());
    }
}
