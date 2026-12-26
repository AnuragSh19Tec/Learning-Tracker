package com.learningtracker.service;

import java.util.List;

import com.learningtracker.domain.Aim;

public interface IPlanGenerator {

	List<GeneratedTopic> generate(Aim aim);
}
