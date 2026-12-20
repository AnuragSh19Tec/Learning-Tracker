package com.learningtracker.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.learningtracker.domain.DailyTask;

public interface DailyTaskRepository extends JpaRepository<DailyTask, UUID> {

	Optional<DailyTask> findFirstByAimIdOrderByTaskDateAsc(UUID aimId);
}
