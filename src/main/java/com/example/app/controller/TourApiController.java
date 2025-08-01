package com.example.app.controller;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.app.domain.Tour;
import com.example.app.domain.TourGuide;
import com.example.app.service.TourApiService;

import lombok.RequiredArgsConstructor;

	@RestController
	@RequestMapping("/api")
	@CrossOrigin(origins = "http://localhost:3000")
	@RequiredArgsConstructor
public class TourApiController {
	
	private final TourApiService apiService;
	
	@GetMapping("/tours")
	public List<Tour> tourList(
			@RequestParam(required = false) Integer guideId,
			@RequestParam(required = false) String keyword){
		return apiService.getTours(guideId, keyword);
	}
	
	@GetMapping("/tours/{id}")
	public Tour tourById(@PathVariable Integer id) {
		return apiService.getTourById(id);
	}
	
	@GetMapping("/tour-guides")
	public List<TourGuide>tourGuideList(){
		return apiService.getTourGuides();
	}
	


}
