package com.learningtracker.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.learningtracker.domain.ProgressReport;

public interface ProgressReportRepository extends JpaRepository<ProgressReport, UUID> {

	Optional<ProgressReport> findByDailyTaskId(UUID dailyTaskId);

	Optional<ProgressReport> findFirstByAimIdOrderByCreatedAtDesc(UUID aimId);
}
