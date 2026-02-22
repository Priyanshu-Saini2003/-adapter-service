package com.in2it.cats.adapter.serviceImpl;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import org.elasticsearch.action.admin.indices.alias.get.GetAliasesRequest;
import org.elasticsearch.action.admin.indices.delete.DeleteIndexRequest;
import org.elasticsearch.action.support.master.AcknowledgedResponse;
import org.elasticsearch.client.GetAliasesResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.service.CuratorService;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class CuratorServiceImpl implements CuratorService {


    private final RestHighLevelClient client;

    private final IndexCreationServiceImpl indexCreationService;





    @Override
    public void cleanupOldIndicesByAlias() {
        try {
            List<String> allFriendlyNames = indexCreationService.getAllFriendlyName();
            cleanupOldIndicesBatchParallel(allFriendlyNames, Constants.RETENTION_COUNT);
        } catch (Exception e) {
            log.error("Failed to cleanup old indices: "+ e);
        }
    }

    private void cleanupOldIndicesBatchParallel(List<String> aliases, int retainCount) {
        if (aliases == null || aliases.isEmpty()) {
            log.info("No aliases found for cleanup");
            return;
        }

        List<CompletableFuture<List<String>>> futures = aliases.stream()
                .map(alias -> CompletableFuture.supplyAsync(() -> {
                    try {
                        return getOldIndicesForAlias(alias, retainCount);
                    } catch (IOException e) {
                        log.warn("Failed to process alias: {}, error: {}", alias, e.getMessage());
                        return Collections.<String>emptyList();
                    }
                }))
                .toList();

        List<String> indicesToDelete = futures.stream()
                .map(CompletableFuture::join)
                .flatMap(List::stream)
                .toList();

        if (!indicesToDelete.isEmpty()) {
            deleteIndicesInBatch(indicesToDelete);
        }
    }

    private List<String> getOldIndicesForAlias(String alias, int retainCount) throws IOException {
        GetAliasesRequest request = new GetAliasesRequest(alias);
        GetAliasesResponse response = client.indices().getAlias(request, RequestOptions.DEFAULT);

        List<String> indices = response.getAliases().keySet().stream()
                .sorted() // assumes index names have rollover pattern like myindex-000001
                .toList();

        if (indices.size() <= retainCount) {
            log.debug("Alias {} has {} indices, retain count is {}, no cleanup needed",
                    alias, indices.size(), retainCount);
            return Collections.emptyList();
        }

        List<String> oldIndices = indices.subList(0, indices.size() - retainCount);
        log.info("Found {} old indices to delete for alias: {}", oldIndices.size(), alias);

        return oldIndices;
    }



    private void deleteIndicesInBatch(List<String> indicesToDelete) {

        // Delete in smaller batches to avoid overwhelming the cluster
        int batchSize = 10;
        List<List<String>> batches = partitionList(indicesToDelete, batchSize);

        for (int i = 0; i < batches.size(); i++) {
            List<String> batch = batches.get(i);
            try {
                DeleteIndexRequest deleteRequest = new DeleteIndexRequest(batch.toArray(new String[0]));
                AcknowledgedResponse deleteResponse = client.indices().delete(deleteRequest, RequestOptions.DEFAULT);

                if (deleteResponse.isAcknowledged()) {
                    log.info("Successfully deleted batch {}/{}: {} indices",
                            i + 1, batches.size(), batch.size());
                    batch.forEach(index -> log.info("Deleted old index: {}", index));
                } else {
                    log.warn("Batch deletion not acknowledged for indices: {}", batch);
                }

                // Small delay between batches to reduce cluster load
                if (i < batches.size() - 1) {
                    Thread.sleep(100);
                }

            } catch (IOException e) {
                log.error("Failed to delete batch of indices: {}", batch, e);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn("Cleanup operation interrupted");
                break;
            }
        }
    }

    private <T> List<List<T>> partitionList(List<T> list, int batchSize) {
        List<List<T>> batches = new ArrayList<>();
        for (int i = 0; i < list.size(); i += batchSize) {
            batches.add(list.subList(i, Math.min(i + batchSize, list.size())));
        }
        return batches;
    }

}
