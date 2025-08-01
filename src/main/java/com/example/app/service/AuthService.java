package com.example.app.service;

import com.example.app.domain.TourGuide;

public interface AuthService {

	TourGuide getAuthenticatedTourGuide(String email, String password);
	
}
