package com.learningtracker.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.learningtracker.api.ActiveAimResponse;
import com.learningtracker.api.AimCreatedResponse;
import com.learningtracker.api.CreateAimRequest;
import com.learningtracker.api.PlanRequest;
import com.learningtracker.api.PlanResponse;
import com.learningtracker.api.TodayTaskResponse;
import com.learningtracker.api.TopicRequest;
import com.learningtracker.api.TopicResponse;
import com.learningtracker.api.UpdateAimRequest;
import com.learningtracker.domain.Aim;
import com.learningtracker.domain.AimStatus;
import com.learningtracker.domain.DailyTask;
import com.learningtracker.domain.PlanStatus;
import com.learningtracker.domain.StudyPlan;
import com.learningtracker.domain.TaskStatus;
import com.learningtracker.domain.Topic;
import com.learningtracker.domain.User;
import com.learningtracker.error.AppException;
import com.learningtracker.error.ErrorKind;
import com.learningtracker.repository.AimRepository;
import com.learningtracker.repository.DailyTaskRepository;
import com.learningtracker.repository.StudyPlanRepository;
import com.learningtracker.repository.TopicRepository;

@Service
public class AimService {

	private final AimAccess aimAccess;
	private final AimRepository aimRepository;
	private final StudyPlanRepository studyPlanRepository;
	private final TopicRepository topicRepository;
	private final DailyTaskRepository dailyTaskRepository;
	private final IPlanGenerator planGenerator;

	public AimService(
			AimAccess aimAccess,
			AimRepository aimRepository,
			StudyPlanRepository studyPlanRepository,
			TopicRepository topicRepository,
			DailyTaskRepository dailyTaskRepository,
			IPlanGenerator planGenerator) {
		this.aimAccess = aimAccess;
		this.aimRepository = aimRepository;
		this.studyPlanRepository = studyPlanRepository;
		this.topicRepository = topicRepository;
		this.dailyTaskRepository = dailyTaskRepository;
		this.planGenerator = planGenerator;
	}

	@Transactional
	public AimCreatedResponse create(String email, CreateAimRequest request) {
		User user = aimAccess.requireUser(email);
		LocalDate endDate = request.endDate() == null ? LocalDate.now().plusDays(14) : request.endDate();
		int dailyMinutes = request.dailyMinutes() == null ? 20 : request.dailyMinutes();
		StudyRules.validateAim(endDate, dailyMinutes, LocalDate.now());
		Aim aim = aimRepository.save(new Aim(user.getId(), request.title().trim(), endDate, dailyMinutes));
		return new AimCreatedResponse(aim.getId(), aim.getStatus().name());
	}

	@Transactional(readOnly = true)
	public List<ActiveAimResponse> list(String email) {
		User user = aimAccess.requireUser(email);
		return aimRepository.findByUserIdOrderByCreatedAtAsc(user.getId()).stream()
				.map(this::toActive)
				.toList();
	}

	@Transactional(readOnly = true)
	public ActiveAimResponse active(String email) {
		User user = aimAccess.requireUser(email);
		List<Aim> aims = aimRepository.findByUserIdAndStatusOrderByCreatedAtAsc(user.getId(), AimStatus.ACTIVE);
		if (aims.isEmpty()) {
			throw new AppException(ErrorKind.NOT_FOUND, "No active aim");
		}
		return toActive(aims.get(aims.size() - 1));
	}

	@Transactional
	public ActiveAimResponse update(String email, UUID aimId, UpdateAimRequest request) {
		Aim aim = aimAccess.requireActiveOwned(email, aimId);
		requireUnconfirmed(aim.getId());
		StudyRules.validateAim(request.endDate(), request.dailyMinutes(), LocalDate.now());
		aim.update(request.endDate(), request.dailyMinutes());
		return toActive(aim);
	}

	@Transactional
	public void archive(String email, UUID aimId) {
		Aim aim = aimAccess.requireActiveOwned(email, aimId);
		aim.archive();
	}

	@Transactional
	public PlanResponse generatePlan(String email, UUID aimId) {
		Aim aim = aimAccess.requireActiveOwned(email, aimId);
		StudyPlan plan = studyPlanRepository.findByAimId(aim.getId()).orElseGet(() -> studyPlanRepository.save(new StudyPlan(aim.getId())));
		requireUnconfirmed(plan);
		PlanFitter.FittedPlan fitted = PlanFitter.fit(planGenerator.generate(aim), aim, LocalDate.now());
		replaceTopics(plan, fitted.topics().stream()
				.map(topic -> new TopicRequest(topic.order(), topic.title(), topic.minutes()))
				.toList());
		plan.setOverflowTitles(writeOverflow(fitted.overflow()));
		return toPlanResponse(plan);
	}

