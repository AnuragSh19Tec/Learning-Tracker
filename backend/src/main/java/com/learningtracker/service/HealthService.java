package com.learningtracker.service;

import com.learningtracker.api.HealthResponse;
import org.springframework.stereotype.Service;

@Service
public class HealthService {

	public HealthResponse current() {
		return new HealthResponse("learning-tracker-backend", "UP", "9");
	}
}
