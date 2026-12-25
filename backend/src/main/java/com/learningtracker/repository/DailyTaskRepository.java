package com.learningtracker.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.learningtracker.domain.DailyTask;

import jakarta.persistence.LockModeType;

public interface DailyTaskRepository extends JpaRepository<DailyTask, UUID> {

	Optional<DailyTask> findFirstByAimIdOrderByTaskDateAsc(UUID aimId);

	Optional<DailyTask> findByAimIdAndStatus(UUID aimId, String status);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select task from DailyTask task where task.aimId = :aimId and task.status = :status")
	Optional<DailyTask> findByAimIdAndStatusForUpdate(@Param("aimId") UUID aimId, @Param("status") String status);

	Optional<DailyTask> findFirstByAimIdAndStatusOrderByTaskDateDesc(UUID aimId, String status);

	List<DailyTask> findByAimIdOrderByTaskDateAsc(UUID aimId);
}
