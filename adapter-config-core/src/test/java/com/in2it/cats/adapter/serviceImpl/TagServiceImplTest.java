package com.in2it.cats.adapter.serviceImpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import com.in2it.cats.adapter.dto.TagDTO;
import com.in2it.cats.adapter.master.entity.TagEntity;
import com.in2it.cats.adapter.repo.TagRepository;


@ExtendWith(MockitoExtension.class)
public class TagServiceImplTest {
	
	@Mock
	private TagRepository repository;
	
	@Mock
	private ModelMapper mapper;
	
	@InjectMocks
	private TagServiceImpl tagServiceImpl;
	
	private TagDTO tagDTO;
	private TagEntity tag;
	
	@BeforeEach
    public void setUp() {
		tagDTO = new TagDTO("id", "test");
		
		tag = new TagEntity();
		tag.setId(tagDTO.getId());
		tag.setTagName(tagDTO.getTagName());
		
    }
	
	@Test
	void getAllTagsTest(){
		TagDTO tagDTO1 = new TagDTO("1", "test");
		TagDTO tagDTO2 = new TagDTO("2", "twst2");
		
		TagEntity tag1 = new TagEntity();
		tag1.setId(tagDTO1.getId());
		tag1.setTagName(tagDTO1.getTagName());
		
		TagEntity tag2 = new TagEntity();
		tag2.setId(tagDTO2.getId());
		tag2.setTagName(tagDTO2.getTagName());
		
		List<TagEntity> tags = new ArrayList<>();
		tags.addAll(Arrays.asList(tag,tag1,tag2));
		
		List<TagDTO> tagDTOs = new ArrayList<>();
		tagDTOs.addAll(Arrays.asList(tagDTO,tagDTO1,tagDTO2));
		
		when(repository.findAll()).thenReturn(tags);
		
		List<TagDTO> allTags = tagServiceImpl.getAllTags();
		
		assertNotNull(allTags);
		assertEquals(3, allTags.size());
		
	}

}
