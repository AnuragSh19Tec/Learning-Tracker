package com.learningtracker.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.learningtracker.domain.Question;

public interface QuestionRepository extends JpaRepository<Question, UUID> {

	List<Question> findByDailyTaskIdOrderBySortOrderAsc(UUID dailyTaskId);

	void deleteByDailyTaskId(UUID dailyTaskId);
}
