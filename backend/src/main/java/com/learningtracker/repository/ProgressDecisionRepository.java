package com.learningtracker.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.learningtracker.domain.ProgressDecision;

public interface ProgressDecisionRepository extends JpaRepository<ProgressDecision, UUID> {

	Optional<ProgressDecision> findByDailyTaskId(UUID dailyTaskId);

	Optional<ProgressDecision> findFirstByAimIdOrderByCreatedAtDesc(UUID aimId);
}
