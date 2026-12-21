package com.learningtracker.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.learningtracker.domain.Attempt;

public interface AttemptRepository extends JpaRepository<Attempt, UUID> {

	Optional<Attempt> findByDailyTaskId(UUID dailyTaskId);
}
