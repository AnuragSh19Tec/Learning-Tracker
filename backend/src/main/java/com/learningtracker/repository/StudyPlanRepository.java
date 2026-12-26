package com.learningtracker.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.learningtracker.domain.StudyPlan;

public interface StudyPlanRepository extends JpaRepository<StudyPlan, UUID> {

	Optional<StudyPlan> findByAimId(UUID aimId);
}
