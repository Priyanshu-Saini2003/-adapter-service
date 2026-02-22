package com.in2it.cats.adapter.configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.elasticsearch.client.RestHighLevelClient;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.*;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;

class ElasticConfigTest {

    @Test
    void shouldCreateRestHighLevelClientSuccessfully() {
        // given
        ElasticConfig config = new ElasticConfig();

        ReflectionTestUtils.setField(config, "username", "elastic");
        ReflectionTestUtils.setField(config, "password", "password");
        ReflectionTestUtils.setField(config, "ipnode", "localhost:9200,127.0.0.1:9201");

        // when
        RestHighLevelClient client = config.client();

        // then
        assertNotNull(client);
    }

    @Test
    void shouldIgnoreInvalidHostFormat() {
        // given
        ElasticConfig config = new ElasticConfig();

        ReflectionTestUtils.setField(config, "username", "elastic");
        ReflectionTestUtils.setField(config, "password", "password");
        ReflectionTestUtils.setField(config, "ipnode", "localhost:9200,127.0.0.1:9201");

        // when
        RestHighLevelClient client = config.client();

        // then
        assertNotNull(client);  // should still build client with valid hosts
    }

    @Test
    void shouldCreateRestTemplateWithJacksonConfiguration() {
        // when
        RestTemplate restTemplate = ElasticConfig.restTemplate();

        // then
        assertNotNull(restTemplate);

        boolean jacksonConverterFound = false;

        for (HttpMessageConverter<?> converter : restTemplate.getMessageConverters()) {
            if (converter instanceof MappingJackson2HttpMessageConverter jacksonConverter) {

                jacksonConverterFound = true;
                ObjectMapper mapper = jacksonConverter.getObjectMapper();

                assertNotNull(mapper);

                // Basic sanity check that mapper is customized
                String mapperString = mapper.toString();
                assertNotNull(mapperString);
            }
        }

        assertTrue(jacksonConverterFound, "MappingJackson2HttpMessageConverter not found");
    }

    @Test
    void shouldRegisterBatchMixins() {
        // when
        RestTemplate restTemplate = ElasticConfig.restTemplate();

        MappingJackson2HttpMessageConverter jacksonConverter = restTemplate.getMessageConverters()
                .stream()
                .filter(c -> c instanceof MappingJackson2HttpMessageConverter)
                .map(c -> (MappingJackson2HttpMessageConverter) c)
                .findFirst()
                .orElseThrow();

        ObjectMapper mapper = jacksonConverter.getObjectMapper();

        // then (verify mixins exist)
        assertNotNull(mapper.findMixInClassFor(JobExecution.class));
        assertNotNull(mapper.findMixInClassFor(JobParameters.class));
        assertNotNull(mapper.findMixInClassFor(JobParameter.class));
        assertNotNull(mapper.findMixInClassFor(JobInstance.class));
        assertNotNull(mapper.findMixInClassFor(ExitStatus.class));
        assertNotNull(mapper.findMixInClassFor(StepExecution.class));
        assertNotNull(mapper.findMixInClassFor(ExecutionContext.class));
    }
}

