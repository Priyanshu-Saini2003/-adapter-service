package com.in2it.cats.adapter.serviceImpl;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.elasticsearch.action.admin.indices.alias.get.GetAliasesRequest;
import org.elasticsearch.action.admin.indices.delete.DeleteIndexRequest;
import org.elasticsearch.action.support.master.AcknowledgedResponse;
import org.elasticsearch.client.GetAliasesResponse;
import org.elasticsearch.client.IndicesClient;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.cluster.metadata.AliasMetadata;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class CuratorServiceImplTest {
	
	@Mock
    private RestHighLevelClient client;

    @Mock
    private IndicesClient indicesClient;

    @Mock
    private IndexCreationServiceImpl indexCreationService;

    @InjectMocks
    private CuratorServiceImpl curatorServiceImpl;

    @BeforeEach
    void setup() {
        when(client.indices()).thenReturn(indicesClient);
        curatorServiceImpl = new CuratorServiceImpl(client, indexCreationService);
    }

    @Test
    void cleanupOldIndicesByAlias_shouldNotThrowOnException() {
        when(indexCreationService.getAllFriendlyName()).thenThrow(new RuntimeException("err"));

        assertDoesNotThrow(() -> curatorServiceImpl.cleanupOldIndicesByAlias());
    }

    @Test
    void cleanupOldIndicesByAlias_shouldInvokeCleanupParallel() throws Exception {
        when(indexCreationService.getAllFriendlyName()).thenReturn(List.of("alias1"));
        mockGetAliasResponse("alias1", List.of("index-01","index-02","index-03"));

        AcknowledgedResponse deleteResponse = mock(AcknowledgedResponse.class);
        when(deleteResponse.isAcknowledged()).thenReturn(true);

        when(indicesClient.delete(any(DeleteIndexRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(deleteResponse);

        curatorServiceImpl.cleanupOldIndicesByAlias();
    }


    @Test
    void getOldIndicesForAlias_shouldReturnOldIndices_reflection() throws Exception {
        mockGetAliasResponse("alias1", List.of("i-1", "i-2", "i-3", "i-4"));

        Method method = CuratorServiceImpl.class.getDeclaredMethod(
                "getOldIndicesForAlias", String.class, int.class);
        method.setAccessible(true);

        List<String> result = (List<String>) method.invoke(curatorServiceImpl, "alias1", 2);

        assertEquals(List.of("i-1", "i-2"), result);
    }

    @Test
    void getOldIndicesForAlias_shouldReturnEmpty_whenBelowRetention() throws Exception {
        mockGetAliasResponse("alias1", List.of("i-1", "i-2"));

        Method method = CuratorServiceImpl.class.getDeclaredMethod(
                "getOldIndicesForAlias", String.class, int.class);
        method.setAccessible(true);

        List<String> result = (List<String>) method.invoke(curatorServiceImpl, "alias1", 5);
        assertTrue(result.isEmpty());
    }

    @Test
    void partitionList_shouldSplitListCorrectly_reflection() throws Exception {
        Method method = CuratorServiceImpl.class.getDeclaredMethod(
                "partitionList", List.class, int.class);
        method.setAccessible(true);

        List<Integer> input = Arrays.asList(1, 2, 3, 4, 5);

        List<List<Integer>> result = (List<List<Integer>>) method.invoke(
                curatorServiceImpl, input, 2);

        assertEquals(3, result.size());
        assertEquals(List.of(1, 2), result.get(0));
        assertEquals(List.of(3, 4), result.get(1));
        assertEquals(List.of(5), result.get(2));
    }

    @Test
    void deleteIndicesInBatch_shouldExecuteBatches_reflection() throws Exception {
        AcknowledgedResponse ack = mock(AcknowledgedResponse.class);
        when(ack.isAcknowledged()).thenReturn(true);

        when(indicesClient.delete(any(DeleteIndexRequest.class), eq(RequestOptions.DEFAULT)))
                .thenReturn(ack);

        Method method = CuratorServiceImpl.class.getDeclaredMethod(
                "deleteIndicesInBatch", List.class);
        method.setAccessible(true);

        List<String> indices = Arrays.asList("i1", "i2", "i3");

        assertDoesNotThrow(() -> method.invoke(curatorServiceImpl, indices));

        verify(indicesClient, times(1))
                .delete(any(DeleteIndexRequest.class), eq(RequestOptions.DEFAULT));
    }

    @Test
    void deleteIndicesInBatch_shouldHandleIOException_reflection() throws Exception {
        when(indicesClient.delete(any(DeleteIndexRequest.class), eq(RequestOptions.DEFAULT)))
                .thenThrow(new IOException("Delete failed"));

        Method method = CuratorServiceImpl.class.getDeclaredMethod(
                "deleteIndicesInBatch", List.class);
        method.setAccessible(true);

        assertDoesNotThrow(() ->
                method.invoke(curatorServiceImpl, Arrays.asList("i1", "i2"))
        );
    }

    @Test
    void cleanupOldIndicesBatchParallel_shouldSkipEmptyAliases_reflection() throws Exception {
        Method method = CuratorServiceImpl.class.getDeclaredMethod(
                "cleanupOldIndicesBatchParallel", List.class, int.class);
        method.setAccessible(true);

        assertDoesNotThrow(() ->
                method.invoke(curatorServiceImpl, Collections.emptyList(), 2)
        );
    }

    @Test
    void cleanupOldIndicesBatchParallel_shouldProcessAliases_reflection() throws Exception {
        mockGetAliasResponse("alias1", List.of("i-1", "i-2", "i-3"));

        AcknowledgedResponse ack = mock(AcknowledgedResponse.class);
        when(ack.isAcknowledged()).thenReturn(true);
        when(indicesClient.delete(any(DeleteIndexRequest.class), eq(RequestOptions.DEFAULT)))
                .thenReturn(ack);

        Method method = CuratorServiceImpl.class.getDeclaredMethod(
                "cleanupOldIndicesBatchParallel", List.class, int.class);
        method.setAccessible(true);

        assertDoesNotThrow(() ->
                method.invoke(curatorServiceImpl, List.of("alias1"), 1)
        );
    }

    private void mockGetAliasResponse(String alias, List<String> indices) throws IOException {

        Map<String, Set<AliasMetadata>> aliasMap = new HashMap<>();

        for (String index : indices) {
            aliasMap.put(index, Collections.emptySet()); // empty alias metadata
        }

        GetAliasesResponse response = mock(GetAliasesResponse.class);
        when(response.getAliases()).thenReturn(aliasMap);

        when(indicesClient.getAlias(any(GetAliasesRequest.class), eq(RequestOptions.DEFAULT)))
                .thenReturn(response);
    }


}
