package com.learningtracker.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.learningtracker.domain.MissedQuestion;

public interface MissedQuestionRepository extends JpaRepository<MissedQuestion, UUID> {

	List<MissedQuestion> findByAimIdAndTopicId(UUID aimId, UUID topicId);

	void deleteByAimIdAndTopicId(UUID aimId, UUID topicId);
}
