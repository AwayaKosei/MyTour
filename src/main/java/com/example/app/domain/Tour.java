package com.example.app.domain;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Data;

@Data
public class Tour {

	private Integer id;
	
	@NotBlank
	@Size(max = 50)
	private String title;
	
	@Size(max = 50)
	private String area;
	
	@Size(max = 500)
	private String description;
	
	private String photo;
	private TourGuide guide;
	private Byte status;
	private LocalDateTime updatedAt;
	
	public boolean isActive() {
		return status == 1;
	}

}