	@Transactional(readOnly = true)
	public PlanResponse getPlan(String email, UUID aimId) {
		Aim aim = aimAccess.requireOwned(email, aimId);
		return toPlanResponse(aimAccess.requirePlan(aim.getId()));
	}

	@Transactional
	public PlanResponse savePlan(String email, UUID aimId, PlanRequest request) {
		Aim aim = aimAccess.requireActiveOwned(email, aimId);
		StudyPlan plan = aimAccess.requirePlan(aim.getId());
		requireUnconfirmed(plan);
		validateTopics(request.topics(), aim.getDailyMinutes());
		replaceTopics(plan, request.topics());
		plan.setOverflowTitles(null);
		return toPlanResponse(plan);
	}

	@Transactional
	public ActiveAimResponse confirmPlan(String email, UUID aimId, PlanRequest request) {
		Aim aim = aimAccess.requireActiveOwned(email, aimId);
		StudyPlan plan = aimAccess.requirePlan(aim.getId());
		requireUnconfirmed(plan);
		if (request != null && request.topics() != null) {
			validateTopics(request.topics(), aim.getDailyMinutes());
			replaceTopics(plan, request.topics());
		}
		List<Topic> topics = topicRepository.findByPlanIdOrderBySortOrderAsc(plan.getId());
		if (topics.isEmpty()) {
			throw new AppException(ErrorKind.BAD_REQUEST, "The plan must contain at least one topic");
		}
		plan.confirm();
		Topic first = topics.get(0);
		dailyTaskRepository.save(new DailyTask(
				aim.getId(),
				first.getId(),
				LocalDate.now(),
				first.getTitle(),
				"Study " + first.getTitle() + " for " + first.getMinutes() + " minutes",
				first.getMinutes()));
		return toActive(aim);
	}

	ActiveAimResponse toActive(Aim aim) {
		StudyPlan plan = studyPlanRepository.findByAimId(aim.getId()).orElse(null);
		TodayTaskResponse today = dailyTaskRepository.findByAimIdAndStatus(aim.getId(), TaskStatus.PENDING)
				.or(() -> dailyTaskRepository.findFirstByAimIdAndStatusOrderByTaskDateDesc(aim.getId(), TaskStatus.DONE))
				.map(task -> new TodayTaskResponse(
						task.getTopicTitle(),
						task.getTaskText(),
						task.getMinutes(),
						task.getStatus().name()))
				.orElse(null);
		return new ActiveAimResponse(
				aim.getId(),
				aim.getTitle(),
				aim.getEndDate(),
				aim.getDailyMinutes(),
				aim.getStatus().name(),
				plan == null ? null : plan.getStatus().name(),
				today);
	}

	PlanResponse toPlanResponse(StudyPlan plan) {
		List<TopicResponse> topics = topicRepository.findByPlanIdOrderBySortOrderAsc(plan.getId()).stream()
				.map(topic -> new TopicResponse(
						topic.getId(),
						topic.getSortOrder(),
						topic.getTitle(),
						topic.getMinutes(),
						topic.getStatus().name()))
				.toList();
		return new PlanResponse(plan.getStatus().name(), topics, readOverflow(plan.getOverflowTitles()));
	}

	private void requireUnconfirmed(UUID aimId) {
		StudyPlan plan = studyPlanRepository.findByAimId(aimId).orElse(null);
		if (plan != null) {
			requireUnconfirmed(plan);
		}
	}

	private void requireUnconfirmed(StudyPlan plan) {
		if (plan.getStatus() == PlanStatus.CONFIRMED) {
			throw new AppException(ErrorKind.CONFLICT, "The plan is already confirmed");
		}
	}

	private void replaceTopics(StudyPlan plan, List<TopicRequest> topics) {
		topicRepository.deleteByPlanId(plan.getId());
		topicRepository.flush();
		for (TopicRequest topic : topics) {
			topicRepository.save(new Topic(plan.getId(), topic.order(), topic.title().trim(), topic.minutes()));
		}
	}

	private void validateTopics(List<TopicRequest> topics, int dailyMinutes) {
		if (topics == null) {
			StudyRules.validatePlanTopics(0, List.of(), dailyMinutes);
			return;
		}
		StudyRules.validatePlanTopics(
				topics.size(),
				topics.stream().map(TopicRequest::minutes).toList(),
				dailyMinutes);
	}

	private String writeOverflow(List<String> overflow) {
		if (overflow == null || overflow.isEmpty()) {
			return null;
		}
		return String.join("\n", overflow);
	}

	private List<String> readOverflow(String overflowTitles) {
		if (overflowTitles == null || overflowTitles.isBlank()) {
			return List.of();
		}
		return new ArrayList<>(Arrays.asList(overflowTitles.split("\\R")));
	}
}
