package com.in2it.cats.adapter.service;

import com.in2it.cats.adapter.dto.ResponseDTO;

public interface ITSMiServeService {

	ResponseDTO getIserveSubServiceDropDown(String serviceId);

	ResponseDTO getIServeServicesName();

}
