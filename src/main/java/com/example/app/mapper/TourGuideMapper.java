package com.example.app.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.example.app.domain.TourGuide;

@Mapper
public interface TourGuideMapper {

	TourGuide selectByEmail(String email);
	
	//Web API用
	List<TourGuide> selectAll();
	
	
}
