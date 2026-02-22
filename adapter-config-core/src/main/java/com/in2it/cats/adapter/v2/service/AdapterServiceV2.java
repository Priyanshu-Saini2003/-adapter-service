package com.in2it.cats.adapter.v2.service;

import com.in2it.cats.adapter.dto.ResponseDTO;

public interface AdapterServiceV2 {

    public ResponseDTO getDomains();
    public ResponseDTO getSubDomains(String domainId);
    public ResponseDTO getOEM(String domain,String subDomain);
    public ResponseDTO getLogCategory(String domain,String subDomain,String oem);
}
