package com.in2it.cats.adapter.repo;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.in2it.cats.adapter.master.entity.DataParserMaster;

@Repository
public interface DataParserMasterRepository extends MongoRepository<DataParserMaster, String>{

	public List<DataParserMaster> findByChunkTypeAndOem(String chunkType, String oem);
}
