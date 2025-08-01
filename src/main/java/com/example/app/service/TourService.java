package com.example.app.service;

import java.util.List;

import com.example.app.domain.Tour;
import com.example.app.domain.TourGuide;

public interface TourService {

	List<Tour> getTours(TourGuide guide);
	Tour getTourById(Integer tourId, TourGuide guide);
	void registerTour(Tour tour, TourGuide guide);
	void editTour(Tour tour, TourGuide guide);
	void deleteTourById(Integer tourId, TourGuide guide);

}
