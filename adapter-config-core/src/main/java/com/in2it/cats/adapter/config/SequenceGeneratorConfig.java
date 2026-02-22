package com.in2it.cats.adapter.config;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.entity.IndicesSequenceEntity;


@Component
public class SequenceGeneratorConfig {

    @Autowired
    MongoTemplate mongoTemplate;

    /**
     * These method is for Autoincrement the case room id
     *
     * @param seqName
     * @return
     */
    private String getNextSequence(String seqType, String seqName, String prefix) {
        Query query = new Query(Criteria.where(Constants.SEQUENCE_ID).is(seqType+"_"+seqName));
        Update update = new Update().inc(Constants.SEQUENCE_SEQ, 1);

        if (seqType.equals(Constants.ELASTIC_SEQUENCE)) {
            IndicesSequenceEntity seq = mongoTemplate.findAndModify(query, update, new FindAndModifyOptions().returnNew(true).upsert(true), IndicesSequenceEntity.class);
            if (seq != null) {
                return String.format(prefix + Constants.SEQUENCE_LIMIT, seq.getSeq());
            }
        }

        throw new RuntimeException("Unable to retrieve sequence number");
    }

    /**
     * These method is used to generate default mongo id
     *
     * @param seqName
     * @param useSequence
     * @return
     */
    public String generateId(String seqType, String seqName, String prefix, boolean useSequence) {
        if (useSequence) {
            return getNextSequence(seqType, seqName, prefix);
        } else {
            return new ObjectId().toString();
        }
    }
}
