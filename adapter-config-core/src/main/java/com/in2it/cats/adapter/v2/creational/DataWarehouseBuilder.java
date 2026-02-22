package com.in2it.cats.adapter.v2.creational;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.in2it.cats.adapter.entity.WarehouseIndexSetEntity;
import com.in2it.cats.adapter.repo.WarehouseIndexSetRepository;


@Component
@RequiredArgsConstructor
public class DataWarehouseBuilder {

	private final WarehouseIndexSetRepository warehouseIndexSetRepository;

	WarehouseIndexSetEntity cloneWarehouse(WarehouseIndexSetEntity oldWarehouse)
	{
		WarehouseIndexSetEntity newWarehouseIndexSet = new WarehouseIndexSetEntity();
		BeanUtils.copyProperties(oldWarehouse,newWarehouseIndexSet);
		newWarehouseIndexSet  =warehouseIndexSetRepository.save(newWarehouseIndexSet);
		return newWarehouseIndexSet;
	}

	WarehouseIndexSetEntity updateWarehouse()
	{
		return null;
	}

	WarehouseIndexSetEntity createWarehouse()
	{
		return null;
	}
}
