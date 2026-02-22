package com.in2it.cats.adapter.serviceImpl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.WorkLogResponseDTO;
import com.in2it.cats.adapter.entity.IntegrationEntity;
import com.in2it.cats.adapter.entity.WarehouseIndexSetEntity;
import com.in2it.cats.adapter.enums.IndicesEnum;
import com.in2it.cats.adapter.repo.IntegrationEntityRepository;
import com.in2it.cats.adapter.repo.WarehouseIndexSetRepository;
import com.in2it.cats.adapter.util.ElasticIndexUtil;
import com.in2it.cats.adapter.exception.CatsCustomException;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.index.IndexResponse;
import org.elasticsearch.client.indices.CreateIndexResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ITSMServiceImplTest {
	
	@InjectMocks
	private ITSMServiceImpl itsmServiceImpl;
	
	@Mock
    private ObjectMapper objectMapper;
	@Mock
    private ModelMapper modelMapper;
    @Mock
    private RestHighLevelClient restHighLevelClient;
    @Mock
    private WarehouseIndexSetRepository warehouseIndexSetRepository;
    @Mock
    private IntegrationEntityRepository integrationEntityRepository;


    @Test
    void flattenJson_shouldFlattenNestedMap() throws Exception {
        ObjectMapper realMapper = new ObjectMapper();
        Field mapperField = ITSMServiceImpl.class.getDeclaredField("objectMapper");
        mapperField.setAccessible(true);
        mapperField.set(itsmServiceImpl, realMapper);

        Map<String, Object> nestedMap = new HashMap<>();
        Map<String, Object> inner = new HashMap<>();
        inner.put("innerKey", "innerValue");
        nestedMap.put("outer", inner);

        Method method = ITSMServiceImpl.class.getDeclaredMethod("flattenJson", Map.class);
        method.setAccessible(true);

        Map<String, String> flattened = (Map<String, String>) method.invoke(itsmServiceImpl, nestedMap);

        assertEquals("innerValue", flattened.get("outer_innerKey"));
    }


    @Test
    void flatten_shouldFlattenJsonNodeProperly() throws Exception {
        Map<String, String> out = new HashMap<>();
        Map<String, Object> map = new HashMap<>();
        map.put("key", "value");

        Method flattenMethod = ITSMServiceImpl.class.getDeclaredMethod("flatten", String.class, JsonNode.class, Map.class);
        flattenMethod.setAccessible(true);

        JsonNode node = new ObjectMapper().valueToTree(map);
        flattenMethod.invoke(itsmServiceImpl, "", node, out);

        assertEquals("value", out.get("key"));
    }

    @Test
    void populateWarehouseIndexSet_shouldReturnEntityWithFieldsPopulated() throws Exception {
        Method method = ITSMServiceImpl.class.getDeclaredMethod("populateWarehouseIndexSet", String.class, String.class);
        method.setAccessible(true);

        WarehouseIndexSetEntity entity = (WarehouseIndexSetEntity) method.invoke(itsmServiceImpl, "indexName", "friendlyName");

        assertNotNull(entity.getIndicesList());
        assertEquals(Constants.SHARDS, entity.getShards());
        assertEquals(Constants.REPLICAS, entity.getReplicas());
        assertEquals(Constants.REFRESH_INTERVAL, entity.getRefresh_interval());
        assertEquals(Constants.MAXSEGMENTS, entity.getMaxSegments());
        assertNotNull(entity.getCreatedAt());
    }

    @Test
    void populateWarehouseIndexSetFields_shouldPopulateFields() throws Exception {
        Method method = ITSMServiceImpl.class.getDeclaredMethod("populateWarehouseIndexSetFields", WarehouseIndexSetEntity.class);
        method.setAccessible(true);

        WarehouseIndexSetEntity entity = new WarehouseIndexSetEntity();
        method.invoke(itsmServiceImpl, entity);

        assertEquals(Constants.SHARDS, entity.getShards());
        assertEquals(Constants.REPLICAS, entity.getReplicas());
        assertEquals(Constants.REFRESH_INTERVAL, entity.getRefresh_interval());
        assertEquals(Constants.MAXSEGMENTS, entity.getMaxSegments());
        assertNotNull(entity.getCreatedAt());
    }
    
    @Test
    void flattenJson_shouldFlattenMapWithArrayAndPrimitive() throws Exception {
        ObjectMapper realMapper = new ObjectMapper();
        Field mapperField = ITSMServiceImpl.class.getDeclaredField("objectMapper");
        mapperField.setAccessible(true);
        mapperField.set(itsmServiceImpl, realMapper);

        Map<String, Object> input = new HashMap<>();
        input.put("primitive", "value");

        input.put("array", Arrays.asList("one", "two"));

        Method method = ITSMServiceImpl.class.getDeclaredMethod("flattenJson", Map.class);
        method.setAccessible(true);

        Map<String, String> flattened = (Map<String, String>) method.invoke(itsmServiceImpl, input);

        assertEquals("value", flattened.get("primitive"));

        assertEquals("one", flattened.get("array_0"));
        assertEquals("two", flattened.get("array_1"));
    }
    
    @Test
    void testSaveInfo_shouldReturnInformationAccepted() throws Exception {
        Map<String, Object> payload = new HashMap<>();
        Map<String, Object> input = new HashMap<>();
        input.put("ref", "ref123");
        input.put("public_log", "SampleLogMessage");
        payload.put("input", input);

        when(integrationEntityRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(integrationEntityRepository.findByRef(any())).thenReturn(Optional.empty());

        String result = itsmServiceImpl.saveInfo(payload);
        assertEquals("Information accepted.", result);
        verify(integrationEntityRepository, times(1)).save(any());
    }
    
    @Test
    void testMapToIntegrationEntity_withNullAndEmpty() throws Exception {
        Method method = ITSMServiceImpl.class.getDeclaredMethod("mapToIntegrationEntity", Map.class);
        method.setAccessible(true);

        IntegrationEntity e1 = (IntegrationEntity) method.invoke(itsmServiceImpl, (Map<String,Object>) null);
        assertNotNull(e1);

        IntegrationEntity e2 = (IntegrationEntity) method.invoke(itsmServiceImpl, new HashMap<>());
        assertNotNull(e2);
    }
    
    @Test
    void testMapLogs_shouldMapDTOToWorkLogData() throws Exception {
        Method method = ITSMServiceImpl.class.getDeclaredMethod("mapLogs", List.class);
        method.setAccessible(true);

        when(modelMapper.map(any(), eq(IntegrationEntity.WorkLogData.class)))
            .thenAnswer(invocation -> new IntegrationEntity.WorkLogData());

        WorkLogResponseDTO dto = new WorkLogResponseDTO("2026-01-27 12:00:00", "user", "log");
        List<?> result = (List<?>) method.invoke(itsmServiceImpl, List.of(dto));

        assertEquals(1, result.size());
    }



    @Test
    void testNormalizeLog_shouldHandleVariousTypes() throws Exception {
        Method method = ITSMServiceImpl.class.getDeclaredMethod("normalizeLog", Object.class);
        method.setAccessible(true);

        assertNull(method.invoke(itsmServiceImpl, new Object[]{null}));
        assertEquals("string", method.invoke(itsmServiceImpl, "string"));
        assertEquals("1\n2\n", method.invoke(itsmServiceImpl, List.of(1,2)));
        assertEquals("object", method.invoke(itsmServiceImpl, new Object() { public String toString() { return "object"; }}));
    }

    @Test
    void testGetStringAndInteger_shouldReturnExpected() throws Exception {
        var strMethod = ITSMServiceImpl.class.getDeclaredMethod("getString", Map.class, String.class);
        strMethod.setAccessible(true);
        var intMethod = ITSMServiceImpl.class.getDeclaredMethod("getInteger", Map.class, String.class);
        intMethod.setAccessible(true);

        Map<String,Object> map = new HashMap<>();
        map.put("str", "value");
        map.put("numStr", "123");
        map.put("numInt", 10);
        map.put("invalidNum", "abc");

        assertEquals("value", strMethod.invoke(itsmServiceImpl, map, "str"));
        assertEquals(123, intMethod.invoke(itsmServiceImpl, map, "numStr"));
        assertEquals(10, intMethod.invoke(itsmServiceImpl, map, "numInt"));
        assertNull(intMethod.invoke(itsmServiceImpl, map, "invalidNum"));
    }

    @Test
    void testFlattenJson_shouldFlattenNestedStructures() throws Exception {
        when(objectMapper.valueToTree(any()))
                .thenAnswer(inv -> new ObjectMapper().valueToTree(inv.getArgument(0)));

        Method flattenJson = ITSMServiceImpl.class.getDeclaredMethod("flattenJson", Map.class);
        flattenJson.setAccessible(true);

        Map<String,Object> map = new HashMap<>();
        map.put("outer", Map.of("inner", "val"));
        map.put("arr", List.of("one", "two"));

        Map<String,String> result =
                (Map<String,String>) flattenJson.invoke(itsmServiceImpl, map);

        assertEquals("val", result.get("outer_inner"));
        assertEquals("one", result.get("arr_0"));
        assertEquals("two", result.get("arr_1"));
    }


    @Test
    void testPopulateWarehouseIndexSet_shouldPopulateFields() throws Exception {
        Method method = ITSMServiceImpl.class.getDeclaredMethod("populateWarehouseIndexSet", String.class, String.class);
        method.setAccessible(true);

        WarehouseIndexSetEntity entity = (WarehouseIndexSetEntity) method.invoke(itsmServiceImpl, "index", "alias");
        assertEquals(Constants.SHARDS, entity.getShards());
        assertEquals(Constants.REPLICAS, entity.getReplicas());
        assertEquals(Constants.REFRESH_INTERVAL, entity.getRefresh_interval());
        assertEquals(Constants.MAXSEGMENTS, entity.getMaxSegments());
        assertNotNull(entity.getCreatedAt());
        assertEquals(1, entity.getIndicesList().size());
    }

    @Test
    void testPopulateWarehouseIndexSetFields_shouldSetFields() throws Exception {
        Method method = ITSMServiceImpl.class.getDeclaredMethod("populateWarehouseIndexSetFields", WarehouseIndexSetEntity.class);
        method.setAccessible(true);

        WarehouseIndexSetEntity entity = new WarehouseIndexSetEntity();
        method.invoke(itsmServiceImpl, entity);
        assertEquals(Constants.SHARDS, entity.getShards());
        assertEquals(Constants.REPLICAS, entity.getReplicas());
        assertEquals(Constants.REFRESH_INTERVAL, entity.getRefresh_interval());
        assertEquals(Constants.MAXSEGMENTS, entity.getMaxSegments());
        assertNotNull(entity.getCreatedAt());
    }


}
