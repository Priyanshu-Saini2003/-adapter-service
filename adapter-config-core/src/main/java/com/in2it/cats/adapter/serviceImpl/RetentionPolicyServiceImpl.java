package com.in2it.cats.adapter.serviceImpl;

import java.util.List;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.RetentionPolicyRequestDTO;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.master.entity.DataLakeRetentionPolicyEntity;
import com.in2it.cats.adapter.repo.DataLakeRetentionPolicyRepository;
import com.in2it.cats.adapter.service.DataLakeService;
import com.in2it.cats.adapter.service.RetentionPolicyService;
@Service
@RequiredArgsConstructor
public class RetentionPolicyServiceImpl implements RetentionPolicyService {

    private final DataLakeService dataLakeService;

    private final DataLakeRetentionPolicyRepository dataLakeRetentionPolicyRepository;

    @Override
    public String createAndUpdateRetentionPolicy(RetentionPolicyRequestDTO retentionPolicyRequestDTO) {
//        DataLakeRetentionPolicyEntity existingPolicy = dataLakeRetentionPolicyRepository.findById(retentionPolicyRequestDTO.getRetentionPolicyId()).orElseThrow(() ->new CatsCustomException(new IllegalArgumentException("invalid retention id"), HttpStatus.BAD_REQUEST.toString(),"invalid.request"));
        DataLakeRetentionPolicyEntity existingPolicy = dataLakeRetentionPolicyRepository.findByIsActive(true).get();
        if(retentionPolicyRequestDTO.isUpdate() == true && existingPolicy.getRetentionSize()==retentionPolicyRequestDTO.getRetentionSize() && existingPolicy.getRetentionDays() == retentionPolicyRequestDTO.getRetentionDays() && existingPolicy.isArchivalEnable() == retentionPolicyRequestDTO.isArchivalEnable())
            return existingPolicy.getId();
        DataLakeRetentionPolicyEntity newPolicy = new DataLakeRetentionPolicyEntity();
        if(existingPolicy.getTotalDataLakeSize()==0){
            Map<String, Object> availableSpaceMap = dataLakeService.getAvailableSpace();
            String space = (String) availableSpaceMap.get(Constants.DATA_LAKE_TOTAL_AVAILABLE_SPACE);
            double dataLakeTotalSize = Double.valueOf(space.split(" ")[0]);
            newPolicy.setTotalDataLakeSize(dataLakeTotalSize);
            newPolicy.setAvailableSize(dataLakeTotalSize);
        }else{
            if(retentionPolicyRequestDTO.isUpdate()) newPolicy.setAvailableSize(existingPolicy.getAvailableSize());
            else newPolicy.setAvailableSize(existingPolicy.getAvailableSize()-retentionPolicyRequestDTO.getRetentionSize());
            newPolicy.setTotalDataLakeSize(existingPolicy.getTotalDataLakeSize());
        }
        if(retentionPolicyRequestDTO.getRetentionSize()>newPolicy.getAvailableSize()) throw new CatsCustomException(new IllegalArgumentException("Memory size exceeded."), HttpStatus.BAD_REQUEST.toString(),"memory.size.exceeded");

        newPolicy.setDataLakeId(existingPolicy.getDataLakeId());
        newPolicy.setRetentionDays(retentionPolicyRequestDTO.getRetentionDays());
        newPolicy.setRetentionSize(retentionPolicyRequestDTO.getRetentionSize());
        newPolicy.setActive(true);
        existingPolicy.setActive(false);
        newPolicy.setArchivalEnable(retentionPolicyRequestDTO.isArchivalEnable());

        List<DataLakeRetentionPolicyEntity> dataLakeRetentionPolicyEntities = dataLakeRetentionPolicyRepository.saveAll(List.of(existingPolicy, newPolicy));

        return dataLakeRetentionPolicyEntities.stream().filter(retentionPolicy -> retentionPolicy.isActive()).findFirst().get().getId();
    }
}
