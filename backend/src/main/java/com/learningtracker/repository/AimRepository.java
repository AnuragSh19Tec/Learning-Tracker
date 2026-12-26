package com.learningtracker.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.learningtracker.domain.Aim;
import com.learningtracker.domain.AimStatus;

public interface AimRepository extends JpaRepository<Aim, UUID> {

	Optional<Aim> findByUserIdAndStatus(UUID userId, AimStatus status);

	List<Aim> findByUserIdAndStatusOrderByCreatedAtAsc(UUID userId, AimStatus status);

	List<Aim> findByUserIdOrderByCreatedAtAsc(UUID userId);

	Optional<Aim> findByIdAndUserId(UUID id, UUID userId);
}
