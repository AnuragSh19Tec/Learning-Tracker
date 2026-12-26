package com.learningtracker.service;

import java.util.UUID;

import org.springframework.stereotype.Service;

import com.learningtracker.domain.Aim;
import com.learningtracker.domain.AimStatus;
import com.learningtracker.domain.PlanStatus;
import com.learningtracker.domain.StudyPlan;
import com.learningtracker.domain.User;
import com.learningtracker.error.AppException;
import com.learningtracker.error.ErrorKind;
import com.learningtracker.repository.AimRepository;
import com.learningtracker.repository.StudyPlanRepository;
import com.learningtracker.repository.UserRepository;

@Service
public class AimAccess {

	private final UserRepository userRepository;
	private final AimRepository aimRepository;
	private final StudyPlanRepository studyPlanRepository;

	public AimAccess(
			UserRepository userRepository,
			AimRepository aimRepository,
			StudyPlanRepository studyPlanRepository) {
		this.userRepository = userRepository;
		this.aimRepository = aimRepository;
		this.studyPlanRepository = studyPlanRepository;
	}

	public User requireUser(String email) {
		return userRepository.findByEmail(email)
				.orElseThrow(() -> new AppException(ErrorKind.UNAUTHORIZED, "Authentication required"));
	}

	public Aim requireOwned(String email, UUID aimId) {
		User user = requireUser(email);
		return aimRepository.findByIdAndUserId(aimId, user.getId())
				.orElseThrow(() -> new AppException(ErrorKind.NOT_FOUND, "Aim not found"));
	}

	public Aim requireActiveOwned(String email, UUID aimId) {
		Aim aim = requireOwned(email, aimId);
		requireActive(aim);
		return aim;
	}

	public Aim requireReadable(String email, UUID aimId) {
		Aim aim = requireOwned(email, aimId);
		requireConfirmedPlan(aim.getId());
		return aim;
	}

	public Aim requireStarted(String email, UUID aimId) {
		Aim aim = requireReadable(email, aimId);
		requireActive(aim);
		return aim;
	}

	public StudyPlan requirePlan(UUID aimId) {
		return studyPlanRepository.findByAimId(aimId)
				.orElseThrow(() -> new AppException(ErrorKind.NOT_FOUND, "Plan not generated yet"));
	}

	public StudyPlan requireConfirmedPlan(UUID aimId) {
		StudyPlan plan = studyPlanRepository.findByAimId(aimId)
				.orElseThrow(() -> new AppException(ErrorKind.CONFLICT, "Confirm the plan before studying"));
		if (plan.getStatus() != PlanStatus.CONFIRMED) {
			throw new AppException(ErrorKind.CONFLICT, "Confirm the plan before studying");
		}
		return plan;
	}

	public void requireActive(Aim aim) {
		if (aim.getStatus() != AimStatus.ACTIVE) {
			throw new AppException(ErrorKind.CONFLICT, "Aim is archived");
		}
	}
}
