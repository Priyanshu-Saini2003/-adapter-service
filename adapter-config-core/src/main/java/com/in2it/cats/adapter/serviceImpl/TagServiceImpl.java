package com.in2it.cats.adapter.serviceImpl;

import java.util.List;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.in2it.cats.adapter.dto.TagDTO;
import com.in2it.cats.adapter.master.entity.TagEntity;
import com.in2it.cats.adapter.repo.TagRepository;
import com.in2it.cats.adapter.service.TagService;

@Service
@RequiredArgsConstructor
public class TagServiceImpl implements TagService {


    private final TagRepository repository;

    private final ModelMapper mapper;

    /**
     * This method return list of all tags
     */
    @Override
    public List<TagDTO> getAllTags() {
        List<TagEntity> allTags = repository.findAll();
        return allTags.stream().map(tag -> mapper.map(tag, TagDTO.class)).toList();
    }

}
