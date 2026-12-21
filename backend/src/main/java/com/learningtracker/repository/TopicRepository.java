package com.learningtracker.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.learningtracker.domain.Topic;

public interface TopicRepository extends JpaRepository<Topic, UUID> {

	List<Topic> findByPlanIdOrderBySortOrderAsc(UUID planId);

	java.util.Optional<Topic> findByIdAndPlanId(UUID id, UUID planId);

	void deleteByPlanId(UUID planId);
}
