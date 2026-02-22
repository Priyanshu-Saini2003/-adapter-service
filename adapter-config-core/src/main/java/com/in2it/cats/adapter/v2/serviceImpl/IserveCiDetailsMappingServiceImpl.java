package com.in2it.cats.adapter.v2.serviceImpl;

import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.master.entity.IserveCiDetailsMappingEntity;
import com.in2it.cats.adapter.repo.v2.IserveCiDetailsMappingRepository;
import com.in2it.cats.adapter.v2.service.IserveCiDetailsMappingService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class IserveCiDetailsMappingServiceImpl implements IserveCiDetailsMappingService {

    private final IserveCiDetailsMappingRepository iserveCiDetailsMappingRepository;

    private final MongoTemplate mongoTemplate;

    @Override
    public ResponseDTO getIserveCiDetailsByIndexName(String indexName) {
        Optional<IserveCiDetailsMappingEntity> iserveCiDetailsMappingEntity = iserveCiDetailsMappingRepository.findFirstBy();
        return new ResponseDTO(true, iserveCiDetailsMappingEntity.get().getCiMappingDetails().get(indexName), null);
    }

    @Override
    public ResponseDTO updateCiMappingDetails(String indexName, Map<String, Map<String,String>> ciMappingDetails) {
        Optional<IserveCiDetailsMappingEntity> optional = iserveCiDetailsMappingRepository.findFirstBy();
        if(optional.isEmpty()){
            throw new CatsCustomException(new IllegalArgumentException("IServe CI Details Mapping doesn't exist"), HttpStatus.NOT_FOUND.toString(), "ci.details.notfound");
        }
        Map<String,String> newDetails = ciMappingDetails.get(Constants.ISERVE_CI_DETAILS);

        if(newDetails == null){
            throw new CatsCustomException(new IllegalArgumentException("Expected key is not available"), HttpStatus.NOT_FOUND.toString(), "iserve.ci.details.notfound");
        }
        String path = Constants.CI_MAPPING_DETAILS+"." + indexName + "."+Constants.ISERVE_CI_DETAILS;

        Query query = new Query(Criteria.where(Constants.ID).is(optional.get().getId()));
        Update update = new Update().set(path, newDetails);
        mongoTemplate.updateFirst(query, update, IserveCiDetailsMappingEntity.class);

        return new ResponseDTO(true, "Updated Successfully", null);
    }


}
