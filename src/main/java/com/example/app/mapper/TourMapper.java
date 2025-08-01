package com.example.app.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.app.domain.Tour;

@Mapper
public interface TourMapper {

	List<Tour> selectAllByGuide(Integer guideId);
	Tour selectByIdAndGuide(Integer id, Integer guideId);
	void insert(Tour tour);
	void update(Tour tour);
	void delete(Tour tour);
	
	//web API用
	List<Tour> selectActive();
	List<Tour> selectActiveByGuide(Integer guideID);
	List<Tour> selectActiveByKeyword(String keyword);
	List<Tour> selectActiveByGuideAndKeyword(
			@Param("guideID") Integer GuideID,
			@Param("keyword") String Keyword);
	Tour selectActiveById(Integer id);
	
}
