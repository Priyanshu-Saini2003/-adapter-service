package com.in2it.cats.adapter.v2.serviceImpl;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.repo.v2.DomainSubdomainOemCategoryMappingRepository;
import com.in2it.cats.adapter.v2.service.AdapterServiceV2;
import com.in2it.cats.adapter.v2.util.DropDown;
import com.in2it.cats.adapter.v2.util.DropDownDTO;

@Service
@RequiredArgsConstructor
public class AdapterServiceImplV2 implements AdapterServiceV2 {

    private final DomainSubdomainOemCategoryMappingRepository domainSubdomainOemCategoryMappingRepository;

    /**
     * @return 
     */
    @Override
    public ResponseDTO getDomains() {
        List<String> dataList = domainSubdomainOemCategoryMappingRepository.findDistinctDomains();
        return new ResponseDTO(
                true,
                new DropDown().dropDownlist(dataList, obj -> new DropDownDTO<>(obj, obj)),
                null);
    }

    /**
     * @param domain
     * @return
     */
    @Override
    public ResponseDTO getSubDomains(String domain) {
        List<String> dataList = domainSubdomainOemCategoryMappingRepository.findDistinctSubDomainByDomain(domain);
        return new ResponseDTO(true, new DropDown().dropDownlist(dataList, obj->{
            return  new DropDownDTO<>(obj,obj);}), null);
    }

    /**
     * @param domain 
     * @param subDomain
     * @return
     */
    @Override
    public ResponseDTO getOEM(String domain, String subDomain) {
        List<String> dataList = domainSubdomainOemCategoryMappingRepository.findDistinctOemByDomainAndSubDomain(domain,subDomain);
        return new ResponseDTO(true, new DropDown().dropDownlist(dataList, obj->{
            return  new DropDownDTO<>(obj,obj);}), null);
    }

    /**
     * @param domain 
     * @param subDomain
     * @param oem
     * @return
     */
    @Override
    public ResponseDTO getLogCategory(String domain, String subDomain, String oem) {
        List<String> dataList = domainSubdomainOemCategoryMappingRepository.findDistinctLogCategory(domain,subDomain,oem);
        return new ResponseDTO(true, new DropDown().dropDownlist(dataList, obj->{
            return  new DropDownDTO<>(obj,obj);}), null);
    }
}
