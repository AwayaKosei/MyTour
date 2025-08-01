package com.example.app.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.app.domain.Tour;
import com.example.app.domain.TourGuide;
import com.example.app.mapper.TourGuideMapper;
import com.example.app.mapper.TourMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TourApiServiceImpl implements TourApiService {
	private final TourMapper tourMapper;
	private final TourGuideMapper tourGuideMapper; 
	
	
	@Override
	public List<Tour>getTours(Integer guideId,String keyword){
		if(guideId == null && (keyword == null || keyword.isBlank())) {
			return tourMapper.selectActive();
		} else if (guideId == null) {
			return tourMapper.selectActiveByKeyword(keyword);
		} else if (keyword == null||keyword.isBlank()) {
			return tourMapper.selectActiveByGuide(guideId);
		} else {
			return tourMapper.selectActiveByGuideAndKeyword(guideId,keyword);
		}
	}
	
	@Override
	public Tour getTourById(Integer id) {
		return tourMapper.selectActiveById(id);
	}
	
	@Override
	public List<TourGuide>getTourGuides(){
		return tourGuideMapper.selectAll();
	}
	
	

}
