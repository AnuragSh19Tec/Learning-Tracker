package com.learningtracker.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.learningtracker.domain.Attempt;

public interface AttemptRepository extends JpaRepository<Attempt, UUID> {

	Optional<Attempt> findFirstByDailyTaskIdOrderBySubmittedAtDesc(UUID dailyTaskId);

	List<Attempt> findByDailyTaskIdOrderBySubmittedAtAsc(UUID dailyTaskId);
}
