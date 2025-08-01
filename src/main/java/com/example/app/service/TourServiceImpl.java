package com.example.app.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.app.domain.Tour;
import com.example.app.domain.TourGuide;
import com.example.app.mapper.TourMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TourServiceImpl implements TourService {

	private final TourMapper tourMapper;

	@Override
	public List<Tour> getTours(TourGuide guide) {
		return tourMapper.selectAllByGuide(guide.getId());
	}

	@Override
	public Tour getTourById(Integer tourId, TourGuide guide) {
		return tourMapper.selectByIdAndGuide(tourId, guide.getId());
	}

	@Override
	public void registerTour(Tour tour, TourGuide guide) {
		tour.setGuide(guide);
		tourMapper.insert(tour);
	}

	@Override
	public void editTour(Tour tour, TourGuide guide) {
		tour.setGuide(guide);
		tourMapper.update(tour);
	}

	@Override
	public void deleteTourById(Integer tourId, TourGuide guide) {
		Tour tour = new Tour();
		tour.setId(tourId);
		tour.setGuide(guide);
		tourMapper.delete(tour);
	}
	
}
