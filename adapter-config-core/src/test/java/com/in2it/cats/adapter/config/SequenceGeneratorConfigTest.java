package com.in2it.cats.adapter.config;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.entity.IndicesSequenceEntity;

@ExtendWith(MockitoExtension.class)
public class SequenceGeneratorConfigTest {

    @InjectMocks
    private SequenceGeneratorConfig sequenceGeneratorConfig;

    @Mock
    private MongoTemplate mongoTemplate;

    @Mock
    private IndicesSequenceEntity indicesSequenceEntity;

    private static final String SEQ_NAME = "testSeq";
    private static final String PREFIX = "PRFX-";
    private static final String SEQ_TYPE = Constants.ELASTIC_SEQUENCE;
    IndicesSequenceEntity indicesSequence;
    @BeforeEach
    public void setup() {
    	indicesSequence = new IndicesSequenceEntity();
    	indicesSequence.setSeq(100);

    }

    @Test
    public void testGenerateId_withSequence() {
    	when(mongoTemplate.findAndModify(any(Query.class), any(Update.class), any(FindAndModifyOptions.class), eq(IndicesSequenceEntity.class)))
      .thenReturn(indicesSequence);
    	String generatedId = sequenceGeneratorConfig.generateId(SEQ_TYPE, SEQ_NAME, PREFIX, true);

        assertNotNull(generatedId);
        assertTrue(generatedId.startsWith(PREFIX));  // Check that it starts with the correct prefix
    }

    @Test
    public void testGenerateId_withoutSequence() {
        String generatedId = sequenceGeneratorConfig.generateId(SEQ_TYPE, SEQ_NAME, PREFIX, false);

        assertNotNull(generatedId);
        assertEquals(24, generatedId.length());  // ObjectId is 24 characters long
    }

    @Test
    public void testGetNextSequence_withInvalidSequence() {
        when(mongoTemplate.findAndModify(any(Query.class), any(Update.class), any(FindAndModifyOptions.class), eq(IndicesSequenceEntity.class)))
                .thenReturn(null);

        assertThrows(RuntimeException.class, () -> {
            sequenceGeneratorConfig.generateId(SEQ_TYPE, SEQ_NAME, PREFIX, true);
        });
    }

}

