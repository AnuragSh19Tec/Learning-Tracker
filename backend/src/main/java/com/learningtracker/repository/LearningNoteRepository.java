package com.learningtracker.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.learningtracker.domain.LearningNote;

public interface LearningNoteRepository extends JpaRepository<LearningNote, UUID> {

	Optional<LearningNote> findByDailyTaskId(UUID dailyTaskId);
}
