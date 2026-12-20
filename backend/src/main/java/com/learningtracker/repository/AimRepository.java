package com.learningtracker.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.learningtracker.domain.Aim;
import com.learningtracker.domain.AimStatus;

public interface AimRepository extends JpaRepository<Aim, UUID> {

	Optional<Aim> findByUserIdAndStatus(UUID userId, AimStatus status);

	Optional<Aim> findByIdAndUserId(UUID id, UUID userId);
}
