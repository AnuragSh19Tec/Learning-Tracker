package com.learningtracker.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.learningtracker.domain.StudyDay;

public interface StudyDayRepository extends JpaRepository<StudyDay, UUID> {

	List<StudyDay> findByAimIdOrderByStudyDateAsc(UUID aimId);

	Optional<StudyDay> findFirstByAimIdOrderByStudyDateDesc(UUID aimId);

	boolean existsByAimIdAndStudyDate(UUID aimId, LocalDate studyDate);
}
