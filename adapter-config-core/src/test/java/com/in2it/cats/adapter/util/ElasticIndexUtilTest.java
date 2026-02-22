package com.in2it.cats.adapter.util;

import com.in2it.cats.adapter.dto.RetentionPolicyDTO;
import org.elasticsearch.action.admin.indices.alias.get.GetAliasesRequest;
import org.elasticsearch.action.admin.indices.create.CreateIndexRequest;
import org.elasticsearch.action.admin.indices.create.CreateIndexResponse;
import org.elasticsearch.client.*;
import org.elasticsearch.client.IndicesClient;
import org.elasticsearch.client.indices.GetIndexRequest;
import org.elasticsearch.rest.RestStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.io.IOException;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ElasticIndexUtilTest {

    @Mock
    RestHighLevelClient mockClient;

    @Mock
    IndicesClient mockIndicesClient;

    @Mock
    RestClient mockLowLevelClient;

    @InjectMocks
    ElasticIndexUtil util;

    @BeforeEach
    void setup() throws Exception {
        MockitoAnnotations.openMocks(this);

        when(mockClient.indices()).thenReturn(mockIndicesClient);
        when(mockClient.getLowLevelClient()).thenReturn(mockLowLevelClient);

        // Set static fields via reflection
        java.lang.reflect.Field f1 = ElasticIndexUtil.class.getDeclaredField("primaryShardsCount");
        f1.setAccessible(true); f1.set(null, 3);
        java.lang.reflect.Field f2 = ElasticIndexUtil.class.getDeclaredField("secondaryShardsCount");
        f2.setAccessible(true); f2.set(null, 2);
        java.lang.reflect.Field f3 = ElasticIndexUtil.class.getDeclaredField("maxSegmentsWithUnit");
        f3.setAccessible(true); f3.set(null, "1gb");
        java.lang.reflect.Field f4 = ElasticIndexUtil.class.getDeclaredField("maxSizeWithUnit");
        f4.setAccessible(true); f4.set(null, "10gb");
    }

    @Test
    void testCheckAndCreateIndex_aliasExists() throws Exception {
        RetentionPolicyDTO dto = mock(RetentionPolicyDTO.class);
        when(dto.isWarehouseIndex()).thenReturn(true);
        when(mockIndicesClient.existsAlias(any(GetAliasesRequest.class), any(RequestOptions.class)))
                .thenReturn(true);

        boolean result = ElasticIndexUtil.checkAndCreateIndex("test-index", "alias", dto);
        assertFalse(result);
    }

    //@Test
    void testCheckAndCreateIndex_createIndexSuccess() throws Exception {
        RetentionPolicyDTO dto = mock(RetentionPolicyDTO.class);
        when(dto.isWarehouseIndex()).thenReturn(true);
        when(mockIndicesClient.existsAlias(any(GetAliasesRequest.class), any(RequestOptions.class)))
                .thenReturn(false);

        CreateIndexResponse mockResponse = mock(CreateIndexResponse.class);
        when(mockResponse.isAcknowledged()).thenReturn(true);
        when(mockIndicesClient.create(any(CreateIndexRequest.class), any(RequestOptions.class)))
                .thenReturn(mockResponse);

        boolean result = ElasticIndexUtil.checkAndCreateIndex("test-index", "alias", dto);
        assertTrue(result);
    }

    @Test
    void testCustomIndexCreation_indexExists() throws Exception {
        when(mockIndicesClient.exists(any(GetIndexRequest.class), any(RequestOptions.class)))
                .thenReturn(true);

        boolean result = ElasticIndexUtil.customIndexCreation("test-index");
        assertFalse(result);
    }

    //@Test
    void testCustomIndexCreation_createSuccess() throws Exception {
        when(mockIndicesClient.exists(any(GetIndexRequest.class), any(RequestOptions.class)))
                .thenReturn(false);

        CreateIndexResponse mockResponse = mock(CreateIndexResponse.class);
        when(mockResponse.isAcknowledged()).thenReturn(true);
        when(mockIndicesClient.create(any(CreateIndexRequest.class), any(RequestOptions.class)))
                .thenReturn(mockResponse);

        boolean result = ElasticIndexUtil.customIndexCreation("test-index");
        assertTrue(result);
    }

   // @Test
    void testDeleteIndex_success() throws Exception {
        doNothing().when(mockIndicesClient).delete(any(), any());
        boolean result = ElasticIndexUtil.deleteIndex("index1");
        assertTrue(result);
    }

    @Test
    void testDeleteIndex_notFound() throws Exception {
        doThrow(new org.elasticsearch.ElasticsearchStatusException("not found", RestStatus.NOT_FOUND))
                .when(mockIndicesClient).delete(any(), any());
        boolean result = ElasticIndexUtil.deleteIndex("index1");
        assertFalse(result);
    }

   // @Test
    void testCheckElasticStatus_true() throws Exception {
        when(mockClient.info(any(RequestOptions.class))).thenReturn(mockClient.info(RequestOptions.DEFAULT));
        assertTrue(ElasticIndexUtil.checkElasticStatus());
    }

    @Test
    void testCheckElasticStatus_false() throws Exception {
        when(mockClient.info(any(RequestOptions.class))).thenThrow(new IOException());
        assertFalse(ElasticIndexUtil.checkElasticStatus());
    }

    @Test
    void testGetTimeAgo() {
        String timestamp = "2025-01-28T12:00:00Z";
        String result = ElasticIndexUtil.getTimeAgo(timestamp, java.time.ZoneId.of("UTC"));
        assertNotNull(result);
    }

    @Test
    void testBytesToGB() {
        String gb = ElasticIndexUtil.bytesToGB(1073741824L); // 1GB
        assertEquals("1.0000 GB", gb);
    }

    @Test
    void testGetVendorModelVersionsScript() {
        assertNotNull(ElasticIndexUtil.getVendorModelVersionsScript());
    }
}

