package com.in2it.cats.adapter.v2.creational;

import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.in2it.cats.adapter.repo.v2.ParsingRepository;
import com.in2it.cats.adapter.v2.entity.ParsingEntity;

@Component
@RequiredArgsConstructor
public class DataParserBuilder {

	private final ParsingRepository parsingRepository;

	ParsingEntity cloneBucket(ParsingEntity oldBuckets)
	{
		ParsingEntity newBucket = new ParsingEntity();
		BeanUtils.copyProperties(oldBuckets,newBucket);
		newBucket.setId(new ObjectId().toString());
		newBucket =parsingRepository.save(newBucket);
		return newBucket;
	}

	ParsingEntity updateBucket()
	{
		return null;
	}

	ParsingEntity createBucket()
	{
		return null;
	}
	
	
}
