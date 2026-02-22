package com.in2it.cats.adapter.service;

import java.util.List;
import java.util.Map;

import org.elasticsearch.search.builder.SearchSourceBuilder;

import com.in2it.cats.adapter.dto.ElasticDTO;

public interface ElasticSearchIndexService {
    public  Map<String, List<Map<String, Object>>> getLogIdInfo(String logId);
    Map<String,Object> search(ElasticDTO elasticDTO);

    SearchSourceBuilder stringToQueryConvertor(String queryInString);
}
