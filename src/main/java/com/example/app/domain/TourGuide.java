package com.example.app.domain;

import jakarta.validation.constraints.NotBlank;

import lombok.Data;

@Data
public class TourGuide {

	private Integer id;
	private String name;
	
	@NotBlank
	private String email;
	
	@NotBlank
	private String password;
	
}
