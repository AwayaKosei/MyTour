package com.example.app.service;

import java.util.List;

import com.example.app.domain.Tour;
import com.example.app.domain.TourGuide;

public interface TourApiService {
	
	List<Tour> getTours(Integer guideId, String keyword);
	Tour getTourById(Integer id);
	List<TourGuide> getTourGuides();

}
