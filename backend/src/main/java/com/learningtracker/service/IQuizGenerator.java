package com.learningtracker.service;

import java.util.List;

import com.learningtracker.domain.Aim;
import com.learningtracker.domain.DailyTask;

public interface IQuizGenerator {

	List<GeneratedQuestion> generate(Aim aim, DailyTask task);
}
