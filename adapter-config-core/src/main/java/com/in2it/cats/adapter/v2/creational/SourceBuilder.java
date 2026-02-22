package com.in2it.cats.adapter.v2.creational;

import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.in2it.cats.adapter.entity.SourceConnectionEntity;
import com.in2it.cats.adapter.repo.SourceConnectorRepository;


@Service
@RequiredArgsConstructor
public class SourceBuilder {

	private final SourceConnectorRepository sourceConnectorRepository;

	SourceConnectionEntity cloneSource(SourceConnectionEntity oldSource) {
		SourceConnectionEntity newSource = new SourceConnectionEntity();
		BeanUtils.copyProperties(oldSource, newSource);
		newSource.setId(new ObjectId().toString());
		newSource = sourceConnectorRepository.save(newSource);
		return newSource;
	}


	SourceConnectionEntity updateSource(SourceConnectionEntity oldSourceConnection,String indexName,String connectionId, String pipelineId) {

		SourceConnectionEntity sourceConnection = sourceConnectorRepository.findById(oldSourceConnection.getId()).get();
		sourceConnection.setIndexName(indexName);
		sourceConnection.setConnectionId(connectionId);
		sourceConnection.setPipelineId(pipelineId);
		return  sourceConnectorRepository.save(sourceConnection);

	}

	SourceConnectionEntity createSource(String indexName,String connectionId, String pipelineId) {
		SourceConnectionEntity sourceConnection = new SourceConnectionEntity();
		sourceConnection.setIndexName(indexName);
		sourceConnection.setConnectionId(connectionId);
		sourceConnection.setPipelineId(pipelineId); // SourceConnectionEntity
		return sourceConnectorRepository.save(sourceConnection);
	}
}
